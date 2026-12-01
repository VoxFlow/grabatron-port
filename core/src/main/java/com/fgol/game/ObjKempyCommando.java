package com.fgol.game;

import com.fgol.lib.sys.FixedPoint;
import com.fgol.lib.sys.VecMath;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class ObjKempyCommando extends ObjSoldier {
    public static final int cKempyHealthPerc = 5;
    public static final int cKempyPointsNormal = 325;
    public static final int cfpHalfMachinegunSpread = 262144;
    public static final int cfpKempyHealthNormal = 196608;
    public static final int cfpKempyHealthAbduct = FixedPoint.stringToFP("75");
    public static final String strAbductKempy = getFullAbductString("COMMANDO");

    @Override // com.fgol.game.ObjSoldier, com.fgol.game.ObjHuman, com.fgol.game.GameObj
    public void reset() {
        super.reset();
    }

    @Override // com.fgol.game.ObjSoldier, com.fgol.game.GameObj
    public void initNewObj() {
        if (this.subType == 2) {
            this.isSentry = true;
        }
        initHumanCommon(74, 2, 3, 325, this.subType == 1 ? cfpKempyHealthAbduct : 196608, 5, cfpWanderRange, GameLogic.randRange(cfpWalkSpeedMin, cfpWalkSpeedMax), GameLogic.randRange(cfpRunSpeedMin, cfpRunSpeedMax), this.subType == 1 ? 1 : -1, this.subType == 1 ? 7 : 4);
    }

    @Override // com.fgol.game.ObjSoldier, com.fgol.game.GameObj
    public void updateAnimation() {
        int oldFrame = this.animSprite.frame;
        super.updateAnimation();
        int newFrame = this.animSprite.frame;
        if (oldFrame != newFrame && this.animState == 6) {
            if (safeToShoot()) {
                fireWeapon();
            }
            this.fpAnimScaleRate = 65536;
        }
    }

    @Override // com.fgol.game.ObjSoldier, com.fgol.game.GameObj
    public String getAbductString() {
        return strAbductKempy;
    }

    @Override // com.fgol.game.ObjSoldier
    public void getMuzzlePos(int[] out) {
        out[0] = (this.facingRight ? 131072 : -131072) + this.fpPos[0];
        out[1] = this.fpPos[1] - 131072;
    }

    @Override // com.fgol.game.ObjSoldier
    protected void fireWeapon() {
        getMuzzlePos(fpMuzzlePos);
        int[] iArr = tempPos;
        GameLogic gameLogic = game;
        iArr[0] = GameLogic.player.fpPos[0] - fpMuzzlePos[0];
        int[] iArr2 = tempPos;
        GameLogic gameLogic2 = game;
        iArr2[1] = GameLogic.player.fpPos[1] - fpMuzzlePos[1];
        VecMath.norm2d(tempPos, tempPos);
        int numSpawn = this.isElite ? 2 : 1;
        for (int i = 0; i < numSpawn; i++) {
            int r = GameLogic.randRange(-262144, 262144) & 16777215;
            tempPos2[0] = ((int) ((((long) tempPos[0]) * ((long) FixedPoint.sinLut(r + 4194304))) >> 16)) - ((int) ((((long) tempPos[1]) * ((long) FixedPoint.sinLut(r))) >> 16));
            tempPos2[1] = ((int) ((((long) tempPos[0]) * ((long) FixedPoint.sinLut(r))) >> 16)) + ((int) ((((long) tempPos[1]) * ((long) FixedPoint.sinLut(r + 4194304))) >> 16));
            checkClampAimDir(tempPos2);
            ObjBullet.spawn(1, fpMuzzlePos, tempPos2);
        }
        tempPos[0] = this.facingRight ? 46341 : -46341;
        tempPos[1] = -46341;
        GameScreen.effects.createMuzzleFlash(fpMuzzlePos, tempPos, 65536);
        GameSoundManager.sfxPlayObject(this, 23);
    }

    @Override // com.fgol.game.ObjSoldier, com.fgol.game.ObjHuman
    public void notifyDied(int cause) {
    }

    @Override // com.fgol.game.ObjSoldier, com.fgol.game.GameObj
    public void enableTempAbductable() {
        this.fpHealthForKilling = cfpKempyHealthAbduct;
        this.grabPriority = 7;
        setAbductionTarget(1);
    }

    @Override // com.fgol.game.ObjSoldier, com.fgol.game.GameObj
    public void disableTempAbductable() {
        this.fpHealthForKilling = 196608;
        this.grabPriority = 4;
    }
}
