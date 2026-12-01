package com.fgol.game;

import com.fgol.lib.sys.FixedPoint;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class ObjRubble extends GameObj {
    public static final int cfpFireSpawnRate = 655360;
    public static final int cfpFireSpawnTime = 6553;
    public static final int cfpSinkIntoGroundAmount = 16384;
    public static final int eNumTypes = 2;
    public static final int eParamAnimSet = 0;
    public static final int eParamBaseWidth = 1;
    public static final int eParamParticleFX = 2;
    public static final int eParamParticleScale = 4;
    public static final int eParamParticleSpawnRate = 3;
    public static final int eTypeConcrete = 0;
    public static final int eTypeNone = -1;
    public static final int eTypeWood = 1;
    private static int fpInitWidth;
    private static boolean initOnFire;
    public int fpFXScale;
    public int fpFireSpawnTimer;
    public int fpSmokeSpawnTime;
    public int fpSmokeSpawnTimer;
    public int fpSpawnWidth;
    public int fx;
    public boolean onFire;
    public Spawner parentSpawner;
    public static final int cfpMinSizeToEnableFX = FixedPoint.stringToFP("0.4");
    public static final int[][] cSpawnData = {new int[]{110, 2097152, 15, 196608, 65536}, new int[]{111, 1900544, 15, 196608, 65536}};

    @Override // com.fgol.game.GameObj
    public void reset() {
        super.reset();
        this.fpSmokeSpawnTimer = 0;
        this.fpFireSpawnTimer = 0;
    }

    public static ObjRubble spawn(int id, int[] pos, int width, Spawner _parentSpawner, boolean _onFire) {
        GameObj obj = world.allocateGameObj(29);
        fpInitWidth = width;
        initOnFire = _onFire;
        obj.initNewObj(pos, null, id);
        ObjRubble r = (ObjRubble) obj;
        r.parentSpawner = _parentSpawner;
        if (_parentSpawner != null) {
            _parentSpawner.notifyRubbleCreated(r);
        }
        return r;
    }

    @Override // com.fgol.game.GameObj
    public void initNewObj() {
        this.objType = 7;
        int[] table = cSpawnData[this.subType];
        this.animSet = table[0];
        int fpBaseWidth = table[1];
        this.fpScale = (int) ((((long) fpInitWidth) << 16) / ((long) fpBaseWidth));
        this.fpSpawnWidth = fpInitWidth;
        this.fx = table[2];
        if (this.fpScale < cfpMinSizeToEnableFX) {
            this.fx = -1;
        }
        if (this.fx >= 0) {
            this.fpSmokeSpawnTime = (int) (4294967296L / ((long) table[3]));
            this.fpFXScale = table[4];
            this.fpFXScale = (int) ((((long) this.fpFXScale) * ((long) this.fpScale)) >> 16);
            this.onFire = initOnFire;
        } else {
            this.onFire = false;
        }
        this.facingRight = GameLogic.randBoolean();
        this.animState = 0;
        this.collideType = 0;
        setAnimState(1);
        this.animSprite.pause(true);
        initExtents(false);
        snapToGround(true, true, false);
        int[] iArr = this.fpPos;
        iArr[1] = iArr[1] + 16384;
        this.drawLayer = 0;
        setAIState(2);
    }

    @Override // com.fgol.game.GameObj
    protected void aiUpdateStateIdle() {
        int dt = GameApp.fp_deltatime;
        if (this.fx >= 0) {
            this.fpSmokeSpawnTimer -= dt;
            if (this.fpSmokeSpawnTimer <= 0) {
                GameScreen.effects.create(this.fx, 1, this.fpPos, this.fpFXScale);
                this.fpSmokeSpawnTimer = this.fpSmokeSpawnTime;
            }
            if (this.onFire) {
                this.fpFireSpawnTimer -= dt;
                if (this.fpFireSpawnTimer <= 0) {
                    GameScreen.effects.create(25, 1, this.fpPos, this.fpFXScale << 1, 0);
                    this.fpFireSpawnTimer = 6553;
                }
                GameSoundManager.sfxPlayObject(this, 5);
            }
        }
    }

    @Override // com.fgol.game.GameObj
    public void requestDelete() {
        if (this.parentSpawner != null) {
            this.parentSpawner.notifyRubbleCulled(this);
        }
        super.requestDelete();
    }

    @Override // com.fgol.game.GameObj
    protected void updateCulling() {
        if (this.parentSpawner == null || this.parentSpawner.state != 1) {
            super.updateCulling();
        }
    }

    /* MERGED from vineflower: bytecode fingerprint matches (tools/merge_methods.py) */
   @Override
   public void saveState(DataOutputStream var1) throws IOException {
      super.saveState(var1);
      var1.writeInt(this.fpSpawnWidth);
      var1.writeInt(this.fpSmokeSpawnTimer);
      var1.writeInt(this.fpFireSpawnTimer);
      var1.writeInt(this.fpSmokeSpawnTime);
      var1.writeInt(this.fx);
      var1.writeInt(this.fpFXScale);
      var1.writeInt(Spawner.manager.getSpawnerIndex(this.parentSpawner));
      byte var2;
      if (this.onFire) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
   }

    @Override // com.fgol.game.GameObj
    public void loadState(DataInputStream inputStream) throws IOException {
        super.loadState(inputStream);
        this.fpSpawnWidth = inputStream.readInt();
        this.fpSmokeSpawnTimer = inputStream.readInt();
        this.fpFireSpawnTimer = inputStream.readInt();
        this.fpSmokeSpawnTime = inputStream.readInt();
        this.fx = inputStream.readInt();
        this.fpFXScale = inputStream.readInt();
        this.parentSpawner = Spawner.manager.getSpawnerByIndex(inputStream.readInt());
        this.onFire = inputStream.readInt() != 0;
    }
}
