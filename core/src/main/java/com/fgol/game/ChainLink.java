package com.fgol.game;

import com.fgol.lib.sys.FixedPoint;
import com.fgol.lib.sys.VecMath;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class ChainLink {
    public static final int cfpCollapseRate = 4194304;
    public static final int cfpExpandRate = 4194304;
    public static final int cfpExpandRateSlow = 1572864;
    public static final int cfpMinSwipeSpeed = 655360;
    public static final int cfpUnravelFixRate = 16777216;
    public static ObjPlayer root;
    public ChainLink child;
    public boolean collapse;
    public int fpChainPositionFraction;
    public int fpCollapseScale;
    public int fpFullLinkLen;
    public int fpLinkLen;
    public int fpRot;
    public int fpRotSpeed;
    public int fpTotalTorque;
    public ChainLink parent;
    public int tempSwipeScaleFactor;
    public static final int cfpAirDrag = FixedPoint.stringToFP("3");
    public static final int cfpChainGravity = FixedPoint.stringToFP("200");
    public static final int cfpTorqueScale = FixedPoint.stringToFP("0.083");
    public static final int cfpRotDamping = FixedPoint.stringToFP("0.9375");
    public static final int cfpCollapseMinScale = FixedPoint.stringToFP("0.1");
    public static final int cfpSwipeTorqueScale = FixedPoint.stringToFP("24");
    public static int[] tempPos = new int[2];
    public static int[] tempPos2 = new int[2];
    public static int[] fpAcc = new int[2];
    public int[] fpPosStart = new int[2];
    public int[] fpPosEnd = new int[2];
    public int[] fpPosCentre = new int[2];
    public int[] fpDir = new int[2];
    public int[] fpOldPosStart = new int[2];
    public int[] fpOldPosEnd = new int[2];
    public int[] fpOldPosCentre = new int[2];
    public int[] fpVelStart = new int[2];
    public int[] fpOldVelStart = new int[2];
    int[] tqTempPos = new int[2];

    public ChainLink() {
        reset();
    }

    public void reset() {
        this.parent = null;
        this.child = null;
        int[] iArr = this.fpPosStart;
        this.fpPosStart[1] = 0;
        iArr[0] = 0;
        int[] iArr2 = this.fpPosEnd;
        this.fpPosEnd[1] = 0;
        iArr2[0] = 0;
        int[] iArr3 = this.fpPosCentre;
        this.fpPosCentre[1] = 0;
        iArr3[0] = 0;
        this.fpDir[0] = 0;
        this.fpDir[1] = 65536;
        int[] iArr4 = this.fpOldPosStart;
        this.fpOldPosStart[1] = 0;
        iArr4[0] = 0;
        int[] iArr5 = this.fpOldPosEnd;
        this.fpOldPosEnd[1] = 0;
        iArr5[0] = 0;
        int[] iArr6 = this.fpOldPosCentre;
        this.fpOldPosCentre[1] = 0;
        iArr6[0] = 0;
        int[] iArr7 = this.fpVelStart;
        this.fpVelStart[1] = 0;
        iArr7[0] = 0;
        int[] iArr8 = this.fpOldVelStart;
        this.fpOldVelStart[1] = 0;
        iArr8[0] = 0;
        this.fpLinkLen = 0;
        this.fpFullLinkLen = 0;
        this.fpRot = 0;
        this.fpRotSpeed = 0;
        this.fpTotalTorque = 0;
        this.collapse = false;
        this.fpCollapseScale = 65536;
    }

    public void init(ChainLink _parent, ChainLink _child, int frac) {
        this.parent = _parent;
        this.child = _child;
        int i = ObjPlayer.cfpLinkLength;
        this.fpFullLinkLen = i;
        this.fpLinkLen = i;
        if (this.parent == null) {
            root.getChainAttachPoint(this.fpPosStart);
        } else {
            this.fpPosStart[0] = this.parent.fpPosEnd[0];
            this.fpPosStart[1] = this.parent.fpPosEnd[1];
        }
        this.fpPosEnd[0] = this.fpPosStart[0];
        this.fpPosEnd[1] = this.fpPosStart[1] + this.fpLinkLen;
        this.fpPosCentre[0] = this.fpPosStart[0];
        this.fpPosCentre[1] = this.fpPosStart[1] + (this.fpLinkLen >> 1);
        this.fpDir[0] = 0;
        this.fpDir[1] = 65536;
        this.fpOldPosStart[0] = this.fpPosStart[0];
        this.fpOldPosStart[1] = this.fpPosStart[1];
        this.fpOldPosEnd[0] = this.fpPosEnd[0];
        this.fpOldPosEnd[1] = this.fpPosEnd[1];
        this.fpOldPosCentre[0] = this.fpPosCentre[0];
        this.fpOldPosCentre[1] = this.fpPosCentre[1];
        int[] iArr = this.fpVelStart;
        this.fpVelStart[1] = 0;
        iArr[0] = 0;
        int[] iArr2 = this.fpOldVelStart;
        this.fpOldVelStart[1] = 0;
        iArr2[0] = 0;
        this.fpRot = 0;
        this.fpRotSpeed = 0;
        this.fpTotalTorque = 0;
        this.collapse = false;
        this.fpCollapseScale = 65536;
        this.tempSwipeScaleFactor = 65536;
        this.fpChainPositionFraction = frac;
    }

    /* MERGED from cfr: bytecode fingerprint matches (tools/merge_methods.py) */
    public void updateMovementFirstPass() {
        int n2;
        int n3;
        int n4;
        block8: {
            block7: {
                n4 = 1;
                n3 = GameApp.fp_deltatime;
                this.fpOldPosStart[0] = this.fpPosStart[0];
                this.fpOldPosStart[1] = this.fpPosStart[1];
                this.fpOldPosEnd[0] = this.fpPosEnd[0];
                this.fpOldPosEnd[1] = this.fpPosEnd[1];
                this.fpOldPosCentre[0] = this.fpPosCentre[0];
                this.fpOldPosCentre[1] = this.fpPosCentre[1];
                this.fpOldVelStart[0] = this.fpVelStart[0];
                this.fpOldVelStart[1] = this.fpVelStart[1];
                if (!this.collapse) break block7;
                if (this.fpCollapseScale > 0) {
                    this.fpCollapseScale -= (int)(0x400000L * (long)n3 >> 16);
                    n2 = this.fpCollapseScale > 0 ? this.fpCollapseScale : 0;
                    this.fpCollapseScale = n2;
                    if (this.fpCollapseScale == 0) {
                        this.fpRot = 0;
                        this.fpRotSpeed = 0;
                    }
                }
                break block8;
            }
            if (this.fpCollapseScale < 65536) {
                n2 = ChainLink.root.chainSlowExpand ? 0x180000 : 0x400000;
                this.fpCollapseScale += (int)((long)n2 * (long)n3 >> 16);
                n2 = this.fpCollapseScale < 65536 ? this.fpCollapseScale : 65536;
                this.fpCollapseScale = n2;
            }
        }
        n3 = (int)((long)this.fpCollapseScale * (long)(65536 - cfpCollapseMinScale) >> 16);
        n2 = cfpCollapseMinScale;
        this.fpLinkLen = (int)((long)this.fpFullLinkLen * (long)(n3 + n2) >> 16);
        n3 = (this.fpRot + 0x800000 & 0xFFFFFF) - 0x800000;
        n2 = n3 > 0 ? 1 : 0;
        if (GameScreen.game.fpSwipeDir[0] >= 0) {
            n4 = 0;
        }
        if (n2 != n4) {
            this.tempSwipeScaleFactor = 65536;
            return;
        }
        n2 = n3;
        if (n3 < 0) {
            n2 = -n3;
        }
        if ((n2 /= 30) >= 65536) {
            n2 = 65536;
        }
        this.tempSwipeScaleFactor = 65536 - n2;
    }

    private void applyTorque(int[] fpForce, int[] fpPos, int[] fpCentre) {
        this.tqTempPos[0] = fpPos[0] - fpCentre[0];
        this.tqTempPos[1] = fpPos[1] - fpCentre[1];
        int torque = ((int) ((((long) this.tqTempPos[0]) * ((long) fpForce[1])) >> 16)) - ((int) ((((long) this.tqTempPos[1]) * ((long) fpForce[0])) >> 16));
        this.fpTotalTorque += torque;
    }

    public void updateMovementSecondPass() {
        int dt = GameApp.fp_deltatime;
        int invDT = GameLogic.fpInvDeltaTime;
        if (this.parent == null) {
            root.getChainAttachPoint(tempPos);
        } else {
            tempPos[0] = this.parent.fpPosEnd[0];
            tempPos[1] = this.parent.fpPosEnd[1];
        }
        this.fpVelStart[0] = tempPos[0] - this.fpPosStart[0];
        this.fpVelStart[1] = tempPos[1] - this.fpPosStart[1];
        this.fpVelStart[0] = (int) ((((long) this.fpVelStart[0]) * ((long) invDT)) >> 16);
        this.fpVelStart[1] = (int) ((((long) this.fpVelStart[1]) * ((long) invDT)) >> 16);
        fpAcc[0] = this.fpVelStart[0] - this.fpOldVelStart[0];
        fpAcc[1] = this.fpVelStart[1] - this.fpOldVelStart[1];
        fpAcc[0] = (int) ((((long) fpAcc[0]) * ((long) invDT)) >> 16);
        fpAcc[1] = (int) ((((long) fpAcc[1]) * ((long) invDT)) >> 16);
        applyTorque(fpAcc, this.fpPosStart, this.fpPosCentre);
        this.fpPosStart[0] = tempPos[0];
        this.fpPosStart[1] = tempPos[1];
        tempPos[0] = 0;
        tempPos[1] = cfpChainGravity;
        applyTorque(tempPos, this.fpPosEnd, this.fpPosCentre);
        if (GameScreen.game.fpSwipeSpeed > 655360) {
            int swipeScale = (int) ((((long) (cfpSwipeTorqueScale >> 1)) * ((long) this.tempSwipeScaleFactor)) >> 16);
            tempPos[0] = (int) ((((long) GameScreen.game.fpSwipeVel[0]) * ((long) swipeScale)) >> 16);
            tempPos[1] = (int) ((((long) GameScreen.game.fpSwipeVel[1]) * ((long) swipeScale)) >> 16);
            applyTorque(tempPos, this.fpPosEnd, this.fpPosCentre);
        }
        if (this.fpVelStart[0] <= -16 || this.fpVelStart[0] >= 16 || this.fpVelStart[1] <= -16 || this.fpVelStart[1] >= 16) {
            int drag = VecMath.norm2d(tempPos, this.fpVelStart);
            tempPos[0] = -tempPos[0];
            tempPos[1] = -tempPos[1];
            int drag2 = (int) ((((long) ((int) ((((long) ((int) ((((long) drag) * ((long) drag)) >> 16))) * ((long) cfpAirDrag)) >> 16))) * ((long) dt)) >> 16);
            tempPos[0] = (int) ((((long) tempPos[0]) * ((long) drag2)) >> 16);
            tempPos[1] = (int) ((((long) tempPos[1]) * ((long) drag2)) >> 16);
            applyTorque(tempPos, this.fpPosEnd, this.fpPosCentre);
        }
        this.fpTotalTorque = (int) ((((long) this.fpTotalTorque) * ((long) cfpTorqueScale)) >> 16);
        if (this.fpCollapseScale == 0) {
            this.fpRotSpeed = 0;
            this.fpRot = 0;
        } else {
            this.fpRotSpeed += this.fpTotalTorque;
            this.fpRot += (int) ((((long) this.fpRotSpeed) * ((long) dt)) >> 16);
            this.fpRot &= 16777215;
            if (!root.chainAffectedByCollision) {
                attemptFixUnravel();
            }
            this.fpRotSpeed = (int) ((((long) this.fpRotSpeed) * ((long) cfpRotDamping)) >> 16);
        }
        this.fpTotalTorque = 0;
        this.fpDir[0] = -FixedPoint.sinLut(this.fpRot);
        this.fpDir[1] = FixedPoint.sinLut(this.fpRot + 4194304);
        this.fpPosCentre[0] = this.fpPosStart[0] + ((int) ((((long) this.fpDir[0]) * ((long) (this.fpLinkLen >> 1))) >> 16));
        this.fpPosCentre[1] = this.fpPosStart[1] + ((int) ((((long) this.fpDir[1]) * ((long) (this.fpLinkLen >> 1))) >> 16));
        this.fpPosEnd[0] = this.fpPosStart[0] + ((int) ((((long) this.fpDir[0]) * ((long) this.fpLinkLen)) >> 16));
        this.fpPosEnd[1] = this.fpPosStart[1] + ((int) ((((long) this.fpDir[1]) * ((long) this.fpLinkLen)) >> 16));
    }

    private void attemptFixUnravel() {
        int r;
        int dt = GameApp.fp_deltatime;
        int r2 = this.fpRot;
        if (this.parent != null) {
            r = r2 - this.parent.fpRot;
        } else {
            r = r2 - root.fpRot;
        }
        int r3 = ((r + 8388608) & 16777215) - 8388608;
        if (r3 < 0) {
            r3 = -r3;
        }
        if (r3 >= 4194304) {
            r3 = 4194304;
        }
        int r4 = r3 >> 6;
        if (r4 > 0) {
            this.fpRot = GameLogic.moveAngle(this.fpRot, 0, (int) ((((long) ((int) ((((long) r4) * 16777216) >> 16))) * ((long) dt)) >> 16));
        }
    }

    public void updateMovementThirdPass() {
        if (this.child == null) {
            root.getClawAttachPoint(tempPos);
        } else {
            tempPos[0] = this.child.fpPosStart[0];
            tempPos[1] = this.child.fpPosStart[1];
        }
        this.fpPosEnd[0] = tempPos[0];
        this.fpPosEnd[1] = tempPos[1];
        this.fpDir[0] = this.fpPosEnd[0] - this.fpPosStart[0];
        this.fpDir[1] = this.fpPosEnd[1] - this.fpPosStart[1];
        VecMath.norm2d(this.fpDir, this.fpDir);
        this.fpPosCentre[0] = this.fpPosEnd[0] + ((int) ((((long) this.fpDir[0]) * ((long) (-(this.fpLinkLen >> 1)))) >> 16));
        this.fpPosCentre[1] = this.fpPosEnd[1] + ((int) ((((long) this.fpDir[1]) * ((long) (-(this.fpLinkLen >> 1)))) >> 16));
        this.fpPosStart[0] = this.fpPosEnd[0] + ((int) ((((long) this.fpDir[0]) * ((long) (-this.fpLinkLen))) >> 16));
        this.fpPosStart[1] = this.fpPosEnd[1] + ((int) ((((long) this.fpDir[1]) * ((long) (-this.fpLinkLen))) >> 16));
        this.fpRot = -FixedPoint.asinLut(this.fpDir[0]);
        if (this.fpDir[1] < 0) {
            this.fpRot = 8388608 - this.fpRot;
        }
        this.fpRot &= 16777215;
    }

    /* MERGED from vineflower: bytecode fingerprint matches (tools/merge_methods.py) */
   public void saveState(DataOutputStream var1) throws IOException {
      GameApp.outputStreamWriteIntArray(var1, this.fpPosStart);
      GameApp.outputStreamWriteIntArray(var1, this.fpPosEnd);
      GameApp.outputStreamWriteIntArray(var1, this.fpPosCentre);
      GameApp.outputStreamWriteIntArray(var1, this.fpDir);
      GameApp.outputStreamWriteIntArray(var1, this.fpOldPosStart);
      GameApp.outputStreamWriteIntArray(var1, this.fpOldPosEnd);
      GameApp.outputStreamWriteIntArray(var1, this.fpOldPosCentre);
      GameApp.outputStreamWriteIntArray(var1, this.fpVelStart);
      GameApp.outputStreamWriteIntArray(var1, this.fpOldVelStart);
      var1.writeInt(this.fpLinkLen);
      var1.writeInt(this.fpFullLinkLen);
      var1.writeInt(this.fpRot);
      var1.writeInt(this.fpRotSpeed);
      var1.writeInt(this.fpTotalTorque);
      byte var2;
      if (this.collapse) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      var1.writeInt(this.fpCollapseScale);
   }

    public void loadState(DataInputStream inputStream) throws IOException {
        GameApp.inputStreamReadIntArray(inputStream, this.fpPosStart);
        GameApp.inputStreamReadIntArray(inputStream, this.fpPosEnd);
        GameApp.inputStreamReadIntArray(inputStream, this.fpPosCentre);
        GameApp.inputStreamReadIntArray(inputStream, this.fpDir);
        GameApp.inputStreamReadIntArray(inputStream, this.fpOldPosStart);
        GameApp.inputStreamReadIntArray(inputStream, this.fpOldPosEnd);
        GameApp.inputStreamReadIntArray(inputStream, this.fpOldPosCentre);
        GameApp.inputStreamReadIntArray(inputStream, this.fpVelStart);
        GameApp.inputStreamReadIntArray(inputStream, this.fpOldVelStart);
        this.fpLinkLen = inputStream.readInt();
        this.fpFullLinkLen = inputStream.readInt();
        this.fpRot = inputStream.readInt();
        this.fpRotSpeed = inputStream.readInt();
        this.fpTotalTorque = inputStream.readInt();
        this.collapse = inputStream.readInt() != 0;
        this.fpCollapseScale = inputStream.readInt();
    }
}
