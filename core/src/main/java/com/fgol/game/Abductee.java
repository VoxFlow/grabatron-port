package com.fgol.game;

import com.fgol.lib.gfx.BaseScreen;
import com.fgol.lib.gfx.ImageSequence;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class Abductee {
    private static final int cFallHeight = 270;
    private static final int cWalkHeight = 315;
    public static final int cfpTimeToStartWalk = 131072;
    public static int fpWalkHeight = 0;
    public AnimSprite animSprite;
    public ImageSequence imgSeqFall;
    public ImageSequence imgSeqWalk;
    public int posX;
    public int posY;
    public int velX = 1;
    public int velY = 0;
    int time = 0;
    int lifeTime = 0;
    public boolean isActive = false;
    public int currentAnimEnum = 6;
    private boolean startedWalking = false;

    public Abductee(AnimSprite _animSprite, ImageSequence _imgSeqFall, ImageSequence _imgSeqWalk) {
        this.animSprite = null;
        this.imgSeqWalk = null;
        this.imgSeqFall = null;
        this.animSprite = _animSprite;
        this.imgSeqFall = _imgSeqFall;
        this.imgSeqWalk = _imgSeqWalk;
        setFallPosAndVel();
        fpWalkHeight = BaseScreen.getScaledY(315) - this.imgSeqWalk.getRectHeight(0);
    }

    private void setWalkPosAndVel() {
        this.posY = BaseScreen.getScaledY(315) - this.imgSeqWalk.getRectHeight(0);
        this.velY = 0;
    }

    private void setFallPosAndVel() {
        this.posX = BaseScreen.getScaledX(25);
        this.posY = BaseScreen.getScaledY(270) - this.imgSeqFall.getRectHeight(0);
        this.velY = 5;
    }

    public void StartAnim(int animEnum) {
        ImageSequence imgSeq = animEnum == 3 ? this.imgSeqWalk : this.imgSeqFall;
        this.animSprite.startAnim(imgSeq, 0, true, false, false, 65536);
    }

    public void Update() {
        this.time += GameApp.fp_deltatime;
        if (this.time > 2048) {
            this.posX += this.velX;
            this.posY += this.velY;
            this.time = 0;
        }
        if (this.currentAnimEnum == 6) {
            this.lifeTime += GameApp.fp_deltatime;
            if (this.lifeTime > 131072 || this.posY > fpWalkHeight) {
                this.currentAnimEnum = 3;
                if (!this.startedWalking) {
                    StartAnim(3);
                    this.startedWalking = true;
                    setWalkPosAndVel();
                    return;
                }
                return;
            }
            this.currentAnimEnum = 6;
        }
    }
}
