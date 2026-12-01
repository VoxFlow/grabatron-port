package com.fgol.game;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class ObjSpecialTrigger extends GameObj {
    public static final int eNumTypes = 2;
    public static final int eTypeRemoveA51Blocker = 0;
    public static final int eTypeRemovePowerStationBlocker = 1;
    public static Spawner spawnerA51Blocker;
    public static Spawner spawnerPowerStationBlocker;

    @Override // com.fgol.game.GameObj
    public void reset() {
        super.reset();
    }

    @Override // com.fgol.game.GameObj
    public void initNewObj() {
        this.objType = 5;
        this.animSet = -1;
        this.animState = 0;
        initExtents(false);
        this.collideType = 0;
        setAIState(2);
    }

    @Override // com.fgol.game.GameObj
    public void initCollExtents(boolean useCurrent) {
        this.fpCollExtents[0] = this.fpPos[0] - 524288;
        this.fpCollExtents[1] = this.fpPos[1] - 524288;
        this.fpCollExtents[2] = 1048576;
        this.fpCollExtents[3] = 1048576;
        int[] iArr = this.fpCollExtentsOffset;
        this.fpCollExtentsOffset[1] = 0;
        iArr[0] = 0;
    }

    @Override // com.fgol.game.GameObj
    public void aiUpdateStateIdle() {
        GameLogic gameLogic = game;
        if (collExtentsTestObj(GameLogic.player)) {
            trigger();
            requestDelete();
        }
    }

    public static void checkSpawner(Spawner s) {
        if (s.id == 224) {
            if (s.fpPos[0] > 983040000) {
                spawnerA51Blocker = s;
            } else {
                spawnerPowerStationBlocker = s;
            }
        }
    }

    public void trigger() {
        forceTrigger(this.subType);
    }

    public static void forceTrigger(int _subType) {
        switch (_subType) {
            case 0:
                spawnerA51Blocker.killSpawnerAndObject();
                break;
            case 1:
                spawnerPowerStationBlocker.killSpawnerAndObject();
                break;
        }
    }

    @Override // com.fgol.game.GameObj
    public void saveState(DataOutputStream outputStream) throws IOException {
        super.saveState(outputStream);
    }

    @Override // com.fgol.game.GameObj
    public void loadState(DataInputStream inputStream) throws IOException {
        super.loadState(inputStream);
    }
}
