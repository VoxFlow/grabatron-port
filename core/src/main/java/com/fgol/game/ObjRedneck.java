package com.fgol.game;

import com.fgol.lib.sys.FixedPoint;
import com.fgol.lib.sys.VecMath;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class ObjRedneck extends ObjHuman {
    public static final int cHealthPerc = 2;
    public static final int cNumThrows = 3;
    public static final int cPointsNormal = 100;
    public static final int cReleaseFrame = 4;
    public static final int cfpHealthNormal = 196608;
    public int fpThrowTimer;
    public boolean hasBottle;
    public int throwCount;
    public static final int cfpWalkSpeedMin = FixedPoint.stringToFP("4");
    public static final int cfpWalkSpeedMax = FixedPoint.stringToFP("5");
    public static final int cfpRunSpeedMin = FixedPoint.stringToFP("10");
    public static final int cfpRunSpeedMax = FixedPoint.stringToFP("12");
    public static final int cfpWanderRange = FixedPoint.stringToFP("16");
    public static final int cfpThrowTimeMin = FixedPoint.stringToFP("1");
    public static final int cfpThrowTimeMax = FixedPoint.stringToFP("3");
    public static final int cfpThrowOffsetX = FixedPoint.stringToFP("1.3");
    public static final int cfpThrowOffsetY = FixedPoint.stringToFP("-1.8");
    public static final int cfpMaxThrowAngle = FixedPoint.stringToFP("57");
    public static final int cfpMaxThrowAngleXDir = FixedPoint.sinLut(cfpMaxThrowAngle + 4194304);
    public static final int cfpMaxThrowAngleYDir = FixedPoint.sinLut(cfpMaxThrowAngle);
    public static final int cfpMinSpottingDistance = FixedPoint.stringToFP("30");
    public static final int cfpMaxSpottingDistance = FixedPoint.stringToFP("35");
    public static final int cfpHealthAbduct = FixedPoint.stringToFP("40");
    public static int[] fpThrowPos = new int[2];
    public static final String strAbduct = getFullAbductString("REDNECK");

    @Override // com.fgol.game.ObjHuman, com.fgol.game.GameObj
    public void reset() {
        super.reset();
        this.fpThrowTimer = 0;
        this.throwCount = 0;
    }

    @Override // com.fgol.game.GameObj
    public void initNewObj() {
        int initAnimSet;
        if (GameLogic.randBoolean()) {
            initAnimSet = 80;
            this.hasBottle = true;
        } else {
            initAnimSet = 81;
            this.hasBottle = false;
        }
        initHumanCommon(initAnimSet, 2, 3, 100, this.subType == 1 ? cfpHealthAbduct : 196608, 2, cfpWanderRange, GameLogic.randRange(cfpWalkSpeedMin, cfpWalkSpeedMax), GameLogic.randRange(cfpRunSpeedMin, cfpRunSpeedMax), this.subType != 1 ? -1 : 0, this.subType == 1 ? 7 : 2);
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

    @Override // com.fgol.game.ObjHuman, com.fgol.game.GameObj
    protected void aiGotoStateEvade() {
        GameSoundManager.redneckRunning(this);
        super.aiGotoStateEvade();
    }

    @Override // com.fgol.game.GameObj
    protected void aiGotoStateAttack() {
        this.fpCurrentMoveSpeed = 0;
        this.fpVel[0] = 0;
        setAnimState(1);
        this.fpThrowTimer = GameLogic.randRange(cfpThrowTimeMin, cfpThrowTimeMax);
        this.throwCount = 3;
    }

    @Override // com.fgol.game.ObjHuman, com.fgol.game.GameObj
    protected void aiGotoStateGrabbed() {
        GameSoundManager.sfxPlayObject(this, 138);
        super.aiGotoStateGrabbed();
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

         GameSoundManager.redneckSpotting(this);
      }

      super.aiUpdateStateWander();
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
            this.fpThrowTimer -= GameApp.fp_deltatime;
            if (this.fpThrowTimer <= 0) {
                if (this.throwCount <= 0) {
                    setAIState(3);
                    return;
                }
                this.fpThrowTimer = GameLogic.randRange(cfpThrowTimeMin, cfpThrowTimeMax);
                this.throwCount--;
                setAnimState(6);
                this.fpVel[0] = 0;
            }
        }
    }

    /* MERGED from vineflower: bytecode fingerprint matches (tools/merge_methods.py) */
   private void throwWeapon() {
      byte var1 = 0;
      this.getThrowPos(fpThrowPos);
      int[] var3 = tempPos;
      GameLogic var4 = game;
      var3[0] = GameLogic.player.fpPos[0] - fpThrowPos[0];
      int[] var6 = tempPos;
      GameLogic var5 = game;
      var6[1] = GameLogic.player.fpPos[1] - fpThrowPos[1];
      int var2 = GameLogic.randRange(65536, 393216);
      tempPos[1] = (int)((long)tempPos[1] * var2 >> 16);
      VecMath.norm2d(tempPos, tempPos);
      this.checkClampAimDir(tempPos);
      if (!this.hasBottle) {
         var1 = 1;
      }

      ObjThrownProjectile.spawn(var1, fpThrowPos, tempPos);
   }

    public void getThrowPos(int[] out) {
        out[0] = (this.facingRight ? cfpThrowOffsetX : -cfpThrowOffsetX) + this.fpPos[0];
        out[1] = this.fpPos[1] + cfpThrowOffsetY;
    }

    private void checkClampAimDir(int[] dir) {
        if ((dir[0] < 0) == this.facingRight) {
            dir[0] = -dir[0];
        }
        if (dir[1] > 0) {
            dir[1] = -dir[1];
        }
    }

    @Override // com.fgol.game.GameObj
    public void updateAnimation() {
        int oldFrame = this.animSprite.frame;
        super.updateAnimation();
        int newFrame = this.animSprite.frame;
        if (oldFrame != newFrame && this.animState == 6 && newFrame == 4) {
            throwWeapon();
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
        this.grabPriority = 2;
    }

    /* MERGED from vineflower: bytecode fingerprint matches (tools/merge_methods.py) */
   @Override
   public void saveState(DataOutputStream var1) throws IOException {
      super.saveState(var1);
      var1.writeInt(this.fpThrowTimer);
      var1.writeInt(this.throwCount);
      byte var2;
      if (this.hasBottle) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
   }

    @Override // com.fgol.game.ObjHuman, com.fgol.game.GameObj
    public void loadState(DataInputStream inputStream) throws IOException {
        super.loadState(inputStream);
        this.fpThrowTimer = inputStream.readInt();
        this.throwCount = inputStream.readInt();
        this.hasBottle = inputStream.readInt() != 0;
    }
}
