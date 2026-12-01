package com.fgol.game;

import com.fgol.lib.gfx.ImageSequence;
import com.fgol.lib.sys.FixedPoint;
import com.fgol.platform.graphics.fgolGraphics;
import com.fgol.platform.system.SoundBank;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class ObjObstacle extends GameObj {
    public static final int cRandomPowerUpPercHealth = 35;
    public static final int cRandomPowerUpPercPoints = 30;
    public static final int cRandomPowerUpPercShield = 28;
    public static final int cRandomPowerUpPercUltimate = 7;
    public static final int eFlagDrawBackground = 8;
    public static final int eFlagDrawForeground = 4;
    public static final int eFlagHasDamageStates = 1;
    public static final int eFlagNoCollision = 2;
    public static final int eNumTypes = 41;
    public static final int eParamAnimSet = 0;
    public static final int eParamAttachedSignID = 7;
    public static final int eParamAttachedSignOffsetX = 8;
    public static final int eParamAttachedSignOffsetY = 9;
    public static final int eParamAwardPoints = 1;
    public static final int eParamAwardPowerUpTier = 2;
    public static final int eParamFlags = 12;
    public static final int eParamHitPointsChangeState = 5;
    public static final int eParamHitPointsDestroy = 6;
    public static final int eParamMaterial = 10;
    public static final int eParamRubbleType = 11;
    public static final int eParamScaleMax = 4;
    public static final int eParamScaleMin = 3;
    public static final int eRubbleConcrete = 0;
    public static final int eRubbleNone = -1;
    public static final int eRubbleWood = 1;
    public static final int eTierParamEnergy = 5;
    public static final int eTierParamPointsMax = 1;
    public static final int eTierParamPointsMin = 0;
    public static final int eTierParamShieldTimeMax = 3;
    public static final int eTierParamShieldTimeMin = 2;
    public static final int eTierParamUltimateTime = 4;
    public static final int eTypeA51Building = 8;
    public static final int eTypeA51ComDish = 9;
    public static final int eTypeA51ControlPanel1 = 35;
    public static final int eTypeA51ControlPanel2 = 36;
    public static final int eTypeA51ControlPanel3 = 37;
    public static final int eTypeA51Gantry = 34;
    public static final int eTypeA51GuardTower = 10;
    public static final int eTypeA51Hangar = 11;
    public static final int eTypeA51ReactorBase = 33;
    public static final int eTypeA51Tower = 12;
    public static final int eTypeA51Vent = 13;
    public static final int eTypeBarn = 17;
    public static final int eTypeBikerBar = 3;
    public static final int eTypeCasino1 = 14;
    public static final int eTypeCasino2 = 15;
    public static final int eTypeCinema = 4;
    public static final int eTypeDiner = 1;
    public static final int eTypeDonutHut = 31;
    public static final int eTypeFarmhouse = 5;
    public static final int eTypeGasStation = 2;
    public static final int eTypeGrainSilo = 6;
    public static final int eTypeHouse1 = 0;
    public static final int eTypeLagunaHouse = 25;
    public static final int eTypeLargeHouse = 24;
    public static final int eTypeMissileLauncher = 30;
    public static final int eTypeMissileLauncherElite = 32;
    public static final int eTypeMissileLauncherSpecial = 38;
    public static final int eTypeMotel = 7;
    public static final int eTypePowerStationCoolingTower = 26;
    public static final int eTypePowerStationLargeHall = 27;
    public static final int eTypePowerStationRelay = 28;
    public static final int eTypePowerStationSmallHall = 29;
    public static final int eTypeSignArea51 = 19;
    public static final int eTypeSignBoomTown = 20;
    public static final int eTypeSignCanyon = 39;
    public static final int eTypeSignCountry = 21;
    public static final int eTypeSignPower = 22;
    public static final int eTypeSignSamPower = 40;
    public static final int eTypeSignTrailer = 23;
    public static final int eTypeStripBar = 16;
    public static final int eTypeWindmill = 18;
    public ObjInteractive attachedSign;
    public boolean destroyedByFire;
    public int fpBillboardBrightness;
    public int fpParticleSpawnTimer;
    public static final int cfpDefaultBuildingMass = FixedPoint.stringToFP("50");
    public static final int cfpDefaultSmokeSpawnRate = FixedPoint.stringToFP("3");
    public static final int cfpFastSmokeSpawnRate = FixedPoint.stringToFP("6");
    public static final int cfpDefaultSmokeSpawnTime = (int) (4294967296L / ((long) cfpDefaultSmokeSpawnRate));
    public static final int cfpFastSmokeSpawnTime = (int) (4294967296L / ((long) cfpFastSmokeSpawnRate));
    public static final int cfpNeonBillboardBrightnessMin = FixedPoint.stringToFP("0.3");
    public static final int cfpNeonBillboardBrightnessMax = FixedPoint.stringToFP("0.4");
    public static final int[][] cSpawnData = {new int[]{4, 400, 1, 81920, 81920, 2, 3, -1, 0, 0, 4, 1, 1}, new int[]{14, 600, 1, 81920, 81920, 3, 4, -1, 0, 0, 4, 0, 1}, new int[]{15, 600, 1, 81920, 81920, 3, 4, -1, 0, 0, 4, 0, 1}, new int[]{16, 750, 1, 81920, 81920, 3, 4, -1, 0, 0, 4, 0, 1}, new int[]{17, 1000, 1, 81920, 81920, 3, 5, -1, 0, 0, 4, 0, 1}, new int[]{18, 750, 1, 81920, 81920, 3, 4, -1, 0, 0, 4, 1, 1}, new int[]{19, 250, 0, 81920, 81920, 2, 3, -1, 0, 0, 2, -1, 1}, new int[]{20, 750, 1, 81920, 81920, 3, 4, -1, 0, 0, 4, 0, 1}, new int[]{41, 750, 1, 81920, 81920, 2, 3, -1, 0, 0, 4, 0, 1}, new int[]{42, 2500, 3, 81920, 81920, 3, 5, -1, 0, 0, 4, 0, 1}, new int[]{43, 2000, 2, 81920, 81920, 3, 5, -1, 0, 0, 4, 0, 1}, new int[]{44, 2750, 3, 81920, 81920, 5, 7, -1, 0, 0, 4, 0, 1}, new int[]{45, 2000, 3, 81920, 81920, 3, 5, -1, 0, 0, 4, 0, 1}, new int[]{46, 750, 1, 81920, 81920, 2, 3, -1, 0, 0, 4, 0, 1}, new int[]{58, 1500, 2, 81920, 81920, 4, 5, 20, FixedPoint.stringToFP("1.5"), FixedPoint.stringToFP("-12"), 4, 0, 1}, new int[]{59, 1500, 2, 81920, 81920, 4, 5, 21, FixedPoint.stringToFP("-2.5"), FixedPoint.stringToFP("-18"), 4, 0, 1}, new int[]{62, 1250, 2, 81920, 81920, 4, 5, 22, FixedPoint.stringToFP("-2"), FixedPoint.stringToFP("-14"), 4, 0, 1}, new int[]{67, 350, 0, 81920, 81920, 2, 3, -1, 0, 0, 4, 1, 1}, new int[]{68, 300, 0, 81920, 81920, 1, 2, -1, 0, 0, 4, -1, 1}, new int[]{86, 0, 0, 81920, 81920, 2, 2, -1, 0, 0, 2, -1, 10}, new int[]{87, 0, 0, 81920, 81920, 2, 2, -1, 0, 0, 2, -1, 10}, new int[]{88, 0, 0, 81920, 81920, 2, 2, -1, 0, 0, 2, -1, 10}, new int[]{89, 0, 0, 81920, 81920, 2, 2, -1, 0, 0, 2, -1, 10}, new int[]{90, 0, 0, 81920, 81920, 2, 2, -1, 0, 0, 2, -1, 10}, new int[]{91, 400, 1, 81920, 81920, 3, 4, -1, 0, 0, 4, 1, 1}, new int[]{92, 400, 1, 81920, 81920, 3, 4, -1, 0, 0, 4, 1, 1}, new int[]{93, 400, 1, 81920, 81920, 4, 5, -1, 0, 0, 4, 0, 5}, new int[]{94, 400, 1, 81920, 81920, 4, 5, -1, 0, 0, 4, 0, 1}, new int[]{95, 400, 1, 81920, 81920, 1, 2, -1, 0, 0, 4, 0, 1}, new int[]{96, 400, 1, 81920, 81920, 1, 2, -1, 0, 0, 4, 0, 1}, new int[]{106, 750, 1, 81920, 81920, 1, 2, -1, 0, 0, 2, 0, 1}, new int[]{107, 600, 1, 81920, 81920, 3, 4, 32, FixedPoint.stringToFP("-2"), FixedPoint.stringToFP("-10"), 4, 0, 1}, new int[]{106, 1500, 1, 81920, 81920, 1, 2, -1, 0, 0, 2, 0, 1}, new int[]{136, 0, 0, 81920, 81920, 2, 2, -1, 0, 0, 2, -1, 10}, new int[]{138, 0, 0, 81920, 81920, 2, 2, -1, 0, 0, 2, -1, 10}, new int[]{139, 0, 0, 81920, 81920, 2, 2, -1, 0, 0, 2, -1, 10}, new int[]{140, 0, 0, 81920, 81920, 2, 2, -1, 0, 0, 2, -1, 10}, new int[]{141, 0, 0, 81920, 81920, 2, 2, -1, 0, 0, 2, -1, 10}, new int[]{106, 0, -1, 81920, 81920, 1, 2, -1, 0, 0, 2, 0, 1}, new int[]{145, 0, 0, 81920, 81920, 2, 2, -1, 0, 0, 2, -1, 10}, new int[]{146, 0, 0, 81920, 81920, 2, 2, -1, 0, 0, 2, -1, 10}};
    public static final int[][] cPowerUpTierData = {new int[]{2, 4, 327680, 327680, 524288, 10}, new int[]{4, 10, 327680, FixedPoint.stringToFP("6.5"), 524288, 20}, new int[]{10, 40, 327680, 589824, 524288, 40}, new int[]{40, 100, 327680, 589824, 524288, 60}};

    public ObjObstacle() {
        this.collBody = new CollBody();
    }

    @Override // com.fgol.game.GameObj
    public void reset() {
        super.reset();
        this.fpParticleSpawnTimer = 0;
        this.attachedSign = null;
        this.fpBillboardBrightness = cfpNeonBillboardBrightnessMax;
        this.destroyedByFire = false;
    }

    @Override // com.fgol.game.GameObj
    public void removeRefs(boolean recycle) {
        super.removeRefs(recycle);
        this.attachedSign = null;
    }

    @Override // com.fgol.game.GameObj
    public void initNewObj() {
        this.objType = 3;
        int[] table = cSpawnData[this.subType];
        this.animSet = table[0];
        int flags = table[12];
        int fpScaleMin = table[3];
        int fpScaleMax = table[4];
        if (fpScaleMin != fpScaleMax) {
            fpScaleMin = GameLogic.randRange(fpScaleMin, fpScaleMax);
        }
        this.fpScale = fpScaleMin;
        this.numHitsToChangeState = table[5];
        this.numHitsToDestroy = table[6];
        this.animState = 0;
        this.collideType = 2;
        this.fpMass = cfpDefaultBuildingMass;
        this.material = table[10];
        this.collBody.initInstance(getCollData(), this);
        setAnimState(1);
        initExtents(false);
        snapToGround(true, true, false);
        refreshCollision();
        if ((flags & 4) != 0) {
            this.drawLayer = 8;
        }
        if ((flags & 8) != 0) {
            this.drawLayer = 0;
        }
        if ((flags & 2) == 0) {
            world.insertObjToCollWorld(this);
        }
        if ((flags & 1) != 0) {
            int damageAnim = (this.subType == 30 || this.subType == 32 || this.subType == 38) ? 15 : 1;
            initDamageStates(damageAnim);
        }
        this.animSprite.pause(true);
        int signID = table[7];
        if (signID >= 0) {
            int signX = table[8];
            int signY = table[9];
            GameObj obj = world.allocateGameObj(3);
            tempPos[0] = this.fpPos[0] + signX;
            tempPos[1] = this.fpPos[1] + signY;
            obj.initNewObj(tempPos, null, signID);
            this.attachedSign = (ObjInteractive) obj;
            this.attachedSign.setAttachParent(this);
        }
        if (isInCollWorld()) {
            checkTelefrag();
        }
    }

    public void notifySignDetached() {
        this.attachedSign = null;
    }

    public void deleteAttachedSign() {
        this.attachedSign.requestDelete();
        this.attachedSign = null;
    }

    @Override // com.fgol.game.GameObj
    public void requestDelete() {
        if (this.attachedSign != null) {
            deleteAttachedSign();
        }
        super.requestDelete();
    }

    @Override // com.fgol.game.GameObj
    protected void updateMovement() {
    }

    @Override // com.fgol.game.GameObj
    public void process() {
        updateAmbientSound();
        updateFX();
        super.process();
    }

    protected void updateAmbientSound() {
        if (game.gameState != 3 && game.gameSubState != 1) {
            if (this.subType == 14 || this.subType == 15) {
                GameSoundManager.sfxPlayObject(this, 63);
            } else if (this.subType == 26 || this.subType == 27 || this.subType == 28 || this.subType == 29) {
                GameSoundManager.sfxPlayObject(this, 84);
            }
        }
    }

    private void damageSFX(boolean lastState) {
        switch (this.material) {
            case 2:
                if (lastState) {
                    SoundBank.sfxPlay(17, false, 100, 0);
                } else {
                    SoundBank.sfxPlay(19, false, 100, 0);
                }
                break;
            default:
                if (lastState) {
                    SoundBank.sfxPlay(132, false, 100, 0);
                } else {
                    SoundBank.sfxPlay(129, false, 100, 0);
                }
                break;
        }
    }

    @Override // com.fgol.game.GameObj
    public boolean shouldSaveDamage() {
        return true;
    }

    @Override // com.fgol.game.GameObj
    public void triggerNextDamageState(boolean straightToLastState, boolean onlyFX, boolean bulletHit, boolean explosionHit, int[] fpDamagePos) {
        if (this.fpDamageSwitchTimer <= 0) {
            if (onlyFX && bulletHit) {
                doBulletRicochetFX(fpDamagePos);
                return;
            }
            if (straightToLastState) {
                this.currentDamageState = this.numDamageStates - 1;
            }
            int w = this.fpSpriteExtents[2] >> 1;
            int h = this.fpSpriteExtents[3] >> 1;
            boolean lastState = this.currentDamageState == this.numDamageStates + (-1);
            if (explosionHit && lastState) {
                this.destroyedByFire = true;
            }
            switch (this.subType) {
                case 0:
                case 1:
                case 5:
                case 17:
                    damageSFX(lastState);
                    if (onlyFX) {
                        GameScreen.effects.create(0, 1, fpDamagePos, 65536);
                        ObjDebris.spawn(2, 1, fpDamagePos, 65536, 32768, this.fpScale, -1);
                        ObjDebris.spawn(1, 1, fpDamagePos, 65536, 32768, this.fpScale << 1, -1);
                    } else {
                        tempPos[0] = this.fpPos[0] - 262144;
                        tempPos[1] = this.fpPos[1];
                        GameScreen.effects.create(0, 1, tempPos, 131072);
                        tempPos[0] = this.fpPos[0] + 262144;
                        GameScreen.effects.create(0, 1, tempPos, 131072);
                        GameScreen.effects.create(3, 4, this.fpPos, 131072);
                        ObjDebris.spawn(1, 4, this.fpPos, w, h, this.fpScale, -1);
                        if (lastState) {
                            ObjDebris.spawn(5, 4, this.fpPos, w, h, this.fpScale, -1);
                            ObjDebris.spawn(5, 3, this.fpPos, w, h, this.fpScale, 6);
                            ObjDebris.spawn(5, 1, this.fpPos, w, h, this.fpScale, 7);
                        }
                    }
                    break;
                case 2:
                    damageSFX(lastState);
                    if (onlyFX) {
                        GameScreen.effects.create(0, 1, fpDamagePos, 65536);
                        ObjDebris.spawn(2, 1, fpDamagePos, 65536, 32768, this.fpScale, -1);
                        ObjDebris.spawn(1, 1, fpDamagePos, 65536, 32768, this.fpScale << 1, -1);
                    } else {
                        tempPos[0] = this.fpPos[0] - (w >> 1);
                        tempPos[1] = this.fpPos[1];
                        GameScreen.effects.create(0, 1, tempPos, 131072);
                        tempPos[0] = this.fpPos[0] + (w >> 1);
                        GameScreen.effects.create(0, 1, tempPos, 131072);
                        GameScreen.effects.create(3, 4, this.fpPos, 196608);
                        ObjDebris.spawn(1, 4, this.fpPos, w, h, this.fpScale, -1);
                        if (lastState) {
                            ObjDebris.spawn(5, 4, this.fpPos, w, h, this.fpScale, -1);
                            ObjDebris.spawn(5, 3, this.fpPos, w, h, this.fpScale, 6);
                            ObjDebris.spawn(5, 1, this.fpPos, w, h, this.fpScale, 7);
                            GameScreen.effects.create(2, 1, this.fpPos, 262144);
                            GameSoundManager.sfxPlayObject(this, 2);
                            ObjBlastRadius.spawn(0, this.fpPos, -1);
                            this.destroyedByFire = true;
                        }
                    }
                    break;
                case 3:
                case 4:
                case 7:
                case 9:
                case 10:
                case 14:
                case 15:
                case 16:
                case 27:
                case 29:
                case 31:
                    damageSFX(lastState);
                    if (onlyFX) {
                        GameScreen.effects.create(0, 1, fpDamagePos, 65536);
                        ObjDebris.spawn(2, 1, fpDamagePos, 65536, 32768, this.fpScale, -1);
                        ObjDebris.spawn(1, 1, fpDamagePos, 65536, 32768, this.fpScale << 1, -1);
                    } else {
                        tempPos[0] = this.fpPos[0] - (w >> 1);
                        tempPos[1] = this.fpPos[1];
                        GameScreen.effects.create(0, 1, tempPos, 262144);
                        tempPos[0] = this.fpPos[0] + (w >> 1);
                        GameScreen.effects.create(0, 1, tempPos, 262144);
                        GameScreen.effects.create(3, 4, this.fpPos, 196608);
                        ObjDebris.spawn(1, 4, this.fpPos, w, h, this.fpScale, -1);
                        if (lastState) {
                            ObjDebris.spawn(5, 4, this.fpPos, w, h, this.fpScale, -1);
                            ObjDebris.spawn(5, 3, this.fpPos, w, h, this.fpScale, 6);
                            ObjDebris.spawn(5, 1, this.fpPos, w, h, this.fpScale, 7);
                        }
                    }
                    break;
                case 6:
                case 8:
                case 13:
                case 18:
                case 28:
                    damageSFX(lastState);
                    if (onlyFX) {
                        GameScreen.effects.create(0, 1, fpDamagePos, 65536);
                        ObjDebris.spawn(2, 1, fpDamagePos, 65536, 32768, this.fpScale, -1);
                        ObjDebris.spawn(1, 1, fpDamagePos, 65536, 32768, this.fpScale << 1, -1);
                    } else {
                        tempPos[0] = this.fpPos[0] - (w >> 1);
                        tempPos[1] = this.fpPos[1];
                        GameScreen.effects.create(0, 1, tempPos, 131072);
                        tempPos[0] = this.fpPos[0] + (w >> 1);
                        GameScreen.effects.create(0, 1, tempPos, 131072);
                        GameScreen.effects.create(3, 4, this.fpPos, 131072);
                        ObjDebris.spawn(1, 4, this.fpPos, w, h, this.fpScale, -1);
                        if (lastState) {
                            ObjDebris.spawn(5, 2, this.fpPos, w, h, this.fpScale, -1);
                            ObjDebris.spawn(5, 1, this.fpPos, w, h, this.fpScale, 6);
                            ObjDebris.spawn(5, 1, this.fpPos, w, h, this.fpScale, 7);
                        }
                    }
                    break;
                case 11:
                    damageSFX(lastState);
                    if (onlyFX) {
                        GameScreen.effects.create(0, 1, fpDamagePos, 65536);
                        ObjDebris.spawn(2, 1, fpDamagePos, 65536, 32768, this.fpScale, -1);
                        ObjDebris.spawn(1, 1, fpDamagePos, 65536, 32768, this.fpScale << 1, -1);
                    } else {
                        for (int i = -w; i <= w; i += w >> 1) {
                            tempPos[0] = this.fpPos[0] + i;
                            tempPos[1] = this.fpPos[1];
                            GameScreen.effects.create(0, 1, tempPos, 262144);
                        }
                        tempPos[0] = this.fpPos[0] - (w >> 1);
                        tempPos[1] = this.fpPos[1];
                        GameScreen.effects.create(3, 4, tempPos, 196608);
                        tempPos[0] = this.fpPos[0] + (w >> 1);
                        tempPos[1] = this.fpPos[1];
                        GameScreen.effects.create(3, 4, tempPos, 196608);
                        ObjDebris.spawn(1, 4, this.fpPos, w, h, this.fpScale, -1);
                        if (lastState) {
                            ObjDebris.spawn(5, 8, this.fpPos, w, h, this.fpScale, -1);
                            ObjDebris.spawn(5, 3, this.fpPos, w, h, this.fpScale, 6);
                            ObjDebris.spawn(5, 1, this.fpPos, w, h, this.fpScale, 7);
                        }
                    }
                    break;
                case 12:
                case 26:
                    damageSFX(lastState);
                    if (onlyFX) {
                        GameScreen.effects.create(0, 1, fpDamagePos, 65536);
                        ObjDebris.spawn(2, 1, fpDamagePos, 65536, 32768, this.fpScale, -1);
                        ObjDebris.spawn(1, 1, fpDamagePos, 65536, 32768, this.fpScale << 1, -1);
                    } else {
                        for (int i2 = -h; i2 <= h; i2 += h >> 1) {
                            if (this.subType == 12) {
                                tempPos[0] = this.fpPos[0] - (w >> 1);
                                tempPos[1] = this.fpPos[1] + i2;
                            } else {
                                tempPos[0] = (this.fpPos[0] + (w >> 1)) - (w >> 3);
                                tempPos[1] = this.fpPos[1] + i2;
                            }
                            GameScreen.effects.create(0, 1, tempPos, 196608);
                        }
                        GameScreen.effects.create(3, 4, this.fpPos, 196608);
                        ObjDebris.spawn(1, 4, this.fpPos, w, h, this.fpScale, -1);
                        if (lastState) {
                            ObjDebris.spawn(5, 8, this.fpPos, w, h, this.fpScale, -1);
                            ObjDebris.spawn(5, 3, this.fpPos, w, h, this.fpScale, 6);
                            ObjDebris.spawn(5, 1, this.fpPos, w, h, this.fpScale, 7);
                        }
                    }
                    break;
                case 19:
                case 20:
                case 21:
                case 22:
                case 23:
                case 24:
                case 25:
                case 33:
                case 34:
                case 35:
                case 36:
                case 37:
                default:
                    damageSFX(lastState);
                    if (onlyFX) {
                        GameScreen.effects.create(0, 1, fpDamagePos, 65536);
                        ObjDebris.spawn(2, 1, fpDamagePos, 65536, 32768, this.fpScale, -1);
                        ObjDebris.spawn(1, 1, fpDamagePos, 65536, 32768, this.fpScale << 1, -1);
                    } else {
                        tempPos[0] = this.fpPos[0] - 262144;
                        tempPos[1] = this.fpPos[1];
                        GameScreen.effects.create(0, 1, tempPos, 131072);
                        tempPos[0] = this.fpPos[0] + 262144;
                        GameScreen.effects.create(0, 1, tempPos, 131072);
                        GameScreen.effects.create(3, 4, this.fpPos, 131072);
                        ObjDebris.spawn(1, 4, this.fpPos, w, h, this.fpScale, -1);
                        if (lastState) {
                            ObjDebris.spawn(5, 4, this.fpPos, w, h, this.fpScale, -1);
                            ObjDebris.spawn(5, 3, this.fpPos, w, h, this.fpScale, 6);
                            ObjDebris.spawn(5, 1, this.fpPos, w, h, this.fpScale, 7);
                        }
                    }
                    break;
                case 30:
                case 32:
                case 38:
                    damageSFX(lastState);
                    if (onlyFX) {
                        GameScreen.effects.create(0, 1, fpDamagePos, 65536);
                        ObjDebris.spawn(2, 1, fpDamagePos, 65536, 32768, this.fpScale, -1);
                        ObjDebris.spawn(1, 1, fpDamagePos, 65536, 32768, this.fpScale << 1, -1);
                    } else {
                        tempPos[0] = this.fpPos[0] - (w >> 1);
                        tempPos[1] = this.fpPos[1];
                        GameScreen.effects.create(0, 1, tempPos, 131072);
                        tempPos[0] = this.fpPos[0] + (w >> 1);
                        GameScreen.effects.create(0, 1, tempPos, 131072);
                        GameScreen.effects.create(3, 4, this.fpPos, 131072);
                        int overlayTint = (this.subType == 32 || this.subType == 38) ? -4194304 : 0;
                        if (lastState) {
                            ObjDebris.spawn(32, 5, this.fpPos, w, h, this.fpScale, -1, 0, overlayTint);
                            ObjDebris.spawn(32, 2, this.fpPos, w, h, this.fpScale, 6, 0, overlayTint);
                            ObjDebris.spawn(32, 1, this.fpPos, w, h, this.fpScale, 7, 0, overlayTint);
                        } else {
                            ObjDebris.spawn(32, 4, this.fpPos, w, h, (this.fpScale * 3) >> 2, -1, 0, overlayTint);
                        }
                    }
                    break;
            }
            if (!onlyFX && this.attachedSign != null) {
                this.attachedSign.triggerNextDamageState(true, false, false, explosionHit, this.attachedSign.fpPos);
                this.attachedSign = null;
            }
            if (!onlyFX) {
                triggerNextDamageStateInternal(21845);
            }
        }
    }

    @Override // com.fgol.game.GameObj
    protected void onDamageStateChanged(boolean finished) {
        MissionManager.get().onAction(2, this, this.fpPos[0], this.fpPos[1]);
        if (finished) {
            int[] table = cSpawnData[this.subType];
            MissionManager.get().onAction(3, this, this.fpPos[0], this.fpPos[1]);
            GameLogic gameLogic = game;
            GameLogic.player.awardPointsAndSpawnEnergyBall(table[1], 0, this.fpPos, true, true, true);
            if (game.numLives > 0) {
                GameSoundManager.playShipVox(164, false);
                int tier = table[2];
                if (tier >= 0) {
                    int[] powerTable = cPowerUpTierData[tier];
                    int powerup = getRandomPowerUpID();
                    GameLogic gameLogic2 = game;
                    if (GameLogic.player.ultimatePower) {
                        powerup = 1;
                    }
                    int param = 0;
                    switch (powerup) {
                        case 0:
                            param = shipStats.fpShieldTime;
                            break;
                        case 1:
                            param = GameLogic.randRange(powerTable[0], powerTable[1]) * 100;
                            break;
                        case 2:
                            param = powerTable[4];
                            break;
                        case 4:
                            param = 6553600;
                            break;
                    }
                    if (powerup == 4) {
                        checkSpawnRandomCrystal();
                    } else {
                        ObjPowerUp.spawn(this.fpPos, powerup, param);
                    }
                }
            }
            int rubbleType = table[11];
            if (rubbleType != -1) {
                int w = this.collBody.primRough.pmax[0] - this.collBody.primRough.pmin[0];
                ObjRubble.spawn(rubbleType, this.fpPos, w, this.spawner, this.destroyedByFire);
            }
            requestDelete();
            return;
        }
        initExtents(true);
        this.collBody.initInstance(getCollData(), this);
        snapToGround(true, true, false);
        refreshCollision();
    }

    public void doBulletRicochetFX(int[] fpHitPos) {
        SoundBank.sfxPlay(GameLogic.randRange(60, 61), false, 100, 0);
        switch (this.material) {
            case 2:
                int fx = 23;
                if (GameLogic.randRange(0, 3) == 0) {
                    fx = 22;
                }
                GameScreen.effects.create(fx, 4, fpHitPos, 65536);
                break;
            case 4:
                ObjDebris.spawn(5, 4, fpHitPos, 0, 0, 8192, -1);
                GameScreen.effects.create(0, 1, fpHitPos, 10922);
                break;
        }
    }

    protected void updateFX() {
        switch (this.subType) {
            case 20:
                updateFlashingBillboard();
                break;
            case 24:
                updateLargeHouseSmoke();
                break;
            case 26:
                updatePowerStationTowerSmoke();
                break;
            case 27:
                updatePowerStationLargeHallSmoke();
                break;
        }
    }

    private void updateFlashingBillboard() {
        int dt = GameApp.fp_deltatime;
        int newBrightness = GameLogic.randRange(cfpNeonBillboardBrightnessMin, cfpNeonBillboardBrightnessMax);
        this.fpBillboardBrightness = GameLogic.moveValue(this.fpBillboardBrightness, newBrightness, dt << 2);
    }

    @Override // com.fgol.game.GameObj
    public void paint(fgolGraphics g) {
        super.paint(g);
        if (this.subType == 20) {
            TiledLevel.worldToScreenPos(tempPos, this.fpPos);
            this.animSprite.blendMode = 1;
            this.animSprite.frame = 1;
            int c = (this.fpBillboardBrightness * 255) >> 16;
            this.animSprite.tintColor = (c << 16) | (-16777216) | (c << 8) | c;
            this.animSprite.paint(g, tempPos[0], tempPos[1]);
            this.animSprite.fpScale += this.animSprite.fpScale >> 5;
            int c2 = c >> 1;
            this.animSprite.tintColor = (c2 << 16) | (-16777216) | (c2 << 8) | c2;
            this.animSprite.paint(g, tempPos[0], tempPos[1]);
            this.animSprite.frame = 0;
        }
    }

    private void updatePowerStationTowerSmoke() {
        if (readyToSpawnParticle(cfpFastSmokeSpawnTime)) {
            if (this.currentDamageState == -1) {
                tempPos[0] = this.fpPos[0] + 393216;
                tempPos[1] = this.collBody.primRough.pmin[1] + 196608;
                GameScreen.effects.create(16, 1, tempPos, 65536, 1);
            } else {
                getBasePos(tempPos);
                int[] iArr = tempPos;
                iArr[0] = iArr[0] + 196608;
                GameScreen.effects.create(14, 1, tempPos, 131072, 1);
            }
        }
    }

    private void updatePowerStationLargeHallSmoke() {
        if (readyToSpawnParticle(cfpFastSmokeSpawnTime)) {
            if (this.currentDamageState == -1) {
                tempPos[0] = 671744;
                tempPos[1] = -753664;
                tempPos[0] = this.fpPos[0] + ((int) ((((long) tempPos[0]) * ((long) this.fpScale)) >> 16));
                tempPos[1] = this.fpPos[1] + ((int) ((((long) tempPos[1]) * ((long) this.fpScale)) >> 16));
                GameScreen.effects.create(17, 1, tempPos, 16384, 1);
                tempPos[0] = 917504;
                tempPos[1] = -753664;
                tempPos[0] = this.fpPos[0] + ((int) ((((long) tempPos[0]) * ((long) this.fpScale)) >> 16));
                tempPos[1] = this.fpPos[1] + ((int) ((((long) tempPos[1]) * ((long) this.fpScale)) >> 16));
                GameScreen.effects.create(17, 1, tempPos, 16384, 1);
                return;
            }
            getBasePos(tempPos);
            GameScreen.effects.create(14, 1, tempPos, 131072, 1);
        }
    }

    private void updateLargeHouseSmoke() {
        if (readyToSpawnParticle(cfpFastSmokeSpawnTime) && this.currentDamageState == -1) {
            tempPos[0] = -516096;
            tempPos[1] = -360448;
            tempPos[0] = this.fpPos[0] + ((int) ((((long) tempPos[0]) * ((long) this.fpScale)) >> 16));
            tempPos[1] = this.fpPos[1] + ((int) ((((long) tempPos[1]) * ((long) this.fpScale)) >> 16));
            GameScreen.effects.create(17, 1, tempPos, 8192, 1);
            tempPos[0] = 524288;
            tempPos[1] = -360448;
            tempPos[0] = this.fpPos[0] + ((int) ((((long) tempPos[0]) * ((long) this.fpScale)) >> 16));
            tempPos[1] = this.fpPos[1] + ((int) ((((long) tempPos[1]) * ((long) this.fpScale)) >> 16));
            GameScreen.effects.create(17, 1, tempPos, 8192, 1);
        }
    }

    protected boolean readyToSpawnParticle(int spawnTime) {
        int dt = GameApp.fp_deltatime;
        this.fpParticleSpawnTimer -= dt;
        if (this.fpParticleSpawnTimer > 0) {
            return false;
        }
        this.fpParticleSpawnTimer = spawnTime;
        return true;
    }

    public void getBasePos(int[] out) {
        CollPrimitive pr = this.collBody.primRough;
        out[0] = (pr.pmin[0] + pr.pmax[0]) >> 1;
        out[1] = this.collBody.primRough.pmax[1];
    }

    public boolean isObjInsideCoolingTower(GameObj obj) {
        if (obj.collBody == null) {
            return false;
        }
        CollPrimitive[] prims = this.collBody.primInstance;
        int x0 = prims[0].pmax[0] - 32768;
        int y0 = prims[0].pmin[1];
        int x1 = prims[1].pmin[0] + 32768;
        int y1 = prims[2].pmin[1] + 32768;
        CollPrimitive pr = obj.collBody.primRough;
        return pr.pmin[0] >= x0 && pr.pmax[0] <= x1 && pr.pmin[1] >= y0 && pr.pmax[1] <= y1;
    }

    public static int getPredictedWidth(int getSubType) {
        int[] table = cSpawnData[getSubType];
        if ((table[12] & 2) != 0) {
            return -1;
        }
        int getAnimSet = table[0];
        ImageSequence[] gfxs = AnimData.animSets[getAnimSet];
        ImageSequence gfx = gfxs[0];
        int w = gfx.getClipRectWidth(0);
        return ((int) ((((long) (w * TiledLevel.cfpMetresPerScreenPixelX)) * ((long) table[4])) >> 16)) + 32768;
    }

    public static int getRandomPowerUpID() {
        int r = GameLogic.randRange(0, 99);
        if (r < 28) {
            return 0;
        }
        int p = 28 + 30;
        if (r < p) {
            return 1;
        }
        if (r < p + 7) {
            return 2;
        }
        return 4;
    }

    public static boolean isHouse(int obstacleId) {
        return obstacleId == 0 || obstacleId == 5 || obstacleId == 24 || obstacleId == 25;
    }

    /* MERGED from vineflower: bytecode fingerprint matches (tools/merge_methods.py) */
   @Override
   public void saveState(DataOutputStream var1) throws IOException {
      byte var3 = 1;
      super.saveState(var1);
      var1.writeInt(this.fpParticleSpawnTimer);
      var1.writeInt(GameLogic.getObjSaveIndex(this.attachedSign));
      var1.writeInt(this.fpBillboardBrightness);
      byte var2;
      if (this.destroyedByFire) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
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
        this.fpParticleSpawnTimer = inputStream.readInt();
        this.attachedSign = (ObjInteractive) GameLogic.getObjFromSaveIndex(inputStream.readInt());
        this.fpBillboardBrightness = inputStream.readInt();
        this.destroyedByFire = inputStream.readInt() != 0;
        if (inputStream.readInt() != 0) {
            this.collBody.initInstance(getCollData(), this);
        }
    }
}
