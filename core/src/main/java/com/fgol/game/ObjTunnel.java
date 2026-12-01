package com.fgol.game;

import com.fgol.lib.sys.FixedPoint;
import com.fgol.platform.graphics.fgolGraphics;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class ObjTunnel extends GameObj {
    public static final int eTypeL2REnd = 1;
    public static final int eTypeL2RStart = 0;
    public static final int eTypeR2LEnd = 3;
    public static final int eTypeR2LStart = 2;
    public static final int cfpCollScanWidth = FixedPoint.stringToFP("12");
    public static final int cfpCollScanHeight = FixedPoint.stringToFP("10");
    public static final int cfpCollScanOffsetX = FixedPoint.stringToFP("2");

    public ObjTunnel() {
        this.collBody = new CollBody();
    }

    @Override // com.fgol.game.GameObj
    public void reset() {
        super.reset();
    }

    @Override // com.fgol.game.GameObj
    public void initNewObj() {
        this.objType = 5;
        this.animSet = 30;
        this.material = 4;
        this.collBody.initInstance(getCollData(), this);
        this.animState = 0;
        setAnimState(1);
        initExtents(false);
        this.collideType = 2;
        refreshCollision();
        world.insertObjToCollWorld(this);
        setAIState(2);
        this.facingRight = this.subType == 1 || this.subType == 2;
        this.animSprite.pause(true);
        this.drawLayer = 6;
    }

    /* MERGED from vineflower: bytecode fingerprint matches (tools/merge_methods.py) */
   @Override
   public void paint(fgolGraphics var1) {
      TiledLevel.worldToScreenPos(tempPos, this.fpPos);
      int[] var5 = tempPos;
      int var3 = var5[0];
      byte var2;
      if (this.facingRight) {
         var2 = 3;
      } else {
         var2 = -2;
      }

      var5[0] = var2 + var3;
      var5 = tempPos;
      var5[1] += 2;
      AnimSprite var7 = this.animSprite;
      boolean var4;
      if (!this.facingRight) {
         var4 = true;
      } else {
         var4 = false;
      }

      var7.flipped = var4;
      this.animSprite.fpRot = 0;
      this.animSprite.fpScale = TiledLevel.fpCameraZoomScale;
      this.animSprite.tintColor = -1;
      this.animSprite.blendMode = 0;
      if (GameScreen.currentObjDrawLayer == 6) {
         this.animSprite.setFrame(0);
      } else {
         this.animSprite.setFrame(1);
      }

      this.animSprite.paint(var1, tempPos[0], tempPos[1]);
   }

    public boolean isEntranceBlocked() {
        int scanH = cfpCollScanHeight;
        int scanW = cfpCollScanWidth;
        if (this.facingRight) {
            tempPos[0] = (this.fpPos[0] + cfpCollScanOffsetX) - scanW;
            tempPos[1] = this.fpPos[1] - scanH;
            tempPos2[0] = this.fpPos[0] + cfpCollScanOffsetX;
            tempPos2[1] = this.fpPos[1];
        } else {
            tempPos[0] = this.fpPos[0] - cfpCollScanOffsetX;
            tempPos[1] = this.fpPos[1] - scanH;
            tempPos2[0] = (this.fpPos[0] + scanW) - cfpCollScanOffsetX;
            tempPos2[1] = this.fpPos[1];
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
                        return true;
                }
            }
        }
        return false;
    }

    @Override // com.fgol.game.GameObj
    public void getSpriteExtents(int[] out) {
        out[0] = this.fpPos[0] - 524288;
        out[1] = this.fpPos[1] - 524288;
        out[2] = 1048576;
        out[3] = 1048576;
    }

    @Override // com.fgol.game.GameObj
    public void saveState(DataOutputStream outputStream) throws IOException {
        super.saveState(outputStream);
    }

    @Override // com.fgol.game.GameObj
    public void loadState(DataInputStream inputStream) throws IOException {
        super.loadState(inputStream);
        this.collBody.initInstance(getCollData(), this);
    }
}
