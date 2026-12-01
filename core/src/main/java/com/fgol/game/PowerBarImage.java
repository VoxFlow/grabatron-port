package com.fgol.game;

import com.fgol.lib.gfx.BaseScreen;
import com.fgol.lib.gfx.ClipRect;
import com.fgol.lib.gfx.ImageSequence;
import com.fgol.lib.gui.image.IconImage;
import com.fgol.platform.graphics.fgolGraphics;
import com.fgol.platform.graphics.fgolImage;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
class PowerBarImage extends IconImage {
    private int[] clip;
    private int current_value;
    private int fpFlashValue;
    public int max_value;
    public int scale_x;
    public int value;

    public PowerBarImage(ImageSequence gfx) {
        super(gfx, 0);
        this.value = 100;
        this.max_value = 100;
        this.scale_x = 65536;
        this.fpFlashValue = 0;
        this.current_value = 0;
        this.clip = new int[4];
    }

    @Override // com.fgol.lib.gui.image.IconImage, com.fgol.lib.gui.control.GuiContainer
    public void layout() {
        super.layout();
        ClipRect clipRect = this.clipRect;
        clipRect.w = (short) (clipRect.w + this.imgSeq.getRectWidth(1));
    }

    public void setValue(int v) {
        this.value = v;
    }

    public void resetToMax() {
        int i = this.max_value;
        this.value = i;
        this.current_value = i;
    }

    public void resetToCurrent() {
        this.current_value = this.value;
    }

    public void setScaleX(int s) {
        this.scale_x = s;
    }

    @Override // com.fgol.lib.gui.image.IconImage, com.fgol.lib.gui.control.GuiContainer
    public void paint(fgolGraphics g) {
        int i;
        int x0 = this.clipRect.x0 + (this.clipRect.w - this.imgSeq.getRectWidth(0));
        if (this.current_value < this.value) {
            this.current_value++;
        }
        if (this.current_value > this.value) {
            this.current_value--;
        }
        if (this.fpFlashValue > 0) {
            this.fpFlashValue -= (GameApp.fp_deltatime * 3) >> 1;
            if (this.fpFlashValue < 0) {
                this.fpFlashValue = 0;
            }
        }
        this.clip[0] = x0;
        this.clip[1] = this.clipRect.y0;
        this.clip[2] = (this.imgSeq.getRectWidth(1) * this.current_value) / 100;
        this.clip[3] = this.imgSeq.getRectHeight(1);
        if (this.scale_x < 65536) {
            int[] iArr = this.clip;
            iArr[2] = iArr[2] - BaseScreen.getScaledX(4);
        }
        int extra = (this.fpFlashValue * BaseScreen.getScaledX(4)) >> 16;
        int imgWidth = this.imgSeq.getRectWidth(0);
        int imgWidth2 = (int) ((((long) imgWidth) * ((long) this.scale_x)) >> 16);
        int rightJustifyOffset = imgWidth - imgWidth2;
        int[] iArr2 = this.clip;
        iArr2[0] = iArr2[0] + rightJustifyOffset;
        this.imgSeq.drawImageStretched(g, 0, (x0 + rightJustifyOffset) - extra, this.clipRect.y0 - extra, 0, (extra << 1) + imgWidth2, this.imgSeq.getRectHeight(0) + (extra << 1));
        fgolImage img = this.imgSeq.getImage(1);
        int halibut = (int) ((((long) (this.current_value << 16)) << 16) / ((long) (this.scale_x * 100)));
        int regionWidth = this.imgSeq.getRectWidth(1) - 3;
        int scaledRegionWidth = (regionWidth * halibut) >> 16;
        int specialHaddock = BaseScreen.fp_sy >= 131072 ? 1 : 0;
        int superGibbon = (GameApp.shipStats.fpHealthBarScale * 4) >> 16;
        int bottomFix = BaseScreen.getScaledY(6);
        short clipRectX = this.imgSeq.getClipRectX(1);
        short clipRectY = this.imgSeq.getClipRectY(1);
        if (scaledRegionWidth < 1) {
            i = 1;
        } else {
            i = scaledRegionWidth > regionWidth ? regionWidth : scaledRegionWidth;
        }
        g.drawRegionStretched(img, clipRectX, clipRectY, i, (this.imgSeq.getRectHeight(1) - 1) - bottomFix, 0, this.clip[0] + BaseScreen.getScaledX(3) + specialHaddock, (specialHaddock * 2) + this.clip[1] + BaseScreen.getScaledY(2), this.clip[2] - BaseScreen.getScaledX(superGibbon), this.clip[3] - bottomFix);
        if (this.fpFlashValue > 0) {
            int c = (this.fpFlashValue * 255) >> 16;
            g.setColor(16777215 | (c << 24));
            for (int i2 = 0; i2 < 4; i2++) {
                g.fillRect(this.clip[0] + BaseScreen.getScaledX(4 - (((i2 * 4) * this.fpFlashValue) >> 16)), this.clip[1] + BaseScreen.getScaledY(7 - (((i2 * 4) * this.fpFlashValue) >> 16)), this.clip[2] + BaseScreen.getScaledX(((i2 * 8) * this.fpFlashValue) >> 16), BaseScreen.getScaledY((((i2 * 8) * this.fpFlashValue) >> 16) + 10));
            }
        }
    }

    public void flash() {
        this.fpFlashValue = 65536;
    }
}
