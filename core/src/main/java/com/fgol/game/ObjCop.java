package com.fgol.game;

import com.fgol.lib.sys.FixedPoint;
import com.fgol.lib.sys.VecMath;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class ObjCop extends ObjHuman {
    public static final int cHealthPerc = 3;
    public static final int cNumShots = 3;
    public static final int cPointsNormal = 150;
    public static final int cShotBurstSize = 3;
    public static final int cShotFrame = 6;
    public static final int cShotLoopFrame = 4;
    public static final int cfpHealthNormal = 196608;
    public int fpShotTimer;
    public int shotBurstCount;
    public int shotCount;
    public static final int cfpWalkSpeedMin = FixedPoint.stringToFP("4");
    public static final int cfpWalkSpeedMax = FixedPoint.stringToFP("5");
    public static final int cfpRunSpeedMin = FixedPoint.stringToFP("10");
    public static final int cfpRunSpeedMax = FixedPoint.stringToFP("12");
    public static final int cfpWanderRange = FixedPoint.stringToFP("16");
    public static final int cfpFirstShotTimeMin = FixedPoint.stringToFP("0.2");
    public static final int cfpFirstShotTimeMax = FixedPoint.stringToFP("0.8");
    public static final int cfpShotTimeMin = FixedPoint.stringToFP("0.8");
    public static final int cfpShotTimeMax = FixedPoint.stringToFP("1.2");
    public static final int cfpMuzzleOffsetX = FixedPoint.stringToFP("1.3");
    public static final int cfpMuzzleOffsetY = FixedPoint.stringToFP("-1.8");
    public static final int cfpMaxShotAngle = FixedPoint.stringToFP("57");
    public static final int cfpMaxShotAngleXDir = FixedPoint.sinLut(cfpMaxShotAngle + 4194304);
    public static final int cfpMaxShotAngleYDir = FixedPoint.sinLut(cfpMaxShotAngle);
    public static final int cfpMinSpottingDistance = FixedPoint.stringToFP("30");
    public static final int cfpMaxSpottingDistance = FixedPoint.stringToFP("35");
    public static final int cfpHealthAbduct = FixedPoint.stringToFP("56");
    public static int[] fpMuzzlePos = new int[2];
    public static int[] fpShootDir = new int[2];
    public static final String strAbduct = getFullAbductString("COP");

    @Override // com.fgol.game.ObjHuman, com.fgol.game.GameObj
    public void reset() {
        super.reset();
        this.fpShotTimer = 0;
        this.shotCount = 0;
        this.shotBurstCount = 0;
    }

    @Override // com.fgol.game.GameObj
    public void initNewObj() {
        initHumanCommon(35, 2, 3, 150, this.subType == 1 ? cfpHealthAbduct : 196608, 3, cfpWanderRange, GameLogic.randRange(cfpWalkSpeedMin, cfpWalkSpeedMax), GameLogic.randRange(cfpRunSpeedMin, cfpRunSpeedMax), this.subType == 1 ? 1 : -1, this.subType == 1 ? 7 : 3);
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

    /* MERGED from vineflower: bytecode fingerprint matches (tools/merge_methods.py) */
   @Override
   protected void aiUpdateStateWander() {
      label23: {
         label25: {
            int var1 = this.fpPos[0];
            GameLogic var2 = game;
            var1 -= GameLogic.player.fpPos[0];
            if (var1 > cfpMinSpottingDistance && var1 < cfpMaxSpottingDistance) {
               var2 = game;
               if (GameLogic.player.fpVel[0] > 0) {
                  break label25;
               }
            }

            if (var1 >= -cfpMinSpottingDistance || var1 <= -cfpMaxSpottingDistance) {
               break label23;
            }

            var2 = game;
            if (GameLogic.player.fpVel[0] >= 0) {
               break label23;
            }
         }

         GameSoundManager.copSpotting(this);
      }

      super.aiUpdateStateWander();
   }

    @Override // com.fgol.game.GameObj
    protected void aiGotoStateAttack() {
        this.fpCurrentMoveSpeed = 0;
        this.fpVel[0] = 0;
        setAnimState(1);
        setMoveType(0, this.currentMoveDirRight);
        this.fpShotTimer = GameLogic.randRange(cfpFirstShotTimeMin, cfpFirstShotTimeMax);
        this.shotCount = 3;
        if (this.isElite) {
            this.shotCount <<= 1;
        }
        this.shotBurstCount = 0;
        GameSoundManager.copShooting(this);
    }

    @Override // com.fgol.game.GameObj
    protected void aiUpdateStateAttack() {
        checkForObstaclesAndHazards();
        updateBasicMovement();
        if (!this.falling) {
            if (this.animState == 6) {
                if ((this.shotBurstCount == 3 && !this.animSprite.isPlayingForwards()) || !this.onScreen) {
                    setAnimState(1);
                    setMoveType(0, this.currentMoveDirRight);
                    this.shotBurstCount = 0;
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
                if (this.isElite) {
                    this.fpShotTimer = 0;
                }
                this.shotCount--;
                setAnimState(6);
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
        ObjBullet.spawn(1, fpMuzzlePos, tempPos);
        GameScreen.effects.createMuzzleFlash(fpMuzzlePos, tempPos, 32768);
        GameSoundManager.sfxPlayObject(this, 23);
        this.shotBurstCount++;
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
        boolean wasPlayingForwards = this.animSprite.isPlayingForwards();
        super.updateAnimation();
        int newFrame = this.animSprite.frame;
        boolean changedDir = wasPlayingForwards && !this.animSprite.isPlayingForwards();
        if (oldFrame != newFrame) {
            if (this.animState == 6 && newFrame == 6 && this.animSprite.isPlayingForwards()) {
                fireWeapon();
            }
            if (this.animState == 6 && newFrame == 4 && !this.animSprite.isPlayingForwards()) {
                this.animSprite.setPlayDirection(true);
            }
        }
        if (changedDir) {
            int i = this.fpPos[0];
            GameLogic gameLogic = game;
            this.facingRight = i < GameLogic.player.fpPos[0];
        }
    }

    @Override // com.fgol.game.ObjHuman, com.fgol.game.GameObj
    protected void setAnimStateInternal(int newState) {
        this.fpAnimScaleRate = 65536;
        switch (newState) {
            case 6:
                playAnim(10, true, true, false);
                if (this.isElite) {
                    this.fpAnimScaleRate = 131072;
                }
                break;
            default:
                super.setAnimStateInternal(newState);
                break;
        }
    }

    @Override // com.fgol.game.ObjHuman, com.fgol.game.GameObj
    public void saveState(DataOutputStream outputStream) throws IOException {
        super.saveState(outputStream);
        outputStream.writeInt(this.fpShotTimer);
        outputStream.writeInt(this.shotCount);
        outputStream.writeInt(this.shotBurstCount);
    }

    @Override // com.fgol.game.ObjHuman, com.fgol.game.GameObj
    public void loadState(DataInputStream inputStream) throws IOException {
        super.loadState(inputStream);
        this.fpShotTimer = inputStream.readInt();
        this.shotCount = inputStream.readInt();
        this.shotBurstCount = inputStream.readInt();
    }

    @Override // com.fgol.game.GameObj
    public void enableTempAbductable() {
        this.fpHealthForKilling = cfpHealthAbduct;
        this.grabPriority = 7;
        setAbductionTarget(1);
    }

    @Override // com.fgol.game.GameObj
    public void disableTempAbductable() {
        this.fpHealthForKilling = 196608;
        this.grabPriority = 3;
    }
}
