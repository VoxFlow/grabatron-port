package com.fgol.game;

import com.fgol.lib.gfx.BaseScreen;
import com.fgol.lib.gfx.ImageSequence;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class CollData {
    public static final int eAABB = 0;
    public static final int eCircle = 2;
    public static final int eOBB = 1;
    public static final int eTriangle = 3;
    public static CollPrimitive[][][] collData = new CollPrimitive[161][][];
    public static int[] tempPos = new int[2];
    public static int[] tempPos2 = new int[2];
    public static int[] tempPos3 = new int[2];
    public static int[] zeroPos = {0, 0};
    public static int[][][] animSetData = {new int[][]{new int[]{0, 0, 2, 0, 3, 4, 39, 45, 8, 84, 39, 2, 28, 7, 62, 42}}, new int[][]{new int[]{0, 0, 1, 0, 2, 6, 16, 45, 48}}, new int[0][], new int[][]{new int[]{0, 0, 1, 0, 0, 9, 2, 17, 28}}, new int[][]{new int[]{0, 0, 1, 0, 0, 5, 2, 118, 48}}, new int[0][], new int[][]{new int[]{0, 0, 1, 0, 1, 2, 2, 37, 16}}, new int[][]{new int[]{0, 0, 2, 0, 1, 6, 14, 86, 28, 1, 32, 3, 58, 14}, new int[]{0, 1, 2, 0, 1, 3, 12, 85, 26, 1, 32, 5, 57, 12}}, new int[][]{new int[]{0, 0, 1, 0, 2, 4, 4, 57, 57}}, new int[0][], new int[0][], new int[0][], new int[][]{new int[]{0, 0, 2, 0, 1, 7, 17, 85, 32, 1, 30, 7, 57, 17}, new int[]{0, 1, 2, 0, 1, 4, 16, 89, 31, 1, 30, 10, 57, 16}}, new int[][]{new int[]{0, 0, 2, 0, 1, 22, 43, 151, 70, 1, 46, 28, 126, 43}, new int[]{5, 0, 1, 0, 1, 4, 12, 133, 39}}, new int[][]{new int[]{0, 0, 2, 0, 0, 14, 11, 161, 49, 0, 25, 2, 144, 11}}, new int[][]{new int[]{0, 0, 3, 0, 0, 11, 19, 193, 70, 3, 142, 2, 142, 19, 86, 19, 3, 192, 2, 192, 19, 136, 19}, new int[]{0, 1, 1, 0, 0, 9, 20, 191, 70}}, new int[][]{new int[]{0, 0, 2, 0, 0, 3, 21, 225, 86, 0, 41, 6, 187, 21}}, new int[][]{new int[]{0, 0, 3, 0, 0, 2, 78, 238, 120, 0, 15, 34, 222, 78, 0, 20, 15, 217, 34}}, new int[][]{new int[]{0, 0, 1, 0, 0, 8, 1, 130, 80}, new int[]{0, 1, 1, 0, 0, 8, 6, 130, 80}}, new int[][]{new int[]{0, 0, 2, 0, 0, 10, 16, 53, 129, 3, 31, 1, 10, 16, 53, 16}}, new int[][]{new int[]{0, 0, 3, 0, 0, 4, 2, 194, 86, 0, 194, 20, 238, 86, 3, 194, 2, 194, 20, 238, 20}}, new int[][]{new int[]{0, 0, 1, 0, 0, 30, 49, 35, 64}}, new int[][]{new int[]{0, 0, 1, 0, 0, 30, 69, 36, 88}}, new int[0][], new int[0][], new int[0][], new int[0][], new int[0][], new int[0][], new int[0][], new int[][]{new int[]{0, 0, 2, 0, 0, 79, 23, 152, 63, 3, 152, -11, 152, 23, 79, 23}}, new int[][]{new int[]{0, 0, 1, 0, 0, 7, 2, 17, 28}}, new int[0][], new int[0][], new int[][]{new int[]{0, 0, 1, 0, 0, 7, 2, 17, 28}}, new int[][]{new int[]{0, 0, 1, 0, 0, 7, 2, 17, 28}}, new int[][]{new int[]{0, 0, 2, 0, 0, -12, 63, 127, 84, 3, 0, 84, 127, 84, 56, 127}}, new int[][]{new int[]{0, 0, 1, 0, 0, 0, 63, 127, 84}}, new int[0][], new int[0][], new int[0][], new int[][]{new int[]{0, 0, 4, 0, 0, 25, 6, 162, 28, 0, 2, 28, 186, 42, 3, 25, 6, 25, 28, 2, 28, 3, 162, 6, 186, 28, 162, 28}}, new int[][]{new int[]{0, 0, 4, 0, 0, 2, 151, 111, 177, 0, 38, 121, 104, 151, 0, 54, 73, 86, 121, 3, 57, 0, 155, 95, 52, 95}, new int[]{0, 1, 3, 0, 0, 2, 132, 106, 158, 0, 33, 29, 102, 132, 0, 102, 43, 142, 80}}, new int[][]{new int[]{0, 0, 3, 0, 0, 8, 12, 44, 131, 0, 176, 12, 212, 131, 0, 44, 75, 176, 131}, new int[]{0, 1, 3, 0, 0, 2, 8, 38, 126, 0, 176, 14, 210, 126, 0, 38, 71, 174, 126}}, new int[][]{new int[]{0, 0, 3, 0, 0, 35, 2, 365, 97, 3, 35, 2, 35, 97, 0, 97, 3, 365, 2, 399, 97, 365, 97}, new int[]{0, 1, 2, 0, 0, 32, 32, 380, 91, 0, 46, 17, 305, 32}}, new int[][]{new int[]{0, 0, 2, 0, 0, 10, 24, 77, 276, 0, 77, 256, 139, 276}, new int[]{0, 1, 3, 0, 0, 23, 170, 138, 192, 0, 23, 78, 81, 170, 3, 87, 11, 124, 54, 46, 106}}, new int[][]{new int[]{0, 0, 3, 0, 0, 30, 1, 50, 30, 3, 30, 1, 30, 30, 2, 30, 3, 50, 1, 74, 30, 50, 30}, new int[]{0, 1, 2, 0, 3, 11, 22, 76, 22, 30, 0, 0, 1, 22, 78, 26}}, new int[][]{new int[]{0, 0, 1, 0, 1, 8, 12, 147, 47}}, new int[][]{new int[]{0, 0, 1, 0, 1, 4, 5, 129, 42}}, new int[][]{new int[]{0, 0, 1, 0, 1, 10, 6, 79, 39}}, new int[][]{new int[]{0, 0, 1, 0, 2, 2, 2, 105, 105}}, new int[][]{new int[]{0, 0, 1, 0, 2, 2, 2, 49, 49}}, new int[][]{new int[]{0, 0, 2, 0, 1, 6, 14, 47, 35, 1, 36, 1, 41, 14}, new int[]{0, 1, 2, 0, 1, 16, 14, 50, 34, 1, 4, 23, 16, 34}}, new int[0][], new int[][]{new int[]{0, 0, 2, 0, 1, 4, 17, 166, 56, 1, 166, 27, 194, 56}, new int[]{0, 1, 2, 0, 1, 10, 19, 158, 56, 1, 158, 32, 187, 56}}, new int[0][], new int[][]{new int[]{0, 0, 1, 0, 1, 2, 2, 26, 38}}, new int[][]{new int[]{0, 0, 1, 0, 0, 36, 19, 59, 71}}, new int[][]{new int[]{0, 0, 1, 0, 0, 6, 24, 301, 133}, new int[]{0, 1, 3, 0, 0, 8, 44, 300, 133, 3, 8, 44, 300, 44, 164, 21, 0, 230, 23, 300, 57}}, new int[][]{new int[]{0, 0, 3, 0, 0, 11, 103, 291, 158, 0, 18, 28, 260, 103, 3, 1, 9, 39, 9, 39, 158}, new int[]{0, 0, 3, 0, 0, 11, 97, 291, 152, 0, 18, 22, 260, 97, 3, 1, 3, 39, 3, 39, 152}}, new int[][]{new int[]{0, 0, 1, 0, 1, 10, 7, 108, 52}}, new int[][]{new int[]{0, 0, 1, 0, 2, 2, 1, 80, 81}}, new int[][]{new int[]{0, 0, 4, 0, 0, 7, 56, 228, 128, 3, 15, 56, 98, 28, 96, 56, 3, 138, 28, 224, 56, 138, 56, 0, 98, 28, 138, 56}}, new int[0][], new int[0][], new int[0][], new int[0][], new int[][]{new int[]{0, 0, 3, 0, 0, 7, 69, 97, 109, 0, 13, 50, 92, 69, 3, 56, 29, 92, 50, 13, 50}, new int[]{0, 1, 2, 0, 0, 6, 76, 94, 109, 3, 56, 27, 6, 76, 94, 76}}, new int[][]{new int[]{0, 0, 2, 0, 3, 25, 19, 7, 111, 42, 111, 2, 7, 3, 41, 39}, new int[]{0, 0, 2, 0, 3, 25, 19, 7, 111, 42, 111, 2, 5, 18, 35, 46}}, new int[][]{new int[]{0, 0, 1, 0, 1, 8, 7, 129, 62}}, new int[][]{new int[]{0, 0, 1, 0, 0, 7, 8, 23, 23}}, new int[][]{new int[]{0, 0, 1, 0, 0, 3, 4, 29, 22}}, new int[][]{new int[]{0, 0, 1, 0, 0, 8, 9, 26, 24}}, new int[][]{new int[]{0, 0, 1, 0, 0, 5, 10, 24, 23}}, new int[][]{new int[]{0, 0, 1, 0, 0, 4, 4, 15, 34}}, new int[][]{new int[]{0, 0, 1, 0, 0, 7, 2, 17, 28}}, new int[0][], new int[][]{new int[]{0, 0, 1, 0, 1, 1, 4, 101, 22}}, new int[][]{new int[]{0, 0, 1, 0, 0, 9, 1, 17, 29}}, new int[][]{new int[]{0, 0, 1, 0, 0, 9, 1, 17, 29}}, new int[][]{new int[]{0, 0, 1, 0, 0, 7, 2, 17, 28}}, new int[][]{new int[]{0, 0, 1, 0, 0, 7, 2, 17, 28}}, new int[0][], new int[0][], new int[0][], new int[0][], new int[][]{new int[]{0, 0, 1, 0, 0, 0, 0, 80, 110}}, new int[][]{new int[]{0, 0, 1, 0, 0, 0, 0, 121, 125}}, new int[][]{new int[]{0, 0, 1, 0, 0, 0, 0, 150, 110}}, new int[][]{new int[]{0, 0, 1, 0, 0, 0, 0, 150, 110}}, new int[][]{new int[]{0, 0, 1, 0, 0, 0, 0, 150, 110}}, new int[][]{new int[]{0, 0, 3, 0, 0, 24, 14, 169, 91, 0, 8, 60, 24, 91, 0, 169, 60, 183, 91}, new int[]{0, 1, 3, 0, 0, 24, 32, 169, 91, 0, 8, 60, 24, 91, 0, 169, 60, 183, 91}}, new int[][]{new int[]{0, 0, 4, 0, 0, 3, 19, 124, 81, 0, 124, 50, 144, 81, 0, 31, 2, 124, 50, 3, 32, 2, 32, 19, 3, 19}}, new int[][]{new int[]{0, 0, 5, 0, 0, 105, 1, 115, 183, 0, 198, 1, 208, 183, 0, 115, 163, 198, 183, 3, 208, 88, 236, 183, 208, 183, 3, 105, 88, 105, 183, 77, 183}, new int[]{0, 1, 5, 0, 0, 110, 1, 120, 183, 0, 203, 6, 213, 183, 0, 120, 163, 203, 183, 3, 213, 88, 236, 183, 213, 183, 3, 110, 88, 110, 183, 77, 183}}, new int[][]{new int[]{0, 0, 5, 0, 0, 0, 144, 277, 198, 0, 14, 107, 211, 144, 0, 211, 2, 260, 144, 0, 36, 75, 102, 107, 0, 132, 75, 198, 107}, new int[]{0, 1, 5, 0, 0, 0, 144, 277, 198, 0, 14, 107, 211, 144, 0, 211, 67, 260, 144, 0, 36, 75, 102, 107, 0, 132, 75, 198, 107}}, new int[][]{new int[]{0, 0, 1, 0, 0, 4, 25, 50, 61}}, new int[][]{new int[]{0, 0, 4, 0, 0, 10, 31, 154, 103, 0, 0, 52, 10, 103, 0, 154, 63, 213, 83, 0, 213, 53, 260, 103}}, new int[][]{new int[]{0, 0, 2, 0, 1, 5, 11, 53, 29, 1, 8, 2, 34, 11}, new int[]{0, 1, 2, 0, 1, 3, 17, 56, 29, 1, 6, 6, 37, 17}}, new int[][]{new int[]{0, 0, 3, 0, 1, 6, 2, 57, 45, 1, 57, 9, 78, 45, 1, 78, 17, 96, 45}, new int[]{0, 1, 3, 0, 1, 4, 8, 57, 44, 1, 57, 15, 77, 44, 1, 77, 20, 96, 44}}, new int[][]{new int[]{0, 0, 2, 0, 1, 8, 3, 76, 36, 1, 76, 11, 94, 36}, new int[]{0, 1, 2, 0, 1, 6, 6, 80, 35, 1, 80, 12, 97, 35}}, new int[][]{new int[]{0, 0, 3, 0, 1, 5, 8, 75, 24, 1, 4, 4, 28, 8, 3, 50, 0, 58, 8, 47, 8}, new int[]{0, 1, 1, 0, 1, 4, 12, 77, 24}}, new int[][]{new int[]{0, 0, 2, 0, 1, 4, 11, 75, 30, 1, 38, 2, 54, 11}, new int[]{0, 1, 2, 0, 1, 2, 14, 76, 29, 1, 38, 5, 53, 14}}, new int[][]{new int[]{0, 0, 2, 0, 1, 4, 10, 81, 27, 1, 27, 2, 57, 10}, new int[]{0, 1, 2, 0, 1, 4, 11, 81, 27, 1, 28, 6, 57, 11}}, new int[][]{new int[]{0, 0, 2, 0, 1, 4, 11, 72, 27, 1, 23, 2, 50, 11}, new int[]{0, 1, 2, 0, 1, 5, 12, 72, 26, 1, 24, 6, 50, 12}}, new int[][]{new int[]{0, 0, 2, 0, 1, 3, 10, 94, 28, 1, 36, 3, 65, 10}, new int[]{0, 1, 2, 0, 1, 4, 14, 94, 28, 1, 35, 6, 65, 14}}, new int[][]{new int[]{0, 0, 3, 0, 3, 144, 34, 187, 59, 135, 70, 3, 25, 47, 144, 34, 135, 70, 3, 25, 47, 22, 15, 49, 45}}, new int[][]{new int[]{0, 0, 1, 0, 0, 22, 12, 64, 65}, new int[]{4, 0, 1, 0, 0, 26, 13, 55, 65}}, new int[][]{new int[]{0, 0, 3, 0, 0, 2, 28, 139, 61, 0, 2, 22, 149, 28, 0, 2, 17, 92, 22}}, new int[][]{new int[]{0, 0, 1, 0, 2, 1, 1, 81, 81}}, new int[0][], new int[0][], new int[0][], new int[0][], new int[0][], new int[0][], new int[0][], new int[0][], new int[0][], new int[0][], new int[0][], new int[0][], new int[0][], new int[0][], new int[0][], new int[0][], new int[][]{new int[]{0, 0, 1, 0, 0, 9, 2, 17, 28}}, new int[][]{new int[]{0, 0, 1, 0, 0, 9, 2, 17, 28}}, new int[][]{new int[]{0, 0, 1, 0, 0, 9, 2, 17, 28}}, new int[][]{new int[]{0, 0, 1, 0, 0, 9, 2, 17, 28}}, new int[][]{new int[]{0, 0, 1, 0, 0, 9, 2, 17, 28}}, new int[][]{new int[]{0, 0, 1, 0, 0, 9, 2, 17, 28}}, new int[][]{new int[]{0, 0, 1, 0, 0, 9, 2, 17, 28}}, new int[][]{new int[]{0, 0, 1, 0, 0, 9, 2, 17, 28}}, new int[0][], new int[][]{new int[]{0, 0, 1, 1, 1}}, new int[][]{new int[]{0, 0, 1, 1, 0}, new int[]{0, 0, 1, 0, 0, 0, 64, 128, 128}, new int[]{0, 4, 1, 0, 0, 0, 0, 128, 64}}, new int[][]{new int[]{0, 0, 1, 1, 0}}, new int[][]{new int[]{0, 0, 1, 1, 2}}, new int[][]{new int[]{0, 0, 1, 1, 0}}, new int[][]{new int[]{0, 0, 1, 1, 0}}, new int[][]{new int[]{0, 0, 1, 1, 0}}, new int[][]{new int[]{0, 0, 1, 1, 0}}, new int[][]{new int[]{0, 0, 1, 1, 1}}, new int[][]{new int[]{0, 0, 2, 0, 3, 6, 39, 47, 8, 86, 39, 2, 30, 7, 64, 42}}, new int[][]{new int[]{0, 0, 1, 1, 0}}, new int[][]{new int[]{0, 0, 1, 0, 0, 0, 0, 77, 111}}, new int[][]{new int[]{0, 0, 1, 0, 0, 0, 0, 76, 110}}, new int[][]{new int[]{0, 0, 1, 1, 0}}, new int[0][], new int[][]{new int[]{0, 0, 2, 0, 3, 11, 39, 52, 8, 91, 39, 2, 35, 7, 69, 42}}, new int[][]{new int[]{0, 0, 2, 0, 3, 6, 39, 47, 8, 86, 39, 2, 30, 7, 64, 42}}, new int[][]{new int[]{0, 0, 1, 0, 2, 6, 16, 45, 48}}, new int[0][], new int[][]{new int[]{0, 0, 1, 0, 2, 6, 16, 45, 48}}, new int[0][], new int[][]{new int[]{0, 0, 1, 0, 2, 6, 16, 45, 48}}, new int[0][], new int[][]{new int[]{0, 0, 2, 0, 3, 6, 39, 47, 8, 86, 39, 2, 30, 7, 64, 42}}, new int[][]{new int[]{0, 0, 1, 0, 2, 6, 16, 45, 48}}, new int[0][], new int[0][]};

    public static CollPrimitive[] get(int animSet, int damageState) {
        CollPrimitive[][] c = collData[animSet];
        int numStates = c.length;
        if (numStates == 0) {
            return null;
        }
        int d = damageState < numStates + (-1) ? damageState : numStates - 1;
        return c[d];
    }

    public static void initAllData() {
        for (int i = 0; i < 161; i++) {
            int[][] data = animSetData[i];
            int numStates = data.length;
            if (numStates == 0) {
                collData[i] = (CollPrimitive[][]) null;
            } else {
                collData[i] = new CollPrimitive[numStates][];
                for (int j = 0; j < numStates; j++) {
                    collData[i][j] = createCollData(i, animSetData[i][j]);
                }
            }
        }
    }

    private static CollPrimitive[] createCollData(int animSet, int[] data) {
        int idx = 0 + 1;
        int anim = data[0];
        int idx2 = idx + 1;
        int frame = data[idx];
        ImageSequence gfx = AnimData.animSets[animSet][anim];
        int resXRatio = BaseScreen.fp_sx >> 16;
        int resYRatio = BaseScreen.fp_sy >> 16;
        int scaleX = TiledLevel.cfpMetresPerScreenPixelX << (resXRatio - 1);
        int scaleY = TiledLevel.cfpMetresPerScreenPixelY << (resYRatio - 1);
        int w = gfx.getRectWidth(frame) * scaleX;
        int h = gfx.getRectHeight(frame) * scaleY;
        int hw = (w >> (resXRatio - 1)) >> 1;
        int hh = (h >> (resYRatio - 1)) >> 1;
        int idx3 = idx2 + 1;
        int numPrims = data[idx2];
        if (numPrims == 0) {
            return null;
        }
        int idx4 = idx3 + 1;
        boolean autoFit = data[idx3] != 0;
        if (autoFit) {
            numPrims = 1;
        }
        CollPrimitive[] cp = new CollPrimitive[numPrims];
        int i = 0;
        while (true) {
            int idx5 = idx4;
            if (i < numPrims) {
                cp[i] = new CollPrimitive();
                idx4 = idx5 + 1;
                int ptype = data[idx5];
                switch (ptype) {
                    case 0:
                        if (autoFit) {
                            cp[i].initAABB(zeroPos, hw, hh);
                        } else {
                            int idx6 = idx4 + 1;
                            int left = data[idx4];
                            int idx7 = idx6 + 1;
                            int top = data[idx6];
                            int idx8 = idx7 + 1;
                            int right = data[idx7];
                            idx4 = idx8 + 1;
                            int bottom = data[idx8];
                            tempPos[0] = (((right + left) * scaleX) >> 1) - hw;
                            tempPos[1] = (((bottom + top) * scaleY) >> 1) - hh;
                            cp[i].initAABB(tempPos, ((right - left) * scaleX) >> 1, ((bottom - top) * scaleY) >> 1);
                        }
                        break;
                    case 1:
                        if (autoFit) {
                            cp[i].initOBB(zeroPos, hw, hh, 0);
                        } else {
                            int idx9 = idx4 + 1;
                            int left2 = data[idx4];
                            int idx10 = idx9 + 1;
                            int top2 = data[idx9];
                            int idx11 = idx10 + 1;
                            int right2 = data[idx10];
                            idx4 = idx11 + 1;
                            int bottom2 = data[idx11];
                            tempPos[0] = (((right2 + left2) * scaleX) >> 1) - hw;
                            tempPos[1] = (((bottom2 + top2) * scaleY) >> 1) - hh;
                            cp[i].initOBB(tempPos, ((right2 - left2) * scaleX) >> 1, ((bottom2 - top2) * scaleY) >> 1, 0);
                        }
                        break;
                    case 2:
                        if (autoFit) {
                            int r = hw > hh ? hw : hh;
                            cp[i].initCircle(zeroPos, r);
                        } else {
                            int idx12 = idx4 + 1;
                            int left3 = data[idx4];
                            int idx13 = idx12 + 1;
                            int top3 = data[idx12];
                            int idx14 = idx13 + 1;
                            int right3 = data[idx13];
                            idx4 = idx14 + 1;
                            int bottom3 = data[idx14];
                            int width = (right3 - left3) * scaleX;
                            int height = (bottom3 - top3) * scaleY;
                            if (width <= height) {
                                width = height;
                            }
                            int r2 = width >> 1;
                            tempPos[0] = (((right3 + left3) * scaleX) >> 1) - hw;
                            tempPos[1] = (((bottom3 + top3) * scaleY) >> 1) - hh;
                            cp[i].initCircle(tempPos, r2);
                        }
                        break;
                    case 3:
                        if (autoFit) {
                            tempPos[0] = 0;
                            tempPos[1] = -hh;
                            tempPos2[0] = hw;
                            tempPos2[1] = hh;
                            tempPos3[0] = -hw;
                            tempPos3[1] = hh;
                            cp[i].initTriangle(tempPos, tempPos2, tempPos3, true);
                        } else {
                            int idx15 = idx4 + 1;
                            int p0x = data[idx4];
                            int idx16 = idx15 + 1;
                            int p0y = data[idx15];
                            int idx17 = idx16 + 1;
                            int p1x = data[idx16];
                            int idx18 = idx17 + 1;
                            int p1y = data[idx17];
                            int idx19 = idx18 + 1;
                            int p2x = data[idx18];
                            idx4 = idx19 + 1;
                            int p2y = data[idx19];
                            tempPos[0] = (p0x * scaleX) - hw;
                            tempPos[1] = (p0y * scaleY) - hh;
                            tempPos2[0] = (p1x * scaleX) - hw;
                            tempPos2[1] = (p1y * scaleY) - hh;
                            tempPos3[0] = (p2x * scaleX) - hw;
                            tempPos3[1] = (p2y * scaleY) - hh;
                            cp[i].initTriangle(tempPos, tempPos2, tempPos3, true);
                        }
                        break;
                }
                i++;
            } else {
                return cp;
            }
        }
    }
}
