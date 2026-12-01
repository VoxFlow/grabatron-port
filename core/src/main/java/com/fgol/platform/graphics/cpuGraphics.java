package com.fgol.platform.graphics;

/*
 * STAGE-1 STAND-IN (PLATFORM_ADAPTER, COMPAT_DEBT D1).
 * Public surface copied from the original com.fgol.platform.graphics.cpuGraphics (Android 1.5.5),
 * which drew into an android.graphics.Canvas. State-only methods are kept as in the original;
 * drawing methods inherit the empty fgolGraphics bodies until the backend exists (stage 4).
 */
public class cpuGraphics extends fgolGraphics {
    public static cpuGraphics instance;
    private int x0 = 0;
    private int y0 = 0;
    private int color = 16777215; // as in the original
    private int clip_x = 0;
    private int clip_y = 0;
    private int clip_w = 480;
    private int clip_h = 320;

    @Override
    public int getClipHeight() {
        return this.clip_h;
    }

    @Override
    public int getClipWidth() {
        return this.clip_w;
    }

    @Override
    public int getClipX() {
        return this.clip_x;
    }

    @Override
    public int getClipY() {
        return this.clip_y;
    }

    @Override
    public int getColor() {
        return this.color;
    }

    @Override
    public int getTranslateX() {
        return this.x0;
    }

    @Override
    public int getTranslateY() {
        return this.y0;
    }

    @Override
    public void setClip(int x, int y, int width, int height) {
        this.clip_x = x;
        this.clip_y = y;
        this.clip_w = width;
        this.clip_h = height;
    }

    @Override
    public void setColor(int RGB) {
        this.color = RGB;
    }

    public void setColor(int red, int green, int blue) {
        setColor(((red & 255) << 16) | ((green & 255) << 8) | (blue & 255));
    }

    @Override
    public void translate(int x, int y) {
        this.x0 = x;
        this.y0 = y;
    }
}
