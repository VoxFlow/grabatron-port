package com.fgol.game;

import com.fgol.lib.gfx.BaseScreen;
import com.fgol.platform.graphics.fgolGraphics;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class AbducteeManager {
    public static final int cMaxAbductees = 100;
    private static AbducteeManager instance = null;
    public int totalAbducted;
    public Abductee[] abductees = new Abductee[100];
    public int currentReleasedAbductee = 0;
    public int[] abducteeAnimSets = new int[100];

    public static AbducteeManager get() {
        if (instance == null) {
            instance = new AbducteeManager();
        }
        return instance;
    }

    private AbducteeManager() {
        reset();
    }

    public void reset() {
        for (int i = 0; i < 100; i++) {
            this.abductees[i] = null;
        }
        this.totalAbducted = 0;
        this.currentReleasedAbductee = 0;
    }

    public void addAbductee(GameObj abductedObj) {
        int n = this.totalAbducted;
        if (n < 100) {
            this.abducteeAnimSets[n] = abductedObj.animSet;
            this.totalAbducted++;
        }
    }

    public void createAbductees() {
        int n = this.totalAbducted;
        for (int i = 0; i < n; i++) {
            createAbductee(i, this.abducteeAnimSets[i]);
        }
    }

    public void createAbductee(int index, int animSet) {
        int idxFall = AnimData.findAnim(animSet, 6);
        int idxWalk = AnimData.findAnim(animSet, 3);
        if (idxFall != -1 && idxWalk != -1) {
            this.abductees[index] = new Abductee(new AnimSprite(), AnimData.animSets[animSet][idxFall], AnimData.animSets[animSet][idxWalk]);
        }
    }

    public void startAnims() {
        for (int i = 0; i < this.totalAbducted; i++) {
            this.abductees[i].StartAnim(6);
        }
    }

    public void update() {
        for (int i = 0; i < this.totalAbducted; i++) {
            if (this.abductees[i] != null) {
                this.abductees[i].animSprite.animate(GameApp.fp_deltatime);
            }
            if (this.abductees[i].isActive) {
                this.abductees[i].Update();
                if (this.abductees[i].posX > BaseScreen.displayWidth) {
                    this.abductees[i].isActive = false;
                }
            }
        }
    }

    public void paint(fgolGraphics g) {
        for (int i = 0; i < this.totalAbducted; i++) {
            if (this.abductees[i].isActive) {
                this.abductees[i].animSprite.paint(g, this.abductees[i].posX, this.abductees[i].posY);
            }
        }
    }

    public void releaseAbductee(int fpHangingClawRot) {
        if (this.currentReleasedAbductee < this.totalAbducted) {
            this.abductees[this.currentReleasedAbductee].isActive = true;
            this.currentReleasedAbductee++;
        }
    }

    public void saveState(DataOutputStream outputStream) throws IOException {
        outputStream.writeInt(this.totalAbducted);
        for (int i = 0; i < this.totalAbducted; i++) {
            outputStream.writeInt(this.abducteeAnimSets[i]);
        }
    }

    public void loadState(DataInputStream inputStream) throws IOException {
        this.totalAbducted = inputStream.readInt();
        for (int i = 0; i < this.totalAbducted; i++) {
            this.abducteeAnimSets[i] = inputStream.readInt();
        }
    }
}
