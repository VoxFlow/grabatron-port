package com.fgol.game;

import com.fgol.platform.graphics.fgolGraphics;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public abstract class ObjPlane extends GameObj {
    public static final int cCollideMask = -769;
    public static final int cNumHitPoints = 10;
    public static final int cfpDefaultPlaneMass = 327680;
    public static final int cfpInertiaBlend = 524288;
    public boolean forceExplode;
    public int fpHealthForKilling;
    public int fpMaxSpeed;
    public int overlayTint;
    public int pointsForKilling;

    public ObjPlane() {
        this.collBody = new CollBody();
    }

    @Override // com.fgol.game.GameObj
    public void reset() {
        super.reset();
        this.forceExplode = false;
    }

    protected void initPlaneCommon(int initAnimSet, int fpInitScale, int fpInitSpeed, int initPointsForKilling, int fpInitHealthForKilling, int initOverlayTint, boolean enableCollision) {
        this.fpScale = fpInitScale;
        this.fpMaxSpeed = fpInitSpeed;
        this.objType = 9;
        this.animSet = initAnimSet;
        this.fpMass = 327680;
        this.material = 2;
        if (enableCollision) {
            this.collideType = 3;
            this.collideTypeFlags = -769;
        } else {
            this.collideType = 0;
        }
        this.numHitsToDestroy = 10;
        this.numHitsToChangeState = 10;
        this.pointsForKilling = initPointsForKilling;
        this.fpHealthForKilling = fpInitHealthForKilling;
        int i = this.fpPos[0];
        GameLogic gameLogic = game;
        this.facingRight = i < GameLogic.player.fpPos[0];
        int[] iArr = this.fpVel;
        if (!this.facingRight) {
            fpInitSpeed = -fpInitSpeed;
        }
        iArr[0] = fpInitSpeed;
        this.fpVel[1] = 0;
        if (enableCollision) {
            this.collBody.initInstance(getCollData(), this);
        }
        this.canRest = false;
        setAnimState(1);
        initExtents(false);
        if (enableCollision) {
            world.insertObjToCollWorld(this);
        }
        this.overlayTint = initOverlayTint;
        this.drawLayer = 0;
        setAIState(3);
    }

    protected void updateBasicMovement() {
        int dt = GameApp.fp_deltatime;
        int fpDesiredSpeed = this.fpMaxSpeed;
        int fpDesiredVelX = this.facingRight ? fpDesiredSpeed : -fpDesiredSpeed;
        int fpAccel = (int) ((((long) fpDesiredSpeed) * ((long) 524288)) >> 16);
        int fpVelAdd = (int) ((((long) fpAccel) * ((long) dt)) >> 16);
        this.fpVel[0] = GameLogic.moveValueWithDamping(this.fpVel[0], fpDesiredVelX, fpVelAdd, 524288, 8192);
        this.fpVel[1] = GameLogic.moveValueWithDamping(this.fpVel[1], 0, fpVelAdd, 524288, 8192);
        int fpRotStep = (int) ((4194304 * ((long) dt)) >> 16);
        this.fpRot = GameLogic.moveAngleWithDamping(this.fpRot, 0, fpRotStep, 524288, 8192);
        this.fpRotSpeed = 0;
    }

    @Override // com.fgol.game.GameObj
    protected void aiUpdateStateWander() {
        if (this.forceExplode) {
            setAIState(6);
            explode();
        } else {
            updateBasicMovement();
            updateShooting();
        }
    }

    protected void updateShooting() {
    }

    @Override // com.fgol.game.GameObj
    public void paint(fgolGraphics g) {
        super.paint(g);
        if (this.overlayTint != 0) {
            TiledLevel.worldToScreenPos(tempPos, this.fpPos);
            drawTintedOverlay(g, this.animSprite, tempPos, this.overlayTint);
        }
    }

    @Override // com.fgol.game.GameObj
    public void process() {
        if (game.gameState == 3 || game.gameSubState != 1) {
        }
        super.process();
    }

    @Override // com.fgol.game.GameObj
    protected void updateMovement() {
        super.updateMovement();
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

    /* MERGED from cfr: bytecode fingerprint matches (tools/merge_methods.py) */
    @Override
    public void triggerNextDamageState(boolean bl, boolean bl2, boolean bl3, boolean bl4, int[] nArray) {
        if (bl2 && bl3) {
            this.doBulletRicochetFX(nArray);
            return;
        }
        if (!bl2) return;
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

    protected void explode() {
        GameScreen.effects.create(3, 4, this.fpPos, 262144);
        GameScreen.effects.create(2, 1, this.fpPos, 131072);
        ObjBlastRadius.spawn(0, this.fpPos, -1);
        GameSoundManager.sfxPlayObject(this, 1);
        GameSoundManager.sfxPlayObject(this, 17);
        int w = this.fpSpriteExtents[2] >> 1;
        int h = this.fpSpriteExtents[3] >> 1;
        ObjDebris.spawn(28, 4, this.fpPos, w, h, this.fpScale, -1, 0, this.overlayTint);
        ObjDebris.spawn(28, 3, this.fpPos, w, h, this.fpScale, 6, 0, this.overlayTint);
        ObjDebris.spawn(28, 1, this.fpPos, w, h, this.fpScale, 7, 0, this.overlayTint);
        ObjDebris.spawn(1, 4, this.fpPos, w, h, this.fpScale, -1);
        MissionManager.get().onAction(3, this, this.fpPos[0], this.fpPos[1]);
        GameLogic gameLogic = game;
        GameLogic.player.awardPointsAndSpawnEnergyBall(this.pointsForKilling, this.fpHealthForKilling, this.fpPos, true, true, true);
        requestDelete();
    }

    /* MERGED from vineflower: bytecode fingerprint matches (tools/merge_methods.py) */
   @Override
   public void saveState(DataOutputStream var1) throws IOException {
      byte var3 = 1;
      super.saveState(var1);
      var1.writeInt(this.fpMaxSpeed);
      var1.writeInt(this.pointsForKilling);
      var1.writeInt(this.fpHealthForKilling);
      var1.writeInt(this.overlayTint);
      byte var2;
      if (this.forceExplode) {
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
        this.fpMaxSpeed = inputStream.readInt();
        this.pointsForKilling = inputStream.readInt();
        this.fpHealthForKilling = inputStream.readInt();
        this.overlayTint = inputStream.readInt();
        this.forceExplode = inputStream.readInt() != 0;
        if (inputStream.readInt() != 0) {
            this.collBody.initInstance(getCollData(), this);
        }
    }
}
