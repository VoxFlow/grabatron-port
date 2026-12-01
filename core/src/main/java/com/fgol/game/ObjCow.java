package com.fgol.game;

import com.fgol.lib.sys.FixedPoint;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class ObjCow extends ObjAnimal {
    public static final int cfpWalkSpeedMin = FixedPoint.stringToFP("2");
    public static final int cfpWalkSpeedMax = FixedPoint.stringToFP("3");
    public static final int cfpRunSpeedMin = FixedPoint.stringToFP("8");
    public static final int cfpRunSpeedMax = FixedPoint.stringToFP("9");
    public static final int cfpWanderRange = FixedPoint.stringToFP("16");
    public static final String strAbduct = getFullAbductString("COW");

    @Override // com.fgol.game.ObjAnimal, com.fgol.game.GameObj
    public void reset() {
        super.reset();
    }

    @Override // com.fgol.game.GameObj
    public void initNewObj() {
        initAnimalCommon(71, 2, 3, 25, this.subType == 1 ? cfpHealthAbductDefault : 131072, cfpWanderRange, GameLogic.randRange(cfpWalkSpeedMin, cfpWalkSpeedMax), GameLogic.randRange(cfpRunSpeedMin, cfpRunSpeedMax), this.subType == 1 ? 0 : -1);
    }

    @Override // com.fgol.game.GameObj
    public String getAbductString() {
        return strAbduct;
    }

    @Override // com.fgol.game.ObjAnimal, com.fgol.game.GameObj
    protected void aiGotoStateGrabbed() {
        GameSoundManager.sfxPlayObject(this, 64);
        super.aiGotoStateGrabbed();
    }

    @Override // com.fgol.game.ObjAnimal, com.fgol.game.GameObj
    protected void aiGotoStateDropped() {
        GameSoundManager.sfxPlayObject(this, 146);
        super.aiGotoStateDropped();
    }

    @Override // com.fgol.game.GameObj
    protected void aiGotoStateDead() {
        GameSoundManager.sfxPlayObject(this, 149);
        super.aiGotoStateDead();
    }
}
