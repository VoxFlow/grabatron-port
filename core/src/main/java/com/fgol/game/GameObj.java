package com.fgol.game;

import com.fgol.lib.gfx.ImageSequence;
import com.fgol.lib.sys.FixedPoint;
import com.fgol.lib.sys.VecMath;
import com.fgol.platform.graphics.fgolGraphics;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public abstract class GameObj {
    public static final int cAbductColorGreen = 2162464;
    public static final int cAbductColorOrange = 16744480;
    public static final int cAbductColorPurple = 12591359;
    public static final int cAbductColorRed = 16719904;
    public static final int cDefaultNumHitsToChangeState = 2;
    public static final int cDefaultNumHitsToDestroy = 4;
    public static final int cMaxFoundObjects = 40;
    public static final int cTypeFlagAll = 2047;
    public static final int cfpDefaultMass = 65536;
    public static final int cfpMinSwipeSpeed = 655360;
    public static final int eAIStateAttack = 8;
    public static final int eAIStateDead = 6;
    public static final int eAIStateDropped = 5;
    public static final int eAIStateEvade = 7;
    public static final int eAIStateGrabbed = 4;
    public static final int eAIStateIdle = 2;
    public static final int eAIStateNone = 0;
    public static final int eAIStatePlayerControl = 1;
    public static final int eAIStateWander = 3;
    public static final int eAbductTypeGreen = 0;
    public static final int eAbductTypeNone = -1;
    public static final int eAbductTypeOrange = 3;
    public static final int eAbductTypePurple = 2;
    public static final int eAbductTypeRed = 1;
    public static final int eAnimStateDieCrushed = 8;
    public static final int eAnimStateDropped = 5;
    public static final int eAnimStateFallLand = 10;
    public static final int eAnimStateFling = 7;
    public static final int eAnimStateGrabbed = 4;
    public static final int eAnimStateIdle = 1;
    public static final int eAnimStateNone = 0;
    public static final int eAnimStatePanicIdle = 9;
    public static final int eAnimStateRun = 3;
    public static final int eAnimStateShoot = 6;
    public static final int eAnimStateWalk = 2;
    public static final int eCollideFlagReceiver = 2;
    public static final int eCollideFlagSender = 1;
    public static final int eCollideTypeBullet = 1;
    public static final int eCollideTypeDynamic = 3;
    public static final int eCollideTypeNone = 0;
    public static final int eCollideTypeStatic = 2;
    public static final int eDrawLayerBack = 0;
    public static final int eDrawLayerBehindEnd = 3;
    public static final int eDrawLayerBehindStart = 0;
    public static final int eDrawLayerDefault = 5;
    public static final int eDrawLayerForeground = 8;
    public static final int eDrawLayerForeground2 = 9;
    public static final int eDrawLayerFront = 7;
    public static final int eDrawLayerInFrontEnd = 9;
    public static final int eDrawLayerInFrontStart = 4;
    public static final int eDrawLayerInTunnel = 3;
    public static final int eDrawLayerMapForeground = 4;
    public static final int eDrawLayerMiddle = 5;
    public static final int eDrawLayerNone = -1;
    public static final int eDrawLayerTunnelBack = 1;
    public static final int eDrawLayerTunnelFront = 6;
    public static final int eGrabPriorityAbductAnimal = 6;
    public static final int eGrabPriorityAbductHuman = 7;
    public static final int eGrabPriorityAnimal = 1;
    public static final int eGrabPriorityDefault = 0;
    public static final int eGrabPriorityGenericHuman = 2;
    public static final int eGrabPriorityHumanWithGun = 3;
    public static final int eGrabPriorityKempyCommando = 4;
    public static final int eGrabPrioritySoldier = 5;
    public static final int eMaterialBuilding = 4;
    public static final int eMaterialDefault = 0;
    public static final int eMaterialDesert = 8;
    public static final int eMaterialFlesh = 1;
    public static final int eMaterialGrass = 7;
    public static final int eMaterialMetal = 2;
    public static final int eMaterialPlant = 5;
    public static final int eMaterialStone = 3;
    public static final int eMaterialTarmac = 6;
    public static final int eNumDrawLayer = 10;
    public static final int eNumObjClasses = 37;
    public static final int eNumTypes = 11;
    public static final int eObjAlienHostage = 33;
    public static final int eObjArmyHelicopter = 27;
    public static final int eObjBlastRadius = 5;
    public static final int eObjBridgeSegment = 15;
    public static final int eObjBullet = 10;
    public static final int eObjCivilian = 1;
    public static final int eObjCop = 13;
    public static final int eObjCow = 19;
    public static final int eObjCropSprayer = 30;
    public static final int eObjCrystal = 36;
    public static final int eObjDebris = 4;
    public static final int eObjEnergyBall = 6;
    public static final int eObjFarmer = 9;
    public static final int eObjFighterJet = 31;
    public static final int eObjGoat = 18;
    public static final int eObjInteractive = 3;
    public static final int eObjKempyCommando = 22;
    public static final int eObjMissileLauncher = 28;
    public static final int eObjMovingCar = 8;
    public static final int eObjObstacle = 2;
    public static final int eObjPig = 21;
    public static final int eObjPlayer = 0;
    public static final int eObjPolitician = 17;
    public static final int eObjPowerUp = 24;
    public static final int eObjPresident = 35;
    public static final int eObjRedneck = 25;
    public static final int eObjRocket = 11;
    public static final int eObjRubble = 29;
    public static final int eObjScientist = 23;
    public static final int eObjSheep = 20;
    public static final int eObjSoldier = 12;
    public static final int eObjSpecialTrigger = 34;
    public static final int eObjTank = 14;
    public static final int eObjThrownProjectile = 26;
    public static final int eObjTree = 16;
    public static final int eObjTunnel = 7;
    public static final int eObjWall = 32;
    public static final int eTypeBackground = 7;
    public static final int eTypeHelicopter = 8;
    public static final int eTypeInteractive = 4;
    public static final int eTypeInvalid = 0;
    public static final int eTypeMiscEntity = 5;
    public static final int eTypeNPC = 2;
    public static final int eTypeObstacle = 3;
    public static final int eTypePlane = 9;
    public static final int eTypePlayer = 1;
    public static final int eTypeProjectile = 6;
    public static final int eTypeWall = 10;
    public static ShipStats shipStats;
    public int abductType;
    public int abductionGlowColor;
    public int aiState;
    public int animSet;
    public int animState;
    public boolean atRest;
    public int atRestFrames;
    public boolean canRest;
    public boolean canRotate;
    public int collCellMax;
    public int collCellMin;
    public int collideType;
    public int collideTypeFlags;
    public int currentDamageState;
    public int damageAnimID;
    public boolean debugDraw;
    public int drawLayer;
    public boolean facingRight;
    public int fpAIStateTime;
    public int fpAbductionGlowFactor;
    public int fpAbductionGlowPhase;
    public int fpAnimScaleRate;
    public int fpAnimStateTime;
    public int fpDamageFraction;
    public int fpDamageInflictScaleModifier;
    public int fpDamageSwitchTimer;
    public int fpDrag;
    public int fpFadeAlpha;
    public int fpKillGlowFactor;
    public int fpKillGlowPhase;
    public int fpLastRot;
    public int fpLocalRot;
    public int fpMass;
    public int fpNoCullTimer;
    public int fpRot;
    public int fpRotDrag;
    public int fpRotSpeed;
    public int fpScale;
    public int fpTotalCollDamage;
    public int fpTotalImpulseTorque;
    public int fpTotalPenaltyTorque;
    public int fpTotalPenetrationDepth;
    public int fpTotalTorque;
    public int framesSinceSpawned;
    public boolean gotDeepCollision;
    public int grabPriority;
    public boolean grabbed;
    public boolean hidden;
    public boolean ignoreTunnelCollision;
    public boolean instantDestructionHit;
    public boolean isAbductionTarget;
    public boolean isKillTarget;
    public boolean isTempAbductionTarget;
    public int killGlowColor;
    public int lastCollidedObjSubClass;
    public int lastCollidedObjSubType;
    public int lastCollidedObjType;
    public int material;
    public int maxNumCollisions;
    public int numCollPasses;
    public int numCollisions;
    public int numDamageHits;
    public int numDamageStates;
    public int numHitsToChangeState;
    public int numHitsToDestroy;
    public int numMissilesFiredAtMe;
    public int objClass;
    public int objType;
    public boolean onScreen;
    public Spawner parentSpawner;
    public Spawner spawner;
    public int subType;
    public int tintColor;
    public int uid;
    public static final int cfpDefaultDrag = FixedPoint.stringToFP("0.01");
    public static final int cfpDefaultRotDrag = FixedPoint.stringToFP("0.005");
    public static final int cfpSwipeBlend = FixedPoint.stringToFP("0.75");
    public static final int cfpKillArrowBobbingRange = FixedPoint.stringToFP("1");
    public static final int cfpKillGlowWibbleRate = FixedPoint.stringToFP("2");
    public static GameLogic game = null;
    public static World world = null;
    public static int nextUID = 1000;
    public static GameObj[] foundObjList = new GameObj[40];
    public static String[] debugClassNames = {"player", "civilian", "obstacle", "interactive", "debris", "blastRadius", "energyBall", "tunnel", "movingCar", "farmer", "bullet", "rocket", "soldier", "cop", "tank", "bridgeSegment", "tree", "politician", "goat", "cow", "sheep", "pig", "kempyCommando", "scientist", "powerUp", "redneck", "thrownProjectile", "armyHelicopter", "missileLauncher", "rubble", "cropSprayer", "fighterJet", "wall", "alienHostage", "specialTrigger", "president", "crystal"};
    public static String[] debugAnimStateNames = {"none", "idle", "walk", "run", "grabbed", "dropped", "shoot", "fling", "die crushed", "panic idle", "fall land"};
    public static String[] debugAIStateNames = {"none", "player control", "idle", "wander", "grabbed", "dropped", "dead", "evade", "attack"};
    public static String[] debugMaterialNames = {"default", "flesh", "metal", "stone", "building", "plant", "tarmac", "grass", "desert"};
    public static final int[] humanObjClasses = {1, 9, 12, 13, 17, 22, 23, 25};
    public static final int[] animalObjClasses = {18, 19, 20, 21};
    public static int[] tempPos = new int[2];
    public static int[] tempPos2 = new int[2];
    public static int[] tempPos3 = new int[2];
    public static int[] fpOldPos = new int[2];
    public static int[] tempRect = new int[4];
    public static int[] tempRect2 = new int[4];
    public static CollRequest tempReq = new CollRequest();
    public static int[] fpTempFloorNormal = new int[2];
    public static int[] tempPointDir = new int[2];
    public static int[] idTempPos = new int[2];
    public int[] fpPos = new int[2];
    public int[] fpVel = new int[2];
    public int[] fpLocalPos = new int[2];
    public int[] fpFloorNormal = new int[2];
    public int[] fpSpriteExtents = new int[4];
    public int[] fpCollExtents = new int[4];
    public int[] fpCollExtentsOffset = new int[2];
    public int[] fpTotalForce = new int[2];
    public int[] fpTotalPenaltyForce = new int[2];
    public int[] fpTotalImpulseForce = new int[2];
    public int[] fpPenetrationNormal = new int[2];
    public int[] fpLastPos = new int[2];
    public int[] fpDamagePos = new int[2];
    public boolean preallocated = false;
    public boolean deleted = false;
    public int allocIndex = 0;
    public AnimSprite animSprite = new AnimSprite();
    public CollBody collBody = null;

    public abstract void initNewObj();

    public static GameObj newObj(int _objClass) {
        GameObj obj = null;
        switch (_objClass) {
            case 0:
                obj = new ObjPlayer();
                break;
            case 1:
                obj = new ObjCivilian();
                break;
            case 2:
                obj = new ObjObstacle();
                break;
            case 3:
                obj = new ObjInteractive();
                break;
            case 4:
                obj = new ObjDebris();
                break;
            case 5:
                obj = new ObjBlastRadius();
                break;
            case 6:
                obj = new ObjEnergyBall();
                break;
            case 7:
                obj = new ObjTunnel();
                break;
            case 8:
                obj = new ObjMovingCar();
                break;
            case 9:
                obj = new ObjFarmer();
                break;
            case 10:
                obj = new ObjBullet();
                break;
            case 11:
                obj = new ObjRocket();
                break;
            case 12:
                obj = new ObjSoldier();
                break;
            case 13:
                obj = new ObjCop();
                break;
            case 14:
                obj = new ObjTank();
                break;
            case 15:
                obj = new ObjBridgeSegment();
                break;
            case 16:
                obj = new ObjTree();
                break;
            case 17:
                obj = new ObjPolitician();
                break;
            case 18:
                obj = new ObjGoat();
                break;
            case 19:
                obj = new ObjCow();
                break;
            case 20:
                obj = new ObjSheep();
                break;
            case 21:
                obj = new ObjPig();
                break;
            case 22:
                obj = new ObjKempyCommando();
                break;
            case 23:
                obj = new ObjScientist();
                break;
            case 24:
                obj = new ObjPowerUp();
                break;
            case 25:
                obj = new ObjRedneck();
                break;
            case 26:
                obj = new ObjThrownProjectile();
                break;
            case 27:
                obj = new ObjArmyHelicopter();
                break;
            case 28:
                obj = new ObjMissileLauncher();
                break;
            case 29:
                obj = new ObjRubble();
                break;
            case 30:
                obj = new ObjCropSprayer();
                break;
            case 31:
                obj = new ObjFighterJet();
                break;
            case 32:
                obj = new ObjWall();
                break;
            case 33:
                obj = new ObjAlienHostage();
                break;
            case 34:
                obj = new ObjSpecialTrigger();
                break;
            case 35:
                obj = new ObjPresident();
                break;
            case 36:
                obj = new ObjCrystal();
                break;
        }
        obj.objClass = _objClass;
        return obj;
    }

    public void reset() {
        this.uid = -1;
        this.objType = 0;
        this.subType = 0;
        this.hidden = false;
        this.debugDraw = false;
        this.drawLayer = 5;
        this.onScreen = false;
        this.framesSinceSpawned = 0;
        this.animSet = 0;
        this.animState = 0;
        this.fpAnimScaleRate = 65536;
        this.aiState = 0;
        this.fpAIStateTime = 0;
        int[] iArr = this.fpPos;
        this.fpPos[1] = 0;
        iArr[0] = 0;
        int[] iArr2 = this.fpVel;
        this.fpVel[1] = 0;
        iArr2[0] = 0;
        int[] iArr3 = this.fpLocalPos;
        this.fpLocalPos[1] = 0;
        iArr3[0] = 0;
        this.fpFloorNormal[0] = 0;
        this.fpFloorNormal[1] = -65536;
        for (int i = 0; i < 4; i++) {
            this.fpSpriteExtents[i] = 0;
            this.fpCollExtents[i] = 0;
        }
        int[] iArr4 = this.fpCollExtentsOffset;
        this.fpCollExtentsOffset[1] = 0;
        iArr4[0] = 0;
        this.facingRight = true;
        this.grabbed = false;
        this.grabPriority = 0;
        this.collideTypeFlags = -1;
        this.collCellMin = -1;
        this.collCellMax = -1;
        this.ignoreTunnelCollision = false;
        int[] iArr5 = this.fpTotalForce;
        this.fpTotalForce[1] = 0;
        iArr5[0] = 0;
        int[] iArr6 = this.fpTotalPenaltyForce;
        this.fpTotalPenaltyForce[1] = 0;
        iArr6[0] = 0;
        int[] iArr7 = this.fpTotalImpulseForce;
        this.fpTotalImpulseForce[1] = 0;
        iArr7[0] = 0;
        this.fpTotalTorque = 0;
        this.fpTotalPenaltyTorque = 0;
        this.fpTotalImpulseTorque = 0;
        this.numCollPasses = 0;
        this.numCollisions = 0;
        this.maxNumCollisions = 0;
        this.gotDeepCollision = false;
        this.fpTotalPenetrationDepth = 0;
        int[] iArr8 = this.fpLastPos;
        this.fpLastPos[1] = 0;
        iArr8[0] = 0;
        this.fpLastRot = 0;
        this.canRest = true;
        this.atRest = false;
        this.atRestFrames = 0;
        this.fpTotalCollDamage = 0;
        int[] iArr9 = this.fpDamagePos;
        this.fpDamagePos[1] = 0;
        iArr9[0] = 0;
        this.instantDestructionHit = false;
        this.fpDamageInflictScaleModifier = 65536;
        this.fpRot = 0;
        this.fpRotSpeed = 0;
        this.fpLocalRot = 0;
        this.canRotate = true;
        this.fpMass = 65536;
        this.fpDrag = cfpDefaultDrag;
        this.fpRotDrag = cfpDefaultRotDrag;
        this.material = 0;
        this.fpScale = 65536;
        this.tintColor = 16777215;
        this.fpFadeAlpha = 65536;
        this.spawner = null;
        this.parentSpawner = null;
        this.numDamageStates = 0;
        this.currentDamageState = -1;
        this.damageAnimID = -1;
        this.fpDamageSwitchTimer = 0;
        this.numDamageHits = 0;
        this.numHitsToChangeState = 2;
        this.numHitsToDestroy = 4;
        this.fpDamageFraction = 0;
        this.isAbductionTarget = false;
        this.isTempAbductionTarget = false;
        this.abductType = -1;
        this.fpAbductionGlowFactor = 0;
        this.fpAbductionGlowPhase = 0;
        this.abductionGlowColor = 0;
        this.isKillTarget = false;
        this.fpKillGlowFactor = 0;
        this.fpKillGlowPhase = 0;
        this.killGlowColor = 0;
        this.fpNoCullTimer = 0;
        this.lastCollidedObjType = -1;
        this.lastCollidedObjSubClass = -1;
        this.lastCollidedObjSubType = -1;
        this.numMissilesFiredAtMe = 0;
    }

    public void removeRefs(boolean recycle) {
        if (!recycle) {
            this.animSprite = null;
            this.collBody = null;
        }
        this.spawner = null;
        this.parentSpawner = null;
    }

    public void requestDelete() {
        GameLogic gameLogic = game;
        if (this == GameLogic.player.grabbedObj) {
            GameLogic gameLogic2 = game;
            GameLogic.player.notifyGrabbedObjDeleted();
        }
        removeFromCollWorld();
        if (this.spawner != null) {
            this.spawner.notifyObjDeleted(this);
        }
        this.uid = -2;
        this.deleted = true;
    }

    public final void initNewObj(int[] _fpPos, Spawner _spawner, int _subType) {
        Mission activeMission;
        this.fpPos[0] = _fpPos[0];
        this.fpPos[1] = _fpPos[1];
        this.spawner = _spawner;
        this.subType = _subType;
        int i = nextUID;
        nextUID = i + 1;
        this.uid = i;
        if (nextUID < 0) {
            nextUID = 1000;
        }
        this.framesSinceSpawned = 0;
        initNewObj();
        if (game.isForcedKillEnabled(this.objClass, this.subType) && (activeMission = MissionManager.get().getActiveMission()) != null) {
            int placeID = MissionManager.get().getPlaceFromPos(_fpPos[0], _fpPos[1]);
            if (activeMission.isGoalPlace(placeID) && activeMission.isInSpecificRegion(_fpPos[0], _fpPos[1])) {
                setKillTarget(true);
                setAbductionTarget(-1);
            }
        }
    }

    public void process() {
        this.onScreen = spriteExtentsTestRect(game.rectVisibleActual);
        updateDamageStates();
        if (!this.deleted) {
            updateAIState();
            if (!this.deleted) {
                updateAnimState();
                updateAnimation();
                updateCulling();
                updateDebugStuff();
                if (this.isKillTarget) {
                    updateKillGlow();
                }
                this.framesSinceSpawned++;
            }
        }
    }

    public void updateKillGlow() {
        if (this.isKillTarget) {
            this.fpKillGlowPhase += (int) ((((long) GameApp.fp_deltatime) * ((long) cfpKillGlowWibbleRate)) >> 16);
            this.fpKillGlowPhase &= 65535;
            this.fpKillGlowFactor = FixedPoint.sinLut(this.fpKillGlowPhase << 8);
        }
    }

    public int getDrawLayer() {
        if (spriteExtentsTestRect(game.rectVisible)) {
            return this.drawLayer;
        }
        return -1;
    }

    /* MERGED from vineflower: bytecode fingerprint matches (tools/merge_methods.py) */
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
      this.checkAndPaintKillCursor(var1);
   }

    void checkAndPaintKillCursor(fgolGraphics g) {
        if (this.isKillTarget) {
            AnimSprite.resetTintColor(g);
            tempPos[0] = this.fpPos[0];
            tempPos[1] = this.collBody.primRough.pmin[1] - cfpKillArrowBobbingRange;
            int[] iArr = tempPos;
            iArr[1] = iArr[1] - ((int) ((((long) cfpKillArrowBobbingRange) * ((long) this.fpAbductionGlowFactor)) >> 16));
            TiledLevel.worldToScreenPos(tempPos, tempPos);
            ImageSequence gfx = (isHuman() || isAnimal()) ? GameScreen.gfxKillArrow : GameScreen.gfxDestroyArrow;
            g.setBlendMode(1);
            gfx.drawImageScaled(g, 0, tempPos[0], tempPos[1] - gfx.getRectHeight(0), TiledLevel.fpCameraZoomScale, 0);
            AnimSprite.lastBlendMode = 1;
        }
    }

    public static void drawTintedOverlay(fgolGraphics g, AnimSprite spr, int[] drawPos, int tint) {
        int oldTint = spr.tintColor;
        int oldBlend = spr.blendMode;
        spr.tintColor = tint;
        spr.blendMode = 1;
        spr.paint(g, drawPos[0], drawPos[1]);
        spr.tintColor = oldTint;
        spr.blendMode = oldBlend;
    }

    protected void updateAnimation() {
        if (!this.hidden && this.animSprite != null) {
            int dt = GameApp.fp_deltatime;
            if (this.fpAnimScaleRate != 65536) {
                dt = (int) ((((long) dt) * ((long) this.fpAnimScaleRate)) >> 16);
            }
            this.animSprite.animate(dt);
        }
    }

    public int getGroundY(boolean testWidth, boolean tilesOnly, boolean getTempFloorNormal) {
        int flags;
        boolean tilesAndWallsOnly = tilesOnly && this.objType == 3;
        int flags2 = (!tilesOnly || tilesAndWallsOnly) ? 1799 : 257;
        if (getTempFloorNormal) {
            flags = flags2 | 2;
        } else {
            flags = flags2 & (-3);
        }
        CollRequest req = world.ghReq;
        int typeFlags = this.collideTypeFlags & (-5);
        if (tilesAndWallsOnly) {
            typeFlags = 1024;
        }
        if (testWidth) {
            int h = world.getGroundHeight(this.fpPos, flags, typeFlags, this.uid);
            int lowest = h;
            if (h > 0 && getTempFloorNormal) {
                fpTempFloorNormal[0] = req.fpHitNormal[0];
                fpTempFloorNormal[1] = req.fpHitNormal[1];
            }
            int collLeft = this.collBody == null ? this.fpCollExtents[0] : this.collBody.primRough.pmin[0];
            int collRight = this.collBody == null ? collLeft + this.fpCollExtents[3] : this.collBody.primRough.pmax[0];
            tempPos[0] = collLeft;
            tempPos[1] = this.fpPos[1];
            int h2 = world.getGroundHeight(tempPos, flags, typeFlags, this.uid);
            if (lowest == 0 || (h2 > 0 && h2 < lowest)) {
                lowest = h2;
                if (getTempFloorNormal) {
                    fpTempFloorNormal[0] = req.fpHitNormal[0];
                    fpTempFloorNormal[1] = req.fpHitNormal[1];
                }
            }
            tempPos[0] = collRight;
            tempPos[1] = this.fpPos[1];
            int h3 = world.getGroundHeight(tempPos, flags, typeFlags, this.uid);
            if (lowest == 0 || (h3 > 0 && h3 < lowest)) {
                if (!getTempFloorNormal) {
                    return h3;
                }
                fpTempFloorNormal[0] = req.fpHitNormal[0];
                fpTempFloorNormal[1] = req.fpHitNormal[1];
                return h3;
            }
            return lowest;
        }
        int h4 = world.getGroundHeight(this.fpPos, flags, typeFlags, this.uid);
        if (getTempFloorNormal) {
            fpTempFloorNormal[0] = req.fpHitNormal[0];
            fpTempFloorNormal[1] = req.fpHitNormal[1];
        }
        return h4;
    }

    public int getHeightAboveGround(boolean testWidth, boolean tilesOnly, boolean setFloorNormal) {
        int h = getGroundY(testWidth, tilesOnly, setFloorNormal);
        if (h == 0) {
            return -1;
        }
        int bottom = this.collBody == null ? this.fpCollExtents[1] + this.fpCollExtents[3] : this.collBody.primRough.pmax[1];
        if (setFloorNormal) {
            this.fpFloorNormal[0] = fpTempFloorNormal[0];
            this.fpFloorNormal[1] = fpTempFloorNormal[1];
        }
        return h - bottom;
    }

    public void snapToGround(boolean testWidth, boolean tilesOnly, boolean setFloorNormal) {
        int dy = getHeightAboveGround(testWidth, tilesOnly, setFloorNormal);
        int[] iArr = this.fpPos;
        iArr[1] = iArr[1] + dy;
    }

    protected void updateMovement() {
        int dt = GameApp.fp_deltatime;
        this.fpVel[0] = this.fpVel[0] + ((int) ((((long) this.fpTotalForce[0]) * ((long) dt)) >> 16));
        this.fpVel[1] = this.fpVel[1] + ((int) ((((long) this.fpTotalForce[1]) * ((long) dt)) >> 16));
        this.fpVel[0] = this.fpVel[0] + this.fpTotalImpulseForce[0];
        this.fpVel[1] = this.fpVel[1] + this.fpTotalImpulseForce[1];
        this.fpRotSpeed += ((int) ((((long) this.fpTotalTorque) * ((long) dt)) >> 16)) + this.fpTotalImpulseTorque;
        resetForce();
        resetPenaltyForce();
        resetImpulseForce();
        this.fpPos[0] = this.fpPos[0] + ((int) ((((long) this.fpVel[0]) * ((long) dt)) >> 16));
        this.fpPos[1] = this.fpPos[1] + ((int) ((((long) this.fpVel[1]) * ((long) dt)) >> 16));
        if (this.fpRotSpeed != 0) {
            this.fpRot = (this.fpRot + ((int) ((((long) this.fpRotSpeed) * ((long) dt)) >> 16))) & 16777215;
        }
        refreshCollision();
    }

    protected void applyDrag() {
        int v = (int) ((((long) VecMath.norm2d(tempPos, this.fpVel)) * ((long) this.fpDrag)) >> 16);
        int v2 = -((int) ((((long) v) * ((long) v)) >> 16));
        this.fpVel[0] = this.fpVel[0] + ((int) ((((long) tempPos[0]) * ((long) v2)) >> 16));
        this.fpVel[1] = this.fpVel[1] + ((int) ((((long) tempPos[1]) * ((long) v2)) >> 16));
        if (this.canRotate && this.fpRotSpeed != 0) {
            int r = (int) ((((long) this.fpRotSpeed) * ((long) this.fpRotDrag)) >> 16);
            int r2 = (int) ((((long) r) * ((long) r)) >> 16);
            if (this.fpRotSpeed > 0) {
                r2 = -r2;
            }
            this.fpRotSpeed += r2;
        }
    }

    public void updateExtents() {
        getSpriteExtents(this.fpSpriteExtents);
        updateCollExtents();
        this.onScreen = spriteExtentsTestRect(game.rectVisibleActual);
    }

    public boolean isInsideCullingRange() {
        int cullX0 = game.rectCullSpawner[0];
        int cullX1 = cullX0 + game.rectCullSpawner[2];
        int x0 = this.fpSpriteExtents[0];
        int x1 = x0 + this.fpSpriteExtents[2];
        return x0 >= cullX0 && x1 <= cullX1;
    }

    protected void updateCulling() {
        if (!this.deleted && this.objClass != 0) {
            if (this.fpNoCullTimer > 0) {
                this.fpNoCullTimer = this.fpNoCullTimer - GameApp.fp_deltatime > 0 ? this.fpNoCullTimer - GameApp.fp_deltatime : 0;
                return;
            }
            boolean cull = false;
            boolean inRange = isInsideCullingRange();
            if (this.spawner == null) {
                if (!inRange) {
                    cull = true;
                }
            } else if (this.spawner.state != 1 && !inRange) {
                cull = true;
            }
            if (cull) {
                if (this.spawner != null) {
                    this.spawner.notifyObjCulled(this);
                }
                if (this.parentSpawner != null) {
                    this.parentSpawner.notifyChildObjCulled(this);
                }
                requestDelete();
            }
        }
    }

    public void forceCull() {
        if (!this.deleted) {
            if (this.spawner != null) {
                this.spawner.notifyObjCulled(this);
            }
            if (this.parentSpawner != null) {
                this.parentSpawner.notifyChildObjCulled(this);
            }
            requestDelete();
        }
    }

    /* MERGED from vineflower: bytecode fingerprint matches (tools/merge_methods.py) */
   public void refreshCollision() {
      if (this.collBody != null) {
         CollBody var4 = this.collBody;
         int[] var5 = this.fpPos;
         int var2 = this.fpRot;
         int var1 = this.fpScale;
         boolean var3;
         if (!this.facingRight) {
            var3 = true;
         } else {
            var3 = false;
         }

         var4.refresh(var5, var2, var1, var3);
      }

      if (this.collCellMin >= 0) {
         world.refreshObjInCollWorld(this);
      }

      this.updateExtents();
   }

    public void addToCollWorld() {
        if (this.collCellMin < 0) {
            world.insertObjToCollWorld(this);
        } else {
            world.refreshObjInCollWorld(this);
        }
    }

    public void removeFromCollWorld() {
        if (this.collCellMin >= 0) {
            world.removeObjFromCollWorld(this);
        }
    }

    public boolean isInCollWorld() {
        return this.collCellMin >= 0;
    }

    public void checkTelefrag() {
        world.checkTelefrag(this, 4);
    }

    public void transformPoint(int[] out, int[] in) {
        int fpSin = FixedPoint.sinLut(this.fpRot);
        int fpCos = FixedPoint.sinLut(this.fpRot + 4194304);
        int px = this.facingRight ? in[0] : -in[0];
        int py = in[1];
        int rx = ((int) ((((long) px) * ((long) fpCos)) >> 16)) - ((int) ((((long) py) * ((long) fpSin)) >> 16));
        int ry = ((int) ((((long) px) * ((long) fpSin)) >> 16)) + ((int) ((((long) py) * ((long) fpCos)) >> 16));
        if (this.fpScale != 65536) {
            rx = (int) ((((long) rx) * ((long) this.fpScale)) >> 16);
            ry = (int) ((((long) ry) * ((long) this.fpScale)) >> 16);
        }
        out[0] = this.fpPos[0] + rx;
        out[1] = this.fpPos[1] + ry;
    }

    public void transformPoint(int[] out, int x, int y) {
        int fpSin = FixedPoint.sinLut(this.fpRot);
        int fpCos = FixedPoint.sinLut(this.fpRot + 4194304);
        int px = this.facingRight ? x : -x;
        int rx = ((int) ((((long) px) * ((long) fpCos)) >> 16)) - ((int) ((((long) y) * ((long) fpSin)) >> 16));
        int ry = ((int) ((((long) px) * ((long) fpSin)) >> 16)) + ((int) ((((long) y) * ((long) fpCos)) >> 16));
        if (this.fpScale != 65536) {
            rx = (int) ((((long) rx) * ((long) this.fpScale)) >> 16);
            ry = (int) ((((long) ry) * ((long) this.fpScale)) >> 16);
        }
        out[0] = this.fpPos[0] + rx;
        out[1] = this.fpPos[1] + ry;
    }

    public void transformPointX(int[] out, int x) {
        int fpSin = FixedPoint.sinLut(this.fpRot);
        int fpCos = FixedPoint.sinLut(this.fpRot + 4194304);
        int px = this.facingRight ? x : -x;
        int rx = (int) ((((long) px) * ((long) fpCos)) >> 16);
        int ry = (int) ((((long) px) * ((long) fpSin)) >> 16);
        if (this.fpScale != 65536) {
            rx = (int) ((((long) rx) * ((long) this.fpScale)) >> 16);
            ry = (int) ((((long) ry) * ((long) this.fpScale)) >> 16);
        }
        out[0] = this.fpPos[0] + rx;
        out[1] = this.fpPos[1] + ry;
    }

    public void transformPointY(int[] out, int y) {
        int fpSin = FixedPoint.sinLut(this.fpRot);
        int fpCos = FixedPoint.sinLut(this.fpRot + 4194304);
        int rx = -((int) ((((long) y) * ((long) fpSin)) >> 16));
        int ry = (int) ((((long) y) * ((long) fpCos)) >> 16);
        if (this.fpScale != 65536) {
            rx = (int) ((((long) rx) * ((long) this.fpScale)) >> 16);
            ry = (int) ((((long) ry) * ((long) this.fpScale)) >> 16);
        }
        out[0] = this.fpPos[0] + rx;
        out[1] = this.fpPos[1] + ry;
    }

    public void getForwardDir(int[] out) {
        int rot = this.fpRot;
        if (!this.facingRight) {
            rot = (8388608 + rot) & 16777215;
        }
        int fpSin = FixedPoint.sinLut(rot);
        int fpCos = FixedPoint.sinLut(4194304 + rot);
        out[0] = fpCos;
        out[1] = fpSin;
    }

    public void getBackwardDir(int[] out) {
        int rot = this.fpRot;
        if (this.facingRight) {
            rot = (8388608 + rot) & 16777215;
        }
        int fpSin = FixedPoint.sinLut(rot);
        int fpCos = FixedPoint.sinLut(4194304 + rot);
        out[0] = fpCos;
        out[1] = fpSin;
    }

    public void getUpDir(int[] out) {
        int rot = this.fpRot;
        int fpSin = FixedPoint.sinLut(rot);
        int fpCos = FixedPoint.sinLut(4194304 + rot);
        out[0] = fpSin;
        out[1] = -fpCos;
    }

    public void getDownDir(int[] out) {
        int rot = this.fpRot;
        int fpSin = FixedPoint.sinLut(rot);
        int fpCos = FixedPoint.sinLut(4194304 + rot);
        out[0] = -fpSin;
        out[1] = fpCos;
    }

    public void setRotToPointInDirection(int[] dir) {
        int r = FixedPoint.asinLut(dir[1]);
        if (dir[0] < 0) {
            r = 8388608 - r;
        }
        this.fpRot = r & 16777215;
    }

    public static int getRotFromDirection(int[] dir) {
        int r = FixedPoint.asinLut(dir[1]);
        if (dir[0] < 0) {
            r = 8388608 - r;
        }
        return r & 16777215;
    }

    public void setRotToPointInVelDirection() {
        VecMath.norm2d(tempPointDir, this.fpVel);
        setRotToPointInDirection(tempPointDir);
    }

    public int getRotForFloorNormal(int[] dir) {
        int r;
        int r2 = -(4194304 - FixedPoint.asinLut(dir[1]));
        if (dir[0] < 0) {
            r = 8388608 - r2;
        } else {
            r = r2 + 8388608;
        }
        return r & 16777215;
    }

    public void setRotForCurrentFloorNormal() {
        this.fpRot = getRotForFloorNormal(this.fpFloorNormal);
    }

    public void blendRotToFloorNormal(int fpBlendRate, int fpClampRot) {
        int r = ((getRotForFloorNormal(this.fpFloorNormal) + 8388608) & 16777215) - 8388608;
        if (r < (-fpClampRot)) {
            r = -fpClampRot;
        } else if (r > fpClampRot) {
            r = fpClampRot;
        }
        int step = (int) ((((long) fpBlendRate) * ((long) GameApp.fp_deltatime)) >> 16);
        this.fpRot = GameLogic.moveAngle(this.fpRot, r & 16777215, step);
    }

    public void clampRot(int r) {
        int rot = ((this.fpRot + 8388608) & 16777215) - 8388608;
        if (rot < (-r)) {
            rot = -r;
        } else if (rot > r) {
            rot = r;
        }
        this.fpRot = rot & 16777215;
    }

    public static void getInterceptDirection(int[] out, int[] from, int speed, int[] destPos, int[] destVel) {
        idTempPos[0] = destPos[0] - from[0];
        idTempPos[1] = destPos[1] - from[1];
        int l = VecMath.len2d(idTempPos);
        int t = (int) ((((long) l) << 16) / ((long) speed));
        idTempPos[0] = destPos[0] + ((int) ((((long) destVel[0]) * ((long) t)) >> 16));
        idTempPos[1] = destPos[1] + ((int) ((((long) destVel[1]) * ((long) t)) >> 16));
        out[0] = idTempPos[0] - from[0];
        out[1] = idTempPos[1] - from[1];
        VecMath.norm2d(out, out);
    }

    public boolean isInsideRangeOfPoint(int[] p, int d) {
        int dx = this.fpPos[0] - p[0];
        if (dx < 0) {
            dx = -dx;
        }
        if (dx > d) {
            return false;
        }
        int dy = this.fpPos[1] - p[1];
        if (dy < 0) {
            dy = -dy;
        }
        if (dy > d) {
            return false;
        }
        int d2 = ((int) ((((long) dx) * ((long) dx)) >> 16)) + ((int) ((((long) dy) * ((long) dy)) >> 16));
        return d2 <= ((int) ((((long) d) * ((long) d)) >> 16));
    }

    public static boolean isPointInsideRangeOfPoint(int[] p0, int[] p1, int d) {
        int dx = p0[0] - p1[0];
        if (dx < 0) {
            dx = -dx;
        }
        if (dx > d) {
            return false;
        }
        int dy = p0[1] - p1[1];
        if (dy < 0) {
            dy = -dy;
        }
        if (dy > d) {
            return false;
        }
        int d2 = ((int) ((((long) dx) * ((long) dx)) >> 16)) + ((int) ((((long) dy) * ((long) dy)) >> 16));
        return d2 <= ((int) ((((long) d) * ((long) d)) >> 16));
    }

    public boolean isSpeedInRange(int s) {
        int dx = this.fpVel[0] < 0 ? -this.fpVel[0] : this.fpVel[0];
        if (dx > s) {
            return false;
        }
        int dy = this.fpVel[1] < 0 ? -this.fpVel[1] : this.fpVel[1];
        if (dy > s) {
            return false;
        }
        int d2 = ((int) ((((long) dx) * ((long) dx)) >> 16)) + ((int) ((((long) dy) * ((long) dy)) >> 16));
        return d2 <= ((int) ((((long) s) * ((long) s)) >> 16));
    }

    public static boolean isVectorLengthInRange(int[] v, int s) {
        int dx = v[0] < 0 ? -v[0] : v[0];
        if (dx > s) {
            return false;
        }
        int dy = v[1] < 0 ? -v[1] : v[1];
        if (dy > s) {
            return false;
        }
        int d2 = ((int) ((((long) dx) * ((long) dx)) >> 16)) + ((int) ((((long) dy) * ((long) dy)) >> 16));
        return d2 <= ((int) ((((long) s) * ((long) s)) >> 16));
    }

    public boolean isBeingAbducted() {
        GameLogic gameLogic = game;
        return GameLogic.player.grabbedObj == this && this.isAbductionTarget;
    }

    public boolean isInAbductionPhase() {
        GameLogic gameLogic = game;
        if (GameLogic.player.grabbedObj == this) {
            GameLogic gameLogic2 = game;
            if (GameLogic.player.fpAbductPauseTimer > 0) {
                return true;
            }
        }
        return false;
    }

    public void setAbductionTarget(int _abductType) {
        this.isAbductionTarget = _abductType != -1;
        this.abductType = _abductType;
        this.fpAbductionGlowPhase = GameLogic.randAngle();
        switch (this.abductType) {
            case 0:
                this.abductionGlowColor = 2162464;
                break;
            case 1:
                this.abductionGlowColor = 16719904;
                break;
            case 2:
                this.abductionGlowColor = 12591359;
                break;
            case 3:
                this.abductionGlowColor = 16744480;
                break;
        }
    }

    public void setKillTarget(boolean on) {
        this.isKillTarget = on;
        this.fpKillGlowPhase = GameLogic.randAngle();
        this.killGlowColor = 16719904;
    }

    public void setTempAbductable(boolean on) {
        if (on) {
            if (!this.isAbductionTarget) {
                this.isAbductionTarget = true;
                this.isTempAbductionTarget = true;
                enableTempAbductable();
                return;
            }
            return;
        }
        if (this.isTempAbductionTarget) {
            this.isAbductionTarget = false;
            this.isTempAbductionTarget = false;
            disableTempAbductable();
        }
    }

    public void enableTempAbductable() {
    }

    public void disableTempAbductable() {
    }

    public void playAnim(int id, boolean loop, boolean pingPong, boolean reverse) {
        int idx;
        if (this.animSprite != null && (idx = AnimData.findAnim(this.animSet, id)) != -1) {
            ImageSequence gfx = AnimData.animSets[this.animSet][idx];
            this.animSprite.startAnim(gfx, idx, loop, pingPong, reverse, 65536);
        }
    }

    public boolean checkAnimFinished() {
        return (this.animSprite == null || (this.animSprite.playFlags & 16) == 0) ? false : true;
    }

    public boolean checkAnimLooped() {
        return (this.animSprite == null || (this.animSprite.playFlags & 8) == 0) ? false : true;
    }

    public void setAnimState(int newState) {
        if (newState != this.animState) {
            this.animState = newState;
            this.fpAnimStateTime = 0;
            setAnimStateInternal(newState);
        }
    }

    protected void setAnimStateInternal(int newState) {
        switch (newState) {
            case 1:
                playAnim(1, true, false, false);
                break;
            case 2:
                playAnim(3, true, false, false);
                break;
            case 3:
                playAnim(4, true, false, false);
                break;
            case 4:
                playAnim(5, true, false, false);
                break;
            case 5:
                playAnim(6, true, false, false);
                break;
            case 6:
                playAnim(10, false, false, false);
                break;
            case 7:
                playAnim(7, true, false, false);
                break;
            case 8:
                playAnim(8, false, false, false);
                break;
            case 9:
                playAnim(16, true, false, false);
                break;
            case 10:
                playAnim(17, false, false, false);
                break;
        }
    }

    protected void updateAnimState() {
        this.fpAnimStateTime += GameApp.fp_deltatime;
    }

    public void setAIState(int newState) {
        this.aiState = newState;
        this.fpAIStateTime = 0;
        switch (newState) {
            case 1:
                aiGotoStatePlayerControl();
                break;
            case 2:
                aiGotoStateIdle();
                break;
            case 3:
                aiGotoStateWander();
                break;
            case 4:
                aiGotoStateGrabbed();
                break;
            case 5:
                aiGotoStateDropped();
                break;
            case 6:
                aiGotoStateDead();
                break;
            case 7:
                aiGotoStateEvade();
                break;
            case 8:
                aiGotoStateAttack();
                break;
        }
    }

    public void updateAIState() {
        this.fpAIStateTime += GameApp.fp_deltatime;
        switch (this.aiState) {
            case 1:
                aiUpdateStatePlayerControl();
                break;
            case 2:
                aiUpdateStateIdle();
                break;
            case 3:
                aiUpdateStateWander();
                break;
            case 4:
                aiUpdateStateGrabbed();
                break;
            case 5:
                aiUpdateStateDropped();
                break;
            case 6:
                aiUpdateStateDead();
                break;
            case 7:
                aiUpdateStateEvade();
                break;
            case 8:
                aiUpdateStateAttack();
                break;
        }
    }

    protected void aiGotoStatePlayerControl() {
    }

    protected void aiGotoStateIdle() {
    }

    protected void aiGotoStateWander() {
    }

    protected void aiGotoStateGrabbed() {
    }

    protected void aiGotoStateDropped() {
    }

    protected void aiGotoStateDead() {
    }

    protected void aiGotoStateEvade() {
    }

    protected void aiGotoStateAttack() {
    }

    protected void aiUpdateStatePlayerControl() {
    }

    protected void aiUpdateStateIdle() {
    }

    protected void aiUpdateStateWander() {
    }

    protected void aiUpdateStateGrabbed() {
    }

    protected void aiUpdateStateDropped() {
    }

    protected void aiUpdateStateDead() {
    }

    protected void aiUpdateStateEvade() {
    }

    protected void aiUpdateStateAttack() {
    }

    public void getSpriteExtents(int[] out) {
        if (this.animSprite == null || this.animSprite.gfx == null) {
            out[0] = this.fpPos[0];
            out[1] = this.fpPos[1];
            out[2] = 0;
            out[3] = 0;
            return;
        }
        int w = this.animSprite.gfx.getClipRectWidth(this.animSprite.frame);
        int h = this.animSprite.gfx.getClipRectHeight(this.animSprite.frame);
        int w2 = w * TiledLevel.cfpMetresPerScreenPixelX;
        int h2 = h * TiledLevel.cfpMetresPerScreenPixelY;
        int scale = this.fpScale;
        if (scale != 65536) {
            w2 = (int) ((((long) w2) * ((long) scale)) >> 16);
            h2 = (int) ((((long) h2) * ((long) scale)) >> 16);
        }
        if (this.fpRot != 0) {
            int fpSin = FixedPoint.sinLut(this.fpRot);
            int fpCos = FixedPoint.sinLut(this.fpRot + 4194304);
            if (fpSin < 0) {
                fpSin = -fpSin;
            }
            if (fpCos < 0) {
                fpCos = -fpCos;
            }
            int tempW = ((int) ((((long) w2) * ((long) fpCos)) >> 16)) + ((int) ((((long) h2) * ((long) fpSin)) >> 16));
            int tempH = ((int) ((((long) h2) * ((long) fpCos)) >> 16)) + ((int) ((((long) w2) * ((long) fpSin)) >> 16));
            w2 = tempW;
            h2 = tempH;
        }
        out[0] = this.fpPos[0] - (w2 >> 1);
        out[1] = this.fpPos[1] - (h2 >> 1);
        out[2] = w2;
        out[3] = h2;
    }

    public void addSpriteExtents(int[] out, AnimSprite spr, int[] pos, int rot, int scale) {
        addSpriteExtents(out, spr.gfx, spr.frame, pos, rot, scale);
    }

    public void addSpriteExtents(int[] out, ImageSequence gfx, int frame, int[] pos, int rot, int scale) {
        int w = gfx.getClipRectWidth(frame);
        int h = gfx.getClipRectHeight(frame);
        int w2 = w * TiledLevel.cfpMetresPerScreenPixelX;
        int h2 = h * TiledLevel.cfpMetresPerScreenPixelY;
        if (scale != 65536) {
            w2 = (int) ((((long) w2) * ((long) scale)) >> 16);
            h2 = (int) ((((long) h2) * ((long) scale)) >> 16);
        }
        if (rot != 0) {
            int fpSin = FixedPoint.sinLut(rot);
            int fpCos = FixedPoint.sinLut(4194304 + rot);
            if (fpSin < 0) {
                fpSin = -fpSin;
            }
            if (fpCos < 0) {
                fpCos = -fpCos;
            }
            int tempW = ((int) ((((long) w2) * ((long) fpCos)) >> 16)) + ((int) ((((long) h2) * ((long) fpSin)) >> 16));
            int tempH = ((int) ((((long) h2) * ((long) fpCos)) >> 16)) + ((int) ((((long) w2) * ((long) fpSin)) >> 16));
            w2 = tempW;
            h2 = tempH;
        }
        int x0 = pos[0] - (w2 >> 1);
        int x1 = x0 + w2;
        int y0 = pos[1] - (h2 >> 1);
        int y1 = y0 + h2;
        int ox0 = out[0];
        int ox1 = ox0 + out[2];
        int oy0 = out[1];
        int oy1 = oy0 + out[3];
        if (x0 >= ox0) {
            x0 = ox0;
        }
        if (x1 <= ox1) {
            x1 = ox1;
        }
        if (y0 >= oy0) {
            y0 = oy0;
        }
        if (y1 <= oy1) {
            y1 = oy1;
        }
        out[0] = x0;
        out[1] = y0;
        out[2] = x1 - x0;
        out[3] = y1 - y0;
    }

    public void initCollExtents(boolean useCurrent) {
        ImageSequence gfx;
        if (useCurrent) {
            gfx = this.animSprite.gfx;
        } else {
            gfx = this.animSet == -1 ? null : AnimData.animSets[this.animSet][0];
        }
        if (gfx == null) {
            this.fpCollExtents[0] = this.fpPos[0];
            this.fpCollExtents[1] = this.fpPos[1];
            this.fpCollExtents[2] = 0;
            this.fpCollExtents[3] = 0;
            this.fpCollExtentsOffset[0] = 0;
            this.fpCollExtentsOffset[1] = 0;
            return;
        }
        int frame = useCurrent ? this.animSprite.frame : 0;
        int w = gfx.getClipRectWidth(frame);
        int h = gfx.getClipRectHeight(frame);
        int w2 = w * TiledLevel.cfpMetresPerScreenPixelX;
        int h2 = h * TiledLevel.cfpMetresPerScreenPixelY;
        if (this.fpScale != 65536) {
            w2 = (int) ((((long) w2) * ((long) this.fpScale)) >> 16);
            h2 = (int) ((((long) h2) * ((long) this.fpScale)) >> 16);
        }
        this.fpCollExtents[0] = this.fpPos[0] - (w2 >> 1);
        this.fpCollExtents[1] = this.fpPos[1] - (h2 >> 1);
        this.fpCollExtents[2] = w2;
        this.fpCollExtents[3] = h2;
        this.fpCollExtentsOffset[0] = 0;
        this.fpCollExtentsOffset[1] = 0;
    }

    public void updateCollExtents() {
        int w = this.fpCollExtents[2];
        int h = this.fpCollExtents[3];
        this.fpCollExtents[0] = (this.fpPos[0] + this.fpCollExtentsOffset[0]) - (w >> 1);
        this.fpCollExtents[1] = (this.fpPos[1] + this.fpCollExtentsOffset[1]) - (h >> 1);
    }

    public void initExtents(boolean useCurrent) {
        initCollExtents(useCurrent);
        updateExtents();
    }

    public boolean spriteExtentsTestPoint(int[] p) {
        return p[0] >= this.fpSpriteExtents[0] && p[1] >= this.fpSpriteExtents[1] && p[0] <= this.fpSpriteExtents[0] + this.fpSpriteExtents[2] && p[1] <= this.fpSpriteExtents[1] + this.fpSpriteExtents[3];
    }

    public boolean spriteExtentsTestRect(int[] in) {
        return in[0] < this.fpSpriteExtents[0] + this.fpSpriteExtents[2] && in[1] < this.fpSpriteExtents[1] + this.fpSpriteExtents[3] && in[0] + in[2] > this.fpSpriteExtents[0] && in[1] + in[3] > this.fpSpriteExtents[1];
    }

    public boolean spriteExtentsTestObj(GameObj obj) {
        return spriteExtentsTestRect(obj.fpSpriteExtents);
    }

    public boolean collExtentsTestPoint(int[] p) {
        return p[0] >= this.fpCollExtents[0] && p[1] >= this.fpCollExtents[1] && p[0] <= this.fpCollExtents[0] + this.fpCollExtents[2] && p[1] <= this.fpCollExtents[1] + this.fpCollExtents[3];
    }

    public boolean collExtentsTestRect(int[] in) {
        return in[0] < this.fpCollExtents[0] + this.fpCollExtents[2] && in[1] < this.fpCollExtents[1] + this.fpCollExtents[3] && in[0] + in[2] > this.fpCollExtents[0] && in[1] + in[3] > this.fpCollExtents[1];
    }

    public boolean collExtentsTestObj(GameObj obj) {
        return collExtentsTestRect(obj.fpCollExtents);
    }

    public static boolean collTestPointVsRect(int[] p, int[] rect) {
        return p[0] >= rect[0] && p[1] >= rect[1] && p[0] <= rect[0] + rect[2] && p[1] <= rect[1] + rect[3];
    }

    public static boolean collTestRectVsRect(int[] r0, int[] r1) {
        return r0[0] < r1[0] + r1[2] && r0[1] < r1[1] + r1[3] && r0[0] + r0[2] > r1[0] && r0[1] + r0[3] > r1[1];
    }

    public void applyForce(int[] fpForce, int[] fpForcePos) {
        this.fpTotalForce[0] = this.fpTotalForce[0] + fpForce[0];
        this.fpTotalForce[1] = this.fpTotalForce[1] + fpForce[1];
        if (this.canRotate) {
            tempPos[0] = fpForcePos[0] - this.fpPos[0];
            tempPos[1] = fpForcePos[1] - this.fpPos[1];
            int torque = (((int) ((((long) tempPos[0]) * ((long) fpForce[1])) >> 16)) - ((int) ((((long) tempPos[1]) * ((long) fpForce[0])) >> 16))) >> 1;
            if (this.objClass == 14) {
                torque >>= 2;
            }
            this.fpTotalTorque += torque;
        }
    }

    public void applyPenaltyForce(int[] fpForce, int[] fpForcePos) {
        this.fpTotalPenaltyForce[0] = this.fpTotalPenaltyForce[0] + fpForce[0];
        this.fpTotalPenaltyForce[1] = this.fpTotalPenaltyForce[1] + fpForce[1];
        tempPos[0] = fpForcePos[0] - this.fpPos[0];
        tempPos[1] = fpForcePos[1] - this.fpPos[1];
        if (this.canRotate) {
            VecMath.norm2d(tempPos, tempPos);
            int torque = ((int) ((((long) tempPos[0]) * ((long) fpForce[1])) >> 16)) - ((int) ((((long) tempPos[1]) * ((long) fpForce[0])) >> 16));
            int torque2 = (int) ((((long) torque) * 2670177) >> 16);
            int approxR = (this.fpCollExtents[2] > this.fpCollExtents[3] ? this.fpCollExtents[2] : this.fpCollExtents[3]) >> 1;
            this.fpTotalPenaltyTorque += (int) ((((long) torque2) << 16) / ((long) (approxR << 2)));
        }
    }

    public void applyImpulseForce(int[] fpForce, int[] fpForcePos) {
        int approx;
        this.fpTotalImpulseForce[0] = this.fpTotalImpulseForce[0] + fpForce[0];
        this.fpTotalImpulseForce[1] = this.fpTotalImpulseForce[1] + fpForce[1];
        tempPos[0] = fpForcePos[0] - this.fpPos[0];
        tempPos[1] = fpForcePos[1] - this.fpPos[1];
        if (this.canRotate) {
            VecMath.norm2d(tempPos, tempPos);
            int torque = ((int) ((((long) tempPos[0]) * ((long) fpForce[1])) >> 16)) - ((int) ((((long) tempPos[1]) * ((long) fpForce[0])) >> 16));
            int torque2 = (int) ((((long) torque) * 2670177) >> 16);
            int approxR = (this.fpCollExtents[2] > this.fpCollExtents[3] ? this.fpCollExtents[2] : this.fpCollExtents[3]) >> 1;
            this.fpTotalImpulseTorque += (int) ((((long) torque2) << 16) / ((long) (approxR << 2)));
        }
        if (this.atRest) {
            if ((fpForce[0] < 0 ? -fpForce[0] : fpForce[0]) > (fpForce[1] < 0 ? -fpForce[1] : fpForce[1])) {
                approx = fpForce[0] < 0 ? -fpForce[0] : fpForce[0];
            } else {
                approx = fpForce[1] < 0 ? -fpForce[1] : fpForce[1];
            }
            if (approx > 262144) {
                wakeFromRest();
            }
        }
    }

    public void wakeFromRest() {
        this.atRest = false;
        this.atRestFrames = 0;
    }

    public void resetForce() {
        int[] iArr = this.fpTotalForce;
        this.fpTotalForce[1] = 0;
        iArr[0] = 0;
        this.fpTotalTorque = 0;
    }

    public void resetPenaltyForce() {
        int[] iArr = this.fpTotalPenaltyForce;
        this.fpTotalPenaltyForce[1] = 0;
        iArr[0] = 0;
        this.fpTotalPenaltyTorque = 0;
    }

    public void resetImpulseForce() {
        int[] iArr = this.fpTotalImpulseForce;
        this.fpTotalImpulseForce[1] = 0;
        iArr[0] = 0;
        this.fpTotalImpulseTorque = 0;
    }

    public void resetAllForce() {
        resetForce();
        resetPenaltyForce();
        resetImpulseForce();
    }

    public void getPointVelocity(int[] out, int[] point) {
        tempPos[0] = point[0] - this.fpPos[0];
        tempPos[1] = point[1] - this.fpPos[1];
        int r = VecMath.norm2d(tempPos, tempPos);
        int localSpeed = (int) ((((long) ((int) ((((long) this.fpRotSpeed) * 1608) >> 16))) * ((long) r)) >> 16);
        out[0] = -tempPos[1];
        out[1] = tempPos[0];
        out[0] = (int) ((((long) out[0]) * ((long) localSpeed)) >> 16);
        out[1] = (int) ((((long) out[1]) * ((long) localSpeed)) >> 16);
        out[0] = out[0] + this.fpVel[0];
        out[1] = out[1] + this.fpVel[1];
    }

    public void initDamageStates(int animID) {
        int idx;
        ImageSequence gfx;
        this.damageAnimID = animID;
        boolean valid = false;
        if (animID >= 0 && (idx = AnimData.findAnim(this.animSet, animID)) != -1 && (gfx = AnimData.animSets[this.animSet][idx]) != null) {
            this.numDamageStates = gfx.numFrames;
            if (this.numDamageStates > 0) {
                valid = true;
            }
        }
        if (!valid) {
            this.damageAnimID = -1;
            this.numDamageStates = 0;
        }
        this.currentDamageState = -1;
        this.fpDamageSwitchTimer = 0;
    }

    public void triggerNextDamageState(boolean straightToLastState, boolean onlyFX, boolean bulletHit, boolean explosionHit, int[] fpDamagePos) {
    }

    protected void triggerNextDamageStateInternal(int fpDelay) {
        this.currentDamageState++;
        if (this.damageAnimID == 1 && this.currentDamageState == 0) {
            this.currentDamageState = 1;
        }
        if (fpDelay == 0) {
            nextDamageState();
        } else {
            this.fpDamageSwitchTimer = fpDelay;
        }
    }

    protected void triggerLastDamageStateInternal(int fpDelay) {
        this.currentDamageState = this.numDamageStates - 1;
        triggerNextDamageStateInternal(fpDelay);
    }

    protected void updateDamageStates() {
        if (this.fpDamageSwitchTimer > 0) {
            this.fpDamageSwitchTimer -= GameApp.fp_deltatime;
            if (this.fpDamageSwitchTimer <= 0) {
                this.fpDamageSwitchTimer = 0;
                nextDamageState();
            }
        }
    }

    private void nextDamageState() {
        if (this.currentDamageState >= this.numDamageStates) {
            this.currentDamageState = this.numDamageStates - 1;
            onDamageStateChanged(true);
        } else {
            playAnim(this.damageAnimID, false, false, false);
            this.animSprite.pause(true);
            this.animSprite.setFrame(this.currentDamageState);
            onDamageStateChanged(false);
        }
    }

    public void preDamage(int newNumDamageHits) {
        this.numDamageHits = newNumDamageHits;
        if (this.numDamageHits >= this.numHitsToChangeState) {
            triggerNextDamageStateInternal(0);
        }
    }

    public CollPrimitive[] getCollData() {
        int damageStateIndex = this.currentDamageState;
        if (this.damageAnimID != 1 || damageStateIndex < 0) {
            damageStateIndex++;
        }
        return CollData.get(this.animSet, damageStateIndex);
    }

    public CollPrimitive[] getCollData(int damageStateIndex) {
        return CollData.get(this.animSet, damageStateIndex);
    }

    /* JADX WARN: Code duplicated, block: B:12:0x0022  */
    public void processCollDamage() {
        boolean disableCollDamage = false; // REPAIR R1: jadx dropped the false path (smali :cond_1 -> move v0, v1)
        GameLogic gameLogic = game;
        if (GameLogic.player.grabbedObj == this) {
            GameLogic gameLogic2 = game;
            disableCollDamage = GameLogic.player.chainState == 1 && !this.instantDestructionHit;
        }
        if (!disableCollDamage) {
            inflictCollDamage(this.fpTotalCollDamage);
        }
        this.fpTotalCollDamage = 0;
        this.instantDestructionHit = false;
    }

    public void inflictCollDamage(int damage) {
        if (damage > 1310720 || (this.instantDestructionHit && damage > 0)) {
            if (damage < 2621440) {
                this.numDamageHits++;
            } else if (damage > 8388608) {
                this.numDamageHits += (damage >> 16) >> 5;
            } else {
                this.numDamageHits += 2;
            }
            boolean strong = this.numDamageHits >= this.numHitsToDestroy;
            boolean weak = this.numDamageHits < this.numHitsToChangeState;
            if (!strong && this.currentDamageState != -1) {
                weak = true;
            }
            if (this.instantDestructionHit) {
                strong = true;
                weak = false;
                this.numDamageHits = this.numHitsToDestroy;
                if (this.fpDamageSwitchTimer == 0) {
                    game.vibrateAtPos(this.fpPos, 100);
                }
            }
            triggerNextDamageState(strong, weak, false, false, this.fpDamagePos);
        }
    }

    public void inflictPointDamage(int damage, boolean bulletHit, boolean heliBladeHit, boolean explosionHit, int[] fpHitPos) {
        if (damage > 0) {
            int fpHits = damage >> 6;
            int fpHitFrac = fpHits & 65535;
            int hits = fpHits >> 16;
            this.fpDamageFraction += fpHitFrac;
            if (this.fpDamageFraction >= 65536) {
                this.fpDamageFraction -= 65536;
                hits++;
            }
            this.numDamageHits += hits;
            boolean strong = this.numDamageHits >= this.numHitsToDestroy;
            boolean weak = this.numDamageHits < this.numHitsToChangeState;
            if (!strong && this.currentDamageState != -1) {
                weak = true;
            }
            triggerNextDamageState(strong, weak, bulletHit || heliBladeHit, explosionHit, fpHitPos);
        }
    }

    public void checkImpactSparks(GameObj hitObj, int[] fpHitPos, int[] fpScrapeVel) {
        if (this.material == 2) {
            boolean doSparks = false;
            if (hitObj == null) {
                int mat = TiledLevel.getMaterial(fpHitPos);
                if (mat == 6) {
                    doSparks = true;
                }
            } else {
                int mat2 = hitObj.material;
                if (mat2 == 2) {
                    doSparks = true;
                }
            }
            if (doSparks && !isVectorLengthInRange(fpScrapeVel, 1310720)) {
                if (GameLogic.randRange(0, 3) == 0) {
                    int fx = GameLogic.randRange(0, 3) == 0 ? 22 : 23;
                    GameScreen.effects.create(fx, 1, fpHitPos, 49152);
                }
                if (this.objClass != 0) {
                    GameLogic gameLogic = game;
                    if (GameLogic.player.grabbedObj != this) {
                        return;
                    }
                }
                GameLogic gameLogic2 = game;
                GameLogic.player.requestScrapeSound();
            }
        }
    }

    public void storeLastCollidedObjDetails(GameObj obj) {
        this.lastCollidedObjType = obj.objType;
        this.lastCollidedObjSubClass = obj.objClass;
        this.lastCollidedObjSubType = obj.subType;
    }

    public static long getFlagAllTypes(int maxTypes) {
        return (1L << maxTypes) - 1;  // REPAIR R8: shl-long in the dex
    }

    public static long getFlagAllTypesExcept(int maxTypes, long excludeFlags) {
        long flag = 0;
        for (int i = 0; i < maxTypes; i++) {
            if (((1L << i) & excludeFlags) == 0) {  // REPAIR R8: shl-long in the dex
                flag |= 1L << i;  // REPAIR R8: shl-long in the dex
            }
        }
        return flag;
    }

    public static final long getHumanFlags() {
        long flags = 0;
        for (int i = 0; i < humanObjClasses.length; i++) {
            flags |= 1L << humanObjClasses[i];  // REPAIR R8: shl-long in the dex
        }
        return flags;
    }

    public static final long getAnimalFlags() {
        long flags = 0;
        for (int i = 0; i < animalObjClasses.length; i++) {
            flags |= 1L << animalObjClasses[i];  // REPAIR R8: shl-long in the dex
        }
        return flags;
    }

    public void checkSpawnRandomCrystal() {
        if (this.spawner != null) {
            this.spawner.checkSpawnRandomCrystal(this.fpPos);
        }
    }

    public boolean canBeGrabbed() {
        return false;
    }

    public boolean isHuman() {
        return false;
    }

    public boolean isAnimal() {
        return false;
    }

    protected void onDamageStateChanged(boolean finished) {
    }

    public boolean shouldSaveDamage() {
        return false;
    }

    public void notifyCollision(GameObj hitObj, CollContactPair pair) {
    }

    public void notifyCollisionImpactSpeed(GameObj hitObj, int[] fpHitPos, int[] fpBumpVel, int[] fpScrapeVel) {
        if (this.collideType == 3) {
            checkImpactSparks(hitObj, fpHitPos, fpScrapeVel);
            checkCameraShake(hitObj, fpBumpVel);
            if (this.atRest) {
                tempPos[0] = fpBumpVel[0] + fpScrapeVel[0];
                tempPos[1] = fpBumpVel[1] + fpScrapeVel[1];
                int[] iArr = tempPos;
                World world2 = world;
                if (!isVectorLengthInRange(iArr, 524288)) {
                    wakeFromRest();
                }
            }
        }
    }

    protected void checkCameraShake(GameObj hitObj, int[] fpBumpVel) {
    }

    protected void notifyMovedWhileGrabbed() {
    }

    public void notifyAbductKill() {
        requestDelete();
    }

    protected void notifyPullAnchoredObj() {
    }

    public String getAbductString() {
        return "";
    }

    public boolean canSave() {
        return true;
    }

    /* MERGED from vineflower: bytecode fingerprint matches (tools/merge_methods.py) */
   public void saveState(DataOutputStream var1) throws IOException {
      byte var3 = 1;
      var1.writeInt(this.uid);
      var1.writeInt(this.objType);
      var1.writeInt(this.subType);
      byte var2;
      if (this.hidden) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      var1.writeInt(this.drawLayer);
      if (this.onScreen) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      var1.writeInt(this.framesSinceSpawned);
      var1.writeInt(this.animSet);
      if (this.animSet >= 0) {
         this.animSprite.saveState(var1);
      }

      var1.writeInt(this.animState);
      var1.writeInt(this.fpAnimStateTime);
      var1.writeInt(this.fpAnimScaleRate);
      var1.writeInt(this.aiState);
      var1.writeInt(this.fpAIStateTime);
      GameApp.outputStreamWriteIntArray(var1, this.fpPos);
      GameApp.outputStreamWriteIntArray(var1, this.fpVel);
      GameApp.outputStreamWriteIntArray(var1, this.fpLocalPos);
      GameApp.outputStreamWriteIntArray(var1, this.fpFloorNormal);
      var1.writeInt(this.fpScale);
      var1.writeInt(this.fpRot);
      var1.writeInt(this.fpRotSpeed);
      var1.writeInt(this.fpLocalRot);
      if (this.canRotate) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      var1.writeInt(this.fpMass);
      var1.writeInt(this.fpDrag);
      var1.writeInt(this.fpRotDrag);
      var1.writeInt(this.material);
      GameApp.outputStreamWriteIntArray(var1, this.fpSpriteExtents);
      GameApp.outputStreamWriteIntArray(var1, this.fpCollExtents);
      GameApp.outputStreamWriteIntArray(var1, this.fpCollExtentsOffset);
      if (this.facingRight) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      if (this.grabbed) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      var1.writeInt(this.grabPriority);
      var1.writeInt(this.collideType);
      var1.writeInt(this.collideTypeFlags);
      if (this.collCellMin >= 0) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      if (this.ignoreTunnelCollision) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      GameApp.outputStreamWriteIntArray(var1, this.fpLastPos);
      var1.writeInt(this.fpLastRot);
      if (this.canRest) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      if (this.atRest) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      var1.writeInt(this.fpTotalCollDamage);
      var1.writeInt(this.fpDamageInflictScaleModifier);
      var1.writeInt(this.tintColor);
      var1.writeInt(this.fpFadeAlpha);
      var1.writeInt(Spawner.manager.getSpawnerIndex(this.spawner));
      var1.writeInt(Spawner.manager.getSpawnerIndex(this.parentSpawner));
      var1.writeInt(this.numDamageStates);
      var1.writeInt(this.currentDamageState);
      var1.writeInt(this.damageAnimID);
      var1.writeInt(this.fpDamageSwitchTimer);
      var1.writeInt(this.numDamageHits);
      var1.writeInt(this.numHitsToChangeState);
      var1.writeInt(this.numHitsToDestroy);
      var1.writeInt(this.fpDamageFraction);
      if (this.isAbductionTarget) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      if (this.isTempAbductionTarget) {
         var2 = var3;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      var1.writeInt(this.abductType);
      var1.writeInt(this.fpAbductionGlowFactor);
      var1.writeInt(this.fpAbductionGlowPhase);
      var1.writeInt(this.abductionGlowColor);
      var1.writeInt(this.fpNoCullTimer);
      var1.writeInt(this.numMissilesFiredAtMe);
   }

    public void loadState(DataInputStream inputStream) throws IOException {
        this.uid = inputStream.readInt();
        this.objType = inputStream.readInt();
        this.subType = inputStream.readInt();
        this.hidden = inputStream.readInt() != 0;
        this.drawLayer = inputStream.readInt();
        this.onScreen = inputStream.readInt() != 0;
        this.framesSinceSpawned = inputStream.readInt();
        this.animSet = inputStream.readInt();
        if (this.animSet >= 0) {
            this.animSprite.loadState(inputStream, AnimData.animSets[this.animSet]);
        } else {
            this.animSprite.reset();
        }
        this.animState = inputStream.readInt();
        this.fpAnimStateTime = inputStream.readInt();
        this.fpAnimScaleRate = inputStream.readInt();
        this.aiState = inputStream.readInt();
        this.fpAIStateTime = inputStream.readInt();
        GameApp.inputStreamReadIntArray(inputStream, this.fpPos);
        GameApp.inputStreamReadIntArray(inputStream, this.fpVel);
        GameApp.inputStreamReadIntArray(inputStream, this.fpLocalPos);
        GameApp.inputStreamReadIntArray(inputStream, this.fpFloorNormal);
        this.fpScale = inputStream.readInt();
        this.fpRot = inputStream.readInt();
        this.fpRotSpeed = inputStream.readInt();
        this.fpLocalRot = inputStream.readInt();
        this.canRotate = inputStream.readInt() != 0;
        this.fpMass = inputStream.readInt();
        this.fpDrag = inputStream.readInt();
        this.fpRotDrag = inputStream.readInt();
        this.material = inputStream.readInt();
        GameApp.inputStreamReadIntArray(inputStream, this.fpSpriteExtents);
        GameApp.inputStreamReadIntArray(inputStream, this.fpCollExtents);
        GameApp.inputStreamReadIntArray(inputStream, this.fpCollExtentsOffset);
        this.facingRight = inputStream.readInt() != 0;
        this.grabbed = inputStream.readInt() != 0;
        this.grabPriority = inputStream.readInt();
        this.collideType = inputStream.readInt();
        this.collideTypeFlags = inputStream.readInt();
        World.insertLoadedObjToCollWorld = inputStream.readInt() != 0;
        this.collCellMax = -1;
        this.collCellMin = -1;
        this.ignoreTunnelCollision = inputStream.readInt() != 0;
        GameApp.inputStreamReadIntArray(inputStream, this.fpLastPos);
        this.fpLastRot = inputStream.readInt();
        this.canRest = inputStream.readInt() != 0;
        this.atRest = inputStream.readInt() != 0;
        this.fpTotalCollDamage = inputStream.readInt();
        this.fpDamageInflictScaleModifier = inputStream.readInt();
        this.tintColor = inputStream.readInt();
        this.fpFadeAlpha = inputStream.readInt();
        this.spawner = Spawner.manager.getSpawnerByIndex(inputStream.readInt());
        this.parentSpawner = Spawner.manager.getSpawnerByIndex(inputStream.readInt());
        this.numDamageStates = inputStream.readInt();
        this.currentDamageState = inputStream.readInt();
        this.damageAnimID = inputStream.readInt();
        this.fpDamageSwitchTimer = inputStream.readInt();
        this.numDamageHits = inputStream.readInt();
        this.numHitsToChangeState = inputStream.readInt();
        this.numHitsToDestroy = inputStream.readInt();
        this.fpDamageFraction = inputStream.readInt();
        this.isAbductionTarget = inputStream.readInt() != 0;
        this.isTempAbductionTarget = inputStream.readInt() != 0;
        this.abductType = inputStream.readInt();
        this.fpAbductionGlowFactor = inputStream.readInt();
        this.fpAbductionGlowPhase = inputStream.readInt();
        this.abductionGlowColor = inputStream.readInt();
        this.fpNoCullTimer = inputStream.readInt();
        this.numMissilesFiredAtMe = inputStream.readInt();
    }

    public void updateDebugStuff() {
    }

    public void printDebugText(boolean toConsole) {
    }

    public String getClassString() {
        return debugClassNames[this.objClass];
    }

    public String getAnimSetString() {
        return AnimData.debugAnimSetNames[this.animSet];
    }

    public String getAnimStateString() {
        return debugAnimStateNames[this.animState];
    }

    public String getAnimString() {
        return AnimData.animNames[this.animSet][this.animSprite.gfxSaveIndex];
    }

    public String getAIStateString() {
        return debugAIStateNames[this.aiState];
    }

    public String getMaterialString() {
        return debugMaterialNames[this.material];
    }

    public static String getFullAbductString(String objString) {
        return "ABDUCTED " + objString + "!";
    }
}
