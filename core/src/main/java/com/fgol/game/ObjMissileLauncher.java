package com.fgol.game;

import com.fgol.lib.sys.FixedPoint;
import com.fgol.lib.sys.VecMath;
import com.fgol.platform.graphics.fgolGraphics;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class ObjMissileLauncher extends ObjObstacle {
    public static final int cfpAttackBurstOffTime = 131072;
    public static final int cfpAttackBurstOffTimeElite = 65536;
    public static final int cfpAttackBurstOnTime = 196608;
    public static final int cfpAttackBurstOnTimeElite = 131072;
    public static final int cfpFireRate = 65536;
    public static final int cfpFireTime = 65536;
    public static final int cfpFireTimeElite = 32768;
    public static final int cfpGunLength = 327680;
    public static final int cfpGunTurnRot = 14680064;
    public static final int cfpNewlySpawnedDontShootTime = 32768;
    public boolean attackBurstOn;
    public boolean destroyed;
    public int fpBurstTimer;
    public int fpGunDesiredLocalRot;
    public int fpGunLocalRot;
    public int fpGunRot;
    public int fpShotTimer;
    public boolean initializing;
    public boolean isElite;
    public boolean isSpecial;
    public boolean turretDesiredDirRight;
    public boolean turretFacingRight;
    public boolean turretTurning;
    public static final int cfpTurretTurnAnimScaleRate = FixedPoint.stringToFP("2.5");
    public static final int cfpGunRotSpeed = FixedPoint.stringToFP("96");
    public static final int cfpLocalRotMin = FixedPoint.stringToFP("-32");
    public static final int cfpLocalRotMax = FixedPoint.stringToFP("0");
    public static final int cfpMinShootDist = FixedPoint.stringToFP("10");
    public static final int[] cfpGunPivot = {0, -57344};
    public int[] fpGunCentre = new int[2];
    public int[] fpGunMuzzle = new int[2];
    public int[] fpGunDir = new int[2];
    public int[] fpAimTargetPos = new int[2];
    public AnimSprite sprTurret = new AnimSprite();
    public AnimSprite sprGun = new AnimSprite();

    @Override // com.fgol.game.ObjObstacle, com.fgol.game.GameObj
    public void reset() {
        super.reset();
        this.turretTurning = false;
        this.fpGunLocalRot = 0;
        int[] iArr = this.fpGunCentre;
        this.fpGunCentre[1] = 0;
        iArr[0] = 0;
        this.fpGunRot = 0;
        this.destroyed = false;
    }

    @Override // com.fgol.game.ObjObstacle, com.fgol.game.GameObj
    public void removeRefs(boolean recycle) {
        super.removeRefs(recycle);
        if (!recycle) {
            this.sprTurret = null;
            this.sprGun = null;
        }
    }

    @Override // com.fgol.game.ObjObstacle, com.fgol.game.GameObj
    public void initNewObj() {
        this.initializing = true;
        super.initNewObj();
        this.isSpecial = this.subType == 38;
        this.isElite = this.isSpecial || this.subType == 32;
        playTurretAnim(12, true, false, false);
        playGunAnim(14, true, false, false);
        int i = this.fpPos[0];
        GameLogic gameLogic = game;
        this.turretFacingRight = i < GameLogic.player.fpPos[0];
        this.turretDesiredDirRight = this.turretFacingRight;
        refreshGunTransform();
        setAIState(this.spawner.isDisabled ? 2 : 8);
        this.initializing = false;
    }

    private void updateTurning() {
        int dt = GameApp.fp_deltatime;
        if (this.turretTurning) {
            if (checkTurretAnimFinished()) {
                if (this.turretFacingRight != this.turretDesiredDirRight) {
                    this.turretFacingRight = this.turretDesiredDirRight;
                    playTurretAnim(13, false, false, true);
                    this.sprTurret.frame--;
                } else {
                    playTurretAnim(12, true, false, false);
                    this.turretTurning = false;
                }
            }
        } else if (this.turretFacingRight != this.turretDesiredDirRight) {
            if (this.fpGunLocalRot != 14680064) {
                this.fpGunLocalRot = GameLogic.moveAngle(this.fpGunLocalRot, 14680064, (int) ((((long) cfpGunRotSpeed) * ((long) dt)) >> 16));
            } else {
                playTurretAnim(13, false, false, false);
                this.turretTurning = true;
                if (this.onScreen) {
                }
            }
        }
        if (!this.turretTurning && this.turretFacingRight == this.turretDesiredDirRight && this.fpGunDesiredLocalRot != this.fpGunLocalRot) {
            this.fpGunLocalRot = GameLogic.moveAngle(this.fpGunLocalRot, this.fpGunDesiredLocalRot, (int) ((((long) cfpGunRotSpeed) * ((long) dt)) >> 16));
        }
        refreshGunTransform();
    }

    @Override // com.fgol.game.GameObj
    protected void aiUpdateStateIdle() {
        if (this.destroyed) {
            setAIState(6);
        } else {
            updateTurning();
        }
    }

    @Override // com.fgol.game.GameObj
    protected void aiGotoStateAttack() {
        this.fpShotTimer = 0;
        this.fpBurstTimer = 0;
        this.attackBurstOn = true;
    }

    @Override // com.fgol.game.GameObj
    protected void aiUpdateStateAttack() {
        if (this.destroyed) {
            setAIState(6);
            return;
        }
        int[] iArr = this.fpAimTargetPos;
        GameLogic gameLogic = game;
        iArr[0] = GameLogic.player.fpPos[0];
        int[] iArr2 = this.fpAimTargetPos;
        GameLogic gameLogic2 = game;
        iArr2[1] = GameLogic.player.fpPos[1];
        if (!this.turretTurning) {
            this.turretDesiredDirRight = this.fpPos[0] < this.fpAimTargetPos[0];
        }
        updateTurning();
        updateAiming();
        updateShooting();
        if (this.isSpecial && this.onScreen) {
            GameLogic gameLogic3 = game;
            GameLogic.player.notifyNearSpecialSAM();
        }
    }

    private void updateAiming() {
        int r;
        int i;
        int r2 = getAngleToTarget();
        if (this.turretFacingRight) {
            r = r2 - this.fpRot;
        } else {
            r = -((r2 - this.fpRot) - 8388608);
        }
        this.fpGunDesiredLocalRot = ((r + 8388608) & 16777215) - 8388608;
        if (this.fpGunDesiredLocalRot < cfpLocalRotMin) {
            i = cfpLocalRotMin;
        } else {
            i = this.fpGunDesiredLocalRot > cfpLocalRotMax ? cfpLocalRotMax : this.fpGunDesiredLocalRot;
        }
        this.fpGunDesiredLocalRot = i;
    }

    /* MERGED from vineflower: bytecode fingerprint matches (tools/merge_methods.py) */
   private void updateShooting() {
      byte var3 = 0;
      int var4 = GameApp.fp_deltatime;
      this.fpBurstTimer += var4;
      int var1;
      if (this.isElite) {
         var1 = 131072;
      } else {
         var1 = 196608;
      }

      int var2;
      if (this.isElite) {
         var2 = 65536;
      } else {
         var2 = 131072;
      }

      if (this.attackBurstOn && this.fpBurstTimer > var1 || !this.attackBurstOn && this.fpBurstTimer > var2) {
         boolean var5;
         if (!this.attackBurstOn) {
            var5 = true;
         } else {
            var5 = false;
         }

         this.attackBurstOn = var5;
         this.fpBurstTimer = 0;
      }

      var1 = var3;
      if (this.fpShotTimer - var4 > 0) {
         var1 = this.fpShotTimer - var4;
      }

      this.fpShotTimer = var1;
      if (this.attackBurstOn && !this.turretTurning && this.onScreen && this.fpAIStateTime >= 32768 && this.fpShotTimer == 0) {
         this.checkFireMissile();
      }
   }

    public boolean canFireMissile() {
        if (!isPointInsideRangeOfPoint(this.fpAimTargetPos, this.fpGunMuzzle, cfpMinShootDist)) {
            CollRequest req = tempReq;
            req.set(1792, -1, this.uid);
            tempPos[0] = this.fpGunMuzzle[0] + ((int) ((((long) this.fpGunDir[0]) * ((long) cfpMinShootDist)) >> 16));
            tempPos[1] = this.fpGunMuzzle[1] + ((int) ((((long) this.fpGunDir[1]) * ((long) cfpMinShootDist)) >> 16));
            if (!world.testRay(req, this.fpGunMuzzle, tempPos)) {
                return true;
            }
        }
        return false;
    }

    private void checkFireMissile() {
        if (canFireMissile()) {
            int r = GameLogic.randRange(-2097152, 0) & 16777215;
            tempPos2[0] = ((int) ((((long) this.fpGunDir[0]) * ((long) FixedPoint.sinLut(r + 4194304))) >> 16)) - ((int) ((((long) this.fpGunDir[1]) * ((long) FixedPoint.sinLut(r))) >> 16));
            tempPos2[1] = ((int) ((((long) this.fpGunDir[0]) * ((long) FixedPoint.sinLut(r))) >> 16)) + ((int) ((((long) this.fpGunDir[1]) * ((long) FixedPoint.sinLut(r + 4194304))) >> 16));
            int rocketType = this.isSpecial ? 5 : 3;
            ObjRocket.spawn(rocketType, this.fpGunMuzzle, tempPos2, this.uid);
            this.fpShotTimer = this.isElite ? 32768 : 65536;
        }
    }

    @Override // com.fgol.game.ObjObstacle, com.fgol.game.GameObj
    protected void onDamageStateChanged(boolean finished) {
        this.destroyed = true;
        super.onDamageStateChanged(finished);
    }

    public void playTurretAnim(int id, boolean loop, boolean pingPong, boolean reverse) {
        int idx = AnimData.findAnim(this.animSet, id);
        this.sprTurret.startAnim(AnimData.animSets[this.animSet][idx], idx, loop, pingPong, reverse, 65536);
    }

    public void playGunAnim(int id, boolean loop, boolean pingPong, boolean reverse) {
        int idx = AnimData.findAnim(this.animSet, id);
        this.sprGun.startAnim(AnimData.animSets[this.animSet][idx], idx, loop, pingPong, reverse, 65536);
    }

    public boolean checkTurretAnimFinished() {
        return (this.sprTurret == null || (this.sprTurret.playFlags & 16) == 0) ? false : true;
    }

    @Override // com.fgol.game.GameObj
    protected void updateAnimation() {
        if (!this.hidden) {
            int dt = GameApp.fp_deltatime;
            this.animSprite.animate(dt);
            this.sprTurret.animate((int) ((((long) dt) * ((long) cfpTurretTurnAnimScaleRate)) >> 16));
            this.sprGun.animate(dt);
        }
    }

    public void refreshGunTransform() {
        if (this.turretFacingRight) {
            this.fpGunRot = this.fpRot + this.fpGunLocalRot;
        } else {
            this.fpGunRot = (this.fpRot + 8388608) - this.fpGunLocalRot;
        }
        this.fpGunRot &= 16777215;
        transformPointOnTurret(this.fpGunCentre, cfpGunPivot[0], cfpGunPivot[1]);
        int fpSin = FixedPoint.sinLut(this.fpGunRot);
        int fpCos = FixedPoint.sinLut(this.fpGunRot + 4194304);
        this.fpGunDir[0] = fpCos;
        this.fpGunDir[1] = fpSin;
        this.fpGunMuzzle[0] = this.fpGunCentre[0] + ((int) ((((long) this.fpGunDir[0]) * 327680) >> 16));
        this.fpGunMuzzle[1] = this.fpGunCentre[1] + ((int) ((((long) this.fpGunDir[1]) * 327680) >> 16));
        if (!this.turretFacingRight) {
            this.fpGunRot = (this.fpGunRot + 8388608) & 16777215;
        }
    }

    /* MERGED from vineflower: bytecode fingerprint matches (tools/merge_methods.py) */
   @Override
   public void paint(fgolGraphics var1) {
      TiledLevel.worldToScreenPos(tempPos, this.fpPos);
      int var2 = 0;
      if (this.isSpecial) {
         var2 = -16776961;
      } else if (this.isElite) {
         var2 = -4194304;
      }

      AnimSprite var6 = this.animSprite;
      boolean var5;
      if (!this.facingRight) {
         var5 = true;
      } else {
         var5 = false;
      }

      var6.flipped = var5;
      this.animSprite.fpRot = this.fpRot;
      this.animSprite.fpScale = (int)((long)this.fpScale * TiledLevel.fpCameraZoomScale >> 16);
      var6 = this.animSprite;
      int var4 = this.tintColor;
      int var3;
      if (this.fpFadeAlpha >= 65536) {
         var3 = -16777216;
      } else {
         var3 = this.fpFadeAlpha * 255 >> 16 << 24;
      }

      var6.tintColor = var3 | var4;
      this.animSprite.blendMode = 0;
      this.animSprite.paint(var1, tempPos[0], tempPos[1]);
      if (var2 != 0) {
         drawTintedOverlay(var1, this.animSprite, tempPos, var2);
      }

      if (!this.destroyed) {
         var6 = this.sprTurret;
         if (!this.turretFacingRight) {
            var5 = true;
         } else {
            var5 = false;
         }

         var6.flipped = var5;
         this.sprTurret.fpRot = this.animSprite.fpRot;
         this.sprTurret.fpScale = this.animSprite.fpScale;
         this.sprTurret.tintColor = this.animSprite.tintColor;
         this.sprTurret.blendMode = this.animSprite.blendMode;
         this.sprTurret.paint(var1, tempPos[0], tempPos[1]);
         if (var2 != 0) {
            drawTintedOverlay(var1, this.sprTurret, tempPos, var2);
         }
      }

      if (!this.turretTurning && !this.destroyed) {
         var6 = this.sprGun;
         if (!this.turretFacingRight) {
            var5 = true;
         } else {
            var5 = false;
         }

         var6.flipped = var5;
         this.sprGun.fpRot = this.fpGunRot;
         this.sprGun.fpScale = this.animSprite.fpScale;
         this.sprGun.tintColor = this.animSprite.tintColor;
         this.sprGun.blendMode = this.animSprite.blendMode;
         TiledLevel.worldToScreenPos(tempPos2, this.fpGunCentre);
         this.sprGun.paint(var1, tempPos2[0], tempPos2[1]);
         if (var2 != 0) {
            drawTintedOverlay(var1, this.sprGun, tempPos2, var2);
         }
      }

      this.checkAndPaintKillCursor(var1);
   }

    public void transformPointOnTurret(int[] out, int x, int y) {
        int fpSin = FixedPoint.sinLut(this.fpRot);
        int fpCos = FixedPoint.sinLut(this.fpRot + 4194304);
        int px = this.turretFacingRight ? x : -x;
        int rx = ((int) ((((long) px) * ((long) fpCos)) >> 16)) - ((int) ((((long) y) * ((long) fpSin)) >> 16));
        int ry = ((int) ((((long) px) * ((long) fpSin)) >> 16)) + ((int) ((((long) y) * ((long) fpCos)) >> 16));
        out[0] = this.fpPos[0] + rx;
        out[1] = this.fpPos[1] + ry;
    }

    public int getAngleToTarget() {
        tempPos[0] = this.fpAimTargetPos[0] - this.fpGunCentre[0];
        tempPos[1] = this.fpAimTargetPos[1] - this.fpGunCentre[1];
        VecMath.norm2d(tempPos, tempPos);
        int r = FixedPoint.asinLut(tempPos[1]);
        if (tempPos[0] < 0) {
            r = 8388608 - r;
        }
        return 16777215 & r;
    }

    @Override // com.fgol.game.GameObj
    public void getSpriteExtents(int[] out) {
        super.getSpriteExtents(out);
        if (!this.initializing && !this.destroyed) {
            addSpriteExtents(out, this.sprTurret, this.fpPos, this.fpRot, this.fpScale);
            addSpriteExtents(out, this.sprGun, this.fpGunCentre, this.fpGunRot, this.fpScale);
        }
    }

    @Override // com.fgol.game.ObjObstacle
    protected void updateFX() {
        if (this.currentDamageState >= 0 && readyToSpawnParticle(cfpDefaultSmokeSpawnTime)) {
            getBasePos(tempPos);
            GameScreen.effects.create(14, 1, tempPos, 65536);
        }
    }

    public void disable() {
        if (this.aiState == 8) {
            setAIState(2);
        }
    }

    public boolean isDisabled() {
        return this.aiState == 2;
    }

    /* MERGED from vineflower: bytecode fingerprint matches (tools/merge_methods.py) */
   @Override
   public void saveState(DataOutputStream var1) throws IOException {
      byte var3 = 1;
      super.saveState(var1);
      this.sprTurret.saveState(var1);
      this.sprGun.saveState(var1);
      byte var2;
      if (this.turretFacingRight) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      if (this.turretTurning) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      if (this.turretDesiredDirRight) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      var1.writeInt(this.fpGunLocalRot);
      GameApp.outputStreamWriteIntArray(var1, this.fpGunCentre);
      GameApp.outputStreamWriteIntArray(var1, this.fpGunMuzzle);
      GameApp.outputStreamWriteIntArray(var1, this.fpGunDir);
      var1.writeInt(this.fpGunRot);
      var1.writeInt(this.fpGunDesiredLocalRot);
      if (this.destroyed) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      GameApp.outputStreamWriteIntArray(var1, this.fpAimTargetPos);
      var1.writeInt(this.fpShotTimer);
      var1.writeInt(this.fpBurstTimer);
      if (this.attackBurstOn) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      if (this.isElite) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      if (this.isSpecial) {
         var2 = var3;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
   }

    @Override // com.fgol.game.ObjObstacle, com.fgol.game.GameObj
    public void loadState(DataInputStream inputStream) throws IOException {
        super.loadState(inputStream);
        this.sprTurret.loadState(inputStream, AnimData.animSets[this.animSet]);
        this.sprGun.loadState(inputStream, AnimData.animSets[this.animSet]);
        this.turretFacingRight = inputStream.readInt() != 0;
        this.turretTurning = inputStream.readInt() != 0;
        this.turretDesiredDirRight = inputStream.readInt() != 0;
        this.fpGunLocalRot = inputStream.readInt();
        GameApp.inputStreamReadIntArray(inputStream, this.fpGunCentre);
        GameApp.inputStreamReadIntArray(inputStream, this.fpGunMuzzle);
        GameApp.inputStreamReadIntArray(inputStream, this.fpGunDir);
        this.fpGunRot = inputStream.readInt();
        this.fpGunDesiredLocalRot = inputStream.readInt();
        this.destroyed = inputStream.readInt() != 0;
        GameApp.inputStreamReadIntArray(inputStream, this.fpAimTargetPos);
        this.fpShotTimer = inputStream.readInt();
        this.fpBurstTimer = inputStream.readInt();
        this.attackBurstOn = inputStream.readInt() != 0;
        this.isElite = inputStream.readInt() != 0;
        this.isSpecial = inputStream.readInt() != 0;
    }
}
