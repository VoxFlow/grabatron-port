package com.fgol.game;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class ObjBridgeSegment extends GameObj {
    public static final int cPointsForDestroying = 500;
    public static final int eMaxTypes = 3;
    public static final int eTypeLeft = 0;
    public static final int eTypeMiddle = 2;
    public static final int eTypeRight = 1;
    public boolean isEndPoint;

    public ObjBridgeSegment() {
        this.collBody = new CollBody();
    }

    @Override // com.fgol.game.GameObj
    public void reset() {
        super.reset();
        this.isEndPoint = false;
    }

    @Override // com.fgol.game.GameObj
    public void initNewObj() {
        this.objType = 5;
        this.animSet = this.subType == 2 ? 37 : 36;
        this.material = 2;
        this.collBody.initInstance(getCollData(), this);
        this.numHitsToChangeState = 4;
        this.numHitsToDestroy = 5;
        this.animState = 0;
        setAnimState(1);
        initExtents(false);
        this.collideType = 2;
        refreshCollision();
        world.insertObjToCollWorld(this);
        setAIState(2);
        initDamageStates(1);
        this.isEndPoint = this.subType == 0 || this.subType == 1;
        this.facingRight = this.subType != 1;
        this.animSprite.pause(true);
        this.drawLayer = 8;
    }

    @Override // com.fgol.game.GameObj
    public void triggerNextDamageState(boolean straightToLastState, boolean onlyFX, boolean bulletHit, boolean explosionHit, int[] fpDamagePos) {
        if (this.fpDamageSwitchTimer <= 0) {
            if (onlyFX && bulletHit) {
                doBulletRicochetFX(fpDamagePos);
            }
            if (straightToLastState) {
                this.currentDamageState = this.numDamageStates - 1;
            }
            int w = this.fpSpriteExtents[2] >> 1;
            int h = this.fpSpriteExtents[3] >> 1;
            boolean lastState = this.currentDamageState == this.numDamageStates + (-1);
            if (lastState && this.isEndPoint) {
                onlyFX = true;
                if (this.instantDestructionHit) {
                    return;
                }
            }
            if (onlyFX) {
                GameScreen.effects.create(0, 1, fpDamagePos, 32768);
                ObjDebris.spawn(2, 1, fpDamagePos, 65536, 32768, this.fpScale, -1);
                ObjDebris.spawn(1, 1, fpDamagePos, 65536, 32768, this.fpScale, -1);
                GameSoundManager.sfxPlayObject(this, 129);
            } else {
                ObjDebris.spawn(5, 4, this.fpPos, w, h, this.fpScale, -1);
                GameScreen.effects.create(3, 4, this.fpPos, 131072);
                GameSoundManager.sfxPlayObject(this, 15);
            }
            if (!onlyFX) {
                triggerNextDamageStateInternal(16384);
            }
        }
    }

    @Override // com.fgol.game.GameObj
    protected void onDamageStateChanged(boolean finished) {
        MissionManager.get().onAction(2, this, this.fpPos[0], this.fpPos[1]);
        if (finished) {
            MissionManager.get().onAction(3, this, this.fpPos[0], this.fpPos[1]);
            GameLogic gameLogic = game;
            GameLogic.player.awardPointsAndSpawnEnergyBall(500, 0, this.fpPos, true, true, true);
            checkSpawnRandomCrystal();
            requestDelete();
        }
    }

    public void doBulletRicochetFX(int[] fpHitPos) {
        ObjDebris.spawn(5, 4, fpHitPos, 0, 0, 8192, -1);
        GameScreen.effects.create(0, 1, fpHitPos, 10922);
    }

    /* MERGED from vineflower: bytecode fingerprint matches (tools/merge_methods.py) */
   @Override
   public void saveState(DataOutputStream var1) throws IOException {
      super.saveState(var1);
      byte var2;
      if (this.isEndPoint) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
   }

    @Override // com.fgol.game.GameObj
    public void loadState(DataInputStream inputStream) throws IOException {
        super.loadState(inputStream);
        this.isEndPoint = inputStream.readInt() != 0;
        this.collBody.initInstance(getCollData(), this);
    }
}
