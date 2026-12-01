package com.fgol.game;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class ObjThrownProjectile extends GameObj {
    public static int[][] data = {new int[]{82, 1966080, 8388608, 16777216, 655360}, new int[]{83, 1638400, 8388608, 16777216, 1310720}};
    public static final int eDataAnimSet = 0;
    public static final int eDataDamage = 4;
    public static final int eDataRotSpeedMax = 3;
    public static final int eDataRotSpeedMin = 2;
    public static final int eDataSpeed = 1;
    public static final int eNumTypes = 2;
    public static final int eTypeBottle = 0;
    public static final int eTypeCan = 1;
    private static int[] spawnDir;
    public int fpDamage;
    public int fpLifeTime;

    @Override // com.fgol.game.GameObj
    public void reset() {
        super.reset();
        this.fpLifeTime = 0;
    }

    @Override // com.fgol.game.GameObj
    public void initNewObj() {
        int[] table = data[this.subType];
        this.objType = 6;
        this.animSet = table[0];
        this.animState = 0;
        setAnimState(1);
        initExtents(false);
        setAIState(2);
        int speed = table[1];
        this.fpVel[0] = (int) ((((long) spawnDir[0]) * ((long) speed)) >> 16);
        this.fpVel[1] = (int) ((((long) spawnDir[1]) * ((long) speed)) >> 16);
        this.fpDamage = table[4];
        this.fpRot = 0;
        this.fpRotSpeed = GameLogic.randRange(table[2], table[3]);
        if (spawnDir[0] < 0) {
            this.fpRotSpeed = -this.fpRotSpeed;
        }
    }

    public static ObjThrownProjectile spawn(int id, int[] pos, int[] dir) {
        GameObj obj = world.allocateGameObj(26);
        spawnDir = dir;
        obj.initNewObj(pos, null, id);
        return (ObjThrownProjectile) obj;
    }

    @Override // com.fgol.game.GameObj
    protected void aiUpdateStateIdle() {
        int dt = GameApp.fp_deltatime;
        this.fpLifeTime += dt;
        if (this.fpLifeTime > 327680) {
            requestDelete();
            return;
        }
        int[] iArr = this.fpVel;
        iArr[1] = iArr[1] + ((int) ((3276800 * ((long) dt)) >> 16));
        applyDrag();
    }

    @Override // com.fgol.game.GameObj
    public void process() {
        if (testCollision()) {
            doExplosionFX();
            requestDelete();
        } else {
            super.process();
        }
    }

    private boolean testCollision() {
        CollRequest req = tempReq;
        req.set(67335, -1, this.uid);
        boolean result = world.testRay(req, this.fpLastPos, this.fpPos);
        GameObj obj = req.hitObj;
        if (obj != null) {
            storeLastCollidedObjDetails(obj);
            obj.storeLastCollidedObjDetails(this);
        }
        return result;
    }

    private void doExplosionFX() {
        int w = this.fpSpriteExtents[2] >> 1;
        int h = this.fpSpriteExtents[3] >> 1;
        switch (this.subType) {
            case 0:
                ObjDebris.spawn(19, 12, this.fpPos, w, h, 65536, -1);
                GameSoundManager.sfxPlayObject(this, 70);
                break;
            case 1:
                ObjDebris.spawn(19, 3, this.fpPos, w, h, 65536, -1);
                GameSoundManager.sfxPlayObject(this, 75);
                break;
        }
    }

    public static int getLaunchSpeed(int id) {
        return data[id][1];
    }

    @Override // com.fgol.game.GameObj
    public void saveState(DataOutputStream outputStream) throws IOException {
        super.saveState(outputStream);
        outputStream.writeInt(this.fpLifeTime);
        outputStream.writeInt(this.fpDamage);
    }

    @Override // com.fgol.game.GameObj
    public void loadState(DataInputStream inputStream) throws IOException {
        super.loadState(inputStream);
        this.fpLifeTime = inputStream.readInt();
        this.fpDamage = inputStream.readInt();
    }
}
