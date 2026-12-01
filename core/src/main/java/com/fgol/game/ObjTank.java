package com.fgol.game;

import com.fgol.lib.sys.FixedPoint;
import com.fgol.lib.sys.VecMath;
import com.fgol.platform.graphics.fgolGraphics;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class ObjTank extends ObjInteractive {
    public static final int cfpFixRotRate = 2097152;
    public static final int cfpGunPivotX = 212992;
    public static final int cfpGunPivotY = 0;
    public boolean baseDesiredDirRight;
    public boolean baseTurning;
    public boolean driving;
    public boolean forceStopped;
    public int fpAIWanderXMax;
    public int fpAIWanderXMin;
    public int fpAccelleration;
    public int fpDesiredSpeed;
    public int fpDrivingPauseTimer;
    public int fpGiveUpTimer;
    public int fpGunDesiredLocalRot;
    public int fpGunLocalRot;
    public int fpGunRecoilDist;
    public int fpGunRot;
    public int fpMaxDrivingForce;
    public int fpNotDrivingTime;
    public int fpPatrolDestX;
    public int fpShotTimer;
    public int fpStoppedTimer;
    public int fpTopSpeed;
    public boolean initializing;
    public boolean isElite;
    public boolean patrolRight;
    public boolean recoilBack;
    public boolean stopped;
    public boolean topDestroyed;
    public boolean turretDesiredDirRight;
    public boolean turretFacingRight;
    public boolean turretTurning;
    public boolean wanderDirRight;
    public static final int cfpWheelSlopDistance = FixedPoint.stringToFP("0.2");
    public static final int cfpTankTopSpeed = FixedPoint.stringToFP("16");
    public static final int cfpTankAccelleration = FixedPoint.stringToFP("16");
    public static final int cfpTankMaxDrivingForce = FixedPoint.stringToFP("128");
    public static final int cfpCollScanWidth = FixedPoint.stringToFP("12");
    public static final int cfpDrivingPauseMin = FixedPoint.stringToFP("0.4");
    public static final int cfpDrivingPauseMax = FixedPoint.stringToFP("0.8");
    public static final int cfpAccellMaxRotSpeed = FixedPoint.stringToFP("20");
    public static final int cfpWanderRange = FixedPoint.stringToFP("32");
    public static final int cfpGunLength = FixedPoint.stringToFP("8.125");
    public static final int cfpGunRotSpeed = FixedPoint.stringToFP("96");
    public static final int cfpTurretTurnAnimScaleRate = FixedPoint.stringToFP("2.5");
    public static final int cfpSeePlayerRange = FixedPoint.stringToFP("30");
    public static final int cfpSeePlayerRange2 = (int) ((((long) cfpSeePlayerRange) * ((long) cfpSeePlayerRange)) >> 16);
    public static final int cfpLocalRotMin = FixedPoint.stringToFP("-25");
    public static final int cfpLocalRotMax = FixedPoint.stringToFP("0");
    public static final int cfpShotTime = FixedPoint.stringToFP("1.5");
    public static final int cfpShotTimeElite = cfpShotTime >> 1;
    public static final int cfpGunRecoilDist = FixedPoint.stringToFP("1");
    public static final int cfpGunRecoilRateBack = FixedPoint.stringToFP("8");
    public static final int cfpGunRecoilRateForwards = FixedPoint.stringToFP("4");
    public static final int cfpMinShootDot = FixedPoint.stringToFP("0.99");
    public static final int cfpMinShootDist = FixedPoint.stringToFP("10");
    public static final int cfpMinShootDist2 = (int) ((((long) cfpMinShootDist) * ((long) cfpMinShootDist)) >> 16);
    public static final int cfpAttackPatrolRange = FixedPoint.stringToFP("40");
    public static final int cfpAttackGiveUpRange = FixedPoint.stringToFP("50");
    public static final int cfpPatrolStopRange = FixedPoint.stringToFP("2");
    public static final int cfpPatrolStopTime = FixedPoint.stringToFP("1");
    public static final int cfpAttackGiveUpTime = FixedPoint.stringToFP("2");
    public static final int cfpFixRotCloseFloorDot = FixedPoint.stringToFP("0.99");
    public static final int cfpFixRotAttemptDot = FixedPoint.stringToFP("0.9");
    public static int[] tempForceDir = new int[2];
    public static int[] tempForcePos = new int[2];
    public static int[] tempFloorNormal = new int[2];
    public static final int[] wheelDataTank = {65536, 237568, -450560, -253952, -57344, 147456, 360448};
    public int[] fpGunCentre = new int[2];
    public int[] fpGunMuzzle = new int[2];
    public int[] fpGunDir = new int[2];
    public int[] fpAimTargetPos = new int[2];
    public int[] fpAimTargetVel = new int[2];
    public AnimSprite sprTurret = new AnimSprite();
    public AnimSprite sprGun = new AnimSprite();

    @Override // com.fgol.game.ObjInteractive, com.fgol.game.GameObj
    public void reset() {
        super.reset();
        this.forceStopped = false;
        this.fpDrivingPauseTimer = 0;
        this.baseTurning = false;
        this.turretTurning = false;
        this.fpGunLocalRot = 0;
        this.fpGunRecoilDist = 0;
        int[] iArr = this.fpGunCentre;
        this.fpGunCentre[1] = 0;
        iArr[0] = 0;
        this.fpGunRot = 0;
        this.topDestroyed = false;
        this.recoilBack = false;
        this.driving = false;
        this.fpNotDrivingTime = 0;
        this.patrolRight = false;
        this.stopped = false;
        this.fpStoppedTimer = 0;
        this.fpGiveUpTimer = 0;
    }

    @Override // com.fgol.game.ObjInteractive, com.fgol.game.GameObj
    public void removeRefs(boolean recycle) {
        super.removeRefs(recycle);
        if (!recycle) {
            this.sprTurret = null;
            this.sprGun = null;
        }
    }

    @Override // com.fgol.game.ObjInteractive, com.fgol.game.GameObj
    public void initNewObj() {
        this.initializing = true;
        super.initNewObj();
        this.canRest = false;
        this.isElite = this.subType == 33;
        this.fpTopSpeed = cfpTankTopSpeed;
        this.fpMaxDrivingForce = cfpTankMaxDrivingForce;
        this.fpAccelleration = cfpTankAccelleration;
        this.fpDesiredSpeed = this.fpTopSpeed;
        playTurretAnim(12, true, false, false);
        playGunAnim(14, true, false, false);
        this.fpAIWanderXMin = this.fpPos[0] - (cfpWanderRange >> 1);
        this.fpAIWanderXMax = this.fpPos[0] + (cfpWanderRange >> 1);
        this.wanderDirRight = this.facingRight;
        this.baseDesiredDirRight = this.facingRight;
        this.turretFacingRight = this.facingRight;
        this.turretDesiredDirRight = this.facingRight;
        this.fpGunDesiredLocalRot = 0;
        setAIState(3);
        refreshGunTransform();
        this.initializing = false;
    }

    @Override // com.fgol.game.ObjInteractive, com.fgol.game.GameObj
    public void process() {
        if (!this.topDestroyed && game.gameState != 3 && game.gameSubState != 1) {
            GameSoundManager.sfxPlayObject(this, 89);
        }
        updateDrivingSound();
        super.process();
    }

    @Override // com.fgol.game.GameObj
    protected void aiUpdateStateWander() {
        if (this.forceStopped) {
            setAIState(2);
            return;
        }
        if (this.fpPos[0] < this.fpAIWanderXMin) {
            this.wanderDirRight = true;
        } else if (this.fpPos[0] > this.fpAIWanderXMax) {
            this.wanderDirRight = false;
        }
        this.baseDesiredDirRight = this.wanderDirRight;
        if (!this.turretTurning) {
            this.turretDesiredDirRight = this.facingRight;
        }
        updateTurning();
        if (!this.baseTurning) {
            updateDriving();
        }
        checkEvadeOrAttack();
    }

    @Override // com.fgol.game.ObjInteractive, com.fgol.game.GameObj
    protected void aiUpdateStateGrabbed() {
        this.turretDesiredDirRight = this.baseDesiredDirRight;
        this.fpGunDesiredLocalRot = 0;
        this.driving = false;
        updateTurning();
    }

    @Override // com.fgol.game.GameObj
    protected void aiGotoStateAttack() {
        this.fpShotTimer = 0;
        this.fpPatrolDestX = this.fpPos[0];
        int i = this.fpPos[0];
        GameLogic gameLogic = game;
        this.patrolRight = i > GameLogic.player.fpPos[0];
        this.fpGiveUpTimer = 0;
    }

    @Override // com.fgol.game.GameObj
    protected void aiUpdateStateAttack() {
        if (this.forceStopped) {
            setAIState(2);
            return;
        }
        int r = ((this.fpRot + 8388608) & 16777215) - 8388608;
        if (r < 0) {
            r = -r;
        }
        if (r > 3145728) {
            setAIState(3);
            return;
        }
        int dt = GameApp.fp_deltatime;
        int[] iArr = this.fpAimTargetPos;
        GameLogic gameLogic = game;
        iArr[0] = GameLogic.player.fpPos[0];
        int[] iArr2 = this.fpAimTargetPos;
        GameLogic gameLogic2 = game;
        iArr2[1] = GameLogic.player.fpPos[1];
        int[] iArr3 = this.fpAimTargetVel;
        GameLogic gameLogic3 = game;
        iArr3[0] = GameLogic.player.fpVel[0];
        int[] iArr4 = this.fpAimTargetVel;
        GameLogic gameLogic4 = game;
        iArr4[1] = GameLogic.player.fpVel[1];
        if (this.fpShotTimer > 0) {
            this.fpShotTimer -= dt;
            this.fpShotTimer = this.fpShotTimer > 0 ? this.fpShotTimer : 0;
        }
        if (!this.turretTurning) {
            this.turretDesiredDirRight = this.fpAimTargetPos[0] > this.fpPos[0];
        }
        updateAttackingDrivingLogic();
        updateTurning();
        if (!this.baseTurning) {
            updateDriving();
        }
        updateAiming();
        if (okayToFireWeapon()) {
            fireWeapon();
        }
        int dx = this.fpPos[0] - this.fpAimTargetPos[0] < 0 ? -(this.fpPos[0] - this.fpAimTargetPos[0]) : this.fpPos[0] - this.fpAimTargetPos[0];
        if (dx > cfpAttackGiveUpRange) {
            this.fpGiveUpTimer += GameApp.fp_deltatime;
            if (this.fpGiveUpTimer > cfpAttackGiveUpTime) {
                setAIState(3);
                return;
            }
            return;
        }
        this.fpGiveUpTimer = 0;
    }

    private void updateTurning() {
        int dt = GameApp.fp_deltatime;
        if (this.baseTurning) {
            if (checkAnimFinished()) {
                if (this.facingRight != this.baseDesiredDirRight) {
                    this.facingRight = this.baseDesiredDirRight;
                    playAnim(11, false, false, true);
                } else {
                    playAnim(1, true, false, false);
                    this.baseTurning = false;
                }
            }
        } else if (this.facingRight != this.baseDesiredDirRight) {
            playAnim(11, false, false, false);
            this.baseTurning = true;
        }
        if (this.turretTurning) {
            if (checkTurretAnimFinished()) {
                if (this.turretFacingRight != this.turretDesiredDirRight) {
                    this.turretFacingRight = this.turretDesiredDirRight;
                    playTurretAnim(13, false, false, true);
                } else {
                    playTurretAnim(12, true, false, false);
                    this.turretTurning = false;
                }
            }
        } else if (this.turretFacingRight != this.turretDesiredDirRight) {
            if (this.fpGunLocalRot != 0) {
                this.fpGunLocalRot = GameLogic.moveAngle(this.fpGunLocalRot, 0, (int) ((((long) cfpGunRotSpeed) * ((long) dt)) >> 16));
            } else {
                playTurretAnim(13, false, false, false);
                this.turretTurning = true;
                if (this.onScreen) {
                    GameSoundManager.sfxPlayObject(this, 90);
                }
            }
        }
        if (!this.turretTurning && this.turretFacingRight == this.turretDesiredDirRight && this.fpGunDesiredLocalRot != this.fpGunLocalRot) {
            this.fpGunLocalRot = GameLogic.moveAngle(this.fpGunLocalRot, this.fpGunDesiredLocalRot, (int) ((((long) cfpGunRotSpeed) * ((long) dt)) >> 16));
        }
        if (this.recoilBack) {
            this.fpGunRecoilDist += (int) ((((long) cfpGunRecoilRateBack) * ((long) dt)) >> 16);
            if (this.fpGunRecoilDist > cfpGunRecoilDist) {
                this.fpGunRecoilDist = cfpGunRecoilDist;
                this.recoilBack = false;
            }
        }
        if (!this.recoilBack && this.fpGunRecoilDist > 0) {
            this.fpGunRecoilDist -= (int) ((((long) cfpGunRecoilRateForwards) * ((long) dt)) >> 16);
            this.fpGunRecoilDist = this.fpGunRecoilDist > 0 ? this.fpGunRecoilDist : 0;
        }
    }

    private void updateDriving() {
        int dt = GameApp.fp_deltatime;
        int[] data = wheelDataTank;
        int l = data.length;
        int numWheels = l - 2;
        int wheelR = data[0];
        int wheelY = data[1];
        int fpDrivingForce = this.fpMaxDrivingForce / numWheels;
        boolean touchingFloor = false;
        int fpSpeed = VecMath.len2d(this.fpVel);
        int fpSlowdownRange = this.fpTopSpeed >> 3;
        if (fpSpeed > this.fpDesiredSpeed) {
            fpDrivingForce = 0;
        } else if (fpSpeed > this.fpDesiredSpeed - fpSlowdownRange) {
            int blend = (int) ((((long) (this.fpDesiredSpeed - fpSpeed)) << 16) / ((long) fpSlowdownRange));
            fpDrivingForce = (int) ((((long) fpDrivingForce) * ((long) blend)) >> 16);
        }
        if (this.fpDrivingPauseTimer > 0) {
            fpDrivingForce = 0;
            this.fpDrivingPauseTimer -= dt;
            this.fpDrivingPauseTimer = this.fpDrivingPauseTimer > 0 ? this.fpDrivingPauseTimer : 0;
            if (this.fpDrivingPauseTimer == 0) {
                checkRecoverFromBlockedPath();
            }
        } else if (this.fpDesiredSpeed < this.fpTopSpeed) {
            this.fpDesiredSpeed = GameLogic.moveValue(this.fpDesiredSpeed, this.fpTopSpeed, (int) ((((long) this.fpAccelleration) * ((long) dt)) >> 16));
        }
        CollPrimitive cp = this.collBody.primRough;
        int scanW = cfpCollScanWidth;
        if (this.facingRight) {
            tempPos[0] = this.fpPos[0];
            tempPos[1] = cp.pmin[1];
            tempPos2[0] = cp.pmax[0] + scanW;
            tempPos2[1] = cp.pmax[1] - 65536;
        } else {
            tempPos[0] = cp.pmin[0] - scanW;
            tempPos[1] = cp.pmin[1];
            tempPos2[0] = this.fpPos[0];
            tempPos2[1] = cp.pmax[1] - 65536;
        }
        int numFound = world.gatherObjectsInAABB(foundObjList, tempPos, tempPos2, 30);
        for (int i = 0; i < numFound; i++) {
            GameObj obj = foundObjList[i];
            if (obj != this) {
                switch (obj.objClass) {
                    case 0:
                    case 2:
                    case 3:
                    case 8:
                    case 12:
                    case 14:
                        fpDrivingForce = 0;
                        this.fpDesiredSpeed = 0;
                        this.fpDrivingPauseTimer = this.fpDrivingPauseTimer > GameLogic.randRange(cfpDrivingPauseMin, cfpDrivingPauseMax) ? this.fpDrivingPauseTimer : GameLogic.randRange(cfpDrivingPauseMin, cfpDrivingPauseMax);
                        break;
                }
            }
        }
        if ((this.fpRotSpeed < 0 ? -this.fpRotSpeed : this.fpRotSpeed) > cfpAccellMaxRotSpeed) {
            fpDrivingForce = 0;
        }
        if (this.stopped) {
            fpDrivingForce = 0;
            wakeFromRest();
        }
        if (fpDrivingForce > 0) {
            wakeFromRest();
            boolean groundOK = true;
            int numHits = 0;
            int[] iArr = tempFloorNormal;
            tempFloorNormal[1] = 0;
            iArr[0] = 0;
            for (int i2 = 0; i2 < numWheels; i2++) {
                int wheelX = data[i2 + 2];
                transformPoint(tempPos, wheelX, wheelY);
                transformPoint(tempPos2, wheelX, wheelY + wheelR + cfpWheelSlopDistance);
                CollRequest req = tempReq;
                req.set(1799, -1, this.uid);
                boolean hit = world.testRay(req, tempPos, tempPos2);
                if (!hit) {
                    tempPos2[0] = tempPos[0];
                    tempPos2[1] = tempPos[1] + wheelR + cfpWheelSlopDistance;
                    req.set(1799, -1, this.uid);
                    hit = world.testRay(req, tempPos, tempPos2);
                }
                if (hit && !req.inSolidSpace) {
                    if (req.hitObj == null) {
                        if (numHits > 0) {
                            int d = ((int) ((((long) tempFloorNormal[0]) * ((long) req.fpHitNormal[0])) >> 16)) + ((int) ((((long) tempFloorNormal[1]) * ((long) req.fpHitNormal[1])) >> 16));
                            if (d < cfpFixRotCloseFloorDot) {
                                groundOK = false;
                            }
                        }
                        tempFloorNormal[0] = req.fpHitNormal[0];
                        tempFloorNormal[1] = req.fpHitNormal[1];
                        numHits++;
                    }
                    getForwardDir(tempForceDir);
                    int dot = ((int) ((((long) tempForceDir[0]) * ((long) req.fpHitNormal[0])) >> 16)) + ((int) ((((long) tempForceDir[1]) * ((long) req.fpHitNormal[1])) >> 16));
                    tempPos[0] = (int) ((((long) req.fpHitNormal[0]) * ((long) dot)) >> 16);
                    tempPos[1] = (int) ((((long) req.fpHitNormal[1]) * ((long) dot)) >> 16);
                    tempForceDir[0] = tempForceDir[0] - tempPos[0];
                    tempForceDir[1] = tempForceDir[1] - tempPos[1];
                    tempForceDir[0] = (int) ((((long) tempForceDir[0]) * ((long) fpDrivingForce)) >> 16);
                    tempForceDir[1] = (int) ((((long) tempForceDir[1]) * ((long) fpDrivingForce)) >> 16);
                    int[] forcePos = req.fpHitPos;
                    applyForce(tempForceDir, forcePos);
                    this.driving = true;
                    touchingFloor = true;
                }
            }
            if (numHits > 0 && groundOK) {
                getUpDir(tempPos);
                if (((int) ((((long) tempPos[0]) * ((long) tempFloorNormal[0])) >> 16)) + ((int) ((((long) tempPos[1]) * ((long) tempFloorNormal[1])) >> 16)) > cfpFixRotAttemptDot) {
                    this.fpFloorNormal = tempFloorNormal;
                    blendRotToFloorNormal(2097152, 4194304);
                    this.fpRotSpeed = 0;
                }
            }
        }
        if (this.driving && !touchingFloor && !this.stopped) {
            this.fpNotDrivingTime += dt;
            if (this.fpNotDrivingTime >= 8192) {
                this.driving = false;
                this.fpNotDrivingTime = 0;
            }
        }
    }

    protected void updateAiming() {
        int r;
        int i;
        getInterceptDirection(tempPos, this.fpGunCentre, ObjRocket.getLaunchSpeed(1), this.fpAimTargetPos, this.fpAimTargetVel);
        int r2 = FixedPoint.asinLut(tempPos[1]);
        if (tempPos[0] < 0) {
            r2 = 8388608 - r2;
        }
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

    protected void checkEvadeOrAttack() {
        if (this.aiState != 8) {
            boolean attack = false;
            GameLogic gameLogic = game;
            if (isInsideRangeOfPoint(GameLogic.player.fpPos, cfpSeePlayerRange)) {
                attack = true;
            } else {
                GameLogic gameLogic2 = game;
                if (isInsideRangeOfPoint(GameLogic.player.fpPosClaw, cfpSeePlayerRange)) {
                    attack = true;
                }
            }
            if (attack) {
                setAIState(8);
            }
        }
    }

    @Override // com.fgol.game.ObjInteractive, com.fgol.game.GameObj
    protected void onDamageStateChanged(boolean finished) {
        this.forceStopped = true;
        this.topDestroyed = true;
        this.canRest = true;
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

    @Override // com.fgol.game.ObjInteractive, com.fgol.game.GameObj
    protected void updateMovement() {
        super.updateMovement();
        refreshGunTransform();
    }

    @Override // com.fgol.game.GameObj
    protected void notifyMovedWhileGrabbed() {
        refreshGunTransform();
    }

    public void refreshGunTransform() {
        if (this.turretFacingRight) {
            this.fpGunRot = this.fpRot + this.fpGunLocalRot;
        } else {
            this.fpGunRot = (this.fpRot + 8388608) - this.fpGunLocalRot;
        }
        this.fpGunRot &= 16777215;
        transformPointOnTurret(tempPos, 212992, 0);
        int fpSin = FixedPoint.sinLut(this.fpGunRot);
        int fpCos = FixedPoint.sinLut(this.fpGunRot + 4194304);
        tempPos2[0] = this.turretFacingRight ? fpCos : -fpCos;
        tempPos2[1] = fpSin;
        tempPos2[0] = fpCos;
        tempPos2[1] = fpSin;
        this.fpGunCentre[0] = tempPos[0] + ((int) ((((long) tempPos2[0]) * ((long) ((cfpGunLength >> 1) - this.fpGunRecoilDist))) >> 16));
        this.fpGunCentre[1] = tempPos[1] + ((int) ((((long) tempPos2[1]) * ((long) ((cfpGunLength >> 1) - this.fpGunRecoilDist))) >> 16));
        this.fpGunMuzzle[0] = tempPos[0] + ((int) ((((long) tempPos2[0]) * ((long) (cfpGunLength - this.fpGunRecoilDist))) >> 16));
        this.fpGunMuzzle[1] = tempPos[1] + ((int) ((((long) tempPos2[1]) * ((long) (cfpGunLength - this.fpGunRecoilDist))) >> 16));
        this.fpGunDir[0] = tempPos2[0];
        this.fpGunDir[1] = tempPos2[1];
        if (!this.turretFacingRight) {
            this.fpGunRot = (this.fpGunRot + 8388608) & 16777215;
        }
    }

    /* MERGED from vineflower: bytecode fingerprint matches (tools/merge_methods.py) */
   @Override
   public void paint(fgolGraphics var1) {
      TiledLevel.worldToScreenPos(tempPos, this.fpPos);
      AnimSprite var5 = this.animSprite;
      boolean var4;
      if (!this.facingRight) {
         var4 = true;
      } else {
         var4 = false;
      }

      var5.flipped = var4;
      this.animSprite.fpRot = this.fpRot;
      this.animSprite.fpScale = (int)((long)this.fpScale * TiledLevel.fpCameraZoomScale >> 16);
      var5 = this.animSprite;
      int var3 = this.tintColor;
      int var2;
      if (this.fpFadeAlpha >= 65536) {
         var2 = -16777216;
      } else {
         var2 = this.fpFadeAlpha * 255 >> 16 << 24;
      }

      var5.tintColor = var2 | var3;
      this.animSprite.blendMode = 0;
      if (this.isElite) {
         var2 = -4194304;
      } else {
         var2 = 0;
      }

      if (!this.turretTurning && !this.topDestroyed) {
         var5 = this.sprGun;
         if (!this.turretFacingRight) {
            var4 = true;
         } else {
            var4 = false;
         }

         var5.flipped = var4;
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

      this.animSprite.paint(var1, tempPos[0], tempPos[1]);
      if (var2 != 0) {
         drawTintedOverlay(var1, this.animSprite, tempPos, var2);
      }

      if (!this.topDestroyed) {
         var5 = this.sprTurret;
         if (!this.turretFacingRight) {
            var4 = true;
         } else {
            var4 = false;
         }

         var5.flipped = var4;
         this.sprTurret.fpRot = this.animSprite.fpRot;
         this.sprTurret.fpScale = this.animSprite.fpScale;
         this.sprTurret.tintColor = this.animSprite.tintColor;
         this.sprTurret.blendMode = this.animSprite.blendMode;
         this.sprTurret.paint(var1, tempPos[0], tempPos[1]);
         if (var2 != 0) {
            drawTintedOverlay(var1, this.sprTurret, tempPos, var2);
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

    private void updateDrivingSound() {
    }

    public void spawnTurretDebris() {
        int overlayTint = this.isElite ? -4194304 : 0;
        ObjDebris.spawn(10, 1, this.fpPos, 0, 0, this.fpScale, -1, 0, overlayTint);
        ObjDebris.spawn(11, 1, this.fpGunCentre, 0, 0, this.fpScale, -1, 0, overlayTint);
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

    public boolean okayToFireWeapon() {
        if (this.fpShotTimer == 0 && !this.turretTurning && this.onScreen) {
            tempPos[0] = this.fpAimTargetPos[0] - this.fpGunCentre[0];
            tempPos[1] = this.fpAimTargetPos[1] - this.fpGunCentre[1];
            VecMath.norm2d(tempPos, tempPos);
            int dot = ((int) ((((long) tempPos[0]) * ((long) this.fpGunDir[0])) >> 16)) + ((int) ((((long) tempPos[1]) * ((long) this.fpGunDir[1])) >> 16));
            if (dot >= cfpMinShootDot) {
                int d2 = VecMath.distsq2d(this.fpGunMuzzle, this.fpAimTargetPos);
                if (d2 >= cfpMinShootDist2) {
                    CollRequest req = tempReq;
                    req.set(1792, -1, this.uid);
                    tempPos[0] = this.fpGunMuzzle[0] + ((int) ((((long) this.fpGunDir[0]) * ((long) cfpMinShootDist)) >> 16));
                    tempPos[1] = this.fpGunMuzzle[1] + ((int) ((((long) this.fpGunDir[1]) * ((long) cfpMinShootDist)) >> 16));
                    if (!world.testRay(req, this.fpGunMuzzle, tempPos)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public void fireWeapon() {
        ObjRocket.spawn(1, this.fpGunMuzzle, this.fpGunDir, this.uid);
        GameScreen.effects.create(3, 2, this.fpGunMuzzle, 98304);
        this.fpShotTimer = this.isElite ? cfpShotTimeElite : cfpShotTime;
        this.recoilBack = true;
    }

    private void updateAttackingDrivingLogic() {
        int dx = this.fpPos[0] - this.fpPatrolDestX < 0 ? -(this.fpPos[0] - this.fpPatrolDestX) : this.fpPos[0] - this.fpPatrolDestX;
        if (!this.stopped && dx < cfpPatrolStopRange) {
            this.stopped = true;
            this.fpStoppedTimer = cfpPatrolStopTime;
            return;
        }
        if (!this.baseTurning) {
            if (this.stopped) {
                this.fpStoppedTimer -= GameApp.fp_deltatime;
                if (this.fpStoppedTimer <= 0) {
                    this.stopped = false;
                    this.patrolRight = this.fpPos[0] < this.fpAimTargetPos[0];
                } else {
                    return;
                }
            }
            int range = cfpAttackPatrolRange;
            if (this.patrolRight) {
                this.fpPatrolDestX = this.fpAimTargetPos[0] + range;
            } else {
                this.fpPatrolDestX = this.fpAimTargetPos[0] - range;
            }
            this.baseDesiredDirRight = this.fpPos[0] < this.fpPatrolDestX;
        }
    }

    /* MERGED from vineflower: bytecode fingerprint matches (tools/merge_methods.py) */
   private void checkRecoverFromBlockedPath() {
      if (this.aiState == 8) {
         boolean var1;
         if (!this.facingRight) {
            var1 = true;
         } else {
            var1 = false;
         }

         this.patrolRight = var1;
      }
   }

    @Override // com.fgol.game.GameObj
    public void getSpriteExtents(int[] out) {
        super.getSpriteExtents(out);
        if (!this.initializing && !this.topDestroyed) {
            addSpriteExtents(out, this.sprTurret, this.fpPos, this.fpRot, this.fpScale);
            addSpriteExtents(out, this.sprGun, this.fpGunCentre, this.fpGunRot, this.fpScale);
        }
    }

    /* MERGED from vineflower: bytecode fingerprint matches (tools/merge_methods.py) */
   @Override
   public void saveState(DataOutputStream var1) throws IOException {
      byte var3 = 1;
      super.saveState(var1);
      this.sprTurret.saveState(var1);
      this.sprGun.saveState(var1);
      var1.writeInt(this.fpTopSpeed);
      var1.writeInt(this.fpDesiredSpeed);
      var1.writeInt(this.fpAccelleration);
      var1.writeInt(this.fpMaxDrivingForce);
      byte var2;
      if (this.forceStopped) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      var1.writeInt(this.fpDrivingPauseTimer);
      var1.writeInt(this.fpAIWanderXMin);
      var1.writeInt(this.fpAIWanderXMax);
      if (this.wanderDirRight) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      if (this.baseDesiredDirRight) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      if (this.turretFacingRight) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      if (this.baseTurning) {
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
      var1.writeInt(this.fpGunRecoilDist);
      GameApp.outputStreamWriteIntArray(var1, this.fpGunCentre);
      GameApp.outputStreamWriteIntArray(var1, this.fpGunMuzzle);
      GameApp.outputStreamWriteIntArray(var1, this.fpGunDir);
      var1.writeInt(this.fpGunRot);
      var1.writeInt(this.fpGunDesiredLocalRot);
      if (this.topDestroyed) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      var1.writeInt(this.fpShotTimer);
      GameApp.outputStreamWriteIntArray(var1, this.fpAimTargetPos);
      GameApp.outputStreamWriteIntArray(var1, this.fpAimTargetVel);
      if (this.recoilBack) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      if (this.driving) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      var1.writeInt(this.fpNotDrivingTime);
      var1.writeInt(this.fpPatrolDestX);
      if (this.patrolRight) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      if (this.stopped) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      var1.writeInt(this.fpStoppedTimer);
      var1.writeInt(this.fpGiveUpTimer);
      if (this.isElite) {
         var2 = var3;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
   }

    @Override // com.fgol.game.ObjInteractive, com.fgol.game.GameObj
    public void loadState(DataInputStream inputStream) throws IOException {
        super.loadState(inputStream);
        this.sprTurret.loadState(inputStream, AnimData.animSets[this.animSet]);
        this.sprGun.loadState(inputStream, AnimData.animSets[this.animSet]);
        this.fpTopSpeed = inputStream.readInt();
        this.fpDesiredSpeed = inputStream.readInt();
        this.fpAccelleration = inputStream.readInt();
        this.fpMaxDrivingForce = inputStream.readInt();
        this.forceStopped = inputStream.readInt() != 0;
        this.fpDrivingPauseTimer = inputStream.readInt();
        this.fpAIWanderXMin = inputStream.readInt();
        this.fpAIWanderXMax = inputStream.readInt();
        this.wanderDirRight = inputStream.readInt() != 0;
        this.baseDesiredDirRight = inputStream.readInt() != 0;
        this.turretFacingRight = inputStream.readInt() != 0;
        this.baseTurning = inputStream.readInt() != 0;
        this.turretTurning = inputStream.readInt() != 0;
        this.turretDesiredDirRight = inputStream.readInt() != 0;
        this.fpGunLocalRot = inputStream.readInt();
        this.fpGunRecoilDist = inputStream.readInt();
        GameApp.inputStreamReadIntArray(inputStream, this.fpGunCentre);
        GameApp.inputStreamReadIntArray(inputStream, this.fpGunMuzzle);
        GameApp.inputStreamReadIntArray(inputStream, this.fpGunDir);
        this.fpGunRot = inputStream.readInt();
        this.fpGunDesiredLocalRot = inputStream.readInt();
        this.topDestroyed = inputStream.readInt() != 0;
        this.fpShotTimer = inputStream.readInt();
        GameApp.inputStreamReadIntArray(inputStream, this.fpAimTargetPos);
        GameApp.inputStreamReadIntArray(inputStream, this.fpAimTargetVel);
        this.recoilBack = inputStream.readInt() != 0;
        this.driving = inputStream.readInt() != 0;
        this.fpNotDrivingTime = inputStream.readInt();
        this.fpPatrolDestX = inputStream.readInt();
        this.patrolRight = inputStream.readInt() != 0;
        this.stopped = inputStream.readInt() != 0;
        this.fpStoppedTimer = inputStream.readInt();
        this.fpGiveUpTimer = inputStream.readInt();
        this.isElite = inputStream.readInt() != 0;
    }
}
