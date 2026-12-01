package com.fgol.game;

import com.fgol.lib.sys.FixedPoint;
import com.fgol.lib.sys.VecMath;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class ObjFarmer extends ObjHuman {
    public static final int cHealthPerc = 2;
    public static final int cNumShots = 3;
    public static final int cPointsNormal = 75;
    public static final int cShotFrame = 4;
    public static final int cfpHealthNormal = 196608;
    public int fpShotTimer;
    public boolean hasGun;
    public int shotCount;
    public static final int cfpWalkSpeedMin = FixedPoint.stringToFP("4");
    public static final int cfpWalkSpeedMax = FixedPoint.stringToFP("5");
    public static final int cfpRunSpeedMin = FixedPoint.stringToFP("10");
    public static final int cfpRunSpeedMax = FixedPoint.stringToFP("12");
    public static final int cfpWanderRange = FixedPoint.stringToFP("16");
    public static final int cfpShotTimeMin = FixedPoint.stringToFP("0.2");
    public static final int cfpShotTimeMax = FixedPoint.stringToFP("0.4");
    public static final int cfpMuzzleOffsetX = FixedPoint.stringToFP("1.3");
    public static final int cfpMuzzleOffsetY = FixedPoint.stringToFP("-1.8");
    public static final int cfpMaxShotAngle = FixedPoint.stringToFP("57");
    public static final int cfpMaxShotAngleXDir = FixedPoint.sinLut(cfpMaxShotAngle + 4194304);
    public static final int cfpMaxShotAngleYDir = FixedPoint.sinLut(cfpMaxShotAngle);
    public static final int cfpShotgunSpreadAngle = FixedPoint.stringToFP("4");
    public static final int cfpHalfShotgunSpread = cfpShotgunSpreadAngle >> 1;
    public static final int cfpHealthAbduct = FixedPoint.stringToFP("40");
    public static int[] fpMuzzlePos = new int[2];
    public static int[] fpShootDir = new int[2];
    public static final String strAbduct = getFullAbductString("FARMER");

    @Override // com.fgol.game.ObjHuman, com.fgol.game.GameObj
    public void reset() {
        super.reset();
        this.fpShotTimer = 0;
        this.shotCount = 0;
    }

    @Override // com.fgol.game.GameObj
    public void initNewObj() {
        int initAnimSet;
        int i;
        if (GameLogic.randRange(0, 3) > 0) {
            initAnimSet = 31;
            this.hasGun = true;
        } else {
            initAnimSet = 75;
            this.hasGun = false;
        }
        int i2 = this.subType == 1 ? cfpHealthAbduct : 196608;
        int i3 = cfpWanderRange;
        int iRandRange = GameLogic.randRange(cfpWalkSpeedMin, cfpWalkSpeedMax);
        int iRandRange2 = GameLogic.randRange(cfpRunSpeedMin, cfpRunSpeedMax);
        int i4 = this.subType != 1 ? -1 : 0;
        if (this.subType == 1) {
            i = 7;
        } else {
            i = this.hasGun ? 3 : 2;
        }
        initHumanCommon(initAnimSet, 2, 3, 75, i2, 2, i3, iRandRange, iRandRange2, i4, i);
    }

    @Override // com.fgol.game.GameObj
    public String getAbductString() {
        return strAbduct;
    }

    @Override // com.fgol.game.ObjHuman
    protected void checkEvadeOrAttack() {
        if (!this.falling && this.onScreen && game.gameState != 3) {
            boolean attack = false;
            GameLogic gameLogic = game;
            int[] p = GameLogic.player.fpPos;
            if (canSeePoint(p, cfpAttackViewSizeX, cfpAttackViewSizeY, cfpAttackViewSizeX, cfpAttackViewSizeY)) {
                attack = true;
            } else {
                GameLogic gameLogic2 = game;
                int[] p2 = GameLogic.player.fpPosClaw;
                if (canSeePoint(p2, cfpAttackViewSizeX, cfpAttackViewSizeY, cfpAttackViewSizeX, cfpAttackViewSizeY)) {
                    attack = true;
                }
            }
            if (attack) {
                setAIState(8);
            }
        }
    }

    @Override // com.fgol.game.GameObj
    protected void aiGotoStateAttack() {
        this.fpCurrentMoveSpeed = 0;
        this.fpVel[0] = 0;
        setAnimState(1);
        this.fpShotTimer = GameLogic.randRange(cfpShotTimeMin, cfpShotTimeMax);
        this.shotCount = 3;
    }

    @Override // com.fgol.game.ObjHuman, com.fgol.game.GameObj
    protected void aiGotoStateGrabbed() {
        GameSoundManager.sfxPlayObject(this, 134);
        super.aiGotoStateGrabbed();
    }

    @Override // com.fgol.game.GameObj
    protected void aiUpdateStateAttack() {
        checkForObstaclesAndHazards();
        updateBasicMovement();
        if (!this.falling && this.onScreen) {
            if (this.animState == 6) {
                if (checkAnimFinished()) {
                    setAnimState(1);
                    return;
                }
                return;
            }
            if (game.gameState == 3) {
                setAIState(3);
                return;
            }
            if (this.dangerLeft || this.dangerRight) {
                setAIState(7);
                return;
            }
            int i = this.fpPos[0];
            GameLogic gameLogic = game;
            this.facingRight = i < GameLogic.player.fpPos[0];
            this.fpShotTimer -= GameApp.fp_deltatime;
            if (this.fpShotTimer <= 0) {
                if (this.shotCount <= 0) {
                    setAIState(3);
                    return;
                }
                this.fpShotTimer = GameLogic.randRange(cfpShotTimeMin, cfpShotTimeMax);
                this.shotCount--;
                setAnimState(6);
                if (this.hasGun) {
                    GameSoundManager.farmerShooting(this);
                }
                this.fpVel[0] = 0;
            }
        }
    }

    private void fireWeapon() {
        getMuzzlePos(fpMuzzlePos);
        int[] iArr = tempPos;
        GameLogic gameLogic = game;
        iArr[0] = GameLogic.player.fpPos[0] - fpMuzzlePos[0];
        int[] iArr2 = tempPos;
        GameLogic gameLogic2 = game;
        iArr2[1] = GameLogic.player.fpPos[1] - fpMuzzlePos[1];
        VecMath.norm2d(tempPos, tempPos);
        checkClampAimDir(tempPos);
        fpShootDir[0] = tempPos[0];
        fpShootDir[1] = tempPos[1];
        ObjBullet.spawn(0, fpMuzzlePos, tempPos);
        int r = cfpHalfShotgunSpread & 16777215;
        tempPos[0] = ((int) ((((long) fpShootDir[0]) * ((long) FixedPoint.sinLut(r + 4194304))) >> 16)) - ((int) ((((long) fpShootDir[1]) * ((long) FixedPoint.sinLut(r))) >> 16));
        tempPos[1] = ((int) ((((long) fpShootDir[0]) * ((long) FixedPoint.sinLut(r))) >> 16)) + ((int) ((((long) fpShootDir[1]) * ((long) FixedPoint.sinLut(r + 4194304))) >> 16));
        ObjBullet.spawn(0, fpMuzzlePos, tempPos);
        tempPos[0] = ((int) ((((long) fpShootDir[0]) * ((long) FixedPoint.sinLut(cfpHalfShotgunSpread + 4194304))) >> 16)) - ((int) ((((long) fpShootDir[1]) * ((long) FixedPoint.sinLut(cfpHalfShotgunSpread))) >> 16));
        tempPos[1] = ((int) ((((long) fpShootDir[0]) * ((long) FixedPoint.sinLut(cfpHalfShotgunSpread))) >> 16)) + ((int) ((((long) fpShootDir[1]) * ((long) FixedPoint.sinLut(cfpHalfShotgunSpread + 4194304))) >> 16));
        ObjBullet.spawn(0, fpMuzzlePos, tempPos);
        GameSoundManager.sfxPlayObject(this, 55);
    }

    public void getMuzzlePos(int[] out) {
        out[0] = (this.facingRight ? cfpMuzzleOffsetX : -cfpMuzzleOffsetX) + this.fpPos[0];
        out[1] = this.fpPos[1] + cfpMuzzleOffsetY;
    }

    private void checkClampAimDir(int[] dir) {
        if ((dir[0] < 0) == this.facingRight) {
            dir[0] = -dir[0];
        }
        if ((dir[0] < 0 ? -dir[0] : dir[0]) < cfpMaxShotAngleXDir) {
            dir[0] = this.facingRight ? cfpMaxShotAngleXDir : -cfpMaxShotAngleXDir;
            dir[1] = dir[1] > 0 ? cfpMaxShotAngleYDir : -cfpMaxShotAngleYDir;
        }
    }

    @Override // com.fgol.game.GameObj
    public void updateAnimation() {
        int oldFrame = this.animSprite.frame;
        super.updateAnimation();
        int newFrame = this.animSprite.frame;
        if (oldFrame != newFrame && this.hasGun && this.animState == 6 && newFrame == 4) {
            fireWeapon();
        }
    }

    @Override // com.fgol.game.GameObj
    public void enableTempAbductable() {
        this.fpHealthForKilling = cfpHealthAbduct;
        this.grabPriority = 7;
        setAbductionTarget(0);
    }

    @Override // com.fgol.game.GameObj
    public void disableTempAbductable() {
        this.fpHealthForKilling = 196608;
        this.grabPriority = 3;
    }

    /* MERGED from vineflower: bytecode fingerprint matches (tools/merge_methods.py) */
   @Override
   public void saveState(DataOutputStream var1) throws IOException {
      super.saveState(var1);
      var1.writeInt(this.fpShotTimer);
      var1.writeInt(this.shotCount);
      byte var2;
      if (this.hasGun) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
   }

    @Override // com.fgol.game.ObjHuman, com.fgol.game.GameObj
    public void loadState(DataInputStream inputStream) throws IOException {
        super.loadState(inputStream);
        this.fpShotTimer = inputStream.readInt();
        this.shotCount = inputStream.readInt();
        this.hasGun = inputStream.readInt() != 0;
    }
}
