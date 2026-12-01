package com.fgol.platform.graphics.primitives;

import com.fgol.platform.graphics.fgolImage;

/* Recovered from Android 1.5.5 (classes.dex, jadx --no-replace-consts); unchanged. Pooled draw-list primitive filled by glGraphics, drawn by display.GdxRenderer. */
public class Sprite {
    public static final int TRANS_FLIP = 2;
    public static final int TRANS_MIRROR = 1;
    public static final int TRANS_MIRROR_ROT180 = 2;
    public static final int TRANS_MIRROR_ROT270 = 3;
    public static final int TRANS_MIRROR_ROT90 = 4;
    public static final int TRANS_NONE = 0;
    public static final int TRANS_ROT180 = 6;
    public static final int TRANS_ROT270 = 7;
    public static final int TRANS_ROT90 = 8;
    public int c;
    public int dh;
    public int dw;
    public int h;
    public fgolImage image;
    public int trans = 0;
    public int u;
    public int v;
    public int w;
    public int x;
    public int y;
}
