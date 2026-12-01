package com.fgol.lib.gfx;

import com.fgol.lib.sys.FixedPoint;
import com.fgol.lib.sys.VecMath;
import com.fgol.platform.graphics.fgolGraphics;
import com.fgol.platform.system.Host;
import java.io.DataInputStream;
import java.io.InputStream;
import java.lang.reflect.Array;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class Software3D {
    public static int[] loadedCameraFOV;
    public static int[] loadedCameraFarClip;
    public static int[][][] loadedCameraMatrix;
    public static int[] loadedCameraNearClip;
    private static int[][] worldTrans;
    public static boolean drawNormals = false;
    public static int clipMinZ = 65536;
    public static int[][] matrixCamera = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, 4, 4);
    public static int[][] matrixComposite = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, 4, 4);
    public static int[] matrixCompositeFast = new int[16];
    public static int[][] matrixInvWorldTrans = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, 4, 4);
    public static int fp_viewport_x0 = 0;
    public static int fp_viewport_y0 = 0;
    public static int renderWidth = 480;
    public static int renderHeight = 320;
    public static int halfWidth = 240;
    public static int halfHeight = 160;
    private static int[] vAB = new int[3];
    private static int[] vAC = new int[3];
    private static int[] vNorm = new int[3];
    private static int[] vR = new int[3];
    public static Plane nearPlane = new Plane();
    public static Plane nearPlaneWS = new Plane();
    private static int[] nearFrom = new int[3];
    private static int[] nearNormal = new int[3];
    private static int[][] mat33 = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, 3, 3);
    private static int[] temp3 = new int[3];
    private static int[] dst = new int[16];
    private static int[] tmp = new int[12];
    private static int[] src = new int[16];
    private static int[] localFrom = new int[4];
    private static int[] localNormal = new int[4];
    private static int[][] temp_matView = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, 4, 4);
    private static int[][] temp_matProj = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, 4, 4);
    private static int[] newup = new int[3];
    private static int[] right = new int[3];
    private static int[] view = new int[3];
    private static int[] vdist = new int[3];
    private static int[][] vert = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, 3, 3);
    private static int[][] p = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, 4, 4);
    private static int[] near_dist = new int[2];

    public static class Plane {
        public int[] normal;
        public int offset;

        public void makePlane(int[] pt, int[] norm) {
            this.normal = norm;
            this.offset = ((int) ((((long) pt[0]) * ((long) norm[0])) >> 16)) + ((int) ((((long) pt[1]) * ((long) norm[1])) >> 16)) + ((int) ((((long) pt[2]) * ((long) norm[2])) >> 16));
        }

        public int getDistFromPlane(int[] pt) {
            return ((((int) ((((long) this.normal[0]) * ((long) pt[0])) >> 16)) + ((int) ((((long) this.normal[1]) * ((long) pt[1])) >> 16))) + ((int) ((((long) this.normal[2]) * ((long) pt[2])) >> 16))) - this.offset;
        }

        public int intersection(int[] pt, int[] dir) {
            int vd = ((int) ((((long) this.normal[0]) * ((long) dir[0])) >> 16)) + ((int) ((((long) this.normal[1]) * ((long) dir[1])) >> 16)) + ((int) ((((long) this.normal[2]) * ((long) dir[2])) >> 16));
            if ((vd < 0 ? -vd : vd) < 66) {
                return 0;
            }
            int v0 = -(((((int) ((((long) this.normal[0]) * ((long) pt[0])) >> 16)) + ((int) ((((long) this.normal[1]) * ((long) pt[1])) >> 16))) + ((int) ((((long) this.normal[2]) * ((long) pt[2])) >> 16))) - this.offset);
            return (int) ((((long) v0) << 16) / ((long) vd));
        }
    }

    public static int getClipPlaneDist(int[] pt) {
        return nearPlaneWS.getDistFromPlane(pt);
    }

    public static final void setIdentity(int[][] mat) {
        int j = 0;
        while (j < 4) {
            int i = 0;
            while (i < 4) {
                mat[j][i] = j == i ? 65536 : 0;
                i++;
            }
            j++;
        }
    }

    public static final void setTranslate(int[][] matrixWorldTrans, int[] pos) {
        setIdentity(matrixWorldTrans);
        matrixWorldTrans[3][0] = pos[0];
        matrixWorldTrans[3][1] = pos[1];
        matrixWorldTrans[3][2] = pos[2];
    }

    public static final void preRotateY(int[][] matrixWorldTrans, int angle) {
        while (angle < 0) {
            angle += 16777216;
        }
        matrixWorldTrans[0][0] = FixedPoint.sinLut(4194304 + angle);
        matrixWorldTrans[0][2] = -FixedPoint.sinLut(angle);
        matrixWorldTrans[2][0] = -matrixWorldTrans[0][2];
        matrixWorldTrans[2][2] = matrixWorldTrans[0][0];
    }

    public static final void setRotateZVec3(int[] vec, int angle) {
        makeRotateZ33(mat33, angle);
        temp3[0] = vec[0];
        temp3[1] = vec[1];
        temp3[2] = vec[2];
        setMulVec3(vec, temp3, mat33);
        VecMath.norm3d(vec, vec);
    }

    public static final void setRotateAxisVec3(int[] vec, int[] axis, int angle) {
        makeRotateAxis33(mat33, axis, angle);
        temp3[0] = vec[0];
        temp3[1] = vec[1];
        temp3[2] = vec[2];
        setMulVec3(vec, temp3, mat33);
        VecMath.norm3d(vec, vec);
    }

    public static final void makeRotateZ33(int[][] mat, int theta) {
        while (theta < 0) {
            theta += 16777216;
        }
        int sintheta = FixedPoint.sinLut(theta);
        int costheta = FixedPoint.sinLut(4194304 + theta);
        mat[0][0] = costheta;
        mat[0][1] = sintheta;
        mat[0][2] = 0;
        mat[1][0] = -sintheta;
        mat[1][1] = costheta;
        mat[1][2] = 0;
        mat[2][0] = 0;
        mat[2][1] = 0;
        mat[2][2] = 65536;
    }

    public static final void makeRotateAxis33(int[][] mat, int[] d, int theta) {
        while (theta < 0) {
            theta += 16777216;
        }
        int s = FixedPoint.sinLut(theta);
        int c = FixedPoint.sinLut(4194304 + theta);
        int t = 65536 - c;
        mat[0][0] = (int) ((((long) d[0]) * ((long) d[0])) >> 16);
        mat[0][0] = (int) ((((long) mat[0][0]) * ((long) t)) >> 16);
        mat[0][1] = (int) ((((long) d[0]) * ((long) d[1])) >> 16);
        mat[0][1] = (int) ((((long) mat[0][1]) * ((long) t)) >> 16);
        mat[0][2] = (int) ((((long) d[0]) * ((long) d[2])) >> 16);
        mat[0][2] = (int) ((((long) mat[0][2]) * ((long) t)) >> 16);
        mat[1][1] = (int) ((((long) d[1]) * ((long) d[1])) >> 16);
        mat[1][1] = (int) ((((long) mat[1][1]) * ((long) t)) >> 16);
        mat[1][2] = (int) ((((long) d[1]) * ((long) d[2])) >> 16);
        mat[1][2] = (int) ((((long) mat[1][2]) * ((long) t)) >> 16);
        mat[2][2] = (int) ((((long) d[2]) * ((long) d[2])) >> 16);
        mat[2][2] = (int) ((((long) mat[2][2]) * ((long) t)) >> 16);
        mat[1][0] = mat[0][1];
        mat[2][0] = mat[0][2];
        mat[2][1] = mat[1][2];
        int[] iArr = mat[0];
        iArr[0] = iArr[0] + c;
        int[] iArr2 = mat[0];
        iArr2[1] = iArr2[1] + ((int) ((((long) s) * ((long) d[2])) >> 16));
        int[] iArr3 = mat[0];
        iArr3[2] = iArr3[2] - ((int) ((((long) s) * ((long) d[1])) >> 16));
        int[] iArr4 = mat[1];
        iArr4[0] = iArr4[0] - ((int) ((((long) s) * ((long) d[2])) >> 16));
        int[] iArr5 = mat[1];
        iArr5[1] = iArr5[1] + c;
        int[] iArr6 = mat[1];
        iArr6[2] = iArr6[2] + ((int) ((((long) s) * ((long) d[0])) >> 16));
        int[] iArr7 = mat[2];
        iArr7[0] = iArr7[0] + ((int) ((((long) s) * ((long) d[1])) >> 16));
        int[] iArr8 = mat[2];
        iArr8[1] = iArr8[1] - ((int) ((((long) s) * ((long) d[0])) >> 16));
        int[] iArr9 = mat[2];
        iArr9[2] = iArr9[2] + c;
    }

    public static void copyMatrix(int[][] out, int[][] in) {
        for (int j = 0; j < 4; j++) {
            for (int i = 0; i < 4; i++) {
                out[j][i] = in[j][i];
            }
        }
    }

    public static void copyMatrix43(int[][] out, int[][] in) {
        for (int j = 0; j < 4; j++) {
            for (int i = 0; i < 3; i++) {
                out[j][i] = in[j][i];
            }
        }
    }

    public static void convertMatrix44(int[] out, int[][] in) {
        for (int j = 0; j < 4; j++) {
            for (int i = 0; i < 4; i++) {
                out[(j * 4) + i] = in[j][i];
            }
        }
    }

    public static void setMulVec3(int[] out_vec3, int[] in_vec3, int[][] in_matrix) {
        out_vec3[0] = ((int) ((((long) in_vec3[0]) * ((long) in_matrix[0][0])) >> 16)) + ((int) ((((long) in_vec3[1]) * ((long) in_matrix[1][0])) >> 16)) + ((int) ((((long) in_vec3[2]) * ((long) in_matrix[2][0])) >> 16));
        out_vec3[1] = ((int) ((((long) in_vec3[0]) * ((long) in_matrix[0][1])) >> 16)) + ((int) ((((long) in_vec3[1]) * ((long) in_matrix[1][1])) >> 16)) + ((int) ((((long) in_vec3[2]) * ((long) in_matrix[2][1])) >> 16));
        out_vec3[2] = ((int) ((((long) in_vec3[0]) * ((long) in_matrix[0][2])) >> 16)) + ((int) ((((long) in_vec3[1]) * ((long) in_matrix[1][2])) >> 16)) + ((int) ((((long) in_vec3[2]) * ((long) in_matrix[2][2])) >> 16));
    }

    public static void setMulVec4(int[] out_vec4, int[] in_vec3, int[][] in_matrix) {
        out_vec4[0] = ((int) ((((long) in_vec3[0]) * ((long) in_matrix[0][0])) >> 16)) + ((int) ((((long) in_vec3[1]) * ((long) in_matrix[1][0])) >> 16)) + ((int) ((((long) in_vec3[2]) * ((long) in_matrix[2][0])) >> 16)) + in_matrix[3][0];
        out_vec4[1] = ((int) ((((long) in_vec3[0]) * ((long) in_matrix[0][1])) >> 16)) + ((int) ((((long) in_vec3[1]) * ((long) in_matrix[1][1])) >> 16)) + ((int) ((((long) in_vec3[2]) * ((long) in_matrix[2][1])) >> 16)) + in_matrix[3][1];
        out_vec4[2] = ((int) ((((long) in_vec3[0]) * ((long) in_matrix[0][2])) >> 16)) + ((int) ((((long) in_vec3[1]) * ((long) in_matrix[1][2])) >> 16)) + ((int) ((((long) in_vec3[2]) * ((long) in_matrix[2][2])) >> 16)) + in_matrix[3][2];
        out_vec4[3] = ((int) ((((long) in_vec3[0]) * ((long) in_matrix[0][3])) >> 16)) + ((int) ((((long) in_vec3[1]) * ((long) in_matrix[1][3])) >> 16)) + ((int) ((((long) in_vec3[2]) * ((long) in_matrix[2][3])) >> 16)) + in_matrix[3][3];
    }

    public static void setMulVec4Fast(int[] out_vec4, int[] in_vec3, int[] in_matrix) {
        out_vec4[0] = ((int) ((((long) in_vec3[0]) * ((long) in_matrix[0])) >> 16)) + ((int) ((((long) in_vec3[1]) * ((long) in_matrix[4])) >> 16)) + ((int) ((((long) in_vec3[2]) * ((long) in_matrix[8])) >> 16)) + in_matrix[12];
        out_vec4[1] = ((int) ((((long) in_vec3[0]) * ((long) in_matrix[1])) >> 16)) + ((int) ((((long) in_vec3[1]) * ((long) in_matrix[5])) >> 16)) + ((int) ((((long) in_vec3[2]) * ((long) in_matrix[9])) >> 16)) + in_matrix[13];
        out_vec4[2] = ((int) ((((long) in_vec3[0]) * ((long) in_matrix[2])) >> 16)) + ((int) ((((long) in_vec3[1]) * ((long) in_matrix[6])) >> 16)) + ((int) ((((long) in_vec3[2]) * ((long) in_matrix[10])) >> 16)) + in_matrix[14];
        out_vec4[3] = ((int) ((((long) in_vec3[0]) * ((long) in_matrix[3])) >> 16)) + ((int) ((((long) in_vec3[1]) * ((long) in_matrix[7])) >> 16)) + ((int) ((((long) in_vec3[2]) * ((long) in_matrix[11])) >> 16)) + in_matrix[15];
    }

    public static void setMulRotVec4(int[] out_vec4, int[] in_vec3, int[][] in_matrix) {
        out_vec4[0] = ((int) ((((long) in_vec3[0]) * ((long) in_matrix[0][0])) >> 16)) + ((int) ((((long) in_vec3[1]) * ((long) in_matrix[1][0])) >> 16)) + ((int) ((((long) in_vec3[2]) * ((long) in_matrix[2][0])) >> 16));
        out_vec4[1] = ((int) ((((long) in_vec3[0]) * ((long) in_matrix[0][1])) >> 16)) + ((int) ((((long) in_vec3[1]) * ((long) in_matrix[1][1])) >> 16)) + ((int) ((((long) in_vec3[2]) * ((long) in_matrix[2][1])) >> 16));
        out_vec4[2] = ((int) ((((long) in_vec3[0]) * ((long) in_matrix[0][2])) >> 16)) + ((int) ((((long) in_vec3[1]) * ((long) in_matrix[1][2])) >> 16)) + ((int) ((((long) in_vec3[2]) * ((long) in_matrix[2][2])) >> 16));
        out_vec4[3] = ((int) ((((long) in_vec3[0]) * ((long) in_matrix[0][3])) >> 16)) + ((int) ((((long) in_vec3[1]) * ((long) in_matrix[1][3])) >> 16)) + ((int) ((((long) in_vec3[2]) * ((long) in_matrix[2][3])) >> 16));
    }

    public static void setMulMat4(int[][] out, int[][] arg1, int[][] arg2) {
        for (int j = 0; j < 4; j++) {
            out[j][0] = ((int) ((((long) arg1[j][0]) * ((long) arg2[0][0])) >> 16)) + ((int) ((((long) arg1[j][1]) * ((long) arg2[1][0])) >> 16)) + ((int) ((((long) arg1[j][2]) * ((long) arg2[2][0])) >> 16)) + ((int) ((((long) arg1[j][3]) * ((long) arg2[3][0])) >> 16));
            out[j][1] = ((int) ((((long) arg1[j][0]) * ((long) arg2[0][1])) >> 16)) + ((int) ((((long) arg1[j][1]) * ((long) arg2[1][1])) >> 16)) + ((int) ((((long) arg1[j][2]) * ((long) arg2[2][1])) >> 16)) + ((int) ((((long) arg1[j][3]) * ((long) arg2[3][1])) >> 16));
            out[j][2] = ((int) ((((long) arg1[j][0]) * ((long) arg2[0][2])) >> 16)) + ((int) ((((long) arg1[j][1]) * ((long) arg2[1][2])) >> 16)) + ((int) ((((long) arg1[j][2]) * ((long) arg2[2][2])) >> 16)) + ((int) ((((long) arg1[j][3]) * ((long) arg2[3][2])) >> 16));
            out[j][3] = ((int) ((((long) arg1[j][0]) * ((long) arg2[0][3])) >> 16)) + ((int) ((((long) arg1[j][1]) * ((long) arg2[1][3])) >> 16)) + ((int) ((((long) arg1[j][2]) * ((long) arg2[2][3])) >> 16)) + ((int) ((((long) arg1[j][3]) * ((long) arg2[3][3])) >> 16));
        }
    }

    public static void setMulMat43(int[][] out, int[][] arg1, int[][] arg2) {
        for (int j = 0; j < 4; j++) {
            out[j][0] = ((int) ((((long) arg1[j][0]) * ((long) arg2[0][0])) >> 16)) + ((int) ((((long) arg1[j][1]) * ((long) arg2[1][0])) >> 16)) + ((int) ((((long) arg1[j][2]) * ((long) arg2[2][0])) >> 16)) + ((int) ((((long) arg1[j][3]) * ((long) arg2[3][0])) >> 16));
            out[j][1] = ((int) ((((long) arg1[j][0]) * ((long) arg2[0][1])) >> 16)) + ((int) ((((long) arg1[j][1]) * ((long) arg2[1][1])) >> 16)) + ((int) ((((long) arg1[j][2]) * ((long) arg2[2][1])) >> 16)) + ((int) ((((long) arg1[j][3]) * ((long) arg2[3][1])) >> 16));
            out[j][2] = ((int) ((((long) arg1[j][0]) * ((long) arg2[0][2])) >> 16)) + ((int) ((((long) arg1[j][1]) * ((long) arg2[1][2])) >> 16)) + ((int) ((((long) arg1[j][2]) * ((long) arg2[2][2])) >> 16)) + ((int) ((((long) arg1[j][3]) * ((long) arg2[3][2])) >> 16));
        }
    }

    public static void setMatInv(int[][] out, int[][] in) {
        for (int i = 0; i < 4; i++) {
            src[i] = in[i][0];
            src[i + 4] = in[i][1];
            src[i + 8] = in[i][2];
            src[i + 12] = in[i][3];
        }
        tmp[0] = (int) ((((long) src[10]) * ((long) src[15])) >> 16);
        tmp[1] = (int) ((((long) src[11]) * ((long) src[14])) >> 16);
        tmp[2] = (int) ((((long) src[9]) * ((long) src[15])) >> 16);
        tmp[3] = (int) ((((long) src[11]) * ((long) src[13])) >> 16);
        tmp[4] = (int) ((((long) src[9]) * ((long) src[14])) >> 16);
        tmp[5] = (int) ((((long) src[10]) * ((long) src[13])) >> 16);
        tmp[6] = (int) ((((long) src[8]) * ((long) src[15])) >> 16);
        tmp[7] = (int) ((((long) src[11]) * ((long) src[12])) >> 16);
        tmp[8] = (int) ((((long) src[8]) * ((long) src[14])) >> 16);
        tmp[9] = (int) ((((long) src[10]) * ((long) src[12])) >> 16);
        tmp[10] = (int) ((((long) src[8]) * ((long) src[13])) >> 16);
        tmp[11] = (int) ((((long) src[9]) * ((long) src[12])) >> 16);
        dst[0] = ((int) ((((long) tmp[0]) * ((long) src[5])) >> 16)) + ((int) ((((long) tmp[3]) * ((long) src[6])) >> 16)) + ((int) ((((long) tmp[4]) * ((long) src[7])) >> 16));
        int[] iArr = dst;
        iArr[0] = iArr[0] - ((((int) ((((long) tmp[1]) * ((long) src[5])) >> 16)) + ((int) ((((long) tmp[2]) * ((long) src[6])) >> 16))) + ((int) ((((long) tmp[5]) * ((long) src[7])) >> 16)));
        dst[1] = ((int) ((((long) tmp[1]) * ((long) src[4])) >> 16)) + ((int) ((((long) tmp[6]) * ((long) src[6])) >> 16)) + ((int) ((((long) tmp[9]) * ((long) src[7])) >> 16));
        int[] iArr2 = dst;
        iArr2[1] = iArr2[1] - ((((int) ((((long) tmp[0]) * ((long) src[4])) >> 16)) + ((int) ((((long) tmp[7]) * ((long) src[6])) >> 16))) + ((int) ((((long) tmp[8]) * ((long) src[7])) >> 16)));
        dst[2] = ((int) ((((long) tmp[2]) * ((long) src[4])) >> 16)) + ((int) ((((long) tmp[7]) * ((long) src[5])) >> 16)) + ((int) ((((long) tmp[10]) * ((long) src[7])) >> 16));
        int[] iArr3 = dst;
        iArr3[2] = iArr3[2] - ((((int) ((((long) tmp[3]) * ((long) src[4])) >> 16)) + ((int) ((((long) tmp[6]) * ((long) src[5])) >> 16))) + ((int) ((((long) tmp[11]) * ((long) src[7])) >> 16)));
        dst[3] = ((int) ((((long) tmp[5]) * ((long) src[4])) >> 16)) + ((int) ((((long) tmp[8]) * ((long) src[5])) >> 16)) + ((int) ((((long) tmp[11]) * ((long) src[6])) >> 16));
        int[] iArr4 = dst;
        iArr4[3] = iArr4[3] - ((((int) ((((long) tmp[4]) * ((long) src[4])) >> 16)) + ((int) ((((long) tmp[9]) * ((long) src[5])) >> 16))) + ((int) ((((long) tmp[10]) * ((long) src[6])) >> 16)));
        dst[4] = ((int) ((((long) tmp[1]) * ((long) src[1])) >> 16)) + ((int) ((((long) tmp[2]) * ((long) src[2])) >> 16)) + ((int) ((((long) tmp[5]) * ((long) src[3])) >> 16));
        int[] iArr5 = dst;
        iArr5[4] = iArr5[4] - ((((int) ((((long) tmp[0]) * ((long) src[1])) >> 16)) + ((int) ((((long) tmp[3]) * ((long) src[2])) >> 16))) + ((int) ((((long) tmp[4]) * ((long) src[3])) >> 16)));
        dst[5] = ((int) ((((long) tmp[0]) * ((long) src[0])) >> 16)) + ((int) ((((long) tmp[7]) * ((long) src[2])) >> 16)) + ((int) ((((long) tmp[8]) * ((long) src[3])) >> 16));
        int[] iArr6 = dst;
        iArr6[5] = iArr6[5] - ((((int) ((((long) tmp[1]) * ((long) src[0])) >> 16)) + ((int) ((((long) tmp[6]) * ((long) src[2])) >> 16))) + ((int) ((((long) tmp[9]) * ((long) src[3])) >> 16)));
        dst[6] = ((int) ((((long) tmp[3]) * ((long) src[0])) >> 16)) + ((int) ((((long) tmp[6]) * ((long) src[1])) >> 16)) + ((int) ((((long) tmp[11]) * ((long) src[3])) >> 16));
        int[] iArr7 = dst;
        iArr7[6] = iArr7[6] - ((((int) ((((long) tmp[2]) * ((long) src[0])) >> 16)) + ((int) ((((long) tmp[7]) * ((long) src[1])) >> 16))) + ((int) ((((long) tmp[10]) * ((long) src[3])) >> 16)));
        dst[7] = ((int) ((((long) tmp[4]) * ((long) src[0])) >> 16)) + ((int) ((((long) tmp[9]) * ((long) src[1])) >> 16)) + ((int) ((((long) tmp[10]) * ((long) src[2])) >> 16));
        int[] iArr8 = dst;
        iArr8[7] = iArr8[7] - ((((int) ((((long) tmp[5]) * ((long) src[0])) >> 16)) + ((int) ((((long) tmp[8]) * ((long) src[1])) >> 16))) + ((int) ((((long) tmp[11]) * ((long) src[2])) >> 16)));
        tmp[0] = (int) ((((long) src[2]) * ((long) src[7])) >> 16);
        tmp[1] = (int) ((((long) src[3]) * ((long) src[6])) >> 16);
        tmp[2] = (int) ((((long) src[1]) * ((long) src[7])) >> 16);
        tmp[3] = (int) ((((long) src[3]) * ((long) src[5])) >> 16);
        tmp[4] = (int) ((((long) src[1]) * ((long) src[6])) >> 16);
        tmp[5] = (int) ((((long) src[2]) * ((long) src[5])) >> 16);
        tmp[6] = (int) ((((long) src[0]) * ((long) src[7])) >> 16);
        tmp[7] = (int) ((((long) src[3]) * ((long) src[4])) >> 16);
        tmp[8] = (int) ((((long) src[0]) * ((long) src[6])) >> 16);
        tmp[9] = (int) ((((long) src[2]) * ((long) src[4])) >> 16);
        tmp[10] = (int) ((((long) src[0]) * ((long) src[5])) >> 16);
        tmp[11] = (int) ((((long) src[1]) * ((long) src[4])) >> 16);
        dst[8] = ((int) ((((long) tmp[0]) * ((long) src[13])) >> 16)) + ((int) ((((long) tmp[3]) * ((long) src[14])) >> 16)) + ((int) ((((long) tmp[4]) * ((long) src[15])) >> 16));
        int[] iArr9 = dst;
        iArr9[8] = iArr9[8] - ((((int) ((((long) tmp[1]) * ((long) src[13])) >> 16)) + ((int) ((((long) tmp[2]) * ((long) src[14])) >> 16))) + ((int) ((((long) tmp[5]) * ((long) src[15])) >> 16)));
        dst[9] = ((int) ((((long) tmp[1]) * ((long) src[12])) >> 16)) + ((int) ((((long) tmp[6]) * ((long) src[14])) >> 16)) + ((int) ((((long) tmp[9]) * ((long) src[15])) >> 16));
        int[] iArr10 = dst;
        iArr10[9] = iArr10[9] - ((((int) ((((long) tmp[0]) * ((long) src[12])) >> 16)) + ((int) ((((long) tmp[7]) * ((long) src[14])) >> 16))) + ((int) ((((long) tmp[8]) * ((long) src[15])) >> 16)));
        dst[10] = ((int) ((((long) tmp[2]) * ((long) src[12])) >> 16)) + ((int) ((((long) tmp[7]) * ((long) src[13])) >> 16)) + ((int) ((((long) tmp[10]) * ((long) src[15])) >> 16));
        int[] iArr11 = dst;
        iArr11[10] = iArr11[10] - ((((int) ((((long) tmp[3]) * ((long) src[12])) >> 16)) + ((int) ((((long) tmp[6]) * ((long) src[13])) >> 16))) + ((int) ((((long) tmp[11]) * ((long) src[15])) >> 16)));
        dst[11] = ((int) ((((long) tmp[5]) * ((long) src[12])) >> 16)) + ((int) ((((long) tmp[8]) * ((long) src[13])) >> 16)) + ((int) ((((long) tmp[11]) * ((long) src[14])) >> 16));
        int[] iArr12 = dst;
        iArr12[11] = iArr12[11] - ((((int) ((((long) tmp[4]) * ((long) src[12])) >> 16)) + ((int) ((((long) tmp[9]) * ((long) src[13])) >> 16))) + ((int) ((((long) tmp[10]) * ((long) src[14])) >> 16)));
        dst[12] = ((int) ((((long) tmp[2]) * ((long) src[10])) >> 16)) + ((int) ((((long) tmp[5]) * ((long) src[11])) >> 16)) + ((int) ((((long) tmp[1]) * ((long) src[9])) >> 16));
        int[] iArr13 = dst;
        iArr13[12] = iArr13[12] - ((((int) ((((long) tmp[4]) * ((long) src[11])) >> 16)) + ((int) ((((long) tmp[0]) * ((long) src[9])) >> 16))) + ((int) ((((long) tmp[3]) * ((long) src[10])) >> 16)));
        dst[13] = ((int) ((((long) tmp[8]) * ((long) src[11])) >> 16)) + ((int) ((((long) tmp[0]) * ((long) src[8])) >> 16)) + ((int) ((((long) tmp[7]) * ((long) src[10])) >> 16));
        int[] iArr14 = dst;
        iArr14[13] = iArr14[13] - ((((int) ((((long) tmp[6]) * ((long) src[10])) >> 16)) + ((int) ((((long) tmp[9]) * ((long) src[11])) >> 16))) + ((int) ((((long) tmp[1]) * ((long) src[8])) >> 16)));
        dst[14] = ((int) ((((long) tmp[6]) * ((long) src[9])) >> 16)) + ((int) ((((long) tmp[11]) * ((long) src[11])) >> 16)) + ((int) ((((long) tmp[3]) * ((long) src[8])) >> 16));
        int[] iArr15 = dst;
        iArr15[14] = iArr15[14] - ((((int) ((((long) tmp[10]) * ((long) src[11])) >> 16)) + ((int) ((((long) tmp[2]) * ((long) src[8])) >> 16))) + ((int) ((((long) tmp[7]) * ((long) src[9])) >> 16)));
        dst[15] = ((int) ((((long) tmp[10]) * ((long) src[10])) >> 16)) + ((int) ((((long) tmp[4]) * ((long) src[8])) >> 16)) + ((int) ((((long) tmp[9]) * ((long) src[9])) >> 16));
        int[] iArr16 = dst;
        iArr16[15] = iArr16[15] - ((((int) ((((long) tmp[8]) * ((long) src[9])) >> 16)) + ((int) ((((long) tmp[11]) * ((long) src[10])) >> 16))) + ((int) ((((long) tmp[5]) * ((long) src[8])) >> 16)));
        int det = ((int) ((((long) src[0]) * ((long) dst[0])) >> 16)) + ((int) ((((long) src[1]) * ((long) dst[1])) >> 16)) + ((int) ((((long) src[2]) * ((long) dst[2])) >> 16)) + ((int) ((((long) src[3]) * ((long) dst[3])) >> 16));
        int det2 = (int) (4294967296L / ((long) det));
        for (int j = 0; j < 16; j++) {
            dst[j] = (int) ((((long) dst[j]) * ((long) det2)) >> 16);
        }
        for (int i2 = 0; i2 < 4; i2++) {
            out[i2][0] = dst[(i2 << 2) + 0];
            out[i2][1] = dst[(i2 << 2) + 1];
            out[i2][2] = dst[(i2 << 2) + 2];
            out[i2][3] = dst[(i2 << 2) + 3];
        }
    }

    public static void setWorldTrans(int[][] worldtrans) {
        if (worldtrans == null) {
            copyMatrix(matrixComposite, matrixCamera);
            nearPlane.normal = nearPlaneWS.normal;
            nearPlane.offset = nearPlaneWS.offset;
        } else {
            setMulMat4(matrixComposite, worldtrans, matrixCamera);
        }
        convertMatrix44(matrixCompositeFast, matrixComposite);
        worldTrans = worldtrans;
    }

    public static void setCamera(int[] from, int[] to, int[] up, int near, int far, int fov, int aspect) {
        makeView(temp_matView, from, to, up);
        makeProjection(temp_matProj, near, far, fov, aspect);
        setCamera(temp_matView, temp_matProj, from);
    }

    public static void setCamera(int[][] matView, int[][] matProj, int[] from) {
        setMulMat4(matrixCamera, matView, matProj);
        nearNormal[0] = matView[0][2];
        nearNormal[1] = matView[1][2];
        nearNormal[2] = matView[2][2];
        nearFrom[0] = from[0];
        nearFrom[1] = from[1];
        nearFrom[2] = from[2];
        nearPlaneWS.makePlane(nearFrom, nearNormal);
        setWorldTrans((int[][]) null);
    }

    public static int loadCameras(String filename, int z_offset, int unit_scale) {
        InputStream inputstream = Host.openResourceAsStream(filename);
        DataInputStream datain = new DataInputStream(inputstream);
        int num_cams = 0;
        try {
            num_cams = datain.readInt();
            loadedCameraMatrix = (int[][][]) Array.newInstance((Class<?>) Integer.TYPE, num_cams, 4, 3);
            loadedCameraFOV = new int[num_cams];
            loadedCameraNearClip = new int[num_cams];
            loadedCameraFarClip = new int[num_cams];
            for (int c = 0; c < num_cams; c++) {
                for (int j = 0; j < 4; j++) {
                    for (int i = 0; i < 3; i++) {
                        loadedCameraMatrix[c][j][i] = datain.readInt();
                        if (j == 3) {
                            loadedCameraMatrix[c][j][i] = (int) ((((long) loadedCameraMatrix[c][j][i]) * ((long) unit_scale)) >> 16);
                        }
                        if (j == 3 && i == 2) {
                            int[] iArr = loadedCameraMatrix[c][j];
                            iArr[i] = iArr[i] + z_offset;
                        }
                    }
                }
                loadedCameraFOV[c] = datain.readInt();
            }
        } catch (Exception e) {
        }
        return num_cams;
    }

    public static void releaseCameras() {
        loadedCameraMatrix = (int[][][]) null;
        loadedCameraFOV = null;
        loadedCameraNearClip = null;
        loadedCameraFarClip = null;
    }

    public static void setViewport(int x0, int y0, int w, int h) {
        renderWidth = w;
        renderHeight = h;
        halfWidth = renderWidth >> 1;
        halfHeight = renderHeight >> 1;
        fp_viewport_x0 = x0 << 16;
        fp_viewport_y0 = y0 << 16;
    }

    public static void translate(int dx, int dy) {
        fp_viewport_x0 += dx << 16;
        fp_viewport_y0 += dy << 16;
    }

    public static void makeView(int[][] data, int[] from, int[] to, int[] up) {
        view[0] = to[0] - from[0];
        view[1] = to[1] - from[1];
        view[2] = to[2] - from[2];
        VecMath.norm3d(view, view);
        right[0] = ((int) ((((long) up[1]) * ((long) view[2])) >> 16)) - ((int) ((((long) up[2]) * ((long) view[1])) >> 16));
        right[1] = ((int) ((((long) up[2]) * ((long) view[0])) >> 16)) - ((int) ((((long) up[0]) * ((long) view[2])) >> 16));
        right[2] = ((int) ((((long) up[0]) * ((long) view[1])) >> 16)) - ((int) ((((long) up[1]) * ((long) view[0])) >> 16));
        newup[0] = ((int) ((((long) view[1]) * ((long) right[2])) >> 16)) - ((int) ((((long) view[2]) * ((long) right[1])) >> 16));
        newup[1] = ((int) ((((long) view[2]) * ((long) right[0])) >> 16)) - ((int) ((((long) view[0]) * ((long) right[2])) >> 16));
        newup[2] = ((int) ((((long) view[0]) * ((long) right[1])) >> 16)) - ((int) ((((long) view[1]) * ((long) right[0])) >> 16));
        VecMath.norm3d(right, right);
        VecMath.norm3d(newup, newup);
        makeView(data, from, right, newup, view);
    }

    public static void makeView(int[][] out_view, int[] from, int[] right2, int[] up, int[] view2) {
        out_view[0][0] = right2[0];
        out_view[1][0] = right2[1];
        out_view[2][0] = right2[2];
        out_view[0][1] = up[0];
        out_view[1][1] = up[1];
        out_view[2][1] = up[2];
        out_view[0][2] = view2[0];
        out_view[1][2] = view2[1];
        out_view[2][2] = view2[2];
        out_view[3][0] = -(((int) ((((long) right2[0]) * ((long) from[0])) >> 16)) + ((int) ((((long) right2[1]) * ((long) from[1])) >> 16)) + ((int) ((((long) right2[2]) * ((long) from[2])) >> 16)));
        out_view[3][1] = -(((int) ((((long) up[0]) * ((long) from[0])) >> 16)) + ((int) ((((long) up[1]) * ((long) from[1])) >> 16)) + ((int) ((((long) up[2]) * ((long) from[2])) >> 16)));
        out_view[3][2] = -(((int) ((((long) view2[0]) * ((long) from[0])) >> 16)) + ((int) ((((long) view2[1]) * ((long) from[1])) >> 16)) + ((int) ((((long) view2[2]) * ((long) from[2])) >> 16)));
        out_view[0][3] = 0;
        out_view[1][3] = 0;
        out_view[2][3] = 0;
        out_view[3][3] = 65536;
    }

    public static void makeProjection(int[][] data, int near_plane, int far_plane, int fov, int aspect) {
        int w = (int) (4294967296L / ((long) ((int) ((((long) FixedPoint.sinLut((int) ((((long) fov) * 32768) >> 16))) << 16) / ((long) FixedPoint.sinLut(((int) ((((long) fov) * 32768) >> 16)) + 4194304))))));
        int h = (int) ((((long) aspect) * ((long) w)) >> 16);
        int Q = (int) ((((long) far_plane) << 16) / ((long) (near_plane - far_plane)));
        data[0][0] = w;
        data[0][1] = 0;
        data[0][2] = 0;
        data[0][3] = 0;
        data[1][0] = 0;
        data[1][1] = h;
        data[1][2] = 0;
        data[1][3] = 0;
        data[2][0] = 0;
        data[2][1] = 0;
        data[2][2] = Q;
        data[2][3] = 65536;
        data[3][0] = 0;
        data[3][1] = 0;
        data[3][2] = -((int) ((((long) Q) * ((long) near_plane)) >> 16));
        data[3][3] = 0;
    }

    public static boolean project(int[] outpos, int[] pos) {
        setMulVec4Fast(outpos, pos, matrixCompositeFast);
        int fRHW = (int) (4294967296L / ((long) outpos[3]));
        outpos[0] = ((int) ((((long) outpos[0]) * ((long) (-fRHW))) >> 16)) + 65536;
        outpos[0] = (outpos[0] * halfWidth) + fp_viewport_x0;
        outpos[1] = ((int) ((((long) outpos[1]) * ((long) (-fRHW))) >> 16)) + 65536;
        outpos[1] = (outpos[1] * halfHeight) + fp_viewport_y0;
        outpos[2] = (int) ((((long) outpos[2]) * ((long) fRHW)) >> 16);
        outpos[3] = fRHW;
        return outpos[2] >= 0;
    }

    public static int clipProjectLine(int[][] p2, int[] v0, int[] v1) {
        vdist[0] = nearPlane.getDistFromPlane(v0);
        vdist[1] = nearPlane.getDistFromPlane(v1);
        int count = 0;
        for (int i = 0; i < 2; i++) {
            if (vdist[i] < clipMinZ) {
                count++;
            }
        }
        switch (count) {
            case 0:
                project(p2[0], v0);
                project(p2[1], v1);
                return 2;
            case 1:
                for (int i2 = 0; i2 < 3; i2++) {
                    vert[0][i2] = v0[i2];
                    vert[1][i2] = v1[i2];
                }
                for (int i3 = 0; i3 < 2; i3++) {
                    if (vdist[i3] >= clipMinZ) {
                        int a = i3;
                        int b = 1 - a;
                        vAB[0] = vert[b][0] - vert[a][0];
                        vAB[1] = vert[b][1] - vert[a][1];
                        vAB[2] = vert[b][2] - vert[a][2];
                        VecMath.norm3d(vAB, vAB);
                        int d_b = nearPlane.intersection(vert[a], vAB) - 65536;
                        vert[b][0] = vert[a][0] + ((int) ((((long) vAB[0]) * ((long) d_b)) >> 16));
                        vert[b][1] = vert[a][1] + ((int) ((((long) vAB[1]) * ((long) d_b)) >> 16));
                        vert[b][2] = vert[a][2] + ((int) ((((long) vAB[2]) * ((long) d_b)) >> 16));
                        project(p2[0], vert[a]);
                        project(p2[1], vert[b]);
                    }
                }
                return 2;
            case 2:
                return 0;
            default:
                return 0;
        }
    }

    public static int clipProjectTriangle(int[] v0, int[] v1, int[] v2) {
        vdist[0] = nearPlane.getDistFromPlane(v0);
        vdist[1] = nearPlane.getDistFromPlane(v1);
        vdist[2] = nearPlane.getDistFromPlane(v2);
        int count = 0;
        for (int i = 0; i < 3; i++) {
            if (vdist[i] < clipMinZ) {
                count++;
            }
        }
        switch (count) {
            case 0:
                project(p[0], v0);
                project(p[1], v1);
                project(p[2], v2);
                return 3;
            case 1:
                for (int i2 = 0; i2 < 3; i2++) {
                    vert[0][i2] = v0[i2];
                    vert[1][i2] = v1[i2];
                    vert[2][i2] = v2[i2];
                }
                for (int i3 = 0; i3 < 3; i3++) {
                    if (vdist[i3] < clipMinZ) {
                        int a = i3;
                        int b = (a + 1) % 3;
                        int c = (a + 2) % 3;
                        vAB[0] = vert[b][0] - vert[a][0];
                        vAB[1] = vert[b][1] - vert[a][1];
                        vAB[2] = vert[b][2] - vert[a][2];
                        vAC[0] = vert[c][0] - vert[a][0];
                        vAC[1] = vert[c][1] - vert[a][1];
                        vAC[2] = vert[c][2] - vert[a][2];
                        VecMath.norm3d(vAB, vAB);
                        VecMath.norm3d(vAC, vAC);
                        int d_b = nearPlane.intersection(vert[a], vAB) + 65536;
                        int d_c = nearPlane.intersection(vert[a], vAC) + 65536;
                        vAB[0] = vert[a][0] + ((int) ((((long) vAB[0]) * ((long) d_b)) >> 16));
                        vAB[1] = vert[a][1] + ((int) ((((long) vAB[1]) * ((long) d_b)) >> 16));
                        vAB[2] = vert[a][2] + ((int) ((((long) vAB[2]) * ((long) d_b)) >> 16));
                        vAC[0] = vert[a][0] + ((int) ((((long) vAC[0]) * ((long) d_c)) >> 16));
                        vAC[1] = vert[a][1] + ((int) ((((long) vAC[1]) * ((long) d_c)) >> 16));
                        vAC[2] = vert[a][2] + ((int) ((((long) vAC[2]) * ((long) d_c)) >> 16));
                        project(p[0], vAB);
                        project(p[1], vert[b]);
                        project(p[2], vert[c]);
                        project(p[3], vAC);
                        return 4;
                    }
                }
            case 2:
                for (int i4 = 0; i4 < 3; i4++) {
                    vert[0][i4] = v0[i4];
                    vert[1][i4] = v1[i4];
                    vert[2][i4] = v2[i4];
                }
                for (int i5 = 0; i5 < 3; i5++) {
                    if (vdist[i5] >= clipMinZ) {
                        int a2 = i5;
                        int b2 = (a2 + 1) % 3;
                        int c2 = (a2 + 2) % 3;
                        vAB[0] = vert[b2][0] - vert[a2][0];
                        vAB[1] = vert[b2][1] - vert[a2][1];
                        vAB[2] = vert[b2][2] - vert[a2][2];
                        vAC[0] = vert[c2][0] - vert[a2][0];
                        vAC[1] = vert[c2][1] - vert[a2][1];
                        vAC[2] = vert[c2][2] - vert[a2][2];
                        VecMath.norm3d(vAB, vAB);
                        VecMath.norm3d(vAC, vAC);
                        int d_b2 = nearPlane.intersection(vert[a2], vAB) - 65536;
                        int d_c2 = nearPlane.intersection(vert[a2], vAC) - 65536;
                        vert[b2][0] = vert[a2][0] + ((int) ((((long) vAB[0]) * ((long) d_b2)) >> 16));
                        vert[b2][1] = vert[a2][1] + ((int) ((((long) vAB[1]) * ((long) d_b2)) >> 16));
                        vert[b2][2] = vert[a2][2] + ((int) ((((long) vAB[2]) * ((long) d_b2)) >> 16));
                        vert[c2][0] = vert[a2][0] + ((int) ((((long) vAC[0]) * ((long) d_c2)) >> 16));
                        vert[c2][1] = vert[a2][1] + ((int) ((((long) vAC[1]) * ((long) d_c2)) >> 16));
                        vert[c2][2] = vert[a2][2] + ((int) ((((long) vAC[2]) * ((long) d_c2)) >> 16));
                        project(p[0], vert[a2]);
                        project(p[1], vert[b2]);
                        project(p[2], vert[c2]);
                        return 3;
                    }
                }
            case 3:
                return 0;
            default:
                return 0;
        }
    }

    public static void drawScreenClippedLine(fgolGraphics g, int x0, int y0, int x1, int y1) {
        if ((x0 >= 0 && x0 < renderWidth && y0 >= 0 && y0 < renderHeight) || (x1 >= 0 && x1 < renderWidth && y1 >= 0 && y1 < renderHeight)) {
            g.drawLine(x0, y0, x1, y1);
        }
    }

    public static void drawScreenClippedTri(fgolGraphics g, int x0, int y0, int x1, int y1, int x2, int y2) {
        if ((x0 >= 0 && x0 < renderWidth && y0 >= 0 && y0 < renderHeight) || ((x1 >= 0 && x1 < renderWidth && y1 >= 0 && y1 < renderHeight) || (x2 >= 0 && x2 < renderWidth && y2 >= 0 && y2 < renderHeight))) {
            GfxUtils.drawTriangle(g, x0, y0, x1, y1, x2, y2);
        }
    }

    public static void drawPoint3D(fgolGraphics g, int[] pt, int fp_size) {
        project(p[0], pt);
        GfxUtils.drawPoint(g, p[0][0] >> 16, p[0][1] >> 16);
        int r = (int) ((((long) fp_size) * ((long) (65536 - p[0][2]))) >> 16);
        if (r < 131072) {
            r = 131072;
        } else if (r > 1048576) {
            r = 1048576;
        }
        GfxUtils.drawCircle(g, p[0][0] >> 16, p[0][1] >> 16, r >> 16, 12);
    }

    public static void drawLine3D(fgolGraphics g, int[][] line_pts, int start, int end) {
        int db = 0;
        if (end < start) {
            end = start;
        } else if (end > line_pts.length) {
            end = line_pts.length;
        }
        if (start < 0) {
            start = 0;
        } else if (start > end - 1) {
            start = end - 1;
        }
        for (int i = start; i < end; i++) {
            project(p[db], line_pts[i]);
            near_dist[db] = nearPlane.getDistFromPlane(line_pts[i]);
            if (i > start && near_dist[db] > clipMinZ && near_dist[1 - db] > clipMinZ) {
                g.drawLine(p[db][0] >> 16, p[db][1] >> 16, p[1 - db][0] >> 16, p[1 - db][1] >> 16);
                g.drawLine((p[db][0] >> 16) + 1, p[db][1] >> 16, (p[1 - db][0] >> 16) + 1, p[1 - db][1] >> 16);
            }
            p[1 - db][0] = p[db][0];
            p[1 - db][1] = p[db][1];
            near_dist[1 - db] = near_dist[db];
            db = 1 - db;
        }
    }

    public static void drawIndexedLine3D(fgolGraphics g, int[][] line_pts, short[] line_idx) {
        for (int i = 1; i < line_idx.length; i++) {
            if (clipProjectLine(p, line_pts[line_idx[i - 1]], line_pts[line_idx[i]]) == 2) {
                drawScreenClippedLine(g, p[0][0] >> 16, p[0][1] >> 16, p[1][0] >> 16, p[1][1] >> 16);
                drawScreenClippedLine(g, (p[0][0] >> 16) - 1, p[0][1] >> 16, (p[1][0] >> 16) - 1, p[1][1] >> 16);
            }
        }
    }

    public static void drawIndexedTri3D(fgolGraphics fgolgraphics, int[][] iArr, short[] sArr) {
        int length;
        int length2;
        int length3;
        for (int i = 0; i < sArr.length; i += 3) {
            if (sArr[i + 0] < 0) {
                length = 0;
            } else {
                length = sArr[i + 0] > iArr.length + (-1) ? iArr.length - 1 : sArr[i + 0];
            }
            if (sArr[i + 1] < 0) {
                length2 = 0;
            } else {
                length2 = sArr[i + 1] > iArr.length + (-1) ? iArr.length - 1 : sArr[i + 1];
            }
            if (sArr[i + 2] < 0) {
                length3 = 0;
            } else {
                length3 = sArr[i + 2] > iArr.length + (-1) ? iArr.length - 1 : sArr[i + 2];
            }
            int iClipProjectTriangle = clipProjectTriangle(iArr[length], iArr[length2], iArr[length3]);
            if (iClipProjectTriangle >= 3) {
                drawScreenClippedTri(fgolgraphics, p[0][0] >> 16, p[0][1] >> 16, p[1][0] >> 16, p[1][1] >> 16, p[2][0] >> 16, p[2][1] >> 16);
                if (iClipProjectTriangle == 4) {
                    drawScreenClippedTri(fgolgraphics, p[3][0] >> 16, p[3][1] >> 16, p[1][0] >> 16, p[1][1] >> 16, p[2][0] >> 16, p[2][1] >> 16);
                }
            }
        }
    }
}
