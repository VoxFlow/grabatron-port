package com.fgol.game;

import com.fgol.lib.gfx.GfxUtils;
import com.fgol.lib.gfx.ImageSequence;
import com.fgol.lib.sys.FixedPoint;
import com.fgol.lib.sys.VecMath;
import com.fgol.platform.graphics.fgolGraphics;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class ObjArmyHelicopter extends ObjHelicopter {
    public static final int cHealthDropPerc = 25;
    public static final int cLightColor0 = -16711936;
    public static final int cLightColor1 = -256;
    public static final int cLightColor2 = -65536;
    public static final int cNumBulletsPerShot0 = 2;
    public static final int cNumBulletsPerShot1 = 2;
    public static final int cNumBulletsPerShot2 = 3;
    public static final int cOverlayTint0 = 0;
    public static final int cOverlayTint1 = -4194304;
    public static final int cOverlayTint2 = -16776961;
    public static final int cPoints0 = 2000;
    public static final int cPoints1 = 3000;
    public static final int cPoints2 = 4000;
    public static final int cfpHangBackDistance = 2621440;
    public static final int cfpMaxSpeed0 = 1310720;
    public static final int cfpMaxSpeed1 = 1441792;
    public static final int cfpMaxSpeed2 = 1572864;
    public static final int cfpPatrolRangeX = 5242880;
    public static final int cfpStrobeRate = 131072;
    public static final int eTypeEasy = 0;
    public static final int eTypeHard = 2;
    public static final int eTypeMedium = 1;
    public boolean attackBurstOn;
    public int fpAttackBurstTimer;
    public int fpFrontGunShotTimer;
    public int fpMissileShotTimer;
    public int fpStrobePhase;
    public AnimSprite sprLight = new AnimSprite();
    public static final int cfpFrontGunFireRate = FixedPoint.stringToFP("10");
    public static final int cfpMissileFireRate0 = FixedPoint.stringToFP("1");
    public static final int cfpMissileFireRate1 = FixedPoint.stringToFP("1.25");
    public static final int cfpMissileFireRate2 = FixedPoint.stringToFP("1.5");
    public static final int cfpFrontGunFireTime = (int) (4294967296L / ((long) cfpFrontGunFireRate));
    public static final int cfpMissileFireTime0 = (int) (4294967296L / ((long) cfpMissileFireRate0));
    public static final int cfpMissileFireTime1 = (int) (4294967296L / ((long) cfpMissileFireRate1));
    public static final int cfpMissileFireTime2 = (int) (4294967296L / ((long) cfpMissileFireRate2));
    public static final int cfpFrontGunMinShootDot0 = FixedPoint.stringToFP("0.9");
    public static final int cfpFrontGunMinShootDot1 = FixedPoint.stringToFP("0.86");
    public static final int cfpFrontGunMinShootDot2 = FixedPoint.stringToFP("0.8");
    public static final int cfpHalfFrontGunSpread = FixedPoint.stringToFP("3");
    public static final int cfpAttackBurstOnTime0 = FixedPoint.stringToFP("2");
    public static final int cfpAttackBurstOffTime0 = FixedPoint.stringToFP("1.5");
    public static final int cfpAttackBurstOnTime1 = FixedPoint.stringToFP("2.2");
    public static final int cfpAttackBurstOffTime1 = FixedPoint.stringToFP("1.5");
    public static final int cfpAttackBurstOnTime2 = FixedPoint.stringToFP("2.4");
    public static final int cfpAttackBurstOffTime2 = FixedPoint.stringToFP("1.4");
    public static final int cfpScale0 = FixedPoint.stringToFP("0.9");
    public static final int cfpScale1 = FixedPoint.stringToFP("0.9");
    public static final int cfpScale2 = FixedPoint.stringToFP("0.9");
    public static final int[] cfpMissileFireTime = {cfpMissileFireTime0, cfpMissileFireTime1, cfpMissileFireTime2};
    public static final int[] cfpFrontGunMinShootDot = {cfpFrontGunMinShootDot0, cfpFrontGunMinShootDot1, cfpFrontGunMinShootDot2};
    public static final int[] cNumBulletsPerShot = {2, 2, 3};
    public static final int[] cfpAttackBurstOnTime = {cfpAttackBurstOnTime0, cfpAttackBurstOnTime1, cfpAttackBurstOnTime2};
    public static final int[] cfpAttackBurstOffTime = {cfpAttackBurstOffTime0, cfpAttackBurstOffTime1, cfpAttackBurstOffTime2};
    public static final int[] cfpMaxSpeed = {1310720, 1441792, 1572864};
    public static final int[] cLightColor = {-16711936, -256, -65536};
    public static final int[] cfpScale = {cfpScale0, cfpScale1, cfpScale2};
    public static final int[] cOverlayTint = {0, -4194304, -16776961};
    public static final int[] cPoints = {2000, 3000, 4000};
    public static final int[] cfpFrontGunMuzzlePos = {538214, 235929};
    public static final int[] cfpMissileMuzzlePos = {272793, 243302};
    public static final int[][] cfpLightPos = {new int[]{44236, 258048}, new int[]{-715161, -184320}};
    public static final int[] cfpBladeLeft = {-530841, -117964};
    public static final int[] cfpBladeRight = {914227, -88473};
    public static final int[] cfpDebrisNose = {265420, 125337};
    public static final int[] cfpDebrisTail = {-575078, 81100};
    public static final int[] cfpDebrisRotor = {-774144, -125337};
    public static int[] fpTempMuzzlePos = new int[2];

    @Override // com.fgol.game.GameObj
    public void removeRefs(boolean recycle) {
        super.removeRefs(recycle);
        if (!recycle) {
            this.sprLight = null;
        }
    }

    @Override // com.fgol.game.ObjHelicopter, com.fgol.game.GameObj
    public void reset() {
        super.reset();
        this.fpFrontGunShotTimer = 0;
        this.fpMissileShotTimer = 0;
        this.fpAttackBurstTimer = 0;
        this.attackBurstOn = false;
        this.fpStrobePhase = 0;
    }

    @Override // com.fgol.game.GameObj
    public void initNewObj() {
        int giveHealth = GameLogic.randRange(0, 100) < 25 ? 6553600 : 0;
        initHelicopterCommon(105, cfpScale[this.subType], cfpMaxSpeed[this.subType], 2621440, 5242880, cPoints[this.subType], giveHealth, cOverlayTint[this.subType]);
        ImageSequence gfxLight = GameScreen.effects.getImageSequence(10);
        this.sprLight.startAnim(gfxLight, 10, true, false, false, 65536);
        this.sprLight.flipped = false;
        this.sprLight.fpRot = 0;
        this.sprLight.blendMode = 1;
    }

    @Override // com.fgol.game.ObjHelicopter, com.fgol.game.GameObj
    public void process() {
        updateStrobeLights();
        super.process();
    }

    @Override // com.fgol.game.ObjHelicopter, com.fgol.game.GameObj
    protected void aiGotoStateAttack() {
        super.aiGotoStateAttack();
        this.fpAttackBurstTimer = 0;
        this.attackBurstOn = true;
    }

    /* MERGED from vineflower: bytecode fingerprint matches (tools/merge_methods.py) */
   @Override
   protected void updateShooting() {
      byte var2 = 0;
      int var3 = GameApp.fp_deltatime;
      this.fpAttackBurstTimer += var3;
      if (this.attackBurstOn && this.fpAttackBurstTimer > cfpAttackBurstOnTime[this.subType]
         || !this.attackBurstOn && this.fpAttackBurstTimer > cfpAttackBurstOffTime[this.subType]) {
         boolean var4;
         if (!this.attackBurstOn) {
            var4 = true;
         } else {
            var4 = false;
         }

         this.attackBurstOn = var4;
         this.fpAttackBurstTimer = 0;
      }

      int var1;
      if (this.fpFrontGunShotTimer - var3 > 0) {
         var1 = this.fpFrontGunShotTimer - var3;
      } else {
         var1 = 0;
      }

      this.fpFrontGunShotTimer = var1;
      var1 = var2;
      if (this.fpMissileShotTimer - var3 > 0) {
         var1 = this.fpMissileShotTimer - var3;
      }

      this.fpMissileShotTimer = var1;
      if (this.attackBurstOn && !this.turning && this.onScreen && game.gameState != 3 && this.tryToShoot) {
         if (this.fpFrontGunShotTimer == 0) {
            this.checkFireFrontGun();
         }

         if (this.fpMissileShotTimer == 0) {
            this.checkFireMissile();
         }
      }
   }

    private void checkFireFrontGun() {
        transformPoint(fpTempMuzzlePos, cfpFrontGunMuzzlePos);
        int[] iArr = tempPos;
        GameLogic gameLogic = game;
        iArr[0] = GameLogic.player.fpPos[0] - fpTempMuzzlePos[0];
        int[] iArr2 = tempPos;
        GameLogic gameLogic2 = game;
        iArr2[1] = GameLogic.player.fpPos[1] - fpTempMuzzlePos[1];
        VecMath.norm2d(tempPos, tempPos);
        getForwardDir(tempPos2);
        int dot = ((int) ((((long) tempPos[0]) * ((long) tempPos2[0])) >> 16)) + ((int) ((((long) tempPos[1]) * ((long) tempPos2[1])) >> 16));
        if (dot > cfpFrontGunMinShootDot[this.subType]) {
            for (int i = 0; i < cNumBulletsPerShot[this.subType]; i++) {
                int r = GameLogic.randRange(-cfpHalfFrontGunSpread, cfpHalfFrontGunSpread) & 16777215;
                tempPos2[0] = ((int) ((((long) tempPos[0]) * ((long) FixedPoint.sinLut(r + 4194304))) >> 16)) - ((int) ((((long) tempPos[1]) * ((long) FixedPoint.sinLut(r))) >> 16));
                tempPos2[1] = ((int) ((((long) tempPos[0]) * ((long) FixedPoint.sinLut(r))) >> 16)) + ((int) ((((long) tempPos[1]) * ((long) FixedPoint.sinLut(r + 4194304))) >> 16));
                ObjBullet.spawn(2, fpTempMuzzlePos, tempPos2);
            }
            getForwardDir(tempPos);
            GameScreen.effects.createMuzzleFlash(fpTempMuzzlePos, tempPos, 65536);
            GameSoundManager.sfxPlayObject(this, 23);
            this.fpFrontGunShotTimer = cfpFrontGunFireTime;
        }
    }

    private void checkFireMissile() {
        transformPoint(fpTempMuzzlePos, cfpMissileMuzzlePos);
        getForwardDir(tempPos);
        int r = GameLogic.randRange(-2097152, 2097152) & 16777215;
        tempPos2[0] = ((int) ((((long) tempPos[0]) * ((long) FixedPoint.sinLut(r + 4194304))) >> 16)) - ((int) ((((long) tempPos[1]) * ((long) FixedPoint.sinLut(r))) >> 16));
        tempPos2[1] = ((int) ((((long) tempPos[0]) * ((long) FixedPoint.sinLut(r))) >> 16)) + ((int) ((((long) tempPos[1]) * ((long) FixedPoint.sinLut(r + 4194304))) >> 16));
        int rocketType = this.subType == 0 ? 6 : 2;
        ObjRocket.spawn(rocketType, fpTempMuzzlePos, tempPos2, this.uid);
        this.fpMissileShotTimer = cfpMissileFireTime[this.subType];
    }

    @Override // com.fgol.game.ObjHelicopter
    protected void checkStartAttacking() {
        GameLogic gameLogic = game;
        int[] targetPos = GameLogic.player.fpPos;
        int fpActivateRange = 2097152;
        if ((targetPos[0] > this.fpPos[0]) == this.facingRight && !this.turning && this.fpAIStateTime > 65536) {
            fpActivateRange = 2621440;
        }
        if (this.subType == 1) {
            fpActivateRange = 2621440;
        } else if (this.subType == 2) {
            fpActivateRange = 3145728;
        }
        if (isInsideRangeOfPoint(targetPos, fpActivateRange)) {
            setAIState(8);
        }
    }

    @Override // com.fgol.game.ObjHelicopter
    protected void checkStopAttacking() {
        GameLogic gameLogic = game;
        int[] targetPos = GameLogic.player.fpPos;
        if (this.fpAIStateTime > 196608 && !isInsideRangeOfPoint(targetPos, 2621440)) {
            setAIState(3);
        }
    }

    private void updateStrobeLights() {
        this.fpStrobePhase += (int) ((131072 * ((long) GameApp.fp_deltatime)) >> 16);
        this.fpStrobePhase &= 65535;
    }

    @Override // com.fgol.game.GameObj
    public void paint(fgolGraphics g) {
        super.paint(g);
        if (this.overlayTint != 0) {
            TiledLevel.worldToScreenPos(tempPos, this.fpPos);
            drawTintedOverlay(g, this.animSprite, tempPos, this.overlayTint);
        }
        for (int i = 0; i < 2; i++) {
            tempPos[0] = cfpLightPos[i][0];
            tempPos[1] = cfpLightPos[i][1];
            if (this.turning) {
                int n = this.animSprite.gfx.numFrames;
                int scale = ((n - this.animSprite.frame) << 16) / n;
                tempPos[0] = (int) ((((long) tempPos[0]) * ((long) scale)) >> 16);
            }
            transformPoint(tempPos, tempPos);
            TiledLevel.worldToScreenPos(tempPos, tempPos);
            int t = (this.fpStrobePhase + (32768 * i)) & 65535;
            this.sprLight.fpScale = this.animSprite.fpScale;
            this.sprLight.tintColor = GfxUtils.lerpColour(t, cLightColor[this.subType], -16777216);
            this.sprLight.paint(g, tempPos[0], tempPos[1]);
        }
    }

    @Override // com.fgol.game.ObjHelicopter
    protected void getBladePos() {
        transformPoint(this.fpBladeLeft, cfpBladeLeft);
        transformPoint(this.fpBladeRight, cfpBladeRight);
    }

    @Override // com.fgol.game.ObjHelicopter
    protected void spawnBigDebrisParts() {
        transformPoint(tempPos, cfpDebrisNose);
        ObjDebris.spawn(29, 1, tempPos, 0, 0, this.fpScale, -1, 0, this.overlayTint);
        transformPoint(tempPos, cfpDebrisTail);
        ObjDebris.spawn(30, 1, tempPos, 0, 0, this.fpScale, -1, 0, this.overlayTint);
        transformPoint(tempPos, cfpDebrisRotor);
        ObjDebris.spawn(31, 1, tempPos, 0, 0, this.fpScale, -1, 0, this.overlayTint);
    }

    @Override // com.fgol.game.ObjHelicopter
    public int getMainDebrisType() {
        return 28;
    }

    /* MERGED from vineflower: bytecode fingerprint matches (tools/merge_methods.py) */
   @Override
   public void saveState(DataOutputStream var1) throws IOException {
      super.saveState(var1);
      var1.writeInt(this.fpFrontGunShotTimer);
      var1.writeInt(this.fpMissileShotTimer);
      var1.writeInt(this.fpAttackBurstTimer);
      byte var2;
      if (this.attackBurstOn) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      var1.writeInt(this.fpStrobePhase);
      this.sprLight.saveState(var1);
   }

    @Override // com.fgol.game.ObjHelicopter, com.fgol.game.GameObj
    public void loadState(DataInputStream inputStream) throws IOException {
        super.loadState(inputStream);
        this.fpFrontGunShotTimer = inputStream.readInt();
        this.fpMissileShotTimer = inputStream.readInt();
        this.fpAttackBurstTimer = inputStream.readInt();
        this.attackBurstOn = inputStream.readInt() != 0;
        this.fpStrobePhase = inputStream.readInt();
        this.sprLight.loadState(inputStream, GameScreen.effects.getGfxTable());
    }
}
