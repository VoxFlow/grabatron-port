package com.fgol.platform.graphics;

/*
 * NEW (PLATFORM_ADAPTER / MODERN_VISUAL_ENHANCEMENT, HD mode). Desktop GL has no PVRTC, so the iOS HD textures
 * (PVRTC v1, PVR v2 container) are decoded to RGBA8888 on the CPU at load time.
 *
 * Implements PVRTC v1 decompression as in Imagination's reference PVRTDecompress: 64-bit words (modulation word,
 * then colour word, little-endian) in Morton (twiddled) order; colour A from bits 0..15 (RGB554 opaque / ARGB3443),
 * colour B from bits 16..31 (RGB555 / ARGB3444), expanded to 5/5/5/4 bits exactly as the reference does; A and B
 * images bilinearly upscaled over 2x2 neighbouring words with wrapping texture edges; 4bpp modulation 0,3,5,8 /8
 * and punch-through 0,4,4(alpha 0),8; 2bpp direct (1 bit) and interpolated (H+V, H-only, V-only) modes.
 * Textures smaller than the reference minimum (8x8 at 4bpp, 16x8 at 2bpp) are decoded padded and cropped, as the
 * reference does. Output: 4 bytes per texel R,G,B,A, rows in stored order (no flip).
 *
 * Verified: Port/tools/gfx/pvrtc_check.py + PvrtcCheck.java compare this class with texture2ddecoder.decode_pvrtc
 * (a port of the reference) on the iOS HD (1024x1024) and SD (512x512) building atlases; results, channel/row
 * order evidence and planted faults are in Port/tools/gfx/PVRTC.md. Only the JDK is used.
 */
public final class Pvrtc {
    private Pvrtc() {
    }

    /** Standard 4bpp / 2bpp modulation weights in eighths. */
    private static final int[] MOD_STD = {0, 3, 5, 8}; // FAULT_MODEXP
    /** 4bpp punch-through mode: value 2 is weight 4 with alpha forced to 0 (encoded as 4 + 10). */
    private static final int[] MOD_PUNCH = {0, 4, 14, 8};

    public static byte[] decode(byte[] data, int offset, int width, int height, boolean twoBpp) {
        final int bw = twoBpp ? 8 : 4;
        final int bh = 4;
        final int w = Math.max(width, twoBpp ? 16 : 8);
        final int h = Math.max(height, 8);
        final int nx = w / bw;
        final int ny = h / bh;
        if (offset < 0 || data.length - offset < (long) nx * ny * 8) {
            throw new IllegalArgumentException("PVRTC data too short for " + width + "x" + height);
        }
        final byte[] out = new byte[w * h * 4];

        final int[] modVal = new int[16 * 8]; // [y * 16 + x]
        final int[] modMode = new int[16 * 8];
        final int[] upA = new int[32 * 4];
        final int[] upB = new int[32 * 4];
        final int[] ca = new int[16];
        final int[] cb = new int[16];
        final int[] modW = new int[4];
        final int[] colW = new int[4];

        for (int wy = -1; wy < ny - 1; wy++) {
            final int py = wrap(ny, wy);
            final int ry = wrap(ny, wy + 1);
            for (int wx = -1; wx < nx - 1; wx++) {
                final int px = wrap(nx, wx);
                final int qx = wrap(nx, wx + 1);
                // P = (px,py), Q = (qx,py), R = (px,ry), S = (qx,ry)
                readWord(data, offset, twiddle(nx, ny, px, py), modW, colW, 0);
                readWord(data, offset, twiddle(nx, ny, qx, py), modW, colW, 1);
                readWord(data, offset, twiddle(nx, ny, px, ry), modW, colW, 2);
                readWord(data, offset, twiddle(nx, ny, qx, ry), modW, colW, 3);

                unpackModulations(modW[0], colW[0], 0, 0, modVal, modMode, twoBpp);
                unpackModulations(modW[1], colW[1], bw, 0, modVal, modMode, twoBpp);
                unpackModulations(modW[2], colW[2], 0, bh, modVal, modMode, twoBpp);
                unpackModulations(modW[3], colW[3], bw, bh, modVal, modMode, twoBpp);

                for (int k = 0; k < 4; k++) {
                    colourA(colW[k], ca, k * 4); // FAULT_SWAPAB_A
                    colourB(colW[k], cb, k * 4); // FAULT_SWAPAB_B
                }
                interpolate(ca, upA, bw, bh);
                interpolate(cb, upB, bw, bh);

                for (int j = 0; j < bh; j++) {
                    final int gy = j < bh / 2 ? py * bh + j + bh / 2 : ry * bh + j - bh / 2;
                    for (int i = 0; i < bw; i++) {
                        final int gx = i < bw / 2 ? px * bw + i + bw / 2 : qx * bw + i - bw / 2;
                        int mod = modulation(modVal, modMode, i + bw / 2, j + bh / 2, twoBpp);
                        boolean punch = false;
                        if (mod > 10) {
                            punch = true;
                            mod -= 10;
                        }
                        final int s = (j * bw + i) * 4;
                        final int o = (gy * w + gx) * 4;
                        out[o] = (byte) ((upA[s] * (8 - mod) + upB[s] * mod) / 8);
                        out[o + 1] = (byte) ((upA[s + 1] * (8 - mod) + upB[s + 1] * mod) / 8);
                        out[o + 2] = (byte) ((upA[s + 2] * (8 - mod) + upB[s + 2] * mod) / 8);
                        out[o + 3] = punch ? 0 : (byte) ((upA[s + 3] * (8 - mod) + upB[s + 3] * mod) / 8);
                    }
                }
            }
        }
        if (w == width && h == height) {
            return out;
        }
        final byte[] crop = new byte[width * height * 4];
        for (int y = 0; y < height; y++) {
            System.arraycopy(out, y * w * 4, crop, y * width * 4, width * 4);
        }
        return crop;
    }

    private static int wrap(int n, int i) {
        return (i + n) % n;
    }

    private static void readWord(byte[] d, int base, int index, int[] modW, int[] colW, int k) {
        final int p = base + index * 8;
        modW[k] = (d[p] & 255) | (d[p + 1] & 255) << 8 | (d[p + 2] & 255) << 16 | (d[p + 3] & 255) << 24;
        colW[k] = (d[p + 4] & 255) | (d[p + 5] & 255) << 8 | (d[p + 6] & 255) << 16 | (d[p + 7] & 255) << 24;
    }

    /** Morton index of word (x, y) in an xSize * ySize word grid (reference TwiddleUV). */
    private static int twiddle(int xSize, int ySize, int x, int y) {
        int minDim = xSize;
        int maxValue = y;
        if (ySize < xSize) {
            minDim = ySize;
            maxValue = x;
        }
        int twiddled = 0;
        int src = 1;
        int dst = 1;
        int shift = 0;
        while (src < minDim) {
            if ((y & src) != 0) {
                twiddled |= dst;
            }
            if ((x & src) != 0) {
                twiddled |= dst << 1;
            }
            src <<= 1;
            dst <<= 2;
            shift++;
        }
        return twiddled | (maxValue >>> shift) << (2 * shift);
    }

    /** Colour A (bits 0..15) as 5-bit R,G,B and 4-bit A. */
    private static void colourA(int c, int[] o, int k) {
        if ((c & 0x8000) != 0) { // opaque RGB554
            o[k] = (c & 0x7c00) >>> 10;
            o[k + 1] = (c & 0x3e0) >>> 5;
            o[k + 2] = (c & 0x1e) | ((c & 0x1e) >>> 4);
            o[k + 3] = 0xf;
        } else { // translucent ARGB3443
            o[k] = ((c & 0xf00) >>> 7) | ((c & 0xf00) >>> 11);
            o[k + 1] = ((c & 0xf0) >>> 3) | ((c & 0xf0) >>> 7);
            o[k + 2] = ((c & 0xe) << 1) | ((c & 0xe) >>> 2);
            o[k + 3] = (c & 0x7000) >>> 11;
        }
    }

    /** Colour B (bits 16..31) as 5-bit R,G,B and 4-bit A. */
    private static void colourB(int c, int[] o, int k) {
        if ((c & 0x80000000) != 0) { // opaque RGB555
            o[k] = (c & 0x7c000000) >>> 26;
            o[k + 1] = (c & 0x3e00000) >>> 21;
            o[k + 2] = (c & 0x1f0000) >>> 16;
            o[k + 3] = 0xf;
        } else { // translucent ARGB3444
            o[k] = ((c & 0xf000000) >>> 23) | ((c & 0xf000000) >>> 27);
            o[k + 1] = ((c & 0xf00000) >>> 19) | ((c & 0xf00000) >>> 23);
            o[k + 2] = ((c & 0xf0000) >>> 15) | ((c & 0xf0000) >>> 19);
            o[k + 3] = (c & 0x70000000) >>> 27;
        }
    }

    /**
     * Bilinear upscale of the four word colours c[P,Q,R,S] (P top-left, Q top-right, R bottom-left, S bottom-right)
     * to a bw x bh region starting at P's centre, with the reference's fixed-point bit expansion to 8 bits.
     */
    private static void interpolate(int[] c, int[] out, int bw, int bh) {
        final int scale = bw * bh; // 16 (4bpp) or 32 (2bpp)
        final int rgbHi = scale == 16 ? 6 : 7;
        final int rgbLo = scale == 16 ? 1 : 2;
        final int aHi = scale == 16 ? 4 : 5;
        final int aLo = scale == 16 ? 0 : 1;
        for (int ch = 0; ch < 4; ch++) {
            final int p = c[ch], q = c[4 + ch], r = c[8 + ch], s = c[12 + ch];
            for (int i = 0; i < bw; i++) {
                final int top = bw * p + i * (q - p);
                final int bot = bw * r + i * (s - r);
                for (int j = 0; j < bh; j++) {
                    final int v = bh * top + j * (bot - top);
                    out[(j * bw + i) * 4 + ch] = ch == 3 ? (v >> aHi) + (v >> aLo) : (v >> rgbHi) + (v >> rgbLo);
                }
            }
        }
    }

    private static void unpackModulations(int bits, int colour, int ox, int oy, int[] val, int[] mode, boolean twoBpp) {
        int m = colour & 1;
        if (twoBpp) {
            if (m != 0) {
                if ((bits & 1) != 0) {
                    m = (bits & (1 << 20)) != 0 ? 3 : 2; // V-only : H-only
                    if ((bits & (1 << 21)) != 0) {
                        bits |= 1 << 20;
                    } else {
                        bits &= ~(1 << 20);
                    }
                }
                if ((bits & 2) != 0) {
                    bits |= 1;
                } else {
                    bits &= ~1;
                }
                for (int y = 0; y < 4; y++) {
                    for (int x = 0; x < 8; x++) {
                        final int idx = (y + oy) * 16 + x + ox;
                        mode[idx] = m;
                        if (((x ^ y) & 1) == 0) {
                            val[idx] = bits & 3;
                            bits >>>= 2;
                        }
                    }
                }
            } else {
                for (int y = 0; y < 4; y++) {
                    for (int x = 0; x < 8; x++) {
                        final int idx = (y + oy) * 16 + x + ox;
                        mode[idx] = 0;
                        val[idx] = (bits & 1) != 0 ? 3 : 0;
                        bits >>>= 1;
                    }
                }
            }
        } else {
            final int[] table = m != 0 ? MOD_PUNCH : MOD_STD;
            for (int y = 0; y < 4; y++) {
                for (int x = 0; x < 4; x++) {
                    val[(y + oy) * 16 + x + ox] = table[bits & 3];
                    bits >>>= 2;
                }
            }
        }
    }

    private static int modulation(int[] val, int[] mode, int x, int y, boolean twoBpp) {
        final int idx = y * 16 + x;
        if (!twoBpp) {
            return val[idx];
        }
        if (mode[idx] == 0 || ((x ^ y) & 1) == 0) {
            return MOD_STD[val[idx]];
        }
        if (mode[idx] == 1) {
            return (MOD_STD[val[idx - 16]] + MOD_STD[val[idx + 16]] + MOD_STD[val[idx - 1]] + MOD_STD[val[idx + 1]] + 2) / 4;
        }
        if (mode[idx] == 2) {
            return (MOD_STD[val[idx - 1]] + MOD_STD[val[idx + 1]] + 1) / 2;
        }
        return (MOD_STD[val[idx - 16]] + MOD_STD[val[idx + 16]] + 1) / 2;
    }
}
