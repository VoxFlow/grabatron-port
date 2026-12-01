package com.fgol.port;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.badlogic.gdx.utils.ScreenUtils;
import com.fgol.platform.display.GdxRenderer;
import com.fgol.platform.display.HdTextures;
import com.fgol.platform.graphics.primitives.BlendMode;
import com.fgol.platform.graphics.primitives.Sprite;
import com.fgol.platform.graphics.primitives.SpriteEx;
import com.fgol.platform.system.Host;
import java.io.File;
import java.io.PrintWriter;
import java.nio.ByteBuffer;
import java.util.Vector;

/*
 * NEW, DEBUG_ONLY (debug keys, controls.properties debug.keys=true; F9). Saves the frame just drawn: a screenshot (alpha
 * forced opaque, as the screen shows it) and every sprite of the draw list with the blend mode the renderer used for it
 * (it starts each frame in normal, 0, and follows the BlendMode entries), its colour, image, crop and HD replacement.
 * Files: <saves>/debug/snapshot_<time>.png and .tsv. Not used in normal play.
 */
final class DebugSnapshot {
    private DebugSnapshot() { }

    static String write(File saveDir, Vector drawList, GdxRenderer r) {
        File dir = new File(saveDir, "debug");
        dir.mkdirs();
        String stamp = new java.text.SimpleDateFormat("yyyyMMdd_HHmmss_SSS").format(new java.util.Date());
        File png = new File(dir, "snapshot_" + stamp + ".png"), tsv = new File(dir, "snapshot_" + stamp + ".tsv");
        try {
            int w = Gdx.graphics.getBackBufferWidth(), h = Gdx.graphics.getBackBufferHeight();
            Pixmap pm = ScreenUtils.getFrameBufferPixmap(0, 0, w, h);
            ByteBuffer px = pm.getPixels();
            for (int i = 3; i < px.limit(); i += 4) px.put(i, (byte) 0xFF);
            Pixmap flipped = new Pixmap(w, h, pm.getFormat());
            for (int y = 0; y < h; y++) flipped.drawPixmap(pm, 0, y, 0, h - 1 - y, w, 1);
            PixmapIO.writePNG(new FileHandle(png), flipped);
            pm.dispose();
            flipped.dispose();

            PrintWriter out = new PrintWriter(tsv, "UTF-8");
            out.println("# hd=" + HdTextures.active() + " view scale " + r.scaleX() + "x" + r.scaleY());
            out.println("i\ttype\tblend\tcolour\tres\tu\tv\tw\th\tx\ty\tscale\trot\ttrans\thd");
            int blend = 0;
            float sx = r.scaleX(), sy = r.scaleY();
            for (int i = 0; i < drawList.size(); i++) {
                Object o = drawList.elementAt(i);
                if (o instanceof BlendMode) {
                    blend = ((BlendMode) o).blendMode;
                    out.println(i + "\tblendMode\t" + blend);
                } else if (o instanceof SpriteEx) {
                    SpriteEx s = (SpriteEx) o;
                    out.println(i + "\tspriteEx\t" + blend + "\t" + Integer.toHexString(s.c) + "\t" + Host.resourceName(s.image.resourceID)
                            + "\t" + s.u + "\t" + s.v + "\t" + s.w + "\t" + s.h + "\t" + (int) (s.x * sx) + "\t" + (int) (s.y * sy)
                            + "\t" + s.s + "\t" + s.r + "\t" + s.trans + "\t" + HdTextures.describe(s.image, s.u, s.v, s.w, s.h));
                } else if (o instanceof Sprite) {
                    Sprite s = (Sprite) o;
                    out.println(i + "\tsprite\t" + blend + "\t" + Integer.toHexString(s.c) + "\t" + Host.resourceName(s.image.resourceID)
                            + "\t" + s.u + "\t" + s.v + "\t" + s.w + "\t" + s.h + "\t" + (int) (s.x * sx) + "\t" + (int) (s.y * sy)
                            + "\t\t\t" + s.trans + "\t" + HdTextures.describe(s.image, s.u, s.v, s.w, s.h));
                } else if (o != null) {
                    out.println(i + "\t" + o.getClass().getSimpleName() + "\t" + blend);
                }
            }
            out.close();
            return png.getName();
        } catch (Exception e) {
            System.err.println("debug snapshot: " + e);
            return null;
        }
    }
}
