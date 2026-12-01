package com.fgol.game;

import com.fgol.lib.sys.FixedPoint;
import com.fgol.platform.graphics.fgolGraphics;
import com.fgol.platform.system.SoundBank;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class ObjPowerUp extends GameObj {
    public static final int cfpArmourPowerup = 1638400;
    public static final int cfpAutoCollectLerpSpeed = 131072;
    public static final int cfpScaleBig = 131072;
    public static final int cfpScaleSmall = 49152;
    public static final int eTypeArmor = 6;
    public static final int eTypeExtraLife = 3;
    public static final int eTypeHealth = 4;
    public static final int eTypePoints = 1;
    public static final int eTypeShield = 0;
    public static final int eTypeSuperClaw = 5;
    public static final int eTypeUltimate = 2;
    public static int numHealthActive = 0;
    public static final String strPowerUpArmor = "ARMOUR UPGRADE!";
    public static final String strPowerUpExtraLife = "EXTRA LIFE!";
    public static final String strPowerUpShield = "SHIELD POWER!";
    public static final String strPowerUpSuperClaw = "GOT THE POWER CLAW!";
    public static final String strPowerUpUltimate = "ULTIMATE POWER!";
    public boolean autoCollecting;
    public boolean collected;
    public int fpAutoCollectLerp;
    public int fpAutoCollectSpeed;
    public int fpCollectWibble;
    public int fpHealthForCollecting;
    public int fpHealthInc;
    public int fpPowerUpTime;
    public int fpWibblePhase;
    public boolean normalDraw;
    public int numPointsForCollecting;
    public static final int cfpWibbleSpeed = FixedPoint.stringToFP("0.75");
    public static final int cfpCollectWibbleSpeed = FixedPoint.stringToFP("1.5");
    public static final int cfpRotSpeed1 = FixedPoint.stringToFP("32");
    public static final int cfpRotSpeed2 = FixedPoint.stringToFP("-21");
    public static final int cfpDefaultHealthAmount = FixedPoint.stringToFP("100");
    private static int tempParam = 0;
    private int[] tempExtents = new int[4];
    public int[] fpAutoCollectPos = new int[2];

    @Override // com.fgol.game.GameObj
    public void reset() {
        super.reset();
        this.fpWibblePhase = 0;
        this.autoCollecting = false;
        this.collected = false;
        this.fpCollectWibble = 0;
        this.fpAutoCollectSpeed = 0;
        this.normalDraw = false;
    }

    public static void initLevel() {
        numHealthActive = 0;
    }

    @Override // com.fgol.game.GameObj
    public void initNewObj() {
        this.objType = 5;
        this.animSet = 76;
        this.animState = 0;
        setAnimState(1);
        initExtents(false);
        setAIState(2);
        this.animSprite.setFrame(this.subType);
        this.animSprite.pause(true);
        this.numPointsForCollecting = 0;
        this.fpPowerUpTime = 0;
        this.fpHealthForCollecting = 0;
        this.normalDraw = false;
        if (this.subType == 1) {
            if (tempParam == 0) {
                this.numPointsForCollecting = getRandomPointsValue(1000, 5000);
                return;
            } else {
                this.numPointsForCollecting = tempParam;
                return;
            }
        }
        if (this.subType == 4) {
            this.fpHealthForCollecting = tempParam > 0 ? tempParam : cfpDefaultHealthAmount;
            this.normalDraw = true;
            if (this.fpHealthForCollecting >= 9830400) {
                this.fpScale = 65536;
            } else if (this.fpHealthForCollecting >= 4915200) {
                this.fpScale = 49152;
            } else {
                this.fpScale = 32768;
            }
            numHealthActive++;
            return;
        }
        if (this.subType == 2 || this.subType == 0) {
            if (tempParam == 0) {
                if (this.subType == 0) {
                    this.fpPowerUpTime = shipStats.fpShieldTime;
                    return;
                } else {
                    this.fpPowerUpTime = 524288;
                    return;
                }
            }
            this.fpPowerUpTime = tempParam;
            return;
        }
        if (this.subType == 5 || this.subType == 6) {
            this.normalDraw = true;
        }
    }

    public static ObjPowerUp spawn(int[] pos, int powerUpType, int param) {
        GameLogic gameLogic = game;
        if (GameLogic.player.losingLastLife) {
            return null;
        }
        GameObj obj = world.allocateGameObj(24);
        tempParam = param;
        obj.initNewObj(pos, null, powerUpType);
        tempParam = 0;
        return (ObjPowerUp) obj;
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
      int var2 = this.fpWibblePhase;
      int var3 = 65536 - this.fpCollectWibble;
      this.animSprite.fpRot = this.fpRot;
      this.animSprite.fpScale = (int)((long)var5 * (32768 + var2) >> 16);
      int var4 = (65536 - this.fpWibblePhase) * 255 >> 16;
      var2 = var4;
      if (var3 < 65536) {
         var2 = (int)((long)var4 * var3 >> 16);
      }

      if (this.normalDraw) {
         this.animSprite.tintColor = 0xFF000000 | var2 << 16 | var2 >> 4 << 8 | var2 >> 4;
      } else {
         this.animSprite.tintColor = 0xFF000000 | var2 << 16 | var2 << 8 | var2;
      }

      this.animSprite.paint(var1, tempPos[0], tempPos[1]);
      var4 = this.fpWibblePhase + 32768 & 65535;
      if (this.normalDraw) {
         var2 = 65536 + (var4 * 3 >> 2);
      } else {
         var2 = 65536 + var4;
      }

      this.animSprite.fpScale = (int)((long)var5 * var2 >> 16);
      var4 = (65536 - var4) * 255 >> 16;
      var2 = var4;
      if (var3 < 65536) {
         var2 = (int)((long)var4 * var3 >> 16);
      }

      this.animSprite.tintColor = 0xFF000000 | var2 << 16 | var2 << 8 | var2;
      this.animSprite.paint(var1, tempPos[0], tempPos[1]);
      var2 = FixedPoint.sinLut(this.fpWibblePhase << 8);
      this.animSprite.fpScale = (int)((long)var5 * (65536 + (var2 >> 4)) >> 16);
      if (var3 < 65536) {
         var2 = var3;
      } else {
         var2 = 65536;
      }

      var2 = var2 * 255 >> 16;
      if (this.normalDraw) {
         this.animSprite.blendMode = 0;
         this.animSprite.tintColor = var2 << 24 | 16777215;
      } else {
         this.animSprite.tintColor = 0xFF000000 | var2 << 16 | var2 << 8 | var2;
      }

      this.animSprite.paint(var1, tempPos[0], tempPos[1]);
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

    /* JADX WARN: Code duplicated, block: B:26:0x00ae  */
    @Override // com.fgol.game.GameObj
    protected void aiUpdateStateIdle() {
        boolean close;
        int dt = GameApp.fp_deltatime;
        this.fpWibblePhase += (int) ((((long) cfpWibbleSpeed) * ((long) dt)) >> 16);
        this.fpWibblePhase &= 65535;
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
            this.fpCollectWibble += (int) ((((long) cfpCollectWibbleSpeed) * ((long) dt)) >> 16);
            if (this.fpCollectWibble > 65536) {
                this.fpCollectWibble = 65536;
                requestDelete();
            }
            return;
        }
        GameLogic.player.getClawExtentsRect(this.tempExtents);
        GameLogic gameLogic4 = game;
        if (spriteExtentsTestObj(GameLogic.player) || spriteExtentsTestRect(this.tempExtents)) {
            GameLogic gameLogic5 = game;
            if (GameLogic.player.canCollectThings()) {
                this.collected = true;
                switch (this.subType) {
                    case 0:
                        GameApp.gameScreen.addWorldTextMessageAtWorldPos("SHIELD POWER!", -15663344, this.fpPos);
                        GameLogic gameLogic6 = game;
                        GameLogic.player.awardShieldPowerUp(this.fpPowerUpTime, false);
                        SoundBank.sfxPlay(41, false, 100, 0);
                        break;
                    case 1:
                        GameLogic gameLogic7 = game;
                        GameLogic.player.awardPointsAndSpawnEnergyBall(this.numPointsForCollecting, 0, this.fpPos, false, false, true);
                        SoundBank.sfxPlay(41, false, 100, 0);
                        break;
                    case 2:
                        GameApp.gameScreen.addWorldTextMessageAtWorldPos("ULTIMATE POWER!", -61424, this.fpPos);
                        GameLogic gameLogic8 = game;
                        GameLogic.player.awardShieldPowerUp(this.fpPowerUpTime, true);
                        SoundBank.sfxPlay(41, false, 100, 0);
                        break;
                    case 3:
                        GameApp.gameScreen.addWorldTextMessageAtWorldPos("EXTRA LIFE!", -61424, this.fpPos);
                        game.numLives++;
                        GameApp.gameScreen.refreshLifeCounter();
                        SoundBank.sfxPlay(41, false, 100, 0);
                        break;
                    case 4:
                        GameLogic gameLogic9 = game;
                        GameLogic.player.awardHealth(this.fpHealthForCollecting, true);
                        GameSoundManager.energyBallCollected();
                        break;
                    case 6:
                        GameApp.gameScreen.addWorldTextMessageFixed("ARMOUR UPGRADE!", -1, false);
                        SoundBank.sfxPlay(41, false, 100, 0);
                        GameLogic gameLogic10 = game;
                        GameLogic.player.awardArmour(1638400);
                        break;
                }
            }
        }
    }

    @Override // com.fgol.game.GameObj
    public void requestDelete() {
        if (this.subType == 4) {
            numHealthActive--;
        }
        super.requestDelete();
    }

    public static int getRandomPointsValue(int pmin, int pmax) {
        int v;
        int pmin2 = pmin / 100;
        int dif = (pmax / 100) - pmin2;
        int r = GameLogic.randRange(0, 100);
        if (r < 25) {
            v = GameLogic.randRange(0, dif >> 2);
        } else if (r < 50) {
            v = GameLogic.randRange(0, dif >> 1);
        } else if (r < 75) {
            v = GameLogic.randRange(0, (dif * 3) >> 2);
        } else {
            v = GameLogic.randRange(0, dif);
        }
        return (v + pmin2) * 100;
    }

    /* MERGED from vineflower: bytecode fingerprint matches (tools/merge_methods.py) */
   @Override
   public void saveState(DataOutputStream var1) throws IOException {
      byte var3 = 1;
      super.saveState(var1);
      var1.writeInt(this.fpHealthInc);
      var1.writeInt(this.fpWibblePhase);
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
      var1.writeInt(this.numPointsForCollecting);
      var1.writeInt(this.fpPowerUpTime);
      var1.writeInt(this.fpHealthForCollecting);
   }

    @Override // com.fgol.game.GameObj
    public void loadState(DataInputStream inputStream) throws IOException {
        super.loadState(inputStream);
        this.fpHealthInc = inputStream.readInt();
        this.fpWibblePhase = inputStream.readInt();
        this.autoCollecting = inputStream.readInt() != 0;
        this.collected = inputStream.readInt() != 0;
        this.fpCollectWibble = inputStream.readInt();
        this.fpAutoCollectSpeed = inputStream.readInt();
        GameApp.inputStreamReadIntArray(inputStream, this.fpAutoCollectPos);
        this.fpAutoCollectLerp = inputStream.readInt();
        this.numPointsForCollecting = inputStream.readInt();
        this.fpPowerUpTime = inputStream.readInt();
        this.fpHealthForCollecting = inputStream.readInt();
        if (this.subType == 4) {
            numHealthActive++;
        }
    }
}
