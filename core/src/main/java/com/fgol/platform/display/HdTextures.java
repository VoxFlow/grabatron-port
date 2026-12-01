package com.fgol.platform.display;

import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.utils.BufferUtils;
import com.fgol.platform.graphics.Pvrtc;
import com.fgol.platform.graphics.fgolImage;
import com.fgol.platform.system.Host;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.zip.GZIPInputStream;

/*
 * NEW (MODERN_VISUAL_ENHANCEMENT, COMPAT_DEBT D5, Port\HD_MODE.md). HD mode data: the frame map
 * (assets/hd/hd_map.tsv, built and checked by tools/gfx/hd_map.py) and the iOS 1.5.7 hd-*.pvr.gz textures.
 * Game code and draw lists are not touched: GdxRenderer asks find() for the SD frame that contains a sprite's region
 * and, when there is one, samples the HD texture instead over the same screen rectangle.
 * Mapping (top-down texel coordinates, as the game's u / v): HD(u) = ax + sx * (u - sdX), HD(v) = ay + sy * (v - sdY);
 * samples are clamped to the edge texels of the HD frame rectangle [hx0, hx1) x [hy0, hy1), so neighbouring atlas
 * frames never bleed in. The HD art is trimmed separately and can be up to 3.25 HD px (1.6 view units) smaller than
 * the SD region needs; per map entry ("edge" column), that overhang is either transparent (1,689 entries) or filled by
 * extending the frame's edge texels (482 entries, e.g. the tips cards), whichever matched SD better.
 * HD textures load lazily through the renderer's own upload code (level 0, the SD image's filter); PVRTC pages
 * (buildings) are decoded to RGBA8888 by Pvrtc (byte-exact with the reference decoder, tools/gfx/PVRTC.md).
 */
public final class HdTextures {
    /** Off = the faithful SD rendering, unchanged. */
    public static boolean enabled = false;
    /** Where hd_map.tsv and hd-*.pvr.gz come from (PC: a folder; Android: assets/hd); null = HD unavailable. */
    public static Host.RawSource source = null;

    public static final class Entry {
        final int sdX, sdY, sdW, sdH;
        final String hdFile;
        final float ax, ay, sx, sy;
        final int hx0, hy0, hx1, hy1;
        final String label; // for diagnostics (TestDriver draw dumps)
        /** Where the SD region overhangs the HD frame: true = extend the frame's edge texels, false = transparent. */
        final boolean edge;

        Entry(String[] p) {
            sdX = Integer.parseInt(p[1]);
            sdY = Integer.parseInt(p[2]);
            sdW = Integer.parseInt(p[3]);
            sdH = Integer.parseInt(p[4]);
            hdFile = p[5];
            ax = Float.parseFloat(p[6]);
            ay = Float.parseFloat(p[7]);
            sx = Float.parseFloat(p[8]);
            sy = Float.parseFloat(p[9]);
            hx0 = Integer.parseInt(p[10]);
            hy0 = Integer.parseInt(p[11]);
            hx1 = Integer.parseInt(p[12]);
            hy1 = Integer.parseInt(p[13]);
            label = p.length > 16 ? p[15] + "[" + p[16] + "]" : "?";
            edge = p.length <= 17 || "1".equals(p[17].trim());
        }

        float u(float sdU) { return ax + sx * (sdU - sdX); }

        float v(float sdV) { return ay + sy * (sdV - sdY); }
    }

    private static HashMap<String, Entry[]> map = null;
    /** HD page file -> its image (pixels until uploaded, then header fields only). Render thread only. */
    private static final HashMap<String, fgolImage> images = new HashMap<String, fgolImage>();
    /** HD page file -> GL texture name. Render thread only. */
    private static final HashMap<String, Integer> textures = new HashMap<String, Integer>();
    /** GL texture name -> the filter last set on it (the SD image's pointSampling decides per draw). */
    private static final HashMap<Integer, Integer> filters = new HashMap<Integer, Integer>();
    private static final java.util.Set<String> failed = java.util.Collections.synchronizedSet(new java.util.HashSet<String>());
    /** Pages decoded by the preload thread, waiting for upload on the render thread. */
    private static final java.util.concurrent.ConcurrentLinkedQueue<Object[]> ready = new java.util.concurrent.ConcurrentLinkedQueue<Object[]>();
    private static final java.util.Set<String> queued = java.util.Collections.synchronizedSet(new java.util.HashSet<String>());
    private static Thread preloader = null;

    private HdTextures() {
    }

    /** True when HD mode is on and its data is present. */
    public static boolean active() {
        if (!enabled || source == null) return false;
        if (map == null) loadMap();
        return !map.isEmpty();
    }

    private static void loadMap() {
        HashMap<String, List<Entry>> m = new HashMap<String, List<Entry>>();
        try {
            InputStream in = source.open("hd_map.tsv");
            BufferedReader r = new BufferedReader(new InputStreamReader(in, "UTF-8"));
            for (String line; (line = r.readLine()) != null; ) {
                if (line.isEmpty() || line.startsWith("#") || line.startsWith("sd_res")) continue;
                String[] p = line.split("\t");
                List<Entry> l = m.get(p[0]);
                if (l == null) m.put(p[0], l = new ArrayList<Entry>());
                l.add(new Entry(p));
            }
            r.close();
        } catch (IOException | RuntimeException e) {
            System.out.println("HD mode: no usable frame map (" + e + "); drawing SD");
            m.clear();
        }
        map = new HashMap<String, Entry[]>();
        for (String k : m.keySet()) map.put(k, m.get(k).toArray(new Entry[0]));
    }

    /**
     * Preload (2026-11-12, device test: first use of an HD page decompressed it on the render thread, 16-231 ms frames):
     * a background thread decodes every HD page once, menus and HUD first; the render thread uploads at most one ready
     * page per frame (pollReady) so the CPU copy is freed soon. A page needed before its turn is loaded on demand as
     * before. Started by the renderer on its first frame in HD mode.
     */
    static void startPreload() {
        if (preloader != null || !active()) return;
        final ArrayList<String> files = new ArrayList<String>();
        for (Entry[] es : map.values()) for (Entry e : es) if (!files.contains(e.hdFile)) files.add(e.hdFile);
        final String[] first = {"hd-title", "hd-mb2", "hd-menu_00", "hd-largefont_00", "hd-mediumfont_00", "hd-mediumfont_01",
                "hd-scorefont_00", "hd-game_00", "hd-game_01", "hd-sky_00", "hd-sky_01", "hd-saucer_00", "hd-saucer_01",
                "hd-background_00", "hd-background_01", "hd-background_02", "hd-level1parallax", "hd-environmenttile1",
                "hd-common4444_00", "hd-common4444_01", "hd-common4444_02", "hd-common4444_03", "hd-common4444_04",
                "hd-effects_00", "hd-effects_01"};
        final ArrayList<String> order = new ArrayList<String>();
        for (String f : first) if (files.contains(f)) order.add(f);
        for (String f : files) if (!order.contains(f)) order.add(f);
        preloader = new Thread(new Runnable() {
            public void run() {
                for (String f : order) {
                    if (failed.contains(f) || !queued.add(f)) continue; // the render thread took it already
                    try {
                        ready.add(new Object[] {f, load(f)});
                    } catch (IOException ex) {
                        com.fgol.platform.system.Perf.log("HD mode: cannot load " + f + ": " + ex);
                        failed.add(f);
                    }
                    // keep at most a few decoded pages waiting (CPU memory), the render thread uploads one per frame
                    while (ready.size() >= 3) {
                        try {
                            Thread.sleep(5);
                        } catch (InterruptedException e) {
                            return;
                        }
                    }
                }
            }
        }, "HD preload");
        preloader.setDaemon(true);
        preloader.setPriority(Thread.MIN_PRIORITY);
        preloader.start();
    }

    /** Render thread: one preloaded page to upload, as {file, image}, or null. */
    static Object[] pollReady() {
        return ready.poll();
    }

    /** DEBUG_ONLY: the HD frame label used for a sprite region, or "-" (TestDriver draw dumps). */
    public static String describe(fgolImage image, int u, int v, int w, int h) {
        if (!active()) return "-";
        Entry e = find(image, u, v, w, h);
        return e == null ? "-" : e.hdFile + " " + e.label;
    }

    /** The mapped SD frame of image that contains the region (u, v, w, h) (top-down texels), or null. */
    static Entry find(fgolImage image, int u, int v, int w, int h) {
        if (image == null || image.resourceID == 0) return null;
        String res = Host.resourceName(image.resourceID);
        Entry[] es = res == null ? null : map.get(res);
        if (es == null) return null;
        int u1 = u + w, v1 = v + h;
        for (Entry e : es) {
            if (u >= e.sdX && v >= e.sdY && u1 <= e.sdX + e.sdW && v1 <= e.sdY + e.sdH) return e;
        }
        return null;
    }

    /**
     * Render thread: the HD image of a page (header fields only once uploaded; null when it cannot be loaded). Takes a
     * preloaded copy when there is one, else loads it now (the page was needed before the preloader reached it).
     */
    static fgolImage image(String file) {
        if (failed.contains(file)) return null;
        fgolImage img = images.get(file);
        if (img == null) {
            for (java.util.Iterator<Object[]> it = ready.iterator(); it.hasNext(); ) {
                Object[] r = it.next();
                if (file.equals(r[0])) {
                    it.remove();
                    img = (fgolImage) r[1];
                    break;
                }
            }
            if (img == null && !queued.add(file)) {
                // the preloader is decoding this page right now: wait for it (at most a few hundred ms) rather than
                // decoding it a second time on this thread (audit 2026-11-12)
                for (int waited = 0; img == null && waited < 2000 && !failed.contains(file); waited += 5) {
                    for (java.util.Iterator<Object[]> it = ready.iterator(); it.hasNext(); ) {
                        Object[] r = it.next();
                        if (file.equals(r[0])) {
                            it.remove();
                            img = (fgolImage) r[1];
                            break;
                        }
                    }
                    if (img == null) {
                        try {
                            Thread.sleep(5);
                        } catch (InterruptedException e) {
                            break;
                        }
                    }
                }
            }
            if (img == null) {
                if (failed.contains(file)) return null;
                try {
                    img = load(file);
                } catch (IOException ex) {
                    com.fgol.platform.system.Perf.log("HD mode: cannot load " + file + ": " + ex);
                    failed.add(file);
                    return null;
                }
            }
            images.put(file, img);
        }
        return img;
    }

    /** Render thread: a preloaded page handed over for upload (pollReady). */
    static void adopt(String file, fgolImage img) {
        if (!images.containsKey(file)) images.put(file, img);
    }

    static Integer texture(String file) { return textures.get(file); }

    static void putTexture(String file, int id) { textures.put(file, id); }

    static void markFailed(String file) { failed.add(file); }

    /** The filter last set on a texture name, or null. */
    static Integer filter(int tex) { return filters.get(tex); }

    static void setFilter(int tex, int filter) { filters.put(tex, filter); }

    /**
     * Drop GL names (renderer dispose / context loss); images are reloaded from the files. HD pages are otherwise
     * never released: once loaded they stay resident (about 120 MB of GPU memory with every page), by design.
     */
    static void forgetTextures() {
        textures.clear();
        images.clear();
        filters.clear();
    }

    /** PVR v2 (gzip) -> a raw fgolImage as ImageLoader makes them (level 0 only); PVRTC decoded to RGBA8888. */
    private static fgolImage load(String hdFile) throws IOException {
        if (!com.fgol.platform.system.Perf.enabled) return load0(hdFile);
        long t0 = System.nanoTime();
        try {
            return load0(hdFile);
        } finally {
            com.fgol.platform.system.Perf.hdLoads++;
            com.fgol.platform.system.Perf.hdLoadNanos += System.nanoTime() - t0;
        }
    }

    private static InputStream openPage(String hdFile) throws IOException {
        try {
            return new GZIPInputStream(source.open(hdFile + ".pvr.gz"), 65536); // PC: the source tree
        } catch (java.io.FileNotFoundException a) {
            try {
                // Android: the APK carries the pages renamed to .pvrgz (the packager would otherwise decompress .gz
                // assets and drop the extension, first device test 2026-11-12)
                return new GZIPInputStream(source.open(hdFile + ".pvrgz"), 65536);
            } catch (java.io.FileNotFoundException b) {
                return source.open(hdFile + ".pvr"); // an APK built before the rename
            }
        }
    }

    private static void readFully(InputStream in, byte[] b, int off, int len) throws IOException {
        while (len > 0) {
            int n = in.read(b, off, len);
            if (n < 0) throw new IOException("short file");
            off += n;
            len -= n;
        }
    }

    private static fgolImage load0(String hdFile) throws IOException {
        InputStream in = openPage(hdFile);
        byte[] head = new byte[52];
        readFully(in, head, 0, 52);
        if (head[44] != 'P' || head[45] != 'V' || head[46] != 'R' || head[47] != '!') throw new IOException("not a PVR v2 file");
        int hdr0 = le(head, 0), h0 = le(head, 4), w0 = le(head, 8), type0 = le(head, 16) & 255;
        // level 0 only (the mip levels are never uploaded, as the original): stop reading after it
        int level0Bytes = type0 == 0x12 ? w0 * h0 * 4 : type0 == 0x19 ? Math.max(w0, 8) * Math.max(h0, 8) / 2
                : type0 == 0x18 ? Math.max(w0, 16) * Math.max(h0, 8) / 4 : w0 * h0 * 2;
        byte[] b = new byte[hdr0 + level0Bytes];
        System.arraycopy(head, 0, b, 0, 52);
        readFully(in, b, 52, b.length - 52);
        in.close();
        if (b.length < 52 || b[44] != 'P' || b[45] != 'V' || b[46] != 'R' || b[47] != '!') throw new IOException("not a PVR v2 file");
        int hdr = le(b, 0), h = le(b, 4), w = le(b, 8), type = le(b, 16) & 255;
        fgolImage img = new fgolImage(0);
        img.origWidth = w;
        img.origHeight = h;
        img.ooWidth = 1.0f / w;
        img.ooHeight = 1.0f / h;
        img.compressedFormat = 32856; // GL_RGBA8_OES: raw texture data
        byte[] level0;
        switch (type) {
            case 0x10: img.alpha = true; img.pixelFormat = GL20.GL_UNSIGNED_SHORT_4_4_4_4; level0 = slice(b, hdr, w * h * 2); break;
            case 0x11: img.alpha = true; img.pixelFormat = GL20.GL_UNSIGNED_SHORT_5_5_5_1; level0 = slice(b, hdr, w * h * 2); break;
            case 0x13: img.alpha = false; img.pixelFormat = GL20.GL_UNSIGNED_SHORT_5_6_5; level0 = slice(b, hdr, w * h * 2); break;
            case 0x12: img.alpha = true; img.pixelFormat = GL20.GL_UNSIGNED_BYTE; level0 = slice(b, hdr, w * h * 4); break;
            case 0x18:
            case 0x19: img.alpha = true; img.pixelFormat = GL20.GL_UNSIGNED_BYTE; level0 = Pvrtc.decode(b, hdr, w, h, type == 0x18); break;
            default: throw new IOException("pixel type " + type);
        }
        ByteBuffer bb = BufferUtils.newByteBuffer(level0.length);
        bb.put(level0);
        bb.flip();
        img.compressedTexture = bb;
        img.strTextureFormat = "HD";
        return img;
    }

    private static byte[] slice(byte[] b, int off, int len) throws IOException {
        if (off + len > b.length) throw new IOException("short file");
        byte[] r = new byte[len];
        System.arraycopy(b, off, r, 0, len);
        return r;
    }

    private static int le(byte[] b, int o) {
        return (b[o] & 255) | ((b[o + 1] & 255) << 8) | ((b[o + 2] & 255) << 16) | ((b[o + 3] & 255) << 24);
    }
}
