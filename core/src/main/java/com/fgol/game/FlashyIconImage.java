package com.fgol.game;

import com.fgol.lib.gfx.ImageSequence;
import com.fgol.lib.gui.image.IconImage;
import com.fgol.platform.graphics.fgolGraphics;
import com.fgol.platform.graphics.fgolImage;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class FlashyIconImage extends IconImage {
    private static final int cfpFlashDuration = 114688;
    private static final int eEffectFillUp = 2;
    private static final int eEffectFlashing = 1;
    private static final int eEffectUpDownStrip = 0;
    private int cNumUpDowns;
    private int cfpFillUpDuration;
    private int cfpStripThickness;
    private int cfpTotalEffectDuration;
    private int cfpUpDownDuration;
    private int effectMode;
    private boolean fillDirectionUp;
    private int fpCurrentFillUpTime;
    private int fpCurrentFlashTime;
    private int fpCurrentStripTime;
    private int fpEffectTime;
    private boolean goingUp;
    public boolean oldArcadeFlashingEffect;
    private static final int[] cfpFlashOnTimes = {32768, 65536, 98304};
    private static final int[] cfpFlashOffTimes = {49152, 81920, 114688};

    public FlashyIconImage(ImageSequence _imgSeq, int _image) {
        super(_imgSeq, _image);
        this.fpCurrentFlashTime = 0;
        this.cfpFillUpDuration = 131072;
        this.fillDirectionUp = true;
        this.fpCurrentFillUpTime = 0;
        this.cfpUpDownDuration = 262144;
        this.cNumUpDowns = 3;
        this.cfpStripThickness = 10922;
        this.fpCurrentStripTime = 0;
        this.goingUp = false;
        this.oldArcadeFlashingEffect = false;
        this.effectMode = 0;
        this.fpEffectTime = 0;
        this.cfpTotalEffectDuration = this.cfpUpDownDuration + this.cfpFillUpDuration + 114688;
    }

    private boolean shouldFlash() {
        boolean shouldFlash = false;
        for (int i = 0; i < cfpFlashOnTimes.length; i++) {
            if (this.fpCurrentFlashTime >= cfpFlashOnTimes[i] && this.fpCurrentFlashTime <= cfpFlashOffTimes[i]) {
                shouldFlash = true;
            }
        }
        return shouldFlash;
    }

    @Override // com.fgol.lib.gui.image.IconImage, com.fgol.lib.gui.control.GuiContainer
    public void paint(fgolGraphics g) {
        if (this.imgSeq != null && this.image != -1 && this.image < this.imgSeq.numFrames) {
            this.imgSeq.drawImage(g, this.image, this.clipRect.x0, this.clipRect.y0);
        }
        this.fpEffectTime += GameApp.fp_deltatime;
        this.fpEffectTime %= this.cfpTotalEffectDuration;
        if (this.fpEffectTime < this.cfpUpDownDuration) {
            this.effectMode = 0;
        } else if (this.fpEffectTime < this.cfpUpDownDuration + this.cfpFillUpDuration) {
            this.effectMode = 2;
        } else {
            this.effectMode = 1;
        }
        if (this.effectMode == 0) {
            if (this.imgSeq != null && this.image != -1 && this.image < this.imgSeq.numFrames) {
                this.fpCurrentStripTime = this.fpEffectTime;
                int fpRatioCompleted = (int) ((((long) this.fpCurrentStripTime) << 16) / ((long) this.cfpUpDownDuration));
                int heightToDrawAt = (((int) ((((long) fpRatioCompleted) * ((long) this.imgSeq.getRectHeight(this.image))) >> 16)) * (this.cNumUpDowns * 2)) % this.imgSeq.getRectHeight(this.image);
                if (heightToDrawAt > 10 && heightToDrawAt < this.imgSeq.getRectHeight(this.image) - 10) {
                    int cfpTimePerTrip = this.cfpUpDownDuration / (this.cNumUpDowns * 2);
                    this.goingUp = (((int) ((((long) this.fpCurrentStripTime) << 16) / ((long) cfpTimePerTrip))) >> 16) % 2 == 0;
                    if (this.goingUp) {
                        heightToDrawAt = this.imgSeq.getRectHeight(this.image) - heightToDrawAt;
                    }
                    int heightToDraw = (int) (this.imgSeq.getRectHeight(this.image) * this.cfpStripThickness * 1.5258789E-5f);
                    if (heightToDrawAt + heightToDraw > this.imgSeq.getRectHeight(this.image)) {
                        heightToDraw = this.imgSeq.getRectHeight(this.image) - heightToDrawAt;
                    }
                    int heightToDraw2 = heightToDraw - 3;
                    int widthToDraw = this.imgSeq.getRectWidth(this.image) - 3;
                    g.setBlendMode(1);
                    g.setBlendColor(-1056991094);
                    fgolImage img = this.imgSeq.getImage(this.image);
                    g.drawRegionStretched(img, this.imgSeq.getClipRectX(0) + 0, this.imgSeq.getClipRectY(0) + heightToDrawAt, widthToDraw, heightToDraw2, 0, this.clipRect.x0, this.clipRect.y0 + heightToDrawAt, widthToDraw, heightToDraw2);
                    g.setBlendColor(-1);
                    g.setBlendMode(0);
                } else {
                    return;
                }
            }
        } else if (this.effectMode == 2) {
            if (this.imgSeq != null && this.image != -1 && this.image < this.imgSeq.numFrames) {
                this.fpCurrentFillUpTime = this.fpEffectTime - this.cfpUpDownDuration;
                int fpRatioCompleted2 = (int) ((((long) this.fpCurrentFillUpTime) << 16) / ((long) this.cfpFillUpDuration));
                int heightToDrawAt2 = (int) ((((long) fpRatioCompleted2) * ((long) this.imgSeq.getRectHeight(this.image))) >> 16);
                if (this.fillDirectionUp) {
                    heightToDrawAt2 = this.imgSeq.getRectHeight(this.image) - heightToDrawAt2;
                }
                int heightToDraw3 = (this.imgSeq.getRectHeight(this.image) - heightToDrawAt2) - 3;
                int widthToDraw2 = this.imgSeq.getRectWidth(this.image) - 3;
                g.setBlendMode(1);
                g.setBlendColor(-1056991094);
                fgolImage img2 = this.imgSeq.getImage(this.image);
                g.drawRegionStretched(img2, this.imgSeq.getClipRectX(0) + 0, this.imgSeq.getClipRectY(0) + heightToDrawAt2, widthToDraw2, heightToDraw3, 0, this.clipRect.x0, this.clipRect.y0 + heightToDrawAt2, widthToDraw2, heightToDraw3);
                g.setBlendColor(-1);
                g.setBlendMode(0);
            }
        } else if (this.effectMode == 1) {
            this.fpCurrentFlashTime = this.fpEffectTime - (this.cfpUpDownDuration + this.cfpFillUpDuration);
            if (shouldFlash()) {
                g.setBlendMode(1);
                g.setBlendColor(-1056991094);
                if (this.imgSeq != null && this.image != -1 && this.image < this.imgSeq.numFrames) {
                    this.imgSeq.drawImage(g, this.image, this.clipRect.x0, this.clipRect.y0);
                }
                g.setBlendColor(-1);
                g.setBlendMode(0);
            }
        }
        if (this.overlay != null) {
            this.overlay.clipRect.x0 = (short) ((this.overlayOffsetX == -1 ? (this.clipRect.w - this.overlay.clipRect.w) / 2 : this.overlayOffsetX) + this.clipRect.x0);
            this.overlay.clipRect.y0 = (short) ((this.overlayOffsetY == -1 ? (this.clipRect.h - this.overlay.clipRect.h) / 2 : this.overlayOffsetY) + this.clipRect.y0);
            this.overlay.paint(g);
        }
    }
}
