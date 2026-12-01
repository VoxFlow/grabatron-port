package com.fgol.game;

import com.fgol.lib.gfx.ClipRect;
import com.fgol.lib.gui.BitmapFont;
import com.fgol.lib.gui.image.TextLayoutImage;
import com.fgol.platform.graphics.fgolGraphics;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
class WorldText {
    private static final int cLayoutCacheSize = 16;
    private static final int cLayoutCacheSizeMask = 15;
    private static final int cPoolSize = 20;
    private static int nextLayoutCacheIndex;
    public short clipRectX0;
    public short clipRectY0;
    public int col;
    public boolean fixedPos;
    public boolean flashing;
    public TextLayoutImage textScore;
    public int time;
    public int x;
    public int y;
    private static WorldText[] pool = new WorldText[20];
    private static TextLayoutImage[] layoutCache = new TextLayoutImage[16];
    private static String[] layoutCacheStrings = new String[16];
    private boolean available = true;
    public int ach = -1;
    public int cFadeBegin = 131072;
    public int cFadeEnd = this.cFadeBegin + 65536;
    public int cBlinkBegin = 13107;
    public int cBlinkEnd = this.cBlinkBegin + 65536;
    public boolean switchBlink = false;

    private WorldText() {
    }

    public static void initPools() {
        for (int i = 0; i < 20; i++) {
            pool[i] = new WorldText();
        }
        for (int i2 = 0; i2 < 16; i2++) {
            layoutCache[i2] = null;
            layoutCacheStrings[i2] = null;
        }
        nextLayoutCacheIndex = 0;
    }

    private static WorldText allocate() {
        for (int i = 0; i < 20; i++) {
            WorldText wt = pool[i];
            if (wt.available) {
                wt.available = false;
                return wt;
            }
        }
        return new WorldText();
    }

    public void free() {
        this.textScore = null;
        this.available = true;
    }

    public static WorldText create(BitmapFont font, String text, int _col, int _x, int _y, boolean _fixedPos, boolean _flashing, int _ach, int scale) {
        WorldText wt = allocate();
        wt.reset();
        wt.init(font, text, _col, _x, _y, _fixedPos, _flashing, _ach, scale);
        return wt;
    }

    public static WorldText create(BitmapFont font, String text, int _col, int _x, int _y, boolean _fixedPos, boolean _flashing, int _ach) {
        WorldText wt = allocate();
        wt.reset();
        wt.init(font, text, _col, _x, _y, _fixedPos, _flashing, _ach, 65536);
        return wt;
    }

    private void reset() {
        this.ach = -1;
        this.y = -1;
        this.x = -1;
        this.time = -1;
        this.switchBlink = false;
    }

    private void init(BitmapFont font, String text, int _col, int _x, int _y, boolean _fixedPos, boolean _flashing, int _ach, int scale) {
        this.textScore = findTextLayoutImage(text);
        if (this.textScore == null) {
            this.textScore = new TextLayoutImage(129, font, text, scale);
            layoutCache[nextLayoutCacheIndex] = this.textScore;
            String[] strArr = layoutCacheStrings;
            int i = nextLayoutCacheIndex;
            nextLayoutCacheIndex = i + 1;
            strArr[i] = text;
            nextLayoutCacheIndex &= 15;
        }
        this.textScore.layout();
        this.col = _col;
        this.x = _x;
        this.y = _y;
        this.fixedPos = _fixedPos;
        this.flashing = _flashing;
        this.ach = _ach;
        if (this.fixedPos) {
            this.clipRectX0 = (short) (_x - (this.textScore.clipRect.w / 2));
            this.clipRectY0 = (short) (_y - (this.textScore.clipRect.h / 2));
        }
    }

    private TextLayoutImage findTextLayoutImage(String str) {
        String cstr;
        if (str == null) {
            return null;
        }
        for (int i = 0; i < 16 && (cstr = layoutCacheStrings[i]) != null; i++) {
            if (cstr == str) {
                return layoutCache[i];
            }
            if (cstr.equals(str)) {
                return layoutCache[i];
            }
        }
        return null;
    }

    public void process() {
        this.time += GameApp.fp_deltatime;
        this.y--;
    }

    public void paint(fgolGraphics g) {
        if (this.flashing) {
            int t = GameScreen.game.gameTime;
            if ((t & 160) < 80) {
                return;
            }
        }
        if (this.ach < 41) {
        }
        if (this.fixedPos) {
            this.textScore.clipRect.x0 = this.clipRectX0;
            this.textScore.clipRect.y0 = this.clipRectY0;
        } else {
            ClipRect clipRect = this.textScore.clipRect;
            TiledLevel tiledLevel = GameScreen.tiledLevel;
            clipRect.x0 = (short) ((TiledLevel.m_x + this.x) - (this.textScore.clipRect.w / 2));
            ClipRect clipRect2 = this.textScore.clipRect;
            TiledLevel tiledLevel2 = GameScreen.tiledLevel;
            clipRect2.y0 = (short) ((TiledLevel.m_y + this.y) - (this.textScore.clipRect.h / 2));
        }
        int alpha = 191;
        if (this.time > this.cFadeBegin) {
            int fade = 65536 - ((int) ((((long) (this.time - this.cFadeBegin)) << 16) / ((long) (this.cFadeEnd - this.cFadeBegin))));
            if (fade < 0) {
                fade = 0;
            } else if (fade > 65536) {
                fade = 65536;
            }
            alpha = (191 * fade) >> 16;
        }
        g.setBlendColor((alpha << 24) | 16777215);
        if (this.ach != -1 && this.time >= this.cBlinkBegin && this.time <= this.cBlinkEnd) {
            if (this.time % 10 == 0) {
                this.switchBlink = !this.switchBlink;
            }
            if (this.switchBlink) {
            }
        }
        g.setBlendColor(this.col & ((alpha << 24) | 16777215));
        this.textScore.paint(g);
        g.setBlendColor(-1);
    }
}
