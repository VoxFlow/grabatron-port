package com.fgol.game;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class CollContact {
    public static final int cMaxPoints = 10;
    public int deepest;
    public int numPoints;
    public int[][] fpPointInside = new int[10][];
    public int[][] fpPointSurface = new int[10][];
    public int[] fpDepth = new int[10];
    public int[] fpWeightedDepth = new int[10];
    public int[] fpNormal = new int[2];

    public CollContact() {
        for (int i = 0; i < 10; i++) {
            this.fpPointInside[i] = new int[2];
            this.fpPointSurface[i] = new int[2];
        }
        reset();
    }

    public void reset() {
        this.numPoints = 0;
        this.deepest = -1;
    }

    public void copyTo(CollContact c) {
        c.numPoints = this.numPoints;
        for (int i = 0; i < this.numPoints; i++) {
            c.fpPointInside[i][0] = this.fpPointInside[i][0];
            c.fpPointInside[i][1] = this.fpPointInside[i][1];
            c.fpPointSurface[i][0] = this.fpPointSurface[i][0];
            c.fpPointSurface[i][1] = this.fpPointSurface[i][1];
            c.fpDepth[i] = this.fpDepth[i];
            c.fpWeightedDepth[i] = this.fpWeightedDepth[i];
        }
        c.deepest = this.deepest;
        if (this.numPoints > 0) {
            c.fpNormal[0] = this.fpNormal[0];
            c.fpNormal[1] = this.fpNormal[1];
        }
    }

    public void addTo(CollContact c) {
        int j;
        for (int i = 0; i < this.numPoints && (j = c.numPoints) < 10; i++) {
            c.numPoints++;
            c.fpPointInside[j][0] = this.fpPointInside[i][0];
            c.fpPointInside[j][1] = this.fpPointInside[i][1];
            c.fpPointSurface[j][0] = this.fpPointInside[i][0];
            c.fpPointSurface[j][1] = this.fpPointInside[i][1];
            c.fpDepth[j] = this.fpDepth[i];
            c.fpWeightedDepth[j] = 0;
            if (c.deepest < 0 || this.fpDepth[this.deepest] > c.fpDepth[c.deepest]) {
                c.deepest = j;
                c.fpNormal[0] = this.fpNormal[0];
                c.fpNormal[1] = this.fpNormal[1];
            }
        }
    }
}
