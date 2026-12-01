package com.fgol.game;

import com.fgol.lib.sys.FixedPoint;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class ObjCivilian extends ObjHuman {
    public static final int cHealthPerc = 2;
    public static final int cPointsNormal = 50;
    public static final int cfpHealthNormal = 196608;
    public static final int cfpWalkSpeedMin = FixedPoint.stringToFP("4");
    public static final int cfpWalkSpeedMax = FixedPoint.stringToFP("5");
    public static final int cfpRunSpeedMin = FixedPoint.stringToFP("10");
    public static final int cfpRunSpeedMax = FixedPoint.stringToFP("12");
    public static final int cfpWanderRange = FixedPoint.stringToFP("16");
    public static final int cfpMinSpottingDistance = FixedPoint.stringToFP("30");
    public static final int cfpMaxSpottingDistance = FixedPoint.stringToFP("35");
    public static final int cfpClawRangeForEvadeScream = FixedPoint.stringToFP("10");
    public static final int cfpHealthAbduct = FixedPoint.stringToFP("40");
    public static final int[] cAnimSets = {3, 125, 126, 127, 78, 128, 129, 130, 131, 132};
    public static final boolean[] cGenders = {true, true, true, true, true, false, false, false, false, false};
    public static final String strAbduct = getFullAbductString("CIVILIAN");

    @Override // com.fgol.game.ObjHuman, com.fgol.game.GameObj
    public void reset() {
        super.reset();
    }

    @Override // com.fgol.game.GameObj
    public void initNewObj() {
        int variant = GameLogic.randRange(0, 9);
        int initAnimSet = cAnimSets[variant];
        this.isMale = cGenders[variant];
        initHumanCommon(initAnimSet, 2, 3, 50, this.subType == 1 ? cfpHealthAbduct : 196608, 2, cfpWanderRange, GameLogic.randRange(cfpWalkSpeedMin, cfpWalkSpeedMax), GameLogic.randRange(cfpRunSpeedMin, cfpRunSpeedMax), this.subType != 1 ? -1 : 0, this.subType == 1 ? 7 : 2);
    }

    @Override // com.fgol.game.GameObj
    public String getAbductString() {
        return strAbduct;
    }

    /* MERGED from vineflower: bytecode fingerprint matches (tools/merge_methods.py) */
   @Override
   protected void aiUpdateStateWander() {
      label23: {
         label25: {
            int var1 = this.fpPos[0];
            GameLogic var2 = game;
            var1 -= GameLogic.player.fpPos[0];
            if (var1 > cfpMinSpottingDistance && var1 < cfpMaxSpottingDistance) {
               var2 = game;
               if (GameLogic.player.fpVel[0] > 0) {
                  break label25;
               }
            }

            if (var1 >= -cfpMinSpottingDistance || var1 <= -cfpMaxSpottingDistance) {
               break label23;
            }

            var2 = game;
            if (GameLogic.player.fpVel[0] >= 0) {
               break label23;
            }
         }

         GameSoundManager.civilianSpotting(this);
      }

      super.aiUpdateStateWander();
   }

    /* MERGED from vineflower: bytecode fingerprint matches (tools/merge_methods.py) */
   @Override
   protected void aiGotoStateGrabbed() {
      int var1;
      if (this.isMale) {
         var1 = GameLogic.randRange(96, 97);
      } else {
         var1 = GameLogic.randRange(108, 109);
      }

      GameSoundManager.sfxPlayObject(this, var1);
      super.aiGotoStateGrabbed();
   }

    @Override // com.fgol.game.ObjHuman, com.fgol.game.GameObj
    protected void aiGotoStateDropped() {
        super.aiGotoStateDropped();
    }

    @Override // com.fgol.game.ObjHuman, com.fgol.game.GameObj
    protected void aiGotoStateWander() {
        super.aiGotoStateWander();
    }

    @Override // com.fgol.game.ObjHuman, com.fgol.game.GameObj
    protected void aiGotoStateEvade() {
        GameLogic gameLogic = game;
        boolean clawRange = isInsideRangeOfPoint(GameLogic.player.fpPosClaw, cfpClawRangeForEvadeScream);
        GameSoundManager.civilianRunning(this, clawRange);
        super.aiGotoStateEvade();
    }

    @Override // com.fgol.game.GameObj
    public void enableTempAbductable() {
        this.fpHealthForKilling = cfpHealthAbduct;
        this.grabPriority = 7;
        setAbductionTarget(0);
    }

    @Override // com.fgol.game.GameObj
    public void disableTempAbductable() {
        this.fpHealthForKilling = 196608;
        this.grabPriority = 2;
    }
}
