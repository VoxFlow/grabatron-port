package com.fgol.lib.gfx;

import com.fgol.platform.graphics.cpuGraphics; // needed by a merged method (repairs\merge_journal.tsv)
import com.fgol.platform.graphics.fgolCanvas;
import com.fgol.platform.graphics.fgolGraphics;
import com.fgol.platform.graphics.fgolImage;
import com.fgol.platform.system.Host;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public abstract class BaseScreen extends fgolCanvas {
    public static ClipRect visibleRect = new ClipRect(0, 0, 480, 320);
    private static int cMaxRectStack = 5;
    private static ClipRect[] rectStack = new ClipRect[cMaxRectStack];
    private static int rectStackTop = 0;
    public static int fp_sx = 65536;
    public static int fp_sy = 65536;
    public static int frameNumber = 0;
    public static boolean takingScreenshot = false;
    public static boolean userHideFPS = false;

    public abstract void paintScreen(fgolGraphics fgolgraphics);

    public BaseScreen() {
        for (int i = 0; i < rectStack.length; i++) {
            rectStack[i] = new ClipRect(0, 0, displayWidth, displayHeight);
        }
    }

    public static void setDefaultRes(int w, int h) {
        fp_sx = (int) ((((long) (displayWidth << 16)) << 16) / ((long) (w << 16)));
        fp_sy = (int) ((((long) (displayHeight << 16)) << 16) / ((long) (h << 16)));
    }

    public static int getScaledX(int x) {
        int fp_nx = (int) ((((long) fp_sx) * ((long) (x << 16))) >> 16);
        return fp_nx >> 16;
    }

    public static int getScaledY(int y) {
        int fp_ny = (int) ((((long) fp_sy) * ((long) (y << 16))) >> 16);
        return fp_ny >> 16;
    }

    /* MERGED from vineflower: bytecode fingerprint matches (tools/merge_methods.py) */
   public static void pushVisibleRect(ClipRect var0) {
      rectStack[rectStackTop].x0 = visibleRect.x0;
      rectStack[rectStackTop].y0 = visibleRect.y0;
      rectStack[rectStackTop].w = visibleRect.w;
      rectStack[rectStackTop].h = visibleRect.h;
      int var2 = var0.x0 + var0.w;
      int var4 = var0.y0 + var0.h;
      int var5 = visibleRect.x0 + visibleRect.w;
      int var3 = visibleRect.y0 + visibleRect.h;
      ClipRect var6 = visibleRect;
      short var1;
      if (var0.x0 > visibleRect.x0) {
         var1 = var0.x0;
      } else {
         var1 = visibleRect.x0;
      }

      var6.x0 = var1;
      var6 = visibleRect;
      if (var0.y0 > visibleRect.y0) {
         var1 = var0.y0;
      } else {
         var1 = visibleRect.y0;
      }

      var6.y0 = var1;
      var0 = visibleRect;
      if (var2 >= var5) {
         var2 = var5;
      }

      var0.w = (short)(var2 - visibleRect.x0);
      var0 = visibleRect;
      if (var4 < var3) {
         var2 = var4;
      } else {
         var2 = var3;
      }

      var0.h = (short)(var2 - visibleRect.y0);
      rectStackTop++;
   }

    public static void popVisibleRect() {
        if (rectStackTop > 0) {
            rectStackTop--;
            visibleRect.x0 = rectStack[rectStackTop].x0;
            visibleRect.y0 = rectStack[rectStackTop].y0;
            visibleRect.w = rectStack[rectStackTop].w;
            visibleRect.h = rectStack[rectStackTop].h;
        }
    }

    public static void clearVisibleRect() {
        while (rectStackTop > 0) {
            popVisibleRect();
        }
    }

    @Override // com.fgol.platform.graphics.fgolCanvas
    public void sizeChanged(int w, int h) {
        super.sizeChanged(w, h);
        visibleRect.w = (short) w;
        visibleRect.h = (short) h;
        setDefaultRes(480, 320);
    }

    @Override // com.fgol.platform.graphics.fgolCanvas
    public final void paint(fgolGraphics g) {
        if (Host.loaded && !takingScreenshot) {
            clearVisibleRect();
            try {
                paintScreen(g);
            } catch (Exception e) {
                e.printStackTrace();
            }
            frameNumber++;
        }
    }

    /* MERGED from cfr: bytecode fingerprint matches (tools/merge_methods.py) */
    public fgolImage takeScreenShot() {
        cpuGraphics cpuGraphics2;
        fgolImage fgolImage2;
        block8: {
            block7: {
                try {
                    takingScreenshot = true;
                    fgolImage2 = fgolImage.createImage(displayWidth, displayHeight);
                    if (fgolImage2 != null) break block7;
                }
                catch (Exception exception) {
                    takingScreenshot = false;
                    return null;
                }
                takingScreenshot = false;
                return null;
            }
            cpuGraphics2 = fgolImage2.getGraphics();
            if (cpuGraphics2 != null) break block8;
            takingScreenshot = false;
            return null;
        }
        this.paintScreen(cpuGraphics2);
        takingScreenshot = false;
        return fgolImage2;
    }
}
