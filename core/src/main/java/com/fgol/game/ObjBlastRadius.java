package com.fgol.game;

import com.fgol.lib.sys.FixedPoint;
import com.fgol.lib.sys.VecMath;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class ObjBlastRadius extends GameObj {
    public static final int eDataDamage = 2;
    public static final int eDataForce = 3;
    public static final int eDataRadius = 1;
    public static final int eDataSpawnDelay = 0;
    public static final int eDataVibrateAmount = 4;
    public static final int eTypeDefault = 0;
    public static final int eTypeHeliRocketWeak = 7;
    public static final int eTypePlayerDeathFinal = 2;
    public static final int eTypePlayerDeathNormal = 1;
    public static final int eTypeRocket = 4;
    public static final int eTypeRocketFighterJet = 9;
    public static final int eTypeRocketWeak = 8;
    public static final int eTypeSmartBomb = 6;
    public static final int eTypeTankShell = 3;
    public static final int eTypeVehicle = 5;
    public int fpSpawnDelayTimer;
    public int ignoreObjID;
    public static final int cfpGlobalPlayerDamageScale = FixedPoint.stringToFP("0.5");
    public static final int cfpGlobalObjDamageScale = FixedPoint.stringToFP("4");
    public static final int cfpNonPlayerExtraForceScale = FixedPoint.stringToFP("6");
    public static int[][] data = {new int[]{4096, 720896, 8388608, 67108864, 150}, new int[]{4096, 1310720, 33554432, 134217728, 400}, new int[]{4096, 2621440, 67108864, 134217728, 500}, new int[]{4096, 524288, 8388608, 67108864, 200}, new int[]{4096, 393216, 8388608, 33554432, 200}, new int[]{4096, 589824, 8388608, 67108864, 100}, new int[]{4096, 2621440, 67108864, 134217728, 500}, new int[]{4096, 393216, 5832704, 33554432, 200}, new int[]{4096, 393216, 6553600, 33554432, 200}, new int[]{4096, 393216, 4194304, 33554432, 200}};
    public static int[] tempPos = new int[2];
    public static int[] tempPos2 = new int[2];

    @Override // com.fgol.game.GameObj
    public void reset() {
        super.reset();
        this.fpSpawnDelayTimer = 0;
    }

    public static ObjBlastRadius spawn(int id, int[] pos, int _ignoreObjID) {
        ObjBlastRadius obj = (ObjBlastRadius) world.allocateGameObj(5);
        obj.initNewObj(pos, null, id);
        obj.ignoreObjID = _ignoreObjID;
        int[] table = data[id];
        obj.fpSpawnDelayTimer = table[0];
        return obj;
    }

    @Override // com.fgol.game.GameObj
    public void initNewObj() {
        this.objType = 5;
        this.animSet = -1;
        this.animState = 0;
        initExtents(false);
        setAIState(2);
    }

    @Override // com.fgol.game.GameObj
    protected void aiUpdateStateIdle() {
        int fpDamage;
        int dt = GameApp.fp_deltatime;
        if (this.fpSpawnDelayTimer > 0) {
            this.fpSpawnDelayTimer -= dt;
            this.fpSpawnDelayTimer = this.fpSpawnDelayTimer > 0 ? this.fpSpawnDelayTimer : 0;
            return;
        }
        int[] table = data[this.subType];
        int numObj = world.gatherObjectsInRange(foundObjList, this.fpPos, table[1], -1);
        for (int i = 0; i < numObj; i++) {
            GameObj obj = foundObjList[i];
            CollBody cb = obj.collBody;
            if (obj.uid != this.ignoreObjID) {
                obj.wakeFromRest();
                int[] fpObjPos = cb.primRough.p0;
                int fpApproxRadius = cb.primRough.r0 > cb.primRough.r1 ? cb.primRough.r0 : cb.primRough.r1;
                tempPos[0] = fpObjPos[0] - this.fpPos[0];
                tempPos[1] = fpObjPos[1] - this.fpPos[1];
                int fpDistToObjCentre = VecMath.len2d(tempPos);
                int i2 = fpDistToObjCentre - fpApproxRadius;
                int i3 = table[1];
                boolean canApplyForce = obj.collideType != 2;
                GameLogic gameLogic = game;
                if (obj == GameLogic.player) {
                    GameLogic gameLogic2 = game;
                    if (GameLogic.player.crashState != 0) {
                        canApplyForce = false;
                    }
                }
                if (obj.objType == 8 && ((ObjHelicopter) obj).dying) {
                    canApplyForce = false;
                }
                if (canApplyForce) {
                    int fpForceAmount = (int) ((((long) table[3]) << 16) / ((long) obj.fpMass));
                    GameLogic gameLogic3 = game;
                    if (obj != GameLogic.player) {
                        fpForceAmount = (int) ((((long) fpForceAmount) * ((long) cfpNonPlayerExtraForceScale)) >> 16);
                    }
                    tempPos[0] = fpObjPos[0] - this.fpPos[0];
                    tempPos[1] = fpObjPos[1] - this.fpPos[1];
                    VecMath.norm2d(tempPos, tempPos);
                    tempPos[0] = (int) ((((long) tempPos[0]) * ((long) fpForceAmount)) >> 16);
                    tempPos[1] = (int) ((((long) tempPos[1]) * ((long) fpForceAmount)) >> 16);
                    tempPos2[0] = this.fpPos[0] + GameLogic.randRange(-65536, 65536);
                    tempPos2[1] = this.fpPos[1] + GameLogic.randRange(0, 65536);
                    obj.applyForce(tempPos, tempPos2);
                }
                int fpDamage2 = table[2];
                if (obj.objClass == 0) {
                    fpDamage = (int) ((((long) fpDamage2) * ((long) cfpGlobalPlayerDamageScale)) >> 16);
                } else {
                    fpDamage = (int) ((((long) fpDamage2) * ((long) cfpGlobalObjDamageScale)) >> 16);
                }
                if (this.subType == 1 || this.subType == 2 || this.subType == 6) {
                    obj.instantDestructionHit = true;
                }
                obj.inflictPointDamage(fpDamage, false, false, true, obj.fpPos);
                if (this.subType == 6) {
                    boolean big = GameLogic.randRange(0, 10) > 5;
                    GameScreen.effects.create(big ? 2 : 1, 1, obj.fpPos, GameLogic.randRange(65536, 98304));
                }
                if (obj.objClass == 0) {
                    GameSoundManager.soldierSuccess(null);
                }
            }
        }
        game.requestScreenShake(65536);
        int vibrateAmount = data[this.subType][4];
        if (vibrateAmount > 0) {
            game.vibrateAtPos(this.fpPos, vibrateAmount);
        }
        requestDelete();
    }

    @Override // com.fgol.game.GameObj
    public void saveState(DataOutputStream outputStream) throws IOException {
        super.saveState(outputStream);
        outputStream.writeInt(this.fpSpawnDelayTimer);
        outputStream.writeInt(this.ignoreObjID);
    }

    @Override // com.fgol.game.GameObj
    public void loadState(DataInputStream inputStream) throws IOException {
        super.loadState(inputStream);
        this.fpSpawnDelayTimer = inputStream.readInt();
        this.ignoreObjID = inputStream.readInt();
    }
}
