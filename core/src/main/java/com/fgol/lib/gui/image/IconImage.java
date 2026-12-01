package com.fgol.lib.gui.image;

import com.fgol.lib.gfx.ImageSequence;
import com.fgol.lib.gui.control.GuiContainer;
import com.fgol.platform.graphics.fgolGraphics;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class IconImage extends GuiContainer {
    public static final int eSnapXCenter = 1;
    public static final int eSnapXLeft = 0;
    public static final int eSnapXRight = 2;
    public static final int eSnapYBottom = 2;
    public static final int eSnapYCenter = 1;
    public static final int eSnapYTop = 0;
    public int image;
    public ImageSequence imgSeq;
    public int colour = -1;
    protected int overlayOffsetX = -1;
    protected int overlayOffsetY = -1;

    public IconImage(ImageSequence _imgSeq, int _image) {
        this.image = 0;
        this.imgSeq = _imgSeq;
        this.image = _image;
        layout();
    }

    @Override // com.fgol.lib.gui.control.GuiContainer
    public void layout() {
        if (this.imgSeq != null && this.image != -1 && this.imgSeq.numFrames > this.image) {
            this.clipRect.w = this.imgSeq.getRectWidth(this.image);
            this.clipRect.h = this.imgSeq.getRectHeight(this.image);
        }
    }

    public void setOverlayOffset(int snapX, int snapY, int x, int y) {
        int baseX;
        int baseY;
        switch (snapX) {
            case 0:
                baseX = 0;
                break;
            case 1:
            default:
                baseX = (this.clipRect.w - this.overlay.clipRect.w) / 2;
                break;
            case 2:
                baseX = this.clipRect.w;
                break;
        }
        switch (snapY) {
            case 0:
                baseY = 0;
                break;
            case 1:
            default:
                baseY = (this.clipRect.h - this.overlay.clipRect.h) / 2;
                break;
            case 2:
                baseY = this.clipRect.h;
                break;
        }
        this.overlayOffsetX = x + baseX;
        this.overlayOffsetY = y + baseY;
    }

    @Override // com.fgol.lib.gui.control.GuiContainer
    public void paint(fgolGraphics g) {
        if (this.imgSeq != null && this.image != -1 && this.image < this.imgSeq.numFrames) {
            int old_colour = g.getBlendColor();
            if (this.colour != -1) {
                g.setBlendColor(this.colour);
            }
            this.imgSeq.drawImage(g, this.image, this.clipRect.x0, this.clipRect.y0);
            if (this.colour != -1) {
                g.setBlendColor(old_colour);
            }
        }
        if (this.overlay != null) {
            this.overlay.clipRect.x0 = (short) ((this.overlayOffsetX == -1 ? (this.clipRect.w - this.overlay.clipRect.w) >> 1 : this.overlayOffsetX) + this.clipRect.x0);
            this.overlay.clipRect.y0 = (short) ((this.overlayOffsetY == -1 ? (this.clipRect.h - this.overlay.clipRect.h) >> 1 : this.overlayOffsetY) + this.clipRect.y0);
            this.overlay.paint(g);
        }
    }
}
