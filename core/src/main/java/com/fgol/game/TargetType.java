package com.fgol.game;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class TargetType {
    int maxMissiles;
    int objClassFlags;
    int objTypeFlags;
    int priority;
    int subTypeFlags;

    public TargetType(int _objTypeFlags, int _objClassFlags, int _subTypeFlags, int _priority, int _maxMissiles) {
        this.objTypeFlags = _objTypeFlags;
        this.objClassFlags = _objClassFlags;
        this.subTypeFlags = _subTypeFlags;
        this.priority = _priority;
        this.maxMissiles = _maxMissiles;
    }

    public boolean isMatch(GameObj obj) {
        return (this.objTypeFlags & (1 << obj.objType)) != 0 && (this.objClassFlags == -1 || (this.objClassFlags & (1 << obj.objClass)) != 0) && (this.subTypeFlags == -1 || (this.subTypeFlags & (1 << obj.subType)) != 0);
    }
}
