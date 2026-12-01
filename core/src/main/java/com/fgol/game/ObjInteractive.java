package com.fgol.game;

import com.fgol.lib.sys.FixedPoint;
import com.fgol.lib.sys.VecMath;
import com.fgol.platform.graphics.fgolGraphics;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class ObjInteractive extends GameObj {
    public static final int REMOVEeTypeMineTest = 0;
    public static final int cNumFuelTruckWheels = 5;
    public static final int cfpFireSpawnRate = 655360;
    public static final int cfpFireSpawnTime = 6553;
    public static final int cfpOnFireTimeMax = 196608;
    public static final int cfpOnFireTimeMin = 131072;
    public static final int cfpRandomHealthAmount = 3276800;
    public static final int eFlagCanRotate = 1;
    public static final int eFlagHasDamageStates = 2;
    public static final int eFlagIsAttachedSign = 4;
    public static final int eFlagIsBoulder = 256;
    public static final int eFlagIsNeonSign = 8;
    public static final int eFlagIsVehicle = 128;
    public static final int eFlagNoRandomFlip = 16;
    public static final int eFlagSpawnAtRest = 32;
    public static final int eFlagSpawnAtRestLate = 64;
    public static final int eNumTypes = 37;
    public static final int eParamAnimSet = 0;
    public static final int eParamAwardPoints = 1;
    public static final int eParamDropHealthPerc = 2;
    public static final int eParamFlags = 10;
    public static final int eParamHitPointsChangeState = 6;
    public static final int eParamHitPointsDestroy = 7;
    public static final int eParamMass = 3;
    public static final int eParamMaterial = 8;
    public static final int eParamScaleMax = 5;
    public static final int eParamScaleMin = 4;
    public static final int eParamVehicleDebrisType = 9;
    public static final int eTypeA51Crate = 36;
    public static final int eTypeA51ReactorVessel = 35;
    public static final int eTypeArmyCanvasTruck = 25;
    public static final int eTypeArmyJeep = 24;
    public static final int eTypeArmyOilTruck = 26;
    public static final int eTypeBail = 16;
    public static final int eTypeBigBoulder1 = 12;
    public static final int eTypeBigBoulder2 = 13;
    public static final int eTypeBigBoulder3 = 14;
    public static final int eTypeBigBoulder4 = 15;
    public static final int eTypeBoulder0 = 1;
    public static final int eTypeBoulderA = 3;
    public static final int eTypeBoulderB = 4;
    public static final int eTypeBoulderC = 5;
    public static final int eTypeBoulderD = 6;
    public static final int eTypeCar = 2;
    public static final int eTypeCaravan1 = 11;
    public static final int eTypeCasinoSign1 = 20;
    public static final int eTypeCasinoSign2 = 21;
    public static final int eTypeCorvette = 27;
    public static final int eTypeDonutSign = 32;
    public static final int eTypeFuelTruck = 18;
    public static final int eTypeMobCar = 31;
    public static final int eTypeOilDrum = 19;
    public static final int eTypePickup = 28;
    public static final int eTypePipe = 23;
    public static final int eTypePoliceCar = 7;
    public static final int eTypePontiac = 29;
    public static final int eTypeSedan = 30;
    public static final int eTypeStripBarSign = 22;
    public static final int eTypeSuperBoulder = 34;
    public static final int eTypeTank = 8;
    public static final int eTypeTankElite = 33;
    public static final int eTypeTractor = 17;
    public static final int eTypeTrailer1 = 9;
    public static final int eTypeTrailer2 = 10;
    public static final String strNeedPowerClaw = "FIND THE POWER CLAW!";
    public static final String strStyleBonusActivated = "STYLE BONUS ACTIVE";
    public boolean altColor;
    public ObjObstacle attachParent;
    public boolean canSpawnEnergyBall;
    public boolean forceRest;
    public int fpDetachTime;
    public int fpNeonBrightness;
    public int fpNeonTempFlickerTime;
    public int fpOnFireTimer;
    public int fpParticleSpawnTimer;
    public int fpSignPullTime;
    public int fpSignSparkPhase;
    public boolean hasChangedState;
    public boolean isAttached;
    public boolean isNeon;
    public boolean isSign;
    public boolean notifiedPlayerOfProximity;
    public static final int cfpDropVelScale = FixedPoint.stringToFP("1.0");
    public static final int cfpTractorWheelOffsetX = FixedPoint.stringToFP("-2.125");
    public static final int cfpTractorWheelOffsetY = FixedPoint.stringToFP("1.75");
    public static final int[] cfpFuelTruckWheelOffsetX = {FixedPoint.stringToFP("-12.875"), FixedPoint.stringToFP("-10"), FixedPoint.stringToFP("0.75"), FixedPoint.stringToFP("3.75"), FixedPoint.stringToFP("13.25")};
    public static final int cfpFuelTruckWheelOffsetY = FixedPoint.stringToFP("3.375");
    public static final int cfpMaxDetachTime = FixedPoint.stringToFP("10000");
    public static final int cfpMaxSignPullTime = FixedPoint.stringToFP("1");
    public static final int cfpMaximumScreenShakeDistance = FixedPoint.stringToFP("40");
    public static final int[][] cSpawnData = {new int[]{0, 0, 0, 0, 0, 0, 0, 0, 0, 0}, new int[]{6, 0, 0, FixedPoint.stringToFP("0.25"), 65536, 65536, 8, 8, 3, -1, 257}, new int[]{7, 200, 0, FixedPoint.stringToFP("2.0"), 65536, 65536, 3, 4, 2, 0, 131}, new int[]{8, 0, 0, FixedPoint.stringToFP("4.0"), FixedPoint.stringToFP("0.9"), FixedPoint.stringToFP("1.1"), 8, 12, 3, -1, 323}, new int[]{8, 0, 0, FixedPoint.stringToFP("3.0"), FixedPoint.stringToFP("0.7"), FixedPoint.stringToFP("0.8"), 8, 12, 3, -1, 323}, new int[]{8, 0, 0, FixedPoint.stringToFP("2.0"), FixedPoint.stringToFP("0.52"), FixedPoint.stringToFP("0.58"), 4, 8, 3, -1, 323}, new int[]{8, 0, 0, FixedPoint.stringToFP("1.0"), FixedPoint.stringToFP("0.35"), FixedPoint.stringToFP("0.39"), 4, 8, 3, -1, 323}, new int[]{12, 250, 0, FixedPoint.stringToFP("2.0"), 65536, 65536, 3, 4, 2, 22, 131}, new int[]{13, 500, 10, FixedPoint.stringToFP("4.0"), 65536, 65536, 3, 4, 2, -1, 131}, new int[]{47, 350, 0, FixedPoint.stringToFP("4.0"), 65536, 65536, 2, 4, 2, -1, 35}, new int[]{48, 350, 0, FixedPoint.stringToFP("4.0"), 65536, 65536, 2, 3, 2, -1, 35}, new int[]{49, 250, 0, FixedPoint.stringToFP("3.0"), 65536, 65536, 2, 3, 2, -1, 35}, new int[]{50, 0, 0, FixedPoint.stringToFP("12.0"), 65536, 65536, 20, 24, 3, -1, 323}, new int[]{50, 0, 0, FixedPoint.stringToFP("9.0"), 49152, 49152, 16, 20, 3, -1, 323}, new int[]{50, 0, 0, FixedPoint.stringToFP("6.0"), 32768, 32768, 12, 16, 3, -1, 323}, new int[]{50, 0, 0, FixedPoint.stringToFP("3.0"), 16384, 16384, 8, 12, 3, -1, 323}, new int[]{51, 0, 0, FixedPoint.stringToFP("0.3"), 65536, 65536, 1, 2, 5, -1, 67}, new int[]{52, 150, 0, FixedPoint.stringToFP("2.0"), 65536, 65536, 4, 6, 2, -1, 131}, new int[]{54, 500, 10, FixedPoint.stringToFP("4.0"), 65536, 65536, 3, 4, 2, -1, 131}, new int[]{56, 0, 5, FixedPoint.stringToFP("0.5"), 65536, 65536, 2, 2, 2, -1, 33}, new int[]{60, 500, 0, FixedPoint.stringToFP("5.0"), 81920, 81920, 24, 24, 2, -1, 29}, new int[]{61, 500, 0, FixedPoint.stringToFP("5.0"), 81920, 81920, 24, 24, 2, -1, 29}, new int[]{69, 500, 0, FixedPoint.stringToFP("5.0"), 81920, 81920, 24, 24, 2, -1, 29}, new int[]{77, 0, 0, FixedPoint.stringToFP("2.0"), 65536, 65536, 8, 10, 2, -1, 35}, new int[]{97, 200, 0, FixedPoint.stringToFP("2.0"), 65536, 65536, 3, 4, 2, 21, 131}, new int[]{98, 200, 0, FixedPoint.stringToFP("2.0"), 65536, 65536, 3, 4, 2, 20, 131}, new int[]{99, 200, 5, FixedPoint.stringToFP("2.0"), 65536, 65536, 3, 4, 2, 20, 131}, new int[]{100, 200, 0, FixedPoint.stringToFP("2.0"), 65536, 65536, 3, 4, 2, 23, 131}, new int[]{101, 200, 0, FixedPoint.stringToFP("2.0"), 65536, 65536, 3, 4, 2, 25, 131}, new int[]{102, 200, 0, FixedPoint.stringToFP("2.0"), 65536, 65536, 3, 4, 2, 26, 131}, new int[]{103, 200, 0, FixedPoint.stringToFP("2.0"), 65536, 65536, 3, 4, 2, 27, 131}, new int[]{104, 200, 0, FixedPoint.stringToFP("2.0"), 65536, 65536, 3, 4, 2, 24, 131}, new int[]{108, 500, 0, FixedPoint.stringToFP("5.0"), 81920, 81920, 24, 24, 2, -1, 21}, new int[]{13, 1000, 10, FixedPoint.stringToFP("4.0"), 65536, 65536, 3, 4, 2, -1, 131}, new int[]{50, 0, 0, FixedPoint.stringToFP("12.0"), 81920, 81920, 20, 24, 3, -1, 323}, new int[]{137, 0, 0, FixedPoint.stringToFP("5.0"), 65536, 65536, 24, 24, 2, -1, 65}, new int[]{142, 0, 0, FixedPoint.stringToFP("2.0"), 65536, 65536, 5, 5, 2, -1, 33}};

    public ObjInteractive() {
        this.collBody = new CollBody();
    }

    @Override // com.fgol.game.GameObj
    public void reset() {
        super.reset();
        this.hasChangedState = false;
        this.fpOnFireTimer = 0;
        this.fpParticleSpawnTimer = 0;
        this.forceRest = false;
        this.fpSignPullTime = 0;
        this.fpDetachTime = 0;
        this.fpNeonTempFlickerTime = 0;
        this.attachParent = null;
        this.canSpawnEnergyBall = false;
        this.altColor = false;
        this.notifiedPlayerOfProximity = false;
    }

    @Override // com.fgol.game.GameObj
    public void removeRefs(boolean recycle) {
        super.removeRefs(recycle);
        this.attachParent = null;
    }

    @Override // com.fgol.game.GameObj
    public void initNewObj() {
        this.objType = 4;
        int[] table = cSpawnData[this.subType];
        int flags = table[10];
        this.animSet = table[0];
        this.fpMass = table[3];
        this.material = table[8];
        this.collideType = 3;
        this.isSign = false;
        this.isNeon = false;
        this.isAttached = false;
        if ((flags & 4) != 0) {
            this.collideTypeFlags = -9;
            this.collideType = 2;
            this.fpSignSparkPhase = GameLogic.randAngle();
            this.isSign = true;
            this.isNeon = (flags & 8) != 0;
            this.isAttached = true;
            this.fpNeonBrightness = 65536;
            this.fpDetachTime = 0;
            this.fpNeonTempFlickerTime = 0;
        }
        int fpScaleMin = table[4];
        int fpScaleMax = table[5];
        if (fpScaleMin != fpScaleMax) {
            fpScaleMin = GameLogic.randRange(fpScaleMin, fpScaleMax);
        }
        this.fpScale = fpScaleMin;
        if ((flags & 16) == 0) {
            this.facingRight = GameLogic.randBoolean();
        }
        this.numHitsToChangeState = table[6];
        this.numHitsToDestroy = table[7];
        this.canRotate = ((flags & 1) == 0 || this.isSign) ? false : true;
        if ((flags & 2) != 0) {
            int damageAnim = (this.subType == 8 || this.subType == 33) ? 15 : 1;
            initDamageStates(damageAnim);
        }
        switch (this.subType) {
            case 2:
            case 27:
            case 28:
            case 29:
            case 31:
                if (GameLogic.randBoolean()) {
                    this.altColor = true;
                }
                break;
        }
        this.collBody.initInstance(getCollData(), this);
        this.animState = 0;
        setAnimState(1);
        initExtents(false);
        if (!this.isSign) {
            snapToGround(true, false, false);
        }
        refreshCollision();
        world.insertObjToCollWorld(this);
        if (this.damageAnimID == 1) {
            this.animSprite.pause(true);
        }
        setAIState(2);
        if (this.isSign || (flags & 32) != 0) {
            this.atRest = true;
        }
        if (!this.isSign && this.collideType == 3 && this.objClass != 8) {
            checkTelefrag();
        }
        if (this.subType == 12 || this.subType == 34) {
            this.fpDamageInflictScaleModifier = 524288;
        }
    }

    public void setAttachParent(ObjObstacle obj) {
        this.attachParent = obj;
    }

    @Override // com.fgol.game.GameObj
    protected void aiUpdateStateGrabbed() {
        if (isAttachedSign()) {
            this.fpSignSparkPhase += (int) ((33554432 * ((long) GameApp.fp_deltatime)) >> 16);
            this.fpSignSparkPhase &= 16777215;
            if (GameLogic.randRange(0, 9) == 0) {
                this.fpSignSparkPhase = GameLogic.randAngle();
            }
        }
    }

    @Override // com.fgol.game.GameObj
    protected void aiGotoStateDropped() {
        if (isAttachedSign() || this.collideType == 2) {
            this.atRest = true;
            setAIState(2);
            return;
        }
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
        this.fpRotSpeed = 0;
        resetAllForce();
        wakeFromRest();
        if (this.objClass == 8 || this.objClass == 14) {
            setAIState(3);
        } else {
            setAIState(2);
        }
        wakeFromRest();
    }

    @Override // com.fgol.game.GameObj
    protected void aiUpdateStateDropped() {
    }

    @Override // com.fgol.game.GameObj
    protected void updateMovement() {
        int i = GameApp.fp_deltatime;
        if (this.collideType == 0) {
            super.updateMovement();
            return;
        }
        if (this.aiState == 4) {
            refreshCollision();
            return;
        }
        if (!this.atRest) {
            int[] iArr = this.fpVel;
            iArr[1] = iArr[1] + ((int) ((3276800 * ((long) GameApp.fp_deltatime)) >> 16));
            applyDrag();
            int i2 = this.fpVel[1];
            super.updateMovement();
            return;
        }
        super.updateMovement();
    }

    @Override // com.fgol.game.GameObj
    public void triggerNextDamageState(boolean straightToLastState, boolean onlyFX, boolean bulletHit, boolean explosionHit, int[] fpDamagePos) {
        if (this.fpDamageSwitchTimer <= 0) {
            if (onlyFX && bulletHit) {
                doBulletRicochetFX(fpDamagePos);
                return;
            }
            if (this.fpOnFireTimer > 0) {
                if (this.instantDestructionHit) {
                    this.fpOnFireTimer = 0;
                } else {
                    return;
                }
            }
            if (straightToLastState) {
                this.currentDamageState = this.numDamageStates - 1;
            }
            int fpDelay = 0;
            int w = this.fpSpriteExtents[2] >> 1;
            int h = this.fpSpriteExtents[3] >> 1;
            switch (this.subType) {
                case 1:
                    if (onlyFX) {
                        GameScreen.effects.create(0, 1, fpDamagePos, this.fpScale >> 1);
                        ObjDebris.spawn(4, 1, this.fpPos, w, h, this.fpScale >> 1, -1);
                        GameSoundManager.sfxPlayObject(this, GameLogic.randRange(10, 11));
                    } else {
                        GameScreen.effects.create(0, 1, this.fpPos, this.fpScale);
                        ObjDebris.spawn(4, 6, this.fpPos, w, h, this.fpScale >> 1, -1);
                        GameSoundManager.sfxPlayObject(this, GameLogic.randRange(12, 13));
                        fpDelay = 8192;
                    }
                    break;
                case 2:
                case 7:
                case 24:
                case 25:
                case 27:
                case 28:
                case 29:
                case 30:
                case 31:
                    if (onlyFX) {
                        GameScreen.effects.create(0, 1, fpDamagePos, 49152);
                        ObjDebris.spawn(2, 1, this.fpPos, 65536, 32768, this.fpScale, -1);
                        ObjDebris.spawn(1, 1, this.fpPos, 65536, 32768, this.fpScale, -1);
                        GameSoundManager.sfxPlayObject(this, 19);
                    } else {
                        boolean lastState = this.currentDamageState == 1;
                        boolean explosion = lastState && GameLogic.randRange(0, 99) < 75;
                        boolean explodingAfterBeingOnFire = this.fpOnFireTimer == -1;
                        if (explodingAfterBeingOnFire) {
                            explosion = true;
                        }
                        if (lastState) {
                            GameScreen.effects.create(3, 4, this.fpPos, 131072);
                        }
                        if (explosion) {
                            if (explodingAfterBeingOnFire || this.instantDestructionHit) {
                                GameScreen.effects.create(2, 1, this.fpPos, 65536);
                                ObjBlastRadius.spawn(5, this.fpPos, -1);
                                GameSoundManager.sfxPlayObject(this, 3);
                            } else {
                                this.fpOnFireTimer = GameLogic.randRange(131072, 196608);
                            }
                            this.canSpawnEnergyBall = true;
                        } else {
                            transformPointX(tempPos, -131072);
                            GameScreen.effects.create(0, 1, tempPos, 65536);
                            transformPointX(tempPos, 131072);
                            GameScreen.effects.create(0, 1, tempPos, 65536);
                        }
                        ObjDebris.spawn(2, 4, this.fpPos, w, h, this.fpScale, -1);
                        ObjDebris.spawn(1, 4, this.fpPos, w, h, this.fpScale, -1);
                        GameSoundManager.sfxPlayObject(this, 17);
                        if (this.fpOnFireTimer <= 0) {
                            int debrisChunkID = cSpawnData[this.subType][9];
                            if (debrisChunkID == -1) {
                                debrisChunkID = 0;
                            }
                            if (lastState) {
                                if (this.altColor) {
                                    debrisChunkID = 22;
                                }
                                ObjDebris.spawn(debrisChunkID, 1, this.fpPos, w, h, this.fpScale, explosion ? 6 : -1, 2, 0);
                                ObjDebris.spawn(debrisChunkID, 3, this.fpPos, w, h, this.fpScale, -1, 2, 0);
                            } else {
                                ObjDebris.spawn(debrisChunkID, 2, this.fpPos, w, h, this.fpScale, -1, 1, 0);
                            }
                            fpDelay = 8192;
                        } else {
                            return;
                        }
                    }
                    break;
                case 3:
                case 4:
                case 5:
                case 6:
                case 12:
                case 13:
                case 14:
                case 15:
                case 34:
                    boolean bigBoulder = this.subType >= 12;
                    int debrisType = bigBoulder ? 13 : 4;
                    int scale = bigBoulder ? this.fpScale * 3 : this.fpScale;
                    if (onlyFX) {
                        GameScreen.effects.create(0, 1, fpDamagePos, (scale * 3) >> 2);
                        ObjDebris.spawn(debrisType, 1, this.fpPos, w, h, this.fpScale, -1);
                        GameSoundManager.sfxPlayObject(this, GameLogic.randRange(10, 11));
                    } else {
                        boolean lastState2 = this.currentDamageState == 1;
                        Effects effects = GameScreen.effects;
                        int[] iArr = this.fpPos;
                        if (lastState2) {
                            scale <<= 1;
                        }
                        effects.create(0, 1, iArr, scale);
                        ObjDebris.spawn(debrisType, (bigBoulder && lastState2) ? 12 : 6, this.fpPos, w, h, this.fpScale, -1);
                        GameSoundManager.sfxPlayObject(this, GameLogic.randRange(12, 13));
                        fpDelay = 8192;
                    }
                    break;
                case 8:
                case 33:
                    if (onlyFX) {
                        GameScreen.effects.create(0, 1, fpDamagePos, 49152);
                        ObjDebris.spawn(2, 1, this.fpPos, w, h, this.fpScale, -1);
                        ObjDebris.spawn(1, 1, this.fpPos, w, h, this.fpScale, -1);
                        GameSoundManager.sfxPlayObject(this, 17);
                    } else {
                        boolean lastState3 = this.currentDamageState == this.numDamageStates + (-1);
                        boolean explodingAfterBeingOnFire2 = this.fpOnFireTimer == -1;
                        if (lastState3) {
                            if (explodingAfterBeingOnFire2 || this.instantDestructionHit) {
                                GameScreen.effects.create(3, 4, this.fpPos, 131072);
                                GameScreen.effects.create(2, 1, this.fpPos, 65536);
                                ObjBlastRadius.spawn(0, this.fpPos, -1);
                                GameSoundManager.sfxPlayObject(this, 3);
                                this.canSpawnEnergyBall = true;
                                int overlayTint = this.subType == 33 ? -4194304 : 0;
                                ObjDebris.spawn(3, 4, this.fpPos, w, h, this.fpScale, -1, 0, overlayTint);
                                ObjDebris.spawn(3, 3, this.fpPos, w, h, this.fpScale, 6, 0, overlayTint);
                                ObjDebris.spawn(3, 1, this.fpPos, w, h, this.fpScale, 7, 0, overlayTint);
                            } else {
                                this.fpOnFireTimer = GameLogic.randRange(131072, 196608);
                            }
                        } else {
                            transformPointX(tempPos, -196608);
                            GameScreen.effects.create(0, 1, tempPos, 65536);
                            transformPointX(tempPos, 196608);
                            GameScreen.effects.create(0, 1, tempPos, 65536);
                            if (this.objClass == 14) {
                                ObjTank tank = (ObjTank) this;
                                tank.spawnTurretDebris();
                            }
                        }
                        ObjDebris.spawn(2, 8, this.fpPos, w, h, this.fpScale, -1);
                        ObjDebris.spawn(1, 4, this.fpPos, w, h, this.fpScale, -1);
                        GameSoundManager.sfxPlayObject(this, 17);
                        if (this.fpOnFireTimer <= 0) {
                            fpDelay = 8192;
                        } else {
                            return;
                        }
                    }
                    break;
                case 9:
                case 10:
                case 11:
                    if (onlyFX) {
                        GameScreen.effects.create(0, 1, fpDamagePos, 49152);
                        ObjDebris.spawn(2, 1, this.fpPos, w, h, this.fpScale, -1);
                        ObjDebris.spawn(1, 1, this.fpPos, w, h, this.fpScale, -1);
                        GameSoundManager.sfxPlayObject(this, 17);
                    } else {
                        boolean lastState4 = this.currentDamageState == 1;
                        if (lastState4) {
                            GameScreen.effects.create(3, 4, this.fpPos, 131072);
                        }
                        transformPointX(tempPos, (-w) >> 1);
                        GameScreen.effects.create(0, 1, tempPos, 131072);
                        transformPointX(tempPos, w >> 1);
                        GameScreen.effects.create(0, 1, tempPos, 131072);
                        GameSoundManager.sfxPlayObject(this, 17);
                        if (lastState4) {
                            ObjDebris.spawn(12, 4, this.fpPos, w, h, this.fpScale, 6);
                            ObjDebris.spawn(12, 4, this.fpPos, w, h, this.fpScale, -1);
                            if (GameLogic.randRange(0, 9) == 0) {
                                Spawner.spawnRandomPowerUp(this.fpPos);
                            }
                        }
                        ObjDebris.spawn(2, 4, this.fpPos, w, h, this.fpScale, -1);
                        ObjDebris.spawn(1, 4, this.fpPos, w, h, this.fpScale, -1);
                        fpDelay = 8192;
                    }
                    break;
                case 16:
                    if (onlyFX) {
                        GameScreen.effects.create(0, 1, fpDamagePos, (this.fpScale * 3) >> 2);
                        ObjDebris.spawn(14, 8, this.fpPos, w, h, this.fpScale, -1);
                    } else {
                        boolean lastState5 = this.currentDamageState == 1;
                        GameScreen.effects.create(0, 1, this.fpPos, lastState5 ? this.fpScale << 1 : this.fpScale);
                        ObjDebris.spawn(14, lastState5 ? 16 : 8, this.fpPos, w, h, this.fpScale, -1);
                        GameSoundManager.sfxPlayObject(this, 87);
                        fpDelay = 8192;
                    }
                    break;
                case 17:
                    if (onlyFX) {
                        GameScreen.effects.create(0, 1, fpDamagePos, 49152);
                        ObjDebris.spawn(2, 1, this.fpPos, 65536, 32768, this.fpScale, -1);
                        ObjDebris.spawn(1, 1, this.fpPos, 65536, 32768, this.fpScale, -1);
                        GameSoundManager.sfxPlayObject(this, 17);
                    } else {
                        boolean lastState6 = this.currentDamageState == 1;
                        boolean explosion2 = lastState6 && GameLogic.randRange(0, 99) < 75;
                        boolean explodingAfterBeingOnFire3 = this.fpOnFireTimer == -1;
                        if (explodingAfterBeingOnFire3) {
                            explosion2 = true;
                        }
                        if (lastState6) {
                            GameScreen.effects.create(3, 4, this.fpPos, 131072);
                        }
                        if (explosion2) {
                            if (explodingAfterBeingOnFire3 || this.instantDestructionHit) {
                                GameScreen.effects.create(2, 1, this.fpPos, 65536);
                                ObjBlastRadius.spawn(0, this.fpPos, -1);
                                GameSoundManager.sfxPlayObject(this, 3);
                                this.canSpawnEnergyBall = true;
                            } else {
                                this.fpOnFireTimer = GameLogic.randRange(131072, 196608);
                            }
                        } else {
                            transformPointX(tempPos, -131072);
                            GameScreen.effects.create(0, 1, tempPos, 65536);
                            transformPointX(tempPos, 131072);
                            GameScreen.effects.create(0, 1, tempPos, 65536);
                        }
                        GameSoundManager.sfxPlayObject(this, 17);
                        ObjDebris.spawn(2, 4, this.fpPos, w, h, this.fpScale, -1);
                        ObjDebris.spawn(1, 4, this.fpPos, w, h, this.fpScale, -1);
                        if (this.fpOnFireTimer <= 0) {
                            if (lastState6) {
                                ObjDebris.spawn(15, 4, this.fpPos, w, h, this.fpScale, explosion2 ? 6 : -1, 2, 0);
                            } else {
                                transformPoint(tempPos, cfpTractorWheelOffsetX, cfpTractorWheelOffsetY);
                                ObjDebris.spawn(15, 1, tempPos, 0, 0, this.fpScale, -1, 1, 0);
                            }
                            fpDelay = 8192;
                        } else {
                            return;
                        }
                    }
                    break;
                case 18:
                    if (onlyFX) {
                        GameScreen.effects.create(0, 1, fpDamagePos, 49152);
                        ObjDebris.spawn(2, 1, this.fpPos, 65536, 32768, this.fpScale, -1);
                        ObjDebris.spawn(1, 1, this.fpPos, 65536, 32768, this.fpScale, -1);
                        GameSoundManager.sfxPlayObject(this, 17);
                    } else {
                        boolean lastState7 = this.currentDamageState == 1;
                        boolean explodingAfterBeingOnFire4 = this.fpOnFireTimer == -1;
                        if (lastState7) {
                            if (explodingAfterBeingOnFire4 || this.instantDestructionHit) {
                                GameScreen.effects.create(3, 4, this.fpPos, 196608);
                                int i = -w;
                                while (i <= w) {
                                    transformPointX(tempPos, i);
                                    int[] iArr2 = tempPos;
                                    iArr2[0] = iArr2[0] + GameLogic.randRange(-262144, 262144);
                                    int[] iArr3 = tempPos;
                                    iArr3[1] = iArr3[1] + GameLogic.randRange(-262144, 262144);
                                    if ((i < 0 ? -i : i) == 1) {
                                        i = 0;
                                    }
                                    int size = i == 0 ? 163840 : GameLogic.randRange(98304, 196608);
                                    int fx = i == 0 ? 2 : 1;
                                    GameScreen.effects.create(fx, 1, tempPos, size);
                                    i += w >> 1;
                                }
                                this.canSpawnEnergyBall = true;
                                ObjBlastRadius.spawn(0, this.fpPos, -1);
                                GameSoundManager.sfxPlayObject(this, 3);
                            } else {
                                this.fpOnFireTimer = GameLogic.randRange(131072, 196608);
                            }
                        } else {
                            for (int i2 = -w; i2 <= w; i2 += w >> 1) {
                                transformPointX(tempPos, i2);
                                GameScreen.effects.create(0, 1, tempPos, 65536);
                            }
                        }
                        GameSoundManager.sfxPlayObject(this, 17);
                        ObjDebris.spawn(2, 8, this.fpPos, w, h, this.fpScale, -1);
                        ObjDebris.spawn(1, 8, this.fpPos, w, h, this.fpScale, -1);
                        if (this.fpOnFireTimer <= 0) {
                            if (lastState7) {
                                ObjDebris.spawn(16, 1, this.fpPos, w, h, this.fpScale, 7, 2, 0);
                                ObjDebris.spawn(16, 3, this.fpPos, w, h, this.fpScale, 6, 2, 0);
                                ObjDebris.spawn(16, 8, this.fpPos, w, h, this.fpScale, -1, 2, 0);
                            } else {
                                for (int i3 = 0; i3 < 5; i3++) {
                                    transformPoint(tempPos, cfpFuelTruckWheelOffsetX[i3], cfpFuelTruckWheelOffsetY);
                                    ObjDebris.spawn(16, 1, tempPos, 32768, 32768, this.fpScale, -1, 1, 0);
                                }
                                ObjDebris.spawn(17, 4, this.fpPos, w, h, this.fpScale, -1);
                            }
                            fpDelay = 8192;
                        } else {
                            return;
                        }
                    }
                    break;
                case 19:
                    if (onlyFX) {
                        GameSoundManager.sfxPlayObject(this, 75);
                    } else {
                        GameScreen.effects.create(3, 4, this.fpPos, 131072);
                        GameScreen.effects.create(2, 1, this.fpPos, 131072);
                        GameSoundManager.sfxPlayObject(this, 3);
                        ObjBlastRadius.spawn(0, this.fpPos, -1);
                        this.canSpawnEnergyBall = true;
                        fpDelay = 8192;
                    }
                    break;
                case 20:
                case 21:
                case 22:
                    if (this.isAttached) {
                        if (onlyFX) {
                            GameScreen.effects.create(22, 8, fpDamagePos, 65536);
                            this.fpNeonTempFlickerTime = 65536;
                            GameSoundManager.sfxPlayObject(this, 66);
                        } else {
                            GameScreen.effects.create(0, 1, fpDamagePos, 65536);
                            GameScreen.effects.create(0, 1, this.fpPos, 131072);
                            ObjDebris.spawn(18, 4, this.fpPos, w, h, 65536, -1);
                            ObjDebris.spawn(18, 8, this.fpPos, w, h, 16384, -1);
                            GameSoundManager.sfxPlayObject(this, 19);
                        }
                    } else if (onlyFX) {
                        GameScreen.effects.create(0, 1, fpDamagePos, 49152);
                        ObjDebris.spawn(2, 1, this.fpPos, w, h, this.fpScale, -1);
                        ObjDebris.spawn(1, 1, this.fpPos, w, h, this.fpScale, -1);
                        GameSoundManager.sfxPlayObject(this, 19);
                    } else {
                        GameScreen.effects.create(0, 1, fpDamagePos, 65536);
                        GameScreen.effects.create(0, 1, this.fpPos, 131072);
                        ObjDebris.spawn(18, 4, this.fpPos, w, h, 65536, -1);
                        ObjDebris.spawn(18, 8, this.fpPos, w, h, 16384, -1);
                        GameSoundManager.sfxPlayObject(this, 17);
                        fpDelay = 8192;
                    }
                    break;
                case 23:
                    if (onlyFX) {
                        GameScreen.effects.create(0, 1, fpDamagePos, 49152);
                        ObjDebris.spawn(2, 1, this.fpPos, w, h, this.fpScale, -1);
                        GameSoundManager.sfxPlayObject(this, 75);
                    } else {
                        if (this.currentDamageState == 1) {
                            GameScreen.effects.create(3, 4, this.fpPos, 131072);
                        }
                        transformPointX(tempPos, (-w) >> 1);
                        GameScreen.effects.create(0, 1, tempPos, 131072);
                        transformPointX(tempPos, w >> 1);
                        GameScreen.effects.create(0, 1, tempPos, 131072);
                        GameSoundManager.sfxPlayObject(this, 17);
                        ObjDebris.spawn(2, 4, this.fpPos, w, h, this.fpScale, -1);
                        fpDelay = 8192;
                    }
                    break;
                case 26:
                    if (onlyFX) {
                        GameScreen.effects.create(0, 1, fpDamagePos, 49152);
                        ObjDebris.spawn(2, 1, this.fpPos, 65536, 32768, this.fpScale, -1);
                        ObjDebris.spawn(1, 1, this.fpPos, 65536, 32768, this.fpScale, -1);
                        GameSoundManager.sfxPlayObject(this, 17);
                    } else {
                        boolean lastState8 = this.currentDamageState == 1;
                        boolean explodingAfterBeingOnFire5 = this.fpOnFireTimer == -1;
                        if (lastState8) {
                            if (explodingAfterBeingOnFire5 || this.instantDestructionHit) {
                                GameScreen.effects.create(3, 4, this.fpPos, 196608);
                                int i4 = -w;
                                while (i4 <= w) {
                                    transformPointX(tempPos, i4);
                                    int[] iArr4 = tempPos;
                                    iArr4[0] = iArr4[0] + GameLogic.randRange(-131072, 131072);
                                    int[] iArr5 = tempPos;
                                    iArr5[1] = iArr5[1] + GameLogic.randRange(-131072, 131072);
                                    if ((i4 < 0 ? -i4 : i4) == 1) {
                                        i4 = 0;
                                    }
                                    int size2 = i4 == 0 ? 163840 : GameLogic.randRange(98304, 196608);
                                    int fx2 = i4 == 0 ? 2 : 1;
                                    GameScreen.effects.create(fx2, 1, tempPos, size2);
                                    i4 += w;
                                }
                                this.canSpawnEnergyBall = true;
                                ObjBlastRadius.spawn(0, this.fpPos, -1);
                                GameSoundManager.sfxPlayObject(this, 3);
                            } else {
                                this.fpOnFireTimer = GameLogic.randRange(131072, 196608);
                            }
                        } else {
                            for (int i5 = -w; i5 <= w; i5 += w) {
                                transformPointX(tempPos, i5);
                                GameScreen.effects.create(0, 1, tempPos, 65536);
                            }
                        }
                        GameSoundManager.sfxPlayObject(this, 17);
                        ObjDebris.spawn(2, 8, this.fpPos, w, h, this.fpScale, -1);
                        ObjDebris.spawn(1, 8, this.fpPos, w, h, this.fpScale, -1);
                        if (this.fpOnFireTimer <= 0) {
                            if (lastState8) {
                                ObjDebris.spawn(20, 1, this.fpPos, w, h, this.fpScale, 7, 2, 0);
                                ObjDebris.spawn(20, 3, this.fpPos, w, h, this.fpScale, 6, 2, 0);
                                ObjDebris.spawn(20, 8, this.fpPos, w, h, this.fpScale, -1, 2, 0);
                            } else {
                                int i6 = 0;
                                while (i6 < 2) {
                                    int tx = i6 == 0 ? -(w >> 1) : w >> 1;
                                    transformPoint(tempPos, tx, cfpFuelTruckWheelOffsetY);
                                    ObjDebris.spawn(20, 1, tempPos, 32768, 32768, this.fpScale, -1, 1, 0);
                                    i6++;
                                }
                            }
                            fpDelay = 8192;
                        } else {
                            return;
                        }
                    }
                    break;
                case 32:
                    if (onlyFX) {
                        GameScreen.effects.create(0, 1, fpDamagePos, 49152);
                        ObjDebris.spawn(2, 1, this.fpPos, w, h, this.fpScale, -1);
                        ObjDebris.spawn(1, 1, this.fpPos, w, h, this.fpScale, -1);
                        GameSoundManager.sfxPlayObject(this, 19);
                    } else {
                        GameScreen.effects.create(0, 1, this.fpPos, 262144);
                        ObjDebris.spawn(33, 4, this.fpPos, w, h, 65536, -1);
                        ObjDebris.spawn(18, 8, this.fpPos, w, h, 16384, -1);
                        GameSoundManager.sfxPlayObject(this, 17);
                        fpDelay = 8192;
                    }
                    break;
                case 35:
                case 36:
                    boolean big = this.subType == 35;
                    if (onlyFX) {
                        GameScreen.effects.create(0, 1, fpDamagePos, 49152);
                        ObjDebris.spawn(2, 1, this.fpPos, w, h, this.fpScale, -1);
                        GameSoundManager.sfxPlayObject(this, 75);
                    } else {
                        GameScreen.effects.create(3, 4, this.fpPos, big ? 196608 : 65536);
                        GameScreen.effects.create(0, 1, this.fpPos, big ? 196608 : 65536);
                        GameSoundManager.sfxPlayObject(this, 17);
                        ObjDebris.spawn(2, 4, this.fpPos, w, h, this.fpScale, -1);
                        if (big) {
                            ObjDebris.spawn(4, 6, this.fpPos, w, h, GameLogic.randRange(65536, 131072), -1, 0, -12533505);
                        } else {
                            ObjDebris.spawn(16, 4, this.fpPos, w, h, GameLogic.randRange(49152, 65536), -1, 2, -12533505);
                        }
                        fpDelay = 8192;
                    }
                    break;
                default:
                    if (!onlyFX) {
                        GameScreen.effects.create(0, 1, this.fpPos, 65536);
                        GameSoundManager.sfxPlayObject(this, 4);
                        fpDelay = 16384;
                    }
                    break;
            }
            if (!onlyFX) {
                triggerNextDamageStateInternal(fpDelay);
            }
        }
    }

    @Override // com.fgol.game.GameObj
    protected void onDamageStateChanged(boolean finished) {
        int healthPerc;
        if (!this.hasChangedState) {
            this.hasChangedState = true;
            MissionManager.get().onAction(2, this, this.fpPos[0], this.fpPos[1]);
        }
        if (finished) {
            int[] table = cSpawnData[this.subType];
            int energy = 0;
            if (this.canSpawnEnergyBall && ObjPowerUp.numHealthActive == 0 && (healthPerc = table[2]) > 0 && GameLogic.randRange(0, 99) < healthPerc) {
                energy = 3276800;
            }
            MissionManager.get().onAction(3, this, this.fpPos[0], this.fpPos[1]);
            checkSpawnRandomCrystal();
            int points = table[1];
            if (this.objClass == 8) {
                points <<= 1;
            }
            GameLogic gameLogic = game;
            GameLogic.player.awardPointsAndSpawnEnergyBall(points, energy, this.fpPos, true, true, true);
            if (this.subType == 18 || this.subType == 19) {
                GameSoundManager.playShipVox(164, false);
            }
            if (this.attachParent != null) {
                this.attachParent.notifySignDetached();
                this.attachParent = null;
            }
            requestDelete();
            return;
        }
        initExtents(true);
        wakeFromRest();
        this.collBody.initInstance(getCollData(), this);
    }

    public void doBulletRicochetFX(int[] fpHitPos) {
        int sfx;
        switch (this.material) {
            case 1:
                sfx = 6;
                break;
            case 2:
            case 4:
            default:
                sfx = GameLogic.randRange(60, 61);
                break;
            case 3:
                sfx = GameLogic.randRange(10, 11);
                break;
            case 5:
                sfx = 6;
                break;
        }
        GameSoundManager.sfxPlayObject(this, sfx);
        switch (this.subType) {
            case 1:
            case 3:
            case 4:
            case 5:
            case 6:
                ObjDebris.spawn(4, 4, fpHitPos, 0, 0, 21845, -1);
                break;
            case 2:
            case 7:
            case 8:
            case 9:
            case 10:
            case 11:
            case 17:
            case 18:
            case 19:
            case 20:
            case 21:
            case 22:
            case 23:
            case 33:
                int fx = 23;
                if (GameLogic.randRange(0, 3) == 0) {
                    fx = 22;
                }
                GameScreen.effects.create(fx, 4, fpHitPos, 65536);
                break;
            case 12:
            case 13:
            case 14:
            case 15:
            case 34:
                ObjDebris.spawn(13, 4, fpHitPos, 0, 0, 21845, -1);
                break;
            case 16:
                ObjDebris.spawn(14, 3, fpHitPos, 0, 0, 65536, -1);
                break;
        }
        GameScreen.effects.create(0, 1, fpHitPos, 21845);
    }

    @Override // com.fgol.game.GameObj
    public boolean canBeGrabbed() {
        switch (this.aiState) {
            case 2:
            case 3:
            case 8:
                return true;
            default:
                return false;
        }
    }

    public boolean isAttachedSign() {
        return this.isSign && this.isAttached;
    }

    public boolean isDetachedSign() {
        return this.isSign && !this.isAttached;
    }

    public void detachSign() {
        this.collideTypeFlags |= 8;
        this.collideType = 3;
        this.canRotate = (cSpawnData[this.subType][10] & 1) != 0;
        this.isAttached = false;
        wakeFromRest();
        if (this.attachParent != null) {
            this.attachParent.notifySignDetached();
            this.attachParent = null;
            GameApp.gameScreen.addWorldTextMessageFixed("STYLE BONUS ACTIVE", -12517568, false);
        }
        int[] iArr = this.fpLocalPos;
        this.fpLocalPos[1] = 0;
        iArr[0] = 0;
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
      this.animSprite.paint(var1, tempPos[0], tempPos[1]);
      if (this.isNeon && this.fpNeonBrightness > 0) {
         this.animSprite.blendMode = 1;
         var2 = this.fpNeonBrightness * 255 >> 16;
         this.animSprite.fpScale = (int)(this.animSprite.fpScale * 69632L >> 16);
         this.animSprite.tintColor = 0xFF000000 | var2 << 16 | var2 << 8 | var2;
         this.animSprite.paint(var1, tempPos[0], tempPos[1]);
      }

      this.checkAndPaintKillCursor(var1);
   }

    @Override // com.fgol.game.GameObj
    protected void notifyPullAnchoredObj() {
        if (this.subType != 34) {
            int sx = FixedPoint.sinLut(this.fpSignSparkPhase);
            int pLeft = this.collBody.primRough.pmin[0];
            int pRight = this.collBody.primRough.pmax[0];
            int r = (((pRight - pLeft) >> 1) * 3) >> 2;
            int c = (pLeft + pRight) >> 1;
            int px = c + ((int) ((((long) r) * ((long) sx)) >> 16));
            tempPos[0] = px;
            tempPos[1] = this.collBody.primRough.pmax[1];
            if (this.isNeon) {
                if (GameLogic.randRange(0, 9) == 0) {
                    GameScreen.effects.create(5, 1, tempPos, 32768);
                }
                GameScreen.effects.create(22, 4, tempPos, 65536);
            }
            if (this.isNeon && this.fpSignPullTime == 0) {
                GameSoundManager.sfxPlayObject(this, 66);
            }
            this.fpSignPullTime += GameApp.fp_deltatime;
            if (this.fpSignPullTime > cfpMaxSignPullTime) {
                int sfx = this.isNeon ? 80 : 59;
                GameSoundManager.sfxPlayObject(this, sfx);
                GameScreen.effects.create(3, 1, tempPos, 131072);
                if (this.isNeon) {
                    GameScreen.effects.create(22, 20, tempPos, 65536);
                }
                tempPos[0] = this.fpPos[0];
                tempPos[1] = this.collBody.primRough.pmax[1];
                ObjDebris.spawn(18, 4, tempPos, r, 65536, 65536, -1);
                ObjDebris.spawn(18, 8, tempPos, r, 65536, 16384, -1);
                detachSign();
            }
        }
    }

    @Override // com.fgol.game.GameObj
    public void process() {
        if (this.fpOnFireTimer > 0) {
            updateOnFire();
        }
        if (this.isSign && !this.isAttached) {
            this.fpDetachTime += GameApp.fp_deltatime;
            this.fpDetachTime = this.fpDetachTime < cfpMaxDetachTime ? this.fpDetachTime : cfpMaxDetachTime;
        }
        if (this.isNeon) {
            updateNeonFlash();
        }
        if (this.onScreen && this.subType == 32 && !this.notifiedPlayerOfProximity) {
            GameLogic gameLogic = game;
            if (isInsideRangeOfPoint(GameLogic.player.fpPos, 1310720)) {
                GameSoundManager.playShipVox(162, true);
                this.notifiedPlayerOfProximity = true;
            }
        }
        super.process();
    }

    private void updateOnFire() {
        int dt = GameApp.fp_deltatime;
        this.fpParticleSpawnTimer -= dt;
        if (this.fpParticleSpawnTimer <= 0) {
            GameScreen.effects.create(13, 1, this.fpPos, 65536);
            transformPointX(tempPos, GameLogic.randRange(-131072, 131072));
            GameScreen.effects.create(24, 1, tempPos, 65536);
            this.fpParticleSpawnTimer = 6553;
        }
        this.fpOnFireTimer -= GameApp.fp_deltatime;
        if (this.fpOnFireTimer <= 0) {
            this.fpOnFireTimer = -1;
            triggerNextDamageState(true, false, false, true, null);
            this.fpOnFireTimer = 0;
        }
    }

    private void updateNeonFlash() {
        int dt = GameApp.fp_deltatime;
        this.fpNeonTempFlickerTime = this.fpNeonTempFlickerTime - dt > 0 ? this.fpNeonTempFlickerTime - dt : 0;
        if (this.isAttached) {
            int newBrightness = GameLogic.randRange(0, 65536);
            this.fpNeonBrightness = GameLogic.moveValue(this.fpNeonBrightness, newBrightness, dt << 2);
            if (this.fpNeonTempFlickerTime > 0) {
                if (GameLogic.randRange(0, 65536) > this.fpNeonTempFlickerTime) {
                    this.fpNeonBrightness = 0;
                    return;
                } else {
                    this.fpNeonBrightness = newBrightness;
                    return;
                }
            }
            return;
        }
        if (this.fpDetachTime < 65536) {
            if (GameLogic.randRange(0, 65536) < this.fpDetachTime) {
                this.fpNeonBrightness = GameLogic.randRange(0, 65536);
                return;
            } else {
                this.fpNeonBrightness = 0;
                return;
            }
        }
        this.fpNeonBrightness = 0;
    }

    @Override // com.fgol.game.GameObj
    protected void updateCulling() {
        if (!this.isAttached) {
            super.updateCulling();
        }
    }

    @Override // com.fgol.game.GameObj
    public void playAnim(int id, boolean loop, boolean pingPong, boolean reverse) {
        if (this.altColor && id == 1) {
            id = 18;
        }
        super.playAnim(id, loop, pingPong, reverse);
    }

    @Override // com.fgol.game.GameObj
    protected void checkCameraShake(GameObj hitObj, int[] fpBumpVel) {
        int v;
        if (this.aiState != 4) {
            if ((hitObj == null || hitObj.collideType == 2) && (v = VecMath.len2d(this.fpVel)) > 1966080 && ((int) ((((long) v) * ((long) this.fpMass)) >> 16)) > 16777216) {
                game.requestScreenShake(131072);
            }
        }
    }

    @Override // com.fgol.game.GameObj
    public void notifyCollision(GameObj hitObj, CollContactPair pair) {
        if (!this.atRest && hitObj == null && !this.onScreen && this.framesSinceSpawned < 40 && (cSpawnData[this.subType][10] & 64) != 0) {
            this.forceRest = true;
        }
    }

    @Override // com.fgol.game.GameObj
    public void processCollDamage() {
        if (this.gotDeepCollision) {
            this.instantDestructionHit = true;
        }
        super.processCollDamage();
        if (!this.deleted && this.forceRest) {
            this.atRest = true;
            this.forceRest = false;
        }
    }

    public static boolean isVehicle(int subType) {
        return (cSpawnData[subType][10] & 128) != 0;
    }

    public static boolean isBoulder(int subType) {
        return (cSpawnData[subType][10] & 256) != 0;
    }

    public static long getVehicleFlags(long exceptionFlags) {
        long flags = 0;
        for (int i = 1; i < 37; i++) {
            if ((cSpawnData[i][10] & 128) != 0 && ((1L << i) & exceptionFlags) == 0) {  // REPAIR R8: shl-long in the dex
                flags |= 1L << i;  // REPAIR R8: shl-long in the dex
            }
        }
        return flags;
    }

    public static long getSignFlags(long exceptionFlags) {
        long flags = 0;
        for (int i = 1; i < 37; i++) {
            if ((cSpawnData[i][10] & 4) != 0 && ((1L << i) & exceptionFlags) == 0) {  // REPAIR R8: shl-long in the dex
                flags |= 1L << i;  // REPAIR R8: shl-long in the dex
            }
        }
        return flags;
    }

    /* MERGED from vineflower: bytecode fingerprint matches (tools/merge_methods.py) */
   @Override
   public void saveState(DataOutputStream var1) throws IOException {
      byte var3 = 1;
      super.saveState(var1);
      byte var2;
      if (this.hasChangedState) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      var1.writeInt(this.fpOnFireTimer);
      var1.writeInt(this.fpParticleSpawnTimer);
      if (this.isSign) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      if (this.isNeon) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      if (this.isAttached) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      var1.writeInt(this.fpSignPullTime);
      var1.writeInt(this.fpSignSparkPhase);
      var1.writeInt(this.fpDetachTime);
      var1.writeInt(this.fpNeonBrightness);
      var1.writeInt(this.fpNeonTempFlickerTime);
      var1.writeInt(GameLogic.getObjSaveIndex(this.attachParent));
      if (this.canSpawnEnergyBall) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      if (this.altColor) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      if (this.collBody != null) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      if (this.notifiedPlayerOfProximity) {
         var2 = var3;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
   }

    @Override // com.fgol.game.GameObj
    public void loadState(DataInputStream inputStream) throws IOException {
        super.loadState(inputStream);
        this.hasChangedState = inputStream.readInt() != 0;
        this.fpOnFireTimer = inputStream.readInt();
        this.fpParticleSpawnTimer = inputStream.readInt();
        this.isSign = inputStream.readInt() != 0;
        this.isNeon = inputStream.readInt() != 0;
        this.isAttached = inputStream.readInt() != 0;
        this.fpSignPullTime = inputStream.readInt();
        this.fpSignSparkPhase = inputStream.readInt();
        this.fpDetachTime = inputStream.readInt();
        this.fpNeonBrightness = inputStream.readInt();
        this.fpNeonTempFlickerTime = inputStream.readInt();
        this.attachParent = (ObjObstacle) GameLogic.getObjFromSaveIndex(inputStream.readInt());
        this.canSpawnEnergyBall = inputStream.readInt() != 0;
        this.altColor = inputStream.readInt() != 0;
        if (inputStream.readInt() != 0) {
            this.collBody.initInstance(getCollData(), this);
        }
        this.notifiedPlayerOfProximity = inputStream.readInt() != 0;
    }
}
