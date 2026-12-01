package com.fgol.game;

import com.fgol.lib.gfx.ImageSequence;
import com.fgol.lib.sys.FixedPoint;
import com.fgol.lib.sys.VecMath;
import com.fgol.platform.graphics.fgolGraphics;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public abstract class ObjHuman extends GameObj {
    public static final int cCollideMask = -5;
    public static final int cPointsDefault = 100;
    public static final int cfpHealthDefault = 196608;
    public static final int eDeathAbducted = 2;
    public static final int eDeathBurned = 3;
    public static final int eDeathCrushed = 1;
    public static final int eDeathImpact = 0;
    public static final int eDeathNone = -1;
    public static final int eMoveIdle = 0;
    public static final int eMoveRun = 2;
    public static final int eMoveWalk = 1;
    public static final int eNumMoveTypes = 3;
    public boolean anotherHumanInFront;
    public boolean blockedLeft;
    public boolean blockedRight;
    public int causeOfDeath;
    public boolean collAbove;
    public boolean collCrush;
    public boolean collFastFloor;
    public boolean collFlingLeft;
    public boolean collFlingRight;
    public boolean collFloor;
    public boolean currentMoveDirRight;
    public int currentMoveType;
    public boolean dangerLeft;
    public boolean dangerRight;
    public boolean falling;
    public int floorLayer;
    public int fpAIWanderXMax;
    public int fpAIWanderXMin;
    public int fpBlockAvoidRange;
    public int fpBlockedMarginLeft;
    public int fpBlockedMarginRight;
    public int fpCurrentMoveSpeed;
    public int fpEvadeTimer;
    public int fpForcedStopTimer;
    public int fpHealthForAbducting;
    public int fpHealthForKilling;
    public int fpHeightAboveGround;
    public int fpMaxEvadeTime;
    public int fpRandomizer;
    public int fpRunSpeed;
    public int fpStuckTime;
    public int fpWalkSpeed;
    public int healthPerc;
    public boolean isElite;
    public boolean isMale;
    public boolean isSentry;
    public int pointsForAbducting;
    public int pointsForKilling;
    public boolean wanderDirRight;
    public static final int cfpHumanMass = FixedPoint.stringToFP("0.06");
    public static final int cfpDropVelScale = FixedPoint.stringToFP("1.0");
    public static final int cfpGroundHeightFallRange = FixedPoint.stringToFP("0.5");
    public static final int cfpGroundHeightFallAnimRange = FixedPoint.stringToFP("2.0");
    public static final int cfpGroundHeightSnapRange = FixedPoint.stringToFP("0.125");
    public static final int cfpMoveSpeedForce = FixedPoint.stringToFP("4");
    public static final int cfpEvadeViewSizeX = FixedPoint.stringToFP("20");
    public static final int cfpEvadeViewSizeY = FixedPoint.stringToFP("20");
    public static final int cfpAttackViewSizeX = FixedPoint.stringToFP("40");
    public static final int cfpAttackViewSizeY = FixedPoint.stringToFP("24");
    public static final int cfpEvadeTimeDefault = FixedPoint.stringToFP("5");
    public static final int cfpMinKillImpact = FixedPoint.stringToFP("32");
    public static final int cfpMinSquashMass = FixedPoint.stringToFP("0.2");
    public static final int cfpEasyCrushMass = FixedPoint.stringToFP("2");
    public static final int cfpFastFloorSquashSpeed = FixedPoint.stringToFP("30");
    public static final int cfpMinPlayerSquashDepth = FixedPoint.stringToFP("0.4");
    public static final int cfpApproxNormalDown = FixedPoint.stringToFP("0.8");
    public static final int cfpApproxNormalUp = -cfpApproxNormalDown;
    public static final int cfpApproxNormalRight = FixedPoint.stringToFP("0.9");
    public static final int cfpApproxNormalLeft = -cfpApproxNormalRight;
    public static final int cfpStrictNormalDown = FixedPoint.stringToFP("0.99");
    public static final int cfpStrictNormalUp = -cfpStrictNormalDown;
    public static final int cfpAbductArrowBobbingRange = FixedPoint.stringToFP("1");
    public static final int cfpAbductionGlowWibbleRate = FixedPoint.stringToFP("2");
    public static final int cfpHumanAvoidRange = FixedPoint.stringToFP("1");
    public static final int cfpBlockAvoidRangeMin = FixedPoint.stringToFP("2");
    public static final int cfpBlockAvoidRangeMax = FixedPoint.stringToFP("5");
    public static final int cfpEvadeTimeMin = FixedPoint.stringToFP("4");
    public static final int cfpEvadeTimeMax = FixedPoint.stringToFP("7");
    public static final int cfpHumanScaleMin = FixedPoint.stringToFP("0.92");
    public static final int cfpHumanScaleMax = FixedPoint.stringToFP("1.08");
    public static final int cfpStuckTimeMin = FixedPoint.stringToFP("0.3");
    public static final int cfpStuckTimeMax = FixedPoint.stringToFP("0.6");
    public static final int cfpSlopeScanRange = FixedPoint.stringToFP("4");
    public static final int cfpMaxDownSlopeGradient = FixedPoint.stringToFP("1.0");
    public static final int cfpMaxUpSlopeGradient = FixedPoint.stringToFP("0.9");
    public static final int cfpGravity = FixedPoint.stringToFP("30");
    public static final int cfpMakeSoundOnDropHeight = FixedPoint.stringToFP("10");
    public static final int cfpMakeSoundOnDropVelocity = FixedPoint.stringToFP("32");
    public int[] releasePos = new int[2];
    protected int[] rectView = new int[4];

    public ObjHuman() {
        this.collBody = new CollBody();
    }

    @Override // com.fgol.game.GameObj
    public void reset() {
        super.reset();
        this.isMale = true;
        this.fpAIWanderXMin = 0;
        this.fpAIWanderXMax = 0;
        this.wanderDirRight = true;
        this.fpCurrentMoveSpeed = 0;
        this.currentMoveType = 0;
        this.currentMoveDirRight = true;
        this.fpWalkSpeed = 0;
        this.fpRunSpeed = 0;
        this.falling = false;
        this.fpEvadeTimer = 0;
        this.fpMaxEvadeTime = 0;
        this.fpHeightAboveGround = 0;
        this.floorLayer = -1;
        this.collFloor = false;
        this.collFastFloor = false;
        this.collAbove = false;
        this.collFlingLeft = false;
        this.collFlingRight = false;
        this.collCrush = false;
        this.pointsForKilling = 100;
        this.pointsForAbducting = 100;
        this.fpHealthForKilling = 196608;
        this.fpHealthForAbducting = 0;
        this.healthPerc = 0;
        this.causeOfDeath = -1;
        this.blockedLeft = false;
        this.blockedRight = false;
        this.dangerLeft = false;
        this.dangerRight = false;
        this.anotherHumanInFront = false;
        this.fpBlockedMarginLeft = 0;
        this.fpBlockedMarginRight = 0;
        this.fpBlockAvoidRange = 0;
        this.fpStuckTime = 0;
        this.fpForcedStopTimer = 0;
        this.isSentry = false;
        this.releasePos[0] = -1;
        this.releasePos[1] = -1;
    }

    @Override // com.fgol.game.GameObj
    public boolean isHuman() {
        return true;
    }

    @Override // com.fgol.game.GameObj
    public void process() {
        updateGroundHeight();
        if (this.isAbductionTarget) {
            updateAbductionGlow();
        }
        super.process();
    }

    protected void initHumanCommon(int initAnimSet, int initAnimState, int initAIState, int initPoints, int initHealth, int initHealthPerc, int initWanderRange, int initWalkSpeed, int initRunSpeed, int initAbductType, int initGrabPriority) {
        this.objType = 2;
        this.animSet = initAnimSet;
        this.animState = 0;
        this.fpMass = cfpHumanMass;
        this.material = 1;
        this.fpRandomizer = GameLogic.randRange(0, 65536);
        this.fpScale = GameLogic.randRange(cfpHumanScaleMin, cfpHumanScaleMax);
        this.collideType = 3;
        this.collideTypeFlags = -5;
        this.canRotate = false;
        this.canRest = false;
        this.pointsForKilling = initPoints;
        this.fpHealthForKilling = initHealth;
        this.healthPerc = initHealthPerc;
        this.isElite = this.subType == 2;
        if (this.isElite) {
            this.pointsForKilling <<= 1;
        }
        this.collBody.initInstance(getCollData(), this);
        setAnimState(initAnimState);
        initExtents(false);
        snapToGround(true, false, false);
        refreshCollision();
        world.insertObjToCollWorld(this);
        this.fpAIWanderXMin = this.fpPos[0] - (initWanderRange >> 1);
        this.fpAIWanderXMax = this.fpPos[0] + (initWanderRange >> 1);
        this.wanderDirRight = GameLogic.randBoolean();
        this.fpCurrentMoveSpeed = 0;
        this.fpWalkSpeed = initWalkSpeed;
        this.fpRunSpeed = initRunSpeed;
        this.facingRight = this.wanderDirRight;
        this.fpBlockAvoidRange = GameLogic.randRange(cfpBlockAvoidRangeMin, cfpBlockAvoidRangeMax);
        setAIState(initAIState);
        if (initAbductType != -1) {
            setAbductionTarget(initAbductType);
        }
        this.grabPriority = initGrabPriority;
        if (game.isForcedAbductionEnabled(this.objClass)) {
            setTempAbductable(true);
        }
    }

    @Override // com.fgol.game.GameObj
    protected void aiGotoStateWander() {
        if (this.animState == 5) {
            if (this.isMale) {
                GameSoundManager.sfxStopObject(this, 91);
            } else {
                GameSoundManager.sfxStopObject(this, 104);
            }
        }
        setMoveType(1, this.facingRight);
        setAnimState(2);
    }

    /* MERGED from vineflower: bytecode fingerprint matches (tools/merge_methods.py) */
   @Override
   protected void aiUpdateStateWander() {
      boolean var4 = true;
      boolean var2 = true;
      boolean var6 = false;
      boolean var3 = false;
      boolean var5 = false;
      if (this.falling) {
         this.updateBasicMovement();
      } else if (this.fpForcedStopTimer > 0) {
         this.fpForcedStopTimer = this.fpForcedStopTimer - GameApp.fp_deltatime;
         this.updateBasicMovement();
      } else {
         this.checkForObstaclesAndHazards();
         boolean var1;
         if ((this.fpPos[0] >= this.fpAIWanderXMin || this.fpCurrentMoveSpeed >= 0) && (this.fpPos[0] <= this.fpAIWanderXMax || this.fpCurrentMoveSpeed <= 0)) {
            var1 = false;
         } else {
            var1 = true;
         }

         if (this.isSentry) {
            this.setMoveType(0, this.facingRight);
         } else if ((this.blockedLeft || this.dangerLeft) && (this.blockedRight || this.dangerRight)) {
            if (this.fpBlockedMarginLeft <= this.fpBlockAvoidRange && this.fpBlockedMarginRight <= this.fpBlockAvoidRange) {
               this.setMoveType(0, this.facingRight);
            } else if (this.currentMoveDirRight && this.fpBlockedMarginRight <= this.fpBlockAvoidRange
               || !this.currentMoveDirRight && this.fpBlockedMarginLeft <= this.fpBlockAvoidRange) {
               var2 = var5;
               if (!this.currentMoveDirRight) {
                  var2 = true;
               }

               this.setMoveType(1, var2);
            }
         } else if (!this.dangerLeft && !this.dangerRight) {
            if ((!this.blockedLeft || this.currentMoveDirRight) && (!this.blockedRight || !this.currentMoveDirRight)) {
               if (!var1) {
                  if (this.currentMoveType == 0) {
                     this.setMoveType(1, this.currentMoveDirRight);
                  }
               } else if (!this.currentMoveDirRight && !this.dangerRight && !this.blockedRight
                  || this.currentMoveDirRight && !this.dangerLeft && !this.blockedLeft) {
                  var2 = var3;
                  if (this.fpPos[0] < this.fpAIWanderXMin) {
                     var2 = true;
                  }

                  this.setMoveType(1, var2);
               } else if (this.currentMoveType != 0) {
                  if (this.fpPos[0] < this.fpAIWanderXMin) {
                     var2 = var4;
                  } else {
                     var2 = false;
                  }

                  this.setMoveType(0, var2);
                  this.fpForcedStopTimer = GameLogic.randRange(65536, 131072);
               }
            } else {
               var2 = var6;
               if (!this.currentMoveDirRight) {
                  var2 = true;
               }

               this.setMoveType(1, var2);
            }
         } else {
            if (this.currentMoveDirRight) {
               var2 = false;
            }

            this.setMoveType(2, var2);
            this.setAIState(7);
         }

         this.updateBasicMovement();
         this.checkEvadeOrAttack();
      }
   }

    @Override // com.fgol.game.GameObj
    protected void aiGotoStateGrabbed() {
        setAnimState(4);
        int[] iArr = this.fpVel;
        this.fpVel[1] = 0;
        iArr[0] = 0;
    }

    /* JADX WARN: Code duplicated, block: B:14:0x003a  */
    /* JADX WARN: Code duplicated, block: B:16:0x003e  */
    /* JADX WARN: Code duplicated, block: B:38:0x0134  */
    @Override // com.fgol.game.GameObj
    protected void aiGotoStateDropped() {
        int soundEffect;
        int i;
        int i2;
        int h = this.fpHeightAboveGround;
        if (h <= cfpMakeSoundOnDropHeight) {
            GameLogic gameLogic = game;
            if (GameLogic.player.fpVelClaw[0] < 0) {
                GameLogic gameLogic2 = game;
                i = -GameLogic.player.fpVelClaw[0];
            } else {
                GameLogic gameLogic3 = game;
                i = GameLogic.player.fpVelClaw[0];
            }
            if (i <= cfpMakeSoundOnDropVelocity) {
                GameLogic gameLogic4 = game;
                if (GameLogic.player.fpVelClaw[1] < 0) {
                    GameLogic gameLogic5 = game;
                    i2 = -GameLogic.player.fpVelClaw[1];
                } else {
                    GameLogic gameLogic6 = game;
                    i2 = GameLogic.player.fpVelClaw[1];
                }
                if (i2 > cfpMakeSoundOnDropVelocity) {
                    if (this.isMale) {
                        soundEffect = 91;
                    } else {
                        soundEffect = 104;
                    }
                    GameSoundManager.sfxPlayObject(this, soundEffect);
                }
            } else {
                if (this.isMale) {
                    soundEffect = 91;
                } else {
                    soundEffect = 104;
                }
                GameSoundManager.sfxPlayObject(this, soundEffect);
            }
        } else {
            if (this.isMale) {
                soundEffect = 91;
            } else {
                soundEffect = 104;
            }
            GameSoundManager.sfxPlayObject(this, soundEffect);
        }
        if (game.fpSwipeSpeed > 655360) {
            int[] iArr = this.fpVel;
            GameLogic gameLogic7 = game;
            int i3 = GameLogic.player.fpVelClaw[0];
            GameLogic gameLogic8 = game;
            iArr[0] = i3 - GameLogic.player.fpVel[0];
            int[] iArr2 = this.fpVel;
            GameLogic gameLogic9 = game;
            int i4 = GameLogic.player.fpVelClaw[1];
            GameLogic gameLogic10 = game;
            iArr2[1] = i4 - GameLogic.player.fpVel[1];
            this.fpVel[0] = (int) ((((long) this.fpVel[0]) * ((long) (65536 - cfpSwipeBlend))) >> 16);
            this.fpVel[1] = (int) ((((long) this.fpVel[1]) * ((long) (65536 - cfpSwipeBlend))) >> 16);
            this.fpVel[0] = this.fpVel[0] + ((int) ((((long) game.fpSwipeVel[0]) * ((long) cfpSwipeBlend)) >> 16));
            this.fpVel[1] = this.fpVel[1] + ((int) ((((long) game.fpSwipeVel[1]) * ((long) cfpSwipeBlend)) >> 16));
            int[] iArr3 = this.fpVel;
            int i5 = this.fpVel[0];
            GameLogic gameLogic11 = game;
            iArr3[0] = i5 + GameLogic.player.fpVel[0];
            int[] iArr4 = this.fpVel;
            int i6 = this.fpVel[1];
            GameLogic gameLogic12 = game;
            iArr4[1] = i6 + GameLogic.player.fpVel[1];
        } else {
            int[] iArr5 = this.fpVel;
            GameLogic gameLogic13 = game;
            iArr5[0] = (int) ((((long) GameLogic.player.fpVelClaw[0]) * ((long) cfpDropVelScale)) >> 16);
            int[] iArr6 = this.fpVel;
            GameLogic gameLogic14 = game;
            iArr6[1] = (int) ((((long) GameLogic.player.fpVelClaw[1]) * ((long) cfpDropVelScale)) >> 16);
        }
        boolean sideFall = (this.fpVel[0] < 0 ? -this.fpVel[0] : this.fpVel[0]) > (this.fpVel[1] < 0 ? -this.fpVel[1] : this.fpVel[1]);
        setAnimState(sideFall ? 7 : 5);
        this.falling = true;
        this.facingRight = this.fpVel[0] >= 0;
        this.releasePos[0] = this.fpPos[0];
        this.releasePos[1] = this.fpPos[1];
    }

    @Override // com.fgol.game.GameObj
    protected void aiUpdateStateDropped() {
        int h = this.fpHeightAboveGround;
        if (h < cfpGroundHeightSnapRange) {
            this.falling = false;
            setAIState(3);
            setAnimState(10);
        }
    }

    @Override // com.fgol.game.GameObj
    protected void aiGotoStateDead() {
        switch (this.causeOfDeath) {
            case 1:
                setAnimState(8);
                break;
        }
        int[] iArr = this.fpVel;
        this.fpVel[1] = 0;
        iArr[0] = 0;
        snapToGround(true, false, false);
        resetAllForce();
        this.collideType = 0;
        removeFromCollWorld();
    }

    @Override // com.fgol.game.GameObj
    protected void aiUpdateStateDead() {
        int i = GameApp.fp_deltatime;
        switch (this.causeOfDeath) {
            case 1:
                if (checkAnimFinished()) {
                    GameScreen.effects.create(19, 1, this.fpPos, 32768);
                    GameSoundManager.sfxPlayObject(this, 6);
                    checkSpawnCrystal(false);
                    notifyDied(this.causeOfDeath);
                    requestDelete();
                }
                break;
        }
    }

    @Override // com.fgol.game.GameObj
    protected void aiGotoStateEvade() {
        setMoveType(2, this.currentMoveDirRight);
        this.fpVel[0] = this.fpCurrentMoveSpeed;
        setAnimState(3);
        this.fpEvadeTimer = 0;
        this.fpMaxEvadeTime = GameLogic.randRange(cfpEvadeTimeMin, cfpEvadeTimeMax);
    }

    /* MERGED from vineflower: bytecode fingerprint matches (tools/merge_methods.py) */
   @Override
   protected void aiUpdateStateEvade() {
      boolean var2 = true;
      boolean var3 = true;
      this.checkForObstaclesAndHazards();
      if (this.fpForcedStopTimer > 0) {
         this.fpForcedStopTimer = this.fpForcedStopTimer - GameApp.fp_deltatime;
         this.updateBasicMovement();
      } else {
         if ((this.blockedLeft || this.dangerLeft) && (this.blockedRight || this.dangerRight)) {
            this.fpStuckTime = this.fpStuckTime + GameApp.fp_deltatime;
            int var1 = FixedPoint.linearInterpolate(this.fpRandomizer, cfpStuckTimeMin, cfpStuckTimeMax);
            if (this.fpStuckTime >= var1) {
               this.fpForcedStopTimer = GameLogic.randRange(65536, 131072);
            }

            if ((this.fpBlockedMarginLeft > this.fpBlockAvoidRange || this.fpBlockedMarginRight > this.fpBlockAvoidRange) && this.fpForcedStopTimer <= 0) {
               if (this.currentMoveDirRight && this.fpBlockedMarginRight <= this.fpBlockAvoidRange
                  || !this.currentMoveDirRight && this.fpBlockedMarginLeft <= this.fpBlockAvoidRange) {
                  if (!this.currentMoveDirRight) {
                     var2 = var3;
                  } else {
                     var2 = false;
                  }

                  this.setMoveType(2, var2);
               }
            } else {
               this.setMoveType(0, this.currentMoveDirRight);
            }
         } else {
            this.fpStuckTime = 0;
            if ((this.dangerLeft || this.blockedLeft) && !this.currentMoveDirRight || (this.dangerRight || this.blockedRight) && this.currentMoveDirRight) {
               if (this.currentMoveDirRight) {
                  var2 = false;
               }

               this.setMoveType(2, var2);
            } else if (this.currentMoveType == 0) {
               this.setMoveType(2, this.currentMoveDirRight);
            }
         }

         this.updateBasicMovement();
         this.fpEvadeTimer = this.fpEvadeTimer + GameApp.fp_deltatime;
         if (this.fpEvadeTimer > this.fpMaxEvadeTime) {
            this.setAIState(3);
            this.checkEvadeOrAttack();
         }
      }
   }

    public boolean canSeePoint(int[] point, int fpViewW, int fpViewH, int fpBackViewW, int fpBackViewH) {
        int headX = this.fpPos[0];
        int headY = this.collBody.primRough.pmin[1];
        int minX = this.facingRight ? headX : headX - fpViewW;
        int minY = headY - (fpViewH >> 1);
        int maxX = minX + fpViewW;
        int maxY = minY + fpViewH;
        int px = point[0];
        int py = point[1];
        if (px >= minX && px <= maxX && py >= minY && py <= maxY) {
            return true;
        }
        int minX2 = this.facingRight ? headX - fpBackViewW : headX;
        int minY2 = headY - (fpBackViewH >> 1);
        int maxX2 = minX2 + fpBackViewW;
        int maxY2 = minY2 + fpBackViewH;
        return px >= minX2 && px <= maxX2 && py >= minY2 && py <= maxY2;
    }

    protected void checkEvadeOrAttack() {
        if (!this.isSentry) {
            GameLogic gameLogic = game;
            int[] testPoint = GameLogic.player.fpPosClaw;
            if (canSeePoint(testPoint, cfpEvadeViewSizeX, cfpEvadeViewSizeY, cfpEvadeViewSizeX, cfpEvadeViewSizeY)) {
                if ((testPoint[0] < this.fpPos[0]) == (this.fpCurrentMoveSpeed < 0)) {
                    flipMoveDir();
                }
                setAIState(7);
            }
        }
    }

    protected void checkForObstaclesAndHazards() {
        int slope;
        if (!GameApp.crapDevice || (this.fpRandomizer & 3) == (game.gameFrames & 3)) {
            int fpBottomOfRange = this.collBody.primRough.pmax[1] - 16384;
            tempPos[0] = this.fpPos[0] - 524288;
            tempPos[1] = this.fpPos[1] - 262144;
            tempPos2[0] = this.fpPos[0] + 524288;
            tempPos2[1] = fpBottomOfRange;
            clearObstaclesAndHazardsAI();
            this.fpBlockedMarginLeft = 524288;
            this.fpBlockedMarginRight = 524288;
            int ourLeft = this.collBody.primRough.pmin[0];
            int ourRight = this.collBody.primRough.pmax[0];
            int numFound = world.gatherObjectsInAABB(foundObjList, tempPos, tempPos2, 1054);
            for (int i = 0; i < numFound; i++) {
                GameObj obj = foundObjList[i];
                if (obj != this) {
                    boolean blocked = true;
                    boolean danger = false;
                    switch (obj.objClass) {
                        case 0:
                        case 3:
                        case 8:
                        case 14:
                            danger = true;
                            break;
                    }
                    if (obj.objType == 2) {
                        blocked = false;
                        if ((this.fpPos[0] < obj.fpPos[0]) == this.facingRight) {
                            if ((this.fpVel[0] < 0) == (obj.fpVel[0] < 0)) {
                                if ((this.fpPos[0] - obj.fpPos[0] < 0 ? -(this.fpPos[0] - obj.fpPos[0]) : this.fpPos[0] - obj.fpPos[0]) < cfpHumanAvoidRange) {
                                    this.anotherHumanInFront = true;
                                }
                            }
                        }
                    }
                    if (danger) {
                        if (obj.fpMass < 32768 || obj.isSpeedInRange(524288)) {
                            danger = false;
                        } else {
                            tempPos[0] = this.fpPos[0] - obj.fpPos[0];
                            tempPos[1] = this.fpPos[1] - obj.fpPos[1];
                            VecMath.norm2d(tempPos, tempPos);
                            VecMath.norm2d(tempPos2, obj.fpVel);
                            int dot = ((int) ((((long) tempPos[0]) * ((long) tempPos2[0])) >> 16)) + ((int) ((((long) tempPos[1]) * ((long) tempPos2[1])) >> 16));
                            if (dot < 49152) {
                                danger = false;
                            }
                        }
                    }
                    int objLeft = obj.collBody.primRough.pmin[0];
                    int objRight = obj.collBody.primRough.pmax[0];
                    boolean onRight = objRight > ourRight;
                    if (blocked) {
                        if (onRight) {
                            this.blockedRight = true;
                            int x = objLeft - ourRight;
                            if (this.fpBlockedMarginRight < x) {
                                x = this.fpBlockedMarginRight;
                            }
                            this.fpBlockedMarginRight = x;
                            this.fpBlockedMarginRight = this.fpBlockedMarginRight > 0 ? this.fpBlockedMarginRight : 0;
                        } else {
                            this.blockedLeft = true;
                            int x2 = ourLeft - objRight;
                            if (this.fpBlockedMarginLeft < x2) {
                                x2 = this.fpBlockedMarginLeft;
                            }
                            this.fpBlockedMarginLeft = x2;
                            this.fpBlockedMarginLeft = this.fpBlockedMarginLeft > 0 ? this.fpBlockedMarginLeft : 0;
                        }
                    }
                    if (danger) {
                        if (onRight) {
                            this.dangerRight = true;
                        } else {
                            this.dangerLeft = true;
                        }
                    }
                }
            }
            if (this.floorLayer >= 0) {
                TiledLevel tl = GameScreen.tiledLevel;
                if (!this.blockedLeft && ((slope = tl.getFloorGradientBetweenPoints(this.floorLayer, this.fpPos[0], this.fpPos[0] - cfpSlopeScanRange)) < (-cfpMaxUpSlopeGradient) || slope > cfpMaxDownSlopeGradient)) {
                    this.blockedLeft = true;
                    this.fpBlockedMarginLeft = 0;
                }
                if (!this.blockedRight) {
                    int slope2 = tl.getFloorGradientBetweenPoints(this.floorLayer, this.fpPos[0], this.fpPos[0] + cfpSlopeScanRange);
                    if (slope2 < (-cfpMaxUpSlopeGradient) || slope2 > cfpMaxDownSlopeGradient) {
                        this.blockedRight = true;
                        this.fpBlockedMarginRight = 0;
                    }
                }
            }
        }
    }

    protected void clearObstaclesAndHazardsAI() {
        this.blockedLeft = false;
        this.blockedRight = false;
        this.dangerLeft = false;
        this.dangerRight = false;
        this.anotherHumanInFront = false;
    }

    public void setMoveType(int moveType, boolean moveDirRight) {
        this.currentMoveType = moveType;
        this.currentMoveDirRight = moveDirRight;
        switch (moveType) {
            case 0:
                this.fpCurrentMoveSpeed = 0;
                break;
            case 1:
                this.fpCurrentMoveSpeed = moveDirRight ? this.fpWalkSpeed : -this.fpWalkSpeed;
                break;
            case 2:
                this.fpCurrentMoveSpeed = moveDirRight ? this.fpRunSpeed : -this.fpRunSpeed;
                break;
        }
    }

    @Override // com.fgol.game.GameObj
    protected void setAnimStateInternal(int newState) {
        switch (newState) {
            case 1:
            case 9:
                setMoveType(0, this.currentMoveDirRight);
                break;
        }
        super.setAnimStateInternal(newState);
    }

    /* MERGED from vineflower: bytecode fingerprint matches (tools/merge_methods.py) */
   public void flipMoveDir() {
      int var1 = this.currentMoveType;
      boolean var2;
      if (!this.currentMoveDirRight) {
         var2 = true;
      } else {
         var2 = false;
      }

      this.setMoveType(var1, var2);
   }

    protected void updateGroundHeight() {
        this.fpHeightAboveGround = getHeightAboveGround(true, false, false);
        this.floorLayer = world.ghReq.hitFloorLayer;
    }

    protected void updateBasicMovement() {
        int h = this.fpHeightAboveGround;
        if (this.falling) {
            if (this.animState == 7) {
                if (this.fpAnimStateTime > 32768 && h < cfpGroundHeightSnapRange) {
                    this.falling = false;
                    setAnimState(10);
                    resetAllForce();
                    int[] iArr = this.fpVel;
                    this.fpVel[1] = 0;
                    iArr[0] = 0;
                }
            } else if (h < cfpGroundHeightSnapRange) {
                this.falling = false;
                setAnimState(10);
            } else if (h > cfpGroundHeightFallRange && this.animState != 5) {
                setAnimState(5);
            }
        } else if (h > cfpGroundHeightFallRange) {
            this.falling = true;
            if (h > cfpGroundHeightFallAnimRange) {
                setAnimState(5);
            }
        }
        if (!this.falling) {
            if (h > cfpGroundHeightSnapRange) {
                if (this.fpVel[1] >= 0) {
                    int[] iArr2 = this.fpPos;
                    iArr2[1] = iArr2[1] + h;
                    refreshCollision();
                } else {
                    this.fpVel[1] = 0;
                }
            }
            resetAllForce();
            blendToDesiredMoveSpeed();
            if (this.fpVel[0] != 0) {
                this.facingRight = this.fpVel[0] > 0;
            }
            this.collFloor = true;
            if (this.animState == 1 || this.animState == 9 || this.animState == 2 || this.animState == 3 || (this.animState == 10 && checkAnimFinished())) {
                int desiredAnimState = 0;
                switch (this.currentMoveType) {
                    case 0:
                        if (this.blockedLeft && this.blockedRight) {
                            desiredAnimState = 9;
                        } else {
                            desiredAnimState = 1;
                        }
                        break;
                    case 1:
                        desiredAnimState = 2;
                        break;
                    case 2:
                        desiredAnimState = 3;
                        break;
                }
                if (this.animState != desiredAnimState) {
                    setAnimState(desiredAnimState);
                }
            }
        }
    }

    protected void blendToDesiredMoveSpeed() {
        int desiredSpeed = this.fpCurrentMoveSpeed;
        if (this.anotherHumanInFront) {
            desiredSpeed >>= 1;
        }
        int step = (int) ((4194304 * ((long) GameApp.fp_deltatime)) >> 16);
        this.fpVel[0] = GameLogic.moveValue(this.fpVel[0], desiredSpeed, step);
        this.fpVel[1] = 0;
    }

    @Override // com.fgol.game.GameObj
    protected void updateMovement() {
        int dt = GameApp.fp_deltatime;
        if (this.aiState == 4) {
            refreshCollision();
            return;
        }
        if (this.falling) {
            int[] iArr = this.fpVel;
            iArr[1] = iArr[1] + ((int) ((((long) cfpGravity) * ((long) dt)) >> 16));
            applyDrag();
        }
        super.updateMovement();
    }

    @Override // com.fgol.game.GameObj
    public boolean canBeGrabbed() {
        switch (this.aiState) {
            case 2:
            case 3:
            case 5:
            case 7:
            case 8:
                return true;
            case 4:
            case 6:
            default:
                return false;
        }
    }

    @Override // com.fgol.game.GameObj
    public void processCollDamage() {
        super.processCollDamage();
        if (!this.deleted) {
            boolean vertSquash = this.collFloor && this.collAbove;
            boolean horizSquash = this.collFlingLeft && this.collFlingRight;
            if (this.gotDeepCollision) {
                horizSquash = true;
            }
            if (this.aiState != 6) {
                if (vertSquash || horizSquash || this.collCrush || this.collFastFloor) {
                    MissionManager.get().onAction(0, this, this.fpPos[0], this.fpPos[1]);
                    game.updateComboChain(this.pointsForKilling);
                    GameLogic gameLogic = game;
                    GameLogic.player.awardPointsAndSpawnEnergyBall(this.pointsForKilling, 0, this.fpPos, true, true, true);
                    checkSpawnRandomHealth();
                    if (horizSquash || this.collCrush || this.collFastFloor) {
                        GameScreen.effects.create(19, 1, this.fpPos, horizSquash ? 65536 : 32768);
                        GameSoundManager.sfxPlayObject(this, 6);
                        checkSpawnCrystal(false);
                        notifyDied(0);
                        requestDelete();
                    } else if (!this.onScreen) {
                        forceCull();
                    } else {
                        this.causeOfDeath = 1;
                        setAIState(6);
                    }
                } else if (this.collFlingLeft || this.collFlingRight) {
                    this.falling = true;
                    setAnimState(7);
                } else if (this.collFloor && this.aiState == 5) {
                    setAIState(3);
                    setAnimState(10);
                    this.falling = false;
                }
            }
            this.collFloor = false;
            this.collFastFloor = false;
            this.collAbove = false;
            this.collFlingLeft = false;
            this.collFlingRight = false;
            this.collCrush = false;
        }
    }

    @Override // com.fgol.game.GameObj
    public void inflictCollDamage(int damage) {
        if (!isBeingAbducted() && this.aiState != 6) {
            if (damage > cfpMinKillImpact || this.gotDeepCollision) {
                GameScreen.effects.create(18, 1, this.fpPos, 65536);
                GameSoundManager.sfxPlayObject(this, 6);
                MissionManager.get().onAction(0, this, this.fpPos[0], this.fpPos[1]);
                game.updateComboChain(this.pointsForKilling);
                GameLogic gameLogic = game;
                GameLogic.player.awardPointsAndSpawnEnergyBall(this.pointsForKilling, 0, this.fpPos, true, true, true);
                checkSpawnRandomHealth();
                checkSpawnCrystal(false);
                notifyDied(0);
                requestDelete();
            }
        }
    }

    @Override // com.fgol.game.GameObj
    public void inflictPointDamage(int damage, boolean bulletHit, boolean heliBladeHit, boolean explosionHit, int[] fpHitPos) {
        if (this.aiState != 6) {
            if (isBeingAbducted()) {
                GameLogic gameLogic = game;
                GameLogic.player.abductAbort();
            }
            GameScreen.effects.create(18, 1, this.fpPos, 65536);
            GameSoundManager.sfxPlayObject(this, 6);
            GameSoundManager.playShipVox(166, false);
            MissionManager.get().onAction(0, this, this.fpPos[0], this.fpPos[1]);
            game.updateComboChain(this.pointsForKilling);
            GameLogic gameLogic2 = game;
            GameLogic.player.awardPointsAndSpawnEnergyBall(this.pointsForKilling, 0, this.fpPos, true, true, true);
            checkSpawnRandomHealth();
            if (heliBladeHit && (this.aiState == 5 || this.aiState == 4)) {
                MissionManager.get().grantMission(37);
            }
            checkSpawnCrystal(false);
            notifyDied(0);
            requestDelete();
        }
    }

    @Override // com.fgol.game.GameObj
    public void notifyCollision(GameObj hitObj, CollContactPair pair) {
        boolean flip = pair.objs[1] == this;
        if (flip) {
            tempPos[0] = -pair.fpNormal[0];
            tempPos[1] = -pair.fpNormal[1];
        } else {
            tempPos[0] = pair.fpNormal[0];
            tempPos[1] = pair.fpNormal[1];
        }
        if (tempPos[1] < cfpApproxNormalUp) {
            this.collFloor = true;
            GameLogic gameLogic = game;
            if (GameLogic.player.grabbedObj != this && !isSpeedInRange(cfpFastFloorSquashSpeed)) {
                this.collFastFloor = true;
                return;
            }
            return;
        }
        if (hitObj != null) {
            if (this.isAbductionTarget) {
                GameLogic gameLogic2 = game;
                if (hitObj == GameLogic.player) {
                    GameLogic gameLogic3 = game;
                    if (GameLogic.player.grabbedObj == this) {
                        return;
                    }
                }
            }
            if (hitObj.objType == 4 && hitObj.fpMass > cfpMinSquashMass) {
                if (tempPos[1] > cfpApproxNormalDown) {
                    this.collAbove = true;
                }
            } else if (hitObj.objType == 1 && tempPos[1] > cfpStrictNormalDown && pair.fpContactDepth > cfpMinPlayerSquashDepth) {
                this.collAbove = true;
            }
            if (hitObj.objType == 4 || hitObj.objType == 1) {
                if (tempPos[0] < cfpApproxNormalLeft && hitObj.fpVel[0] < -524288) {
                    this.collFlingLeft = true;
                    if (hitObj.fpMass > cfpEasyCrushMass) {
                        this.collCrush = true;
                        return;
                    }
                    return;
                }
                if (tempPos[0] > cfpApproxNormalRight && hitObj.fpVel[0] > 524288) {
                    this.collFlingRight = true;
                    if (hitObj.fpMass > cfpEasyCrushMass) {
                        this.collCrush = true;
                    }
                }
            }
        }
    }

    public void updateAbductionGlow() {
        if (this.isAbductionTarget) {
            this.fpAbductionGlowPhase += (int) ((((long) GameApp.fp_deltatime) * ((long) cfpAbductionGlowWibbleRate)) >> 16);
            this.fpAbductionGlowPhase &= 65535;
            this.fpAbductionGlowFactor = FixedPoint.sinLut(this.fpAbductionGlowPhase << 8);
        }
    }

    /* MERGED from vineflower: bytecode fingerprint matches (tools/merge_methods.py) */
   @Override
   public void paint(fgolGraphics var1) {
      int var4 = -16777216;
      TiledLevel.worldToScreenPos(tempPos, this.fpPos);
      this.fixSpriteFloorPos(tempPos);
      int var2;
      if (this.isElite) {
         var2 = -4194304;
      } else {
         var2 = 0;
      }

      AnimSprite var7 = this.animSprite;
      boolean var6;
      if (!this.facingRight) {
         var6 = true;
      } else {
         var6 = false;
      }

      var7.flipped = var6;
      this.animSprite.fpRot = this.fpRot;
      this.animSprite.fpScale = (int)((long)this.fpScale * TiledLevel.fpCameraZoomScale >> 16);
      var7 = this.animSprite;
      int var5 = this.tintColor;
      int var3;
      if (this.fpFadeAlpha >= 65536) {
         var3 = -16777216;
      } else {
         var3 = this.fpFadeAlpha * 255 >> 16 << 24;
      }

      var7.tintColor = var3 | var5;
      this.animSprite.blendMode = 0;
      if (!this.isAbductionTarget) {
         this.animSprite.paint(var1, tempPos[0], tempPos[1]);
         if (var2 != 0) {
            drawTintedOverlay(var1, this.animSprite, tempPos, var2);
         }
      }

      if (this.isAbductionTarget) {
         this.animSprite.fpScale = (int)((long)this.animSprite.fpScale * ((this.fpAbductionGlowFactor >> 3) + 65536) >> 16);
         this.animSprite.tintColor = this.abductionGlowColor | 0xFF000000;
         this.animSprite.blendMode = 1;
         this.animSprite.paint(var1, tempPos[0], tempPos[1]);
         this.animSprite.fpScale = (int)(this.animSprite.fpScale * 73728L >> 16);
         this.animSprite.paint(var1, tempPos[0], tempPos[1]);
         this.animSprite.fpScale = (int)((long)this.fpScale * TiledLevel.fpCameraZoomScale >> 16);
         var7 = this.animSprite;
         var5 = this.tintColor;
         if (this.fpFadeAlpha >= 65536) {
            var3 = var4;
         } else {
            var3 = this.fpFadeAlpha * 255 >> 16 << 24;
         }

         var7.tintColor = var3 | var5;
         this.animSprite.blendMode = 0;
         this.animSprite.paint(var1, tempPos[0], tempPos[1]);
         if (var2 != 0) {
            drawTintedOverlay(var1, this.animSprite, tempPos, var2);
         }

         if (this.shouldDrawAbductionCursor()) {
            this.paintAbductionCursor(var1);
         }
      }

      this.checkAndPaintKillCursor(var1);
   }

    protected void fixSpriteFloorPos(int[] out) {
        int h0;
        int h1;
        ImageSequence gfxBase = AnimData.animSets[this.animSet][0];
        ImageSequence gfxCurr = this.animSprite.gfx;
        if (gfxBase != gfxCurr && (h0 = gfxBase.getRectHeight(0)) != (h1 = gfxCurr.getRectHeight(this.animSprite.frame))) {
            int diff = h1 - h0;
            out[1] = out[1] - (((int) ((((long) diff) * ((long) TiledLevel.fpCameraZoomScale)) >> 16)) >> 1);
        }
    }

    void paintAbductionCursor(fgolGraphics g) {
        AnimSprite.resetTintColor(g);
        tempPos[0] = this.fpPos[0];
        tempPos[1] = this.collBody.primRough.pmin[1] - cfpAbductArrowBobbingRange;
        int[] iArr = tempPos;
        iArr[1] = iArr[1] - ((int) ((((long) cfpAbductArrowBobbingRange) * ((long) this.fpAbductionGlowFactor)) >> 16));
        TiledLevel.worldToScreenPos(tempPos, tempPos);
        ImageSequence gfx = GameScreen.gfxAbductionArrow;
        g.setBlendMode(1);
        gfx.drawImageScaled(g, 0, tempPos[0], tempPos[1] - gfx.getRectHeight(0), TiledLevel.fpCameraZoomScale, 0);
        AnimSprite.lastBlendMode = 1;
    }

    @Override // com.fgol.game.GameObj
    public void notifyAbductKill() {
        if (!this.isAbductionTarget) {
            GameSoundManager.sfxPlayObject(this, 6);
        }
        int points = this.pointsForAbducting;
        int health = this.fpHealthForAbducting;
        MissionManager.get().onAction(1, this, this.fpPos[0], this.fpPos[1]);
        checkSpawnCrystal(true);
        GameLogic gameLogic = game;
        GameLogic.player.awardPointsAndSpawnEnergyBall(points, 0, this.fpPos, true, true, true);
        GameLogic gameLogic2 = game;
        GameLogic.player.awardHealth(health, true);
        notifyDied(2);
        requestDelete();
    }

    public boolean shouldDrawAbductionCursor() {
        return (!this.isAbductionTarget || this.aiState == 4 || this.aiState == 6) ? false : true;
    }

    @Override // com.fgol.game.GameObj
    public void getSpriteExtents(int[] out) {
        super.getSpriteExtents(out);
        if (shouldDrawAbductionCursor()) {
            ImageSequence gfx = GameScreen.gfxAbductionArrow;
            tempPos[0] = this.fpPos[0];
            tempPos[1] = (this.collBody.primRough.pmin[1] - (cfpAbductArrowBobbingRange << 1)) - 262144;
            addSpriteExtents(out, gfx, 0, tempPos, 0, this.fpScale);
        }
    }

    @Override // com.fgol.game.GameObj
    public void setAbductionTarget(int _abductType) {
        super.setAbductionTarget(_abductType);
        this.pointsForAbducting = this.pointsForKilling << 1;
        this.fpHealthForAbducting = this.fpHealthForKilling;
        this.fpHealthForKilling = 0;
    }

    public void notifyDied(int cause) {
    }

    public void checkSpawnCrystal(boolean isAbduction) {
        boolean canSpawn = true;
        if (this.isAbductionTarget && !this.isTempAbductionTarget && !isAbduction) {
            canSpawn = false;
        }
        if (canSpawn) {
            checkSpawnRandomCrystal();
        }
    }

    public void checkSpawnRandomHealth() {
        if (ObjPowerUp.numHealthActive == 0 && GameLogic.randRange(0, 99) < this.healthPerc) {
            ObjPowerUp.spawn(this.fpPos, 4, 1966080);
        }
    }

    /* MERGED from vineflower: bytecode fingerprint matches (tools/merge_methods.py) */
   @Override
   public void saveState(DataOutputStream var1) throws IOException {
      byte var3 = 1;
      super.saveState(var1);
      byte var2;
      if (this.isMale) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      var1.writeInt(this.fpAIWanderXMin);
      var1.writeInt(this.fpAIWanderXMax);
      if (this.wanderDirRight) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      var1.writeInt(this.fpCurrentMoveSpeed);
      var1.writeInt(this.currentMoveType);
      if (this.currentMoveDirRight) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      var1.writeInt(this.fpWalkSpeed);
      var1.writeInt(this.fpRunSpeed);
      if (this.falling) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      var1.writeInt(this.fpEvadeTimer);
      var1.writeInt(this.fpMaxEvadeTime);
      var1.writeInt(this.fpHeightAboveGround);
      var1.writeInt(this.floorLayer);
      var1.writeInt(this.pointsForKilling);
      var1.writeInt(this.pointsForAbducting);
      var1.writeInt(this.fpHealthForKilling);
      var1.writeInt(this.fpHealthForAbducting);
      var1.writeInt(this.healthPerc);
      var1.writeInt(this.causeOfDeath);
      var1.writeInt(this.fpRandomizer);
      if (this.blockedLeft) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      if (this.blockedRight) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      if (this.dangerLeft) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      if (this.dangerRight) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      if (this.anotherHumanInFront) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      var1.writeInt(this.fpBlockedMarginLeft);
      var1.writeInt(this.fpBlockedMarginRight);
      var1.writeInt(this.fpBlockAvoidRange);
      var1.writeInt(this.fpStuckTime);
      var1.writeInt(this.fpForcedStopTimer);
      if (this.isElite) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      if (this.isSentry) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      GameApp.outputStreamWriteIntArray(var1, this.releasePos);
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
        this.isMale = inputStream.readInt() != 0;
        this.fpAIWanderXMin = inputStream.readInt();
        this.fpAIWanderXMax = inputStream.readInt();
        this.wanderDirRight = inputStream.readInt() != 0;
        this.fpCurrentMoveSpeed = inputStream.readInt();
        this.currentMoveType = inputStream.readInt();
        this.currentMoveDirRight = inputStream.readInt() != 0;
        this.fpWalkSpeed = inputStream.readInt();
        this.fpRunSpeed = inputStream.readInt();
        this.falling = inputStream.readInt() != 0;
        this.fpEvadeTimer = inputStream.readInt();
        this.fpMaxEvadeTime = inputStream.readInt();
        this.fpHeightAboveGround = inputStream.readInt();
        this.floorLayer = inputStream.readInt();
        this.pointsForKilling = inputStream.readInt();
        this.pointsForAbducting = inputStream.readInt();
        this.fpHealthForKilling = inputStream.readInt();
        this.fpHealthForAbducting = inputStream.readInt();
        this.healthPerc = inputStream.readInt();
        this.causeOfDeath = inputStream.readInt();
        this.fpRandomizer = inputStream.readInt();
        this.blockedLeft = inputStream.readInt() != 0;
        this.blockedRight = inputStream.readInt() != 0;
        this.dangerLeft = inputStream.readInt() != 0;
        this.dangerRight = inputStream.readInt() != 0;
        this.anotherHumanInFront = inputStream.readInt() != 0;
        this.fpBlockedMarginLeft = inputStream.readInt();
        this.fpBlockedMarginRight = inputStream.readInt();
        this.fpBlockAvoidRange = inputStream.readInt();
        this.fpStuckTime = inputStream.readInt();
        this.fpForcedStopTimer = inputStream.readInt();
        this.isElite = inputStream.readInt() != 0;
        this.isSentry = inputStream.readInt() != 0;
        GameApp.inputStreamReadIntArray(inputStream, this.releasePos);
        if (inputStream.readInt() != 0) {
            this.collBody.initInstance(getCollData(), this);
        }
    }
}
