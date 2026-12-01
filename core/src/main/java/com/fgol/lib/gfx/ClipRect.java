package com.fgol.lib.gfx;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class ClipRect {
    public short h;
    public short w;
    public short x0;
    public short y0;

    public ClipRect(int _x0, int _y0, int _w, int _h) {
        this.x0 = (short) _x0;
        this.y0 = (short) _y0;
        this.w = (short) _w;
        this.h = (short) _h;
    }

    public void translate(ClipRect other) {
        this.x0 = (short) (this.x0 + other.x0);
        this.y0 = (short) (this.y0 + other.y0);
    }

    public void untranslate(ClipRect other) {
        this.x0 = (short) (this.x0 - other.x0);
        this.y0 = (short) (this.y0 - other.y0);
    }

    public boolean isOver(int x, int y) {
        return x >= this.x0 && x < this.x0 + this.w && y >= this.y0 && y < this.y0 + this.h;
    }
}
