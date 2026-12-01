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
public class ObjCrystal extends GameObj {
    public static final int cfpAppearTime = 16384;
    public static final int cfpAutoCollectLerpSpeed = 131072;
    public static final int cfpBackWibbleSpeed = 11337728;
    public static final int cfpCollectParticleRate = 1310720;
    public static final int cfpCollectParticleTime = 3276;
    public static final int cfpDefaultCollectLockTime = 32768;
    public static final int cfpLightMoveSpeed1 = -3997696;
    public static final int cfpLightMoveSpeed2 = 2162688;
    public static final int cfpLightRotSpeed1 = 4194304;
    public static final int cfpLightRotSpeed2 = -2424832;
    public static final int cfpLightWibbleSpeed = 9109504;
    public static final int cfpLongCollectLockTime = 65536;
    public static final int cfpStaticLightScale = 65536;
    public static final int eNumTypes = 4;
    public static final int eTypeBlack = 3;
    public static final int eTypeBlue = 2;
    public static final int eTypeGreen = 1;
    public static final int eTypeRandom = 4;
    public static final int eTypeRed = 0;
    private static boolean spawnWithExtraLongDisplayTime;
    public boolean autoCollecting;
    public boolean collected;
    public int fpAutoCollectLerp;
    public int fpAutoCollectSpeed;
    public int fpBackScale;
    public int fpBackWibblePhase;
    public int fpCollectLockTime;
    public int fpCollectParticleTimer;
    public int fpCollectScale;
    public int fpCollectWibble;
    public int fpLightMovePhase1;
    public int fpLightMovePhase2;
    public int fpLightRot1;
    public int fpLightRot2;
    public int fpLightScale1;
    public int fpLightScale2;
    public int fpLightWibblePhase;
    public static final int cfpCollectWibbleSpeed = FixedPoint.stringToFP("1.5");
    public static final int cfpLight1MoveRadius = FixedPoint.stringToFP("1.0");
    public static final int cfpLight2MoveRadius = FixedPoint.stringToFP("0.88");
    public static final int[] cTints = {-8359824, -9404304, -12566432, -10461088};
    public static final int[] cCollectFX = {28, 29, 30, 31};
    public static final int[] cfpSize = {FixedPoint.stringToFP("0.7"), FixedPoint.stringToFP("1.33"), FixedPoint.stringToFP("1.67"), FixedPoint.stringToFP("2.0")};
    public static final int[] cNumAwarded = {10, 50, 250, 1000};
    public int[] fpAutoCollectPos = new int[2];
    public int[] fpLightOffset1 = new int[2];
    public int[] fpLightOffset2 = new int[2];
    public AnimSprite sprLight = new AnimSprite();

    @Override // com.fgol.game.GameObj
    public void removeRefs(boolean recycle) {
        super.removeRefs(recycle);
        if (!recycle) {
            this.sprLight = null;
        }
    }

    @Override // com.fgol.game.GameObj
    public void reset() {
        super.reset();
        this.autoCollecting = false;
        this.collected = false;
        this.fpCollectWibble = 0;
        this.fpAutoCollectSpeed = 0;
        this.fpCollectScale = 0;
        this.fpBackScale = 65536;
        this.fpLightScale1 = 65536;
        this.fpLightScale2 = 65536;
        int[] iArr = this.fpLightOffset1;
        this.fpLightOffset1[1] = 0;
        iArr[0] = 0;
        int[] iArr2 = this.fpLightOffset2;
        this.fpLightOffset2[1] = 0;
        iArr2[0] = 0;
        this.fpCollectParticleTimer = 0;
    }

    public static void initLevel() {
        spawnWithExtraLongDisplayTime = false;
    }

    @Override // com.fgol.game.GameObj
    public void initNewObj() {
        this.objType = 5;
        this.animSet = 148;
        this.animState = 0;
        this.fpScale = cfpSize[this.subType];
        setAnimState(1);
        initExtents(false);
        setAIState(2);
        ImageSequence gfxLight = GameScreen.effects.getImageSequence(10);
        this.sprLight.startAnim(gfxLight, 10, true, false, false, 65536);
        this.sprLight.flipped = false;
        this.sprLight.fpRot = 0;
        this.sprLight.blendMode = 1;
        this.fpLightRot1 = GameLogic.randAngle();
        this.fpLightRot2 = GameLogic.randAngle();
        this.fpBackWibblePhase = GameLogic.randAngle();
        this.fpLightWibblePhase = GameLogic.randAngle();
        this.fpLightMovePhase1 = GameLogic.randAngle();
        this.fpLightMovePhase2 = GameLogic.randAngle();
        this.drawLayer = 8;
        this.fpCollectLockTime = spawnWithExtraLongDisplayTime ? 65536 : 32768;
    }

    @Override // com.fgol.game.GameObj
    protected void setAnimStateInternal(int newState) {
        if (newState == 1) {
            int id = 1;
            switch (this.subType) {
                case 0:
                    id = 1;
                    break;
                case 1:
                    id = 18;
                    break;
                case 2:
                    id = 19;
                    break;
                case 3:
                    id = 20;
                    break;
            }
            playAnim(id, true, false, false);
            return;
        }
        super.setAnimStateInternal(newState);
    }

    public static ObjCrystal spawn(int[] pos, int crystalType, boolean longerDisplayTime) {
        GameLogic gameLogic = game;
        if (GameLogic.player.losingLastLife) {
            return null;
        }
        GameObj obj = world.allocateGameObj(36);
        spawnWithExtraLongDisplayTime = longerDisplayTime;
        obj.initNewObj(pos, null, crystalType);
        spawnWithExtraLongDisplayTime = false;
        return (ObjCrystal) obj;
    }

    public static ObjCrystal spawnAtSafeRandomPos(int[] pos, int crystalType, int fpSpawnRadiusMin, int fpSpawnRadiusMax, boolean longerDisplayTime) {
        int fpSpawnRadius = GameLogic.randRange(fpSpawnRadiusMin, fpSpawnRadiusMax);
        int fpSpawnRot = GameLogic.randAngle();
        tempPos[0] = FixedPoint.sinLut(fpSpawnRot);
        tempPos[1] = FixedPoint.sinLut(4194304 + fpSpawnRot);
        tempPos[0] = pos[0] + ((int) ((((long) tempPos[0]) * ((long) fpSpawnRadius)) >> 16));
        tempPos[1] = pos[1] + ((int) ((((long) tempPos[1]) * ((long) fpSpawnRadius)) >> 16));
        CollRequest req = tempReq;
        req.set(65793, -1, -1);
        if (world.testRay(req, pos, tempPos)) {
            tempPos2[0] = pos[0] - req.fpHitPos[0];
            tempPos2[1] = pos[1] - req.fpHitPos[1];
            VecMath.norm2d(tempPos2, tempPos2);
            tempPos[0] = req.fpHitPos[0] + ((int) ((((long) tempPos2[0]) * ((long) 262144)) >> 16));
            tempPos[1] = req.fpHitPos[1] + ((int) ((((long) tempPos2[1]) * ((long) 262144)) >> 16));
        }
        return spawn(tempPos, crystalType, longerDisplayTime);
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
      int var2 = (int)((long)this.fpCollectScale * this.fpScale >> 16);
      this.animSprite.blendMode = 1;
      int var3 = (int)((long)var2 * this.fpBackScale >> 16);
      this.animSprite.fpScale = (int)((long)var3 * TiledLevel.fpCameraZoomScale >> 16);
      this.animSprite.tintColor = -14671840;
      this.animSprite.paint(var1, tempPos[0], tempPos[1]);
      this.animSprite.fpScale = (int)((long)var2 * (this.fpBackScale + 65536 >> 1) >> 16);
      this.animSprite.paint(var1, tempPos[0], tempPos[1]);
      this.animSprite.fpScale = (int)((long)var2 * TiledLevel.fpCameraZoomScale >> 16);
      this.animSprite.blendMode = 0;
      this.animSprite.tintColor = -1056964609;
      this.animSprite.paint(var1, tempPos[0], tempPos[1]);
      this.sprLight.fpScale = (int)(var2 * 65536L >> 16);
      this.sprLight.fpRot = 0;
      this.sprLight.tintColor = cTints[this.subType];
      this.sprLight.paint(var1, tempPos[0], tempPos[1]);
      tempPos[0] = this.fpPos[0] + this.fpLightOffset1[0];
      tempPos[1] = this.fpPos[1] + this.fpLightOffset1[1];
      TiledLevel.worldToScreenPos(tempPos, tempPos);
      var3 = (int)((long)var2 * this.fpLightScale1 >> 16);
      this.sprLight.fpScale = (int)((long)var3 * TiledLevel.fpCameraZoomScale >> 16);
      this.sprLight.fpRot = this.fpLightRot1;
      this.sprLight.paint(var1, tempPos[0], tempPos[1]);
      tempPos[0] = this.fpPos[0] + this.fpLightOffset2[0];
      tempPos[1] = this.fpPos[1] + this.fpLightOffset2[1];
      TiledLevel.worldToScreenPos(tempPos, tempPos);
      var2 = (int)((long)var2 * this.fpLightScale2 >> 16);
      this.sprLight.fpScale = (int)((long)var2 * TiledLevel.fpCameraZoomScale >> 16);
      this.sprLight.fpRot = this.fpLightRot2;
      this.sprLight.paint(var1, tempPos[0], tempPos[1]);
   }

    @Override // com.fgol.game.GameObj
    protected void updateMovement() {
        if (this.autoCollecting) {
            GameLogic gameLogic = game;
            if (!GameLogic.player.canCollectThings()) {
                this.autoCollecting = false;
                return;
            }
            int dt = GameApp.fp_deltatime;
            this.fpAutoCollectLerp += (int) ((((long) 131072) * ((long) dt)) >> 16);
            this.fpAutoCollectLerp = this.fpAutoCollectLerp < 65536 ? this.fpAutoCollectLerp : 65536;
            if (this.fpAutoCollectLerp == 65536) {
                int[] iArr = this.fpPos;
                GameLogic gameLogic2 = game;
                iArr[0] = GameLogic.player.fpPos[0];
                int[] iArr2 = this.fpPos;
                GameLogic gameLogic3 = game;
                iArr2[1] = GameLogic.player.fpPos[1];
            } else {
                GameLogic gameLogic4 = game;
                int[] playerPos = GameLogic.player.fpPos;
                this.fpPos[0] = FixedPoint.linearInterpolate(this.fpAutoCollectLerp, this.fpAutoCollectPos[0], playerPos[0]);
                this.fpPos[1] = FixedPoint.linearInterpolate(this.fpAutoCollectLerp, this.fpAutoCollectPos[1], playerPos[1]);
            }
            refreshCollision();
        }
    }

    /* JADX WARN: Code duplicated, block: B:37:0x033d  */
    @Override // com.fgol.game.GameObj
    protected void aiUpdateStateIdle() {
        boolean close;
        int dt = GameApp.fp_deltatime;
        this.fpLightRot1 = (this.fpLightRot1 + ((int) ((4194304 * ((long) dt)) >> 16))) & 16777215;
        this.fpLightRot2 = (this.fpLightRot2 + ((int) (((-2424832) * ((long) dt)) >> 16))) & 16777215;
        this.fpBackWibblePhase = (this.fpBackWibblePhase + ((int) ((11337728 * ((long) dt)) >> 16))) & 16777215;
        this.fpLightWibblePhase = (this.fpLightWibblePhase + ((int) ((9109504 * ((long) dt)) >> 16))) & 16777215;
        this.fpLightMovePhase1 = (this.fpLightMovePhase1 + ((int) (((-3997696) * ((long) dt)) >> 16))) & 16777215;
        this.fpLightMovePhase2 = (this.fpLightMovePhase2 + ((int) ((2162688 * ((long) dt)) >> 16))) & 16777215;
        this.fpBackScale = (FixedPoint.sinLut(this.fpBackWibblePhase) + 65536) >> 1;
        this.fpBackScale = 81920 + (this.fpBackScale >> 1);
        this.fpLightScale1 = (FixedPoint.sinLut(this.fpLightWibblePhase) + 65536) >> 1;
        this.fpLightScale1 = (65536 + this.fpLightScale1) << 1;
        this.fpLightScale1 = (int) ((((long) this.fpLightScale1) * 65536) >> 16);
        this.fpLightScale2 = (FixedPoint.sinLut((this.fpLightWibblePhase + 8388608) & 16777215) + 65536) >> 1;
        this.fpLightScale2 = (65536 + this.fpLightScale2) << 1;
        this.fpLightScale2 = (int) ((((long) this.fpLightScale2) * 65536) >> 16);
        this.fpLightOffset1[0] = FixedPoint.sinLut(this.fpLightMovePhase1);
        this.fpLightOffset1[1] = FixedPoint.sinLut(this.fpLightMovePhase1 + 4194304);
        this.fpLightOffset2[0] = FixedPoint.sinLut(this.fpLightMovePhase2);
        this.fpLightOffset2[1] = FixedPoint.sinLut(this.fpLightMovePhase2 + 4194304);
        int r1 = (int) ((((long) cfpLight1MoveRadius) * ((long) this.fpScale)) >> 16);
        int r2 = (int) ((((long) cfpLight2MoveRadius) * ((long) this.fpScale)) >> 16);
        this.fpLightOffset1[0] = (int) ((((long) this.fpLightOffset1[0]) * ((long) r1)) >> 16);
        this.fpLightOffset1[1] = (int) ((((long) this.fpLightOffset1[1]) * ((long) r1)) >> 16);
        this.fpLightOffset2[0] = (int) ((((long) this.fpLightOffset2[0]) * ((long) r2)) >> 16);
        this.fpLightOffset2[1] = (int) ((((long) this.fpLightOffset2[1]) * ((long) r2)) >> 16);
        if (!this.autoCollecting) {
            int i = this.fpPos[0];
            GameLogic gameLogic = game;
            int dx = i - GameLogic.player.fpPos[0];
            int i2 = this.fpPos[1];
            GameLogic gameLogic2 = game;
            int dy = i2 - GameLogic.player.fpPos[1];
            int rad = shipStats.fpMagnetRange;
            if ((dx < 0 ? -dx : dx) >= rad) {
                close = false;
            } else {
                if ((dy < 0 ? -dy : dy) < rad) {
                    close = true;
                } else {
                    close = false;
                }
            }
            if (close) {
                GameLogic gameLogic3 = game;
                if (GameLogic.player.canCollectThings()) {
                    int d2 = ((int) ((((long) dx) * ((long) dx)) >> 16)) + ((int) ((((long) dy) * ((long) dy)) >> 16));
                    int rad2 = (int) ((((long) rad) * ((long) rad)) >> 16);
                    if (d2 < rad2) {
                        this.autoCollecting = true;
                        this.fpAutoCollectPos[0] = this.fpPos[0];
                        this.fpAutoCollectPos[1] = this.fpPos[1];
                        this.fpAutoCollectLerp = 0;
                    }
                }
            }
        }
        if (this.collected) {
            this.fpCollectParticleTimer -= dt;
            if (this.fpCollectParticleTimer <= 0) {
                int fpParticleScale = (int) ((((long) this.fpCollectScale) * ((long) this.fpScale)) >> 16);
                if (this.subType == 3) {
                    this.fpCollectScale += this.fpCollectScale >> 1;
                }
                GameScreen.effects.create(cCollectFX[this.subType], GameApp.crapDevice ? 1 : 2, this.fpPos, fpParticleScale);
                TiledLevel.worldToScreenPosFP(tempPos, this.fpPos);
                int hudX = (BaseScreen.displayWidth * 3) >> 2;
                int hudY = BaseScreen.getScaledY(16);
                tempPos2[0] = hudX << 16;
                tempPos2[1] = hudY << 16;
                tempPos[0] = FixedPoint.linearInterpolate(this.fpCollectWibble, tempPos[0], tempPos2[0]);
                tempPos[1] = FixedPoint.linearInterpolate(this.fpCollectWibble, tempPos[1], tempPos2[1]);
                GameScreen.effects.create(32, 1, tempPos, fpParticleScale, 2, true);
                this.fpCollectParticleTimer = 3276;
            }
            this.fpCollectWibble += (int) ((((long) cfpCollectWibbleSpeed) * ((long) dt)) >> 16);
            this.fpCollectScale = 65536 - this.fpCollectWibble;
            if (this.fpCollectWibble > 65536) {
                this.fpCollectWibble = 65536;
                awardToPlayer();
                requestDelete();
                return;
            }
            return;
        }
        if (this.fpAIStateTime < 16384) {
            this.fpCollectScale = (int) ((((long) this.fpAIStateTime) << 16) / 16384);
        } else if (this.fpAIStateTime < this.fpCollectLockTime) {
            this.fpCollectScale = 65536;
        }
        GameLogic gameLogic4 = game;
        if (spriteExtentsTestObj(GameLogic.player)) {
            GameLogic gameLogic5 = game;
            if (GameLogic.player.canCollectThings() && this.fpAIStateTime > this.fpCollectLockTime) {
                this.collected = true;
                if (!this.autoCollecting) {
                    this.autoCollecting = true;
                    this.fpAutoCollectPos[0] = this.fpPos[0];
                    this.fpAutoCollectPos[1] = this.fpPos[1];
                    this.fpAutoCollectLerp = 0;
                }
                SoundBank.sfxPlay(184, false, 100, 0);
                GameLogic gameLogic6 = game;
                GameLogic.player.makeShipGlow();
            }
        }
    }

    private void awardToPlayer() {
        game.playerCrystals += cNumAwarded[this.subType];
        int[] iArr = game.playerCrystalCount;
        int i = this.subType;
        iArr[i] = iArr[i] + 1;
    }

    /* MERGED from vineflower: bytecode fingerprint matches (tools/merge_methods.py) */
   @Override
   public void saveState(DataOutputStream var1) throws IOException {
      byte var3 = 1;
      super.saveState(var1);
      byte var2;
      if (this.autoCollecting) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      if (this.collected) {
         var2 = var3;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      var1.writeInt(this.fpCollectWibble);
      var1.writeInt(this.fpAutoCollectSpeed);
      GameApp.outputStreamWriteIntArray(var1, this.fpAutoCollectPos);
      var1.writeInt(this.fpAutoCollectLerp);
      var1.writeInt(this.fpCollectLockTime);
      var1.writeInt(this.fpCollectScale);
      this.sprLight.saveState(var1);
      var1.writeInt(this.fpLightRot1);
      var1.writeInt(this.fpLightRot2);
      var1.writeInt(this.fpBackWibblePhase);
      var1.writeInt(this.fpLightWibblePhase);
      var1.writeInt(this.fpBackScale);
      var1.writeInt(this.fpLightScale1);
      var1.writeInt(this.fpLightScale2);
      var1.writeInt(this.fpLightMovePhase1);
      var1.writeInt(this.fpLightMovePhase2);
      GameApp.outputStreamWriteIntArray(var1, this.fpLightOffset1);
      GameApp.outputStreamWriteIntArray(var1, this.fpLightOffset2);
      var1.writeInt(this.fpCollectParticleTimer);
   }

    @Override // com.fgol.game.GameObj
    public void loadState(DataInputStream inputStream) throws IOException {
        super.loadState(inputStream);
        this.autoCollecting = inputStream.readInt() != 0;
        this.collected = inputStream.readInt() != 0;
        this.fpCollectWibble = inputStream.readInt();
        this.fpAutoCollectSpeed = inputStream.readInt();
        GameApp.inputStreamReadIntArray(inputStream, this.fpAutoCollectPos);
        this.fpAutoCollectLerp = inputStream.readInt();
        this.fpCollectLockTime = inputStream.readInt();
        this.fpCollectScale = inputStream.readInt();
        this.sprLight.loadState(inputStream, GameScreen.effects.getGfxTable());
        this.fpLightRot1 = inputStream.readInt();
        this.fpLightRot2 = inputStream.readInt();
        this.fpBackWibblePhase = inputStream.readInt();
        this.fpLightWibblePhase = inputStream.readInt();
        this.fpBackScale = inputStream.readInt();
        this.fpLightScale1 = inputStream.readInt();
        this.fpLightScale2 = inputStream.readInt();
        this.fpLightMovePhase1 = inputStream.readInt();
        this.fpLightMovePhase2 = inputStream.readInt();
        GameApp.inputStreamReadIntArray(inputStream, this.fpLightOffset1);
        GameApp.inputStreamReadIntArray(inputStream, this.fpLightOffset2);
        this.fpCollectParticleTimer = inputStream.readInt();
    }
}
