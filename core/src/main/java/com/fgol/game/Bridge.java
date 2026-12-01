package com.fgol.game;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
class Bridge {
    public static int[] tempPos = new int[2];
    public static int[] tempPos2 = new int[2];
    public boolean active;
    public Spawner baseLeft;
    public int baseLeftTileX;
    public Spawner baseRight;
    public int fpBoundsLeft;
    public int fpBoundsRight;
    public Spawner midLeft;
    public Spawner midRight;

    public Bridge() {
        reset();
    }

    public void reset() {
        this.baseLeft = null;
        this.midLeft = null;
        this.midRight = null;
        this.baseRight = null;
        this.baseLeftTileX = 0;
        this.active = false;
    }

    public boolean attemptToAddPart(Spawner s) {
        boolean empty = this.baseLeft == null && this.baseRight == null && this.midLeft == null && this.midRight == null;
        boolean full = (this.baseLeft == null || this.baseRight == null || this.midLeft == null || this.midRight == null) ? false : true;
        if (full) {
            return false;
        }
        TiledLevel tl = GameScreen.tiledLevel;
        int id = s.id;
        int tileX = -1;
        boolean isBaseLeft = false;
        boolean isBaseRight = false;
        boolean isMidLeft = false;
        boolean isMidRight = false;
        TiledLevel.worldToTilePos(tempPos, s.fpPos);
        if (id == 28) {
            tileX = tempPos[0];
            isBaseLeft = true;
        } else if (id == 29) {
            tileX = tempPos[0] - 3;
            isBaseRight = true;
        } else {
            int codeL = tl.getMapCode(0, tempPos[0] - 1, tempPos[1]);
            int codeR = tl.getMapCode(0, tempPos[0] + 1, tempPos[1]);
            if (codeL == 28) {
                tileX = tempPos[0] - 1;
                isMidLeft = true;
            } else if (codeR == 29) {
                tileX = tempPos[0] - 2;
                isMidRight = true;
            }
        }
        if (empty) {
            this.baseLeftTileX = tileX;
        }
        if (this.baseLeftTileX != tileX) {
            return false;
        }
        if (isBaseLeft) {
            this.baseLeft = s;
            this.fpBoundsLeft = this.baseLeft.fpPos[0] - 524288;
        } else if (isBaseRight) {
            this.baseRight = s;
            this.fpBoundsRight = this.baseRight.fpPos[0] + 524288;
        } else if (isMidLeft) {
            this.midLeft = s;
        } else if (isMidRight) {
            this.midRight = s;
        }
        return true;
    }

    public void activate() {
        this.active = true;
        this.baseLeft.notifyAppear();
        this.midLeft.notifyAppear();
        this.midRight.notifyAppear();
        this.baseRight.notifyAppear();
    }

    public void deactivate() {
        this.active = false;
        this.baseLeft.notifyDisappear();
        this.midLeft.notifyDisappear();
        this.midRight.notifyDisappear();
        this.baseRight.notifyDisappear();
    }

    public boolean isPassable() {
        return this.baseLeft.numActive == 1 && this.midLeft.numActive == 1 && this.midRight.numActive == 1 && this.baseRight.numActive == 1;
    }

    public boolean isPointOnBridge(int x) {
        return x >= this.fpBoundsLeft && x <= this.fpBoundsRight;
    }

    /* MERGED from vineflower: bytecode fingerprint matches (tools/merge_methods.py) */
   public void saveState(DataOutputStream var1) throws IOException {
      var1.writeInt(this.baseLeft.index);
      var1.writeInt(this.midLeft.index);
      var1.writeInt(this.midRight.index);
      var1.writeInt(this.baseRight.index);
      var1.writeInt(this.baseLeftTileX);
      byte var2;
      if (this.active) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      var1.writeInt(this.fpBoundsLeft);
      var1.writeInt(this.fpBoundsRight);
   }

    public void loadState(DataInputStream inputStream) throws IOException {
        this.baseLeft = Spawner.manager.getSpawnerByIndex(inputStream.readInt());
        this.midLeft = Spawner.manager.getSpawnerByIndex(inputStream.readInt());
        this.midRight = Spawner.manager.getSpawnerByIndex(inputStream.readInt());
        this.baseRight = Spawner.manager.getSpawnerByIndex(inputStream.readInt());
        this.baseLeftTileX = inputStream.readInt();
        this.active = inputStream.readInt() != 0;
        this.fpBoundsLeft = inputStream.readInt();
        this.fpBoundsRight = inputStream.readInt();
    }
}
