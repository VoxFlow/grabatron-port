package com.fgol.platform.graphics;

import com.fgol.platform.system.Host;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;

/*
 * Recovered from Android 1.5.5 (jadx --no-replace-consts); header parsing and format mapping as shipped.
 * PLATFORM_ADAPTER (COMPAT_DEBT D6): resource ids come from Host.resourceId instead of Android Resources; the PNG
 * path (Android BitmapFactory) and the per-file pixel-format table (android.graphics.Bitmap.Config) are not ported:
 * the game ships no PNG under res/raw, so loadPNG reports the file instead of decoding it.
 */
public class ImageLoader {
    public static final boolean pow2TexturesOnly = true;
    public static final boolean squareTexturesOnly = false;

    private static int reverseByteOrder(int val) {
        return ((val >> 24) & 255) | (((val >> 16) & 255) << 8) | (((val >> 8) & 255) << 16) | ((val & 255) << 24);
    }

    public static fgolImage createImage(String name) {
        int dot = name.indexOf(".");
        String basename = name.substring(0, dot);
        int resID = Host.resourceId(basename);
        if (resID == 0 && (resID = Host.resourceId(basename + Host.GFX_EXTENSION)) == 0) {
            resID = Host.resourceId(basename + "_16b");
        }
        fgolImage img = null;
        try {
            InputStream is = Host.openResourceAsStream(name);
            if (is != null) {
                DataInputStream dis = new DataInputStream(is);
                String sFileType = "";
                for (int i = 0; i < 4; i++) {
                    sFileType = sFileType + ((char) dis.readByte());
                }
                if (sFileType.endsWith("PNG")) {
                    img = loadPNG(name, resID);
                } else if (sFileType.endsWith("RAW")) {
                    img = loadRAW(dis, resID);
                } else if (sFileType.startsWith("DDS")) {
                    img = loadATC(dis, resID);
                } else {
                    img = loadPVR(dis, resID);
                }
                is.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (img != null) {
            img.filename = name;
        }
        return img;
    }

    public static fgolImage loadPNG(String name, int resID) throws IOException {
        throw new IOException("PNG image resource not supported by this port: " + name);
    }

    public static fgolImage loadATC(DataInputStream dis, int resID) throws IOException {
        int w = 512;
        int h = 512;
        int compressedFormat = 0;
        char[] fourcc = new char[4];
        for (int i = 1; i < 32; i++) {
            int val = dis.readInt();
            if (i == 3) {
                h = reverseByteOrder(val);
            }
            if (i == 4) {
                w = reverseByteOrder(val);
            }
            if (i == 21) {
                fourcc[0] = (char) ((val >> 24) & 255);
                fourcc[1] = (char) ((val >> 16) & 255);
                fourcc[2] = (char) ((val >> 8) & 255);
                fourcc[3] = (char) (val & 255);
            }
        }
        String sFourCC = "" + fourcc[0] + fourcc[1] + fourcc[2] + fourcc[3];
        if (sFourCC.equals("ATC ")) {
            compressedFormat = 35986;
        }
        if (sFourCC.equals("ATCA")) {
            compressedFormat = 35987;
        }
        if (sFourCC.equals("ATCI")) {
            compressedFormat = 34798;
        }
        if (sFourCC.equals("DXT3")) {
            compressedFormat = 33778;
        }
        fgolImage img = loadCompressedTexture(dis, resID, w, h, compressedFormat);
        img.strTextureFormat = sFourCC;
        return img;
    }

    public static fgolImage loadPVR(DataInputStream dis, int resID) throws IOException {
        int compressedFormat;
        boolean alpha;
        int pixelFormat;
        String strTextureFormat;
        int w = 512;
        int h = 512;
        int fmt = -1;
        for (int i = 1; i < 13; i++) {
            int val = dis.readInt();
            if (i == 1) {
                w = reverseByteOrder(val);
            }
            if (i == 2) {
                h = reverseByteOrder(val);
            }
            if (i == 4) {
                fmt = reverseByteOrder(val) & 61695;
            }
        }
        switch (fmt) {
            case 19:
                compressedFormat = 32856; alpha = false; pixelFormat = 33635; strTextureFormat = "OGL565";
                break;
            case 32784:
                compressedFormat = 32856; alpha = true; pixelFormat = 32819; strTextureFormat = "OGL4444";
                break;
            case 32785:
                compressedFormat = 32856; alpha = true; pixelFormat = 32820; strTextureFormat = "OGL5551";
                break;
            case 32786:
                compressedFormat = 32856; alpha = true; pixelFormat = 5121; strTextureFormat = "OGL8888";
                break;
            case 32792:
                compressedFormat = 35843; alpha = true; pixelFormat = -1; strTextureFormat = "PVRTC2";
                break;
            case 32793:
                compressedFormat = 35842; alpha = true; pixelFormat = -1; strTextureFormat = "PVRTC4";
                break;
            default:
                compressedFormat = 32856; alpha = true; pixelFormat = 32820; strTextureFormat = "OGL5551";
                break;
        }
        fgolImage img = loadCompressedTexture(dis, resID, w, h, compressedFormat);
        if (img != null) {
            img.alpha = alpha;
            img.pixelFormat = pixelFormat;
            img.strTextureFormat = strTextureFormat;
        }
        return img;
    }

    public static fgolImage loadRAW(DataInputStream dis, int resID) throws IOException {
        dis.readInt();
        int w = dis.readInt();
        int h = dis.readInt();
        fgolImage img = loadCompressedTexture(dis, resID, w, h, 32856);
        img.strTextureFormat = "OGL8888";
        return img;
    }

    public static fgolImage loadCompressedTexture(DataInputStream dis, int resID, int w, int h, int compressedFormat) throws IOException {
        // original: new byte[dis.available()] then one read(); on Android raw resources available() is the rest of
        // the file. Reading to the end gives the same bytes from a buffered desktop stream (Java 8 API: Android).
        java.io.ByteArrayOutputStream bo = new java.io.ByteArrayOutputStream();
        byte[] buf = new byte[65536];
        for (int n; (n = dis.read(buf)) > 0; ) {
            bo.write(buf, 0, n);
        }
        byte[] data = bo.toByteArray();
        ByteBuffer compressedTexture = ByteBuffer.wrap(data);
        compressedTexture.position(0);
        fgolImage img = new fgolImage(compressedTexture, resID);
        img.compressedFormat = compressedFormat;
        img.origWidth = w;
        img.origHeight = h;
        img.ooWidth = 1.0f / w;
        img.ooHeight = 1.0f / h;
        img.vramFootprint = data.length;
        return img;
    }
}
