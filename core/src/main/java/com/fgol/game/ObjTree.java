package com.fgol.game;

import com.fgol.lib.sys.FixedPoint;
import com.fgol.platform.graphics.fgolGraphics;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class ObjTree extends GameObj {
    public static final int cTreeMax = 8;
    public static final int cTreeMin = 4;
    public static final int cfpGroundHeightTestInc = 1048576;
    public static final int eNumTypes = 3;
    public static final int eParamAnimSet = 0;
    public static final int eParamScaleMax = 2;
    public static final int eParamScaleMin = 1;
    public static final int eTypeTreeDead = 2;
    public static final int eTypeTreeLargeA = 0;
    public static final int eTypeTreeLargeB = 1;
    public boolean initializing;
    public int numTrees;
    public static final int cfpSpawnRange = FixedPoint.stringToFP("16");
    public static final int cfpOffsetY = FixedPoint.stringToFP("0.5");
    public static final int[][] data = {new int[]{21, 32768, 98304}, new int[]{22, 32768, 98304}, new int[]{57, 49152, 98304}};
    public int[] fpTreeX = new int[8];
    public int[] fpTreeY = new int[8];
    public int[] fpTreeScale = new int[8];

    public ObjTree() {
        this.collBody = new CollBody();
    }

    @Override // com.fgol.game.GameObj
    public void reset() {
        super.reset();
    }

    @Override // com.fgol.game.GameObj
    public void initNewObj() {
        this.objType = 7;
        this.initializing = true;
        int[] table = data[this.subType];
        this.animSet = table[0];
        int fpScaleMin = table[1];
        int fpScaleMax = table[2];
        this.fpScale = fpScaleMin == fpScaleMax ? fpScaleMin : GameLogic.randRange(fpScaleMin, fpScaleMax);
        this.animState = 0;
        this.collideType = 0;
        this.collBody.initInstance(getCollData(), this);
        setAnimState(1);
        initExtents(false);
        snapToGround(true, true, false);
        updateExtents();
        refreshCollision();
        if (this.subType == 2) {
            this.drawLayer = 0;
        } else {
            this.drawLayer = 8;
        }
        this.animSprite.pause(true);
        this.numTrees = GameLogic.randRange(4, 8);
        if (GameApp.crapDevice) {
            this.numTrees >>= 1;
            this.numTrees = this.numTrees < 1 ? this.numTrees : 1;
        }
        if (this.subType == 2) {
            this.numTrees = 1;
        }
        int fpSpawnRange = GameApp.crapDevice ? cfpSpawnRange >> 1 : cfpSpawnRange;
        for (int i = 0; i < this.numTrees; i++) {
            int x = this.fpPos[0] + GameLogic.randRange((-fpSpawnRange) >> 1, fpSpawnRange >> 1);
            int scale = GameLogic.randRange(fpScaleMin, fpScaleMax);
            int fpHeight = this.animSprite.gfx.getClipRectHeight(0);
            int fpHeight2 = (int) ((((long) (fpHeight * TiledLevel.cfpMetresPerScreenPixelY)) * ((long) scale)) >> 16);
            this.fpTreeX[i] = x;
            this.fpTreeScale[i] = scale;
            tempPos[0] = x;
            tempPos[1] = this.fpPos[1] - 1048576;
            int h = world.getGroundHeight(tempPos, 257, -1, this.uid);
            this.fpTreeY[i] = (cfpOffsetY + h) - (fpHeight2 >> 1);
        }
        this.initializing = false;
        updateExtents();
    }

    @Override // com.fgol.game.GameObj
    protected void updateMovement() {
    }

    /* MERGED from vineflower: bytecode fingerprint matches (tools/merge_methods.py) */
   @Override
   public void paint(fgolGraphics var1) {
      AnimSprite var5 = this.animSprite;
      boolean var4;
      if (!this.facingRight) {
         var4 = true;
      } else {
         var4 = false;
      }

      var5.flipped = var4;
      this.animSprite.fpRot = 0;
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

      for (int var6 = 0; var6 < this.numTrees; var6++) {
         tempPos[0] = this.fpTreeX[var6];
         tempPos[1] = this.fpTreeY[var6];
         TiledLevel.worldToScreenPos(tempPos, tempPos);
         this.animSprite.fpScale = (int)((long)this.fpTreeScale[var6] * TiledLevel.fpCameraZoomScale >> 16);
         this.animSprite.paint(var1, tempPos[0], tempPos[1]);
      }

      this.checkAndPaintKillCursor(var1);
   }

    @Override // com.fgol.game.GameObj
    public void getSpriteExtents(int[] out) {
        super.getSpriteExtents(out);
        if (!this.initializing) {
            for (int i = 0; i < this.numTrees; i++) {
                tempPos[0] = this.fpTreeX[i];
                tempPos[1] = this.fpTreeY[i];
                addSpriteExtents(out, this.animSprite, tempPos, 0, this.fpTreeScale[i]);
            }
        }
    }

    @Override // com.fgol.game.GameObj
    public void saveState(DataOutputStream outputStream) throws IOException {
        super.saveState(outputStream);
        GameApp.outputStreamWriteIntArray(outputStream, this.fpTreeX);
        GameApp.outputStreamWriteIntArray(outputStream, this.fpTreeY);
        GameApp.outputStreamWriteIntArray(outputStream, this.fpTreeScale);
        outputStream.writeInt(this.numTrees);
    }

    @Override // com.fgol.game.GameObj
    public void loadState(DataInputStream inputStream) throws IOException {
        super.loadState(inputStream);
        GameApp.inputStreamReadIntArray(inputStream, this.fpTreeX);
        GameApp.inputStreamReadIntArray(inputStream, this.fpTreeY);
        GameApp.inputStreamReadIntArray(inputStream, this.fpTreeScale);
        this.numTrees = inputStream.readInt();
        this.collBody.initInstance(getCollData(), this);
    }
}
