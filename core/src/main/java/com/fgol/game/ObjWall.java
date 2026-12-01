package com.fgol.game;

import com.fgol.platform.system.SoundBank;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class ObjWall extends GameObj {
    public static final int[][] data = {new int[]{0, 1, 0}, new int[]{0, 0, 0}, new int[]{0, 0, 4194304}, new int[]{0, 0, 12582912}, new int[]{1, 1, 0}, new int[]{1, 0, 0}, new int[]{1, 0, 8388608}, new int[]{1, 1, 8388608}, new int[]{2, 0, 0}, new int[]{2, 1, 0}, new int[]{3, 1, 0}, new int[]{3, 0, 0}, new int[]{3, 0, 8388608}, new int[]{3, 1, 8388608}, new int[]{4, 0, 0}};
    public static final int eTypeBlocker = 14;
    public static final int eTypeBottomLeft = 4;
    public static final int eTypeBottomRight = 5;
    public static final int eTypeCeiling = 3;
    public static final int eTypeEntranceLeft = 8;
    public static final int eTypeEntranceRight = 9;
    public static final int eTypeFloor = 2;
    public static final int eTypeLeft = 0;
    public static final int eTypeOuterBottomLeft = 10;
    public static final int eTypeOuterBottomRight = 11;
    public static final int eTypeOuterTopLeft = 12;
    public static final int eTypeOuterTopRight = 13;
    public static final int eTypeRight = 1;
    public static final int eTypeTopLeft = 6;
    public static final int eTypeTopRight = 7;
    int whichCollData;

    public ObjWall() {
        this.collBody = new CollBody();
    }

    @Override // com.fgol.game.GameObj
    public void reset() {
        super.reset();
        this.whichCollData = 0;
    }

    @Override // com.fgol.game.GameObj
    public void initNewObj() {
        int[] table = data[this.subType];
        this.objType = 10;
        this.animSet = 135;
        this.material = 2;
        this.fpScale = 72089;
        this.whichCollData = 0;
        if (table[0] == 2) {
            this.whichCollData = 1;
        } else if (table[0] == 4) {
            this.whichCollData = 2;
            int[] iArr = this.fpPos;
            iArr[1] = iArr[1] + 81920;
        }
        this.collBody.initInstance(getCollData(this.whichCollData), this);
        this.fpRot = table[2];
        this.facingRight = table[1] != 0;
        this.animState = 0;
        setAnimState(1);
        initExtents(false);
        this.collideType = 2;
        refreshCollision();
        world.insertObjToCollWorld(this);
        setAIState(2);
        this.animSprite.setFrame(table[0]);
        this.animSprite.pause(true);
        this.drawLayer = 8;
        if (table[0] == 4) {
            this.drawLayer = 9;
        }
    }

    @Override // com.fgol.game.GameObj
    public void inflictPointDamage(int damage, boolean bulletHit, boolean heliBladeHit, boolean explosionHit, int[] fpHitPos) {
        if (bulletHit) {
            SoundBank.sfxPlay(GameLogic.randRange(60, 61), false, 100, 0);
            int fx = 23;
            if (GameLogic.randRange(0, 3) == 0) {
                fx = 22;
            }
            GameScreen.effects.create(fx, 4, this.fpDamagePos, 65536);
        }
    }

    @Override // com.fgol.game.GameObj
    public void saveState(DataOutputStream outputStream) throws IOException {
        super.saveState(outputStream);
        outputStream.writeInt(this.whichCollData);
    }

    @Override // com.fgol.game.GameObj
    public void loadState(DataInputStream inputStream) throws IOException {
        super.loadState(inputStream);
        this.whichCollData = inputStream.readInt();
        this.collBody.initInstance(getCollData(this.whichCollData), this);
    }
}
