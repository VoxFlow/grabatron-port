package com.fgol.lib.sys;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class VecMath {
    public static final String toString_v2(int[] vec) {
        return "[" + FixedPoint.toString_fp(vec[0]) + "," + FixedPoint.toString_fp(vec[1]) + "]";
    }

    public static final String toString_v3(int[] vec) {
        return "[" + FixedPoint.toString_fp(vec[0]) + "," + FixedPoint.toString_fp(vec[1]) + "," + FixedPoint.toString_fp(vec[2]) + "]";
    }

    public static final String toString_m33(int[] mat) {
        String str = new String();
        for (int i = 0; i < 9; i += 3) {
            str = str + "[" + FixedPoint.toString_fp(mat[i + 0]) + "," + FixedPoint.toString_fp(mat[i + 1]) + "," + FixedPoint.toString_fp(mat[i + 2]) + "]\n";
        }
        return str;
    }

    public static final String toString_m44(int[] mat) {
        String str = new String();
        for (int i = 0; i < 16; i += 4) {
            str = str + "[" + FixedPoint.toString_fp(mat[i + 0]) + "," + FixedPoint.toString_fp(mat[i + 1]) + "," + FixedPoint.toString_fp(mat[i + 2]) + "," + FixedPoint.toString_fp(mat[i + 3]) + "]\n";
        }
        return str;
    }

    public static final int len3d(int[] in) {
        float x = in[0] * 1.5258789E-5f;
        float y = in[1] * 1.5258789E-5f;
        float z = in[2] * 1.5258789E-5f;
        float len = (float) Math.sqrt((x * x) + (y * y) + (z * z));
        return len < 0.0f ? -((((int) (-len)) << 16) | ((int) (((-len) - ((int) (-len))) * 65536.0f))) : (((int) len) << 16) | ((int) ((len - ((int) len)) * 65536.0f));
    }

    public static final int norm3d(int[] out, int[] in) {
        float x = in[0] * 1.5258789E-5f;
        float y = in[1] * 1.5258789E-5f;
        float z = in[2] * 1.5258789E-5f;
        float len2 = (x * x) + (y * y) + (z * z);
        if (len2 < 1.0681152E-4f) {
            out[2] = 0;
            out[1] = 0;
            out[0] = 0;
            return 0;
        }
        float len = (float) Math.sqrt(len2);
        float oolen = 1.0f / len;
        float x2 = x * oolen;
        float y2 = y * oolen;
        float z2 = z * oolen;
        out[0] = x2 < 0.0f ? -((((int) (-x2)) << 16) | ((int) (((-x2) - ((int) (-x2))) * 65536.0f))) : (((int) x2) << 16) | ((int) ((x2 - ((int) x2)) * 65536.0f));
        out[1] = y2 < 0.0f ? -((((int) (-y2)) << 16) | ((int) (((-y2) - ((int) (-y2))) * 65536.0f))) : (((int) y2) << 16) | ((int) ((y2 - ((int) y2)) * 65536.0f));
        out[2] = z2 < 0.0f ? -((((int) (-z2)) << 16) | ((int) (((-z2) - ((int) (-z2))) * 65536.0f))) : (((int) z2) << 16) | ((int) ((z2 - ((int) z2)) * 65536.0f));
        return len < 0.0f ? -((((int) (-len)) << 16) | ((int) (((-len) - ((int) (-len))) * 65536.0f))) : (((int) len) << 16) | ((int) ((len - ((int) len)) * 65536.0f));
    }

    public static final int len2d(int[] in) {
        float x = in[0] * 1.5258789E-5f;
        float y = in[1] * 1.5258789E-5f;
        float len = (float) Math.sqrt((x * x) + (y * y));
        return len < 0.0f ? -((((int) (-len)) << 16) | ((int) (((-len) - ((int) (-len))) * 65536.0f))) : (((int) len) << 16) | ((int) ((len - ((int) len)) * 65536.0f));
    }

    public static final int norm2d(int[] out, int[] in) {
        float x = in[0] * 1.5258789E-5f;
        float y = in[1] * 1.5258789E-5f;
        float len2 = (x * x) + (y * y);
        if (len2 < 1.0681152E-4f) {
            out[1] = 0;
            out[0] = 0;
            return 0;
        }
        float len = (float) Math.sqrt(len2);
        float oolen = 1.0f / len;
        float x2 = x * oolen;
        float y2 = y * oolen;
        out[0] = x2 < 0.0f ? -((((int) (-x2)) << 16) | ((int) (((-x2) - ((int) (-x2))) * 65536.0f))) : (((int) x2) << 16) | ((int) ((x2 - ((int) x2)) * 65536.0f));
        out[1] = y2 < 0.0f ? -((((int) (-y2)) << 16) | ((int) (((-y2) - ((int) (-y2))) * 65536.0f))) : (((int) y2) << 16) | ((int) ((y2 - ((int) y2)) * 65536.0f));
        return len < 0.0f ? -((((int) (-len)) << 16) | ((int) (((-len) - ((int) (-len))) * 65536.0f))) : (((int) len) << 16) | ((int) ((len - ((int) len)) * 65536.0f));
    }

    public static final int lensq3d(int[] a) {
        float x = a[0] * 1.5258789E-5f;
        float y = a[1] * 1.5258789E-5f;
        float z = a[2] * 1.5258789E-5f;
        float len2 = (x * x) + (y * y) + (z * z);
        return len2 < 0.0f ? -((((int) (-len2)) << 16) | ((int) (((-len2) - ((int) (-len2))) * 65536.0f))) : (((int) len2) << 16) | ((int) ((len2 - ((int) len2)) * 65536.0f));
    }

    public static final int lensq2d(int[] a) {
        float x = a[0] * 1.5258789E-5f;
        float y = a[1] * 1.5258789E-5f;
        float len2 = (x * x) + (y * y);
        return len2 < 0.0f ? -((((int) (-len2)) << 16) | ((int) (((-len2) - ((int) (-len2))) * 65536.0f))) : (((int) len2) << 16) | ((int) ((len2 - ((int) len2)) * 65536.0f));
    }

    public static final int distsq3d(int[] a, int[] b) {
        float x = (a[0] - b[0]) * 1.5258789E-5f;
        float y = (a[1] - b[1]) * 1.5258789E-5f;
        float z = (a[2] - b[2]) * 1.5258789E-5f;
        float len2 = (x * x) + (y * y) + (z * z);
        return len2 < 0.0f ? -((((int) (-len2)) << 16) | ((int) (((-len2) - ((int) (-len2))) * 65536.0f))) : (((int) len2) << 16) | ((int) ((len2 - ((int) len2)) * 65536.0f));
    }

    public static final int distsq2d(int[] a, int[] b) {
        float x = (a[0] - b[0]) * 1.5258789E-5f;
        float y = (a[1] - b[1]) * 1.5258789E-5f;
        float len2 = (x * x) + (y * y);
        return len2 < 0.0f ? -((((int) (-len2)) << 16) | ((int) (((-len2) - ((int) (-len2))) * 65536.0f))) : (((int) len2) << 16) | ((int) ((len2 - ((int) len2)) * 65536.0f));
    }

    public static final int dist3d(int[] a, int[] b) {
        float x = (a[0] - b[0]) * 1.5258789E-5f;
        float y = (a[1] - b[1]) * 1.5258789E-5f;
        float z = (a[2] - b[2]) * 1.5258789E-5f;
        float len = (float) Math.sqrt((x * x) + (y * y) + (z * z));
        return len < 0.0f ? -((((int) (-len)) << 16) | ((int) (((-len) - ((int) (-len))) * 65536.0f))) : (((int) len) << 16) | ((int) ((len - ((int) len)) * 65536.0f));
    }

    public static final int dist2d(int[] a, int[] b) {
        float x = (a[0] - b[0]) * 1.5258789E-5f;
        float y = (a[1] - b[1]) * 1.5258789E-5f;
        float len = (float) Math.sqrt((x * x) + (y * y));
        return len < 0.0f ? -((((int) (-len)) << 16) | ((int) (((-len) - ((int) (-len))) * 65536.0f))) : (((int) len) << 16) | ((int) ((len - ((int) len)) * 65536.0f));
    }
}
