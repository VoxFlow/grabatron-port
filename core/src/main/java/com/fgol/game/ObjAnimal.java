package com.fgol.game;

import com.fgol.lib.gfx.ImageSequence;
import com.fgol.lib.sys.FixedPoint;
import com.fgol.lib.sys.VecMath;
import com.fgol.platform.graphics.fgolGraphics;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public abstract class ObjAnimal extends GameObj {
    public static final int cCollideMask = -5;
    public static final int cDefaultHealthPerc = 1;
    public static final int cPointsAbductDefault = 125;
    public static final int cPointsDefault = 25;
    public static final int cfpHealthDefault = 131072;
    public static final int eDeathBurned = 1;
    public static final int eDeathCrushed = 0;
    public static final int eDeathNone = -1;
    public static final int eMoveIdle = 0;
    public static final int eMoveRun = 2;
    public static final int eMoveWalk = 1;
    public static final int eNumMoveTypes = 3;
    public boolean anotherAnimalInFront;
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
    public int fpHealthForAbducting;
    public int fpHealthForKilling;
    public int fpHeightAboveGround;
    public int fpMaxEvadeTime;
    public int fpRandomizer;
    public int fpRunSpeed;
    public int fpWalkSpeed;
    public int healthPerc;
    public int pointsForAbducting;
    public int pointsForKilling;
    public boolean standingOnObject;
    public boolean wanderDirRight;
    public static final int cfpAnimalMass = FixedPoint.stringToFP("0.06");
    public static final int cfpDropVelScale = FixedPoint.stringToFP("1.0");
    public static final int cfpGroundHeightFallRange = FixedPoint.stringToFP("0.5");
    public static final int cfpGroundHeightFallAnimRange = FixedPoint.stringToFP("2.0");
    public static final int cfpGroundHeightSnapRange = FixedPoint.stringToFP("0.125");
    public static final int cfpEvadeViewSizeX = FixedPoint.stringToFP("20");
    public static final int cfpEvadeViewSizeY = FixedPoint.stringToFP("20");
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
    public static final int cfpAnimalAvoidRange = FixedPoint.stringToFP("1");
    public static final int cfpBlockAvoidRangeMin = FixedPoint.stringToFP("2");
    public static final int cfpBlockAvoidRangeMax = FixedPoint.stringToFP("5");
    public static final int cfpEvadeTimeMin = FixedPoint.stringToFP("4");
    public static final int cfpEvadeTimeMax = FixedPoint.stringToFP("7");
    public static final int cfpAnimalScaleMin = FixedPoint.stringToFP("0.8");
    public static final int cfpAnimScaleMax = FixedPoint.stringToFP("1.1");
    public static final int cfpSlopeScanRange = FixedPoint.stringToFP("4");
    public static final int cfpMaxDownSlopeGradient = FixedPoint.stringToFP("1.0");
    public static final int cfpMaxUpSlopeGradient = FixedPoint.stringToFP("0.9");
    public static final int cfpGravity = FixedPoint.stringToFP("30");
    public static final int cfpHealthAbductDefault = FixedPoint.stringToFP("20");
    public int[] releasePos = new int[2];
    protected int[] rectView = new int[4];

    public ObjAnimal() {
        this.collBody = new CollBody();
    }

    @Override // com.fgol.game.GameObj
    public void reset() {
        super.reset();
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
        this.pointsForKilling = 25;
        this.pointsForAbducting = 25;
        this.fpHealthForKilling = 131072;
        this.fpHealthForAbducting = 0;
        this.healthPerc = 0;
        this.causeOfDeath = -1;
        this.blockedLeft = false;
        this.blockedRight = false;
        this.dangerLeft = false;
        this.dangerRight = false;
        this.anotherAnimalInFront = false;
        this.fpBlockedMarginLeft = 0;
        this.fpBlockedMarginRight = 0;
        this.fpBlockAvoidRange = 0;
        this.standingOnObject = false;
        this.releasePos[0] = -1;
        this.releasePos[1] = -1;
    }

    @Override // com.fgol.game.GameObj
    public boolean isAnimal() {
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

    protected void initAnimalCommon(int initAnimSet, int initAnimState, int initAIState, int initPoints, int initHealth, int initWanderRange, int initWalkSpeed, int initRunSpeed, int initAbductType) {
        this.objType = 2;
        this.animSet = initAnimSet;
        this.animState = 0;
        this.fpMass = cfpAnimalMass;
        this.material = 1;
        this.fpRandomizer = GameLogic.randRange(0, 65536);
        this.fpScale = GameLogic.randRange(cfpAnimalScaleMin, cfpAnimScaleMax);
        this.collideType = 3;
        this.collideTypeFlags = -5;
        this.canRotate = false;
        this.canRest = false;
        this.pointsForKilling = initPoints;
        this.fpHealthForKilling = initHealth;
        this.healthPerc = 1;
        this.collBody.initInstance(getCollData(), this);
        setAnimState(initAnimState);
        initExtents(false);
        snapToGround(true, false, true);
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
        this.grabPriority = initAbductType == -1 ? 1 : 6;
        if (game.isForcedAbductionEnabled(this.objClass)) {
            setTempAbductable(true);
        }
    }

    @Override // com.fgol.game.GameObj
    protected void aiGotoStateWander() {
        setMoveType(1, this.facingRight);
        setAnimState(2);
    }

    /* MERGED from vineflower: bytecode fingerprint matches (tools/merge_methods.py) */
   @Override
   protected void aiUpdateStateWander() {
      boolean var3 = true;
      boolean var5 = false;
      boolean var4 = false;
      boolean var2 = false;
      if (this.falling) {
         this.updateBasicMovement();
      } else {
         this.checkForObstaclesAndHazards();
         boolean var1;
         if ((this.fpPos[0] >= this.fpAIWanderXMin || this.fpCurrentMoveSpeed >= 0) && (this.fpPos[0] <= this.fpAIWanderXMax || this.fpCurrentMoveSpeed <= 0)) {
            var1 = false;
         } else {
            var1 = true;
         }

         if ((this.blockedLeft || this.dangerLeft) && (this.blockedRight || this.dangerRight)) {
            if (this.fpBlockedMarginLeft <= this.fpBlockAvoidRange && this.fpBlockedMarginRight <= this.fpBlockAvoidRange) {
               this.setMoveType(0, this.facingRight);
            } else if (this.currentMoveDirRight && this.fpBlockedMarginRight <= this.fpBlockAvoidRange
               || !this.currentMoveDirRight && this.fpBlockedMarginLeft <= this.fpBlockAvoidRange) {
               if (!this.currentMoveDirRight) {
                  var2 = true;
               }

               this.setMoveType(1, var2);
            }
         } else if (this.standingOnObject) {
            this.setMoveType(0, this.facingRight);
         } else if (!this.dangerLeft && !this.dangerRight) {
            if ((!this.blockedLeft || this.currentMoveDirRight) && (!this.blockedRight || !this.currentMoveDirRight)) {
               if (!var1) {
                  if (this.currentMoveType == 0) {
                     this.setMoveType(1, this.currentMoveDirRight);
                  }
               } else if (!this.currentMoveDirRight && !this.dangerRight && !this.blockedRight
                  || this.currentMoveDirRight && !this.dangerLeft && !this.blockedLeft) {
                  var2 = var4;
                  if (!this.currentMoveDirRight) {
                     var2 = true;
                  }

                  this.setMoveType(1, var2);
               }
            } else {
               var2 = var5;
               if (!this.currentMoveDirRight) {
                  var2 = true;
               }

               this.setMoveType(1, var2);
            }
         } else {
            if (!this.currentMoveDirRight) {
               var2 = var3;
            } else {
               var2 = false;
            }

            this.setMoveType(2, var2);
            this.setAIState(7);
         }

         this.updateBasicMovement();
         this.checkEvade();
      }
   }

    @Override // com.fgol.game.GameObj
    protected void aiGotoStateGrabbed() {
        setAnimState(4);
        int[] iArr = this.fpVel;
        this.fpVel[1] = 0;
        iArr[0] = 0;
    }

    @Override // com.fgol.game.GameObj
    protected void aiGotoStateDropped() {
        setAnimState(5);
        this.falling = true;
        if (game.fpSwipeSpeed > 655360) {
            int[] iArr = this.fpVel;
            GameLogic gameLogic = game;
            int i = GameLogic.player.fpVelClaw[0];
            GameLogic gameLogic2 = game;
            iArr[0] = i - GameLogic.player.fpVel[0];
            int[] iArr2 = this.fpVel;
            GameLogic gameLogic3 = game;
            int i2 = GameLogic.player.fpVelClaw[1];
            GameLogic gameLogic4 = game;
            iArr2[1] = i2 - GameLogic.player.fpVel[1];
            this.fpVel[0] = (int) ((((long) this.fpVel[0]) * ((long) (65536 - cfpSwipeBlend))) >> 16);
            this.fpVel[1] = (int) ((((long) this.fpVel[1]) * ((long) (65536 - cfpSwipeBlend))) >> 16);
            this.fpVel[0] = this.fpVel[0] + ((int) ((((long) game.fpSwipeVel[0]) * ((long) cfpSwipeBlend)) >> 16));
            this.fpVel[1] = this.fpVel[1] + ((int) ((((long) game.fpSwipeVel[1]) * ((long) cfpSwipeBlend)) >> 16));
            int[] iArr3 = this.fpVel;
            int i3 = this.fpVel[0];
            GameLogic gameLogic5 = game;
            iArr3[0] = i3 + GameLogic.player.fpVel[0];
            int[] iArr4 = this.fpVel;
            int i4 = this.fpVel[1];
            GameLogic gameLogic6 = game;
            iArr4[1] = i4 + GameLogic.player.fpVel[1];
        } else {
            int[] iArr5 = this.fpVel;
            GameLogic gameLogic7 = game;
            iArr5[0] = (int) ((((long) GameLogic.player.fpVelClaw[0]) * ((long) cfpDropVelScale)) >> 16);
            int[] iArr6 = this.fpVel;
            GameLogic gameLogic8 = game;
            iArr6[1] = (int) ((((long) GameLogic.player.fpVelClaw[1]) * ((long) cfpDropVelScale)) >> 16);
        }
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
      boolean var1 = true;
      boolean var2 = true;
      this.checkForObstaclesAndHazards();
      if ((this.blockedLeft || this.dangerLeft) && (this.blockedRight || this.dangerRight)) {
         if (this.fpBlockedMarginLeft <= this.fpBlockAvoidRange && this.fpBlockedMarginRight <= this.fpBlockAvoidRange) {
            this.setMoveType(0, this.currentMoveDirRight);
         } else if (this.currentMoveDirRight && this.fpBlockedMarginRight <= this.fpBlockAvoidRange
            || !this.currentMoveDirRight && this.fpBlockedMarginLeft <= this.fpBlockAvoidRange) {
            if (!this.currentMoveDirRight) {
               var1 = var2;
            } else {
               var1 = false;
            }

            this.setMoveType(2, var1);
         }
      } else if (this.standingOnObject) {
         this.setMoveType(0, this.facingRight);
      } else if ((this.dangerLeft || this.blockedLeft) && !this.currentMoveDirRight || (this.dangerRight || this.blockedRight) && this.currentMoveDirRight) {
         if (this.currentMoveDirRight) {
            var1 = false;
         }

         this.setMoveType(2, var1);
      } else if (this.currentMoveType == 0) {
         this.setMoveType(2, this.currentMoveDirRight);
      }

      this.updateBasicMovement();
      this.fpEvadeTimer = this.fpEvadeTimer + GameApp.fp_deltatime;
      if (this.fpEvadeTimer > this.fpMaxEvadeTime) {
         this.setAIState(3);
         this.checkEvade();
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

    protected void checkEvade() {
        GameLogic gameLogic = game;
        int[] testPoint = GameLogic.player.fpPosClaw;
        if (canSeePoint(testPoint, cfpEvadeViewSizeX, cfpEvadeViewSizeY, cfpEvadeViewSizeX, cfpEvadeViewSizeY)) {
            if ((testPoint[0] < this.fpPos[0]) == (this.fpCurrentMoveSpeed < 0)) {
                flipMoveDir();
            }
            setAIState(7);
        }
    }

    protected void checkForObstaclesAndHazards() {
        int slope;
        if (!GameApp.crapDevice || (this.fpRandomizer & 3) == (game.gameFrames & 3)) {
            tempPos[0] = this.fpPos[0] - 524288;
            tempPos[1] = this.fpPos[1] - 262144;
            tempPos2[0] = this.fpPos[0] + 524288;
            tempPos2[1] = this.fpPos[1] + 262144;
            clearObstaclesAndHazardsAI();
            this.fpBlockedMarginLeft = 524288;
            this.fpBlockedMarginRight = 524288;
            int ourLeft = this.collBody.primRough.pmin[0];
            int ourRight = this.collBody.primRough.pmax[0];
            int numFound = world.gatherObjectsInAABB(foundObjList, tempPos, tempPos2, 30);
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
                                if ((this.fpPos[0] - obj.fpPos[0] < 0 ? -(this.fpPos[0] - obj.fpPos[0]) : this.fpPos[0] - obj.fpPos[0]) < cfpAnimalAvoidRange) {
                                    this.anotherAnimalInFront = true;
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
        this.anotherAnimalInFront = false;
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
        this.fpHeightAboveGround = getHeightAboveGround(true, false, true);
        this.floorLayer = world.ghReq.hitFloorLayer;
        this.standingOnObject = world.ghReq.hitObj != null;
    }

    protected void updateBasicMovement() {
        int h = this.fpHeightAboveGround;
        if (this.falling) {
            this.fpRot = 0;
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
            this.fpRot = 0;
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
            blendRotToFloorNormal(4194304, 2097152);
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
                        desiredAnimState = 1;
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
        if (this.anotherAnimalInFront) {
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
            if (vertSquash || horizSquash || this.collCrush || this.collFastFloor) {
                MissionManager.get().onAction(0, this, this.fpPos[0], this.fpPos[1]);
                game.updateComboChain(this.pointsForKilling);
                GameLogic gameLogic = game;
                GameLogic.player.awardPointsAndSpawnEnergyBall(this.pointsForKilling, 0, this.fpPos, true, true, true);
                checkSpawnRandomHealth();
                if (!horizSquash && !this.collCrush && !this.onScreen) {
                    forceCull();
                } else {
                    int size = horizSquash ? 65536 : 32768;
                    if (this.objClass == 19 && !vertSquash) {
                        size <<= 1;
                    }
                    GameScreen.effects.create(vertSquash ? 19 : 18, 1, this.fpPos, size);
                    GameSoundManager.sfxPlayObject(this, 6);
                    checkSpawnCrystal(false);
                    requestDelete();
                }
            } else if (this.collFlingLeft || this.collFlingRight) {
                this.falling = true;
                setAnimState(7);
            } else if (this.collFloor && this.aiState == 5) {
                setAIState(3);
                setAnimState(10);
                this.falling = false;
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
                int bloodSize = this.objClass == 19 ? 131072 : 65536;
                GameScreen.effects.create(18, 1, this.fpPos, bloodSize);
                GameSoundManager.sfxPlayObject(this, 6);
                MissionManager.get().onAction(0, this, this.fpPos[0], this.fpPos[1]);
                game.updateComboChain(this.pointsForKilling);
                GameLogic gameLogic = game;
                GameLogic.player.awardPointsAndSpawnEnergyBall(this.pointsForKilling, 0, this.fpPos, true, true, true);
                checkSpawnRandomHealth();
                checkSpawnCrystal(false);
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
            int bloodSize = this.objClass == 19 ? 131072 : 65536;
            GameScreen.effects.create(18, 1, this.fpPos, bloodSize);
            GameSoundManager.sfxPlayObject(this, 6);
            MissionManager.get().onAction(0, this, this.fpPos[0], this.fpPos[1]);
            game.updateComboChain(this.pointsForKilling);
            GameLogic gameLogic2 = game;
            GameLogic.player.awardPointsAndSpawnEnergyBall(this.pointsForKilling, 0, this.fpPos, true, true, true);
            checkSpawnRandomHealth();
            if (heliBladeHit && (this.aiState == 5 || this.aiState == 4)) {
                MissionManager.get().grantMission(37);
            }
            checkSpawnCrystal(false);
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

    @Override // com.fgol.game.GameObj
    public void paint(fgolGraphics g) {
        super.paint(g);
        if (this.isAbductionTarget) {
            TiledLevel.worldToScreenPos(tempPos, this.fpPos);
            this.animSprite.fpScale = (int) ((((long) this.animSprite.fpScale) * ((long) ((this.fpAbductionGlowFactor >> 3) + 65536))) >> 16);
            this.animSprite.tintColor = this.abductionGlowColor | (-16777216);
            this.animSprite.blendMode = 1;
            this.animSprite.paint(g, tempPos[0], tempPos[1]);
            this.animSprite.fpScale = (int) ((((long) this.animSprite.fpScale) * 73728) >> 16);
            this.animSprite.paint(g, tempPos[0], tempPos[1]);
            this.animSprite.fpScale = (int) ((((long) this.fpScale) * ((long) TiledLevel.fpCameraZoomScale)) >> 16);
            this.animSprite.tintColor = (this.fpFadeAlpha < 65536 ? ((this.fpFadeAlpha * 255) >> 16) << 24 : -16777216) | this.tintColor;
            this.animSprite.blendMode = 0;
            this.animSprite.paint(g, tempPos[0], tempPos[1]);
            if (shouldDrawAbductionCursor()) {
                paintAbductionCursor(g);
            }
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
        GameLogic gameLogic = game;
        GameLogic.player.awardPointsAndSpawnEnergyBall(points, 0, this.fpPos, true, true, true);
        GameLogic gameLogic2 = game;
        GameLogic.player.awardHealth(health, true);
        checkSpawnCrystal(true);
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

    @Override // com.fgol.game.GameObj
    public void enableTempAbductable() {
        this.pointsForKilling = 125;
        this.fpHealthForKilling = cfpHealthAbductDefault;
        this.grabPriority = 6;
        setAbductionTarget(0);
    }

    @Override // com.fgol.game.GameObj
    public void disableTempAbductable() {
        this.pointsForKilling = 25;
        this.fpHealthForKilling = 131072;
        this.grabPriority = 1;
    }

    /* MERGED from vineflower: bytecode fingerprint matches (tools/merge_methods.py) */
   @Override
   public void saveState(DataOutputStream var1) throws IOException {
      byte var3 = 1;
      super.saveState(var1);
      var1.writeInt(this.fpAIWanderXMin);
      var1.writeInt(this.fpAIWanderXMax);
      byte var2;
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
      if (this.anotherAnimalInFront) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      var1.writeInt(this.fpBlockedMarginLeft);
      var1.writeInt(this.fpBlockedMarginRight);
      var1.writeInt(this.fpBlockAvoidRange);
      if (this.standingOnObject) {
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
        this.causeOfDeath = inputStream.readInt();
        this.fpRandomizer = inputStream.readInt();
        this.blockedLeft = inputStream.readInt() != 0;
        this.blockedRight = inputStream.readInt() != 0;
        this.dangerLeft = inputStream.readInt() != 0;
        this.dangerRight = inputStream.readInt() != 0;
        this.anotherAnimalInFront = inputStream.readInt() != 0;
        this.fpBlockedMarginLeft = inputStream.readInt();
        this.fpBlockedMarginRight = inputStream.readInt();
        this.fpBlockAvoidRange = inputStream.readInt();
        this.standingOnObject = inputStream.readInt() != 0;
        GameApp.inputStreamReadIntArray(inputStream, this.releasePos);
        if (inputStream.readInt() != 0) {
            this.collBody.initInstance(getCollData(), this);
        }
    }
}
