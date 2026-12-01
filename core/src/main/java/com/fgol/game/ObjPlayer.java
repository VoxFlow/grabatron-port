package com.fgol.game;

import com.fgol.lib.gfx.BaseScreen;
import com.fgol.lib.gfx.ImageSequence;
import com.fgol.lib.sys.FixedPoint;
import com.fgol.lib.sys.VecMath;
import com.fgol.platform.graphics.fgolGraphics;
import com.fgol.platform.system.SoundBank;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class ObjPlayer extends GameObj {
    public static final int cForcedTurnLeftEdge = 1;
    public static final int cForcedTurnRightEdge = 2;
    public static final int cForcedTurnTopEdge = 4;
    public static final int cNumLinks = 10;
    public static final int cNumLinksCollapsed = 2;
    public static final int cUltraHardPoints = 250000;
    public static final int cfpAbductParticleRate = 655360;
    public static final int cfpAbductParticleTime = 6553;
    public static final int cfpAbductPauseTime = 65536;
    public static final int cfpChainAttachOffsetDown = 131072;
    public static final int cfpChainAttachOffsetUp = -196608;
    public static final int cfpClawDiameter = 262144;
    public static final int cfpClawRadius = 131072;
    public static final int cfpClawSoundVolume = 80;
    public static final int cfpCrashExplodingTime = 32768;
    public static final int cfpCrashExplosionSpawnRadius = 786432;
    public static final int cfpCrashExplosionSpawnRate = 524288;
    public static final int cfpCrashExplosionSpawnTime = 8192;
    public static final int cfpCrashPostExplosionTime = 196608;
    public static final int cfpCrashSmokeSpawnRate = 1048576;
    public static final int cfpCrashSmokeSpawnTime = 4096;
    public static final int cfpCrashSmokingTimeMax = 196608;
    public static final int cfpCrashSmokingTimeMin = 65536;
    public static final int cfpDefaultClawScale = 65536;
    public static final int cfpDustParticleRate = 1048576;
    public static final int cfpDustParticleTime = 4096;
    public static final int cfpLowEnergyAlertThreshold = 3276800;
    public static final int cfpMaxSaucerRot = 524288;
    public static final int cfpPowerUpFlashTime = 131072;
    public static final int cfpRandomHealthAmount = 1966080;
    public static final int cfpSmartBombTime = 65536;
    public static final int cfpTurnAroundExitMarginX = 2621440;
    public static final int cfpTurnAroundExitMarginY = 1310720;
    public static final int cfpTurnAroundTriggerPointY = 1310720;
    public static final int cfpTurnAroundTriggerWidth = 4194304;
    public static final int eChainStateCollapsing = 3;
    public static final int eChainStateDown = 2;
    public static final int eChainStateExpanding = 1;
    public static final int eChainStateUp = 0;
    public static final int eClawStateClosed = 2;
    public static final int eClawStateClosing = 1;
    public static final int eClawStateOpen = 0;
    public static final int eClawStateOpening = 3;
    public static final int eCrashExploded = 2;
    public static final int eCrashNone = 0;
    public static final int eCrashSmoking = 1;
    public static final int eCrashWarping = 3;
    public static final String strTurnAround = "TURN AROUND!";
    public static final String strTurnBack = "WARNING! TURN BACK!";
    public int abductedObjCollideType;
    public boolean abductedObjInCollWorld;
    public int animSetClaw;
    public int animSetLink;
    public boolean chainAffectedByCollision;
    public boolean chainSlowExpand;
    public int chainState;
    public int clawState;
    public CollBody collBodyClaw;
    public int crashState;
    public boolean doneFinalCrashParticles;
    public boolean forceDrop;
    public boolean forceRetract;
    public int forcedTurnDirFlags;
    public int fpAbductParticleTimer;
    public int fpAbductPauseTimer;
    public int fpBlendedIdleFrame;
    public int fpChainAttachOffset;
    public int fpClawStuckAmount;
    public int fpCrashParticleSpawnTimer;
    public int fpCrashStateTime;
    public int fpCurrentClawScale;
    public int fpDamageSparkFactor;
    public int fpDamageSparkFlicker;
    public int fpDustParticleSpawnTimer;
    public int fpDyingAngleWibble;
    public int fpGlowFactor;
    public int fpGrabLockTimer;
    public int fpGrabbedObjStuckAmount;
    public int fpHealth;
    public int fpHealthDrainRate;
    public int fpHitReactWibbleFactor;
    public int fpIdleWibblePhase;
    public int fpMaxHealth;
    public int fpMovementSpeedFast;
    public int fpMovementSpeedSlow;
    public int fpPowerUpTime;
    public int fpRotClaw;
    public int fpScaleClaw;
    public int fpScrapeSoundTimer;
    public int fpTurnAroundTriggerPointMaxX;
    public int fpTurnAroundTriggerPointMinX;
    public int fpTurnAroundTriggerPointMinY;
    public boolean gotDeathZoneWarning;
    public GameObj grabbedObj;
    public boolean grabbedObjLocked;
    public boolean inForcedTurn;
    public GameObj lastGrabbedObj;
    public boolean losingLastLife;
    public int queuedPoints;
    public int samWarningTimer;
    public int smartBombTimer;
    public AnimSprite sprDeathSpark;
    private int tempGrabbedObjRot;
    public boolean ultimatePower;
    public Weapon weapon;
    public static final int cfpDebugFastHealthDrainRate = FixedPoint.stringToFP("64");
    public static final int cfpSaucerMass = FixedPoint.stringToFP("1");
    public static final int cfpClawMass = FixedPoint.stringToFP("0.2");
    public static final int cfpLinkMass = FixedPoint.stringToFP("0.05");
    public static final int cfpSlowMovementScale = FixedPoint.stringToFP("0.8");
    public static final int cfpAirDrag = FixedPoint.stringToFP("0.05");
    public static final int cfpTiltAccelleration = FixedPoint.stringToFP("1.8");
    public static final int cfpInertiaBlend = FixedPoint.stringToFP("8.0");
    public static final int cfpInertiaBlendHeavy = FixedPoint.stringToFP("6.0");
    public static final int cfpLinkLength = FixedPoint.stringToFP("1.25");
    public static final int cfpChainLength = cfpLinkLength * 10;
    public static final int cfpClawGrabOffsetY = FixedPoint.stringToFP("1.2");
    public static final int cfpClawGrabSize = FixedPoint.stringToFP("4.0");
    public static final int cfpMaxClawRot = FixedPoint.stringToFP("32");
    public static final int cfpCorrectGrabbedObjSpeed = FixedPoint.stringToFP("16.0");
    public static final int cfpCorrectGrabbedAnchoredObjSpeed = FixedPoint.stringToFP("32.0");
    public static final int cfpClawAttachOffset = FixedPoint.stringToFP("-2.25");
    public static final int cfpStuckObjAmountMin = FixedPoint.stringToFP("0.1");
    public static final int cfpStuckObjAmountBreak = FixedPoint.stringToFP("3.0");
    public static final int cfpStuckObjAmountReduceRate = FixedPoint.stringToFP("0.1");
    public static final int cfpStuckClawAmountMin = FixedPoint.stringToFP("0.2");
    public static final int cfpStuckClawAmountBreak = FixedPoint.stringToFP("6.0");
    public static final int cfpStuckClawAmountReduceRate = FixedPoint.stringToFP("0.2");
    public static final int cfpAnchoredClawAmountMin = FixedPoint.stringToFP("0.5");
    public static final int cfpGrabLockTime = FixedPoint.stringToFP("0.75");
    public static final int cfpImpactDamageScale = FixedPoint.stringToFP("0.09");
    public static final int[][] cHealthDrainTable = {new int[]{0, FixedPoint.stringToFP("2.5")}, new int[]{100000, FixedPoint.stringToFP("3")}, new int[]{200000, FixedPoint.stringToFP("3.5")}, new int[]{400000, FixedPoint.stringToFP("4")}, new int[]{800000, FixedPoint.stringToFP("5")}};
    public static final int[][] cScoreCrystalsTable = {new int[]{50000, 1, 2}, new int[]{100000, 2, 2}, new int[]{200000, 2, 2}, new int[]{400000, 2, 2}, new int[]{600000, 2, 2}, new int[]{800000, 2, 2}, new int[]{1000000, 1, 3}};
    public static final int[] cExtraLifeScoreTable = {500000};
    private static int[] tempPosClaw = new int[2];
    static boolean firstRelease = true;
    static int touchHeldTime = 0;
    public int[] fpPosClaw = new int[2];
    public int[] fpPosClawGrab = new int[2];
    public int[] fpVelClaw = new int[2];
    public AnimSprite[] animSpriteLinks = new AnimSprite[10];
    public ChainLink[] links = new ChainLink[10];
    private int[] fpOldGrabbedObjPos = new int[2];
    private int[] tempGrabbedObjPos = new int[2];
    public int[] fpLastGoodPos = new int[2];
    float fpAutoRetractTimer = 0.0f;
    public AnimSprite animSpriteClaw = new AnimSprite();

    public ObjPlayer() {
        for (int i = 0; i < 10; i++) {
            this.animSpriteLinks[i] = new AnimSprite();
            this.links[i] = new ChainLink();
        }
        this.sprDeathSpark = new AnimSprite();
    }

    @Override // com.fgol.game.GameObj
    public void reset() {
        super.reset();
        this.animSetClaw = 0;
        int[] iArr = this.fpPosClaw;
        this.fpPosClaw[1] = 0;
        iArr[0] = 0;
        int[] iArr2 = this.fpPosClawGrab;
        this.fpPosClawGrab[1] = 0;
        iArr2[0] = 0;
        this.fpRotClaw = 0;
        this.fpScaleClaw = 65536;
        int[] iArr3 = this.fpVelClaw;
        this.fpVelClaw[1] = 0;
        iArr3[0] = 0;
        this.animSetLink = 0;
        for (int i = 0; i < 10; i++) {
            this.links[i].reset();
        }
        this.clawState = 0;
        this.chainState = 2;
        this.lastGrabbedObj = null;
        this.grabbedObj = null;
        this.fpChainAttachOffset = -196608;
        this.fpCurrentClawScale = 65536;
        this.grabbedObjLocked = false;
        this.fpGrabbedObjStuckAmount = 0;
        this.fpClawStuckAmount = 0;
        this.forceDrop = false;
        this.forceRetract = false;
        this.chainSlowExpand = false;
        this.fpGrabLockTimer = 0;
        this.chainAffectedByCollision = false;
        int[] iArr4 = this.fpLastGoodPos;
        this.fpLastGoodPos[1] = 0;
        iArr4[0] = 0;
        this.collBodyClaw = null;
        this.fpBlendedIdleFrame = 0;
        this.fpIdleWibblePhase = 0;
        this.fpHitReactWibbleFactor = 0;
        this.fpHealth = 6553600;
        this.fpHealthDrainRate = 0;
        this.fpMaxHealth = 6553600;
        this.fpMovementSpeedFast = 3276800;
        this.fpMovementSpeedSlow = 1638400;
        this.crashState = 0;
        this.fpCrashStateTime = 0;
        this.fpCrashParticleSpawnTimer = 0;
        this.fpDamageSparkFactor = 0;
        this.fpDamageSparkFlicker = 0;
        this.fpDyingAngleWibble = 0;
        this.doneFinalCrashParticles = false;
        this.losingLastLife = false;
        this.fpAbductPauseTimer = 0;
        this.fpAbductParticleTimer = 0;
        this.fpGlowFactor = 0;
        this.fpDustParticleSpawnTimer = 0;
        this.fpScrapeSoundTimer = 0;
        this.inForcedTurn = false;
        this.forcedTurnDirFlags = 0;
        this.fpPowerUpTime = 0;
        this.ultimatePower = false;
        this.queuedPoints = 0;
        this.smartBombTimer = 0;
        this.samWarningTimer = 0;
        this.gotDeathZoneWarning = false;
    }

    @Override // com.fgol.game.GameObj
    public void removeRefs(boolean recycle) {
        super.removeRefs(recycle);
        if (!recycle) {
            this.animSpriteClaw = null;
            for (int i = 0; i < 10; i++) {
                this.animSpriteLinks[i] = null;
            }
            this.sprDeathSpark = null;
        }
        this.lastGrabbedObj = null;
        this.grabbedObj = null;
        this.collBodyClaw = null;
    }

    @Override // com.fgol.game.GameObj
    public void initNewObj() {
        this.objType = 1;
        this.drawLayer = 7;
        this.animSet = shipStats.shipAnimSet;
        this.animState = 0;
        this.collideType = 3;
        this.fpMass = cfpSaucerMass;
        this.material = 2;
        setAnimState(1);
        this.animSprite.pause(true);
        initExtents(false);
        this.animSetClaw = shipStats.clawAnimSet;
        this.fpPosClaw[0] = this.fpPos[0];
        this.fpPosClaw[1] = this.fpPos[1] + cfpChainLength;
        int idx = AnimData.findAnim(this.animSetClaw, 1);
        if (idx != -1) {
            this.animSpriteClaw.startAnim(AnimData.animSets[this.animSetClaw][idx], idx, true, true, false, 65536);
            this.animSpriteClaw.pause(true);
        }
        this.animSetLink = shipStats.linkAnimSet;
        int idx2 = AnimData.findAnim(this.animSetLink, 1);
        for (int i = 0; i < 10; i++) {
            this.animSpriteLinks[i].startAnim(AnimData.animSets[this.animSetLink][idx2], idx2, false, false, false, 65536);
        }
        initChain();
        this.fpHealthDrainRate = cHealthDrainTable[0][1];
        this.fpMaxHealth = shipStats.fpMaxHealth;
        this.fpMovementSpeedFast = shipStats.fpShipSpeed;
        this.fpMovementSpeedSlow = (int) ((((long) this.fpMovementSpeedFast) * ((long) cfpSlowMovementScale)) >> 16);
        this.fpHealth = this.fpMaxHealth;
        setAIState(1);
        this.collBody = new CollBody();
        this.collBody.initInstance(CollData.get(this.animSet, 0), this);
        world.insertObjToCollWorld(this);
        this.collBodyClaw = new CollBody();
        this.collBodyClaw.initInstance(CollData.get(this.animSetClaw, 0), this.fpPosClaw, this.fpRotClaw, this.fpScale, false);
        this.fpTurnAroundTriggerPointMinX = 4194304;
        this.fpTurnAroundTriggerPointMaxX = TiledLevel.fpWorldMaxX - 4194304;
        this.fpTurnAroundTriggerPointMinY = 1310720;
        ImageSequence gfxSpark = GameScreen.effects.getImageSequence(14);
        this.sprDeathSpark.startAnim(gfxSpark, 14, true, false, false, 65536);
        switch (ScreenUpgrades.ship) {
            case 0:
            case 1:
            case 2:
            case 3:
            case 4:
                if (ScreenUpgrades.weaponUnlocked[0]) {
                    this.weapon = new MissileWeapon();
                }
                break;
        }
    }

    @Override // com.fgol.game.GameObj
    public int getDrawLayer() {
        return this.drawLayer;
    }

    @Override // com.fgol.game.GameObj
    public void paint(fgolGraphics g) {
        if (this.crashState != 2) {
            if ((this.crashState != 3 || (this.fpCrashStateTime % 8192 >= 4096 && !this.doneFinalCrashParticles)) && game.gameState != 1) {
                int baseScale = (int) ((((long) this.fpScale) * ((long) TiledLevel.fpCameraZoomScale)) >> 16);
                if (this.chainState != 0) {
                    for (int i = 0; i < 10; i++) {
                        if (this.links[i].fpCollapseScale != 0) {
                            AnimSprite spr = this.animSpriteLinks[i];
                            spr.flipped = false;
                            spr.fpRot = this.links[i].fpRot & 16777215;
                            spr.fpScale = baseScale;
                            spr.tintColor = -1;
                            spr.blendMode = 0;
                            TiledLevel.worldToScreenPos(tempPos, this.links[i].fpPosCentre);
                            spr.paint(g, tempPos[0], tempPos[1]);
                        }
                    }
                }
                if (this.weapon != null) {
                    this.weapon.draw(g);
                }
                TiledLevel.worldToScreenPos(tempPos, this.fpPos);
                TiledLevel.worldToScreenPos(tempPos2, this.fpPosClaw);
                this.animSpriteClaw.flipped = false;
                this.animSpriteClaw.fpRot = this.fpRotClaw;
                this.animSpriteClaw.fpScale = (int) ((((long) this.fpScaleClaw) * ((long) TiledLevel.fpCameraZoomScale)) >> 16);
                this.animSpriteClaw.tintColor = -1;
                this.animSpriteClaw.blendMode = 0;
                this.animSpriteClaw.paint(g, tempPos2[0], tempPos2[1]);
                this.animSprite.flipped = !this.facingRight;
                this.animSprite.fpRot = this.fpRot;
                this.animSprite.fpScale = baseScale;
                this.animSprite.tintColor = (this.fpFadeAlpha >= 65536 ? -16777216 : ((this.fpFadeAlpha * 255) >> 16) << 24) | this.tintColor;
                this.animSprite.blendMode = 0;
                this.animSprite.paint(g, tempPos[0], tempPos[1]);
                if (this.fpGlowFactor > 0) {
                    int c = (this.fpGlowFactor * 255) >> 16;
                    this.animSprite.tintColor = (-16777216) | (c << 16) | (c << 8) | c;
                    this.animSprite.blendMode = 1;
                    this.animSprite.fpScale = (int) ((((long) this.animSprite.fpScale) * ((long) (65536 + (this.fpGlowFactor >> 3)))) >> 16);
                    this.animSprite.paint(g, tempPos[0], tempPos[1]);
                    this.animSprite.fpScale = (int) ((((long) this.animSprite.fpScale) * 73728) >> 16);
                    this.animSprite.paint(g, tempPos[0], tempPos[1]);
                }
                if (this.fpPowerUpTime > 0) {
                    boolean on = true;
                    if (this.fpPowerUpTime < 131072 && (this.fpPowerUpTime & 4096) < 2048) {
                        on = false;
                    }
                    if (on) {
                        this.animSprite.blendMode = 1;
                        int t = ((-this.fpPowerUpTime) >> 0) & 65535;
                        int cNumber = this.ultimatePower ? 4 : 2;
                        for (int i2 = 0; i2 < cNumber; i2++) {
                            t = (((65536 / cNumber) * i2) + t) & 65535;
                            int c2 = FixedPoint.sinLut(t << 7);
                            if (c2 < 0) {
                                c2 = 0;
                            } else if (c2 > 65536) {
                                c2 = 65536;
                            }
                            int col = (c2 * 255) >> 16;
                            this.animSprite.tintColor = (this.ultimatePower ? col << 16 : col << 8) | (-16777216);
                            this.animSprite.fpScale = (int) ((((long) baseScale) * ((long) (65536 + t))) >> 16);
                            this.animSprite.paint(g, tempPos[0], tempPos[1]);
                        }
                    }
                }
                if (this.fpDamageSparkFactor > 0) {
                    this.sprDeathSpark.flipped = this.animSprite.flipped;
                    this.sprDeathSpark.fpRot = this.animSprite.fpRot;
                    this.sprDeathSpark.fpScale = this.animSprite.fpScale;
                    int c3 = this.fpDamageSparkFlicker;
                    int colScale = this.fpDamageSparkFactor;
                    int c4 = (c3 * colScale) >> 16;
                    int cr = c4 >> 2;
                    int cg = c4 >> 1;
                    this.sprDeathSpark.tintColor = (-16777216) | c4 | (cg << 8) | (cr << 16);
                    this.sprDeathSpark.blendMode = 1;
                    this.sprDeathSpark.paint(g, tempPos[0], tempPos[1]);
                    this.sprDeathSpark.fpScale += this.sprDeathSpark.fpScale >> 4;
                    this.sprDeathSpark.paint(g, tempPos[0], tempPos[1]);
                }
            }
        }
    }

    @Override // com.fgol.game.GameObj
    public void process() {
        updateSound();
        updateCrashing();
        updateGlowing();
        updateGroundParticleSpawning();
        updateMiscPlayerStuff();
        if (this.weapon != null) {
            this.weapon.update();
        }
        super.process();
    }

    @Override // com.fgol.game.GameObj
    protected void updateAnimation() {
        if (this.animState == 1) {
            updateIdleAnim();
        }
        super.updateAnimation();
        if (!this.hidden) {
            int dt = GameApp.fp_deltatime;
            if (this.fpAnimScaleRate != 65536) {
                dt = (int) ((((long) dt) * ((long) this.fpAnimScaleRate)) >> 16);
            }
            this.animSpriteClaw.animate(dt);
            if (this.fpDamageSparkFactor > 0) {
                this.sprDeathSpark.animate(dt << 1);
            }
        }
    }

    public void updateIdleAnim() {
        int speedx = this.fpVel[0];
        int frame = (int) ((((long) speedx) << 16) / ((long) this.fpMovementSpeedFast));
        if (frame < -65536) {
            frame = -65536;
        } else if (frame > 65536) {
            frame = 65536;
        }
        this.fpIdleWibblePhase += (int) ((8388608 * ((long) GameApp.fp_deltatime)) >> 16);
        this.fpIdleWibblePhase &= 16777215;
        int fpWibble = FixedPoint.sinLut(this.fpIdleWibblePhase) >> 3;
        int frame2 = ((int) ((((long) frame) * 57344) >> 16)) + fpWibble;
        if (frame2 < -65536) {
            frame2 = -65536;
        } else if (frame2 > 65536) {
            frame2 = 65536;
        }
        int step = GameApp.fp_deltatime * 2;
        this.fpBlendedIdleFrame = GameLogic.moveValueWithDamping(this.fpBlendedIdleFrame, frame2, step, 16384, 32768);
        if (this.fpHitReactWibbleFactor > 0) {
            this.fpBlendedIdleFrame = (int) ((((long) (65536 - this.fpHitReactWibbleFactor)) * ((long) this.fpBlendedIdleFrame)) >> 16);
            this.fpBlendedIdleFrame += GameLogic.randRange(-this.fpHitReactWibbleFactor, this.fpHitReactWibbleFactor);
            this.fpHitReactWibbleFactor -= GameApp.fp_deltatime;
            this.fpHitReactWibbleFactor = this.fpHitReactWibbleFactor > 0 ? this.fpHitReactWibbleFactor : 0;
        }
        this.facingRight = this.fpBlendedIdleFrame <= 0;
        this.animSprite.frame = ((this.fpBlendedIdleFrame < 0 ? -this.fpBlendedIdleFrame : this.fpBlendedIdleFrame) * (this.animSprite.gfx.numFrames - 1)) >> 16;
    }

    @Override // com.fgol.game.GameObj
    protected void updateMovement() {
        int i = GameApp.fp_deltatime;
        super.updateMovement();
        updateChainAndClawMovement();
        if (this.grabbedObj != null) {
            updateGrabbedObjMovement();
        }
    }

    public void getChainAttachPoint(int[] out) {
        transformPointY(out, this.fpChainAttachOffset);
    }

    public void getClawAttachPoint(int[] out) {
        int y = (int) ((((long) cfpClawAttachOffset) * ((long) this.fpScaleClaw)) >> 16);
        int fpSin = FixedPoint.sinLut(this.fpRotClaw);
        int fpCos = FixedPoint.sinLut(this.fpRotClaw + 4194304);
        int rx = -((int) ((((long) y) * ((long) fpSin)) >> 16));
        int ry = (int) ((((long) y) * ((long) fpCos)) >> 16);
        out[0] = this.fpPosClaw[0] + rx;
        out[1] = this.fpPosClaw[1] + ry;
    }

    public void getClawExtentsRect(int[] out) {
        getClawAttachPoint(tempPos);
        out[0] = tempPos[0] - 196608;
        out[1] = tempPos[1] - 196608;
        out[2] = 393216;
        out[3] = 393216;
    }

    public void initChain() {
        ChainLink.root = this;
        ChainLink prev = null;
        int i = 0;
        while (i < 10) {
            ChainLink next = i == 9 ? null : this.links[i + 1];
            int frac = (i << 16) / 9;
            this.links[i].init(prev, next, frac);
            prev = this.links[i];
            i++;
        }
        int[] iArr = this.fpVelClaw;
        this.fpVelClaw[1] = 0;
        iArr[0] = 0;
        collapseChain();
    }

    public void collapseChain() {
        this.fpChainAttachOffset = -196608;
        this.chainState = 0;
        for (int i = 0; i < 10; i++) {
            ChainLink link = this.links[i];
            link.collapse = true;
            link.fpCollapseScale = 0;
        }
    }

    private void pullClawToLastLink(int fpPull) {
        if (this.grabbedObj == null || this.grabbedObj.collideType != 2) {
            ChainLink lastLink = this.links[9];
            getClawAttachPoint(tempPos);
            tempPos[0] = lastLink.fpPosEnd[0] - tempPos[0];
            tempPos[1] = lastLink.fpPosEnd[1] - tempPos[1];
            tempPos[0] = (int) ((((long) tempPos[0]) * ((long) fpPull)) >> 16);
            tempPos[1] = (int) ((((long) tempPos[1]) * ((long) fpPull)) >> 16);
            this.fpPosClaw[0] = this.fpPosClaw[0] + tempPos[0];
            this.fpPosClaw[1] = this.fpPosClaw[1] + tempPos[1];
        }
    }

    private void pullCraftToFirstLink(int fpPull) {
        ChainLink firstLink = this.links[0];
        getChainAttachPoint(tempPos);
        tempPos[0] = firstLink.fpPosStart[0] - tempPos[0];
        tempPos[1] = firstLink.fpPosStart[1] - tempPos[1];
        tempPos[0] = (int) ((((long) tempPos[0]) * ((long) fpPull)) >> 16);
        tempPos[1] = (int) ((((long) tempPos[1]) * ((long) fpPull)) >> 16);
        this.fpPos[0] = this.fpPos[0] + tempPos[0];
        this.fpPos[1] = this.fpPos[1] + tempPos[1];
    }

    private void pullClawToGrabbedObj() {
        if (this.grabbedObjLocked) {
            int[] iArr = tempPos;
            tempPos[1] = 0;
            iArr[0] = 0;
        } else {
            int fpStep = (int) ((((long) cfpCorrectGrabbedAnchoredObjSpeed) * ((long) GameApp.fp_deltatime)) >> 16);
            tempPos[0] = this.grabbedObj.fpPos[0] - this.fpPosClawGrab[0];
            tempPos[1] = this.grabbedObj.fpPos[1] - this.fpPosClawGrab[1];
            tempPos[0] = GameLogic.moveValueWithDamping(0, tempPos[0], fpStep, 65536, 8192);
            tempPos[1] = GameLogic.moveValueWithDamping(0, tempPos[1], fpStep, 65536, 8192);
            if (tempPos[0] > -16 && tempPos[0] < 16 && tempPos[1] > -16 && tempPos[1] < 16) {
                this.grabbedObjLocked = true;
            }
        }
        this.fpPosClawGrab[0] = this.fpPosClawGrab[0] + tempPos[0];
        this.fpPosClawGrab[1] = this.fpPosClawGrab[1] + tempPos[1];
        tempPos2[0] = this.fpPosClaw[0];
        tempPos2[1] = this.fpPosClaw[1];
        this.fpPosClaw[0] = this.fpPosClawGrab[0] - ((int) ((((long) cfpClawGrabOffsetY) * ((long) (-FixedPoint.sinLut(this.fpRotClaw)))) >> 16));
        this.fpPosClaw[1] = this.fpPosClawGrab[1] - ((int) ((((long) cfpClawGrabOffsetY) * ((long) FixedPoint.sinLut(this.fpRotClaw + 4194304))) >> 16));
    }

    public void snapClawToGrabbedObj() {
        if (this.grabbedObjLocked) {
            int[] iArr = tempPos;
            tempPos[1] = 0;
            iArr[0] = 0;
        } else {
            tempPos[0] = this.grabbedObj.fpPos[0] - this.fpPosClawGrab[0];
            tempPos[1] = this.grabbedObj.fpPos[1] - this.fpPosClawGrab[1];
            if (tempPos[0] > -16 && tempPos[0] < 16 && tempPos[1] > -16 && tempPos[1] < 16) {
                this.grabbedObjLocked = true;
            }
        }
        this.fpPosClawGrab[0] = this.fpPosClawGrab[0] + tempPos[0];
        this.fpPosClawGrab[1] = this.fpPosClawGrab[1] + tempPos[1];
        tempPos2[0] = this.fpPosClaw[0];
        tempPos2[1] = this.fpPosClaw[1];
        this.fpPosClaw[0] = this.fpPosClawGrab[0] - ((int) ((((long) cfpClawGrabOffsetY) * ((long) (-FixedPoint.sinLut(this.fpRotClaw)))) >> 16));
        this.fpPosClaw[1] = this.fpPosClawGrab[1] - ((int) ((((long) cfpClawGrabOffsetY) * ((long) FixedPoint.sinLut(this.fpRotClaw + 4194304))) >> 16));
    }

    private void updateChainAndClawMovement() {
        tempPosClaw[0] = this.fpPosClaw[0];
        tempPosClaw[1] = this.fpPosClaw[1];
        for (int i = 0; i < 10; i++) {
            this.links[i].updateMovementFirstPass();
        }
        for (int i2 = 0; i2 < 10; i2++) {
            this.links[i2].updateMovementSecondPass();
        }
        this.chainAffectedByCollision = false;
        pullClawToLastLink(65536);
        if (this.chainState != 0) {
            if (this.chainState != 3) {
                world.checkFixClawTunneling(tempPosClaw);
            }
            checkClawGroundCollision();
        }
        if (this.grabbedObj != null && this.grabbedObj.collideType == 2) {
            pullClawToGrabbedObj();
        }
        for (int i3 = 9; i3 >= 0; i3--) {
            this.links[i3].updateMovementThirdPass();
        }
        tempPos2[0] = this.fpPos[0];
        tempPos2[1] = this.fpPos[1];
        pullCraftToFirstLink(65536);
        checkStuckClaw(tempPos2);
        ChainLink lastLink = this.links[9];
        int rot = ((lastLink.fpRot + 8388608) & 16777215) - 8388608;
        if (rot < (-cfpMaxClawRot)) {
            rot = -cfpMaxClawRot;
        } else if (rot > cfpMaxClawRot) {
            rot = cfpMaxClawRot;
        }
        this.fpRotClaw = GameLogic.moveAngleWithDamping(this.fpRotClaw, rot & 16777215, (int) ((16777216 * ((long) GameApp.fp_deltatime)) >> 16), 524288, 8192);
        if (this.chainState == 0) {
            this.fpRotClaw = this.fpRot;
        }
        refreshClawGrabPos();
        this.fpVelClaw[0] = lastLink.fpVelStart[0];
        this.fpVelClaw[1] = lastLink.fpVelStart[1];
        refreshClawCollision();
    }

    public void refreshClawCollision() {
        this.collBodyClaw.refresh(this.fpPosClaw, this.fpRotClaw, this.fpScale, false);
    }

    public void refreshClawGrabPos() {
        this.fpPosClawGrab[0] = this.fpPosClaw[0] + ((int) ((((long) cfpClawGrabOffsetY) * ((long) (-FixedPoint.sinLut(this.fpRotClaw)))) >> 16));
        this.fpPosClawGrab[1] = this.fpPosClaw[1] + ((int) ((((long) cfpClawGrabOffsetY) * ((long) FixedPoint.sinLut(this.fpRotClaw + 4194304))) >> 16));
    }

    public void updateChainAndClawMovementAfterCollision() {
        if (this.grabbedObj != null && this.grabbedObj.collideType != 2) {
            tempPos[0] = this.grabbedObj.fpPos[0] - this.tempGrabbedObjPos[0];
            tempPos[1] = this.grabbedObj.fpPos[1] - this.tempGrabbedObjPos[1];
            if (tempPos[0] != 0 || tempPos[1] != 0 || this.tempGrabbedObjRot != this.grabbedObj.fpRot) {
                this.chainAffectedByCollision = true;
                tempPos[0] = this.fpPosClaw[0] - this.fpPosClawGrab[0];
                tempPos[1] = this.fpPosClaw[1] - this.fpPosClawGrab[1];
                this.fpPosClaw[0] = this.grabbedObj.fpPos[0] + tempPos[0];
                this.fpPosClaw[1] = this.grabbedObj.fpPos[1] + tempPos[1];
                this.fpPosClaw[0] = this.fpPosClaw[0] - this.grabbedObj.fpLocalPos[0];
                this.fpPosClaw[1] = this.fpPosClaw[1] - this.grabbedObj.fpLocalPos[1];
                refreshClawGrabPos();
                for (int i = 9; i >= 0; i--) {
                    this.links[i].updateMovementThirdPass();
                }
                tempPos2[0] = this.fpPos[0];
                tempPos2[1] = this.fpPos[1];
                pullCraftToFirstLink(32768);
                tempPos2[0] = tempPos2[0] - this.fpPos[0];
                tempPos2[1] = tempPos2[1] - this.fpPos[1];
                int d = (tempPos2[0] < 0 ? -tempPos2[0] : tempPos2[0]) > (tempPos2[1] < 0 ? -tempPos2[1] : tempPos2[1]) ? tempPos2[0] < 0 ? -tempPos2[0] : tempPos2[0] : tempPos2[1] < 0 ? -tempPos2[1] : tempPos2[1];
                if (d > cfpStuckObjAmountMin) {
                    this.fpGrabbedObjStuckAmount += d;
                    if (this.fpGrabbedObjStuckAmount > cfpStuckObjAmountBreak) {
                        this.fpGrabbedObjStuckAmount = 0;
                        this.forceDrop = true;
                    }
                } else {
                    this.fpGrabbedObjStuckAmount -= cfpStuckObjAmountReduceRate;
                    this.fpGrabbedObjStuckAmount = this.fpGrabbedObjStuckAmount > 0 ? this.fpGrabbedObjStuckAmount : 0;
                }
                if (this.chainState == 2) {
                    tempPos[0] = this.grabbedObj.fpPos[0] - this.fpOldGrabbedObjPos[0];
                    tempPos[1] = this.grabbedObj.fpPos[1] - this.fpOldGrabbedObjPos[1];
                    this.grabbedObj.fpVel[0] = (int) ((((long) tempPos[0]) * ((long) GameLogic.fpInvDeltaTime)) >> 16);
                    this.grabbedObj.fpVel[1] = (int) ((((long) tempPos[1]) * ((long) GameLogic.fpInvDeltaTime)) >> 16);
                }
                this.fpOldGrabbedObjPos[0] = this.grabbedObj.fpPos[0];
                this.fpOldGrabbedObjPos[1] = this.grabbedObj.fpPos[1];
            }
        }
    }

    private void checkClawGroundCollision() {
        if (!this.forceRetract) {
            tempPos[0] = this.fpPos[0];
            tempPos[1] = this.fpPos[1];
            world.checkClawCollision();
            refreshClawCollision();
            if (this.chainAffectedByCollision && this.chainState == 1) {
                this.chainSlowExpand = true;
            }
        }
    }

    private void checkStuckClaw(int[] oldPos) {
        int d;
        if (this.grabbedObj != null) {
            if (this.grabbedObj.collideType == 2) {
                checkPullingAnchoredObject(oldPos);
                return;
            }
            return;
        }
        tempPos[0] = oldPos[0] - this.fpPos[0];
        tempPos[1] = oldPos[1] - this.fpPos[1];
        if ((tempPos[0] < 0 ? -tempPos[0] : tempPos[0]) > (tempPos[1] < 0 ? -tempPos[1] : tempPos[1])) {
            d = tempPos[0] < 0 ? -tempPos[0] : tempPos[0];
        } else {
            d = tempPos[1] < 0 ? -tempPos[1] : tempPos[1];
        }
        if (d > cfpStuckClawAmountMin) {
            this.fpClawStuckAmount += d;
            if (this.fpClawStuckAmount > cfpStuckClawAmountBreak) {
                this.fpClawStuckAmount = 0;
                this.forceRetract = true;
                this.fpGrabLockTimer = cfpGrabLockTime;
                return;
            }
            return;
        }
        this.fpClawStuckAmount -= cfpStuckClawAmountReduceRate;
        this.fpClawStuckAmount = this.fpClawStuckAmount > 0 ? this.fpClawStuckAmount : 0;
    }

    private void checkPullingAnchoredObject(int[] oldPos) {
        tempPos[0] = oldPos[0] - this.fpPos[0];
        tempPos[1] = oldPos[1] - this.fpPos[1];
        int d = VecMath.len2d(tempPos);
        if (d > cfpAnchoredClawAmountMin) {
            this.grabbedObj.notifyPullAnchoredObj();
        }
    }

    private void updateGrabbedObjMovement() {
        int dt = GameApp.fp_deltatime;
        if (this.grabbedObj.collideType == 2) {
            int[] iArr = this.grabbedObj.fpVel;
            this.grabbedObj.fpVel[1] = 0;
            iArr[0] = 0;
            int[] iArr2 = this.fpVelClaw;
            this.fpVelClaw[1] = 0;
            iArr2[0] = 0;
            return;
        }
        if (this.grabbedObjLocked) {
            this.grabbedObj.fpPos[0] = this.fpPosClawGrab[0];
            this.grabbedObj.fpPos[1] = this.fpPosClawGrab[1];
            int[] iArr3 = this.grabbedObj.fpLocalPos;
            this.grabbedObj.fpLocalPos[1] = 0;
            iArr3[0] = 0;
        } else {
            int fpStep = (int) ((((long) cfpCorrectGrabbedObjSpeed) * ((long) dt)) >> 16);
            this.grabbedObj.fpLocalPos[0] = GameLogic.moveValueWithDamping(this.grabbedObj.fpLocalPos[0], 0, fpStep, 65536, 8192);
            this.grabbedObj.fpLocalPos[1] = GameLogic.moveValueWithDamping(this.grabbedObj.fpLocalPos[1], 0, fpStep, 65536, 8192);
            if (this.grabbedObj.fpLocalPos[0] > -16 && this.grabbedObj.fpLocalPos[0] < 16 && this.grabbedObj.fpLocalPos[1] > -16 && this.grabbedObj.fpLocalPos[1] < 16) {
                this.grabbedObjLocked = true;
            }
        }
        tempPos[0] = this.grabbedObj.fpLastPos[0];
        tempPos[1] = this.grabbedObj.fpLastPos[1];
        this.grabbedObj.fpLastPos[0] = this.grabbedObj.fpPos[0];
        this.grabbedObj.fpLastPos[1] = this.grabbedObj.fpPos[1];
        this.grabbedObj.fpPos[0] = this.grabbedObj.fpLocalPos[0] + this.fpPosClawGrab[0];
        this.grabbedObj.fpPos[1] = this.grabbedObj.fpLocalPos[1] + this.fpPosClawGrab[1];
        if (world.checkFixObjTunneling(this.grabbedObj)) {
        }
        this.grabbedObj.fpLastPos[0] = tempPos[0];
        this.grabbedObj.fpLastPos[1] = tempPos[1];
        if (this.grabbedObj.canRotate) {
            int destRot = (this.grabbedObj.fpLocalRot + this.fpRotClaw) & 16777215;
            this.grabbedObj.fpRot = GameLogic.moveAngleWithDamping(this.grabbedObj.fpRot, destRot, (int) ((1048576 * ((long) dt)) >> 16), 1048576, 8192);
        }
        this.grabbedObj.notifyMovedWhileGrabbed();
        this.grabbedObj.refreshCollision();
        this.tempGrabbedObjPos[0] = this.grabbedObj.fpPos[0];
        this.tempGrabbedObjPos[1] = this.grabbedObj.fpPos[1];
        this.tempGrabbedObjRot = this.grabbedObj.fpRot;
        if (this.chainState == 2) {
            tempPos[0] = this.grabbedObj.fpPos[0] - this.grabbedObj.fpLastPos[0];
            tempPos[1] = this.grabbedObj.fpPos[1] - this.grabbedObj.fpLastPos[1];
            this.grabbedObj.fpVel[0] = (int) ((((long) tempPos[0]) * ((long) GameLogic.fpInvDeltaTime)) >> 16);
            this.grabbedObj.fpVel[1] = (int) ((((long) tempPos[1]) * ((long) GameLogic.fpInvDeltaTime)) >> 16);
            this.fpVelClaw[0] = this.grabbedObj.fpVel[0];
            this.fpVelClaw[1] = this.grabbedObj.fpVel[1];
            return;
        }
        int[] iArr4 = this.grabbedObj.fpVel;
        this.grabbedObj.fpVel[1] = 0;
        iArr4[0] = 0;
        int[] iArr5 = this.fpVelClaw;
        this.fpVelClaw[1] = 0;
        iArr5[0] = 0;
    }

    public void debugSnapToPos(int[] pos) {
        this.fpPos[0] = pos[0];
        this.fpPos[1] = pos[1];
        this.fpPosClaw[0] = this.fpPos[0];
        this.fpPosClaw[1] = this.fpPos[1] + (cfpLinkLength * 2);
        int[] iArr = this.fpVel;
        this.fpVel[1] = 0;
        iArr[0] = 0;
        this.fpRotClaw = 0;
        initChain();
        updateExtents();
    }

    public void updateMovementControl() {
        int i;
        int i2;
        checkWorldLimits();
        int dt = GameApp.fp_deltatime;
        if (dt >= 6553) {
            dt = 6553;
        }
        int fpDesiredSpeed = this.chainState == 0 ? this.fpMovementSpeedFast : this.fpMovementSpeedSlow;
        int fpInertiaBlend = cfpInertiaBlend;
        if (this.grabbedObj != null) {
            fpInertiaBlend = cfpInertiaBlendHeavy;
        }
        int fpSensitivity = 65536 + game.fpControlSensitivity;
        if (((int) ((((long) game.fpControlTiltX) * ((long) fpSensitivity)) >> 16)) < -8192) {
            i = -8192;
        } else {
            i = ((int) ((((long) game.fpControlTiltX) * ((long) fpSensitivity)) >> 16)) > 8192 ? 8192 : (int) ((((long) game.fpControlTiltX) * ((long) fpSensitivity)) >> 16);
        }
        int fpTiltX = i << 3;
        if (((int) ((((long) game.fpControlTiltY) * ((long) fpSensitivity)) >> 16)) < -8192) {
            i2 = -8192;
        } else {
            i2 = ((int) ((((long) game.fpControlTiltY) * ((long) fpSensitivity)) >> 16)) > 8192 ? 8192 : (int) ((((long) game.fpControlTiltY) * ((long) fpSensitivity)) >> 16);
        }
        int fpTiltY = i2 << 3;
        int fpDesiredVelX = (int) ((((long) fpTiltX) * ((long) fpDesiredSpeed)) >> 16);
        int fpDesiredVelY = (int) ((((long) (-fpTiltY)) * ((long) fpDesiredSpeed)) >> 16);
        if (FrontEnd.dpad_enabled) {
            int i3 = game.fpControlTiltX;
            int i4 = game.fpControlTiltY;
        }
        if (this.inForcedTurn) {
            fpDesiredVelX = 0;
            fpDesiredVelY = 0;
            if ((this.forcedTurnDirFlags & 1) != 0) {
                fpDesiredVelX = fpDesiredSpeed;
            } else if ((this.forcedTurnDirFlags & 2) != 0) {
                fpDesiredVelX = -fpDesiredSpeed;
            }
            if ((this.forcedTurnDirFlags & 4) != 0) {
                fpDesiredVelY = fpDesiredSpeed;
            }
            if (fpDesiredVelX != 0 && fpDesiredVelY != 0) {
                fpDesiredVelX = (int) ((((long) fpDesiredVelX) * 46341) >> 16);
                fpDesiredVelY = (int) ((((long) fpDesiredVelY) * 46341) >> 16);
            }
        }
        int fpAccel = (int) ((((long) fpDesiredSpeed) * ((long) fpInertiaBlend)) >> 16);
        if (this.inForcedTurn) {
            fpAccel >>= 2;
        }
        int fpVelAdd = (int) ((((long) fpAccel) * ((long) dt)) >> 16);
        this.fpVel[0] = GameLogic.moveValueWithDamping(this.fpVel[0], fpDesiredVelX, fpVelAdd, 524288, 8192);
        this.fpVel[1] = GameLogic.moveValueWithDamping(this.fpVel[1], fpDesiredVelY, fpVelAdd, 524288, 8192);
        applyDrag();
        tempPos[0] = fpDesiredVelX;
        tempPos[1] = fpDesiredVelY;
        int fpSpeed = VecMath.len2d(tempPos);
        int fpMaxSaucerTiltVel = this.fpMovementSpeedSlow;
        int fpSpeedLerp = fpSpeed > fpMaxSaucerTiltVel ? 65536 : (int) ((((long) fpSpeed) << 16) / ((long) fpMaxSaucerTiltVel));
        int fpMaxRot = (int) ((524288 * ((long) fpSpeedLerp)) >> 16);
        VecMath.norm2d(tempPos, tempPos);
        int r = ((8388608 + ((4194304 - (4194304 - FixedPoint.asinLut(tempPos[0]))) & 16777215)) & 16777215) - 8388608;
        if (r < (-fpMaxRot)) {
            r = -fpMaxRot;
        } else if (r > fpMaxRot) {
            r = fpMaxRot;
        }
        if (this.fpHealth < 3276800 && this.crashState == 0) {
            r += this.fpDyingAngleWibble;
        }
        int fpRotStep = (int) ((4194304 * ((long) dt)) >> 16);
        this.fpRot = GameLogic.moveAngleWithDamping(this.fpRot, r & 16777215, fpRotStep, 524288, 8192);
        this.fpRotSpeed = 0;
    }

    public void updateMovementCrashing() {
        if (this.crashState == 2 || this.crashState == 3) {
            int[] iArr = this.fpVel;
            this.fpVel[1] = 0;
            iArr[0] = 0;
            this.fpRotSpeed = 0;
            return;
        }
        int[] iArr2 = this.fpVel;
        iArr2[1] = iArr2[1] + ((int) ((3276800 * ((long) GameApp.fp_deltatime)) >> 16));
    }

    @Override // com.fgol.game.GameObj
    protected void aiUpdateStatePlayerControl() {
        boolean isWeaponEngaged = false;
        if (this.weapon != null) {
            int weaponState = ((BasicWeapon) this.weapon).getWeaponState();
            isWeaponEngaged = weaponState != 0;
        }
        boolean anyTouchOnWeapon = FrontEnd.dpad_enabled && GameScreen.game.gameState == 2 && BaseScreen.keysPressed(768) && (BasicWeapon.isPointerInsideWeaponIcon(0) || BasicWeapon.isPointerInsideWeaponIcon(1));
        if (!isWeaponEngaged && !anyTouchOnWeapon) {
            updateClawControl();
        }
    }

    /* JADX WARN: Code duplicated, block: B:145:0x0300  */
    /* JADX WARN: Code duplicated, block: B:175:0x03bf  */
    /* JADX WARN: Code duplicated, block: B:177:0x03cf  */
    private void updateClawControl() {
        int sfx;
        boolean held = game.gameState == 2 && ((!FrontEnd.dpad_enabled && BaseScreen.keysDown(256)) || (FrontEnd.dpad_enabled && BaseScreen.keysDown(512)));
        boolean released = game.gameState == 2 && ((!FrontEnd.dpad_enabled && BaseScreen.keysReleased(256)) || (FrontEnd.dpad_enabled && BaseScreen.keysReleased(512)));
        if (FrontEnd.dpad_enabled && !held && !released) {
            if (BaseScreen.keysPressed(256)) {
                touchHeldTime = 0;
            }
            if (BaseScreen.keysDown(256)) {
                if (this.fpVel[0] > -16 && this.fpVel[0] < 16 && this.fpVel[1] > -16 && this.fpVel[1] < 16) {
                    touchHeldTime += GameApp.fp_deltatime;
                } else {
                    touchHeldTime = 655360;
                }
            }
            if (BaseScreen.keysReleased(256) && this.fpVel[0] > -16 && this.fpVel[0] < 16 && this.fpVel[1] > -16 && this.fpVel[1] < 16 && touchHeldTime < 16384) {
                if (this.grabbedObj == null) {
                    held = true;
                    firstRelease = false;
                    released = true;
                } else {
                    this.forceDrop = true;
                }
            }
        }
        if (firstRelease && released) {
            firstRelease = false;
            released = false;
        }
        boolean abducting = this.grabbedObj != null && this.grabbedObj.isAbductionTarget;
        int dt = GameApp.fp_deltatime;
        if (this.fpGrabLockTimer > 0) {
            this.fpGrabLockTimer = this.fpGrabLockTimer - dt > 0 ? this.fpGrabLockTimer - dt : 0;
        }
        switch (this.clawState) {
            case 0:
                if (this.chainState == 2 || this.chainState == 1) {
                    checkClawGrab();
                    if (this.grabbedObj != null) {
                        int idx = AnimData.findAnim(this.animSetClaw, 2);
                        this.animSpriteClaw.startAnim(AnimData.animSets[this.animSetClaw][idx], idx, false, false, false, 327680);
                        this.clawState = 1;
                        switch (this.grabbedObj.material) {
                            case 1:
                                sfx = 85;
                                break;
                            case 2:
                            default:
                                sfx = 31;
                                break;
                            case 3:
                                sfx = 33;
                                break;
                        }
                        SoundBank.sfxPlay(sfx, false, 100, 0);
                    }
                }
                break;
            case 1:
                if ((this.animSpriteClaw.playFlags & 16) != 0) {
                    this.clawState = 2;
                }
                break;
            case 2:
                if (this.grabbedObj == null || ((released || this.forceDrop) && !abducting)) {
                    int idx2 = AnimData.findAnim(this.animSetClaw, 2);
                    this.animSpriteClaw.startAnim(AnimData.animSets[this.animSetClaw][idx2], idx2, false, false, true, 65536);
                    this.clawState = 3;
                    releaseGrabbedObj();
                    if (this.forceDrop) {
                        this.forceDrop = false;
                        this.fpGrabLockTimer = cfpGrabLockTime;
                        this.forceRetract = true;
                    }
                }
                break;
            case 3:
                if ((this.animSpriteClaw.playFlags & 16) != 0) {
                    int idx3 = AnimData.findAnim(this.animSetClaw, 1);
                    this.animSpriteClaw.startAnim(AnimData.animSets[this.animSetClaw][idx3], idx3, true, true, false, 65536);
                    this.animSpriteClaw.pause(true);
                    this.clawState = 0;
                }
                break;
        }
        if (this.forceRetract) {
            this.chainSlowExpand = true;
        }
        if (!held) {
            this.chainSlowExpand = false;
        }
        int fpDockedClawScale = this.fpCurrentClawScale < 65536 ? this.fpCurrentClawScale : 65536;
        switch (this.chainState) {
            case 0:
                firstRelease = true;
                this.forceRetract = false;
                this.fpChainAttachOffset = -196608;
                this.fpScaleClaw = fpDockedClawScale;
                if (abducting) {
                    if (this.fpAbductPauseTimer > 32768) {
                        this.fpAbductParticleTimer -= dt;
                        if (this.fpAbductParticleTimer <= 0) {
                            GameScreen.effects.create(21, 1, this.fpPos, 65536);
                            this.fpAbductParticleTimer = 6553;
                        }
                    }
                    this.fpAbductPauseTimer -= dt;
                    if (this.fpAbductPauseTimer <= 0) {
                        abductPauseFinish();
                    }
                    break;
                } else if (held && isTouchPosUsable()) {
                    this.chainState = 1;
                    SoundBank.sfxPlay(27, false, 80, 0);
                    break;
                }
                break;
            case 1:
                if (released || this.forceRetract || abducting) {
                    this.chainState = 3;
                    SoundBank.sfxPlay(29, false, 80, 0);
                } else {
                    boolean done = true;
                    // REPAIR R10: the break belongs to the first link not yet extended (smali: if-eq ... continue,
                    // else body then exit); jadx put it after the if, so only link 9 was ever looked at
                    for (int i = 9; i >= 0; i--) {
                        ChainLink link = this.links[i];
                        if (link.fpCollapseScale != 65536) {
                            link.collapse = false;
                            done = false;
                            int fpAttachLerp = ((i << 16) + (65536 - link.fpCollapseScale)) / 10;
                            this.fpChainAttachOffset = FixedPoint.linearInterpolate(fpAttachLerp, 131072, -196608);
                            this.fpScaleClaw = FixedPoint.linearInterpolate(fpAttachLerp, this.fpCurrentClawScale, fpDockedClawScale);
                            break;
                        }
                    }
                    if (done) {
                        this.chainState = 2;
                        SoundBank.sfxPlay(28, false, 80, 0);
                        this.fpAutoRetractTimer = 32768.0f;
                    }
                }
                break;
            case 2:
                if (!this.forceRetract) {
                    this.chainSlowExpand = false;
                }
                this.fpChainAttachOffset = 131072;
                this.fpScaleClaw = this.fpCurrentClawScale;
                this.fpAutoRetractTimer -= dt;
                if (released || this.forceRetract || abducting || (!held && this.fpAutoRetractTimer < 0.0f && this.grabbedObj == null)) {
                    this.chainState = 3;
                    SoundBank.sfxPlay(29, false, 80, 0);
                }
                break;
            case 3:
                if (held && !this.forceRetract && !abducting && isTouchPosUsable()) {
                    this.chainState = 1;
                    SoundBank.sfxPlay(27, false, 80, 0);
                } else {
                    boolean done2 = true;
                    // REPAIR R10: break only at the first link not yet collapsed (smali: if-nez -> :cond_20 body,
                    // falls to :cond_21; else i++ and loop)
                    for (int i2 = 0; i2 < 10; i2++) {
                        ChainLink link2 = this.links[i2];
                        if (link2.fpCollapseScale != 0) {
                            link2.collapse = true;
                            done2 = false;
                            int fpAttachLerp2 = ((i2 << 16) + (65536 - link2.fpCollapseScale)) / 10;
                            this.fpChainAttachOffset = FixedPoint.linearInterpolate(fpAttachLerp2, 131072, -196608);
                            this.fpScaleClaw = FixedPoint.linearInterpolate(fpAttachLerp2, this.fpCurrentClawScale, fpDockedClawScale);
                            break;
                        }
                    }
                    if (done2) {
                        this.chainState = 0;
                        SoundBank.sfxPlay(30, false, 80, 0);
                        if (abducting) {
                            abductPauseStart();
                        }
                    }
                }
                break;
        }
    }

    /* MERGED from vineflower: bytecode fingerprint matches (tools/merge_methods.py) */
   public boolean isTouchPosUsable() {
      boolean var1;
      if (GameScreen.isControlBeingTouched(GameScreen.ctrlMenu)) {
         var1 = false;
      } else {
         var1 = true;
      }

      return var1;
   }

    private void abductPauseStart() {
        this.fpAbductPauseTimer = 65536;
        this.fpAbductParticleTimer = 0;
        SoundBank.sfxPlay(126, false, 100, 0);
        this.abductedObjCollideType = this.grabbedObj.collideType;
        this.abductedObjInCollWorld = this.grabbedObj.isInCollWorld();
        this.grabbedObj.removeFromCollWorld();
        this.grabbedObj.collideType = 0;
    }

    private void abductPauseFinish() {
        if (this.grabbedObj.objClass == 23) {
            GameSoundManager.sfxPlay(169);
        } else if (this.grabbedObj.objClass == 12) {
            GameSoundManager.sfxPlay(167);
        } else if (GameLogic.randRange(0, 100) > 50) {
            GameSoundManager.playRandomShipAbductionVox();
        }
        GameScreen gameScreen = GameApp.gameScreen;
        GameScreen.addAbductText(this.grabbedObj.getAbductString());
        this.grabbedObj.notifyAbductKill();
        this.fpAbductPauseTimer = 0;
    }

    public void abductAbort() {
        if (!this.grabbedObj.deleted) {
            if (this.fpAbductPauseTimer > 0) {
                this.grabbedObj.collideType = this.abductedObjCollideType;
                if (this.abductedObjInCollWorld) {
                    world.insertObjToCollWorld(this.grabbedObj);
                }
            }
            releaseGrabbedObj();
        }
        this.fpAbductPauseTimer = 0;
    }

    private void checkClawGrab() {
        if (this.fpGrabLockTimer <= 0) {
            GameObj bestObj = null;
            int numObj = world.gatherObjectsInRange(foundObjList, this.fpPosClawGrab, cfpClawGrabSize >> 1, -1);
            for (int i = 0; i < numObj; i++) {
                GameObj obj = foundObjList[i];
                if (obj.canBeGrabbed() && (bestObj == null || (obj.grabPriority >= bestObj.grabPriority && (obj.grabPriority != bestObj.grabPriority || obj.fpPos[1] <= bestObj.fpPos[1])))) {
                    bestObj = obj;
                }
            }
            if (bestObj != null) {
                GameObj obj2 = bestObj;
                obj2.fpLocalPos[0] = obj2.fpPos[0] - this.fpPosClawGrab[0];
                obj2.fpLocalPos[1] = obj2.fpPos[1] - this.fpPosClawGrab[1];
                obj2.fpLocalRot = (obj2.fpRot - this.fpRotClaw) & 16777215;
                this.grabbedObj = obj2;
                this.lastGrabbedObj = null;
                MissionManager.get().onClawGrab(obj2, obj2.fpPos[0], obj2.fpPos[1]);
                this.grabbedObjLocked = false;
                obj2.grabbed = true;
                this.fpOldGrabbedObjPos[0] = obj2.fpPos[0];
                this.fpOldGrabbedObjPos[1] = obj2.fpPos[1];
                obj2.setAIState(4);
                if (this.chainState == 1) {
                    this.chainSlowExpand = true;
                    int[] iArr = obj2.fpVel;
                    obj2.fpVel[1] = 0;
                    iArr[0] = 0;
                    obj2.fpRotSpeed = 0;
                    obj2.resetAllForce();
                    int[] iArr2 = this.fpVelClaw;
                    this.fpVelClaw[1] = 0;
                    iArr2[0] = 0;
                }
                updateGrabbedObjMovement();
            }
        }
    }

    private void releaseGrabbedObj() {
        if (this.grabbedObj != null) {
            this.grabbedObj.grabbed = false;
            this.grabbedObj.resetAllForce();
            this.grabbedObj.setAIState(5);
            this.lastGrabbedObj = this.grabbedObj;
            this.grabbedObj = null;
        }
    }

    public void notifyGrabbedObjDeleted() {
        this.grabbedObj = null;
        this.fpAbductPauseTimer = 0;
    }

    public void triggerHitReact(boolean reactAnim, boolean hitSpark) {
        if (reactAnim) {
            this.fpHitReactWibbleFactor = 65536;
        }
        if (hitSpark && this.fpPowerUpTime == 0) {
            this.fpDamageSparkFactor = 65536;
        }
    }

    private void updateMiscPlayerStuff() {
        int dt = GameApp.fp_deltatime;
        game.updateKillChainTimer();
        game.updateComboKillChainTimer();
        this.smartBombTimer = this.smartBombTimer - dt < 0 ? 0 : this.smartBombTimer - dt;
        if (game.gameState != 2) {
            updateHealthBar();
            return;
        }
        if (this.fpPowerUpTime == 0) {
            this.fpHealth = this.fpHealth > 0 ? this.fpHealth : 0;
        }
        updateHealthBar();
        if (this.fpPowerUpTime > 0) {
            this.fpPowerUpTime -= dt;
            if (this.fpPowerUpTime <= 0) {
                this.fpPowerUpTime = 0;
                this.ultimatePower = false;
            }
        }
        if (this.fpHealth < 3276800) {
            updateLowEnergyFX();
        }
        if (this.gotDeepCollision) {
            this.fpHealth = 0;
        }
        if (this.fpHealth == 0) {
            game.nextGameState(3);
        }
    }

    public void updateHealthBar() {
        int h = (int) ((((long) this.fpHealth) << 16) / ((long) this.fpMaxHealth));
        GameApp.gameScreen.setHealthBarPerc((((int) ((((long) h) * ((long) shipStats.fpHealthBarScale)) >> 16)) * 100) >> 16);
    }

    private void updateThrustSound() {
    }

    public static void refreshHealthBarSize() {
        GameApp.gameScreen.setHealthBarSizePerc(100);
    }

    public void awardPointsOnly(int points) {
        awardPointsAndSpawnEnergyBall(points, 0, null, false, false, false);
    }

    public void awardPointsAndSpawnEnergyBall(int points, int energy, int[] fpEnergyBallPos, boolean killCredit, boolean applyMultiplier, boolean doTextMessage) {
        int scoreBefore = game.playerScore;
        if (!game.scoringLocked) {
            if (applyMultiplier) {
                int actualMultiplier = game.scoreMultiplier * game.comboMultiplier * MissionManager.get().missionBonusMultiplier;
                if (actualMultiplier >= 12) {
                    actualMultiplier = 12;
                }
                points *= actualMultiplier;
            }
            game.playerScore += this.queuedPoints + points;
            if (points > 0 && doTextMessage) {
                int total = points + this.queuedPoints;
                String pointsString = "" + total;
                GameApp.gameScreen.addWorldTextAtWorldPos(this.queuedPoints + points, pointsString, fpEnergyBallPos);
            }
            this.queuedPoints = 0;
            if (game.numLives != 0) {
                if (energy > 0) {
                    ObjPowerUp.spawn(fpEnergyBallPos, 4, energy);
                }
                if (killCredit) {
                    game.updateKillChain();
                    if (game.updateScoreStreak(points) && energy == 0) {
                        tempPos[0] = fpEnergyBallPos[0] + GameLogic.randRange(-262144, 262144);
                        tempPos[1] = fpEnergyBallPos[1] - GameLogic.randRange(262144, 524288);
                        ObjPowerUp.spawn(tempPos, 4, 1966080);
                    }
                }
                checkUpdateHealthDrainRate();
                checkAwardExtraLife(scoreBefore, game.playerScore);
                checkAwardScoreCrystals(scoreBefore, game.playerScore);
            }
        }
    }

    public void checkUpdateHealthDrainRate() {
    }

    public void checkAwardExtraLife(int scoreBefore, int scoreAfter) {
        if (game.numLives != game.maxLives && scoreBefore != scoreAfter) {
            int numEntries = cExtraLifeScoreTable.length;
            for (int i = 0; i < numEntries; i++) {
                int score = cExtraLifeScoreTable[i];
                if (scoreAfter >= score) {
                    if (scoreBefore < score && scoreAfter >= score) {
                        GameApp.gameScreen.addWorldTextMessageFixed("EXTRA LIFE!", -61424, false);
                        game.numLives++;
                        ScreenUpgrades.incPowerup(ScreenUpgrades.ePowerupExtraLives);
                        GameApp.gameScreen.refreshLifeCounter();
                        SoundBank.sfxPlay(41, false, 100, 0);
                    }
                } else {
                    return;
                }
            }
        }
    }

    public void checkAwardScoreCrystals(int scoreBefore, int scoreAfter) {
        if (scoreBefore != scoreAfter) {
            int numEntries = cScoreCrystalsTable.length;
            for (int i = 0; i < numEntries; i++) {
                int[] tab = cScoreCrystalsTable[i];
                int score = tab[0];
                if (scoreAfter >= score) {
                    if (scoreBefore < score && scoreAfter >= score) {
                        GameApp.gameScreen.addWorldTextMessageFixed("" + score + "PT\nCRYSTAL BONUS!", -12517377, true);
                        int num = tab[1];
                        int crystalType = tab[2];
                        for (int j = 0; j < num; j++) {
                            ObjCrystal.spawnAtSafeRandomPos(this.fpPos, crystalType, 131072, 131072, true);
                        }
                    }
                } else {
                    return;
                }
            }
        }
    }

    public boolean hasUltraHardScore() {
        return game.playerScore >= 250000;
    }

    public void awardShieldPowerUp(int time, boolean ultimate) {
        this.fpPowerUpTime = time;
        if (ultimate) {
            this.ultimatePower = true;
        }
    }

    public void awardHealth(int fpHealthInc, boolean doGlow) {
        if (!game.scoringLocked) {
            this.fpHealth = this.fpHealth + fpHealthInc < this.fpMaxHealth ? this.fpHealth + fpHealthInc : this.fpMaxHealth;
            if (doGlow) {
                this.fpGlowFactor = 65536;
                GameScreen.flashHealthBar();
            }
        }
    }

    public void awardArmour(int fpArmourInc) {
        int maxPossibleShipHealth = this.fpMaxHealth + fpArmourInc < ShipStats.getMaxPossibleShipHealth() ? this.fpMaxHealth + fpArmourInc : ShipStats.getMaxPossibleShipHealth();
        this.fpMaxHealth = maxPossibleShipHealth;
        this.fpHealth = maxPossibleShipHealth;
        GameSoundManager.sfxPlay(179);
        this.fpGlowFactor = 65536;
        GameScreen.flashHealthBar();
    }

    public void makeShipGlow() {
        this.fpGlowFactor = 65536;
    }

    public boolean canCollectThings() {
        return game.gameState == 2 && this.crashState == 0;
    }

    public void startCrashing() {
        int i;
        this.crashState = 1;
        this.fpCrashStateTime = 0;
        this.fpDamageSparkFactor = 65536;
        GameSoundManager.playShipVox(47, true);
        if (game.numLives == 1) {
            this.losingLastLife = true;
        }
        int spd = VecMath.norm2d(this.fpVel, this.fpVel);
        if (spd < -1310720) {
            spd = -1310720;
        } else if (spd > 1310720) {
            spd = 1310720;
        }
        this.fpVel[0] = (int) ((((long) this.fpVel[0]) * ((long) spd)) >> 16);
        this.fpVel[1] = (int) ((((long) this.fpVel[1]) * ((long) spd)) >> 16);
        this.fpRotSpeed = ((this.fpRotSpeed + 8388608) & 16777215) - 8388608;
        if (this.fpRotSpeed < -2097152) {
            i = -2097152;
        } else {
            i = this.fpRotSpeed > 2097152 ? 2097152 : this.fpRotSpeed;
        }
        this.fpRotSpeed = i & 16777215;
        resetAllForce();
        if (this.grabbedObj != null) {
            abductAbort();
        }
    }

    public void inflictDamage(int fpHealthDec) {
        if (this.fpPowerUpTime <= 0 && !game.scoringLocked) {
            int fpHealthDec2 = (int) ((((long) fpHealthDec) * ((long) game.fpDamageMultiplier)) >> 16);
            this.fpHealth = this.fpHealth - fpHealthDec2 > 0 ? this.fpHealth - fpHealthDec2 : 0;
            if (this.fpAbductPauseTimer > 0) {
                abductAbort();
            }
            game.resetKillChain();
            MissionManager.get().onAction(2, this, this.fpPos[0], this.fpPos[1]);
        }
    }

    public void updateCrashing() {
        int dt = GameApp.fp_deltatime;
        switch (this.crashState) {
            case 1:
                this.fpCrashParticleSpawnTimer -= dt;
                if (this.fpCrashParticleSpawnTimer < 0) {
                    if (GameLogic.randBoolean()) {
                    }
                    GameScreen.effects.create(8, 1, this.fpPos, 131072);
                    this.fpCrashParticleSpawnTimer = 4096;
                }
                this.fpCrashStateTime += dt;
                if (this.fpCrashStateTime > 196608 || this.gotDeepCollision) {
                    GameScreen.effects.create(3, 4, this.fpPos, 262144);
                    GameScreen.effects.create(2, 1, this.fpPos, 131072);
                    int w = this.fpSpriteExtents[2] >> 1;
                    int h = this.fpSpriteExtents[3] >> 1;
                    ObjDebris.spawn(8, 3, this.fpPos, w, h, this.fpScale, 6);
                    ObjDebris.spawn(8, 1, this.fpPos, w, h, this.fpScale, 7);
                    ObjDebris.spawn(9, 8, this.fpPos, w, h, this.fpScale, -1);
                    int explosionType = game.numLives > 1 ? 1 : 2;
                    ObjBlastRadius.spawn(explosionType, this.fpPos, -1);
                    world.removeObjFromCollWorld(this);
                    this.collideType = 0;
                    this.crashState = 2;
                    this.fpCrashStateTime = 0;
                    this.fpCrashParticleSpawnTimer = 8192;
                    this.fpDamageSparkFactor = 0;
                    this.fpDyingAngleWibble = 0;
                    SoundBank.sfxPlay(35, false, 100, 0);
                    if (game.numLives <= 1) {
                        GameApp.gameScreen.addWorldTextMessageFixed("GAME OVER!", -8371969, false);
                    }
                }
                break;
            case 2:
                this.fpCrashStateTime += dt;
                if (this.fpCrashStateTime <= 49152 && this.fpCrashStateTime < 32768) {
                    this.fpCrashParticleSpawnTimer -= dt;
                    if (this.fpCrashParticleSpawnTimer < 0) {
                        this.fpCrashParticleSpawnTimer = 8192;
                        tempPos[0] = this.fpPos[0] + GameLogic.randRange(-786432, 786432);
                        tempPos[1] = this.fpPos[1] + GameLogic.randRange(-786432, 786432);
                        GameScreen.effects.create(2, 1, tempPos, GameLogic.randRange(65536, 98304));
                        ObjDebris.spawn(9, 2, this.fpPos, this.fpSpriteExtents[2] >> 1, this.fpSpriteExtents[3] >> 1, this.fpScale, -1);
                    }
                    break;
                }
                break;
            case 3:
                this.fpCrashStateTime += dt;
                if (!this.doneFinalCrashParticles) {
                    this.fpCrashParticleSpawnTimer -= dt;
                    if (this.fpCrashParticleSpawnTimer < 0) {
                        this.fpCrashParticleSpawnTimer = 6553;
                        GameScreen.effects.create(33, 1, this.fpPos, 65536);
                        for (int i = 0; i < 4; i++) {
                            tempPos[0] = this.fpPos[0];
                            tempPos[1] = this.fpPos[1];
                            int[] iArr = tempPos;
                            iArr[0] = iArr[0] + GameLogic.randRange(-262144, 262144);
                            int[] iArr2 = tempPos;
                            iArr2[1] = iArr2[1] + GameLogic.randRange(-196608, 196608);
                            GameScreen.effects.create(GameLogic.randRange(28, 30), 1, tempPos, this.fpScale);
                        }
                    }
                }
                if (this.fpCrashStateTime > 98304) {
                    if (!this.doneFinalCrashParticles) {
                        tempPos[0] = this.fpPos[0];
                        tempPos[1] = this.fpPos[1];
                        int[] iArr3 = tempPos;
                        iArr3[0] = iArr3[0] + GameLogic.randRange(-524288, 524288);
                        int[] iArr4 = tempPos;
                        iArr4[1] = iArr4[1] + GameLogic.randRange(-393216, 393216);
                        GameScreen.effects.create(34, 16, this.fpPos, this.fpScale);
                        SoundBank.sfxPlay(180, false, 100, 0);
                        this.doneFinalCrashParticles = true;
                    } else if (this.fpCrashStateTime <= 163840) {
                        this.fpCrashParticleSpawnTimer -= dt;
                        if (this.fpCrashParticleSpawnTimer < 0) {
                            this.fpCrashParticleSpawnTimer = 6553;
                            GameScreen.effects.create(31, 1, this.fpPos, (163840 - this.fpCrashStateTime) * 2);
                        }
                    }
                }
                int moveUpRate = (int) ((((long) 524288) * ((long) 65536)) >> 16);
                int[] iArr5 = this.fpPos;
                iArr5[1] = iArr5[1] - ((int) ((((long) moveUpRate) * ((long) dt)) >> 16));
                break;
        }
    }

    public void comeBackToLife() {
        this.fpHealth = this.fpMaxHealth;
        this.crashState = 0;
        this.fpCrashStateTime = 0;
        this.fpRot = 0;
        int[] iArr = this.fpVel;
        this.fpVel[1] = 0;
        iArr[0] = 0;
        this.fpRotSpeed = 0;
        this.fpDyingAngleWibble = 0;
        resetAllForce();
        this.collideType = 3;
        world.insertObjToCollWorld(this);
        this.fpPowerUpTime = 131072;
        this.gotDeepCollision = false;
        this.fpPos[0] = this.fpLastGoodPos[0];
        this.fpPos[1] = this.fpLastGoodPos[1];
        for (int i = 0; i < SpawnerManager.arrayDeathSpawns.length; i++) {
            if (this.fpPos[0] >= SpawnerManager.arrayDeathSpawns[i][0][0] && this.fpPos[0] <= SpawnerManager.arrayDeathSpawns[i][1][0] && this.fpPos[1] >= SpawnerManager.arrayDeathSpawns[i][0][1] && this.fpPos[1] <= SpawnerManager.arrayDeathSpawns[i][1][1] && SpawnerManager.isDeathZoneEnabled(i)) {
                this.fpPos[0] = SpawnerManager.arrayDeathSpawns[i][2][0];
                this.fpPos[1] = SpawnerManager.arrayDeathSpawns[i][2][1];
            }
        }
    }

    @Override // com.fgol.game.GameObj
    public void inflictCollDamage(int damage) {
        if (this.crashState == 1 && this.fpCrashStateTime > 65536) {
            this.fpCrashStateTime = 196608;
        } else if (damage >= 1310720) {
            if (damage > 3276800) {
                GameSoundManager.sfxPlayObject(this, 143);
            }
            inflictDamage((int) ((((long) damage) * ((long) cfpImpactDamageScale)) >> 16));
        }
    }

    @Override // com.fgol.game.GameObj
    public void inflictPointDamage(int damage, boolean bulletHit, boolean heliBladeHit, boolean explosionHit, int[] fpHitPos) {
        if (this.crashState == 1 && this.fpCrashStateTime > 65536) {
            this.fpCrashStateTime = 196608;
            return;
        }
        inflictDamage(damage);
        triggerHitReact(explosionHit, true);
        if (this.fpPowerUpTime == 0 && GameLogic.randRange(0, 10) == 0) {
            GameSoundManager.playShipVox(48, false);
        }
        if (bulletHit || heliBladeHit) {
            SoundBank.sfxPlay(GameLogic.randRange(60, 61), false, 100, 0);
            int fx = 23;
            if (GameLogic.randRange(0, 3) == 0) {
                fx = 22;
            }
            GameScreen.effects.create(fx, 4, fpHitPos, 65536);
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
        int dot = ((int) ((((long) tempPos[0]) * ((long) this.fpVel[0])) >> 16)) + ((int) ((((long) tempPos[1]) * ((long) this.fpVel[1])) >> 16));
        if (dot < 0) {
            tempPos2[0] = (int) ((((long) tempPos[0]) * ((long) dot)) >> 16);
            tempPos2[1] = (int) ((((long) tempPos[1]) * ((long) dot)) >> 16);
            this.fpVel[0] = this.fpVel[0] - tempPos[0];
            this.fpVel[1] = this.fpVel[1] - tempPos[1];
        }
    }

    public void fireSmartBomb() {
        ObjBlastRadius.spawn(6, this.fpPos, this.uid);
        this.smartBombTimer = 65536;
    }

    private void updateGlowing() {
        if (this.fpGlowFactor > 0) {
            this.fpGlowFactor = this.fpGlowFactor - GameApp.fp_deltatime > 0 ? this.fpGlowFactor - GameApp.fp_deltatime : 0;
        }
        if (this.fpDamageSparkFactor > 0 && this.crashState != 1) {
            this.fpDamageSparkFactor = this.fpDamageSparkFactor - (GameApp.fp_deltatime << 2) > 0 ? this.fpDamageSparkFactor - (GameApp.fp_deltatime << 2) : 0;
        }
        if (this.fpDamageSparkFactor > 0) {
            this.fpDamageSparkFlicker = GameLogic.randRange(128, 255);
        }
    }

    private void updateGroundParticleSpawning() {
        int h;
        int dt = GameApp.fp_deltatime;
        this.fpDustParticleSpawnTimer = this.fpDustParticleSpawnTimer - dt > 0 ? this.fpDustParticleSpawnTimer - dt : 0;
        if (this.fpDustParticleSpawnTimer == 0 && !isSpeedInRange(2097152) && (h = getHeightAboveGround(false, false, false)) < 393216 && world.ghReq.hitObj == null) {
            int scale = (393216 - h) / 6;
            GameScreen.effects.create(27, 1, world.ghReq.fpHitPos, scale);
            this.fpDustParticleSpawnTimer = 4096;
        }
    }

    private void updateLowEnergyFX() {
        int i;
        int amount = 65536 - ((int) ((((long) this.fpHealth) << 16) / 3276800));
        if (GameLogic.randRange(0, 10) == 0) {
            if (this.fpDamageSparkFactor > (amount > 16384 ? amount : 16384)) {
                i = this.fpDamageSparkFactor;
            } else {
                i = amount > 16384 ? amount : 16384;
            }
            this.fpDamageSparkFactor = i;
        }
        if (GameLogic.randRange(0, 131072) < amount) {
            int fx = GameLogic.randRange(0, 3) == 0 ? 22 : 23;
            int ang = GameLogic.randAngle();
            int fpSin = FixedPoint.sinLut(ang);
            int fpCos = FixedPoint.sinLut(4194304 + ang);
            tempPos[0] = this.fpPos[0] + (fpSin * 4);
            tempPos[1] = this.fpPos[1] + (fpCos * 3);
            GameScreen.effects.create(fx, 4, tempPos, 32768);
        }
        if (GameLogic.randRange(0, 2) == 0) {
            tempPos[0] = this.fpPos[0] + GameLogic.randRange(-131072, 131072);
            tempPos[1] = this.fpPos[1] + GameLogic.randRange(-98304, 98304);
            GameScreen.effects.create(12, 1, tempPos, 65536 + amount);
        }
        int fpAngleWibbleRange = FixedPoint.linearInterpolate(amount, 1048576, 4194304);
        this.fpDyingAngleWibble = GameLogic.randRange(-fpAngleWibbleRange, fpAngleWibbleRange);
    }

    private void checkWorldLimits() {
        boolean pastLeftEdge = this.fpPos[0] < this.fpTurnAroundTriggerPointMinX;
        boolean pastRightEdge = this.fpPos[0] > this.fpTurnAroundTriggerPointMaxX;
        boolean pastTopEdge = this.fpPos[1] < this.fpTurnAroundTriggerPointMinY;
        boolean pastLeftMargin = this.fpPos[0] < this.fpTurnAroundTriggerPointMinX + 2621440;
        boolean pastRightMargin = this.fpPos[0] > this.fpTurnAroundTriggerPointMaxX - 2621440;
        boolean pastTopMargin = this.fpPos[1] < this.fpTurnAroundTriggerPointMinY + 1310720;
        if (this.inForcedTurn) {
            if ((this.forcedTurnDirFlags & 1) != 0 && !pastLeftMargin) {
                this.forcedTurnDirFlags &= -2;
            }
            if ((this.forcedTurnDirFlags & 2) != 0 && !pastRightMargin) {
                this.forcedTurnDirFlags &= -3;
            }
            if ((this.forcedTurnDirFlags & 4) != 0 && !pastTopMargin) {
                this.forcedTurnDirFlags &= -5;
            }
            if (this.forcedTurnDirFlags == 0) {
                this.inForcedTurn = false;
                return;
            }
            return;
        }
        if (pastLeftEdge || pastRightEdge || pastTopEdge) {
            GameApp.gameScreen.addWorldTextMessageFixed("TURN AROUND!", -61424, false);
            this.inForcedTurn = true;
            if (pastTopEdge) {
                this.forcedTurnDirFlags = 4;
            } else {
                this.forcedTurnDirFlags = pastLeftEdge ? 1 : 2;
            }
        }
    }

    public void notifyNearDeathZone() {
        this.gotDeathZoneWarning = true;
    }

    public void notifyNearSpecialSAM() {
        this.fpPowerUpTime = 0;
    }

    public void requestScrapeSound() {
        this.fpScrapeSoundTimer = 16384;
    }

    private void updateSound() {
        if (this.fpScrapeSoundTimer > 0) {
            GameSoundManager.sfxPlayObject(this, 144);
            this.fpScrapeSoundTimer = this.fpScrapeSoundTimer - GameApp.fp_deltatime > 0 ? this.fpScrapeSoundTimer - GameApp.fp_deltatime : 0;
        }
        if (this.ultimatePower) {
        }
    }

    @Override // com.fgol.game.GameObj
    public void printDebugText(boolean toConsole) {
    }

    /* MERGED from vineflower: bytecode fingerprint matches (tools/merge_methods.py) */
   @Override
   public void saveState(DataOutputStream var1) throws IOException {
      byte var3 = 1;
      super.saveState(var1);
      var1.writeInt(this.animSetClaw);
      this.animSpriteClaw.saveState(var1);
      GameApp.outputStreamWriteIntArray(var1, this.fpPosClaw);
      GameApp.outputStreamWriteIntArray(var1, this.fpPosClawGrab);
      var1.writeInt(this.fpRotClaw);
      var1.writeInt(this.fpScaleClaw);
      GameApp.outputStreamWriteIntArray(var1, this.fpVelClaw);
      var1.writeInt(this.animSetLink);

      for (int var2 = 0; var2 < 10; var2++) {
         this.animSpriteLinks[var2].saveState(var1);
      }

      for (int var4 = 0; var4 < 10; var4++) {
         this.links[var4].saveState(var1);
      }

      var1.writeInt(this.clawState);
      var1.writeInt(this.chainState);
      var1.writeInt(GameLogic.getObjSaveIndex(this.lastGrabbedObj));
      var1.writeInt(GameLogic.getObjSaveIndex(this.grabbedObj));
      var1.writeInt(this.fpChainAttachOffset);
      var1.writeInt(this.fpCurrentClawScale);
      byte var5;
      if (this.grabbedObjLocked) {
         var5 = 1;
      } else {
         var5 = 0;
      }

      var1.writeInt(var5);
      var1.writeInt(this.fpGrabbedObjStuckAmount);
      var1.writeInt(this.fpClawStuckAmount);
      if (this.forceDrop) {
         var5 = 1;
      } else {
         var5 = 0;
      }

      var1.writeInt(var5);
      if (this.forceRetract) {
         var5 = 1;
      } else {
         var5 = 0;
      }

      var1.writeInt(var5);
      if (this.chainSlowExpand) {
         var5 = 1;
      } else {
         var5 = 0;
      }

      var1.writeInt(var5);
      var1.writeInt(this.fpGrabLockTimer);
      GameApp.outputStreamWriteIntArray(var1, this.fpOldGrabbedObjPos);
      GameApp.outputStreamWriteIntArray(var1, this.tempGrabbedObjPos);
      var1.writeInt(this.tempGrabbedObjRot);
      if (this.chainAffectedByCollision) {
         var5 = 1;
      } else {
         var5 = 0;
      }

      var1.writeInt(var5);
      GameApp.outputStreamWriteIntArray(var1, this.fpLastGoodPos);
      var1.writeInt(this.fpBlendedIdleFrame);
      var1.writeInt(this.fpIdleWibblePhase);
      var1.writeInt(this.fpHitReactWibbleFactor);
      var1.writeInt(this.fpHealth);
      var1.writeInt(this.fpHealthDrainRate);
      var1.writeInt(this.fpMaxHealth);
      var1.writeInt(this.fpMovementSpeedFast);
      var1.writeInt(this.fpMovementSpeedSlow);
      this.sprDeathSpark.saveState(var1);
      var1.writeInt(this.crashState);
      var1.writeInt(this.fpCrashStateTime);
      var1.writeInt(this.fpCrashParticleSpawnTimer);
      var1.writeInt(this.fpDamageSparkFactor);
      var1.writeInt(this.fpDyingAngleWibble);
      if (this.doneFinalCrashParticles) {
         var5 = 1;
      } else {
         var5 = 0;
      }

      var1.writeInt(var5);
      if (this.losingLastLife) {
         var5 = 1;
      } else {
         var5 = 0;
      }

      var1.writeInt(var5);
      var1.writeInt(this.fpAbductPauseTimer);
      var1.writeInt(this.fpAbductParticleTimer);
      var1.writeInt(this.fpGlowFactor);
      var1.writeInt(this.abductedObjCollideType);
      if (this.abductedObjInCollWorld) {
         var5 = 1;
      } else {
         var5 = 0;
      }

      var1.writeInt(var5);
      var1.writeInt(this.fpDustParticleSpawnTimer);
      var1.writeInt(this.fpScrapeSoundTimer);
      var1.writeInt(this.fpTurnAroundTriggerPointMinX);
      var1.writeInt(this.fpTurnAroundTriggerPointMaxX);
      var1.writeInt(this.fpTurnAroundTriggerPointMinY);
      if (this.inForcedTurn) {
         var5 = 1;
      } else {
         var5 = 0;
      }

      var1.writeInt(var5);
      var1.writeInt(this.forcedTurnDirFlags);
      var1.writeInt(this.fpPowerUpTime);
      if (this.ultimatePower) {
         var5 = 1;
      } else {
         var5 = 0;
      }

      var1.writeInt(var5);
      var1.writeInt(this.smartBombTimer);
      var1.writeInt(this.samWarningTimer);
      if (this.gotDeathZoneWarning) {
         var5 = var3;
      } else {
         var5 = 0;
      }

      var1.writeInt(var5);
   }

    @Override // com.fgol.game.GameObj
    public void loadState(DataInputStream inputStream) throws IOException {
        super.loadState(inputStream);
        this.animSetClaw = inputStream.readInt();
        this.animSpriteClaw.loadState(inputStream, AnimData.animSets[this.animSetClaw]);
        GameApp.inputStreamReadIntArray(inputStream, this.fpPosClaw);
        GameApp.inputStreamReadIntArray(inputStream, this.fpPosClawGrab);
        this.fpRotClaw = inputStream.readInt();
        this.fpScaleClaw = inputStream.readInt();
        GameApp.inputStreamReadIntArray(inputStream, this.fpVelClaw);
        this.animSetLink = inputStream.readInt();
        for (int i = 0; i < 10; i++) {
            this.animSpriteLinks[i].loadState(inputStream, AnimData.animSets[this.animSetLink]);
        }
        initChain();
        for (int i2 = 0; i2 < 10; i2++) {
            this.links[i2].loadState(inputStream);
        }
        this.clawState = inputStream.readInt();
        this.chainState = inputStream.readInt();
        this.lastGrabbedObj = GameLogic.getObjFromSaveIndex(inputStream.readInt());
        this.grabbedObj = GameLogic.getObjFromSaveIndex(inputStream.readInt());
        this.fpChainAttachOffset = inputStream.readInt();
        this.fpCurrentClawScale = inputStream.readInt();
        this.grabbedObjLocked = inputStream.readInt() != 0;
        this.fpGrabbedObjStuckAmount = inputStream.readInt();
        this.fpClawStuckAmount = inputStream.readInt();
        this.forceDrop = inputStream.readInt() != 0;
        this.forceRetract = inputStream.readInt() != 0;
        this.chainSlowExpand = inputStream.readInt() != 0;
        this.fpGrabLockTimer = inputStream.readInt();
        GameApp.inputStreamReadIntArray(inputStream, this.fpOldGrabbedObjPos);
        GameApp.inputStreamReadIntArray(inputStream, this.tempGrabbedObjPos);
        this.tempGrabbedObjRot = inputStream.readInt();
        this.chainAffectedByCollision = inputStream.readInt() != 0;
        GameApp.inputStreamReadIntArray(inputStream, this.fpLastGoodPos);
        this.fpBlendedIdleFrame = inputStream.readInt();
        this.fpIdleWibblePhase = inputStream.readInt();
        this.fpHitReactWibbleFactor = inputStream.readInt();
        this.fpHealth = inputStream.readInt();
        this.fpHealthDrainRate = inputStream.readInt();
        this.fpMaxHealth = inputStream.readInt();
        this.fpMovementSpeedFast = inputStream.readInt();
        this.fpMovementSpeedSlow = inputStream.readInt();
        this.sprDeathSpark.loadState(inputStream, GameScreen.effects.getGfxTable());
        this.crashState = inputStream.readInt();
        this.fpCrashStateTime = inputStream.readInt();
        this.fpCrashParticleSpawnTimer = inputStream.readInt();
        this.fpDamageSparkFactor = inputStream.readInt();
        this.fpDyingAngleWibble = inputStream.readInt();
        this.doneFinalCrashParticles = inputStream.readInt() != 0;
        this.losingLastLife = inputStream.readInt() != 0;
        this.fpAbductPauseTimer = inputStream.readInt();
        this.fpAbductParticleTimer = inputStream.readInt();
        this.fpGlowFactor = inputStream.readInt();
        this.abductedObjCollideType = inputStream.readInt();
        this.abductedObjInCollWorld = inputStream.readInt() != 0;
        this.fpDustParticleSpawnTimer = inputStream.readInt();
        this.fpScrapeSoundTimer = inputStream.readInt();
        this.fpTurnAroundTriggerPointMinX = inputStream.readInt();
        this.fpTurnAroundTriggerPointMaxX = inputStream.readInt();
        this.fpTurnAroundTriggerPointMinY = inputStream.readInt();
        this.inForcedTurn = inputStream.readInt() != 0;
        this.forcedTurnDirFlags = inputStream.readInt();
        this.fpPowerUpTime = inputStream.readInt();
        this.ultimatePower = inputStream.readInt() != 0;
        this.smartBombTimer = inputStream.readInt();
        this.samWarningTimer = inputStream.readInt();
        this.gotDeathZoneWarning = inputStream.readInt() != 0;
        this.collBody.initInstance(getCollData(), this);
        this.collBodyClaw.initInstance(CollData.get(this.animSetClaw, 0), this.fpPosClaw, this.fpRotClaw, this.fpScale, false);
        updateHealthBar();
        GameApp.gameScreen.snapHealthBarToCurrentValue();
    }
}
