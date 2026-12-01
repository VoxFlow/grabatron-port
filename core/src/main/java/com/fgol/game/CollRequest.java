package com.fgol.game;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class CollRequest {
    public static final int cGetFlags = 255;
    public static final int cMaxContacts = 8;
    public static final int cReqAll = 1799;
    public static final int cReqBooleanAll = 1792;
    public static final int cReqBooleanMapOnly = 256;
    public static final int cReqBooleanObjOnly = 1536;
    public static final int cReqBooleanStaticWorldOnly = 768;
    public static final int cReqBullet = 67335;
    public static final int cReqCrystalSpawnRayCast = 65793;
    public static final int cReqHeadlightRayCast = 769;
    public static final int cReqHeliBlade = 67073;
    public static final int cReqMapGroundHeight = 257;
    public static final int cReqMapOnly = 259;
    public static final int cReqObjOnly = 1543;
    public static final int cReqTunnelingRayCast = 66305;
    public static final int cTestFlags = 65280;
    public static final int eFlagGetContact = 8;
    public static final int eFlagGetNormal = 2;
    public static final int eFlagGetObj = 4;
    public static final int eFlagGetPos = 1;
    public static final int eFlagIsGroundHeightTest = 131072;
    public static final int eFlagRayStopInSolidSpace = 65536;
    public static final int eFlagTestDynamicObjs = 1024;
    public static final int eFlagTestMap = 256;
    public static final int eFlagTestProjectiles = 2048;
    public static final int eFlagTestStaticObjs = 512;
    public boolean deepContact;
    public int fpContactDepth;
    public int fpHitRayT;
    public boolean hit;
    public int hitFloorLayer;
    public GameObj hitObj;
    public int ignoreObjID;
    public boolean inSolidSpace;
    public int reqFlags;
    public int typeFlags;
    public int[] fpHitPos = new int[2];
    public int[] fpHitNormal = new int[2];
    public CollContact[] contacts = new CollContact[2];

    public CollRequest() {
        this.contacts[0] = new CollContact();
        this.contacts[1] = new CollContact();
        reset();
    }

    public void reset() {
        this.reqFlags = 0;
        this.typeFlags = -1;
        this.ignoreObjID = -1;
        this.hit = false;
        this.inSolidSpace = false;
        this.fpHitRayT = 0;
        this.hitFloorLayer = -1;
        this.hitObj = null;
        this.deepContact = false;
        this.contacts[0].reset();
        this.contacts[1].reset();
        this.fpContactDepth = 0;
    }

    public void set(int flags, int _typeFlags, int _ignoreObjID) {
        this.reqFlags = flags;
        this.typeFlags = _typeFlags;
        this.ignoreObjID = _ignoreObjID;
        this.hit = false;
        this.inSolidSpace = false;
        this.fpHitRayT = 131072;
        this.hitFloorLayer = -1;
        this.hitObj = null;
        this.deepContact = false;
        this.contacts[0].reset();
        this.contacts[1].reset();
        this.fpContactDepth = 0;
    }

    public void copyTo(CollRequest req) {
        req.reqFlags = this.reqFlags;
        req.ignoreObjID = this.ignoreObjID;
        req.hit = this.hit;
        req.inSolidSpace = this.inSolidSpace;
        req.fpHitPos[0] = this.fpHitPos[0];
        req.fpHitPos[1] = this.fpHitPos[1];
        req.fpHitNormal[0] = this.fpHitNormal[0];
        req.fpHitNormal[1] = this.fpHitNormal[1];
        req.fpHitRayT = this.fpHitRayT;
        req.hitFloorLayer = this.hitFloorLayer;
        req.hitObj = this.hitObj;
        req.deepContact = this.deepContact;
        this.contacts[0].copyTo(req.contacts[0]);
        this.contacts[1].copyTo(req.contacts[1]);
        req.fpContactDepth = this.fpContactDepth;
    }

    public void addContactsTo(CollRequest req) {
        if (this.fpContactDepth > req.fpContactDepth) {
            this.contacts[0].addTo(req.contacts[0]);
            this.contacts[1].addTo(req.contacts[1]);
            req.fpContactDepth = this.fpContactDepth > req.fpContactDepth ? this.fpContactDepth : req.fpContactDepth;
            req.updateWeightedContactDepth();
        }
    }

    public void updateWeightedContactDepth() {
        int fpTotal = 0;
        int deepest = 0;
        int deepestIdx = -1;
        for (int i = 0; i < 2; i++) {
            CollContact c = this.contacts[i];
            for (int j = 0; j < c.numPoints; j++) {
                int d = c.fpDepth[j];
                if (deepest <= d) {
                    deepest = d;
                }
                fpTotal += d;
                deepestIdx = i;
            }
        }
        int fpWeightScale = fpTotal == 0 ? 0 : (int) ((((long) deepest) << 16) / ((long) fpTotal));
        for (int i2 = 0; i2 < 2; i2++) {
            CollContact c2 = this.contacts[i2];
            for (int j2 = 0; j2 < c2.numPoints; j2++) {
                c2.fpWeightedDepth[j2] = (int) ((((long) c2.fpDepth[j2]) * ((long) fpWeightScale)) >> 16);
            }
        }
        this.fpContactDepth = deepest;
        if (deepestIdx == 0) {
            this.fpHitNormal[0] = this.contacts[0].fpNormal[0];
            this.fpHitNormal[1] = this.contacts[0].fpNormal[1];
        } else if (deepestIdx == 1) {
            this.fpHitNormal[0] = -this.contacts[1].fpNormal[0];
            this.fpHitNormal[1] = -this.contacts[1].fpNormal[1];
        }
    }
}
