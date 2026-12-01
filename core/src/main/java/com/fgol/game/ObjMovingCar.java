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
public class ObjMovingCar extends ObjInteractive {
    public static final int cColHeadLight = -96;
    public static final int cColRoofLight1 = -57312;
    public static final int cColRoofLight2 = -14671617;
    public static final int cColTailLight = -57312;
    public static final int cfpFixRotRate = 2097152;
    public static final int cfpHeadLightOffsetX = 49152;
    public static final int cfpRoofLightFlashSpeed = 131072;
    public static final int eNumPointIDs = 5;
    public static final int ePointExhaust = 0;
    public static final int ePointHeadLight = 1;
    public static final int ePointRoofLight1 = 3;
    public static final int ePointRoofLight2 = 4;
    public static final int ePointTailLight = 2;
    public static final int eTunnelStateEnter = 2;
    public static final int eTunnelStateExit = 0;
    public static final int eTunnelStateOut = 1;
    public static RoadManager roadManager;
    private static ObjTunnel spawnExit;
    private static boolean spawnFacingRight;
    private static RoadSection spawnRoad;
    public boolean culling;
    public boolean disappearing;
    public boolean forceStopped;
    public int fpAccelleration;
    public int fpDesiredSpeed;
    public int fpDrivingPauseTimer;
    public int fpHeadLightAlpha;
    public int fpHeadLightCollScale;
    public int fpHeadLightSwitchOnBlend;
    public int fpMaxDrivingForce;
    public int fpRoofLight1Alpha;
    public int fpRoofLight2Alpha;
    public int fpRoofLightFlashPhase;
    public int fpTailLightAlpha;
    public int fpTopSpeed;
    public boolean headLightOn;
    public boolean headLightWantToSwitchOn;
    public ObjTunnel objExit;
    public int pointFlags;
    public boolean roofLightOn;
    public RoadSection spawningRoad;
    public boolean tailLightOn;
    public int tunnelState;
    public int[] wheelData;
    public static final int cfpWheelSlopDistance = FixedPoint.stringToFP("0.2");
    public static final int cfpCarTopSpeed = FixedPoint.stringToFP("32");
    public static final int cfpCarAccelleration = FixedPoint.stringToFP("16");
    public static final int cfpCarMaxDrivingForce = FixedPoint.stringToFP("256");
    public static final int cfpCollScanWidth = FixedPoint.stringToFP("12");
    public static final int cfpCollScanHeight = FixedPoint.stringToFP("4");
    public static final int cfpSpawnOffsetX = FixedPoint.stringToFP("9");
    public static final int cfpDisappearOffsetX = FixedPoint.stringToFP("6");
    public static final int cfpDisappearMaxRot = FixedPoint.stringToFP("1");
    public static final int cfpDisappearMaxHeight = FixedPoint.stringToFP("0.25");
    public static final int cfpDrivingPauseMin = FixedPoint.stringToFP("0.4");
    public static final int cfpDrivingPauseMax = FixedPoint.stringToFP("0.8");
    public static final int cfpAccellMaxRotSpeed = FixedPoint.stringToFP("20");
    public static final int cfpFixRotCloseFloorDot = FixedPoint.stringToFP("0.99");
    public static final int cfpFixRotAttemptDot = FixedPoint.stringToFP("0.9");
    public static int[] tempForceDir = new int[2];
    public static int[] tempForcePos = new int[2];
    public static int[] tempFloorNormal = new int[2];
    public static final int cfpDefaultWheelRadius = FixedPoint.stringToFP("0.9");
    public static final int[] wheelDataCar = {cfpDefaultWheelRadius, 65536, -188416, 229376};
    public static final int[] wheelDataPoliceCar = {cfpDefaultWheelRadius, 73728, -196608, 212992};
    public static final int[] wheelDataArmyJeep = {cfpDefaultWheelRadius, 81920, -114688, 139264};
    public static final int[] wheelDataArmyCanvasTruck = {cfpDefaultWheelRadius, 122880, -262144, -114688, 294912};
    public static final int[] wheelDataArmyOilTruck = {cfpDefaultWheelRadius, 81920, -262144, -114688, 294912};
    public static final int[] wheelDataCorvette = {cfpDefaultWheelRadius, 57344, -147456, 196608};
    public static final int[] wheelDataPickup = {cfpDefaultWheelRadius, 73728, 32768, 196608};
    public static final int[] wheelDataPontiac = {cfpDefaultWheelRadius, 65536, -155648, 221184};
    public static final int[] wheelDataSedan = {cfpDefaultWheelRadius, 73728, -147456, 196608};
    public static final int[] wheelDataMobCar = {cfpDefaultWheelRadius, 73728, -147456, 311296};
    public static final int[] pointDataCar = {0, -319488, 40960, 1, 327680, 16384, 2, -327680, 16384};
    public static final int[] pointDataPoliceCar = {0, -335872, 57344, 1, 319488, 32768, 2, -344064, 16384, 3, -16384, -106496, 4, 24576, -106496};
    public static final int[] pointDataArmyJeep = {0, -188416, 73728, 1, 180224, 8192, 2, -188416, 40960};
    public static final int[] pointDataArmyCanvasTruck = {0, -344064, 106496, 1, 344064, 16384, 2, -360448, 32768};
    public static final int[] pointDataArmyOilTruck = {0, -327680, 57344, 1, 344064, -8192, 2, -344064, 8192};
    public static final int[] pointDataCorvette = {0, -262144, 49152, 1, 286720, -8192, 2, -294912, -32768};
    public static final int[] pointDataPickup = {0, -286720, 65536, 1, 278528, 16384, 2, -303104, -16384};
    public static final int[] pointDataPontiac = {0, -311296, 81920, 1, 311296, 16384, 2, -311296, -16384};
    public static final int[] pointDataSedan = {0, -278528, 81920, 1, 278528, 16384, 2, -278528, 24576};
    public static final int[] pointDataMobCar = {0, -376832, 65536, 1, 368640, 16384, 2, -376832, -24576};
    public int[] upVector = new int[2];
    public int[] pointExhaust = new int[2];
    public int[] pointHeadLight = new int[2];
    public int[] pointTailLight = new int[2];
    public int[] pointRoofLight1 = new int[2];
    public int[] pointRoofLight2 = new int[2];
    public int[] fpEndPos = new int[2];
    public AnimSprite sprHeadLight = new AnimSprite();
    public AnimSprite sprTailLight = new AnimSprite();
    public AnimSprite sprRoofLight = new AnimSprite();

    @Override // com.fgol.game.ObjInteractive, com.fgol.game.GameObj
    public void reset() {
        super.reset();
        this.forceStopped = false;
        this.wheelData = null;
        this.pointFlags = 0;
        this.fpRoofLightFlashPhase = 0;
        this.fpHeadLightCollScale = 65536;
        this.tunnelState = 0;
        this.objExit = null;
        this.fpDrivingPauseTimer = 0;
        this.culling = false;
        this.disappearing = false;
    }

    @Override // com.fgol.game.ObjInteractive, com.fgol.game.GameObj
    public void removeRefs(boolean recycle) {
        super.removeRefs(recycle);
        this.objExit = null;
        if (!recycle) {
            this.sprHeadLight = null;
            this.sprTailLight = null;
            this.sprRoofLight = null;
        }
    }

    @Override // com.fgol.game.ObjInteractive, com.fgol.game.GameObj
    public void initNewObj() {
        super.initNewObj();
        this.fpTopSpeed = cfpCarTopSpeed;
        this.fpMaxDrivingForce = cfpCarMaxDrivingForce;
        this.fpAccelleration = cfpCarAccelleration;
        this.fpDesiredSpeed = this.fpTopSpeed;
        initWheelAndPointData();
        initLightSprites();
        this.headLightOn = hasHeadLight();
        this.tailLightOn = hasTailLight();
        this.roofLightOn = hasRoofLight();
        this.headLightWantToSwitchOn = this.headLightOn;
        this.fpHeadLightSwitchOnBlend = 0;
        updateLights();
        this.objExit = spawnExit;
        this.spawningRoad = spawnRoad;
        this.tunnelState = this.objExit == null ? 1 : 0;
        Spawner end = roadManager.findNearestTunnelEnd(this.fpPos[0], spawnFacingRight);
        if (end != null) {
            this.fpEndPos[0] = end.fpPos[0];
            this.fpEndPos[1] = end.fpPos[1];
        } else {
            this.fpEndPos[0] = spawnFacingRight ? TiledLevel.fpWorldMaxX : 0;
            this.fpEndPos[1] = this.fpPos[1];
        }
        if (this.objExit != null) {
            this.ignoreTunnelCollision = true;
        }
        if (this.facingRight != spawnFacingRight) {
            this.facingRight = spawnFacingRight;
            refreshCollision();
        }
        setAIState(3);
        if (this.objExit != null) {
            removeFromCollWorld();
            this.collideType = 0;
            int[] iArr = this.fpPos;
            iArr[0] = (this.facingRight ? -cfpSpawnOffsetX : cfpSpawnOffsetX) + iArr[0];
            refreshCollision();
            this.drawLayer = 3;
        }
    }

    public static ObjMovingCar spawn(int id, int[] pos, boolean moveRight, ObjTunnel exit, RoadSection road) {
        GameObj obj = world.allocateGameObj(8);
        spawnFacingRight = moveRight;
        spawnExit = exit;
        spawnRoad = road;
        obj.initNewObj(pos, null, id);
        return (ObjMovingCar) obj;
    }

    @Override // com.fgol.game.GameObj
    protected void aiUpdateStateWander() {
        int dt = GameApp.fp_deltatime;
        if (this.forceStopped) {
            setAIState(2);
            return;
        }
        int[] data = this.wheelData;
        int l = data.length;
        int numWheels = l - 2;
        int wheelR = data[0];
        int wheelY = data[1];
        int fpDrivingForce = this.fpMaxDrivingForce / numWheels;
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
        int numFound = world.gatherObjectsInAABB(foundObjList, tempPos, tempPos2, 26);
        for (int i = 0; i < numFound; i++) {
            GameObj obj = foundObjList[i];
            if (obj != this) {
                switch (obj.objClass) {
                    case 0:
                    case 2:
                    case 3:
                    case 8:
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
        if (this.tunnelState != 1) {
            int fpDrivingForce2 = fpDrivingForce * numWheels;
            tempPos[0] = this.facingRight ? fpDrivingForce2 : -fpDrivingForce2;
            tempPos[1] = 0;
            applyForce(tempPos, this.fpPos);
        } else if (fpDrivingForce > 0) {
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
        if (0 != 0 && this.tunnelState == 1 && hasExhaustPoint()) {
            transformPoint(tempPos, this.pointExhaust);
            GameScreen.effects.create(9, 1, tempPos, 65536);
        }
    }

    @Override // com.fgol.game.ObjInteractive, com.fgol.game.GameObj
    public void process() {
        GameSoundManager.sfxPlayObject(this, 67);
        updateLights();
        updateTunnelState();
        if (!this.deleted) {
            super.process();
        }
    }

    @Override // com.fgol.game.ObjInteractive, com.fgol.game.GameObj
    protected void onDamageStateChanged(boolean finished) {
        this.forceStopped = true;
        this.headLightOn = false;
        this.tailLightOn = false;
        this.roofLightOn = false;
        super.onDamageStateChanged(finished);
    }

    @Override // com.fgol.game.ObjInteractive, com.fgol.game.GameObj
    public boolean canBeGrabbed() {
        if (this.tunnelState != 1) {
            return false;
        }
        return super.canBeGrabbed();
    }

    private void updateTunnelState() {
        boolean in;
        switch (this.tunnelState) {
            case 0:
                if (!this.spawningRoad.active) {
                    requestDelete();
                } else {
                    boolean out = false;
                    if (this.facingRight) {
                        if (this.collBody.primRough.pmin[0] > this.objExit.collBody.primRough.pmax[0]) {
                            out = true;
                        }
                    } else if (this.collBody.primRough.pmax[0] < this.objExit.collBody.primRough.pmin[0]) {
                        out = true;
                    }
                    if (out) {
                        this.tunnelState = 1;
                        this.ignoreTunnelCollision = false;
                        this.collideType = 3;
                        world.insertObjToCollWorld(this);
                        this.objExit = null;
                        this.drawLayer = 5;
                    }
                }
                break;
            case 1:
                if (this.aiState == 3 && !this.forceStopped) {
                    int ang = ((this.fpRot + 8388608) & 16777215) - 8388608 < 0 ? -(((this.fpRot + 8388608) & 16777215) - 8388608) : ((this.fpRot + 8388608) & 16777215) - 8388608;
                    if (ang < cfpDisappearMaxRot) {
                        int bottomY = this.collBody.primRough.pmax[1];
                        if ((bottomY - this.fpEndPos[1] < 0 ? -(bottomY - this.fpEndPos[1]) : bottomY - this.fpEndPos[1]) < cfpDisappearMaxHeight) {
                            int frontX = this.facingRight ? this.collBody.primRough.pmax[0] : this.collBody.primRough.pmin[0];
                            int fpDistToEnd = frontX - this.fpEndPos[0] < 0 ? -(frontX - this.fpEndPos[0]) : frontX - this.fpEndPos[0];
                            boolean otherSide = (frontX > this.fpEndPos[0]) == this.facingRight;
                            if (fpDistToEnd < 65536 || (otherSide && fpDistToEnd < 524288)) {
                                this.tunnelState = 2;
                                this.drawLayer = 3;
                                this.ignoreTunnelCollision = true;
                                this.collideType = 0;
                                world.removeObjFromCollWorld(this);
                                this.fpVel[1] = 0;
                                this.fpRotSpeed = 0;
                                resetAllForce();
                            }
                        }
                    }
                    break;
                }
                break;
            case 2:
                int endX = this.fpEndPos[0];
                if (this.facingRight) {
                    int backX = this.collBody.primRough.pmin[0];
                    in = backX > endX + cfpDisappearOffsetX;
                } else {
                    int backX2 = this.collBody.primRough.pmax[0];
                    in = backX2 < endX - cfpDisappearOffsetX;
                }
                if (in) {
                    this.disappearing = true;
                    requestDelete();
                }
                break;
        }
    }

    @Override // com.fgol.game.ObjInteractive, com.fgol.game.GameObj
    protected void updateCulling() {
        RoadSection road = roadManager.getRoadSection(this.fpPos[0]);
        if ((road == null || !road.active) && this.tunnelState == 1) {
            this.culling = true;
            super.updateCulling();
            this.culling = false;
        }
    }

    @Override // com.fgol.game.GameObj
    public void requestDelete() {
        this.spawningRoad.notifyVehicleDeleted(this, this.culling, this.disappearing);
        super.requestDelete();
    }

    private void initPointData(int[] wheels, int[] points) {
        this.wheelData = wheels;
        this.pointFlags = 0;
        int numPoint = points.length / 3;
        int i = 0;
        int idx = 0;
        while (i < numPoint) {
            int idx2 = idx + 1;
            int id = points[idx];
            int idx3 = idx2 + 1;
            int px = points[idx2];
            int idx4 = idx3 + 1;
            int py = points[idx3];
            this.pointFlags |= 1 << id;
            switch (id) {
                case 0:
                    this.pointExhaust[0] = px;
                    this.pointExhaust[1] = py;
                    break;
                case 1:
                    this.pointHeadLight[0] = px;
                    this.pointHeadLight[1] = py;
                    break;
                case 2:
                    this.pointTailLight[0] = px;
                    this.pointTailLight[1] = py;
                    break;
                case 3:
                    this.pointRoofLight1[0] = px;
                    this.pointRoofLight1[1] = py;
                    break;
                case 4:
                    this.pointRoofLight2[0] = px;
                    this.pointRoofLight2[1] = py;
                    break;
            }
            i++;
            idx = idx4;
        }
    }

    private void initWheelAndPointData() {
        switch (this.subType) {
            case 2:
                initPointData(wheelDataCar, pointDataCar);
                break;
            case 7:
                initPointData(wheelDataPoliceCar, pointDataPoliceCar);
                break;
            case 24:
                initPointData(wheelDataArmyJeep, pointDataArmyJeep);
                break;
            case 25:
                initPointData(wheelDataArmyCanvasTruck, pointDataArmyCanvasTruck);
                break;
            case 26:
                initPointData(wheelDataArmyOilTruck, pointDataArmyOilTruck);
                break;
            case 27:
                initPointData(wheelDataCorvette, pointDataCorvette);
                break;
            case 28:
                initPointData(wheelDataPickup, pointDataPickup);
                break;
            case 29:
                initPointData(wheelDataPontiac, pointDataPontiac);
                break;
            case 30:
                initPointData(wheelDataSedan, pointDataSedan);
                break;
            case 31:
                initPointData(wheelDataMobCar, pointDataMobCar);
                break;
            default:
                initPointData(wheelDataCar, pointDataCar);
                break;
        }
    }

    private void initLightSprites() {
        if (hasHeadLight()) {
            ImageSequence gfx = GameScreen.effects.getImageSequence(15);
            this.sprHeadLight.startAnim(gfx, 15, true, false, false, 65536);
        }
        if (hasTailLight()) {
            ImageSequence gfx2 = GameScreen.effects.getImageSequence(16);
            this.sprTailLight.startAnim(gfx2, 16, true, false, false, 65536);
            this.sprTailLight.flipped = false;
            this.sprTailLight.fpRot = 0;
        }
        if (hasRoofLight()) {
            ImageSequence gfx3 = GameScreen.effects.getImageSequence(10);
            this.sprRoofLight.startAnim(gfx3, 10, true, false, false, 65536);
            this.sprRoofLight.flipped = false;
            this.sprRoofLight.fpRot = 0;
        }
    }

    public boolean hasExhaustPoint() {
        return (this.pointFlags & 1) != 0;
    }

    public boolean hasHeadLight() {
        return (this.pointFlags & 2) != 0;
    }

    public boolean hasTailLight() {
        return (this.pointFlags & 4) != 0;
    }

    public boolean hasRoofLight() {
        return (this.pointFlags & 24) != 0;
    }

    /* MERGED from vineflower: bytecode fingerprint matches (tools/merge_methods.py) */
   @Override
   public void paint(fgolGraphics var1) {
      super.paint(var1);
      if (this.headLightOn) {
         AnimSprite var4 = this.sprHeadLight;
         boolean var3;
         if (!this.facingRight) {
            var3 = true;
         } else {
            var3 = false;
         }

         var4.flipped = var3;
         this.sprHeadLight.fpRot = this.fpRot;
         int var2 = (int)((long)this.fpScale * this.fpHeadLightCollScale >> 16);
         this.sprHeadLight.fpScale = (int)((long)var2 * TiledLevel.fpCameraZoomScale >> 16);
         this.sprHeadLight.tintColor = GfxUtils.lerpColour(this.fpHeadLightAlpha, -16777216, -96);
         this.sprHeadLight.blendMode = 1;
         var2 = (int)((long)((this.sprHeadLight.gfx.getRectWidth(0) * TiledLevel.cfpMetresPerScreenPixelX >> 1) - 49152) * var2 >> 16);
         tempPos[0] = this.pointHeadLight[0] + var2;
         tempPos[1] = this.pointHeadLight[1];
         this.transformPoint(tempPos, tempPos);
         TiledLevel.worldToScreenPos(tempPos, tempPos);
         this.sprHeadLight.paint(var1, tempPos[0], tempPos[1]);
      }

      if (this.tailLightOn) {
         this.sprTailLight.fpScale = (int)((long)this.fpScale * TiledLevel.fpCameraZoomScale >> 16);
         this.sprTailLight.tintColor = GfxUtils.lerpColour(this.fpTailLightAlpha, -16777216, -57312);
         this.sprTailLight.blendMode = 1;
         this.transformPoint(tempPos, this.pointTailLight);
         TiledLevel.worldToScreenPos(tempPos, tempPos);
         this.sprTailLight.paint(var1, tempPos[0], tempPos[1]);
      }

      if (this.roofLightOn) {
         this.sprRoofLight.fpScale = (int)((long)(this.fpScale << 1) * TiledLevel.fpCameraZoomScale >> 16);
         this.sprRoofLight.blendMode = 1;
         this.sprRoofLight.tintColor = GfxUtils.lerpColour(this.fpRoofLight1Alpha, -16777216, -57312);
         this.transformPoint(tempPos, this.pointRoofLight1);
         TiledLevel.worldToScreenPos(tempPos, tempPos);
         this.sprRoofLight.paint(var1, tempPos[0], tempPos[1]);
         this.sprRoofLight.tintColor = GfxUtils.lerpColour(this.fpRoofLight2Alpha, -16777216, -14671617);
         this.transformPoint(tempPos, this.pointRoofLight2);
         TiledLevel.worldToScreenPos(tempPos, tempPos);
         this.sprRoofLight.paint(var1, tempPos[0], tempPos[1]);
      }
   }

    private void updateLights() {
        int dt = GameApp.fp_deltatime;
        if (this.aiState == 4 || this.currentDamageState >= 0) {
            this.headLightWantToSwitchOn = false;
        } else if (!this.headLightWantToSwitchOn && hasHeadLight()) {
            this.headLightWantToSwitchOn = true;
        }
        if (this.headLightOn && !this.headLightWantToSwitchOn) {
            this.fpHeadLightSwitchOnBlend -= dt;
            if (this.fpHeadLightSwitchOnBlend <= 0) {
                this.fpHeadLightSwitchOnBlend = 0;
                this.headLightOn = false;
            }
        } else if (this.headLightWantToSwitchOn && this.fpHeadLightSwitchOnBlend < 65536) {
            this.headLightOn = true;
            this.fpHeadLightSwitchOnBlend = this.fpHeadLightSwitchOnBlend + dt < 65536 ? this.fpHeadLightSwitchOnBlend + dt : 65536;
        }
        if (this.headLightOn) {
            this.fpHeadLightAlpha = GameLogic.randRange(32768, 65536);
            if (this.fpHeadLightSwitchOnBlend < 65536) {
                this.fpHeadLightAlpha = (int) ((((long) this.fpHeadLightAlpha) * ((long) this.fpHeadLightSwitchOnBlend)) >> 16);
            }
            headLightCollTest();
        }
        if (this.tailLightOn) {
            this.fpTailLightAlpha = GameLogic.randRange(32768, 65536);
            if (this.fpHeadLightSwitchOnBlend < 65536) {
                this.fpTailLightAlpha = (int) ((((long) this.fpTailLightAlpha) * ((long) this.fpHeadLightSwitchOnBlend)) >> 16);
            }
        }
        if (this.roofLightOn) {
            this.fpRoofLight1Alpha = 65536 - this.fpRoofLightFlashPhase;
            this.fpRoofLight2Alpha = 65536 - ((this.fpRoofLightFlashPhase + 32768) & 65535);
            this.fpRoofLightFlashPhase += (int) ((131072 * ((long) dt)) >> 16);
            this.fpRoofLightFlashPhase &= 65535;
        }
    }

    private void headLightCollTest() {
        transformPoint(tempPos, this.pointHeadLight);
        tempPos2[0] = this.pointHeadLight[0];
        tempPos2[1] = this.pointHeadLight[1];
        int[] iArr = tempPos2;
        iArr[0] = iArr[0] + ((this.sprHeadLight.gfx.getRectWidth(0) * TiledLevel.cfpMetresPerScreenPixelX) - 49152);
        transformPoint(tempPos2, tempPos2);
        CollRequest req = tempReq;
        req.set(769, -1, this.uid);
        if (world.testRay(req, tempPos, tempPos2)) {
            this.fpHeadLightCollScale = req.fpHitRayT;
        } else {
            this.fpHeadLightCollScale = 65536;
        }
    }

    @Override // com.fgol.game.ObjInteractive, com.fgol.game.GameObj
    protected void updateMovement() {
        super.updateMovement();
        getUpDir(this.upVector);
    }

    @Override // com.fgol.game.GameObj
    public void getSpriteExtents(int[] out) {
        super.getSpriteExtents(out);
        if (this.headLightOn) {
            int offsetX = (this.sprHeadLight.gfx.getRectWidth(0) * TiledLevel.cfpMetresPerScreenPixelX) >> 1;
            tempPos[0] = this.pointHeadLight[0] + ((int) ((((long) (offsetX - 49152)) * ((long) this.fpScale)) >> 16));
            tempPos[1] = this.pointHeadLight[1];
            transformPoint(tempPos, tempPos);
            addSpriteExtents(out, this.sprHeadLight.gfx, 0, tempPos, this.fpRot, this.fpScale);
        }
    }

    @Override // com.fgol.game.GameObj
    public void checkImpactSparks(GameObj hitObj, int[] fpHitPos, int[] fpScrapeVel) {
        if (this.currentDamageState != -1 || this.aiState == 4) {
            super.checkImpactSparks(hitObj, fpHitPos, fpScrapeVel);
        }
    }

    @Override // com.fgol.game.GameObj
    public void checkSpawnRandomCrystal() {
        int crystalSpawnType = 31;
        if (this.spawningRoad != null && this.spawningRoad.isArmyRoad) {
            crystalSpawnType = 32;
        }
        Spawner.checkSpawnRandomCrystal(this.fpPos, crystalSpawnType);
    }

    /* MERGED from vineflower: bytecode fingerprint matches (tools/merge_methods.py) */
   @Override
   public void saveState(DataOutputStream var1) throws IOException {
      byte var3 = 1;
      super.saveState(var1);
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
      GameApp.outputStreamWriteIntArray(var1, this.upVector);
      var1.writeInt(this.pointFlags);
      GameApp.outputStreamWriteIntArray(var1, this.pointExhaust);
      GameApp.outputStreamWriteIntArray(var1, this.pointHeadLight);
      GameApp.outputStreamWriteIntArray(var1, this.pointTailLight);
      GameApp.outputStreamWriteIntArray(var1, this.pointRoofLight1);
      GameApp.outputStreamWriteIntArray(var1, this.pointRoofLight2);
      if (this.headLightOn) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      if (this.tailLightOn) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      if (this.roofLightOn) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      if (this.headLightWantToSwitchOn) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      var1.writeInt(this.fpHeadLightSwitchOnBlend);
      var1.writeInt(this.fpHeadLightAlpha);
      var1.writeInt(this.fpTailLightAlpha);
      var1.writeInt(this.fpRoofLight1Alpha);
      var1.writeInt(this.fpRoofLight2Alpha);
      var1.writeInt(this.fpRoofLightFlashPhase);
      var1.writeInt(this.fpHeadLightCollScale);
      var1.writeInt(this.tunnelState);
      var1.writeInt(GameLogic.getObjSaveIndex(this.objExit));
      GameApp.outputStreamWriteIntArray(var1, this.fpEndPos);
      var1.writeInt(this.fpDrivingPauseTimer);
      var1.writeInt(roadManager.getRoadSectionIndex(this.spawningRoad));
      if (this.culling) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      if (this.disappearing) {
         var2 = var3;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
   }

    @Override // com.fgol.game.ObjInteractive, com.fgol.game.GameObj
    public void loadState(DataInputStream inputStream) throws IOException {
        super.loadState(inputStream);
        this.fpTopSpeed = inputStream.readInt();
        this.fpDesiredSpeed = inputStream.readInt();
        this.fpAccelleration = inputStream.readInt();
        this.fpMaxDrivingForce = inputStream.readInt();
        this.forceStopped = inputStream.readInt() != 0;
        GameApp.inputStreamReadIntArray(inputStream, this.upVector);
        this.pointFlags = inputStream.readInt();
        GameApp.inputStreamReadIntArray(inputStream, this.pointExhaust);
        GameApp.inputStreamReadIntArray(inputStream, this.pointHeadLight);
        GameApp.inputStreamReadIntArray(inputStream, this.pointTailLight);
        GameApp.inputStreamReadIntArray(inputStream, this.pointRoofLight1);
        GameApp.inputStreamReadIntArray(inputStream, this.pointRoofLight2);
        initWheelAndPointData();
        initLightSprites();
        this.headLightOn = inputStream.readInt() != 0;
        this.tailLightOn = inputStream.readInt() != 0;
        this.roofLightOn = inputStream.readInt() != 0;
        this.headLightWantToSwitchOn = inputStream.readInt() != 0;
        this.fpHeadLightSwitchOnBlend = inputStream.readInt();
        this.fpHeadLightAlpha = inputStream.readInt();
        this.fpTailLightAlpha = inputStream.readInt();
        this.fpRoofLight1Alpha = inputStream.readInt();
        this.fpRoofLight2Alpha = inputStream.readInt();
        this.fpRoofLightFlashPhase = inputStream.readInt();
        this.fpHeadLightCollScale = inputStream.readInt();
        this.tunnelState = inputStream.readInt();
        this.objExit = (ObjTunnel) GameLogic.getObjFromSaveIndex(inputStream.readInt());
        GameApp.inputStreamReadIntArray(inputStream, this.fpEndPos);
        this.fpDrivingPauseTimer = inputStream.readInt();
        this.spawningRoad = roadManager.getRoadSectionByIndex(inputStream.readInt());
        this.culling = inputStream.readInt() != 0;
        this.disappearing = inputStream.readInt() != 0;
    }
}
