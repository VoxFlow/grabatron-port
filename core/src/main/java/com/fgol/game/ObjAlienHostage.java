package com.fgol.game;

import com.fgol.lib.sys.FixedPoint;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class ObjAlienHostage extends ObjHuman {
    public static final int cPointsAbduct = 3000;
    public static final int cfpHealthAbduct = FixedPoint.stringToFP("112");
    public static final String strAbduct = "RESCUED ALIEN!";
    public static final String strAlienDied = "ALIEN DIED!";

    @Override // com.fgol.game.ObjHuman, com.fgol.game.GameObj
    public void reset() {
        super.reset();
    }

    @Override // com.fgol.game.GameObj
    public void initNewObj() {
        this.isSentry = true;
        initHumanCommon(144, 2, 3, 1500, cfpHealthAbduct, 0, 0, 0, 0, 3, 7);
        this.pointsForAbducting = 3000;
        this.pointsForKilling = 0;
    }

    @Override // com.fgol.game.GameObj
    public String getAbductString() {
        return "RESCUED ALIEN!";
    }

    @Override // com.fgol.game.ObjHuman, com.fgol.game.GameObj
    public void notifyAbductKill() {
        game.addRescuedAlien();
        super.notifyAbductKill();
    }

    @Override // com.fgol.game.ObjHuman
    public void notifyDied(int cause) {
        if (cause != 2) {
            GameApp.gameScreen.addWorldTextMessageFixed("ALIEN DIED!", -49088, false);
        }
    }
}
