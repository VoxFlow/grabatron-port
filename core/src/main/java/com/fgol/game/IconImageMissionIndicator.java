package com.fgol.game;

import com.fgol.lib.gfx.ImageSequence;
import com.fgol.lib.gui.image.IconImage;
import com.fgol.platform.graphics.fgolGraphics;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
class IconImageMissionIndicator extends IconImage {
    public IconImageMissionIndicator(ImageSequence _imgSeq, int _image) {
        super(_imgSeq, _image);
    }

    @Override // com.fgol.lib.gui.image.IconImage, com.fgol.lib.gui.control.GuiContainer
    public void paint(fgolGraphics g) {
        if (this.imgSeq != null && this.image != -1 && this.image < this.imgSeq.numFrames) {
            int fp_scale = 65536;
            if (this.clipRect.h < this.imgSeq.getRectHeight(this.image)) {
                fp_scale = (this.clipRect.h << 16) / this.imgSeq.getRectHeight(this.image);
            }
            if (this.imgSeq.getRectWidth(this.image) * fp_scale > (this.clipRect.w << 16)) {
                fp_scale = (this.clipRect.w << 16) / this.imgSeq.getRectWidth(this.image);
            }
            this.imgSeq.drawImageScaled(g, this.image, (this.clipRect.w >> 1) + this.clipRect.x0, (this.clipRect.h >> 1) + this.clipRect.y0, fp_scale, 0);
        }
        if (this.overlay != null) {
            this.overlay.clipRect.x0 = (short) ((this.overlayOffsetX == -1 ? (this.clipRect.w - this.overlay.clipRect.w) >> 1 : this.overlayOffsetX) + this.clipRect.x0);
            this.overlay.clipRect.y0 = (short) ((this.overlayOffsetY == -1 ? (this.clipRect.h - this.overlay.clipRect.h) >> 1 : this.overlayOffsetY) + this.clipRect.y0);
            this.overlay.paint(g);
        }
    }
}
