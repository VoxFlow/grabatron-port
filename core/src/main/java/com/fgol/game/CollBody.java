package com.fgol.game;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class CollBody {
    public static final int eMaxPrims = 6;
    public static CollRequest tempReq = new CollRequest();
    public int numPrims;
    public boolean outOfBounds;
    public CollPrimitive[] primInstance = new CollPrimitive[6];
    public CollPrimitive primRough = new CollPrimitive();
    public CollPrimitive[] primSource;

    public CollBody() {
        for (int i = 0; i < 6; i++) {
            this.primInstance[i] = new CollPrimitive();
        }
        reset();
    }

    public void reset() {
        this.numPrims = 0;
        this.primSource = null;
        this.primRough.primType = 0;
        this.outOfBounds = false;
    }

    /* MERGED from vineflower: bytecode fingerprint matches (tools/merge_methods.py) */
   public void initInstance(CollPrimitive[] var1, GameObj var2) {
      int[] var6 = var2.fpPos;
      int var3 = var2.fpRot;
      int var4 = var2.fpScale;
      boolean var5;
      if (!var2.facingRight) {
         var5 = true;
      } else {
         var5 = false;
      }

      this.initInstance(var1, var6, var3, var4, var5);
   }

    public void initInstance(CollPrimitive[] source, int[] parentPos, int parentRot, int parentScale, boolean parentFlip) {
        this.primSource = source;
        this.numPrims = source.length;
        for (int i = 0; i < this.numPrims; i++) {
            this.primInstance[i].primType = this.primSource[i].primType;
        }
        refresh(parentPos, parentRot, parentScale, parentFlip);
    }

    public void refresh(int[] parentPos, int parentRot, int parentScale, boolean parentFlip) {
        int minX = parentPos[0];
        int maxX = minX;
        int minY = parentPos[1];
        int maxY = minY;
        for (int i = 0; i < this.numPrims; i++) {
            this.primInstance[i].transform(this.primSource[i], parentPos, parentRot, parentScale, parentFlip);
            int[] pmin = this.primInstance[i].pmin;
            int[] pmax = this.primInstance[i].pmax;
            if (minX >= pmin[0]) {
                minX = pmin[0];
            }
            if (minY >= pmin[1]) {
                minY = pmin[1];
            }
            if (maxX <= pmax[0]) {
                maxX = pmax[0];
            }
            if (maxY <= pmax[1]) {
                maxY = pmax[1];
            }
        }
        this.outOfBounds = minX < 0 || minY < 0 || maxX >= TiledLevel.fpWorldMaxX || maxY >= TiledLevel.fpWorldMaxY;
        this.primRough.pmin[0] = minX;
        this.primRough.pmax[0] = maxX;
        this.primRough.pmin[1] = minY;
        this.primRough.pmax[1] = maxY;
        this.primRough.r0 = (maxX - minX) >> 1;
        this.primRough.r1 = (maxY - minY) >> 1;
        this.primRough.p0[0] = (minX + maxX) / 2;
        this.primRough.p0[1] = (minY + maxY) / 2;
        this.primRough.p0[0] = this.primRough.p0[0] < -536870912 ? this.primRough.p0[0] & Integer.MAX_VALUE : this.primRough.p0[0];
        this.primRough.p0[1] = this.primRough.p0[1] < -536870912 ? this.primRough.p0[1] & Integer.MAX_VALUE : this.primRough.p0[1];
    }

    public void debugDraw(int colParts, int colRough, boolean persist) {
    }

    public boolean collTestTileMap(CollRequest req) {
        if (this.outOfBounds) {
            return false;
        }
        TiledLevel tl = GameScreen.tiledLevel;
        if (!tl.collTestAABB(req, this.primRough.pmin[0], this.primRough.pmin[1], this.primRough.pmax[0], this.primRough.pmax[1], true, true)) {
            return false;
        }
        boolean coll = false;
        if (this.numPrims == 1 && this.primInstance[0].primType == 0 && (req.reqFlags & 255) == 0) {
            req.hit = true;
            return true;
        }
        if (req.inSolidSpace) {
            req.hit = true;
            return true;
        }
        for (int i = 0; i < this.numPrims; i++) {
            CollPrimitive prim = this.primInstance[i];
            switch (prim.primType) {
                case 0:
                    if (tl.collTestAABB(req, prim.pmin[0], prim.pmin[1], prim.pmax[0], prim.pmax[1], false, false)) {
                        coll = true;
                    }
                    break;
                case 1:
                    if (tl.collTestOBB(req, prim)) {
                        coll = true;
                    }
                    break;
                case 2:
                    if (tl.collTestCircle(req, prim.p0[0], prim.p0[1], prim.r0)) {
                        coll = true;
                    }
                    break;
                case 3:
                    if (tl.collTestTriangle(req, prim.p0, prim.p1, prim.p2)) {
                        coll = true;
                    }
                    break;
            }
        }
        return coll;
    }

    public boolean collTest(CollRequest req, CollBody b) {
        CollPrimitive ra = this.primRough;
        CollPrimitive rb = b.primRough;
        if (ra.pmin[0] > rb.pmax[0] || ra.pmax[0] < rb.pmin[0] || ra.pmin[1] > rb.pmax[1] || ra.pmax[1] < rb.pmin[1]) {
            return false;
        }
        boolean hit = false;
        tempReq.set(req.reqFlags, req.typeFlags, req.ignoreObjID);
        boolean booleanTest = (req.reqFlags & 255) == 0;
        for (int i = 0; i < this.numPrims; i++) {
            CollPrimitive prim = this.primInstance[i];
            if (prim.pmin[0] <= rb.pmax[0] && prim.pmax[0] >= rb.pmin[0] && prim.pmin[1] <= rb.pmax[1] && prim.pmax[1] >= rb.pmin[1]) {
                for (int j = 0; j < b.numPrims; j++) {
                    CollPrimitive prim2 = b.primInstance[j];
                    if (CollPrimitive.test(tempReq, prim, prim2)) {
                        req.hit = true;
                        hit = true;
                        if (booleanTest) {
                            return true;
                        }
                        if (tempReq.hit && !tempReq.deepContact) {
                            tempReq.addContactsTo(req);
                        }
                    }
                }
            }
        }
        return hit;
    }

    public boolean collTestRay(CollRequest req, int[] s, int[] e) {
        CollPrimitive ra = this.primRough;
        if ((s[0] < e[0] ? s[0] : e[0]) > ra.pmax[0]) {
            return false;
        }
        if ((s[0] > e[0] ? s[0] : e[0]) < ra.pmin[0]) {
            return false;
        }
        if ((s[1] < e[1] ? s[1] : e[1]) > ra.pmax[1]) {
            return false;
        }
        if ((s[1] > e[1] ? s[1] : e[1]) < ra.pmin[1]) {
            return false;
        }
        if ((req.reqFlags & 131072) != 0 && req.hit && req.fpHitPos[1] < ra.pmin[1]) {
            return false;
        }
        boolean booleanTest = (req.reqFlags & 255) == 0;
        req.copyTo(tempReq);
        boolean hit = false;
        for (int i = 0; i < this.numPrims; i++) {
            CollPrimitive prim = this.primInstance[i];
            if (booleanTest) {
                if (prim.testLineBoolean(s, e)) {
                    tempReq.copyTo(req);
                    hit = true;
                    break;
                }
            } else if (prim.testRay(tempReq, s, e)) {
                tempReq.copyTo(req);
                hit = true;
            }
        }
        return hit;
    }

    public boolean collTestBooleanLine(int[] s, int[] e) {
        for (int i = 0; i < this.numPrims; i++) {
            if (this.primInstance[i].testLineBoolean(s, e)) {
                return true;
            }
        }
        return false;
    }
}
