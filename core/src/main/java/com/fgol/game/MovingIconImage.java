package com.fgol.game;

import com.fgol.lib.gfx.ImageSequence;
import com.fgol.lib.gui.image.IconImage;
import com.fgol.platform.graphics.fgolGraphics;
import com.fgol.platform.graphics.fgolImage;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class MovingIconImage extends IconImage {
    public static final int cfpDefaultShakeDuration = 3276;
    public static final int cfpDefaultStripHeightProportion = 4096;
    public static final int cfpDefaultStripVel = 1966080;
    public static final int cfpMaxStripVel = 6553600;
    public static final int eEffectBobbing = 0;
    public static final int eEffectShake = 2;
    public static final int eEffectUpDownStrip = 1;
    public static final int eMaxEffects = 3;
    private final int cfpBobDistance;
    private final int cfpBobDuration;
    private int cfpBobVel;
    private final int cfpShakeDistance;
    private int effectFlags;
    private int fpBobTimer;
    private int fpShakeDuration;
    private int fpShakeTimer;
    private int fpShakeVel;
    private int fpStripHeightProportion;
    private int fpStripTimer;
    private int fpStripVel;
    private int intermediaryBobFrames;
    private int intermediaryShakeFrames;
    private boolean isMovingLeft;
    private boolean isMovingUp;
    private int xOffset;
    private int yOffset;

    public MovingIconImage(ImageSequence _imgSeq, int _image) {
        super(_imgSeq, _image);
        this.effectFlags = 0;
        this.fpBobTimer = 0;
        this.intermediaryBobFrames = 0;
        this.isMovingUp = false;
        this.yOffset = 0;
        this.cfpBobDuration = 49152;
        this.cfpBobDistance = 655360;
        this.cfpBobVel = 873813;
        this.fpStripVel = 1966080;
        this.fpStripHeightProportion = 4096;
        this.fpStripTimer = 0;
        this.fpShakeTimer = 0;
        this.intermediaryShakeFrames = 0;
        this.isMovingLeft = false;
        this.xOffset = 0;
        this.fpShakeDuration = 3276;
        this.cfpShakeDistance = 655360;
        this.fpShakeVel = (int) (42949672960L / ((long) this.fpShakeDuration));
    }

    public void setEffect(int effect) {
        this.effectFlags |= 1 << effect;
    }

    public void clearEffect(int effect) {
        this.effectFlags &= (1 << effect) ^ (-1);
    }

    public boolean isEffectSet(int effect) {
        return (this.effectFlags & (1 << effect)) != 0;
    }

    public void setStripVelocity(int fpVel) {
        this.fpStripVel = fpVel;
    }

    public void setStripProportion(int fpProp) {
        this.fpStripHeightProportion = fpProp;
    }

    public void resetStripTimer() {
        this.fpStripTimer = 0;
    }

    public void resetShip() {
        this.xOffset = 0;
        this.yOffset = 0;
    }

    @Override // com.fgol.lib.gui.image.IconImage, com.fgol.lib.gui.control.GuiContainer
    public void paint(fgolGraphics g) {
        int dt = GameApp.fp_deltatime;
        if (this.imgSeq != null && this.image != -1 && this.image < this.imgSeq.numFrames) {
            if (isEffectSet(0)) {
                this.fpBobTimer += dt;
                this.intermediaryBobFrames++;
                if (this.fpBobTimer >= 49152) {
                    this.fpBobTimer = 0;
                    this.intermediaryBobFrames = 0;
                    this.isMovingUp = !this.isMovingUp;
                } else {
                    int fpPixelsToMoveThisFrame = (int) ((((long) this.cfpBobVel) * ((long) dt)) >> 16);
                    int fpInvPixelsToMoveThisFrame = (int) (4294967296L / ((long) fpPixelsToMoveThisFrame));
                    int invPixelsToMoveThisFrame = fpInvPixelsToMoveThisFrame >> 16;
                    if (this.intermediaryBobFrames > invPixelsToMoveThisFrame) {
                        this.intermediaryBobFrames = 0;
                        if (!this.isMovingUp) {
                            this.yOffset++;
                        } else {
                            this.yOffset--;
                        }
                    }
                }
            }
            if (isEffectSet(2)) {
                this.fpShakeTimer += dt;
                this.intermediaryShakeFrames++;
                if (this.fpShakeTimer >= this.fpShakeDuration) {
                    this.fpShakeTimer = 0;
                    this.intermediaryShakeFrames = 0;
                    this.isMovingLeft = !this.isMovingLeft;
                    this.fpShakeDuration = ((int) (Math.random() * ((double) 3276))) + 3276;
                } else {
                    int fpPixelsToMoveThisFrame2 = (int) ((((long) this.fpShakeVel) * ((long) dt)) >> 16);
                    int fpInvPixelsToMoveThisFrame2 = (int) (4294967296L / ((long) fpPixelsToMoveThisFrame2));
                    int invPixelsToMoveThisFrame2 = fpInvPixelsToMoveThisFrame2 >> 16;
                    if (this.intermediaryShakeFrames > invPixelsToMoveThisFrame2) {
                        this.intermediaryShakeFrames = 0;
                        if (!this.isMovingLeft) {
                            this.xOffset++;
                        } else {
                            this.xOffset--;
                        }
                    }
                }
            }
            int old_colour = g.getBlendColor();
            if (this.colour != -1) {
                g.setBlendColor(this.colour);
            }
            this.imgSeq.drawImage(g, this.image, this.clipRect.x0 + this.xOffset, this.clipRect.y0 + this.yOffset);
            if (this.colour != -1) {
                g.setBlendColor(old_colour);
            }
            if (isEffectSet(1)) {
                this.fpStripTimer += dt;
                int fpTotalOffset = (int) ((((long) this.fpStripTimer) * ((long) this.fpStripVel)) >> 16);
                short imgHeight = this.imgSeq.getClipRectHeight(this.image);
                int totalOffsetInPixels = (fpTotalOffset >> 16) % imgHeight;
                int stripHeightInPixels = (int) ((((long) imgHeight) * ((long) this.fpStripHeightProportion)) >> 16);
                if (totalOffsetInPixels + stripHeightInPixels > imgHeight) {
                    stripHeightInPixels = imgHeight - totalOffsetInPixels;
                }
                g.setBlendMode(1);
                g.setBlendColor(-26486);
                fgolImage img = this.imgSeq.getImage(this.image);
                g.drawRegionStretched(img, this.imgSeq.getClipRectX(this.image), this.imgSeq.getClipRectY(this.image) + totalOffsetInPixels, this.imgSeq.getClipRectWidth(this.image), stripHeightInPixels, 0, this.clipRect.x0, this.clipRect.y0 + this.yOffset + totalOffsetInPixels, this.clipRect.w, stripHeightInPixels);
                g.setBlendColor(-1);
                g.setBlendMode(0);
            }
        }
        if (this.overlay != null) {
            this.overlay.clipRect.x0 = (short) ((this.overlayOffsetX == -1 ? (this.clipRect.w - this.overlay.clipRect.w) >> 1 : this.overlayOffsetX) + this.clipRect.x0);
            this.overlay.clipRect.y0 = (short) ((this.overlayOffsetY == -1 ? (this.clipRect.h - this.overlay.clipRect.h) >> 1 : this.overlayOffsetY) + this.clipRect.y0);
            this.overlay.paint(g);
        }
    }
}
