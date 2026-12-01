package com.fgol.game;

import com.fgol.lib.sys.FixedPoint;
import com.fgol.lib.sys.VecMath;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class CollPrimitive {
    public static final int ePrimAABB = 0;
    public static final int ePrimCircle = 2;
    public static final int ePrimNone = -1;
    public static final int ePrimOBB = 1;
    public static final int ePrimTriangle = 3;
    public int ang;
    public int fpCosAng;
    public int fpSinAng;
    public int primType;
    public int r0;
    public int r1;
    public static int[] tempPos = new int[2];
    public static int[] tempPos2 = new int[2];
    public static int[] tempPos3 = new int[2];
    public static int[] tempPos4 = new int[2];
    public static int[] tempPos5 = new int[2];
    public static int[] tempPos6 = new int[2];
    public static int[] tempPos7 = new int[2];
    public static int[] tempRect = new int[4];
    public static int[] tempRect2 = new int[4];
    private static int[] box0tl = new int[2];
    private static int[] box0tr = new int[2];
    private static int[] box0bl = new int[2];
    private static int[] box0br = new int[2];
    private static int[] box1tl = new int[2];
    private static int[] box1tr = new int[2];
    private static int[] box1bl = new int[2];
    private static int[] box1br = new int[2];
    private static int[][] poly0verts = new int[4][];
    private static int[][] poly1verts = new int[4][];
    private static int[][] polyVerts = new int[4][];
    private static int[] polyVertsIndex = new int[4];
    private static int[][] projectedVerts = {new int[]{0, 0}, new int[]{0, 0}, new int[]{0, 0}, new int[]{0, 0}};
    private static int[] vertDepths = new int[4];
    public int[] p0 = new int[2];
    public int[] p1 = new int[2];
    public int[] p2 = new int[2];
    public int[] pmin = new int[2];
    public int[] pmax = new int[2];

    public CollPrimitive() {
        reset();
    }

    public void reset() {
        this.primType = -1;
        int[] iArr = this.pmin;
        this.pmin[1] = 0;
        iArr[0] = 0;
        int[] iArr2 = this.pmax;
        this.pmax[1] = 0;
        iArr2[0] = 0;
    }

    public void initCircle(int[] c, int radius) {
        this.primType = 2;
        this.p0[0] = c[0];
        this.p0[1] = c[1];
        this.r0 = radius;
        this.r1 = (int) ((((long) radius) * ((long) radius)) >> 16);
    }

    public void initAABB(int[] c, int halfWidth, int halfHeight) {
        this.primType = 0;
        this.p0[0] = c[0];
        this.p0[1] = c[1];
        this.r0 = halfWidth;
        this.r1 = halfHeight;
    }

    public void initOBB(int[] c, int halfWidth, int halfHeight, int rot) {
        this.primType = 1;
        this.p0[0] = c[0];
        this.p0[1] = c[1];
        this.r0 = halfWidth;
        this.r1 = halfHeight;
        this.ang = rot;
        this.fpSinAng = FixedPoint.sinLut(rot);
        this.fpCosAng = FixedPoint.sinLut(4194304 + rot);
    }

    public void initTriangle(int[] t0, int[] t1, int[] t2, boolean forceClockwise) {
        boolean flip = false;
        if (forceClockwise) {
            tempPos[0] = t1[0] - t0[0];
            tempPos[1] = t1[1] - t0[1];
            tempPos2[0] = t2[0] - t0[0];
            tempPos2[1] = t2[1] - t0[1];
            flip = ((int) ((((long) tempPos[0]) * ((long) tempPos2[1])) >> 16)) - ((int) ((((long) tempPos[1]) * ((long) tempPos2[0])) >> 16)) < 0;
        }
        this.primType = 3;
        this.p0[0] = t0[0];
        this.p0[1] = t0[1];
        if (flip) {
            this.p1[0] = t2[0];
            this.p1[1] = t2[1];
            this.p2[0] = t1[0];
            this.p2[1] = t1[1];
            return;
        }
        this.p1[0] = t1[0];
        this.p1[1] = t1[1];
        this.p2[0] = t2[0];
        this.p2[1] = t2[1];
    }

    public void transform(CollPrimitive source, int[] transPos, int transRot, int transScale, boolean transFlip) {
        int fpSin;
        int fpCos;
        int w;
        int h;
        if (transRot == 0) {
            fpSin = 0;
            fpCos = 65536;
        } else {
            fpSin = FixedPoint.sinLut(transRot);
            fpCos = FixedPoint.sinLut(4194304 + transRot);
        }
        switch (this.primType) {
            case 0:
                int cx = source.p0[0];
                int cy = source.p0[1];
                if (cx == 0 && cy == 0) {
                    this.p0[0] = transPos[0];
                    this.p0[1] = transPos[1];
                    if (transScale == 65536) {
                        this.r0 = source.r0;
                        this.r1 = source.r1;
                    } else {
                        this.r0 = (int) ((((long) source.r0) * ((long) transScale)) >> 16);
                        this.r1 = (int) ((((long) source.r1) * ((long) transScale)) >> 16);
                    }
                } else if (transFlip) {
                    if (transRot == 0) {
                        if (transScale == 65536) {
                            this.p0[0] = transPos[0] - source.p0[0];
                            this.p0[1] = transPos[1] + source.p0[1];
                            this.r0 = source.r0;
                            this.r1 = source.r1;
                        } else {
                            this.p0[0] = transPos[0] - ((int) ((((long) source.p0[0]) * ((long) transScale)) >> 16));
                            this.p0[1] = transPos[1] + ((int) ((((long) source.p0[1]) * ((long) transScale)) >> 16));
                            this.r0 = (int) ((((long) source.r0) * ((long) transScale)) >> 16);
                            this.r1 = (int) ((((long) source.r1) * ((long) transScale)) >> 16);
                        }
                    } else {
                        this.p0[0] = ((int) ((((long) (-cx)) * ((long) fpCos)) >> 16)) - ((int) ((((long) cy) * ((long) fpSin)) >> 16));
                        this.p0[1] = ((int) ((((long) (-cx)) * ((long) fpSin)) >> 16)) + ((int) ((((long) cy) * ((long) fpCos)) >> 16));
                        if (transScale == 65536) {
                            this.p0[0] = this.p0[0] + transPos[0];
                            this.p0[1] = this.p0[1] + transPos[1];
                            this.r0 = source.r0;
                            this.r1 = source.r1;
                        } else {
                            this.p0[0] = transPos[0] + ((int) ((((long) this.p0[0]) * ((long) transScale)) >> 16));
                            this.p0[1] = transPos[1] + ((int) ((((long) this.p0[1]) * ((long) transScale)) >> 16));
                            this.r0 = (int) ((((long) source.r0) * ((long) transScale)) >> 16);
                            this.r1 = (int) ((((long) source.r1) * ((long) transScale)) >> 16);
                        }
                    }
                } else if (transRot == 0) {
                    if (transScale == 65536) {
                        this.p0[0] = source.p0[0] + transPos[0];
                        this.p0[1] = source.p0[1] + transPos[1];
                        this.r0 = source.r0;
                        this.r1 = source.r1;
                    } else {
                        this.p0[0] = transPos[0] + ((int) ((((long) source.p0[0]) * ((long) transScale)) >> 16));
                        this.p0[1] = transPos[1] + ((int) ((((long) source.p0[1]) * ((long) transScale)) >> 16));
                        this.r0 = (int) ((((long) source.r0) * ((long) transScale)) >> 16);
                        this.r1 = (int) ((((long) source.r1) * ((long) transScale)) >> 16);
                    }
                } else {
                    this.p0[0] = ((int) ((((long) cx) * ((long) fpCos)) >> 16)) - ((int) ((((long) cy) * ((long) fpSin)) >> 16));
                    this.p0[1] = ((int) ((((long) cx) * ((long) fpSin)) >> 16)) + ((int) ((((long) cy) * ((long) fpCos)) >> 16));
                    if (transScale == 65536) {
                        this.p0[0] = this.p0[0] + transPos[0];
                        this.p0[1] = this.p0[1] + transPos[1];
                        this.r0 = source.r0;
                        this.r1 = source.r1;
                    } else {
                        this.p0[0] = transPos[0] + ((int) ((((long) this.p0[0]) * ((long) transScale)) >> 16));
                        this.p0[1] = transPos[1] + ((int) ((((long) this.p0[1]) * ((long) transScale)) >> 16));
                        this.r0 = (int) ((((long) source.r0) * ((long) transScale)) >> 16);
                        this.r1 = (int) ((((long) source.r1) * ((long) transScale)) >> 16);
                    }
                }
                this.pmin[0] = this.p0[0] - this.r0;
                this.pmin[1] = this.p0[1] - this.r1;
                this.pmax[0] = this.p0[0] + this.r0;
                this.pmax[1] = this.p0[1] + this.r1;
                break;
            case 1:
                int cx2 = source.p0[0];
                int cy2 = source.p0[1];
                if (cx2 == 0 && cy2 == 0) {
                    this.p0[0] = transPos[0];
                    this.p0[1] = transPos[1];
                    if (transScale == 65536) {
                        this.r0 = source.r0;
                        this.r1 = source.r1;
                    } else {
                        this.r0 = (int) ((((long) source.r0) * ((long) transScale)) >> 16);
                        this.r1 = (int) ((((long) source.r1) * ((long) transScale)) >> 16);
                    }
                } else if (transFlip) {
                    if (transRot == 0) {
                        if (transScale == 65536) {
                            this.p0[0] = transPos[0] - source.p0[0];
                            this.p0[1] = transPos[1] + source.p0[1];
                            this.r0 = source.r0;
                            this.r1 = source.r1;
                        } else {
                            this.p0[0] = transPos[0] - ((int) ((((long) source.p0[0]) * ((long) transScale)) >> 16));
                            this.p0[1] = transPos[1] + ((int) ((((long) source.p0[1]) * ((long) transScale)) >> 16));
                            this.r0 = (int) ((((long) source.r0) * ((long) transScale)) >> 16);
                            this.r1 = (int) ((((long) source.r1) * ((long) transScale)) >> 16);
                        }
                    } else {
                        this.p0[0] = ((int) ((((long) (-cx2)) * ((long) fpCos)) >> 16)) - ((int) ((((long) cy2) * ((long) fpSin)) >> 16));
                        this.p0[1] = ((int) ((((long) (-cx2)) * ((long) fpSin)) >> 16)) + ((int) ((((long) cy2) * ((long) fpCos)) >> 16));
                        if (transScale == 65536) {
                            this.p0[0] = this.p0[0] + transPos[0];
                            this.p0[1] = this.p0[1] + transPos[1];
                            this.r0 = source.r0;
                            this.r1 = source.r1;
                        } else {
                            this.p0[0] = transPos[0] + ((int) ((((long) this.p0[0]) * ((long) transScale)) >> 16));
                            this.p0[1] = transPos[1] + ((int) ((((long) this.p0[1]) * ((long) transScale)) >> 16));
                            this.r0 = (int) ((((long) source.r0) * ((long) transScale)) >> 16);
                            this.r1 = (int) ((((long) source.r1) * ((long) transScale)) >> 16);
                        }
                    }
                } else if (transRot == 0) {
                    if (transScale == 65536) {
                        this.p0[0] = source.p0[0] + transPos[0];
                        this.p0[1] = source.p0[1] + transPos[1];
                        this.r0 = source.r0;
                        this.r1 = source.r1;
                    } else {
                        this.p0[0] = transPos[0] + ((int) ((((long) source.p0[0]) * ((long) transScale)) >> 16));
                        this.p0[1] = transPos[1] + ((int) ((((long) source.p0[1]) * ((long) transScale)) >> 16));
                        this.r0 = (int) ((((long) source.r0) * ((long) transScale)) >> 16);
                        this.r1 = (int) ((((long) source.r1) * ((long) transScale)) >> 16);
                    }
                } else {
                    this.p0[0] = ((int) ((((long) cx2) * ((long) fpCos)) >> 16)) - ((int) ((((long) cy2) * ((long) fpSin)) >> 16));
                    this.p0[1] = ((int) ((((long) cx2) * ((long) fpSin)) >> 16)) + ((int) ((((long) cy2) * ((long) fpCos)) >> 16));
                    if (transScale == 65536) {
                        this.p0[0] = this.p0[0] + transPos[0];
                        this.p0[1] = this.p0[1] + transPos[1];
                        this.r0 = source.r0;
                        this.r1 = source.r1;
                    } else {
                        this.p0[0] = transPos[0] + ((int) ((((long) this.p0[0]) * ((long) transScale)) >> 16));
                        this.p0[1] = transPos[1] + ((int) ((((long) this.p0[1]) * ((long) transScale)) >> 16));
                        this.r0 = (int) ((((long) source.r0) * ((long) transScale)) >> 16);
                        this.r1 = (int) ((((long) source.r1) * ((long) transScale)) >> 16);
                    }
                }
                this.ang = (source.ang + transRot) & 16777215;
                if (this.ang == 0) {
                    w = this.r0;
                    h = this.r1;
                    this.fpSinAng = 0;
                    this.fpCosAng = 65536;
                } else {
                    if (this.ang != transRot) {
                        fpSin = FixedPoint.sinLut(this.ang);
                        fpCos = FixedPoint.sinLut(this.ang + 4194304);
                    }
                    this.fpSinAng = fpSin;
                    this.fpCosAng = fpCos;
                    if (fpSin < 0) {
                        fpSin = -fpSin;
                    }
                    if (fpCos < 0) {
                        fpCos = -fpCos;
                    }
                    w = ((int) ((((long) this.r0) * ((long) fpCos)) >> 16)) + ((int) ((((long) this.r1) * ((long) fpSin)) >> 16));
                    h = ((int) ((((long) this.r1) * ((long) fpCos)) >> 16)) + ((int) ((((long) this.r0) * ((long) fpSin)) >> 16));
                }
                this.pmin[0] = this.p0[0] - w;
                this.pmin[1] = this.p0[1] - h;
                this.pmax[0] = this.p0[0] + w;
                this.pmax[1] = this.p0[1] + h;
                break;
            case 2:
                int cx3 = source.p0[0];
                int cy3 = source.p0[1];
                if (cx3 == 0 && cy3 == 0) {
                    this.p0[0] = transPos[0];
                    this.p0[1] = transPos[1];
                    if (transScale == 65536) {
                        this.r0 = source.r0;
                        this.r1 = source.r1;
                    } else {
                        this.r0 = (int) ((((long) source.r0) * ((long) transScale)) >> 16);
                        this.r1 = (int) ((((long) this.r0) * ((long) this.r0)) >> 16);
                    }
                } else if (transFlip) {
                    if (transRot == 0) {
                        if (transScale == 65536) {
                            this.p0[0] = transPos[0] - cx3;
                            this.p0[1] = transPos[1] + cy3;
                            this.r0 = source.r0;
                            this.r1 = source.r1;
                        } else {
                            this.p0[0] = transPos[0] - ((int) ((((long) source.p0[0]) * ((long) transScale)) >> 16));
                            this.p0[1] = transPos[1] + ((int) ((((long) source.p0[1]) * ((long) transScale)) >> 16));
                            this.r0 = (int) ((((long) source.r0) * ((long) transScale)) >> 16);
                            this.r1 = (int) ((((long) this.r0) * ((long) this.r0)) >> 16);
                        }
                    } else {
                        this.p0[0] = ((int) ((((long) (-cx3)) * ((long) fpCos)) >> 16)) - ((int) ((((long) cy3) * ((long) fpSin)) >> 16));
                        this.p0[1] = ((int) ((((long) (-cx3)) * ((long) fpSin)) >> 16)) + ((int) ((((long) cy3) * ((long) fpCos)) >> 16));
                        if (transScale == 65536) {
                            this.p0[0] = this.p0[0] + transPos[0];
                            this.p0[1] = this.p0[1] + transPos[1];
                            this.r0 = source.r0;
                            this.r1 = source.r1;
                        } else {
                            this.p0[0] = transPos[0] + ((int) ((((long) this.p0[0]) * ((long) transScale)) >> 16));
                            this.p0[1] = transPos[1] + ((int) ((((long) this.p0[1]) * ((long) transScale)) >> 16));
                            this.r0 = (int) ((((long) source.r0) * ((long) transScale)) >> 16);
                            this.r1 = (int) ((((long) this.r0) * ((long) this.r0)) >> 16);
                        }
                    }
                } else if (transRot == 0) {
                    if (transScale == 65536) {
                        this.p0[0] = source.p0[0] + transPos[0];
                        this.p0[1] = source.p0[1] + transPos[1];
                        this.r0 = source.r0;
                        this.r1 = source.r1;
                    } else {
                        this.p0[0] = transPos[0] + ((int) ((((long) source.p0[0]) * ((long) transScale)) >> 16));
                        this.p0[1] = transPos[1] + ((int) ((((long) source.p0[1]) * ((long) transScale)) >> 16));
                        this.r0 = (int) ((((long) source.r0) * ((long) transScale)) >> 16);
                        this.r1 = (int) ((((long) this.r0) * ((long) this.r0)) >> 16);
                    }
                } else {
                    this.p0[0] = ((int) ((((long) cx3) * ((long) fpCos)) >> 16)) - ((int) ((((long) cy3) * ((long) fpSin)) >> 16));
                    this.p0[1] = ((int) ((((long) cx3) * ((long) fpSin)) >> 16)) + ((int) ((((long) cy3) * ((long) fpCos)) >> 16));
                    if (transScale == 65536) {
                        this.p0[0] = this.p0[0] + transPos[0];
                        this.p0[1] = this.p0[1] + transPos[1];
                        this.r0 = source.r0;
                        this.r1 = source.r1;
                    } else {
                        this.p0[0] = transPos[0] + ((int) ((((long) this.p0[0]) * ((long) transScale)) >> 16));
                        this.p0[1] = transPos[1] + ((int) ((((long) this.p0[1]) * ((long) transScale)) >> 16));
                        this.r0 = (int) ((((long) source.r0) * ((long) transScale)) >> 16);
                        this.r1 = (int) ((((long) this.r0) * ((long) this.r0)) >> 16);
                    }
                }
                this.pmin[0] = this.p0[0] - this.r0;
                this.pmin[1] = this.p0[1] - this.r0;
                this.pmax[0] = this.p0[0] + this.r0;
                this.pmax[1] = this.p0[1] + this.r0;
                break;
            case 3:
                if (transFlip) {
                    if (transRot == 0) {
                        if (transScale == 65536) {
                            this.p1[0] = transPos[0] - source.p0[0];
                            this.p1[1] = transPos[1] + source.p0[1];
                            this.p0[0] = transPos[0] - source.p1[0];
                            this.p0[1] = transPos[1] + source.p1[1];
                            this.p2[0] = transPos[0] - source.p2[0];
                            this.p2[1] = transPos[1] + source.p2[1];
                        } else {
                            this.p1[0] = transPos[0] - ((int) ((((long) source.p0[0]) * ((long) transScale)) >> 16));
                            this.p1[1] = transPos[1] + ((int) ((((long) source.p0[1]) * ((long) transScale)) >> 16));
                            this.p0[0] = transPos[0] - ((int) ((((long) source.p1[0]) * ((long) transScale)) >> 16));
                            this.p0[1] = transPos[1] + ((int) ((((long) source.p1[1]) * ((long) transScale)) >> 16));
                            this.p2[0] = transPos[0] - ((int) ((((long) source.p2[0]) * ((long) transScale)) >> 16));
                            this.p2[1] = transPos[1] + ((int) ((((long) source.p2[1]) * ((long) transScale)) >> 16));
                        }
                    } else {
                        int cx4 = -source.p0[0];
                        int cy4 = source.p0[1];
                        this.p1[0] = ((int) ((((long) cx4) * ((long) fpCos)) >> 16)) - ((int) ((((long) cy4) * ((long) fpSin)) >> 16));
                        this.p1[1] = ((int) ((((long) cx4) * ((long) fpSin)) >> 16)) + ((int) ((((long) cy4) * ((long) fpCos)) >> 16));
                        int cx5 = -source.p1[0];
                        int cy5 = source.p1[1];
                        this.p0[0] = ((int) ((((long) cx5) * ((long) fpCos)) >> 16)) - ((int) ((((long) cy5) * ((long) fpSin)) >> 16));
                        this.p0[1] = ((int) ((((long) cx5) * ((long) fpSin)) >> 16)) + ((int) ((((long) cy5) * ((long) fpCos)) >> 16));
                        int cx6 = -source.p2[0];
                        int cy6 = source.p2[1];
                        this.p2[0] = ((int) ((((long) cx6) * ((long) fpCos)) >> 16)) - ((int) ((((long) cy6) * ((long) fpSin)) >> 16));
                        this.p2[1] = ((int) ((((long) cx6) * ((long) fpSin)) >> 16)) + ((int) ((((long) cy6) * ((long) fpCos)) >> 16));
                        if (transScale == 65536) {
                            this.p0[0] = this.p0[0] + transPos[0];
                            this.p0[1] = this.p0[1] + transPos[1];
                            this.p1[0] = this.p1[0] + transPos[0];
                            this.p1[1] = this.p1[1] + transPos[1];
                            this.p2[0] = this.p2[0] + transPos[0];
                            this.p2[1] = this.p2[1] + transPos[1];
                        } else {
                            this.p0[0] = transPos[0] + ((int) ((((long) this.p0[0]) * ((long) transScale)) >> 16));
                            this.p0[1] = transPos[1] + ((int) ((((long) this.p0[1]) * ((long) transScale)) >> 16));
                            this.p1[0] = transPos[0] + ((int) ((((long) this.p1[0]) * ((long) transScale)) >> 16));
                            this.p1[1] = transPos[1] + ((int) ((((long) this.p1[1]) * ((long) transScale)) >> 16));
                            this.p2[0] = transPos[0] + ((int) ((((long) this.p2[0]) * ((long) transScale)) >> 16));
                            this.p2[1] = transPos[1] + ((int) ((((long) this.p2[1]) * ((long) transScale)) >> 16));
                        }
                    }
                } else if (transRot == 0) {
                    if (transScale == 65536) {
                        this.p0[0] = source.p0[0] + transPos[0];
                        this.p0[1] = source.p0[1] + transPos[1];
                        this.p1[0] = source.p1[0] + transPos[0];
                        this.p1[1] = source.p1[1] + transPos[1];
                        this.p2[0] = source.p2[0] + transPos[0];
                        this.p2[1] = source.p2[1] + transPos[1];
                    } else {
                        this.p0[0] = transPos[0] + ((int) ((((long) source.p0[0]) * ((long) transScale)) >> 16));
                        this.p0[1] = transPos[1] + ((int) ((((long) source.p0[1]) * ((long) transScale)) >> 16));
                        this.p1[0] = transPos[0] + ((int) ((((long) source.p1[0]) * ((long) transScale)) >> 16));
                        this.p1[1] = transPos[1] + ((int) ((((long) source.p1[1]) * ((long) transScale)) >> 16));
                        this.p2[0] = transPos[0] + ((int) ((((long) source.p2[0]) * ((long) transScale)) >> 16));
                        this.p2[1] = transPos[1] + ((int) ((((long) source.p2[1]) * ((long) transScale)) >> 16));
                    }
                } else {
                    int cx7 = source.p0[0];
                    int cy7 = source.p0[1];
                    this.p0[0] = ((int) ((((long) cx7) * ((long) fpCos)) >> 16)) - ((int) ((((long) cy7) * ((long) fpSin)) >> 16));
                    this.p0[1] = ((int) ((((long) cx7) * ((long) fpSin)) >> 16)) + ((int) ((((long) cy7) * ((long) fpCos)) >> 16));
                    int cx8 = source.p1[0];
                    int cy8 = source.p1[1];
                    this.p1[0] = ((int) ((((long) cx8) * ((long) fpCos)) >> 16)) - ((int) ((((long) cy8) * ((long) fpSin)) >> 16));
                    this.p1[1] = ((int) ((((long) cx8) * ((long) fpSin)) >> 16)) + ((int) ((((long) cy8) * ((long) fpCos)) >> 16));
                    int cx9 = source.p2[0];
                    int cy9 = source.p2[1];
                    this.p2[0] = ((int) ((((long) cx9) * ((long) fpCos)) >> 16)) - ((int) ((((long) cy9) * ((long) fpSin)) >> 16));
                    this.p2[1] = ((int) ((((long) cx9) * ((long) fpSin)) >> 16)) + ((int) ((((long) cy9) * ((long) fpCos)) >> 16));
                    if (transScale == 65536) {
                        this.p0[0] = this.p0[0] + transPos[0];
                        this.p0[1] = this.p0[1] + transPos[1];
                        this.p1[0] = this.p1[0] + transPos[0];
                        this.p1[1] = this.p1[1] + transPos[1];
                        this.p2[0] = this.p2[0] + transPos[0];
                        this.p2[1] = this.p2[1] + transPos[1];
                    } else {
                        this.p0[0] = transPos[0] + ((int) ((((long) this.p0[0]) * ((long) transScale)) >> 16));
                        this.p0[1] = transPos[1] + ((int) ((((long) this.p0[1]) * ((long) transScale)) >> 16));
                        this.p1[0] = transPos[0] + ((int) ((((long) this.p1[0]) * ((long) transScale)) >> 16));
                        this.p1[1] = transPos[1] + ((int) ((((long) this.p1[1]) * ((long) transScale)) >> 16));
                        this.p2[0] = transPos[0] + ((int) ((((long) this.p2[0]) * ((long) transScale)) >> 16));
                        this.p2[1] = transPos[1] + ((int) ((((long) this.p2[1]) * ((long) transScale)) >> 16));
                    }
                }
                int m = this.p0[0] < this.p1[0] ? this.p0[0] : this.p1[0];
                int[] iArr = this.pmin;
                if (m >= this.p2[0]) {
                    m = this.p2[0];
                }
                iArr[0] = m;
                int m2 = this.p0[1] < this.p1[1] ? this.p0[1] : this.p1[1];
                int[] iArr2 = this.pmin;
                if (m2 >= this.p2[1]) {
                    m2 = this.p2[1];
                }
                iArr2[1] = m2;
                int m3 = this.p0[0] > this.p1[0] ? this.p0[0] : this.p1[0];
                int[] iArr3 = this.pmax;
                if (m3 <= this.p2[0]) {
                    m3 = this.p2[0];
                }
                iArr3[0] = m3;
                int m4 = this.p0[1] > this.p1[1] ? this.p0[1] : this.p1[1];
                int[] iArr4 = this.pmax;
                if (m4 <= this.p2[1]) {
                    m4 = this.p2[1];
                }
                iArr4[1] = m4;
                break;
        }
    }

    public void getOBBVerts(int[] tl, int[] tr, int[] bl, int[] br) {
        int xsin = (int) ((((long) this.r0) * ((long) this.fpSinAng)) >> 16);
        int xcos = (int) ((((long) this.r0) * ((long) this.fpCosAng)) >> 16);
        int ysin = (int) ((((long) this.r1) * ((long) this.fpSinAng)) >> 16);
        int ycos = (int) ((((long) this.r1) * ((long) this.fpCosAng)) >> 16);
        int cx = this.p0[0];
        int cy = this.p0[1];
        tl[0] = (cx - xcos) + ysin;
        tl[1] = (cy - xsin) - ycos;
        tr[0] = cx + xcos + ysin;
        tr[1] = (cy + xsin) - ycos;
        bl[0] = (cx - xcos) - ysin;
        bl[1] = (cy - xsin) + ycos;
        br[0] = (cx + xcos) - ysin;
        br[1] = cy + xsin + ycos;
    }

    public void getAABBVerts(int[] tl, int[] tr, int[] bl, int[] br) {
        tl[0] = this.pmin[0];
        tl[1] = this.pmin[1];
        tr[0] = this.pmax[0];
        tr[1] = this.pmin[1];
        bl[0] = this.pmin[0];
        bl[1] = this.pmax[1];
        br[0] = this.pmax[0];
        br[1] = this.pmax[1];
    }

    public void debugDraw(int col, boolean persist) {
    }

    public static boolean test(CollRequest req, CollPrimitive a, CollPrimitive b) {
        if (a.pmin[0] > b.pmax[0] || a.pmax[0] < b.pmin[0] || a.pmin[1] > b.pmax[1] || a.pmax[1] < b.pmin[1]) {
            return false;
        }
        int typeCombo = a.primType | (b.primType << 4);
        switch (typeCombo) {
            case 0:
                return testAABBVsAABB(req, a, b, false);
            case 1:
                return testAABBVsOBB(req, b, a, true);
            case 2:
                return testAABBVsCircle(req, b, a, true);
            case 3:
                return testAABBVsTriangle(req, b, a, true);
            case 16:
                return testAABBVsOBB(req, a, b, false);
            case 17:
                return testOBBVsOBB(req, a, b, false);
            case 18:
                return testOBBVsCircle(req, b, a, true);
            case 19:
                return testOBBVsTriangle(req, b, a, true);
            case 32:
                return testAABBVsCircle(req, a, b, false);
            case 33:
                return testOBBVsCircle(req, a, b, false);
            case 34:
                return testCircleVsCircle(req, a, b, false);
            case 35:
                return testCircleVsTriangle(req, b, a, true);
            case 48:
                return testAABBVsTriangle(req, a, b, false);
            case 49:
                return testOBBVsTriangle(req, a, b, false);
            case 50:
                return testCircleVsTriangle(req, a, b, false);
            case 51:
                return testTriangleVsTriangle(req, a, b, false);
            default:
                return false;
        }
    }

    public boolean testPoint(int[] p) {
        if (p[0] < this.pmin[0] || p[0] > this.pmax[0] || p[1] < this.pmin[1] || p[1] > this.pmax[1]) {
            return false;
        }
        switch (this.primType) {
            case 0:
                return true;
            case 1:
                return testPointVsOBB(this, p);
            case 2:
                return testPointVsCircle(this, p);
            case 3:
                return testPointVsTriangle(this, p);
            default:
                return false;
        }
    }

    public boolean testLineBoolean(int[] s, int[] e) {
        if ((s[0] > e[0] ? s[0] : e[0]) >= this.pmin[0]) {
            if ((s[0] < e[0] ? s[0] : e[0]) <= this.pmax[0]) {
                if ((s[1] > e[1] ? s[1] : e[1]) >= this.pmin[1]) {
                    if ((s[1] < e[1] ? s[1] : e[1]) <= this.pmax[1]) {
                        switch (this.primType) {
                            case 0:
                                return testLineVsAABB(this, s, e);
                            case 1:
                                return testLineVsOBB(this, s, e);
                            case 2:
                                return testLineVsCircle(this, s, e);
                            case 3:
                                return testLineVsTriangle(this, s, e);
                            default:
                                return false;
                        }
                    }
                }
            }
        }
        return false;
    }

    public boolean testRay(CollRequest req, int[] s, int[] e) {
        if ((s[0] > e[0] ? s[0] : e[0]) >= this.pmin[0]) {
            if ((s[0] < e[0] ? s[0] : e[0]) <= this.pmax[0]) {
                if ((s[1] > e[1] ? s[1] : e[1]) >= this.pmin[1]) {
                    if ((s[1] < e[1] ? s[1] : e[1]) <= this.pmax[1]) {
                        switch (this.primType) {
                            case 0:
                                return testRayVsAABB(req, this, s, e);
                            case 1:
                                return testRayVsOBB(req, this, s, e);
                            case 2:
                                return testRayVsCircle(req, this, s, e);
                            case 3:
                                return testRayVsTriangle(req, this, s, e);
                            default:
                                return false;
                        }
                    }
                }
            }
        }
        return false;
    }

    public static boolean getLineSegmentIntersect(int[] out, int[] a, int[] b, int[] c, int[] d) {
        if ((a[0] < b[0] ? a[0] : b[0]) <= (c[0] > d[0] ? c[0] : d[0])) {
            if ((a[0] > b[0] ? a[0] : b[0]) >= (c[0] < d[0] ? c[0] : d[0])) {
                if ((a[1] < b[1] ? a[1] : b[1]) <= (c[1] > d[1] ? c[1] : d[1])) {
                    if ((a[1] > b[1] ? a[1] : b[1]) >= (c[1] < d[1] ? c[1] : d[1])) {
                        int abdx = b[0] - a[0];
                        int abdy = b[1] - a[1];
                        int cddx = d[0] - c[0];
                        int cddy = d[1] - c[1];
                        int cadx = a[0] - c[0];
                        int acdy = c[1] - a[1];
                        int num = ((int) ((((long) cddy) * ((long) cadx)) >> 16)) + ((int) ((((long) cddx) * ((long) acdy)) >> 16));
                        int den = ((int) ((((long) cddx) * ((long) abdy)) >> 16)) - ((int) ((((long) cddy) * ((long) abdx)) >> 16));
                        if (den > -16 && den < 16) {
                            return false;
                        }
                        if ((num < 0 ? -num : num) > (den < 0 ? -den : den) || (num ^ den) < 0) {
                            return false;
                        }
                        int num2 = ((int) ((((long) abdy) * ((long) cadx)) >> 16)) + ((int) ((((long) abdx) * ((long) acdy)) >> 16));
                        if ((num2 < 0 ? -num2 : num2) > (den < 0 ? -den : den) || (num2 ^ den) < 0) {
                            return false;
                        }
                        if (out == null) {
                            return true;
                        }
                        int t = (int) ((((long) num) << 16) / ((long) den));
                        if (t < 0) {
                            t = 0;
                        } else if (t > 65536) {
                            t = 65536;
                        }
                        out[0] = b[0] - a[0];
                        out[1] = b[1] - a[1];
                        out[0] = a[0] + ((int) ((((long) out[0]) * ((long) t)) >> 16));
                        out[1] = a[1] + ((int) ((((long) out[1]) * ((long) t)) >> 16));
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public static boolean getRayLineSegmentIntersect(CollRequest req, int[] a, int[] b, int[] c, int[] d) {
        if ((a[0] < b[0] ? a[0] : b[0]) <= (c[0] > d[0] ? c[0] : d[0])) {
            if ((a[0] > b[0] ? a[0] : b[0]) >= (c[0] < d[0] ? c[0] : d[0])) {
                if ((a[1] < b[1] ? a[1] : b[1]) <= (c[1] > d[1] ? c[1] : d[1])) {
                    if ((a[1] > b[1] ? a[1] : b[1]) >= (c[1] < d[1] ? c[1] : d[1])) {
                        int abdx = b[0] - a[0];
                        int abdy = b[1] - a[1];
                        int cddx = d[0] - c[0];
                        int cddy = d[1] - c[1];
                        int cadx = a[0] - c[0];
                        int acdy = c[1] - a[1];
                        int num = ((int) ((((long) cddy) * ((long) cadx)) >> 16)) + ((int) ((((long) cddx) * ((long) acdy)) >> 16));
                        int den = ((int) ((((long) cddx) * ((long) abdy)) >> 16)) - ((int) ((((long) cddy) * ((long) abdx)) >> 16));
                        if (den > -16 && den < 16) {
                            return false;
                        }
                        if ((num < 0 ? -num : num) > (den < 0 ? -den : den) || (num ^ den) < 0) {
                            return false;
                        }
                        int num2 = ((int) ((((long) abdy) * ((long) cadx)) >> 16)) + ((int) ((((long) abdx) * ((long) acdy)) >> 16));
                        if ((num2 < 0 ? -num2 : num2) > (den < 0 ? -den : den) || (num2 ^ den) < 0) {
                            return false;
                        }
                        int t = (int) ((((long) num) << 16) / ((long) den));
                        if (t < 0) {
                            t = 0;
                        } else if (t > 65536) {
                            t = 65536;
                        }
                        if (t > req.fpHitRayT) {
                            return false;
                        }
                        req.fpHitPos[0] = b[0] - a[0];
                        req.fpHitPos[1] = b[1] - a[1];
                        req.fpHitPos[0] = a[0] + ((int) ((((long) req.fpHitPos[0]) * ((long) t)) >> 16));
                        req.fpHitPos[1] = a[1] + ((int) ((((long) req.fpHitPos[1]) * ((long) t)) >> 16));
                        req.fpHitRayT = t;
                        req.hit = true;
                        if ((req.reqFlags & 2) != 0) {
                            req.fpHitNormal[0] = d[1] - c[1];
                            req.fpHitNormal[1] = c[0] - d[0];
                            VecMath.norm2d(req.fpHitNormal, req.fpHitNormal);
                        }
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public static int getLineSegmentAABBIntersect(int[] out1, int[] out2, int[] a, int[] b, int[] boxMin, int[] boxMax) {
        int iy;
        int ix;
        int numIntersect = 0;
        int dx = b[0] - a[0];
        int dy = b[1] - a[1];
        if (dx <= -16 || dx >= 16) {
            int tdx = boxMin[0] - a[0];
            if ((tdx < 0 ? -tdx : tdx) <= (dx < 0 ? -dx : dx) && (tdx ^ dx) >= 0) {
                int iy2 = ((int) ((((long) ((int) ((((long) tdx) * ((long) dy)) >> 16))) << 16) / ((long) dx))) + a[1];
                if (iy2 >= boxMin[1] && iy2 <= boxMax[1]) {
                    out1[0] = boxMin[0];
                    out1[1] = iy2;
                    numIntersect = 0 + 1;
                }
            }
            int tdx2 = boxMax[0] - a[0];
            if ((tdx2 < 0 ? -tdx2 : tdx2) <= (dx < 0 ? -dx : dx) && (tdx2 ^ dx) >= 0 && (iy = ((int) ((((long) ((int) ((((long) tdx2) * ((long) dy)) >> 16))) << 16) / ((long) dx))) + a[1]) >= boxMin[1] && iy <= boxMax[1]) {
                int[] out = numIntersect == 0 ? out1 : out2;
                out[0] = boxMax[0];
                out[1] = iy;
                numIntersect++;
                if (numIntersect == 2) {
                    return 2;
                }
            }
        }
        if (dy <= -16 || dy >= 16) {
            int tdy = boxMin[1] - a[1];
            if ((tdy < 0 ? -tdy : tdy) <= (dy < 0 ? -dy : dy) && (tdy ^ dy) >= 0) {
                int ix2 = ((int) ((((long) ((int) ((((long) tdy) * ((long) dx)) >> 16))) << 16) / ((long) dy))) + a[0];
                if (ix2 >= boxMin[0] && ix2 <= boxMax[0]) {
                    int[] out3 = numIntersect == 0 ? out1 : out2;
                    out3[0] = ix2;
                    out3[1] = boxMin[1];
                    numIntersect++;
                    if (numIntersect == 2) {
                        return 2;
                    }
                }
            }
            int tdy2 = boxMax[1] - a[1];
            if ((tdy2 < 0 ? -tdy2 : tdy2) <= (dy < 0 ? -dy : dy) && (tdy2 ^ dy) >= 0 && (ix = ((int) ((((long) ((int) ((((long) tdy2) * ((long) dx)) >> 16))) << 16) / ((long) dy))) + a[0]) >= boxMin[0] && ix <= boxMax[0]) {
                int[] out4 = numIntersect == 0 ? out1 : out2;
                out4[0] = ix;
                out4[1] = boxMax[1];
                numIntersect++;
            }
        }
        return numIntersect;
    }

    public static boolean getRayAABBIntersect(CollRequest req, int[] a, int[] b, int[] boxMin, int[] boxMax) {
        int iy;
        int ix;
        boolean hit = false;
        boolean isGroundHeightTest = (req.reqFlags & 131072) != 0;
        int dx = b[0] - a[0];
        int dy = b[1] - a[1];
        if (isGroundHeightTest) {
            if (req.hit && req.fpHitPos[1] < boxMin[1]) {
                return false;
            }
            req.fpHitPos[0] = a[0];
            req.fpHitPos[1] = boxMin[1];
            req.fpHitNormal[0] = 0;
            req.fpHitNormal[1] = -65536;
            req.fpHitRayT = (int) ((((long) (boxMin[1] - a[1])) << 16) / ((long) dy));
            req.hit = true;
            return true;
        }
        if (dx <= -16 || dx >= 16) {
            int tdx = boxMin[0] - a[0];
            if ((tdx < 0 ? -tdx : tdx) <= (dx < 0 ? -dx : dx) && (tdx ^ dx) >= 0) {
                int iy2 = ((int) ((((long) ((int) ((((long) tdx) * ((long) dy)) >> 16))) << 16) / ((long) dx))) + a[1];
                if (iy2 >= boxMin[1] && iy2 <= boxMax[1]) {
                    int t = (int) ((((long) tdx) << 16) / ((long) dx));
                    if (t < 0) {
                        t = 0;
                    } else if (t > 65536) {
                        t = 65536;
                    }
                    if (t < req.fpHitRayT) {
                        req.fpHitPos[0] = boxMin[0];
                        req.fpHitPos[1] = iy2;
                        req.fpHitNormal[0] = -65536;
                        req.fpHitNormal[1] = 0;
                        req.fpHitRayT = t;
                        req.hit = true;
                        hit = true;
                    }
                }
            }
            int tdx2 = boxMax[0] - a[0];
            if ((tdx2 < 0 ? -tdx2 : tdx2) <= (dx < 0 ? -dx : dx) && (tdx2 ^ dx) >= 0 && (iy = ((int) ((((long) ((int) ((((long) tdx2) * ((long) dy)) >> 16))) << 16) / ((long) dx))) + a[1]) >= boxMin[1] && iy <= boxMax[1]) {
                int t2 = (int) ((((long) tdx2) << 16) / ((long) dx));
                if (t2 < 0) {
                    t2 = 0;
                } else if (t2 > 65536) {
                    t2 = 65536;
                }
                if (t2 < req.fpHitRayT) {
                    req.fpHitPos[0] = boxMax[0];
                    req.fpHitPos[1] = iy;
                    req.fpHitNormal[0] = 65536;
                    req.fpHitNormal[1] = 0;
                    req.fpHitRayT = t2;
                    req.hit = true;
                    hit = true;
                }
            }
        }
        if (dy <= -16 || dy >= 16) {
            int tdy = boxMin[1] - a[1];
            if ((tdy < 0 ? -tdy : tdy) <= (dy < 0 ? -dy : dy) && (tdy ^ dy) >= 0) {
                int ix2 = ((int) ((((long) ((int) ((((long) tdy) * ((long) dx)) >> 16))) << 16) / ((long) dy))) + a[0];
                if (ix2 >= boxMin[0] && ix2 <= boxMax[0]) {
                    int t3 = (int) ((((long) tdy) << 16) / ((long) dy));
                    if (t3 < 0) {
                        t3 = 0;
                    } else if (t3 > 65536) {
                        t3 = 65536;
                    }
                    if (t3 < req.fpHitRayT) {
                        req.fpHitPos[0] = ix2;
                        req.fpHitPos[1] = boxMin[1];
                        req.fpHitNormal[0] = 0;
                        req.fpHitNormal[1] = -65536;
                        req.fpHitRayT = t3;
                        req.hit = true;
                        hit = true;
                    }
                }
            }
            int tdy2 = boxMax[1] - a[1];
            if ((tdy2 < 0 ? -tdy2 : tdy2) <= (dy < 0 ? -dy : dy) && (tdy2 ^ dy) >= 0 && (ix = ((int) ((((long) ((int) ((((long) tdy2) * ((long) dx)) >> 16))) << 16) / ((long) dy))) + a[0]) >= boxMin[0] && ix <= boxMax[0]) {
                int t4 = (int) ((((long) tdy2) << 16) / ((long) dy));
                if (t4 < 0) {
                    t4 = 0;
                } else if (t4 > 65536) {
                    t4 = 65536;
                }
                if (t4 < req.fpHitRayT) {
                    req.fpHitPos[0] = ix;
                    req.fpHitPos[1] = boxMax[1];
                    req.fpHitNormal[0] = 0;
                    req.fpHitNormal[1] = 65536;
                    req.fpHitRayT = t4;
                    req.hit = true;
                    hit = true;
                }
            }
        }
        return hit;
    }

    public static boolean testLineSegmentAABBBoolean(int[] a, int[] b, int[] boxMin, int[] boxMax) {
        int iy;
        int ix;
        int dx = b[0] - a[0];
        int dy = b[1] - a[1];
        if (dx <= -16 || dx >= 16) {
            int tdx = boxMin[0] - a[0];
            if ((tdx < 0 ? -tdx : tdx) <= (dx < 0 ? -dx : dx) && (tdx ^ dx) >= 0) {
                int iy2 = ((int) ((((long) ((int) ((((long) tdx) * ((long) dy)) >> 16))) << 16) / ((long) dx))) + a[1];
                if (iy2 >= boxMin[1] && iy2 <= boxMax[1]) {
                    return true;
                }
            }
            int tdx2 = boxMax[0] - a[0];
            if ((tdx2 < 0 ? -tdx2 : tdx2) <= (dx < 0 ? -dx : dx) && (tdx2 ^ dx) >= 0 && (iy = ((int) ((((long) ((int) ((((long) tdx2) * ((long) dy)) >> 16))) << 16) / ((long) dx))) + a[1]) >= boxMin[1] && iy <= boxMax[1]) {
                return true;
            }
        }
        if (dy <= -16 || dy >= 16) {
            int tdy = boxMin[1] - a[1];
            if ((tdy < 0 ? -tdy : tdy) <= (dy < 0 ? -dy : dy) && (tdy ^ dy) >= 0) {
                int ix2 = ((int) ((((long) ((int) ((((long) tdy) * ((long) dx)) >> 16))) << 16) / ((long) dy))) + a[0];
                if (ix2 >= boxMin[0] && ix2 <= boxMax[0]) {
                    return true;
                }
            }
            int tdy2 = boxMax[1] - a[1];
            if ((tdy2 < 0 ? -tdy2 : tdy2) <= (dy < 0 ? -dy : dy) && (tdy2 ^ dy) >= 0 && (ix = ((int) ((((long) ((int) ((((long) tdy2) * ((long) dx)) >> 16))) << 16) / ((long) dy))) + a[0]) >= boxMin[0] && ix <= boxMax[0]) {
                return true;
            }
        }
        return false;
    }

    public static int getSqDistToLineSegment(int[] a, int[] b, int[] p) {
        tempPos[0] = b[0] - a[0];
        tempPos[1] = b[1] - a[1];
        tempPos2[0] = p[0] - a[0];
        tempPos2[1] = p[1] - a[1];
        int e = ((int) ((((long) tempPos[0]) * ((long) tempPos2[0])) >> 16)) + ((int) ((((long) tempPos[1]) * ((long) tempPos2[1])) >> 16));
        if (e <= 0) {
            return ((int) ((((long) tempPos2[0]) * ((long) tempPos2[0])) >> 16)) + ((int) ((((long) tempPos2[1]) * ((long) tempPos2[1])) >> 16));
        }
        int f = ((int) ((((long) tempPos[0]) * ((long) tempPos[0])) >> 16)) + ((int) ((((long) tempPos[1]) * ((long) tempPos[1])) >> 16));
        if (e >= f) {
            tempPos[0] = p[0] - b[0];
            tempPos[1] = p[1] - b[1];
            return ((int) ((((long) tempPos[0]) * ((long) tempPos[0])) >> 16)) + ((int) ((((long) tempPos[1]) * ((long) tempPos[1])) >> 16));
        }
        long lg = e;
        int g = (int) ((lg * lg) / ((long) f));
        return (((int) ((((long) tempPos2[0]) * ((long) tempPos2[0])) >> 16)) + ((int) ((((long) tempPos2[1]) * ((long) tempPos2[1])) >> 16))) - g;
    }

    public static int projectPointToLine(int[] out, int[] a, int[] b, int[] p) {
        tempPos[0] = b[0] - a[0];
        tempPos[1] = b[1] - a[1];
        tempPos2[0] = p[0] - a[0];
        tempPos2[1] = p[1] - a[1];
        int t = ((int) ((((long) tempPos[0]) * ((long) tempPos2[0])) >> 16)) + ((int) ((((long) tempPos[1]) * ((long) tempPos2[1])) >> 16));
        int den = ((int) ((((long) tempPos[0]) * ((long) tempPos[0])) >> 16)) + ((int) ((((long) tempPos[1]) * ((long) tempPos[1])) >> 16));
        int t2 = (int) ((((long) t) << 16) / ((long) den));
        out[0] = a[0] + ((int) ((((long) tempPos[0]) * ((long) t2)) >> 16));
        out[1] = a[1] + ((int) ((((long) tempPos[1]) * ((long) t2)) >> 16));
        tempPos[0] = p[0] - out[0];
        tempPos[1] = p[1] - out[1];
        return ((int) ((((long) tempPos[0]) * ((long) tempPos[0])) >> 16)) + ((int) ((((long) tempPos[1]) * ((long) tempPos[1])) >> 16));
    }

    public static int projectPointToLineSegment(int[] out, int[] a, int[] b, int[] p) {
        tempPos[0] = b[0] - a[0];
        tempPos[1] = b[1] - a[1];
        tempPos2[0] = p[0] - a[0];
        tempPos2[1] = p[1] - a[1];
        int t = ((int) ((((long) tempPos[0]) * ((long) tempPos2[0])) >> 16)) + ((int) ((((long) tempPos[1]) * ((long) tempPos2[1])) >> 16));
        if (t <= 0) {
            out[0] = a[0];
            out[1] = a[1];
            return ((int) ((((long) tempPos2[0]) * ((long) tempPos2[0])) >> 16)) + ((int) ((((long) tempPos2[1]) * ((long) tempPos2[1])) >> 16));
        }
        int den = ((int) ((((long) tempPos[0]) * ((long) tempPos[0])) >> 16)) + ((int) ((((long) tempPos[1]) * ((long) tempPos[1])) >> 16));
        if (t >= den) {
            out[0] = b[0];
            out[1] = b[1];
            tempPos[0] = p[0] - b[0];
            tempPos[1] = p[1] - b[1];
            return ((int) ((((long) tempPos[0]) * ((long) tempPos[0])) >> 16)) + ((int) ((((long) tempPos[1]) * ((long) tempPos[1])) >> 16));
        }
        int t2 = (int) ((((long) t) << 16) / ((long) den));
        out[0] = a[0] + ((int) ((((long) tempPos[0]) * ((long) t2)) >> 16));
        out[1] = a[1] + ((int) ((((long) tempPos[1]) * ((long) t2)) >> 16));
        tempPos[0] = p[0] - out[0];
        tempPos[1] = p[1] - out[1];
        return ((int) ((((long) tempPos[0]) * ((long) tempPos[0])) >> 16)) + ((int) ((((long) tempPos[1]) * ((long) tempPos[1])) >> 16));
    }

    public static int getSqDistToAABB(int[] boxMin, int[] boxMax, int[] p) {
        int d2 = 0;
        int v = p[0];
        if (v < boxMin[0]) {
            int dx = boxMin[0] - v;
            d2 = 0 + ((int) ((((long) dx) * ((long) dx)) >> 16));
        } else if (v > boxMax[0]) {
            int dx2 = v - boxMax[0];
            d2 = 0 + ((int) ((((long) dx2) * ((long) dx2)) >> 16));
        }
        int v2 = p[1];
        if (v2 < boxMin[1]) {
            int dy = boxMin[1] - v2;
            return d2 + ((int) ((((long) dy) * ((long) dy)) >> 16));
        }
        if (v2 > boxMax[1]) {
            int dy2 = v2 - boxMax[1];
            return d2 + ((int) ((((long) dy2) * ((long) dy2)) >> 16));
        }
        return d2;
    }

    public static int getLineSegmentCircleIntersect(int[] out1, int[] out2, int[] a, int[] b, int[] p, int r2) {
        int numColl = 0;
        int x = a[0] - p[0];
        int y = a[1] - p[1];
        int da = b[0] - a[0];
        int db = b[1] - a[1];
        int qra = ((int) ((((long) da) * ((long) da)) >> 16)) + ((int) ((((long) db) * ((long) db)) >> 16));
        int qrb = (((int) ((((long) x) * ((long) da)) >> 16)) + ((int) ((((long) y) * ((long) db)) >> 16))) << 1;
        int qrc = (((int) ((((long) x) * ((long) x)) >> 16)) + ((int) ((((long) y) * ((long) y)) >> 16))) - r2;
        int temp1 = ((int) ((((long) (qrb >> 8)) * ((long) (qrb >> 8))) >> 16)) - ((int) ((((long) (qra >> 8)) * ((long) (qrc >> 6))) >> 16));
        if (temp1 < 0) {
            return 0;
        }
        int root = FixedPoint.sqrt_bits(temp1) << 8;
        int den = qra << 1;
        int t1 = (-qrb) + root;
        int t2 = ((t1 < 0 ? -t1 : t1) > (den < 0 ? -den : den) || (t1 ^ den) < 0) ? -1 : (int) ((((long) t1) << 16) / ((long) den));
        int t3 = (-qrb) - root;
        int t4 = ((t3 < 0 ? -t3 : t3) > (den < 0 ? -den : den) || (t3 ^ den) < 0) ? -1 : (int) ((((long) t3) << 16) / ((long) den));
        if (t2 >= 0 && t2 <= 65536) {
            numColl = 0 + 1;
            out1[0] = b[0] - a[0];
            out1[1] = b[1] - a[1];
            out1[0] = a[0] + ((int) ((((long) out1[0]) * ((long) t2)) >> 16));
            out1[1] = a[1] + ((int) ((((long) out1[1]) * ((long) t2)) >> 16));
        }
        if (t4 >= 0 && t4 <= 65536 && t4 != t2) {
            numColl++;
            int[] out = numColl == 2 ? out2 : out1;
            out[0] = b[0] - a[0];
            out[1] = b[1] - a[1];
            out[0] = a[0] + ((int) ((((long) out[0]) * ((long) t4)) >> 16));
            out[1] = a[1] + ((int) ((((long) out[1]) * ((long) t4)) >> 16));
        }
        return numColl;
    }

    public static boolean getRayCircleIntersect(CollRequest req, int[] a, int[] b, int[] p, int r2) {
        int x = a[0] - p[0];
        int y = a[1] - p[1];
        int da = b[0] - a[0];
        int db = b[1] - a[1];
        int qra = ((int) ((((long) da) * ((long) da)) >> 16)) + ((int) ((((long) db) * ((long) db)) >> 16));
        int qrb = (((int) ((((long) x) * ((long) da)) >> 16)) + ((int) ((((long) y) * ((long) db)) >> 16))) << 1;
        int qrc = (((int) ((((long) x) * ((long) x)) >> 16)) + ((int) ((((long) y) * ((long) y)) >> 16))) - r2;
        int temp1 = ((int) ((((long) (qrb >> 8)) * ((long) (qrb >> 8))) >> 16)) - ((int) ((((long) (qra >> 8)) * ((long) (qrc >> 6))) >> 16));
        if (temp1 < 0) {
            return false;
        }
        int root = FixedPoint.sqrt_bits(temp1) << 8;
        int den = qra << 1;
        int t1 = (-qrb) + root;
        int t2 = ((t1 < 0 ? -t1 : t1) > (den < 0 ? -den : den) || (t1 ^ den) < 0) ? -1 : (int) ((((long) t1) << 16) / ((long) den));
        int t3 = (-qrb) - root;
        int t4 = ((t3 < 0 ? -t3 : t3) > (den < 0 ? -den : den) || (t3 ^ den) < 0) ? -1 : (int) ((((long) t3) << 16) / ((long) den));
        int t = -1;
        if (t2 >= 0 && t2 <= 65536) {
            t = t2;
        }
        if (t4 >= 0 && t4 <= 65536 && (t < 0 || t >= t4)) {
            t = t4;
        }
        if (t < 0 || t > req.fpHitRayT) {
            return false;
        }
        req.fpHitPos[0] = b[0] - a[0];
        req.fpHitPos[1] = b[1] - a[1];
        req.fpHitPos[0] = a[0] + ((int) ((((long) req.fpHitPos[0]) * ((long) t)) >> 16));
        req.fpHitPos[1] = a[1] + ((int) ((((long) req.fpHitPos[1]) * ((long) t)) >> 16));
        req.fpHitRayT = t;
        req.hit = true;
        if ((req.reqFlags & 2) != 0) {
            req.fpHitNormal[0] = req.fpHitPos[0] - p[0];
            req.fpHitNormal[1] = req.fpHitPos[1] - p[1];
            VecMath.norm2d(req.fpHitNormal, req.fpHitNormal);
        }
        return true;
    }

    public static void getPolyVsPolyPenetrationInfo(CollContact contact, CollPrimitive prim0, int[][] verts0, int numVerts0, CollPrimitive prim1, int[][] verts1, int numVerts1) {
        int numVerts = 0;
        for (int i = 0; i < numVerts0; i++) {
            int[] v = verts0[i];
            if (v[0] >= prim1.pmin[0] && v[0] <= prim1.pmax[0] && v[1] >= prim1.pmin[1] && v[1] <= prim1.pmax[1]) {
                boolean in = true;
                int j = 0;
                while (j < numVerts1) {
                    int next = j == numVerts1 + (-1) ? 0 : j + 1;
                    tempPos[0] = verts1[next][0] - verts1[j][0];
                    tempPos[1] = verts1[next][1] - verts1[j][1];
                    tempPos2[0] = v[0] - verts1[j][0];
                    tempPos2[1] = v[1] - verts1[j][1];
                    if (((int) ((((long) tempPos[0]) * ((long) tempPos2[1])) >> 16)) - ((int) ((((long) tempPos[1]) * ((long) tempPos2[0])) >> 16)) >= 0) {
                        j++;
                    } else {
                        in = false;
                        break;
                    }
                }
                if (in) {
                    polyVerts[numVerts] = v;
                    polyVertsIndex[numVerts] = i;
                    numVerts++;
                }
            }
        }
        contact.numPoints = numVerts;
        if (numVerts != 0) {
            int bestDist = -1;
            int[] e0 = null;
            int[] e1 = null;
            int i2 = 0;
            while (i2 < numVerts1) {
                int next2 = i2 == numVerts1 + (-1) ? 0 : i2 + 1;
                int vdist = -1;
                for (int j2 = 0; j2 < numVerts; j2++) {
                    int d2 = projectPointToLine(projectedVerts[j2], verts1[i2], verts1[next2], polyVerts[j2]);
                    vertDepths[j2] = d2;
                    int idx0 = polyVertsIndex[j2];
                    int idx1 = idx0 == numVerts0 + (-1) ? 0 : idx0 + 1;
                    int idx_minus1 = idx0 == 0 ? numVerts0 - 1 : idx0 - 1;
                    tempPos[0] = projectedVerts[j2][0] - polyVerts[j2][0];
                    tempPos[1] = projectedVerts[j2][1] - polyVerts[j2][1];
                    tempPos2[0] = verts0[idx1][0] - verts0[idx0][0];
                    tempPos2[1] = verts0[idx1][1] - verts0[idx0][1];
                    boolean towardEdge1 = ((int) ((((long) tempPos[0]) * ((long) tempPos2[0])) >> 16)) + ((int) ((((long) tempPos[1]) * ((long) tempPos2[1])) >> 16)) >= 0;
                    tempPos2[0] = verts0[idx_minus1][0] - verts0[idx0][0];
                    tempPos2[1] = verts0[idx_minus1][1] - verts0[idx0][1];
                    boolean towardEdge2 = ((int) ((((long) tempPos[0]) * ((long) tempPos2[0])) >> 16)) + ((int) ((((long) tempPos[1]) * ((long) tempPos2[1])) >> 16)) >= 0;
                    boolean canAdd = towardEdge1 || towardEdge2;
                    if (canAdd && d2 > vdist) {
                        vdist = d2;
                    }
                }
                if (vdist != -1 && (bestDist == -1 || vdist < bestDist)) {
                    bestDist = vdist;
                    for (int j3 = 0; j3 < numVerts; j3++) {
                        contact.fpPointInside[j3][0] = polyVerts[j3][0];
                        contact.fpPointInside[j3][1] = polyVerts[j3][1];
                        contact.fpPointSurface[j3][0] = projectedVerts[j3][0];
                        contact.fpPointSurface[j3][1] = projectedVerts[j3][1];
                        contact.fpDepth[j3] = FixedPoint.sqrt_bits(vertDepths[j3]);
                        if (vertDepths[j3] == bestDist) {
                            contact.deepest = j3;
                        }
                    }
                    e0 = verts1[i2];
                    e1 = verts1[next2];
                }
                i2++;
            }
            contact.fpNormal[0] = e1[1] - e0[1];
            contact.fpNormal[1] = e0[0] - e1[0];
            VecMath.norm2d(contact.fpNormal, contact.fpNormal);
        }
    }

    public static void getPolyVsCirclePenetrationInfo(CollContact contactPoly, CollPrimitive prim0, int[][] verts0, int numVerts0, CollPrimitive prim1) {
        int d2;
        int bestEdge = -1;
        int bestDist = -1;
        int i = 0;
        while (i < numVerts0) {
            int next = i == numVerts0 + (-1) ? 0 : i + 1;
            tempPos[0] = verts0[next][0] - verts0[i][0];
            tempPos[1] = verts0[next][1] - verts0[i][1];
            tempPos2[0] = verts0[next][0] - prim1.p0[0];
            tempPos2[1] = verts0[next][1] - prim1.p0[1];
            if (((int) ((((long) tempPos[0]) * ((long) tempPos2[1])) >> 16)) - ((int) ((((long) tempPos[1]) * ((long) tempPos2[0])) >> 16)) >= 0 && (d2 = projectPointToLineSegment(projectedVerts[i], verts0[i], verts0[next], prim1.p0)) <= prim1.r1 && (bestDist < 0 || d2 < bestDist)) {
                bestDist = d2;
                bestEdge = i;
            }
            i++;
        }
        if (bestEdge >= 0) {
            int d = FixedPoint.sqrt_bits(bestDist);
            tempPos[0] = projectedVerts[bestEdge][0] - prim1.p0[0];
            tempPos[1] = projectedVerts[bestEdge][1] - prim1.p0[1];
            VecMath.norm2d(tempPos, tempPos);
            contactPoly.numPoints = 1;
            contactPoly.deepest = 0;
            contactPoly.fpPointInside[0][0] = projectedVerts[bestEdge][0];
            contactPoly.fpPointInside[0][1] = projectedVerts[bestEdge][1];
            contactPoly.fpPointSurface[0][0] = projectedVerts[bestEdge][0] + ((int) ((((long) tempPos[0]) * ((long) (prim1.r0 - d))) >> 16));
            contactPoly.fpPointSurface[0][1] = projectedVerts[bestEdge][1] + ((int) ((((long) tempPos[1]) * ((long) (prim1.r0 - d))) >> 16));
            contactPoly.fpNormal[0] = tempPos[0];
            contactPoly.fpNormal[1] = tempPos[1];
            contactPoly.fpDepth[0] = prim1.r0 - d;
            return;
        }
        contactPoly.numPoints = 0;
    }

    public static boolean testPointVsOBB(CollPrimitive a, int[] p) {
        tempPos[0] = p[0] - a.p0[0];
        tempPos[1] = p[1] - a.p0[1];
        int fpSin = -a.fpSinAng;
        int fpCos = a.fpCosAng;
        tempPos2[0] = ((int) ((((long) tempPos[0]) * ((long) fpCos)) >> 16)) - ((int) ((((long) tempPos[1]) * ((long) fpSin)) >> 16));
        tempPos2[1] = ((int) ((((long) tempPos[0]) * ((long) fpSin)) >> 16)) + ((int) ((((long) tempPos[1]) * ((long) fpCos)) >> 16));
        if ((tempPos2[0] < 0 ? -tempPos2[0] : tempPos2[0]) <= a.r0) {
            if ((tempPos2[1] < 0 ? -tempPos2[1] : tempPos2[1]) <= a.r1) {
                return true;
            }
        }
        return false;
    }

    public static boolean testPointVsCircle(CollPrimitive a, int[] p) {
        int d2 = VecMath.distsq2d(a.p0, p);
        return d2 <= a.r1;
    }

    public static boolean testPointVsTriangle(CollPrimitive a, int[] p) {
        tempPos[0] = a.p1[0] - a.p0[0];
        tempPos[1] = a.p1[1] - a.p0[1];
        tempPos2[0] = p[0] - a.p0[0];
        tempPos2[1] = p[1] - a.p0[1];
        if (((int) ((((long) tempPos[0]) * ((long) tempPos2[1])) >> 16)) - ((int) ((((long) tempPos[1]) * ((long) tempPos2[0])) >> 16)) < 0) {
            return false;
        }
        tempPos[0] = a.p2[0] - a.p1[0];
        tempPos[1] = a.p2[1] - a.p1[1];
        tempPos2[0] = p[0] - a.p1[0];
        tempPos2[1] = p[1] - a.p1[1];
        if (((int) ((((long) tempPos[0]) * ((long) tempPos2[1])) >> 16)) - ((int) ((((long) tempPos[1]) * ((long) tempPos2[0])) >> 16)) < 0) {
            return false;
        }
        tempPos[0] = a.p0[0] - a.p2[0];
        tempPos[1] = a.p0[1] - a.p2[1];
        tempPos2[0] = p[0] - a.p2[0];
        tempPos2[1] = p[1] - a.p2[1];
        return ((int) ((((long) tempPos[0]) * ((long) tempPos2[1])) >> 16)) - ((int) ((((long) tempPos[1]) * ((long) tempPos2[0])) >> 16)) >= 0;
    }

    public static boolean testLineVsAABB(CollPrimitive a, int[] s, int[] e) {
        if (testLineSegmentAABBBoolean(s, e, a.pmin, a.pmax)) {
            return true;
        }
        return s[0] >= a.pmin[0] && s[0] <= a.pmax[0] && s[1] >= a.pmin[1] && s[1] <= a.pmax[1];
    }

    public static boolean testLineVsOBB(CollPrimitive a, int[] s, int[] e) {
        a.getOBBVerts(box0tl, box0tr, box0bl, box0br);
        if (getLineSegmentIntersect(null, s, e, box0tl, box0tr) || getLineSegmentIntersect(null, s, e, box0tr, box0br) || getLineSegmentIntersect(null, s, e, box0br, box0bl) || getLineSegmentIntersect(null, s, e, box0bl, box0tl)) {
            return true;
        }
        return s[0] >= a.pmin[0] && s[0] <= a.pmax[0] && s[1] >= a.pmin[1] && s[1] <= a.pmax[1] && testPointVsOBB(a, s);
    }

    public static boolean testLineVsCircle(CollPrimitive a, int[] s, int[] e) {
        int d2 = getSqDistToLineSegment(s, e, a.p0);
        return d2 <= a.r1;
    }

    public static boolean testLineVsTriangle(CollPrimitive a, int[] s, int[] e) {
        if (getLineSegmentIntersect(null, s, e, a.p0, a.p1) || getLineSegmentIntersect(null, s, e, a.p1, a.p2) || getLineSegmentIntersect(null, s, e, a.p2, a.p0)) {
            return true;
        }
        return s[0] >= a.pmin[0] && s[0] <= a.pmax[0] && s[1] >= a.pmin[1] && s[1] <= a.pmax[1] && testPointVsTriangle(a, s);
    }

    public static boolean testRayVsAABB(CollRequest req, CollPrimitive a, int[] s, int[] e) {
        if (s[0] >= a.pmin[0] && s[0] <= a.pmax[0] && s[1] >= a.pmin[1] && s[1] <= a.pmax[1]) {
            req.inSolidSpace = true;
            if ((req.reqFlags & 65536) != 0) {
                req.hit = true;
                req.fpHitPos[0] = s[0];
                req.fpHitPos[1] = s[1];
                int[] iArr = req.fpHitNormal;
                req.fpHitNormal[1] = 0;
                iArr[0] = 0;
                req.fpHitRayT = 0;
                return true;
            }
        }
        return getRayAABBIntersect(req, s, e, a.pmin, a.pmax);
    }

    /* MERGED from vineflower: bytecode fingerprint matches (tools/merge_methods.py) */
   public static boolean testRayVsOBB(CollRequest var0, CollPrimitive var1, int[] var2, int[] var3) {
      boolean var4 = true;
      if (var2[0] >= var1.pmin[0] && var2[0] <= var1.pmax[0] && var2[1] >= var1.pmin[1] && var2[1] <= var1.pmax[1] && testPointVsOBB(var1, var2)) {
         var0.inSolidSpace = true;
         if ((var0.reqFlags & 65536) != 0) {
            var0.hit = true;
            var0.fpHitPos[0] = var2[0];
            var0.fpHitPos[1] = var2[1];
            int[] var5 = var0.fpHitNormal;
            var0.fpHitNormal[1] = 0;
            var5[0] = 0;
            var0.fpHitRayT = 0;
            return var4;
         }
      }

      var1.getOBBVerts(box0tl, box0tr, box0bl, box0br);
      var4 = false;
      if (getRayLineSegmentIntersect(var0, var2, var3, box0tl, box0tr)) {
         var4 = true;
      }

      if (getRayLineSegmentIntersect(var0, var2, var3, box0tr, box0br)) {
         var4 = true;
      }

      if (getRayLineSegmentIntersect(var0, var2, var3, box0br, box0bl)) {
         var4 = true;
      }

      if (getRayLineSegmentIntersect(var0, var2, var3, box0bl, box0tl)) {
         var4 = true;
      }

      return var4;
   }

    public static boolean testRayVsCircle(CollRequest req, CollPrimitive a, int[] s, int[] e) {
        if (s[0] >= a.pmin[0] && s[0] <= a.pmax[0] && s[1] >= a.pmin[1] && s[1] <= a.pmax[1] && testPointVsCircle(a, s)) {
            req.inSolidSpace = true;
            if ((req.reqFlags & 65536) != 0) {
                req.hit = true;
                req.fpHitPos[0] = s[0];
                req.fpHitPos[1] = s[1];
                int[] iArr = req.fpHitNormal;
                req.fpHitNormal[1] = 0;
                iArr[0] = 0;
                req.fpHitRayT = 0;
                return true;
            }
        }
        return getRayCircleIntersect(req, s, e, a.p0, a.r1);
    }

    /* MERGED from vineflower: bytecode fingerprint matches (tools/merge_methods.py) */
   public static boolean testRayVsTriangle(CollRequest var0, CollPrimitive var1, int[] var2, int[] var3) {
      boolean var4 = true;
      if (var2[0] >= var1.pmin[0] && var2[0] <= var1.pmax[0] && var2[1] >= var1.pmin[1] && var2[1] <= var1.pmax[1] && testPointVsTriangle(var1, var2)) {
         var0.inSolidSpace = true;
         if ((var0.reqFlags & 65536) != 0) {
            var0.hit = true;
            var0.fpHitPos[0] = var2[0];
            var0.fpHitPos[1] = var2[1];
            int[] var5 = var0.fpHitNormal;
            var0.fpHitNormal[1] = 0;
            var5[0] = 0;
            var0.fpHitRayT = 0;
            return var4;
         }
      }

      var4 = false;
      if (getRayLineSegmentIntersect(var0, var2, var3, var1.p0, var1.p1)) {
         var4 = true;
      }

      if (getRayLineSegmentIntersect(var0, var2, var3, var1.p1, var1.p2)) {
         var4 = true;
      }

      if (getRayLineSegmentIntersect(var0, var2, var3, var1.p2, var1.p0)) {
         var4 = true;
      }

      return var4;
   }

    /* MERGED from vineflower: bytecode fingerprint matches (tools/merge_methods.py) */
   public static boolean testAABBVsAABB(CollRequest var0, CollPrimitive var1, CollPrimitive var2, boolean var3) {
      var0.hit = true;
      if ((var0.reqFlags & 0xFF) != 0) {
         var1.getAABBVerts(box0tl, box0tr, box0bl, box0br);
         var2.getAABBVerts(box1tl, box1tr, box1bl, box1br);
         poly0verts[0] = box0tl;
         poly0verts[1] = box0tr;
         poly0verts[2] = box0br;
         poly0verts[3] = box0bl;
         poly1verts[0] = box1tl;
         poly1verts[1] = box1tr;
         poly1verts[2] = box1br;
         poly1verts[3] = box1bl;
         byte var4;
         if (var3) {
            var4 = 1;
         } else {
            var4 = 0;
         }

         byte var5;
         if (var3) {
            var5 = 0;
         } else {
            var5 = 1;
         }

         getPolyVsPolyPenetrationInfo(var0.contacts[var4], var1, poly0verts, 4, var2, poly1verts, 4);
         getPolyVsPolyPenetrationInfo(var0.contacts[var5], var2, poly1verts, 4, var1, poly0verts, 4);
         var0.updateWeightedContactDepth();
         if (var0.contacts[0].numPoints == 0 && var0.contacts[1].numPoints == 0) {
            var0.inSolidSpace = true;
            var0.deepContact = true;
         }

         var0.hit = true;
      }

      return true;
   }

    public static boolean testAABBVsOBB(CollRequest req, CollPrimitive a, CollPrimitive b, boolean flipBodyOrder) {
        b.getOBBVerts(box0tl, box0tr, box0bl, box0br);
        if ((req.reqFlags & 255) == 0) {
            if (testLineSegmentAABBBoolean(box0tl, box0tr, a.pmin, a.pmax)) {
                req.hit = true;
                return true;
            }
            if (testLineSegmentAABBBoolean(box0tr, box0br, a.pmin, a.pmax)) {
                req.hit = true;
                return true;
            }
            if (testLineSegmentAABBBoolean(box0br, box0bl, a.pmin, a.pmax)) {
                req.hit = true;
                return true;
            }
            if (testLineSegmentAABBBoolean(box0bl, box0tl, a.pmin, a.pmax)) {
                req.hit = true;
                return true;
            }
            if (b.p0[0] >= a.pmin[0] && b.p0[0] <= a.pmax[0] && b.p0[1] >= a.pmin[1] && b.p0[1] <= a.pmax[1]) {
                req.inSolidSpace = true;
                req.hit = true;
                return true;
            }
            if (testPointVsOBB(b, a.p0)) {
                req.inSolidSpace = true;
                req.hit = true;
                return true;
            }
            req.hit = false;
            return false;
        }
        boolean hit = testLineSegmentAABBBoolean(box0tl, box0tr, a.pmin, a.pmax) || testLineSegmentAABBBoolean(box0tr, box0br, a.pmin, a.pmax) || testLineSegmentAABBBoolean(box0br, box0bl, a.pmin, a.pmax) || testLineSegmentAABBBoolean(box0bl, box0tl, a.pmin, a.pmax);
        if (!hit) {
            if (b.p0[0] >= a.pmin[0] && b.p0[0] <= a.pmax[0] && b.p0[1] >= a.pmin[1] && b.p0[1] <= a.pmax[1]) {
                req.deepContact = true;
                req.inSolidSpace = true;
                req.hit = true;
                return true;
            }
            if (!testPointVsOBB(b, a.p0)) {
                return false;
            }
            req.deepContact = true;
            req.inSolidSpace = true;
            req.hit = true;
            return true;
        }
        a.getAABBVerts(box1tl, box1tr, box1bl, box1br);
        poly0verts[0] = box1tl;
        poly0verts[1] = box1tr;
        poly0verts[2] = box1br;
        poly0verts[3] = box1bl;
        poly1verts[0] = box0tl;
        poly1verts[1] = box0tr;
        poly1verts[2] = box0br;
        poly1verts[3] = box0bl;
        int idx0 = flipBodyOrder ? 1 : 0;
        int idx1 = flipBodyOrder ? 0 : 1;
        getPolyVsPolyPenetrationInfo(req.contacts[idx0], a, poly0verts, 4, b, poly1verts, 4);
        getPolyVsPolyPenetrationInfo(req.contacts[idx1], b, poly1verts, 4, a, poly0verts, 4);
        req.updateWeightedContactDepth();
        if (req.contacts[0].numPoints == 0 && req.contacts[1].numPoints == 0) {
            req.deepContact = true;
        }
        req.hit = true;
        return true;
    }

    public static boolean testAABBVsCircle(CollRequest req, CollPrimitive a, CollPrimitive b, boolean flipBodyOrder) {
        if ((req.reqFlags & 255) == 0) {
            boolean hit = getSqDistToAABB(a.pmin, a.pmax, b.p0) <= b.r1;
            if (hit) {
                req.hit = true;
            }
            return hit;
        }
        if (!(getSqDistToAABB(a.pmin, a.pmax, b.p0) <= b.r1)) {
            if (b.p0[0] >= a.pmin[0] && b.p0[0] <= a.pmax[0] && b.p0[1] >= a.pmin[1] && b.p0[1] <= a.pmax[1]) {
                req.deepContact = true;
                req.inSolidSpace = true;
                req.hit = true;
                return true;
            }
            if (!testPointVsCircle(b, a.p0)) {
                return false;
            }
            req.deepContact = true;
            req.inSolidSpace = true;
            req.hit = true;
            return true;
        }
        a.getAABBVerts(box0tl, box0tr, box0bl, box0br);
        poly0verts[0] = box0tl;
        poly0verts[1] = box0tr;
        poly0verts[2] = box0br;
        poly0verts[3] = box0bl;
        int idx0 = flipBodyOrder ? 1 : 0;
        if (flipBodyOrder) {
        }
        getPolyVsCirclePenetrationInfo(req.contacts[idx0], a, poly0verts, 4, b);
        req.updateWeightedContactDepth();
        if (req.contacts[0].numPoints == 0 && req.contacts[1].numPoints == 0) {
            req.deepContact = true;
        }
        req.hit = true;
        return true;
    }

    public static boolean testAABBVsTriangle(CollRequest req, CollPrimitive a, CollPrimitive b, boolean flipBodyOrder) {
        if ((req.reqFlags & 255) == 0) {
            if (testLineSegmentAABBBoolean(b.p0, b.p1, a.pmin, a.pmax)) {
                req.hit = true;
                return true;
            }
            if (testLineSegmentAABBBoolean(b.p1, b.p2, a.pmin, a.pmax)) {
                req.hit = true;
                return true;
            }
            if (testLineSegmentAABBBoolean(b.p2, b.p0, a.pmin, a.pmax)) {
                req.hit = true;
                return true;
            }
            if (b.p0[0] >= a.pmin[0] && b.p0[0] <= a.pmax[0] && b.p0[1] >= a.pmin[1] && b.p0[1] <= a.pmax[1]) {
                req.inSolidSpace = true;
                req.hit = true;
                return true;
            }
            if (testPointVsTriangle(b, a.p0)) {
                req.inSolidSpace = true;
                req.hit = true;
                return true;
            }
            req.hit = false;
            return false;
        }
        boolean hit = testLineSegmentAABBBoolean(b.p0, b.p1, a.pmin, a.pmax) || testLineSegmentAABBBoolean(b.p1, b.p2, a.pmin, a.pmax) || testLineSegmentAABBBoolean(b.p2, b.p0, a.pmin, a.pmax);
        if (!hit) {
            if (testPointVsTriangle(b, a.p0)) {
                req.deepContact = true;
                req.inSolidSpace = true;
                req.hit = true;
                return true;
            }
            if (b.p0[0] >= a.pmin[0] && b.p0[0] <= a.pmax[0] && b.p0[1] >= a.pmin[1] && b.p0[1] <= a.pmax[1]) {
                req.deepContact = true;
                req.inSolidSpace = true;
                req.hit = true;
                return true;
            }
            return false;
        }
        a.getAABBVerts(box0tl, box0tr, box0bl, box0br);
        poly0verts[0] = box0tl;
        poly0verts[1] = box0tr;
        poly0verts[2] = box0br;
        poly0verts[3] = box0bl;
        poly1verts[0] = b.p0;
        poly1verts[1] = b.p1;
        poly1verts[2] = b.p2;
        int idx0 = flipBodyOrder ? 1 : 0;
        int idx1 = flipBodyOrder ? 0 : 1;
        getPolyVsPolyPenetrationInfo(req.contacts[idx0], a, poly0verts, 4, b, poly1verts, 3);
        getPolyVsPolyPenetrationInfo(req.contacts[idx1], b, poly1verts, 3, a, poly0verts, 4);
        req.updateWeightedContactDepth();
        if (req.contacts[0].numPoints == 0 && req.contacts[1].numPoints == 0) {
            req.deepContact = true;
        }
        req.hit = true;
        return true;
    }

    public static boolean testOBBVsOBB(CollRequest req, CollPrimitive a, CollPrimitive b, boolean flipBodyOrder) {
        a.getOBBVerts(box0tl, box0tr, box0bl, box0br);
        b.getOBBVerts(box1tl, box1tr, box1bl, box1br);
        if ((req.reqFlags & 255) == 0) {
            if (getLineSegmentIntersect(null, box0tl, box0tr, box1tl, box1tr)) {
                req.hit = true;
                return true;
            }
            if (getLineSegmentIntersect(null, box0tl, box0tr, box1tr, box1br)) {
                req.hit = true;
                return true;
            }
            if (getLineSegmentIntersect(null, box0tl, box0tr, box1br, box1bl)) {
                req.hit = true;
                return true;
            }
            if (getLineSegmentIntersect(null, box0tl, box0tr, box1bl, box1tl)) {
                req.hit = true;
                return true;
            }
            if (getLineSegmentIntersect(null, box0tr, box0br, box1tl, box1tr)) {
                req.hit = true;
                return true;
            }
            if (getLineSegmentIntersect(null, box0tr, box0br, box1tr, box1br)) {
                req.hit = true;
                return true;
            }
            if (getLineSegmentIntersect(null, box0tr, box0br, box1br, box1bl)) {
                req.hit = true;
                return true;
            }
            if (getLineSegmentIntersect(null, box0tr, box0br, box1bl, box1tl)) {
                req.hit = true;
                return true;
            }
            if (getLineSegmentIntersect(null, box0br, box0bl, box1tl, box1tr)) {
                req.hit = true;
                return true;
            }
            if (getLineSegmentIntersect(null, box0br, box0bl, box1tr, box1br)) {
                req.hit = true;
                return true;
            }
            if (getLineSegmentIntersect(null, box0br, box0bl, box1br, box1bl)) {
                req.hit = true;
                return true;
            }
            if (getLineSegmentIntersect(null, box0br, box0bl, box1bl, box1tl)) {
                req.hit = true;
                return true;
            }
            if (getLineSegmentIntersect(null, box0bl, box0tl, box1tl, box1tr)) {
                req.hit = true;
                return true;
            }
            if (getLineSegmentIntersect(null, box0bl, box0tl, box1tr, box1br)) {
                req.hit = true;
                return true;
            }
            if (getLineSegmentIntersect(null, box0bl, box0tl, box1br, box1bl)) {
                req.hit = true;
                return true;
            }
            if (getLineSegmentIntersect(null, box0bl, box0tl, box1bl, box1tl)) {
                req.hit = true;
                return true;
            }
            if (testPointVsOBB(a, b.p0)) {
                req.inSolidSpace = true;
                req.hit = true;
                return true;
            }
            if (!testPointVsOBB(b, a.p0)) {
                req.hit = false;
                return false;
            }
            req.inSolidSpace = true;
            req.hit = true;
            return true;
        }
        boolean hit = getLineSegmentIntersect(null, box0tl, box0tr, box1tl, box1tr) || getLineSegmentIntersect(null, box0tl, box0tr, box1tr, box1br) || getLineSegmentIntersect(null, box0tl, box0tr, box1br, box1bl) || getLineSegmentIntersect(null, box0tl, box0tr, box1bl, box1tl) || getLineSegmentIntersect(null, box0tr, box0br, box1tl, box1tr) || getLineSegmentIntersect(null, box0tr, box0br, box1tr, box1br) || getLineSegmentIntersect(null, box0tr, box0br, box1br, box1bl) || getLineSegmentIntersect(null, box0tr, box0br, box1bl, box1tl) || getLineSegmentIntersect(null, box0br, box0bl, box1tl, box1tr) || getLineSegmentIntersect(null, box0br, box0bl, box1tr, box1br) || getLineSegmentIntersect(null, box0br, box0bl, box1br, box1bl) || getLineSegmentIntersect(null, box0br, box0bl, box1bl, box1tl) || getLineSegmentIntersect(null, box0bl, box0tl, box1tl, box1tr) || getLineSegmentIntersect(null, box0bl, box0tl, box1tr, box1br) || getLineSegmentIntersect(null, box0bl, box0tl, box1br, box1bl) || getLineSegmentIntersect(null, box0bl, box0tl, box1bl, box1tl);
        if (!hit) {
            if (testPointVsOBB(a, b.p0)) {
                req.deepContact = true;
                req.inSolidSpace = true;
                req.hit = true;
                return true;
            }
            if (!testPointVsOBB(b, a.p0)) {
                return false;
            }
            req.deepContact = true;
            req.inSolidSpace = true;
            req.hit = true;
            return true;
        }
        poly0verts[0] = box0tl;
        poly0verts[1] = box0tr;
        poly0verts[2] = box0br;
        poly0verts[3] = box0bl;
        poly1verts[0] = box1tl;
        poly1verts[1] = box1tr;
        poly1verts[2] = box1br;
        poly1verts[3] = box1bl;
        int idx0 = flipBodyOrder ? 1 : 0;
        int idx1 = flipBodyOrder ? 0 : 1;
        getPolyVsPolyPenetrationInfo(req.contacts[idx0], a, poly0verts, 4, b, poly1verts, 4);
        getPolyVsPolyPenetrationInfo(req.contacts[idx1], b, poly1verts, 4, a, poly0verts, 4);
        req.updateWeightedContactDepth();
        if (req.contacts[0].numPoints == 0 && req.contacts[1].numPoints == 0) {
            req.deepContact = true;
        }
        req.hit = true;
        return true;
    }

    public static boolean testOBBVsCircle(CollRequest req, CollPrimitive a, CollPrimitive b, boolean flipBodyOrder) {
        a.getOBBVerts(box0tl, box0tr, box0bl, box0br);
        int[] c = b.p0;
        int r2 = b.r1;
        if ((req.reqFlags & 255) == 0) {
            if (getSqDistToLineSegment(box0tl, box0tr, c) <= r2) {
                req.hit = true;
                return true;
            }
            if (getSqDistToLineSegment(box0tr, box0br, c) <= r2) {
                req.hit = true;
                return true;
            }
            if (getSqDistToLineSegment(box0br, box0bl, c) <= r2) {
                req.hit = true;
                return true;
            }
            if (getSqDistToLineSegment(box0bl, box0tl, c) <= r2) {
                req.hit = true;
                return true;
            }
            if (!testPointVsOBB(a, b.p0)) {
                return false;
            }
            req.inSolidSpace = true;
            req.hit = true;
            return true;
        }
        boolean hit = getSqDistToLineSegment(box0tl, box0tr, c) <= r2 || getSqDistToLineSegment(box0tr, box0br, c) <= r2 || getSqDistToLineSegment(box0br, box0bl, c) <= r2 || getSqDistToLineSegment(box0bl, box0tl, c) <= r2;
        if (!hit) {
            if (testPointVsOBB(a, b.p0)) {
                req.deepContact = true;
                req.inSolidSpace = true;
                req.hit = true;
                return true;
            }
            if (!testPointVsCircle(b, a.p0)) {
                return false;
            }
            req.deepContact = true;
            req.inSolidSpace = true;
            req.hit = true;
            return true;
        }
        poly0verts[0] = box0tl;
        poly0verts[1] = box0tr;
        poly0verts[2] = box0br;
        poly0verts[3] = box0bl;
        int idx0 = flipBodyOrder ? 1 : 0;
        if (flipBodyOrder) {
        }
        getPolyVsCirclePenetrationInfo(req.contacts[idx0], a, poly0verts, 4, b);
        req.updateWeightedContactDepth();
        if (req.contacts[0].numPoints == 0 && req.contacts[1].numPoints == 0) {
            req.deepContact = true;
        }
        req.hit = true;
        return true;
    }

    public static boolean testOBBVsTriangle(CollRequest req, CollPrimitive a, CollPrimitive b, boolean flipBodyOrder) {
        a.getOBBVerts(box0tl, box0tr, box0bl, box0br);
        if ((req.reqFlags & 255) == 0) {
            if (getLineSegmentIntersect(null, box0tl, box0tr, b.p0, b.p1)) {
                req.hit = true;
                return true;
            }
            if (getLineSegmentIntersect(null, box0tl, box0tr, b.p1, b.p2)) {
                req.hit = true;
                return true;
            }
            if (getLineSegmentIntersect(null, box0tl, box0tr, b.p2, b.p0)) {
                req.hit = true;
                return true;
            }
            if (getLineSegmentIntersect(null, box0tr, box0br, b.p0, b.p1)) {
                req.hit = true;
                return true;
            }
            if (getLineSegmentIntersect(null, box0tr, box0br, b.p1, b.p2)) {
                req.hit = true;
                return true;
            }
            if (getLineSegmentIntersect(null, box0tr, box0br, b.p2, b.p0)) {
                req.hit = true;
                return true;
            }
            if (getLineSegmentIntersect(null, box0br, box0bl, b.p0, b.p1)) {
                req.hit = true;
                return true;
            }
            if (getLineSegmentIntersect(null, box0br, box0bl, b.p1, b.p2)) {
                req.hit = true;
                return true;
            }
            if (getLineSegmentIntersect(null, box0br, box0bl, b.p2, b.p0)) {
                req.hit = true;
                return true;
            }
            if (getLineSegmentIntersect(null, box0bl, box0tl, b.p0, b.p1)) {
                req.hit = true;
                return true;
            }
            if (getLineSegmentIntersect(null, box0bl, box0tl, b.p1, b.p2)) {
                req.hit = true;
                return true;
            }
            if (getLineSegmentIntersect(null, box0bl, box0tl, b.p2, b.p0)) {
                req.hit = true;
                return true;
            }
            if (testPointVsTriangle(b, a.p0)) {
                req.inSolidSpace = true;
                req.hit = true;
                return true;
            }
            if (!testPointVsOBB(a, b.p0)) {
                req.hit = false;
                return false;
            }
            req.inSolidSpace = true;
            req.hit = true;
            return true;
        }
        boolean hit = getLineSegmentIntersect(null, box0tl, box0tr, b.p0, b.p1) || getLineSegmentIntersect(null, box0tl, box0tr, b.p1, b.p2) || getLineSegmentIntersect(null, box0tl, box0tr, b.p2, b.p0) || getLineSegmentIntersect(null, box0tr, box0br, b.p0, b.p1) || getLineSegmentIntersect(null, box0tr, box0br, b.p1, b.p2) || getLineSegmentIntersect(null, box0tr, box0br, b.p2, b.p0) || getLineSegmentIntersect(null, box0br, box0bl, b.p0, b.p1) || getLineSegmentIntersect(null, box0br, box0bl, b.p1, b.p2) || getLineSegmentIntersect(null, box0br, box0bl, b.p2, b.p0) || getLineSegmentIntersect(null, box0bl, box0tl, b.p0, b.p1) || getLineSegmentIntersect(null, box0bl, box0tl, b.p1, b.p2) || getLineSegmentIntersect(null, box0bl, box0tl, b.p2, b.p0);
        if (!hit) {
            if (testPointVsTriangle(b, a.p0)) {
                req.deepContact = true;
                req.inSolidSpace = true;
                req.hit = true;
                return true;
            }
            if (testPointVsOBB(a, b.p0)) {
                req.deepContact = true;
                req.inSolidSpace = true;
                req.hit = true;
                return true;
            }
            return false;
        }
        poly0verts[0] = box0tl;
        poly0verts[1] = box0tr;
        poly0verts[2] = box0br;
        poly0verts[3] = box0bl;
        poly1verts[0] = b.p0;
        poly1verts[1] = b.p1;
        poly1verts[2] = b.p2;
        int idx0 = flipBodyOrder ? 1 : 0;
        int idx1 = flipBodyOrder ? 0 : 1;
        getPolyVsPolyPenetrationInfo(req.contacts[idx0], a, poly0verts, 4, b, poly1verts, 3);
        getPolyVsPolyPenetrationInfo(req.contacts[idx1], b, poly1verts, 3, a, poly0verts, 4);
        req.updateWeightedContactDepth();
        if (req.contacts[0].numPoints == 0 && req.contacts[1].numPoints == 0) {
            req.deepContact = true;
        }
        req.hit = true;
        return true;
    }

    public static boolean testCircleVsCircle(CollRequest req, CollPrimitive a, CollPrimitive b, boolean flipBodyOrder) {
        if ((req.reqFlags & 255) == 0) {
            int d2 = VecMath.distsq2d(a.p0, b.p0);
            int r2 = a.r0 + b.r0;
            if (d2 <= ((int) ((((long) r2) * ((long) r2)) >> 16))) {
                req.hit = true;
                return true;
            }
            return false;
        }
        tempPos[0] = b.p0[0] - a.p0[0];
        tempPos[1] = b.p0[1] - a.p0[1];
        int r = VecMath.norm2d(tempPos, tempPos);
        int totalR = a.r0 + b.r0;
        if (r > totalR) {
            return false;
        }
        tempPos2[0] = a.p0[0] + ((int) ((((long) tempPos[0]) * ((long) a.r0)) >> 16));
        tempPos2[1] = a.p0[1] + ((int) ((((long) tempPos[1]) * ((long) a.r0)) >> 16));
        tempPos3[0] = b.p0[0] + ((int) ((((long) tempPos[0]) * ((long) (-b.r0))) >> 16));
        tempPos3[1] = b.p0[1] + ((int) ((((long) tempPos[1]) * ((long) (-b.r0))) >> 16));
        boolean deep = false;
        int d3 = VecMath.distsq2d(b.p0, tempPos2);
        if (d3 > b.r1) {
            deep = true;
        } else {
            int d4 = VecMath.distsq2d(a.p0, tempPos3);
            if (d4 > a.r1) {
                deep = true;
            }
        }
        if (deep) {
            req.deepContact = true;
            req.inSolidSpace = true;
            req.hit = true;
            return true;
        }
        int depth = VecMath.dist2d(tempPos2, tempPos3);
        int idx0 = flipBodyOrder ? 1 : 0;
        int idx1 = flipBodyOrder ? 0 : 1;
        req.fpContactDepth = depth;
        CollContact c = req.contacts[idx0];
        c.numPoints = 1;
        c.fpDepth[0] = depth;
        c.deepest = 0;
        c.fpPointInside[0][0] = tempPos2[0];
        c.fpPointInside[0][1] = tempPos2[1];
        c.fpPointSurface[0][0] = tempPos3[0];
        c.fpPointSurface[0][1] = tempPos3[1];
        c.fpNormal[0] = -tempPos[0];
        c.fpNormal[1] = -tempPos[1];
        CollContact c2 = req.contacts[idx1];
        c2.numPoints = 1;
        c2.fpDepth[0] = depth;
        c2.deepest = 0;
        c2.fpPointInside[0][0] = tempPos3[0];
        c2.fpPointInside[0][1] = tempPos3[1];
        c2.fpPointSurface[0][0] = tempPos2[0];
        c2.fpPointSurface[0][1] = tempPos2[1];
        c2.fpNormal[0] = tempPos[0];
        c2.fpNormal[1] = tempPos[1];
        req.updateWeightedContactDepth();
        req.hit = true;
        return true;
    }

    public static boolean testCircleVsTriangle(CollRequest req, CollPrimitive a, CollPrimitive b, boolean flipBodyOrder) {
        int[] c = a.p0;
        int r2 = a.r1;
        if ((req.reqFlags & 255) == 0) {
            if (getSqDistToLineSegment(b.p0, b.p1, c) <= r2) {
                req.hit = true;
                return true;
            }
            if (getSqDistToLineSegment(b.p1, b.p2, c) <= r2) {
                req.hit = true;
                return true;
            }
            if (getSqDistToLineSegment(b.p2, b.p0, c) <= r2) {
                req.hit = true;
                return true;
            }
            if (!testPointVsTriangle(b, a.p0)) {
                return false;
            }
            req.inSolidSpace = true;
            req.hit = true;
            return true;
        }
        boolean hit = getSqDistToLineSegment(b.p0, b.p1, c) <= r2 || getSqDistToLineSegment(b.p1, b.p2, c) <= r2 || getSqDistToLineSegment(b.p2, b.p0, c) <= r2;
        if (!hit) {
            if (!testPointVsTriangle(b, a.p0)) {
                return false;
            }
            req.deepContact = true;
            req.inSolidSpace = true;
            req.hit = true;
            return true;
        }
        poly0verts[0] = b.p0;
        poly0verts[1] = b.p1;
        poly0verts[2] = b.p2;
        if (flipBodyOrder) {
        }
        int idx1 = flipBodyOrder ? 0 : 1;
        getPolyVsCirclePenetrationInfo(req.contacts[idx1], b, poly0verts, 3, a);
        req.updateWeightedContactDepth();
        if (req.contacts[0].numPoints == 0 && req.contacts[1].numPoints == 0) {
            req.deepContact = true;
        }
        req.hit = true;
        return true;
    }

    public static boolean testTriangleVsTriangle(CollRequest req, CollPrimitive a, CollPrimitive b, boolean flipBodyOrder) {
        if ((req.reqFlags & 255) == 0) {
            if (getLineSegmentIntersect(null, a.p0, a.p1, b.p0, b.p1)) {
                req.hit = true;
                return true;
            }
            if (getLineSegmentIntersect(null, a.p0, a.p1, b.p1, b.p2)) {
                req.hit = true;
                return true;
            }
            if (getLineSegmentIntersect(null, a.p0, a.p1, b.p2, b.p0)) {
                req.hit = true;
                return true;
            }
            if (getLineSegmentIntersect(null, a.p1, a.p2, b.p0, b.p1)) {
                req.hit = true;
                return true;
            }
            if (getLineSegmentIntersect(null, a.p1, a.p2, b.p1, b.p2)) {
                req.hit = true;
                return true;
            }
            if (getLineSegmentIntersect(null, a.p1, a.p2, b.p2, b.p0)) {
                req.hit = true;
                return true;
            }
            if (getLineSegmentIntersect(null, a.p2, a.p0, b.p0, b.p1)) {
                req.hit = true;
                return true;
            }
            if (getLineSegmentIntersect(null, a.p2, a.p0, b.p1, b.p2)) {
                req.hit = true;
                return true;
            }
            if (getLineSegmentIntersect(null, a.p2, a.p0, b.p2, b.p0)) {
                req.hit = true;
                return true;
            }
            if (testPointVsTriangle(a, b.p0)) {
                req.inSolidSpace = true;
                req.hit = true;
                return true;
            }
            if (!testPointVsTriangle(b, a.p0)) {
                req.hit = false;
                return false;
            }
            req.inSolidSpace = true;
            req.hit = true;
            return true;
        }
        boolean hit = getLineSegmentIntersect(null, a.p0, a.p1, b.p0, b.p1) || getLineSegmentIntersect(null, a.p0, a.p1, b.p1, b.p2) || getLineSegmentIntersect(null, a.p0, a.p1, b.p2, b.p0) || getLineSegmentIntersect(null, a.p1, a.p2, b.p0, b.p1) || getLineSegmentIntersect(null, a.p1, a.p2, b.p1, b.p2) || getLineSegmentIntersect(null, a.p1, a.p2, b.p2, b.p0) || getLineSegmentIntersect(null, a.p2, a.p0, b.p0, b.p1) || getLineSegmentIntersect(null, a.p2, a.p0, b.p1, b.p2) || getLineSegmentIntersect(null, a.p2, a.p0, b.p2, b.p0);
        if (!hit) {
            if (testPointVsTriangle(a, b.p0)) {
                req.deepContact = true;
                req.inSolidSpace = true;
                req.hit = true;
                return true;
            }
            if (!testPointVsTriangle(b, a.p0)) {
                return false;
            }
            req.deepContact = true;
            req.inSolidSpace = true;
            req.hit = true;
            return true;
        }
        poly0verts[0] = a.p0;
        poly0verts[1] = a.p1;
        poly0verts[2] = a.p2;
        poly1verts[0] = b.p0;
        poly1verts[1] = b.p1;
        poly1verts[2] = b.p2;
        int idx0 = flipBodyOrder ? 1 : 0;
        int idx1 = flipBodyOrder ? 0 : 1;
        getPolyVsPolyPenetrationInfo(req.contacts[idx0], a, poly0verts, 3, b, poly1verts, 3);
        getPolyVsPolyPenetrationInfo(req.contacts[idx1], b, poly1verts, 3, a, poly0verts, 3);
        req.updateWeightedContactDepth();
        if (req.contacts[0].numPoints == 0 && req.contacts[1].numPoints == 0) {
            req.deepContact = true;
        }
        req.hit = true;
        return true;
    }
}
