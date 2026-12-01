package com.fgol.game;

import com.fgol.lib.sys.FixedPoint;
import com.fgol.platform.graphics.fgolGraphics;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class ObjEnergyBall extends GameObj {
    public static final int cfpAutoCollectLerpSpeed = 131072;
    public static final int cfpHealthBig = 2621440;
    public static final int cfpHealthSmall = 655360;
    public static final int cfpHealthTiny = 327680;
    public static final int cfpScaleBig = 163840;
    public static final int cfpScaleSmall = 65536;
    public static final int cfpScaleTiny = 32768;
    private static int fpTempHealthInc;
    public boolean autoCollecting;
    public boolean collected;
    public int fpAutoCollectLerp;
    public int[] fpAutoCollectPos = new int[2];
    public int fpAutoCollectSpeed;
    public int fpCollectWibble;
    public int fpHealthInc;
    public int fpRot1;
    public int fpRot2;
    public int fpWibblePhase;
    public static final int cfpWibbleSpeed = FixedPoint.stringToFP("1.5");
    public static final int cfpCollectWibbleSpeed = FixedPoint.stringToFP("3.0");
    public static final int cfpRotSpeed1 = FixedPoint.stringToFP("32");
    public static final int cfpRotSpeed2 = FixedPoint.stringToFP("-21");
    public static final int cfpAutoCollectRadius = FixedPoint.stringToFP("32.0");
    public static final int cfpAutoCollectRadius2 = (int) ((((long) cfpAutoCollectRadius) * ((long) cfpAutoCollectRadius)) >> 16);

    @Override // com.fgol.game.GameObj
    public void reset() {
        super.reset();
        this.fpWibblePhase = 0;
        this.autoCollecting = false;
        this.collected = false;
        this.fpCollectWibble = 0;
        this.fpAutoCollectSpeed = 0;
    }

    @Override // com.fgol.game.GameObj
    public void initNewObj() {
        this.objType = 5;
        this.animSet = 28;
        this.animState = 0;
        this.fpHealthInc = fpTempHealthInc;
        if (this.fpHealthInc >= 2621440) {
            this.fpScale = 163840;
        } else if (this.fpHealthInc <= 327680) {
            this.fpScale = 32768;
        } else if (this.fpHealthInc <= 655360) {
            this.fpScale = 65536;
        } else {
            int l = (int) ((((long) (this.fpHealthInc - 655360)) << 16) / 1966080);
            this.fpScale = FixedPoint.linearInterpolate(l, 65536, 163840);
        }
        setAnimState(1);
        initExtents(false);
        setAIState(2);
        this.fpRot1 = GameLogic.randAngle();
        this.fpRot2 = GameLogic.randAngle();
    }

    public static ObjEnergyBall spawn(int[] pos, int _fpHealthInc) {
        GameObj obj = world.allocateGameObj(6);
        fpTempHealthInc = _fpHealthInc;
        obj.initNewObj(pos, null, 0);
        return (ObjEnergyBall) obj;
    }

    /* MERGED from vineflower: bytecode fingerprint matches (tools/merge_methods.py) */
   @Override
   public void paint(fgolGraphics var1) {
      TiledLevel.worldToScreenPos(tempPos, this.fpPos);
      AnimSprite var7 = this.animSprite;
      boolean var6;
      if (!this.facingRight) {
         var6 = true;
      } else {
         var6 = false;
      }

      var7.flipped = var6;
      this.animSprite.blendMode = 1;
      int var5 = (int)((long)this.fpScale * TiledLevel.fpCameraZoomScale >> 16);
      int var3 = 65536 - this.fpWibblePhase;
      int var2 = var3;
      if (this.fpCollectWibble > 0) {
         var2 = (int)((long)var3 * (65536 - this.fpCollectWibble) >> 16);
      }

      var3 = (65536 - var2) * 255 >> 16;
      this.animSprite.fpRot = this.fpRot1;
      this.animSprite.fpScale = (int)((long)var5 * var2 >> 16);
      this.animSprite.tintColor = 0xFF000000 | var3 | var3 << 8 | var3 << 16;
      this.animSprite.paint(var1, tempPos[0], tempPos[1]);
      this.animSprite.fpRot = this.fpRot2;
      var3 = 32768 + (65536 - this.fpWibblePhase) & 65535;
      var2 = var3;
      if (this.fpCollectWibble > 0) {
         var2 = (int)((long)var3 * (65536 - this.fpCollectWibble) >> 16);
      }

      int var4 = (65536 - var2) * 255 >> 16;
      var3 = var4;
      if (this.fpCollectWibble > 0) {
         var3 = (int)((long)var4 * (65536 - this.fpCollectWibble) >> 16);
      }

      this.animSprite.fpScale = (int)((long)var5 * var2 >> 16);
      this.animSprite.tintColor = 0xFF000000 | var3 | var3 << 8 | var3 << 16;
      this.animSprite.paint(var1, tempPos[0], tempPos[1]);
   }

    @Override // com.fgol.game.GameObj
    protected void updateMovement() {
        if (this.autoCollecting) {
            int dt = GameApp.fp_deltatime;
            this.fpAutoCollectLerp += (int) ((((long) 131072) * ((long) dt)) >> 16);
            this.fpAutoCollectLerp = this.fpAutoCollectLerp < 65536 ? this.fpAutoCollectLerp : 65536;
            if (this.fpAutoCollectLerp == 65536) {
                int[] iArr = this.fpPos;
                GameLogic gameLogic = game;
                iArr[0] = GameLogic.player.fpPos[0];
                int[] iArr2 = this.fpPos;
                GameLogic gameLogic2 = game;
                iArr2[1] = GameLogic.player.fpPos[1];
            } else {
                GameLogic gameLogic3 = game;
                int[] playerPos = GameLogic.player.fpPos;
                this.fpPos[0] = FixedPoint.linearInterpolate(this.fpAutoCollectLerp, this.fpAutoCollectPos[0], playerPos[0]);
                this.fpPos[1] = FixedPoint.linearInterpolate(this.fpAutoCollectLerp, this.fpAutoCollectPos[1], playerPos[1]);
            }
            refreshCollision();
        }
    }

    /* JADX WARN: Code duplicated, block: B:37:0x00e1  */
    /* JADX WARN: Code duplicated, block: B:40:0x00e7  */
    @Override // com.fgol.game.GameObj
    protected void aiUpdateStateIdle() {
        boolean close;
        int dt = GameApp.fp_deltatime;
        this.fpWibblePhase += (int) ((((long) cfpWibbleSpeed) * ((long) dt)) >> 16);
        this.fpWibblePhase &= 65535;
        this.fpRot1 += (int) ((((long) cfpRotSpeed1) * ((long) dt)) >> 16);
        this.fpRot2 += (int) ((((long) cfpRotSpeed2) * ((long) dt)) >> 16);
        this.fpRot1 &= 16777215;
        this.fpRot2 &= 16777215;
        if (!this.autoCollecting) {
            int i = this.fpPos[0];
            GameLogic gameLogic = game;
            int dx = i - GameLogic.player.fpPos[0];
            int i2 = this.fpPos[1];
            GameLogic gameLogic2 = game;
            int dy = i2 - GameLogic.player.fpPos[1];
            if ((dx < 0 ? -dx : dx) >= cfpAutoCollectRadius) {
                close = false;
            } else {
                if ((dy < 0 ? -dy : dy) < cfpAutoCollectRadius) {
                    close = true;
                } else {
                    close = false;
                }
            }
            if (!close) {
                int i3 = this.fpPos[0];
                GameLogic gameLogic3 = game;
                dx = i3 - GameLogic.player.fpPosClaw[0];
                int i4 = this.fpPos[1];
                GameLogic gameLogic4 = game;
                dy = i4 - GameLogic.player.fpPosClaw[1];
                if ((dx < 0 ? -dx : dx) >= cfpAutoCollectRadius) {
                    close = false;
                } else {
                    if ((dy < 0 ? -dy : dy) < cfpAutoCollectRadius) {
                        close = true;
                    } else {
                        close = false;
                    }
                }
            }
            if (close) {
                int d2 = ((int) ((((long) dx) * ((long) dx)) >> 16)) + ((int) ((((long) dy) * ((long) dy)) >> 16));
                if (d2 < cfpAutoCollectRadius2) {
                    this.autoCollecting = true;
                    this.fpAutoCollectPos[0] = this.fpPos[0];
                    this.fpAutoCollectPos[1] = this.fpPos[1];
                    this.fpAutoCollectLerp = 0;
                }
            }
        }
        if (this.collected) {
            this.fpCollectWibble += (int) ((((long) cfpCollectWibbleSpeed) * ((long) dt)) >> 16);
            if (this.fpCollectWibble > 65536) {
                this.fpCollectWibble = 65536;
                requestDelete();
                return;
            }
            return;
        }
        GameLogic gameLogic5 = game;
        if (spriteExtentsTestObj(GameLogic.player)) {
            GameLogic gameLogic6 = game;
            GameLogic.player.awardHealth(this.fpHealthInc, true);
            this.collected = true;
            GameSoundManager.energyBallCollected();
        }
    }

    /* MERGED from vineflower: bytecode fingerprint matches (tools/merge_methods.py) */
   @Override
   public void saveState(DataOutputStream var1) throws IOException {
      byte var3 = 1;
      super.saveState(var1);
      var1.writeInt(this.fpHealthInc);
      var1.writeInt(this.fpWibblePhase);
      var1.writeInt(this.fpRot1);
      var1.writeInt(this.fpRot2);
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
   }

    @Override // com.fgol.game.GameObj
    public void loadState(DataInputStream inputStream) throws IOException {
        super.loadState(inputStream);
        this.fpHealthInc = inputStream.readInt();
        this.fpWibblePhase = inputStream.readInt();
        this.fpRot1 = inputStream.readInt();
        this.fpRot2 = inputStream.readInt();
        this.autoCollecting = inputStream.readInt() != 0;
        this.collected = inputStream.readInt() != 0;
        this.fpCollectWibble = inputStream.readInt();
        this.fpAutoCollectSpeed = inputStream.readInt();
        GameApp.inputStreamReadIntArray(inputStream, this.fpAutoCollectPos);
        this.fpAutoCollectLerp = inputStream.readInt();
    }
}
