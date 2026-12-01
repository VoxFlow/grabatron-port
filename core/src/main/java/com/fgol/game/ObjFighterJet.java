package com.fgol.game;

import com.fgol.lib.sys.FixedPoint;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class ObjFighterJet extends ObjPlane {
    public static final int cfpFireRate = 16384;
    public static final int cfpFireTime = 262144;
    public static int[] fpTempMuzzlePos = new int[2];
    public int fpShotTimer;
    public boolean isElite;

    @Override // com.fgol.game.ObjPlane, com.fgol.game.GameObj
    public void reset() {
        super.reset();
        this.fpShotTimer = 0;
    }

    @Override // com.fgol.game.GameObj
    public void initNewObj() {
        this.isElite = this.subType == 1;
        initPlaneCommon(134, 65536, 4194304, 500, 0, this.isElite ? -65536 : 0, false);
    }

    @Override // com.fgol.game.ObjPlane
    protected void updateShooting() {
        this.fpShotTimer = this.fpShotTimer - GameApp.fp_deltatime < 0 ? 0 : this.fpShotTimer - GameApp.fp_deltatime;
        if (this.onScreen && this.fpShotTimer == 0) {
            fireMissile();
        }
    }

    private void fireMissile() {
        fpTempMuzzlePos[0] = this.fpPos[0];
        fpTempMuzzlePos[1] = this.fpPos[1];
        getForwardDir(tempPos);
        int numShots = this.isElite ? 2 : 1;
        for (int i = 0; i < numShots; i++) {
            int r = GameLogic.randRange(-2097152, 2097152) & 16777215;
            tempPos2[0] = ((int) ((((long) tempPos[0]) * ((long) FixedPoint.sinLut(r + 4194304))) >> 16)) - ((int) ((((long) tempPos[1]) * ((long) FixedPoint.sinLut(r))) >> 16));
            tempPos2[1] = ((int) ((((long) tempPos[0]) * ((long) FixedPoint.sinLut(r))) >> 16)) + ((int) ((((long) tempPos[1]) * ((long) FixedPoint.sinLut(r + 4194304))) >> 16));
            ObjRocket.spawn(4, fpTempMuzzlePos, tempPos2, this.uid);
        }
        this.fpShotTimer = 262144;
    }

    @Override // com.fgol.game.ObjPlane, com.fgol.game.GameObj
    public void process() {
        GameSoundManager.sfxPlayObject(this, 178);
        super.process();
    }

    /* MERGED from vineflower: bytecode fingerprint matches (tools/merge_methods.py) */
   @Override
   public void saveState(DataOutputStream var1) throws IOException {
      super.saveState(var1);
      var1.writeInt(this.fpShotTimer);
      byte var2;
      if (this.isElite) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
   }

    @Override // com.fgol.game.ObjPlane, com.fgol.game.GameObj
    public void loadState(DataInputStream inputStream) throws IOException {
        super.loadState(inputStream);
        this.fpShotTimer = inputStream.readInt();
        this.isElite = inputStream.readInt() != 0;
    }
}
