package com.fgol.lib.gui.control;

import com.fgol.lib.gfx.BaseScreen;
import com.fgol.lib.gfx.ClipRect;
import com.fgol.lib.gui.layout.ScreenLayout;
import com.fgol.platform.graphics.fgolGraphics;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class GuiContainer {
    public ClipRect clipRect = new ClipRect(0, 0, BaseScreen.displayWidth, BaseScreen.displayHeight);
    public GuiContainer overlay = null;
    public ScreenLayout parentLayout;

    public void layout() {
    }

    public void process() {
    }

    public void paint(fgolGraphics g) {
    }

    public boolean isOver(int x, int y) {
        return x >= this.clipRect.x0 && x < this.clipRect.x0 + this.clipRect.w && y >= this.clipRect.y0 && y < this.clipRect.y0 + this.clipRect.h;
    }

    public int getAbsoluteX() {
        return (this.parentLayout != null ? this.parentLayout.getAbsoluteX() : 0) + this.clipRect.x0;
    }

    public int getAbsoluteY() {
        return (this.parentLayout != null ? this.parentLayout.getAbsoluteY() : 0) + this.clipRect.y0;
    }

    public int getAbsoluteXCentre() {
        return getAbsoluteX() + (this.clipRect.w / 2);
    }

    public int getAbsoluteYCentre() {
        return getAbsoluteY() + (this.clipRect.h / 2);
    }
}
