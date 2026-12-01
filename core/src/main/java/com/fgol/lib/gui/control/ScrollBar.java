package com.fgol.lib.gui.control;

import com.fgol.lib.gfx.BaseScreen;
import com.fgol.platform.graphics.fgolGraphics;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class ScrollBar extends GuiContainer {
    private int iOrientation;
    public int iTotal = BaseScreen.displayHeight;
    public int iPosition = 0;
    public int iSize = BaseScreen.displayHeight;
    public int colBackground = -5263441;
    public int colBar = -1;
    public int iBorderWidth = 0;
    public boolean visible = true;

    public ScrollBar(int orientation) {
        this.iOrientation = orientation;
    }

    public void setPosition(int position) {
        if (position < 0) {
            position = 0;
        } else if (position > this.iTotal - this.iSize) {
            position = this.iTotal - this.iSize;
        }
        this.iPosition = position;
    }

    @Override // com.fgol.lib.gui.control.GuiContainer
    public void paint(fgolGraphics g) {
        if (this.iTotal >= this.iSize && this.iTotal > 0) {
            g.setColor(this.colBackground);
            g.fillRect(this.clipRect.x0 + this.iBorderWidth, this.clipRect.y0 + this.iBorderWidth, this.clipRect.w - (this.iBorderWidth * 2), this.clipRect.h - (this.iBorderWidth * 2));
            g.setColor(this.colBar);
            if (this.iOrientation == 1) {
                g.fillRect(this.clipRect.x0 + this.iBorderWidth + ((this.iPosition * (this.clipRect.w - (this.iBorderWidth * 2))) / this.iTotal), this.clipRect.y0 + this.iBorderWidth, (this.iSize * (this.clipRect.w - (this.iBorderWidth * 2))) / this.iTotal, this.clipRect.h - (this.iBorderWidth * 2));
            } else {
                g.fillRect(this.clipRect.x0 + this.iBorderWidth, this.clipRect.y0 + this.iBorderWidth + ((this.iPosition * (this.clipRect.h - (this.iBorderWidth * 2))) / this.iTotal), this.clipRect.w - (this.iBorderWidth * 2), (this.iSize * (this.clipRect.h - (this.iBorderWidth * 2))) / this.iTotal);
            }
            this.visible = true;
            return;
        }
        this.visible = false;
    }
}
