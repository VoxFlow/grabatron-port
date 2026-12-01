package com.fgol.platform.graphics;

import com.fgol.platform.graphics.primitives.BlendMode;
import com.fgol.platform.graphics.primitives.Line2D;
import com.fgol.platform.graphics.primitives.Sprite;
import com.fgol.platform.graphics.primitives.SpriteEx;
import com.fgol.platform.graphics.primitives.Triangle2D;
import com.fgol.platform.graphics.primitives.Triangle2DVertexColoured;
import java.util.Vector;

/*
 * Recovered from Android 1.5.5 (classes.dex, jadx --no-replace-consts); logic unchanged.
 * Changed: setCanvas(android.graphics.Canvas) is setCanvas(Object) (the original ignores the argument; callers pass
 * null), so the android.graphics.Canvas import is gone. The draw list is consumed by display.GdxRenderer, which
 * replaces SimpleGLRenderer / BatchGLRenderer.
 */
public class glGraphics extends fgolGraphics {
    public static final int cMaxBlendModes = 64;
    /**
     * PORT (INTENTIONAL_SHIPPED_BUG_CORRECTION, COMPAT_DEBT D11, owner report 2026-12-01): the shipped pool held 64
     * BlendMode entries per frame and silently dropped every setBlendMode after the 64th. In busy frames (crystal-trail
     * rings, rocket smoke and other particles interleaved, about one switch per particle) the remaining particles were
     * drawn with the wrong blending: additive images, which have black backgrounds (the "_16b" RGB565 pages have no
     * alpha), became black squares. 1024 entries, as the shipped sprite pools (cMaxSprites / cMaxSpriteExs).
     */
    public static final int cPortMaxBlendModes = 1024;
    public static final int cMaxLines = 512;
    public static final int cMaxSpriteExs = 1024;
    public static final int cMaxSprites = 1024;
    public static final int cMaxTriangles = 128;
    public static final int cMaxTrianglesVertexColoured = 128;
    public static glGraphics instance;
    private static BlendMode[] poolBlendModes;
    private static Line2D[] poolLines;
    private static SpriteEx[] poolSpriteExs;
    private static Sprite[] poolSprites;
    private static Triangle2D[] poolTriangles;
    private static Triangle2DVertexColoured[] poolTrianglesVertexColoured;
    public static Vector drawList = new Vector();
    private static int x0 = 0;
    private static int y0 = 0;
    private static int color = -1;
    private static int blend_color = -1;
    private static int clip_x = 0;
    private static int clip_y = 0;
    private static int clip_w = 480;
    private static int clip_h = 320;
    private static int nextSprite = 0;
    private static int nextLine = 0;
    private static int nextTriangle = 0;
    private static int nextTriangleVertexColoured = 0;
    private static int nextSpriteEx = 0;
    private static int nextBlendMode = 0;

    public glGraphics() {
        instance = this;
        allocateObjectPools();
    }

    public static final void setCanvas(Object canvas) {
        drawList.removeAllElements();
        drawList.ensureCapacity(256);
        nextSprite = 0;
        nextSpriteEx = 0;
        nextLine = 0;
        nextTriangle = 0;
        nextTriangleVertexColoured = 0;
        debugBlendRequests = 0; // DEBUG_ONLY (TestDriver log)
        nextBlendMode = 0;
    }

    /** DEBUG_ONLY: setBlendMode calls this frame (TestDriver log). */
    public static int debugBlendRequests;

    @Override // com.fgol.platform.graphics.fgolGraphics
    public final void clipRect(int x, int y, int width, int height) {
    }

    @Override // com.fgol.platform.graphics.fgolGraphics
    public final void drawImage(fgolImage img, int x, int y) {
        if (nextSprite < 1024) {
            Sprite[] spriteArr = poolSprites;
            int i = nextSprite;
            nextSprite = i + 1;
            Sprite spr = spriteArr[i];
            spr.image = img;
            spr.x = x;
            spr.y = y;
            spr.u = 0;
            spr.v = 0;
            int width = img.getWidth();
            spr.dw = width;
            spr.w = width;
            int height = img.getHeight();
            spr.dh = height;
            spr.h = height;
            spr.c = blend_color;
            drawList.add(spr);
        }
    }

    @Override // com.fgol.platform.graphics.fgolGraphics
    public final void drawLine(int x1, int y1, int x2, int y2) {
        if (nextLine < 512) {
            Line2D[] line2DArr = poolLines;
            int i = nextLine;
            nextLine = i + 1;
            Line2D line = line2DArr[i];
            line.x0 = x1;
            line.y0 = y1;
            line.x1 = x2;
            line.y1 = y2;
            line.colour = color;
            drawList.add(line);
        }
    }

    @Override // com.fgol.platform.graphics.fgolGraphics
    public final void drawRect(int x, int y, int width, int height) {
        drawLine(x, y, x + width, y);
        drawLine(x + width, y, x + width, y + height);
        drawLine(x + width, y + height, x, y + height);
        drawLine(x, y + height, x, y);
    }

    @Override // com.fgol.platform.graphics.fgolGraphics
    public final void drawRegion(fgolImage src, int x_src, int y_src, int width, int height, int transform, int x_dest, int y_dest) {
        if (nextSprite < 1024) {
            Sprite[] spriteArr = poolSprites;
            int i = nextSprite;
            nextSprite = i + 1;
            Sprite spr = spriteArr[i];
            spr.image = src;
            spr.x = x_dest;
            spr.y = y_dest;
            spr.u = x_src;
            spr.v = y_src;
            spr.dw = width;
            spr.w = width;
            spr.dh = height;
            spr.h = height;
            spr.trans = transform;
            spr.c = blend_color;
            drawList.add(spr);
        }
    }

    @Override // com.fgol.platform.graphics.fgolGraphics
    public final void drawRegionStretched(fgolImage src, int x_src, int y_src, int width, int height, int transform, int x_dest, int y_dest, int width_dest, int height_dest) {
        if (nextSprite < 1024) {
            Sprite[] spriteArr = poolSprites;
            int i = nextSprite;
            nextSprite = i + 1;
            Sprite spr = spriteArr[i];
            spr.image = src;
            spr.x = x_dest;
            spr.y = y_dest;
            spr.u = x_src;
            spr.v = y_src;
            spr.w = width;
            spr.h = height;
            spr.dw = width_dest;
            spr.dh = height_dest;
            spr.trans = transform;
            spr.c = blend_color;
            drawList.add(spr);
        }
    }

    @Override // com.fgol.platform.graphics.fgolGraphics
    public final void drawSpriteRotated(fgolImage src, int x_src, int y_src, int width, int height, int transform, int x_dest, int y_dest, int fp_zrot, int fp_scale) {
        if (nextSpriteEx < 1024) {
            SpriteEx[] spriteExArr = poolSpriteExs;
            int i = nextSpriteEx;
            nextSpriteEx = i + 1;
            SpriteEx spr = spriteExArr[i];
            spr.image = src;
            spr.x = x_dest;
            spr.y = y_dest;
            spr.u = x_src + 1;
            spr.v = y_src + 1;
            spr.w = width - 2;
            spr.h = height - 2;
            spr.r = fp_zrot;
            spr.s = fp_scale;
            spr.c = blend_color;
            spr.trans = transform;
            drawList.add(spr);
        }
    }

    @Override // com.fgol.platform.graphics.fgolGraphics
    public final void fillRect(int x, int y, int width, int height) {
        fillTriangle(x, y, x + width, y, x + width, y + height);
        fillTriangle(x, y + height, x, y, x + width, y + height);
    }

    @Override // com.fgol.platform.graphics.fgolGraphics
    public final void fillRectVertexColoured(int x, int y, int width, int height, int c0, int c1, int c2, int c3) {
        fillTriangleVertexColoured(x, y, x + width, y, x + width, y + height, c0, c1, c2);
        fillTriangleVertexColoured(x, y + height, x, y, x + width, y + height, c3, c0, c2);
    }

    @Override // com.fgol.platform.graphics.fgolGraphics
    public final void fillTriangle(int x1, int y1, int x2, int y2, int x3, int y3) {
        if (nextTriangle < 128) {
            Triangle2D[] triangle2DArr = poolTriangles;
            int i = nextTriangle;
            nextTriangle = i + 1;
            Triangle2D triangle = triangle2DArr[i];
            triangle.x0 = x1;
            triangle.y0 = y1;
            triangle.x1 = x2;
            triangle.y1 = y2;
            triangle.x2 = x3;
            triangle.y2 = y3;
            triangle.colour = color;
            drawList.add(triangle);
        }
    }

    public final void fillTriangleVertexColoured(int x1, int y1, int x2, int y2, int x3, int y3, int c0, int c1, int c2) {
        if (nextTriangleVertexColoured < 128) {
            Triangle2DVertexColoured[] triangle2DVertexColouredArr = poolTrianglesVertexColoured;
            int i = nextTriangleVertexColoured;
            nextTriangleVertexColoured = i + 1;
            Triangle2DVertexColoured triangle = triangle2DVertexColouredArr[i];
            triangle.x0 = x1;
            triangle.y0 = y1;
            triangle.x1 = x2;
            triangle.y1 = y2;
            triangle.x2 = x3;
            triangle.y2 = y3;
            triangle.c0 = c0;
            triangle.c1 = c1;
            triangle.c2 = c2;
            drawList.add(triangle);
        }
    }

    @Override // com.fgol.platform.graphics.fgolGraphics
    public final int getClipHeight() {
        return clip_h;
    }

    @Override // com.fgol.platform.graphics.fgolGraphics
    public final int getClipWidth() {
        return clip_w;
    }

    @Override // com.fgol.platform.graphics.fgolGraphics
    public final int getClipX() {
        return clip_x;
    }

    @Override // com.fgol.platform.graphics.fgolGraphics
    public final int getClipY() {
        return clip_y;
    }

    @Override // com.fgol.platform.graphics.fgolGraphics
    public final int getColor() {
        return color;
    }

    @Override // com.fgol.platform.graphics.fgolGraphics
    public final int getTranslateX() {
        return x0;
    }

    @Override // com.fgol.platform.graphics.fgolGraphics
    public final int getTranslateY() {
        return y0;
    }

    @Override // com.fgol.platform.graphics.fgolGraphics
    public final void setClip(int x, int y, int width, int height) {
        clip_x = x;
        clip_y = y;
        clip_w = width;
        clip_h = height;
    }

    @Override // com.fgol.platform.graphics.fgolGraphics
    public final void setColor(int RGB) {
        color = RGB;
    }

    @Override // com.fgol.platform.graphics.fgolGraphics
    public void setBlendColor(int ARGB) {
        blend_color = ARGB;
    }

    @Override // com.fgol.platform.graphics.fgolGraphics
    public int getBlendColor() {
        return blend_color;
    }

    @Override // com.fgol.platform.graphics.fgolGraphics
    public void setBlendMode(int blend_mode) {
        debugBlendRequests++;
        if (nextBlendMode < cPortMaxBlendModes) {
            BlendMode[] blendModeArr = poolBlendModes;
            int i = nextBlendMode;
            nextBlendMode = i + 1;
            BlendMode mode = blendModeArr[i];
            mode.blendMode = blend_mode;
            drawList.add(mode);
        }
    }

    public final void setColor(int red, int green, int blue) {
        setColor(((red & 255) << 16) | ((green & 255) << 8) | (blue & 255));
    }

    @Override // com.fgol.platform.graphics.fgolGraphics
    public final void translate(int x, int y) {
        x0 = x;
        y0 = y;
    }

    private static void allocateObjectPools() {
        poolSprites = new Sprite[1024];
        poolSpriteExs = new SpriteEx[1024];
        poolLines = new Line2D[512];
        poolTriangles = new Triangle2D[128];
        poolTrianglesVertexColoured = new Triangle2DVertexColoured[128];
        poolBlendModes = new BlendMode[cPortMaxBlendModes];
        for (int i = 0; i < 1024; i++) {
            poolSprites[i] = new Sprite();
        }
        for (int i2 = 0; i2 < 1024; i2++) {
            poolSpriteExs[i2] = new SpriteEx();
        }
        for (int i3 = 0; i3 < 512; i3++) {
            poolLines[i3] = new Line2D();
        }
        for (int i4 = 0; i4 < 128; i4++) {
            poolTriangles[i4] = new Triangle2D();
        }
        for (int i5 = 0; i5 < 128; i5++) {
            poolTrianglesVertexColoured[i5] = new Triangle2DVertexColoured();
        }
        for (int i6 = 0; i6 < cPortMaxBlendModes; i6++) {
            poolBlendModes[i6] = new BlendMode();
        }
    }

    private static Sprite getNextSprite() {
        if (nextSprite >= 1024) {
            return null;
        }
        Sprite[] spriteArr = poolSprites;
        int i = nextSprite;
        nextSprite = i + 1;
        return spriteArr[i];
    }

    private static SpriteEx getNextSpriteEx() {
        if (nextSpriteEx >= 1024) {
            return null;
        }
        SpriteEx[] spriteExArr = poolSpriteExs;
        int i = nextSpriteEx;
        nextSpriteEx = i + 1;
        return spriteExArr[i];
    }

    private static Line2D getNextLine2D() {
        if (nextLine >= 512) {
            return null;
        }
        Line2D[] line2DArr = poolLines;
        int i = nextLine;
        nextLine = i + 1;
        return line2DArr[i];
    }

    private static Triangle2D getNextTriangle2D() {
        if (nextTriangle >= 128) {
            return null;
        }
        Triangle2D[] triangle2DArr = poolTriangles;
        int i = nextTriangle;
        nextTriangle = i + 1;
        return triangle2DArr[i];
    }

    private static Triangle2DVertexColoured getNextTriangle2DVertexColoured() {
        if (nextTriangleVertexColoured >= 128) {
            return null;
        }
        Triangle2DVertexColoured[] triangle2DVertexColouredArr = poolTrianglesVertexColoured;
        int i = nextTriangleVertexColoured;
        nextTriangleVertexColoured = i + 1;
        return triangle2DVertexColouredArr[i];
    }

    private static BlendMode getNextBlendMode() {
        if (nextBlendMode >= cPortMaxBlendModes) {
            return null;
        }
        BlendMode[] blendModeArr = poolBlendModes;
        int i = nextBlendMode;
        nextBlendMode = i + 1;
        return blendModeArr[i];
    }
}
