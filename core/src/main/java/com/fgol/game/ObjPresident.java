package com.fgol.game;

import com.fgol.lib.sys.FixedPoint;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class ObjPresident extends ObjHuman {
    public static final int cPointsAbduct = 50000;
    public static final int cfpHealthAbduct = FixedPoint.stringToFP("300");
    public static final String strAbduct = getFullAbductString("PRESIDENT");

    @Override // com.fgol.game.ObjHuman, com.fgol.game.GameObj
    public void reset() {
        super.reset();
    }

    @Override // com.fgol.game.GameObj
    public void initNewObj() {
        this.isSentry = true;
        initHumanCommon(147, 2, 3, 25000, cfpHealthAbduct, 0, 0, 0, 0, 3, 7);
        this.pointsForAbducting = 50000;
        this.pointsForKilling = 0;
    }

    @Override // com.fgol.game.GameObj
    public String getAbductString() {
        return strAbduct;
    }
}
