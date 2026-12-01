package com.fgol.game;

import com.fgol.lib.gfx.BaseScreen;
import com.fgol.lib.gui.layout.TextLayout;
import com.fgol.lib.sys.FixedPoint;
import com.fgol.lib.sys.VecMath;
import com.fgol.platform.graphics.fgolGraphics;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
class DebugPrimitive {
    public static final int ePrimArrow = 3;
    public static final int ePrimCircle = 4;
    public static final int ePrimCross = 1;
    public static final int ePrimLine = 2;
    public static final int ePrimPoint = 0;
    public static final int ePrimRectAA = 5;
    public static final int ePrimRectRot = 6;
    public static final int ePrimText = 7;
    public static int[] tempPos = new int[2];
    public static int[] tempPos2 = new int[2];
    public int color;
    public int divisions;
    public int primType;
    public int r;
    public int rot;
    public int[] p0 = new int[2];
    public int[] p1 = new int[2];
    public String text = null;

    public void delete() {
        this.text = null;
    }

    private static DebugPrimitive allocate() {
        return new DebugPrimitive();
    }

    public void paint(fgolGraphics g) {
        switch (this.primType) {
            case 0:
                drawPoint(g);
                break;
            case 1:
                drawCross(g);
                break;
            case 2:
                drawLine(g);
                break;
            case 3:
                drawArrow(g);
                break;
            case 4:
                drawCircle(g);
                break;
            case 5:
                drawRectAA(g);
                break;
            case 6:
                drawRectRot(g);
                break;
            case 7:
                drawText(g);
                break;
        }
    }

    private void drawPoint(fgolGraphics g) {
        TiledLevel.worldToScreenPos(tempPos, this.p0);
        g.setColor(this.color);
        g.drawLine(tempPos[0] - this.r, tempPos[1], (tempPos[0] + this.r) - 1, tempPos[1]);
        g.drawLine(tempPos[0], tempPos[1] - this.r, tempPos[0], (tempPos[1] + this.r) - 1);
    }

    private void drawCross(fgolGraphics g) {
        TiledLevel.worldToScreenPos(tempPos, this.p0);
        TiledLevel.worldToScreenScale(tempPos2, this.p1);
        g.setColor(this.color);
        g.drawLine(tempPos[0] - tempPos2[0], tempPos[1], tempPos[0] + tempPos2[0], tempPos[1]);
        g.drawLine(tempPos[0], tempPos[1] - tempPos2[1], tempPos[0], tempPos[1] + tempPos2[1]);
    }

    private void drawLine(fgolGraphics g) {
        TiledLevel.worldToScreenPos(tempPos, this.p0);
        TiledLevel.worldToScreenPos(tempPos2, this.p1);
        g.setColor(this.color);
        g.drawLine(tempPos[0], tempPos[1], tempPos2[0], tempPos2[1]);
    }

    private void drawArrow(fgolGraphics g) {
        TiledLevel.worldToScreenPos(tempPos, this.p0);
        TiledLevel.worldToScreenPos(tempPos2, this.p1);
        g.setColor(this.color);
        g.drawLine(tempPos[0], tempPos[1], tempPos2[0], tempPos2[1]);
        tempPos[0] = this.p0[0] - this.p1[0];
        tempPos[1] = this.p0[1] - this.p1[1];
        VecMath.norm2d(tempPos, tempPos);
        if (tempPos[0] > -16 && tempPos[0] < 16 && tempPos[1] > -16 && tempPos[1] < 16) {
            tempPos[1] = 65536;
        }
        tempPos[0] = (int) ((((long) tempPos[0]) * ((long) this.r)) >> 16);
        tempPos[1] = (int) ((((long) tempPos[1]) * ((long) this.r)) >> 16);
        int dx = tempPos[0];
        int dy = tempPos[1];
        int px = tempPos2[0];
        int py = tempPos2[1];
        int fpCos = FixedPoint.sinLut(5505024);
        int fpSin = FixedPoint.sinLut(1310720);
        tempPos2[0] = (this.p1[0] + ((int) ((((long) dx) * ((long) fpCos)) >> 16))) - ((int) ((((long) dy) * ((long) fpSin)) >> 16));
        tempPos2[1] = this.p1[1] + ((int) ((((long) dx) * ((long) fpSin)) >> 16)) + ((int) ((((long) dy) * ((long) fpCos)) >> 16));
        TiledLevel.worldToScreenPos(tempPos, tempPos2);
        g.drawLine(px, py, tempPos[0], tempPos[1]);
        int fpPointAng = (-1310720) & 16777215;
        int fpCos2 = FixedPoint.sinLut(4194304 + fpPointAng);
        int fpSin2 = FixedPoint.sinLut(fpPointAng);
        tempPos2[0] = (this.p1[0] + ((int) ((((long) dx) * ((long) fpCos2)) >> 16))) - ((int) ((((long) dy) * ((long) fpSin2)) >> 16));
        tempPos2[1] = this.p1[1] + ((int) ((((long) dx) * ((long) fpSin2)) >> 16)) + ((int) ((((long) dy) * ((long) fpCos2)) >> 16));
        TiledLevel.worldToScreenPos(tempPos, tempPos2);
        g.drawLine(px, py, tempPos[0], tempPos[1]);
    }

    private void drawCircle(fgolGraphics g) {
        int ang = 0;
        int angStep = 16777216 / this.divisions;
        int oldX = 0;
        int oldY = 0;
        int firstX = 0;
        int firstY = 0;
        g.setColor(this.color);
        for (int i = 0; i < this.divisions; i++) {
            tempPos2[0] = this.p0[0] + ((int) ((((long) this.r) * ((long) FixedPoint.sinLut(4194304 + ang))) >> 16));
            tempPos2[1] = this.p0[1] + ((int) ((((long) this.r) * ((long) FixedPoint.sinLut(ang))) >> 16));
            TiledLevel.worldToScreenPos(tempPos, tempPos2);
            if (i > 0) {
                g.drawLine(tempPos[0], tempPos[1], oldX, oldY);
            } else {
                firstX = tempPos[0];
                firstY = tempPos[1];
            }
            oldX = tempPos[0];
            oldY = tempPos[1];
            ang = (ang + angStep) & 16777215;
        }
        g.drawLine(firstX, firstY, oldX, oldY);
    }

    private void drawRectAA(fgolGraphics g) {
        TiledLevel.worldToScreenPos(tempPos, this.p0);
        TiledLevel.worldToScreenScale(tempPos2, this.p1);
        g.setColor(this.color);
        int x0 = tempPos[0];
        int x1 = x0 + tempPos2[0];
        int y0 = tempPos[1];
        int y1 = y0 + tempPos2[1];
        g.drawLine(x0, y0, x1, y0);
        g.drawLine(x0, y1, x1, y1);
        g.drawLine(x0, y0, x0, y1);
        g.drawLine(x1, y0, x1, y1);
    }

    private void drawRectRot(fgolGraphics g) {
        TiledLevel.worldToScreenPos(tempPos, this.p0);
        TiledLevel.worldToScreenScale(tempPos2, this.p1);
        g.setColor(this.color);
        int fpCos = FixedPoint.sinLut(this.rot + 4194304);
        int fpSin = FixedPoint.sinLut(this.rot);
        int cx = tempPos[0];
        int cy = tempPos[1];
        int rx = tempPos2[0] >> 1;
        int ry = tempPos2[1] >> 1;
        int tlx = (((int) ((((long) (-rx)) * ((long) fpCos)) >> 16)) + cx) - ((int) ((((long) (-ry)) * ((long) fpSin)) >> 16));
        int tly = ((int) ((((long) (-rx)) * ((long) fpSin)) >> 16)) + cy + ((int) ((((long) (-ry)) * ((long) fpCos)) >> 16));
        int trx = (((int) ((((long) rx) * ((long) fpCos)) >> 16)) + cx) - ((int) ((((long) (-ry)) * ((long) fpSin)) >> 16));
        int _try = ((int) ((((long) rx) * ((long) fpSin)) >> 16)) + cy + ((int) ((((long) (-ry)) * ((long) fpCos)) >> 16));
        int blx = (((int) ((((long) (-rx)) * ((long) fpCos)) >> 16)) + cx) - ((int) ((((long) ry) * ((long) fpSin)) >> 16));
        int bly = ((int) ((((long) (-rx)) * ((long) fpSin)) >> 16)) + cy + ((int) ((((long) ry) * ((long) fpCos)) >> 16));
        int brx = (((int) ((((long) rx) * ((long) fpCos)) >> 16)) + cx) - ((int) ((((long) ry) * ((long) fpSin)) >> 16));
        int bry = ((int) ((((long) rx) * ((long) fpSin)) >> 16)) + cy + ((int) ((((long) ry) * ((long) fpCos)) >> 16));
        g.drawLine(tlx, tly, trx, _try);
        g.drawLine(blx, bly, brx, bry);
        g.drawLine(tlx, tly, blx, bly);
        g.drawLine(trx, _try, brx, bry);
    }

    private void drawText(fgolGraphics g) {
        TiledLevel.worldToScreenPos(tempPos, this.p0);
        TextLayout tl = new TextLayout();
        tl.iLayoutFlags = 0;
        tl.clearText();
        tl.clipRect.x0 = (short) tempPos[0];
        tl.clipRect.y0 = (short) tempPos[1];
        tl.clipRect.w = (short) (BaseScreen.displayWidth >> 1);
        tl.clipRect.h = (short) (BaseScreen.displayHeight >> 1);
        tl.formatText(FrontEnd.fontSmall, this.text);
        tl.layout();
        tl.paint(g);
    }

    public static DebugPrimitive CreatePoint(int[] _p0, int _r, int _color) {
        DebugPrimitive p = allocate();
        p.primType = 0;
        p.p0[0] = _p0[0];
        p.p0[1] = _p0[1];
        p.r = _r;
        p.color = _color;
        return p;
    }

    public static DebugPrimitive CreateCross(int[] _p0, int _r, int _color) {
        DebugPrimitive p = allocate();
        p.primType = 1;
        p.p0[0] = _p0[0];
        p.p0[1] = _p0[1];
        p.p1[0] = _r;
        p.p1[1] = _r;
        p.color = _color;
        return p;
    }

    public static DebugPrimitive CreateLine(int[] _p0, int[] _p1, int _color) {
        DebugPrimitive p = allocate();
        p.primType = 2;
        p.p0[0] = _p0[0];
        p.p0[1] = _p0[1];
        p.p1[0] = _p1[0];
        p.p1[1] = _p1[1];
        p.color = _color;
        return p;
    }

    public static DebugPrimitive CreateArrow(int[] _p0, int[] _p1, int headLength, int _color) {
        DebugPrimitive p = allocate();
        p.primType = 3;
        p.p0[0] = _p0[0];
        p.p0[1] = _p0[1];
        p.p1[0] = _p1[0];
        p.p1[1] = _p1[1];
        p.r = headLength;
        p.color = _color;
        return p;
    }

    public static DebugPrimitive CreateCircle(int[] _p0, int _r, int _divisions, int _color) {
        DebugPrimitive p = allocate();
        p.primType = 4;
        p.p0[0] = _p0[0];
        p.p0[1] = _p0[1];
        p.r = _r;
        p.divisions = _divisions;
        p.color = _color;
        return p;
    }

    public static DebugPrimitive CreateRectAA(int[] rect, int _color) {
        DebugPrimitive p = allocate();
        p.primType = 5;
        p.p0[0] = rect[0];
        p.p0[1] = rect[1];
        p.p1[0] = rect[2];
        p.p1[1] = rect[3];
        p.color = _color;
        return p;
    }

    public static DebugPrimitive CreateRectRot(int[] centre, int[] dimensions, int _rot, int _color) {
        DebugPrimitive p = allocate();
        p.primType = 6;
        p.p0[0] = centre[0];
        p.p0[1] = centre[1];
        p.p1[0] = dimensions[0];
        p.p1[1] = dimensions[1];
        p.rot = _rot;
        p.color = _color;
        return p;
    }

    public static DebugPrimitive CreateText(int[] _p0, String _text) {
        DebugPrimitive p = allocate();
        p.primType = 7;
        p.p0[0] = _p0[0];
        p.p0[1] = _p0[1];
        p.text = _text;
        return p;
    }
}
