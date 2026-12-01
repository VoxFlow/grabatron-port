package com.fgol.platform.display;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Mesh;
import com.badlogic.gdx.graphics.VertexAttribute;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.utils.BufferUtils;
import com.fgol.platform.graphics.ImageLoader;
import com.fgol.platform.graphics.fgolImage;
import com.fgol.platform.system.Host;
import java.io.File;
import java.io.FileOutputStream;
import java.io.RandomAccessFile;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;

/*
 * DEBUG_ONLY (texture fidelity check, Port\tools\gfx\README). For every PVR texture in the original res/raw:
 * ImageLoader.createImage (the port's loader) -> GdxRenderer.loadTexureFromImage (the port's upload, unchanged) ->
 * draw the texture 1:1 into an RGBA8 framebuffer, sampling at texel centres with NEAREST and blending off ->
 * glReadPixels -> <out>/<name>.rgba (rows in texture order, row 0 = first stored row). pvr_compare.py compares the
 * files with an independent decode of the shipped bytes.
 * Usage: TextureReadback <res/raw> <out dir> [fault]   fault: none | byteswap (planted: swap the bytes of every
 * 16-bit texel before upload) | texel (planted: flip one bit of the first texel byte)
 */
public final class TextureReadback extends ApplicationAdapter {
    private final File res, out;
    private final String fault;

    private TextureReadback(File res, File out, String fault) {
        this.res = res;
        this.out = out;
        this.fault = fault;
    }

    public static void main(String[] a) {
        Lwjgl3ApplicationConfiguration c = new Lwjgl3ApplicationConfiguration();
        c.setInitialVisible(false);
        c.setWindowedMode(64, 64);
        new Lwjgl3Application(new TextureReadback(new File(a[0]), new File(a[1]), a.length > 2 ? a[2] : "none"), c);
    }

    @Override
    public void create() {
        try {
            run();
        } catch (Exception e) {
            e.printStackTrace();
        }
        Gdx.app.exit();
    }

    // ------------------------------------------------------------------ sprite path check (fault "sprites[-plant]")

    private static final int T = 64; // synthetic texture size

    private static int texel(int i, int row) { // RGBA of stored texel (i, row): unique per texel, opaque
        return ((i * 4) << 24) | ((row * 4) << 16) | ((((i * 7 + row * 13) & 255) | 1) << 8) | 255; // blue odd: never the grey clear colour
    }

    private static fgolImage synthetic(int resId, boolean point) {
        ByteBuffer b = BufferUtils.newByteBuffer(T * T * 4);
        for (int row = 0; row < T; row++)
            for (int i = 0; i < T; i++) {
                int c = texel(i, row); // bytes R, G, B, A in memory (BufferUtils buffers are native-order)
                b.put((byte) (c >>> 24)).put((byte) (c >>> 16)).put((byte) (c >>> 8)).put((byte) c);
            }
        b.flip();
        fgolImage img = new fgolImage(b, resId);
        img.origWidth = T;
        img.origHeight = T;
        img.ooWidth = 1f / T;
        img.ooHeight = 1f / T;
        img.alpha = true;
        img.pixelFormat = GL20.GL_UNSIGNED_BYTE;
        img.compressedFormat = 32856; // GL_RGBA8_OES: raw texture
        img.pointSampling = point;
        img.strTextureFormat = "OGL8888";
        return img;
    }

    /**
     * Expected colour at window pixel (px, py) for a sprite drawn by the game at view (x, y) (y down), size (dw, dh),
     * from image region (u, v, w, h) of a T x T image whose stored row 0 is the image's bottom row (raw PVR data:
     * the renderer flips v), derived from the game's coordinate meaning, not from the renderer's code.
     */
    private static float[] expect(float px, float py, float scale, int viewH, int x, int y, int dw, int dh, int u, int v,
                                  int w, int h, int trans, boolean point) {
        float vx = (px + 0.5f) / scale, vyDown = viewH - (py + 0.5f) / scale;
        float lx = (vx - x) / dw, ly = (vyDown - y) / dh; // 0..1 across the sprite
        if (trans == 1 || trans == 6) lx = 1 - lx;
        if (trans == 2 || trans == 6) ly = 1 - ly;
        float cx = u + lx * w;            // image texel space, x right
        float cy = T - (v + ly * h);      // stored texel space (row 0 = bottom of the image)
        if (point) return rgba(texel(clamp((int) Math.floor(cx)), clamp((int) Math.floor(cy))));
        float sx = cx - 0.5f, sy = cy - 0.5f;
        int x0 = (int) Math.floor(sx), y0 = (int) Math.floor(sy);
        float fx = sx - x0, fy = sy - y0;
        float[] r = new float[4];
        float[] a = rgba(texel(clamp(x0), clamp(y0))), b2 = rgba(texel(clamp(x0 + 1), clamp(y0)));
        float[] c = rgba(texel(clamp(x0), clamp(y0 + 1))), d = rgba(texel(clamp(x0 + 1), clamp(y0 + 1)));
        for (int k = 0; k < 4; k++)
            r[k] = (a[k] * (1 - fx) + b2[k] * fx) * (1 - fy) + (c[k] * (1 - fx) + d[k] * fx) * fy;
        return r;
    }

    private static int clamp(int i) { return i < 0 ? 0 : (i >= T ? T - 1 : i); }

    private static float[] rgba(int c) {
        return new float[] {(c >>> 24) & 255, (c >>> 16) & 255, (c >>> 8) & 255, c & 255};
    }

    private void sprites(boolean plant) {
        int[][] cases = { // x, y, dw, dh, u, v, w, h, trans
            {10, 10, 20, 13, 5, 7, 20, 13, 0}, {40, 10, 20, 13, 5, 7, 20, 13, 1}, {70, 10, 20, 13, 5, 7, 20, 13, 2},
            {100, 10, 20, 13, 5, 7, 20, 13, 6}, {10, 60, 40, 26, 5, 7, 20, 13, 0}, {60, 60, 30, 20, 3, 30, 20, 13, 0},
            {120, 60, 64, 64, 0, 0, 64, 64, 0}, {200, 60, 17, 9, 40, 50, 17, 9, 1}};
        GdxRenderer renderer = new GdxRenderer();
        com.fgol.platform.graphics.glGraphics g = new com.fgol.platform.graphics.glGraphics();
        int total = 0, bad = 0, ties = 0;
        float worst = 0;
        for (int scale = 1; scale <= 2; scale++) {
            for (int pass = 0; pass < 2; pass++) {
                boolean point = pass == 0;
                fgolImage img = synthetic(400 + scale * 2 + pass, point);
                if (plant) img.origHeight = T - 1; // planted: wrong height -> wrong v flip
                int vw = 480, vh = 320, pw = vw * scale, ph = vh * scale;
                FrameBuffer fb = new FrameBuffer(com.badlogic.gdx.graphics.Pixmap.Format.RGBA8888, pw, ph, false);
                fb.begin();
                renderer.resize(pw, ph, vw, vh);
                com.fgol.platform.graphics.glGraphics.setCanvas(null);
                for (int[] c : cases) g.drawRegionStretched(img, c[4], c[5], c[6], c[7], c[8], c[0], c[1], c[2], c[3]);
                renderer.render(com.fgol.platform.graphics.glGraphics.drawList);
                ByteBuffer px = BufferUtils.newByteBuffer(pw * ph * 4);
                Gdx.gl20.glPixelStorei(GL20.GL_PACK_ALIGNMENT, 1);
                Gdx.gl20.glReadPixels(0, 0, pw, ph, GL20.GL_RGBA, GL20.GL_UNSIGNED_BYTE, px);
                fb.end();
                fb.dispose();
                for (int[] c : cases) {
                    // interior pixels only (one pixel in from every edge: the rectangle edge rule is checked by the
                    // coverage count below)
                    int caseBad = 0; float caseWorst = 0;
                    int x0 = c[0] * scale + 1, x1 = (c[0] + c[2]) * scale - 2;
                    int yTop = vh * scale - c[1] * scale - 2, yBot = vh * scale - (c[1] + c[3]) * scale + 1;
                    for (int py = yBot; py <= yTop; py++) {
                        for (int pxx = x0; pxx <= x1; pxx++) {
                            float[] e = expect(pxx, py, scale, vh, c[0], c[1], c[2], c[3], c[4], c[5], c[6], c[7], c[8], point);
                            int o = (py * pw + pxx) * 4;
                            float d = 0;
                            for (int k = 0; k < 4; k++) d = Math.max(d, Math.abs((px.get(o + k) & 255) - e[k]));
                            if (point && d > 0) {
                                // a pixel centre exactly on a texel boundary may take either neighbour (GL leaves the
                                // tie to the implementation): accept the other texel only in that case
                                for (float ox = -1e-3f; ox <= 1e-3f; ox += 2e-3f)
                                    for (float oy = -1e-3f; oy <= 1e-3f; oy += 2e-3f) {
                                        float[] e2 = expect(pxx + ox * scale, py + oy * scale, scale, vh, c[0], c[1], c[2], c[3], c[4], c[5], c[6], c[7], c[8], true);
                                        float d2 = 0;
                                        for (int k = 0; k < 4; k++) d2 = Math.max(d2, Math.abs((px.get(o + k) & 255) - e2[k]));
                                        if (d2 == 0) { d = 0; ties++; }
                                    }
                            }
                            total++;
                            worst = Math.max(worst, d);
                            if (d > (point ? 0 : 1.0f)) {
                                caseBad++; caseWorst = Math.max(caseWorst, d);
                                if (bad < 0) System.out.println("MISMATCH scale " + scale + (point ? " nearest" : " linear") + " case " + java.util.Arrays.toString(c) + " pixel " + pxx + "," + py + " diff " + d);
                                bad++;
                            }
                        }
                    }
                    if (caseBad > 0) System.out.println("case scale " + scale + (point ? " nearest " : " linear ") + java.util.Arrays.toString(c) + ": " + caseBad + " pixels differ, worst " + caseWorst);
                    // coverage: pixels of the sprite rectangle that are not the grey clear colour
                    int covered = 0;
                    for (int py = vh * scale - (c[1] + c[3]) * scale; py < vh * scale - c[1] * scale; py++)
                        for (int pxx = c[0] * scale; pxx < (c[0] + c[2]) * scale; pxx++) {
                            int o = (py * pw + pxx) * 4;
                            if (!((px.get(o) & 255) == 128 && (px.get(o + 1) & 255) == 128 && (px.get(o + 3) & 255) == 255
                                    && (px.get(o + 2) & 255) == 128)) covered++;
                        }
                    int want = c[2] * scale * c[3] * scale;
                    if (covered != want && (covered < want - 2)) {
                        System.out.println("COVERAGE scale " + scale + " case " + java.util.Arrays.toString(c) + " " + covered + " / " + want);
                        bad++;
                    }
                }
            }
        }
        System.out.println("sprite path: " + (total - bad) + " / " + total + " interior pixels as expected (" + ties + " at exact texel-boundary ties), worst difference " + worst
                + (plant ? " (planted fault: wrong image height)" : ""));
    }

    private void run() throws Exception {
        if (fault.startsWith("sprites")) {
            sprites(fault.endsWith("-plant"));
            return;
        }
        out.mkdirs();
        Host.resourceDir = res;
        GdxRenderer renderer = new GdxRenderer();
        Method upload = GdxRenderer.class.getDeclaredMethod("loadTexureFromImage", fgolImage.class);
        upload.setAccessible(true);
        ShaderProgram sp = new ShaderProgram(
                "attribute vec2 a_position; void main() { gl_Position = vec4(a_position, 0.0, 1.0); }",
                "#ifdef GL_ES\nprecision highp float;\n#endif\nuniform sampler2D u_tex; uniform vec2 u_size;\n"
                        + "void main() { gl_FragColor = texture2D(u_tex, gl_FragCoord.xy / u_size); }");
        if (!sp.isCompiled()) throw new IllegalStateException(sp.getLog());
        Mesh quad = new Mesh(true, 6, 0, new VertexAttribute(1, 2, "a_position"));
        quad.setVertices(new float[] {-1, -1, 1, -1, 1, 1, -1, -1, 1, 1, -1, 1});
        int n = 0;
        File[] files = res.listFiles();
        java.util.Arrays.sort(files);
        for (File f : files) {
            if (!isPvr(f)) continue;
            String name = f.getName();
            String base = name.substring(0, name.indexOf('.'));
            fgolImage img = ImageLoader.createImage("/" + base + ".x"); // the game's names start with "/"
            if (img == null) {
                System.out.println(name + "\tLOAD_FAILED");
                continue;
            }
            plant(img);
            int tex = (Integer) upload.invoke(renderer, img);
            if (tex == -1) {
                System.out.println(name + "\tUPLOAD_FAILED");
                continue;
            }
            int w = img.getWidth(), h = img.getHeight();
            // the framebuffer first: creating it binds its own colour texture to unit 0
            FrameBuffer fb = new FrameBuffer(com.badlogic.gdx.graphics.Pixmap.Format.RGBA8888, w, h, false);
            Gdx.gl20.glActiveTexture(GL20.GL_TEXTURE0);
            Gdx.gl20.glBindTexture(GL20.GL_TEXTURE_2D, tex);
            // read-back only: NEAREST so every fragment returns exactly one texel (filtering is checked separately)
            Gdx.gl20.glTexParameteri(GL20.GL_TEXTURE_2D, GL20.GL_TEXTURE_MIN_FILTER, GL20.GL_NEAREST);
            Gdx.gl20.glTexParameteri(GL20.GL_TEXTURE_2D, GL20.GL_TEXTURE_MAG_FILTER, GL20.GL_NEAREST);
            fb.begin();
            Gdx.gl20.glViewport(0, 0, w, h);
            Gdx.gl20.glDisable(GL20.GL_BLEND);
            Gdx.gl20.glDisable(GL20.GL_DITHER);
            sp.bind();
            sp.setUniformi("u_tex", 0);
            sp.setUniformf("u_size", w, h);
            quad.render(sp, GL20.GL_TRIANGLES);
            ByteBuffer px = BufferUtils.newByteBuffer(w * h * 4);
            Gdx.gl20.glPixelStorei(GL20.GL_PACK_ALIGNMENT, 1);
            Gdx.gl20.glReadPixels(0, 0, w, h, GL20.GL_RGBA, GL20.GL_UNSIGNED_BYTE, px);
            fb.end();
            fb.dispose();
            Gdx.gl20.glDeleteTexture(tex);
            byte[] b = new byte[w * h * 4];
            px.get(b);
            FileOutputStream o = new FileOutputStream(new File(out, base + ".rgba"));
            o.write(b);
            o.close();
            System.out.println(name + "\t" + w + "x" + h + "\t" + img.strTextureFormat + "\tpointSampling=" + img.pointSampling);
            n++;
        }
        System.out.println("read back " + n + " textures (fault=" + fault + ")");
    }

    private void plant(fgolImage img) {
        if ("none".equals(fault)) return;
        ByteBuffer b = (ByteBuffer) img.compressedTexture;
        if ("byteswap".equals(fault) && img.pixelFormat != GL20.GL_UNSIGNED_BYTE) {
            for (int i = b.position(); i + 1 < b.limit(); i += 2) {
                byte t = b.get(i);
                b.put(i, b.get(i + 1));
                b.put(i + 1, t);
            }
        } else if ("texel".equals(fault)) {
            b.put(b.position(), (byte) (b.get(b.position()) ^ 0x10));
        }
    }

    private static boolean isPvr(File f) {
        try (RandomAccessFile r = new RandomAccessFile(f, "r")) {
            if (r.length() < 52) return false;
            byte[] tag = new byte[4];
            r.seek(44);
            r.readFully(tag);
            return tag[0] == 'P' && tag[1] == 'V' && tag[2] == 'R' && tag[3] == '!';
        } catch (Exception e) {
            return false;
        }
    }
}
