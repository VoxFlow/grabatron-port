package com.fgol.game;

import com.fgol.lib.gfx.ImageSequence;
import com.fgol.lib.sys.FixedPoint;
import com.fgol.lib.sys.VecMath;
import com.fgol.platform.graphics.fgolGraphics;
import com.fgol.platform.system.SoundBank;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Vector;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class ObjRocket extends GameObj {
    public static final int cfpHeatSeekingRotDecellRate = 134217728;
    public static final int cfpHeatSeekingRotSpeedFast = 33554432;
    public static final int cfpHeatSeekingRotSpeedSlow = 8388608;
    private static final int cfpPlayerMissileFollowAngleIncrement = 327680;
    private static final int cfpRadius = 65536;
    public static final int eDataAnimSet = 0;
    public static final int eDataBlastType = 9;
    public static final int eDataDamage = 4;
    public static final int eDataFlags = 8;
    public static final int eDataPropelTime = 3;
    public static final int eDataSFXMax = 11;
    public static final int eDataSFXMin = 10;
    public static final int eDataScale = 1;
    public static final int eDataSmokeFX = 5;
    public static final int eDataSmokeSpawnOffset = 7;
    public static final int eDataSmokeSpawnRate = 6;
    public static final int eDataSpeed = 2;
    public static final int eFlagHasFlame = 1;
    public static final int eFlagIsHeatSeeking = 2;
    public static final int eNumTypes = 8;
    public static final int eTypeFighterJet = 4;
    public static final int eTypeHeli = 2;
    public static final int eTypeHeliWeak = 6;
    public static final int eTypeMissile = 3;
    public static final int eTypeMissilePlayer = 7;
    public static final int eTypeMissileSpecial = 5;
    public static final int eTypeRocketLauncher = 0;
    public static final int eTypeTank = 1;
    private static int[] spawnDir;
    private static int spawnIgnoreObjID;
    public boolean doFlame;
    public int fpDamage;
    public int fpHeatSeekingRotSpeed;
    private int fpPlayerMissileFollowAngle;
    public int fpPropelTime;
    public int fpSmokeSpawnOffset;
    public int fpSmokeSpawnTime;
    public int fpSmokeSpawnTimer;
    public int ignoreObjID;
    public boolean isHeatSeeking;
    public int smokeFX;
    public GameObj targetObj;
    public static final int cfpRocketMass = FixedPoint.stringToFP("0.01");
    public static final int cfpFlameScale = FixedPoint.stringToFP("0.3");
    public static final int cfpFlameOffset = FixedPoint.stringToFP("2.2");
    public static int[][] data = {new int[]{33, 32768, 1966080, 131072, 524288, 10, 1966080, 131072, 1, 8, 25, 25}, new int[]{40, 65536, 3932160, 65536, 1048576, 11, 3932160, 262144, 0, 3, 21, 21}, new int[]{33, 65536, 3276800, 131072, 524288, 10, 1966080, 131072, 3, 4, 25, 25}, new int[]{33, 65536, 2621440, 131072, 524288, 10, 1966080, 131072, 3, 8, 21, 21}, new int[]{33, 65536, 4915200, 65536, 655360, 10, 1966080, 131072, 3, 9, 25, 25}, new int[]{33, 98304, 3276800, 131072, 6553600, 10, 1966080, 131072, 3, 8, 21, 21}, new int[]{33, 65536, 3276800, 131072, 524288, 10, 1966080, 131072, 3, 7, 25, 25}, new int[]{160, 65536, 3276800, 2097152, 6553600, 41, 1966080, 131072, 3, 8, 21, 21}};
    private int[] destPos = new int[2];
    public AnimSprite sprFlame = new AnimSprite();

    @Override // com.fgol.game.GameObj
    public void reset() {
        super.reset();
        this.fpSmokeSpawnTimer = 0;
    }

    @Override // com.fgol.game.GameObj
    public void removeRefs(boolean recycle) {
        super.removeRefs(recycle);
        if (!recycle) {
            this.sprFlame = null;
        }
    }

    @Override // com.fgol.game.GameObj
    public void initNewObj() {
        int[] table = data[this.subType];
        this.objType = 6;
        this.animSet = table[0];
        this.animState = 0;
        setAnimState(1);
        initExtents(false);
        setAIState(2);
        this.fpScale = table[1];
        int speed = table[2];
        int fpDifficultyScale = 65536 + game.fpDifficulty;
        int speed2 = (int) ((((long) speed) * ((long) fpDifficultyScale)) >> 16);
        this.fpVel[0] = (int) ((((long) spawnDir[0]) * ((long) speed2)) >> 16);
        this.fpVel[1] = (int) ((((long) spawnDir[1]) * ((long) speed2)) >> 16);
        this.fpPropelTime = table[3];
        this.fpPropelTime = (int) ((((long) this.fpPropelTime) << 16) / ((long) fpDifficultyScale));
        this.fpDamage = table[4];
        this.fpSmokeSpawnOffset = table[7];
        this.smokeFX = table[5];
        this.fpSmokeSpawnTime = (int) (4294967296L / ((long) table[6]));
        setRotToPointInDirection(spawnDir);
        int flags = table[8];
        this.doFlame = (flags & 1) != 0;
        this.isHeatSeeking = (flags & 2) != 0;
        this.fpHeatSeekingRotSpeed = 33554432;
        this.ignoreObjID = spawnIgnoreObjID;
        if (this.doFlame) {
            ImageSequence gfxFlame = GameScreen.effects.getImageSequence(7);
            this.sprFlame.startAnim(gfxFlame, 0, true, false, false, 65536);
        }
        if (this.subType == 4 || this.subType == 2 || this.subType == 6) {
            this.collideTypeFlags &= -769;
        }
        this.targetObj = GameLogic.player;
        this.fpPlayerMissileFollowAngle = 0;
    }

    public static ObjRocket spawn(int id, int[] pos, int[] dir, int _ignoreObjID, GameObj target) {
        GameObj obj = world.allocateGameObj(11);
        spawnDir = dir;
        spawnIgnoreObjID = _ignoreObjID;
        obj.initNewObj(pos, null, id);
        ((ObjRocket) obj).targetObj = target;
        if (obj != null) {
            int sfxMin = data[id][10];
            int sfxMax = data[id][11];
            if (sfxMin != -1) {
                int sfx = GameLogic.randRange(sfxMin, sfxMax);
                GameSoundManager.sfxPlayObject(obj, sfx);
            }
        }
        return (ObjRocket) obj;
    }

    public static ObjRocket spawn(int id, int[] pos, int[] dir, int _ignoreObjID) {
        return spawn(id, pos, dir, _ignoreObjID, GameLogic.player);
    }

    @Override // com.fgol.game.GameObj
    protected void aiUpdateStateIdle() {
        int dt = GameApp.fp_deltatime;
        if (this.fpPropelTime > 0) {
            this.fpPropelTime -= dt;
            this.fpPropelTime = this.fpPropelTime > 0 ? this.fpPropelTime : 0;
            updateFX();
            if (this.isHeatSeeking) {
                updateHeatSeeking();
                return;
            }
            return;
        }
        int[] iArr = this.fpVel;
        iArr[1] = iArr[1] + ((int) ((3276800 * ((long) dt)) >> 16));
        applyDrag();
        setRotToPointInVelDirection();
        this.fpFadeAlpha -= dt;
        if (this.fpFadeAlpha <= 0) {
            requestDelete();
        }
    }

    private void updateFX() {
        int dt = GameApp.fp_deltatime;
        this.fpSmokeSpawnTimer -= dt;
        if (this.fpSmokeSpawnTimer <= 0) {
            this.fpSmokeSpawnTimer = this.fpSmokeSpawnTime;
            VecMath.norm2d(tempPos, this.fpVel);
            tempPos[0] = this.fpPos[0] + ((int) ((((long) tempPos[0]) * ((long) (-this.fpSmokeSpawnOffset))) >> 16));
            tempPos[1] = this.fpPos[1] + ((int) ((((long) tempPos[1]) * ((long) (-this.fpSmokeSpawnOffset))) >> 16));
            GameScreen.effects.create(this.smokeFX, 1, tempPos, 65536);
        }
    }

    @Override // com.fgol.game.GameObj
    public void process() {
        if (this.fpPropelTime > 0 && testCollision()) {
            doExplosionFX();
            requestDelete();
        } else {
            super.process();
        }
    }

    private boolean testCollision() {
        CollRequest req = tempReq;
        req.set(67335, this.collideTypeFlags, this.ignoreObjID);
        boolean result = world.testRay(req, this.fpLastPos, this.fpPos);
        GameObj obj = req.hitObj;
        if (obj != null) {
            storeLastCollidedObjDetails(obj);
            obj.storeLastCollidedObjDetails(this);
        }
        return result;
    }

    @Override // com.fgol.game.GameObj
    protected void updateAnimation() {
        super.updateAnimation();
        if (!this.hidden && this.sprFlame != null && this.doFlame) {
            int dt = GameApp.fp_deltatime;
            if (this.fpAnimScaleRate != 65536) {
                dt = (int) ((((long) dt) * ((long) this.fpAnimScaleRate)) >> 16);
            }
            this.sprFlame.animate(dt);
        }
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
      if (this.doFlame && this.fpPropelTime > 0) {
         this.transformPointX(tempPos2, -cfpFlameOffset);
         TiledLevel.worldToScreenPos(tempPos, tempPos2);
         this.sprFlame.flipped = this.animSprite.flipped;
         this.sprFlame.fpRot = this.animSprite.fpRot - 4194304 & 16777215;
         this.sprFlame.fpScale = (int)((long)cfpFlameScale * TiledLevel.fpCameraZoomScale >> 16);
         this.sprFlame.tintColor = -1;
         this.sprFlame.blendMode = 1;
         this.sprFlame.paint(var1, tempPos[0], tempPos[1]);
      }
   }

    private void doExplosionFX() {
        if (this.subType == 1) {
            GameScreen.effects.create(4, 4, this.fpPos, 131072);
            GameScreen.effects.create(2, 1, this.fpPos, 49152);
        } else if (this.subType == 7) {
            GameScreen.effects.create(42, 4, this.fpPos, 131072);
            GameScreen.effects.create(43, 1, this.fpPos, 65536);
        } else {
            GameScreen.effects.create(3, 4, this.fpPos, 131072);
            GameScreen.effects.create(2, 1, this.fpPos, 65536);
        }
        ObjBlastRadius.spawn(data[this.subType][9], this.fpPos, this.ignoreObjID);
        SoundBank.sfxPlay(GameLogic.randRange(1, 3), false, 100, 0);
    }

    public static int getLaunchSpeed(int id) {
        int speed = data[id][2];
        return (int) ((((long) speed) * ((long) (65536 + game.fpDifficulty))) >> 16);
    }

    public void updateHeatSeeking() {
        int dt = GameApp.fp_deltatime;
        int speed = data[this.subType][2];
        this.fpHeatSeekingRotSpeed -= (int) ((134217728 * ((long) dt)) >> 16);
        this.fpHeatSeekingRotSpeed = this.fpHeatSeekingRotSpeed > 8388608 ? this.fpHeatSeekingRotSpeed : 8388608;
        if (this.subType == 7) {
            if (this.targetObj == null || this.targetObj.deleted) {
                ObjPlayer player = GameLogic.player;
                Weapon weapon = player.weapon;
                if (weapon != null) {
                    MissileWeapon mw = (MissileWeapon) weapon;
                    Vector targetResult = mw.acquireTargetForMissile();
                    GameObj targetObject = (GameObj) targetResult.elementAt(0);
                    TargetType targetType = (TargetType) targetResult.elementAt(1);
                    if (targetObject != null && targetType != null && this.targetObj.numMissilesFiredAtMe < targetType.maxMissiles) {
                        this.targetObj = targetObject;
                        this.targetObj.numMissilesFiredAtMe++;
                        getInterceptDirection(tempPos, this.fpPos, speed, this.targetObj.fpPos, this.targetObj.fpVel);
                    } else {
                        getInterceptDirection(tempPos, this.fpPos, speed, player.fpPos, player.fpVel);
                    }
                }
            } else {
                getInterceptDirection(tempPos, this.fpPos, speed, this.targetObj.fpPos, this.targetObj.fpVel);
            }
        } else if (this.subType == 5 || this.fpAIStateTime < 32768) {
            getInterceptDirection(tempPos, this.fpPos, speed, this.targetObj.fpPos, this.targetObj.fpVel);
        } else {
            tempPos[0] = this.targetObj.fpPos[0] - this.fpPos[0];
            tempPos[1] = this.targetObj.fpPos[1] - this.fpPos[1];
            VecMath.norm2d(tempPos, tempPos);
        }
        int r = FixedPoint.asinLut(tempPos[1]);
        if (tempPos[0] < 0) {
            r = 8388608 - r;
        }
        int step = (int) ((((long) this.fpHeatSeekingRotSpeed) * ((long) dt)) >> 16);
        this.fpRot = GameLogic.moveAngle(this.fpRot, r & 16777215, step);
        int fpSin = FixedPoint.sinLut(this.fpRot);
        int fpCos = FixedPoint.sinLut(this.fpRot + 4194304);
        this.fpVel[0] = (int) ((((long) speed) * ((long) fpCos)) >> 16);
        this.fpVel[1] = (int) ((((long) speed) * ((long) fpSin)) >> 16);
    }

    /* MERGED from vineflower: bytecode fingerprint matches (tools/merge_methods.py) */
   @Override
   public void saveState(DataOutputStream var1) throws IOException {
      byte var3 = 1;
      super.saveState(var1);
      var1.writeInt(this.fpPropelTime);
      var1.writeInt(this.fpDamage);
      var1.writeInt(this.smokeFX);
      var1.writeInt(this.fpSmokeSpawnTimer);
      var1.writeInt(this.fpSmokeSpawnTime);
      var1.writeInt(this.fpSmokeSpawnOffset);
      byte var2;
      if (this.doFlame) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      if (this.isHeatSeeking) {
         var2 = var3;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      var1.writeInt(this.fpHeatSeekingRotSpeed);
      var1.writeInt(this.ignoreObjID);
   }

    @Override // com.fgol.game.GameObj
    public void loadState(DataInputStream inputStream) throws IOException {
        super.loadState(inputStream);
        this.fpPropelTime = inputStream.readInt();
        this.fpDamage = inputStream.readInt();
        this.smokeFX = inputStream.readInt();
        this.fpSmokeSpawnTimer = inputStream.readInt();
        this.fpSmokeSpawnTime = inputStream.readInt();
        this.fpSmokeSpawnOffset = inputStream.readInt();
        this.doFlame = inputStream.readInt() != 0;
        this.isHeatSeeking = inputStream.readInt() != 0;
        this.fpHeatSeekingRotSpeed = inputStream.readInt();
        this.ignoreObjID = inputStream.readInt();
    }
}
