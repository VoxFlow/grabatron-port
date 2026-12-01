package com.fgol.game;

import com.fgol.lib.sys.FixedPoint;
import com.fgol.platform.graphics.fgolGraphics;
import com.fgol.platform.system.SoundBank;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class ObjBullet extends GameObj {
    public static final int eDataAnimSet = 0;
    public static final int eDataDamage = 4;
    public static final int eDataLifeTime = 3;
    public static final int eDataSpeedMax = 2;
    public static final int eDataSpeedMin = 1;
    public static final int eTypeHeli = 2;
    public static final int eTypePistol = 1;
    public static final int eTypeShotgun = 0;
    private static int[] spawnDir;
    public int fpDamage;
    public int fpLifeTime;
    public static final int cfpGlobalPlayerDamageScale = FixedPoint.stringToFP("0.38");
    public static final int cfpGlobalObjDamageScale = FixedPoint.stringToFP("4");
    public static int[][] data = {new int[]{32, FixedPoint.stringToFP("45"), FixedPoint.stringToFP("55"), 32768, 327680}, new int[]{32, FixedPoint.stringToFP("60"), FixedPoint.stringToFP("60"), 65536, 983040}, new int[]{32, FixedPoint.stringToFP("120"), FixedPoint.stringToFP("120"), 65536, 327680}};

    @Override // com.fgol.game.GameObj
    public void reset() {
        super.reset();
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
        int speed = GameLogic.randRange(table[1], table[2]);
        int fpDifficultyScale = 65536 + game.fpDifficulty;
        int speed2 = (int) ((((long) speed) * ((long) fpDifficultyScale)) >> 16);
        this.fpVel[0] = (int) ((((long) spawnDir[0]) * ((long) speed2)) >> 16);
        this.fpVel[1] = (int) ((((long) spawnDir[1]) * ((long) speed2)) >> 16);
        this.fpLifeTime = table[3];
        this.fpLifeTime = (int) ((((long) speed2) << 16) / ((long) fpDifficultyScale));
        this.fpDamage = table[4];
        setRotToPointInDirection(spawnDir);
        this.tintColor = 5263440;
    }

    public static ObjBullet spawn(int id, int[] pos, int[] dir) {
        GameObj obj = world.allocateGameObj(10);
        spawnDir = dir;
        obj.initNewObj(pos, null, id);
        return (ObjBullet) obj;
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
      this.animSprite.blendMode = 1;
      this.animSprite.paint(var1, tempPos[0], tempPos[1]);
   }

    @Override // com.fgol.game.GameObj
    protected void aiUpdateStateIdle() {
        int sfx;
        this.fpLifeTime -= GameApp.fp_deltatime;
        if (this.fpLifeTime <= 0) {
            requestDelete();
            return;
        }
        if (this.fpLifeTime < 16384) {
            this.fpFadeAlpha = this.fpLifeTime << 2;
        }
        CollRequest req = tempReq;
        req.set(67335, -1, this.uid);
        if (world.testRay(req, this.fpLastPos, this.fpPos)) {
            if (req.inSolidSpace) {
                int[] iArr = this.fpPos;
            } else {
                int[] fpHitPos = req.fpHitPos;
            }
            GameObj obj = req.hitObj;
            if (obj != null) {
                int damage = obj.objClass == 0 ? (int) ((((long) this.fpDamage) * ((long) cfpGlobalPlayerDamageScale)) >> 16) : (int) ((((long) this.fpDamage) * ((long) cfpGlobalObjDamageScale)) >> 16);
                obj.inflictPointDamage(damage, true, false, false, req.fpHitPos);
                storeLastCollidedObjDetails(obj);
                obj.storeLastCollidedObjDetails(this);
            } else {
                int mat = TiledLevel.getMaterial(req.fpHitPos);
                switch (mat) {
                    case 6:
                        sfx = GameLogic.randRange(10, 11);
                        int fx = 23;
                        if (GameLogic.randRange(0, 3) == 0) {
                            fx = 22;
                        }
                        GameScreen.effects.create(fx, 4, req.fpHitPos, 65536);
                        break;
                    case 7:
                    case 8:
                        sfx = GameLogic.randRange(10, 11);
                        ObjDebris.spawn(4, 4, req.fpHitPos, 0, 0, 21845, -1);
                        break;
                    default:
                        sfx = GameLogic.randRange(10, 11);
                        ObjDebris.spawn(4, 4, req.fpHitPos, 0, 0, 21845, -1);
                        break;
                }
                SoundBank.sfxPlay(sfx, false, 100, 0);
                GameScreen.effects.create(0, 1, req.fpHitPos, 21845);
            }
            requestDelete();
        }
    }

    @Override // com.fgol.game.GameObj
    public void saveState(DataOutputStream outputStream) throws IOException {
        super.saveState(outputStream);
        outputStream.writeInt(this.fpLifeTime);
        outputStream.writeInt(this.fpDamage);
    }

    @Override // com.fgol.game.GameObj
    public void loadState(DataInputStream inputStream) throws IOException {
        super.loadState(inputStream);
        this.fpLifeTime = inputStream.readInt();
        this.fpDamage = inputStream.readInt();
    }
}
