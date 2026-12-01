package com.fgol.game;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class ObjCropSprayer extends ObjPlane {
    @Override // com.fgol.game.ObjPlane, com.fgol.game.GameObj
    public void reset() {
        super.reset();
    }

    @Override // com.fgol.game.GameObj
    public void initNewObj() {
        initPlaneCommon(133, 65536, 2097152, 500, 6553600, 0, true);
    }

    @Override // com.fgol.game.ObjPlane, com.fgol.game.GameObj
    public void process() {
        super.process();
    }

    @Override // com.fgol.game.ObjPlane, com.fgol.game.GameObj
    public void saveState(DataOutputStream outputStream) throws IOException {
        super.saveState(outputStream);
    }

    @Override // com.fgol.game.ObjPlane, com.fgol.game.GameObj
    public void loadState(DataInputStream inputStream) throws IOException {
        super.loadState(inputStream);
    }
}
