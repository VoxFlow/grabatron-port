package com.fgol.game;

import com.fgol.lib.sys.FixedPoint;
import com.fgol.lib.sys.VecMath;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public abstract class ObjHelicopter extends GameObj {
    public static final int cNumHitPoints = 10;
    public static final int cRandomPowerUpDropPerc = 10;
    public static final int cfpCameraInfluenceRange = 4587520;
    public static final int cfpCrashSmokeSpawnRate = 1048576;
    public static final int cfpCrashSmokeSpawnTime = 4096;
    public static final int cfpDamageRateObj = 655360000;
    public static final int cfpDamageRatePlayer = 6553600;
    public static final int cfpDamageSmokeSpawnRate = 655360;
    public static final int cfpDamageSmokeSpawnTime = 6553;
    public static final int cfpDeathTime = 196608;
    public static final int cfpDefaultHelicopterMass = 327680;
    public static final int cfpGroundAvoidMargin = 1048576;
    public static final int cfpIdleAnimSpeedScale = 262144;
    public static final int cfpInertiaBlend = 524288;
    public static final int cfpMaxTiltRot = 1048576;
    public boolean changingTargetSide;
    public boolean desiredDirRight;
    public boolean dying;
    public boolean forceExplode;
    public int[] fpAIDesiredPos = new int[2];
    public int[] fpBladeLeft = new int[2];
    public int[] fpBladeRight = new int[2];
    public int fpCrashParticleSpawnTimer;
    public int fpDamageParticleSpawnTimer;
    public int fpGroundHeight;
    public int fpHangBackDistance;
    public int fpHealthForKilling;
    public int fpMaxSpeed;
    public int fpMaxYPosToAvoidGround;
    public int fpPatrolMaxX;
    public int fpPatrolMinX;
    public int fpSpawnX;
    public int fpWanderPhase;
    public int overlayTint;
    public int pointsForKilling;
    public boolean tryToFaceTarget;
    public boolean tryToShoot;
    public boolean turning;
    public boolean wantToBeOnTargetRightSide;

    public ObjHelicopter() {
        this.collBody = new CollBody();
    }

    @Override // com.fgol.game.GameObj
    public void reset() {
        super.reset();
        this.desiredDirRight = false;
        this.turning = false;
        this.tryToFaceTarget = false;
        this.tryToShoot = false;
        this.wantToBeOnTargetRightSide = true;
        this.changingTargetSide = false;
        this.dying = false;
        this.forceExplode = false;
        this.fpDamageParticleSpawnTimer = 0;
    }

    protected void initHelicopterCommon(int initAnimSet, int fpInitScale, int fpInitSpeed, int fpInitHangBackDistance, int fpInitPatrolRangeX, int initPointsForKilling, int fpInitHealthForKilling, int initOverlayTint) {
        this.fpScale = fpInitScale;
        int[] iArr = this.fpPos;
        GameLogic gameLogic = game;
        iArr[1] = GameLogic.player.fpPos[1];
        this.fpSpawnX = this.fpPos[0];
        this.fpPatrolMinX = this.fpSpawnX - fpInitPatrolRangeX;
        this.fpPatrolMaxX = this.fpSpawnX + fpInitPatrolRangeX;
        this.fpMaxSpeed = fpInitSpeed;
        this.fpHangBackDistance = fpInitHangBackDistance;
        this.objType = 8;
        this.animSet = initAnimSet;
        this.fpMass = 327680;
        this.material = 2;
        this.collideType = 3;
        this.numHitsToDestroy = 10;
        this.numHitsToChangeState = 10;
        this.pointsForKilling = initPointsForKilling;
        this.fpHealthForKilling = fpInitHealthForKilling;
        this.collBody.initInstance(getCollData(), this);
        this.canRest = false;
        setAnimState(1);
        initExtents(false);
        world.insertObjToCollWorld(this);
        refreshGroundHeight(true);
        if (this.fpPos[1] > this.fpMaxYPosToAvoidGround) {
            this.fpPos[1] = this.fpMaxYPosToAvoidGround;
            refreshCollision();
        }
        this.overlayTint = initOverlayTint;
        setAIState(3);
    }

    @Override // com.fgol.game.GameObj
    protected void updateAnimation() {
        if (!this.hidden) {
            int dt = GameApp.fp_deltatime;
            if (this.animState == 1 && !this.turning) {
                dt = (int) ((((long) dt) * 262144) >> 16);
            }
            this.animSprite.animate(dt);
        }
    }

    protected void updateBasicMovement() {
        int r;
        int r2;
        int dt = GameApp.fp_deltatime;
        int fpDesiredSpeed = this.fpMaxSpeed;
        int damageFraction = (131072 - getDamageFraction()) >> 1;
        int fpDesiredSpeed2 = (int) ((((long) fpDesiredSpeed) * ((long) damageFraction)) >> 16);
        tempPos[0] = this.fpAIDesiredPos[0] - this.fpPos[0];
        tempPos[1] = this.fpAIDesiredPos[1] - this.fpPos[1];
        int dist = VecMath.norm2d(tempPos, tempPos);
        if (dist < 524288) {
            int scale = (int) ((((long) dist) << 16) / ((long) 524288));
            fpDesiredSpeed2 = (int) ((((long) fpDesiredSpeed2) * ((long) scale)) >> 16);
        }
        int fpDesiredVelX = (int) ((((long) tempPos[0]) * ((long) fpDesiredSpeed2)) >> 16);
        int fpDesiredVelY = (int) ((((long) tempPos[1]) * ((long) fpDesiredSpeed2)) >> 16);
        int fpAccel = (int) ((((long) fpDesiredSpeed2) * ((long) 524288)) >> 16);
        int fpVelAdd = (int) ((((long) fpAccel) * ((long) dt)) >> 16);
        this.fpVel[0] = GameLogic.moveValueWithDamping(this.fpVel[0], fpDesiredVelX, fpVelAdd, 524288, 8192);
        this.fpVel[1] = GameLogic.moveValueWithDamping(this.fpVel[1], fpDesiredVelY, fpVelAdd, 524288, 8192);
        if (this.tryToFaceTarget) {
            int i = this.fpPos[0];
            GameLogic gameLogic = game;
            this.desiredDirRight = i < GameLogic.player.fpPos[0];
        } else {
            this.desiredDirRight = fpDesiredVelX >= 0;
        }
        updateTurning();
        int fpMaxTiltVel = fpDesiredSpeed2;
        if (this.fpVel[0] < (-fpMaxTiltVel)) {
            r = -fpMaxTiltVel;
        } else {
            r = this.fpVel[0] > fpMaxTiltVel ? fpMaxTiltVel : this.fpVel[0];
        }
        if (fpMaxTiltVel > -16 && fpMaxTiltVel < 16) {
            r2 = 0;
        } else {
            r2 = ((int) ((((long) ((int) ((((long) r) << 16) / ((long) fpMaxTiltVel)))) * 1048576) >> 16)) & 16777215;
        }
        int fpRotStep = (int) ((4194304 * ((long) dt)) >> 16);
        this.fpRot = GameLogic.moveAngleWithDamping(this.fpRot, r2, fpRotStep, 524288, 8192);
        this.fpRotSpeed = 0;
    }

    protected void updateTurning() {
        if (this.turning) {
            if (checkAnimFinished()) {
                if (this.facingRight != this.desiredDirRight) {
                    this.facingRight = this.desiredDirRight;
                    playAnim(11, false, false, true);
                    this.animSprite.frame--;
                    return;
                }
                playAnim(1, true, false, false);
                this.turning = false;
                return;
            }
            return;
        }
        if (this.facingRight != this.desiredDirRight) {
            playAnim(11, false, false, false);
            this.turning = true;
        }
    }

    protected void refreshGroundHeight(boolean init) {
        this.fpGroundHeight = getHeightAboveGround(true, false, false);
        int x0 = this.collBody.primRough.pmin[0];
        int x1 = this.fpPos[0];
        int x2 = this.collBody.primRough.pmax[0];
        int typeFlags = init ? -1 : 8;
        tempPos[0] = x0;
        tempPos[1] = 0;
        int h0 = world.getGroundHeight(tempPos, 1797, typeFlags, this.uid);
        tempPos[0] = x1;
        tempPos[1] = 0;
        int h1 = world.getGroundHeight(tempPos, 1797, typeFlags, this.uid);
        tempPos[0] = x2;
        tempPos[1] = 0;
        int h2 = world.getGroundHeight(tempPos, 1797, typeFlags, this.uid);
        int h = h0 < h1 ? h0 : h1;
        if (h >= h2) {
            h = h2;
        }
        tempPos[0] = x0;
        tempPos[1] = h;
        tempPos2[0] = x2;
        tempPos2[1] = h;
        this.fpGroundHeight = h;
        this.fpMaxYPosToAvoidGround = this.fpPos[1] + ((h - this.collBody.primRough.pmax[1]) - 1048576);
    }

    @Override // com.fgol.game.GameObj
    protected void aiGotoStateWander() {
        this.fpWanderPhase = GameLogic.randAngle();
    }

    @Override // com.fgol.game.GameObj
    protected void aiUpdateStateWander() {
        int dt = GameApp.fp_deltatime;
        GameLogic gameLogic = game;
        int[] fpTargetPos = GameLogic.player.fpPos;
        int fpSin = FixedPoint.sinLut(this.fpWanderPhase);
        int fpCos = FixedPoint.sinLut(this.fpWanderPhase + 4194304);
        this.fpWanderPhase += (int) ((4194304 * ((long) dt)) >> 16);
        this.fpWanderPhase &= 16777215;
        int dx = (int) ((((long) fpSin) * 655360) >> 16);
        int dy = (int) ((((long) fpCos) * 327680) >> 16);
        if (dy < 0) {
            dy = -dy;
        }
        this.fpAIDesiredPos[0] = this.fpSpawnX + dx;
        this.fpAIDesiredPos[1] = fpTargetPos[1] + (-dy);
        this.fpAIDesiredPos[1] = this.fpAIDesiredPos[1] < this.fpMaxYPosToAvoidGround ? this.fpAIDesiredPos[1] : this.fpMaxYPosToAvoidGround;
        this.tryToFaceTarget = false;
        this.tryToShoot = false;
        updateBasicMovement();
        checkStartAttacking();
    }

    @Override // com.fgol.game.GameObj
    protected void aiGotoStateAttack() {
        int i = this.fpPos[0];
        GameLogic gameLogic = game;
        this.wantToBeOnTargetRightSide = i > GameLogic.player.fpPos[0];
        this.changingTargetSide = false;
    }

    @Override // com.fgol.game.GameObj
    protected void aiUpdateStateAttack() {
        int i;
        int i2 = GameApp.fp_deltatime;
        GameLogic gameLogic = game;
        int[] fpTargetPos = GameLogic.player.fpPos;
        if (this.forceExplode) {
            setAIState(6);
            return;
        }
        if (this.wantToBeOnTargetRightSide) {
            this.fpAIDesiredPos[0] = fpTargetPos[0] + this.fpHangBackDistance;
            if (this.fpPos[0] < fpTargetPos[0]) {
                this.wantToBeOnTargetRightSide = false;
            }
        } else {
            this.fpAIDesiredPos[0] = fpTargetPos[0] - this.fpHangBackDistance;
            if (this.fpPos[0] > fpTargetPos[0]) {
                this.wantToBeOnTargetRightSide = true;
            }
        }
        int[] iArr = this.fpAIDesiredPos;
        if (this.fpAIDesiredPos[0] < this.fpPatrolMinX) {
            i = this.fpPatrolMinX;
        } else {
            i = this.fpAIDesiredPos[0] > this.fpPatrolMaxX ? this.fpPatrolMaxX : this.fpAIDesiredPos[0];
        }
        iArr[0] = i;
        int dx = this.fpPos[0] - fpTargetPos[0];
        if (dx < 0) {
            dx = -dx;
        }
        int i3 = this.fpHangBackDistance;
        if (dx >= this.fpHangBackDistance) {
            dx = this.fpHangBackDistance;
        }
        int dy = (i3 - dx) >> 1;
        if (this.fpPos[1] < fpTargetPos[1]) {
            this.fpAIDesiredPos[1] = fpTargetPos[1] - dy;
        } else {
            this.fpAIDesiredPos[1] = fpTargetPos[1] + dy;
            if (this.fpAIDesiredPos[1] > this.fpMaxYPosToAvoidGround) {
                this.fpAIDesiredPos[1] = fpTargetPos[1] - dy;
            }
        }
        this.fpAIDesiredPos[1] = this.fpAIDesiredPos[1] < this.fpMaxYPosToAvoidGround ? this.fpAIDesiredPos[1] : this.fpMaxYPosToAvoidGround;
        this.tryToFaceTarget = true;
        this.tryToShoot = true;
        updateBasicMovement();
        updateShooting();
        checkStopAttacking();
    }

    @Override // com.fgol.game.GameObj
    protected void aiGotoStateDead() {
        this.fpCrashParticleSpawnTimer = 0;
    }

    /* MERGED from vineflower: bytecode fingerprint matches (tools/merge_methods.py) */
   @Override
   protected void aiUpdateStateDead() {
      boolean var2 = false;
      int var1 = GameApp.fp_deltatime;
      int[] var3 = this.fpVel;
      var3[1] += (int)(3276800L * var1 >> 16);
      this.fpVel[0] = GameLogic.moveValueWithDamping(this.fpVel[0], 0, (int)(1310720L * var1 >> 16), 327680, 8192);
      if (!this.turning) {
         if (!this.facingRight) {
            var2 = true;
         }

         this.desiredDirRight = var2;
      }

      this.updateTurning();
      this.fpCrashParticleSpawnTimer -= var1;
      if (this.fpCrashParticleSpawnTimer < 0) {
         GameScreen.effects.create(8, 1, this.fpPos, 131072);
         this.fpCrashParticleSpawnTimer = 4096;
      }

      if (this.fpAIStateTime >= 196608 || this.forceExplode) {
         this.explode();
      }
   }

    protected void updateShooting() {
    }

    protected void checkStartAttacking() {
    }

    protected void checkStopAttacking() {
    }

    protected void getBladePos() {
        this.fpBladeLeft[0] = this.fpPos[0];
        this.fpBladeLeft[1] = this.fpPos[1];
        this.fpBladeRight[0] = this.fpPos[0];
        this.fpBladeRight[1] = this.fpPos[1];
    }

    @Override // com.fgol.game.GameObj
    public void process() {
        if (game.gameState != 3 && game.gameSubState != 1) {
            GameSoundManager.sfxPlayObject(this, 74);
        }
        checkBladeCollision();
        updateCamera();
        updateDamageFX();
        super.process();
    }

    @Override // com.fgol.game.GameObj
    protected void updateMovement() {
        super.updateMovement();
        getBladePos();
        refreshGroundHeight(false);
    }

    protected void updateCamera() {
        int[] iArr = this.fpPos;
        GameLogic gameLogic = game;
        if (isPointInsideRangeOfPoint(iArr, GameLogic.player.fpPos, 4587520)) {
            GameLogic.helicopterPosition[0] = this.fpPos[0];
            GameLogic.helicopterPosition[1] = this.fpPos[1];
            GameLogic.updateCameraForHelicopter = true;
        }
    }

    protected void checkBladeCollision() {
        int dt = GameApp.fp_deltatime;
        tempPos[0] = this.fpBladeLeft[0] < this.fpBladeRight[0] ? this.fpBladeLeft[0] : this.fpBladeRight[0];
        tempPos[1] = this.fpBladeLeft[1] < this.fpBladeRight[1] ? this.fpBladeLeft[1] : this.fpBladeRight[1];
        tempPos2[0] = this.fpBladeLeft[0] > this.fpBladeRight[0] ? this.fpBladeLeft[0] : this.fpBladeRight[0];
        tempPos2[1] = this.fpBladeLeft[1] > this.fpBladeRight[1] ? this.fpBladeLeft[1] : this.fpBladeRight[1];
        int numFound = world.gatherObjectsInAABB(foundObjList, tempPos, tempPos2, this.collideTypeFlags);
        for (int i = 0; i < numFound; i++) {
            GameObj obj = foundObjList[i];
            if (obj != this && (this.collideTypeFlags & (1 << obj.objType)) != 0 && (obj.collideTypeFlags & (1 << this.objType)) != 0 && obj.collBody != null) {
                CollRequest req = tempReq;
                req.set(67073, -1, this.uid);
                if (obj.collBody.collTestRay(req, this.fpBladeLeft, this.fpBladeRight)) {
                    boolean isPlayer = obj.objClass == 0;
                    int damage = isPlayer ? 6553600 : 655360000;
                    obj.inflictPointDamage((int) ((((long) damage) * ((long) dt)) >> 16), false, true, false, req.fpHitPos);
                    if (isPlayer) {
                        tempPos[0] = this.fpPos[0] - obj.fpPos[0];
                        tempPos[1] = this.fpPos[1] - obj.fpPos[1];
                        VecMath.norm2d(tempPos, tempPos);
                        int force = dt * 25000;
                        tempPos[0] = (int) ((((long) tempPos[0]) * ((long) force)) >> 16);
                        tempPos[1] = (int) ((((long) tempPos[1]) * ((long) force)) >> 16);
                        if (!this.dying) {
                            applyForce(tempPos, this.fpPos);
                        }
                        tempPos[0] = -tempPos[0];
                        tempPos[1] = -tempPos[1];
                        obj.applyForce(tempPos, obj.fpPos);
                    } else if (!this.dying) {
                        int damage2 = obj.objType == 2 ? 16777216 : 67108864;
                        inflictPointDamage(damage2, false, false, false, req.fpHitPos);
                    }
                }
            }
        }
        GameLogic gameLogic = game;
        ObjPlayer player = GameLogic.player;
        if (player.grabbedObj == null) {
            if (player.chainState == 2 || player.chainState == 1) {
                CollBody cbClaw = player.collBodyClaw;
                CollPrimitive pr = cbClaw.primRough;
                if (pr.pmin[0] <= tempPos2[0] && pr.pmax[0] >= tempPos[0] && pr.pmin[1] <= tempPos2[1] && pr.pmax[1] >= tempPos[1]) {
                    CollRequest req2 = tempReq;
                    req2.set(67073, -1, this.uid);
                    if (cbClaw.collTestRay(req2, this.fpBladeLeft, this.fpBladeRight)) {
                        player.inflictPointDamage((int) ((6553600 * ((long) dt)) >> 16), false, true, false, req2.fpHitPos);
                        player.forceRetract = true;
                    }
                }
            }
        }
    }

    @Override // com.fgol.game.GameObj
    public void inflictCollDamage(int damage) {
        if (this.instantDestructionHit) {
            this.forceExplode = true;
        }
    }

    @Override // com.fgol.game.GameObj
    public void inflictPointDamage(int damage, boolean bulletHit, boolean heliBladeHit, boolean explosionHit, int[] fpHitPos) {
        if (this.instantDestructionHit) {
            this.forceExplode = true;
        }
        super.inflictPointDamage(damage, bulletHit, heliBladeHit, explosionHit, fpHitPos);
    }

    @Override // com.fgol.game.GameObj
    public boolean shouldSaveDamage() {
        return true;
    }

    @Override // com.fgol.game.GameObj
    public void preDamage(int newNumDamageHits) {
        this.numDamageHits = newNumDamageHits;
        if (this.numDamageHits >= this.numHitsToDestroy) {
            startDying();
        }
    }

    @Override // com.fgol.game.GameObj
    public void triggerNextDamageState(boolean straightToLastState, boolean onlyFX, boolean bulletHit, boolean explosionHit, int[] fpDamagePos) {
        if (onlyFX && bulletHit) {
            doBulletRicochetFX(fpDamagePos);
        } else if (!this.dying && !onlyFX) {
            startDying();
        }
    }

    protected void doBulletRicochetFX(int[] fpHitPos) {
        int sfx = GameLogic.randRange(60, 61);
        GameSoundManager.sfxPlayObject(this, sfx);
        int fx = 23;
        if (GameLogic.randRange(0, 3) == 0) {
            fx = 22;
        }
        GameScreen.effects.create(fx, 4, fpHitPos, 65536);
    }

    protected void startDying() {
        this.dying = true;
        setAIState(6);
    }

    protected void explode() {
        GameScreen.effects.create(3, 4, this.fpPos, 262144);
        GameScreen.effects.create(2, 1, this.fpPos, 131072);
        ObjBlastRadius.spawn(0, this.fpPos, -1);
        GameSoundManager.sfxPlayObject(this, 1);
        GameSoundManager.sfxPlayObject(this, 17);
        int w = this.fpSpriteExtents[2] >> 1;
        int h = this.fpSpriteExtents[3] >> 1;
        int debrisType = getMainDebrisType();
        ObjDebris.spawn(debrisType, 4, this.fpPos, w, h, this.fpScale, -1, 0, this.overlayTint);
        ObjDebris.spawn(debrisType, 3, this.fpPos, w, h, this.fpScale, 6, 0, this.overlayTint);
        ObjDebris.spawn(debrisType, 1, this.fpPos, w, h, this.fpScale, 7, 0, this.overlayTint);
        ObjDebris.spawn(1, 4, this.fpPos, w, h, this.fpScale, -1);
        spawnBigDebrisParts();
        MissionManager.get().onAction(3, this, this.fpPos[0], this.fpPos[1]);
        GameLogic gameLogic = game;
        GameLogic.player.awardPointsAndSpawnEnergyBall(this.pointsForKilling, this.fpHealthForKilling, this.fpPos, true, true, true);
        checkSpawnRandomCrystal();
        if (GameLogic.randRange(0, 100) < 10) {
            ObjPowerUp.spawn(this.fpPos, 0, shipStats.fpShieldTime);
        }
        requestDelete();
    }

    protected void spawnBigDebrisParts() {
    }

    public int getMainDebrisType() {
        return 3;
    }

    @Override // com.fgol.game.GameObj
    public void notifyCollision(GameObj hitObj, CollContactPair pair) {
        if (this.dying) {
            if (hitObj == null || hitObj.objType == 3) {
                this.forceExplode = true;
            }
        }
    }

    protected void updateDamageFX() {
        if (this.numDamageHits != 0 && !this.dying) {
            int dt = GameApp.fp_deltatime;
            this.fpDamageParticleSpawnTimer -= dt;
            if (this.fpDamageParticleSpawnTimer < 0) {
                transformPointX(tempPos, GameLogic.randRange(-524288, 524288));
                int d = getDamageFraction();
                GameScreen.effects.create(11, 1, tempPos, 65536 + d);
                this.fpDamageParticleSpawnTimer = 6553;
            }
        }
    }

    public int getDamageFraction() {
        return (this.numDamageHits << 16) / this.numHitsToDestroy;
    }

    /* MERGED from vineflower: bytecode fingerprint matches (tools/merge_methods.py) */
   @Override
   public void saveState(DataOutputStream var1) throws IOException {
      byte var3 = 1;
      super.saveState(var1);
      GameApp.outputStreamWriteIntArray(var1, this.fpAIDesiredPos);
      var1.writeInt(this.fpSpawnX);
      var1.writeInt(this.fpPatrolMinX);
      var1.writeInt(this.fpPatrolMaxX);
      var1.writeInt(this.fpMaxSpeed);
      var1.writeInt(this.fpHangBackDistance);
      var1.writeInt(this.fpWanderPhase);
      byte var2;
      if (this.desiredDirRight) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      if (this.turning) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      if (this.tryToFaceTarget) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      if (this.tryToShoot) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      if (this.wantToBeOnTargetRightSide) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      if (this.changingTargetSide) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      if (this.dying) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      if (this.forceExplode) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      GameApp.outputStreamWriteIntArray(var1, this.fpBladeLeft);
      GameApp.outputStreamWriteIntArray(var1, this.fpBladeRight);
      var1.writeInt(this.fpCrashParticleSpawnTimer);
      var1.writeInt(this.fpDamageParticleSpawnTimer);
      var1.writeInt(this.pointsForKilling);
      var1.writeInt(this.fpHealthForKilling);
      var1.writeInt(this.fpGroundHeight);
      var1.writeInt(this.fpMaxYPosToAvoidGround);
      var1.writeInt(this.overlayTint);
      if (this.collBody != null) {
         var2 = var3;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
   }

    @Override // com.fgol.game.GameObj
    public void loadState(DataInputStream inputStream) throws IOException {
        super.loadState(inputStream);
        GameApp.inputStreamReadIntArray(inputStream, this.fpAIDesiredPos);
        this.fpSpawnX = inputStream.readInt();
        this.fpPatrolMinX = inputStream.readInt();
        this.fpPatrolMaxX = inputStream.readInt();
        this.fpMaxSpeed = inputStream.readInt();
        this.fpHangBackDistance = inputStream.readInt();
        this.fpWanderPhase = inputStream.readInt();
        this.desiredDirRight = inputStream.readInt() != 0;
        this.turning = inputStream.readInt() != 0;
        this.tryToFaceTarget = inputStream.readInt() != 0;
        this.tryToShoot = inputStream.readInt() != 0;
        this.wantToBeOnTargetRightSide = inputStream.readInt() != 0;
        this.changingTargetSide = inputStream.readInt() != 0;
        this.dying = inputStream.readInt() != 0;
        this.forceExplode = inputStream.readInt() != 0;
        GameApp.inputStreamReadIntArray(inputStream, this.fpBladeLeft);
        GameApp.inputStreamReadIntArray(inputStream, this.fpBladeRight);
        this.fpCrashParticleSpawnTimer = inputStream.readInt();
        this.fpDamageParticleSpawnTimer = inputStream.readInt();
        this.pointsForKilling = inputStream.readInt();
        this.fpHealthForKilling = inputStream.readInt();
        this.fpGroundHeight = inputStream.readInt();
        this.fpMaxYPosToAvoidGround = inputStream.readInt();
        this.overlayTint = inputStream.readInt();
        if (inputStream.readInt() != 0) {
            this.collBody.initInstance(getCollData(), this);
        }
    }
}
