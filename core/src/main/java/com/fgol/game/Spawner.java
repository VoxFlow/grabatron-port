package com.fgol.game;

import com.fgol.lib.sys.FixedPoint;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Vector;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
class Spawner {
    public static final int eStateActive = 1;
    public static final int eStateDead = 4;
    public static final int eStateInvalid = 0;
    public static final int eStateSleeping = 3;
    public static final int eStateWaiting = 2;
    public static GameLogic game;
    public static SpawnerManager manager;
    public static World world;
    public int childFlags;
    public boolean disableChildSpawning;
    public int fpRespawnTime;
    public boolean hasAttachedSign;
    public int id;
    public int index;
    public boolean isDisabled;
    public GameObj lastSpawnedObj;
    public long lfpRespawnStartTime;
    public int minSpawnProgress;
    public int numActive;
    public int numChildrenSleeping;
    public int numSleeping;
    public int numSpawned;
    public int numSpawnedChildren;
    public int randomType;
    public boolean rubbleActive;
    public boolean rubbleOnFire;
    public int rubbleType;
    public int rubbleWidth;
    public int savedNumDamageHits;
    public int state;
    public static final int cfpRespawnTimeMin = FixedPoint.stringToFP("30");
    public static final int cfpRespawnTimeMax = FixedPoint.stringToFP("90");
    public static final int[] tempPos = new int[2];
    public static final int[] tempPos2 = new int[2];
    public int[] fpPos = new int[2];
    public Vector missionsInterestedInMe = new Vector();

    public Spawner() {
        reset();
    }

    public void reset() {
        this.id = 0;
        this.index = -1;
        this.state = 0;
        this.numSpawned = 0;
        this.numActive = 0;
        this.numSleeping = 0;
        this.fpRespawnTime = 0;
        this.lastSpawnedObj = null;
        this.missionsInterestedInMe.clear();
    }

    public void init(int _id, int fpWorldX, int fpWorldY) {
        this.id = _id;
        this.fpPos[0] = fpWorldX;
        this.fpPos[1] = fpWorldY;
        this.state = 2;
        this.numSpawned = 0;
        this.numActive = 0;
        this.numSleeping = 0;
        this.fpRespawnTime = 0;
        this.lastSpawnedObj = null;
        this.minSpawnProgress = 0;
        this.savedNumDamageHits = 0;
        this.numSpawnedChildren = 0;
        this.numChildrenSleeping = 0;
        this.childFlags = 0;
        this.disableChildSpawning = false;
        this.hasAttachedSign = false;
        this.isDisabled = false;
        this.randomType = -1;
        this.rubbleActive = false;
        this.rubbleType = -1;
        if (this.id == 97) {
            this.minSpawnProgress = 100;
        }
        if (this.id == 122 || this.id == 123) {
            this.state = 4;
        }
        if (this.id == 235 && GameLogic.randRange(0, 99) >= 33) {
            this.state = 4;
        }
    }

    public void registerInterest(Mission m) {
        if (m != null) {
            this.missionsInterestedInMe.add(m);
        }
    }

    public void notifyAppear() {
        if (this.state != 2 || game.progress >= this.minSpawnProgress) {
            if (this.state == 2 && this.fpRespawnTime > 0) {
                int fpTimeDiff = (int) (manager.lfpTime - this.lfpRespawnStartTime);
                if (fpTimeDiff >= this.fpRespawnTime) {
                    this.fpRespawnTime = 0;
                }
            }
            if ((this.state == 2 && this.fpRespawnTime == 0) || this.state == 3) {
                spawn();
                this.state = 1;
            } else if (this.state == 2 && this.fpRespawnTime > 0 && this.rubbleType >= 0 && !this.rubbleActive) {
                restoreRubble();
                this.state = 1;
            }
        }
    }

    public void notifyDisappear() {
        if (this.rubbleActive) {
            this.state = 2;
        } else if (this.state == 1) {
            this.state = 3;
        }
    }

    public boolean overrideSpawning() {
        switch (this.id) {
            case 21:
            case 22:
            case 23:
            case 24:
            case 28:
            case 29:
            case 30:
                return true;
            case 25:
            case 26:
            case 27:
            default:
                return false;
        }
    }

    public void spawn() {
        int i;
        int[] tab = SpawnerManager.spawnTable[this.id];
        int classID = tab[0];
        int subType = tab[1];
        int numSpawnMin = tab[2];
        int numSpawnMax = tab[3];
        int fpSpawnRadius = tab[4];
        if (classID == 3 && subType == 2) {
            subType = getRandomParkedCarType();
        }
        if (classID == 36 && subType == 4) {
            if (this.randomType < 0) {
                this.randomType = getRandomCrystalSpawnerType();
            }
            subType = this.randomType;
        }
        int numSpawn = 0;
        if (this.state == 3) {
            numSpawn = this.numSleeping;
        } else if (this.state == 2) {
            numSpawn = numSpawnMin == numSpawnMax ? numSpawnMin : GameLogic.randRange(numSpawnMin, numSpawnMax);
        }
        int safeX0 = TiledLevel.getSafeSpawnLeft(this.fpPos[0]);
        int safeX1 = TiledLevel.getSafeSpawnRight(this.fpPos[0]);
        boolean safeLimitsValid = safeX0 >= 0 && safeX1 >= 0;
        if (classID == 2 || classID == 32 || classID == 24) {
            safeLimitsValid = false;
        }
        int safeX2 = safeX0 + 131072;
        int safeX3 = safeX1 - 131072;
        for (int i2 = 0; i2 < numSpawn; i2++) {
            GameObj obj = world.allocateGameObj(classID);
            int x = fpSpawnRadius == 0 ? 0 : GameLogic.randRange(-fpSpawnRadius, fpSpawnRadius);
            tempPos[0] = this.fpPos[0] + x;
            tempPos[1] = this.fpPos[1];
            if (safeLimitsValid) {
                int[] iArr = tempPos;
                if (tempPos[0] < safeX2) {
                    i = safeX2;
                } else {
                    i = tempPos[0] > safeX3 ? safeX3 : tempPos[0];
                }
                iArr[0] = i;
            }
            obj.initNewObj(tempPos, this, subType);
            this.lastSpawnedObj = obj;
            if (safeLimitsValid && (obj instanceof ObjHuman)) {
                ObjHuman human = (ObjHuman) obj;
                human.fpAIWanderXMin = human.fpAIWanderXMin > safeX2 ? human.fpAIWanderXMin : safeX2;
                human.fpAIWanderXMax = human.fpAIWanderXMax < safeX3 ? human.fpAIWanderXMax : safeX3;
            }
        }
        this.numSpawned = this.numActive + numSpawn;
        this.numSleeping = 0;
        this.numActive = this.numSpawned;
        if (numSpawn > 0) {
            if (this.state == 3) {
                checkRestoreSpawnedObjState();
            } else if (this.state == 2) {
                checkSpawnChildren();
            }
        }
    }

    public void kill() {
        this.state = 4;
    }

    public void killSpawnerAndObject() {
        this.state = 4;
        if (this.lastSpawnedObj != null) {
            this.lastSpawnedObj.requestDelete();
            this.lastSpawnedObj = null;
        }
    }

    public void notifyObjDeleted(GameObj obj) {
        if (this.lastSpawnedObj == obj) {
            this.lastSpawnedObj = null;
        }
        if (this.state != 4) {
            this.numActive--;
            if (this.numActive == 0 && this.numSleeping == 0) {
                int i = this.id;
                this.id = manager.getRespawnID(this.id);
                for (int i2 = 0; i2 < this.missionsInterestedInMe.size(); i2++) {
                    Mission m = (Mission) this.missionsInterestedInMe.elementAt(i2);
                    m.spawnersOfInterest.remove(this);
                }
                this.missionsInterestedInMe.clear();
                this.numSpawned = 0;
                this.numActive = 0;
                this.numSleeping = 0;
                if (this.id == 1003) {
                    spawnRandomPowerUp(obj.fpPos);
                    this.id = 0;
                }
                if (this.id == 0) {
                    this.state = 4;
                } else {
                    this.state = 2;
                    this.fpRespawnTime = getRespawnTime();
                    this.lfpRespawnStartTime = manager.lfpTime;
                }
                this.numSpawnedChildren = 0;
                this.numChildrenSleeping = 0;
                this.disableChildSpawning = true;
                game.incProgress(1);
            }
        }
    }

    public void notifyObjCulled(GameObj obj) {
        if (this.state != 4) {
            this.numSleeping++;
            if (obj.shouldSaveDamage()) {
                this.savedNumDamageHits = obj.numDamageHits;
            }
            if (obj.objClass == 2) {
                this.hasAttachedSign = ((ObjObstacle) obj).attachedSign != null;
            } else {
                this.hasAttachedSign = false;
            }
        }
    }

    public void notifyChildObjCulled(GameObj obj) {
        if (this.state != 4 && !this.disableChildSpawning) {
            this.numChildrenSleeping++;
            if (this.id == 39 && obj.objClass == 22) {
                this.childFlags = 1;
            }
        }
    }

    public void notifyRubbleCreated(ObjRubble rubble) {
        this.rubbleType = rubble.subType;
        this.rubbleWidth = rubble.fpSpawnWidth;
        this.rubbleOnFire = rubble.onFire;
        this.rubbleActive = true;
    }

    public void notifyRubbleCulled(ObjRubble rubble) {
        this.rubbleActive = false;
    }

    public void restoreRubble() {
        ObjRubble.spawn(this.rubbleType, this.fpPos, this.rubbleWidth, this, this.rubbleOnFire);
    }

    public void checkRestoreSpawnedObjState() {
        GameObj obj = this.lastSpawnedObj;
        if (obj != null) {
            if (obj.shouldSaveDamage()) {
                obj.preDamage(this.savedNumDamageHits);
            }
            if (obj.objClass == 2) {
                ObjObstacle obstacle = (ObjObstacle) obj;
                if (obstacle.attachedSign != null && !this.hasAttachedSign) {
                    obstacle.deleteAttachedSign();
                }
            }
            if (obj.objClass == 28 && this.isDisabled) {
                ObjMissileLauncher launcher = (ObjMissileLauncher) obj;
                launcher.disable();
            }
            this.numSpawnedChildren = 0;
            if (this.numChildrenSleeping > 0) {
                switch (this.id) {
                    case 2:
                        spawnBlokeOnTopOfObject(obj, 31, this.numChildrenSleeping);
                        break;
                    case 12:
                        spawnBlokeOnTopOfObject(obj, 27, this.numChildrenSleeping);
                        break;
                    case 14:
                    case 42:
                    case 43:
                        spawnBlokeOnTopOfObject(obj, 70, this.numChildrenSleeping);
                        break;
                    case 16:
                        spawnBlokeOnTopOfObject(obj, 32, this.numChildrenSleeping);
                        break;
                    case 18:
                        spawnBlokeOnTopOfObject(obj, 31, this.numChildrenSleeping);
                        break;
                    case 36:
                        spawnBlokeOnTopOfObject(obj, 26, this.numChildrenSleeping);
                        break;
                    case 39:
                        if (this.childFlags == 1) {
                            spawnBlokeOnTopOfObject(obj, 67, 1);
                            this.numChildrenSleeping--;
                            this.childFlags = 0;
                        }
                        spawnBlokeOnTopOfObject(obj, 26, this.numChildrenSleeping);
                        break;
                    case 40:
                        spawnBlokeOnTopOfObject(obj, 77, this.numChildrenSleeping);
                        break;
                    case 78:
                    case 79:
                        spawnBlokeOnTopOfObject(obj, 25, this.numChildrenSleeping);
                        break;
                }
            }
            this.numChildrenSleeping = 0;
        }
    }

    public void checkSpawnChildren() {
        GameObj obj = this.lastSpawnedObj;
        if (obj != null && this.numSpawned == 1) {
            this.numSpawnedChildren = 0;
            this.numChildrenSleeping = 0;
            this.childFlags = 0;
            switch (this.id) {
                case 2:
                    if (GameLogic.randRange(0, 3) == 0) {
                        spawnBlokeOnTopOfObject(obj, 31, 1);
                    }
                    break;
                case 12:
                    if (GameLogic.randBoolean()) {
                        spawnBlokeOnTopOfObject(obj, 27, 1);
                    }
                    break;
                case 14:
                    spawnBlokeOnTopOfObject(obj, 70, GameLogic.randRange(0, 2));
                    break;
                case 16:
                    if (GameLogic.randBoolean()) {
                        spawnBlokeOnTopOfObject(obj, 32, 1);
                    }
                    break;
                case 18:
                    if (GameLogic.randBoolean()) {
                        spawnBlokeOnTopOfObject(obj, 31, 1);
                    }
                    if (GameLogic.randBoolean()) {
                        spawnBlokeOnTopOfObject(obj, 27, 1);
                    }
                    break;
                case 36:
                    if (GameLogic.randRange(0, 3) > 0) {
                        spawnBlokeOnTopOfObject(obj, 26, 1);
                    }
                    break;
                case 39:
                    if (GameLogic.randRange(0, 100) < 75) {
                        spawnBlokeOnTopOfObject(obj, 67, 1);
                    }
                    spawnBlokeOnTopOfObject(obj, 26, GameLogic.randRange(1, 3));
                    break;
                case 40:
                    spawnBlokeOnTopOfObject(obj, 77, 1);
                    break;
                case 42:
                case 43:
                    if (GameLogic.randBoolean()) {
                        spawnBlokeOnTopOfObject(obj, 70, 1);
                    }
                    break;
                case 78:
                case 79:
                    if (GameLogic.randRange(0, 3) == 0) {
                        spawnBlokeOnTopOfObject(obj, 25, 1);
                    }
                    break;
            }
        }
    }

    public void spawnBlokeOnTopOfObject(GameObj obj, int blokeID, int numSpawn) {
        int fpMargin;
        switch (this.id) {
            case 14:
                fpMargin = 393216;
                break;
            case 36:
                fpMargin = 327680;
                break;
            case 39:
                fpMargin = 524288;
                break;
            default:
                fpMargin = 131072;
                break;
        }
        int spawnY = obj.collBody.primRough.pmin[1];
        int spawnX0 = obj.collBody.primRough.pmin[0] + fpMargin;
        int spawnX1 = obj.collBody.primRough.pmax[0] - fpMargin;
        if (this.id == 40) {
            spawnX1 = spawnX0 + 393216;
        }
        int[] tab = SpawnerManager.spawnTable[blokeID];
        int classID = tab[0];
        int subType = tab[1];
        for (int i = 0; i < numSpawn; i++) {
            GameObj newObj = world.allocateGameObj(classID);
            tempPos[0] = GameLogic.randRange(spawnX0, spawnX1);
            tempPos[1] = spawnY - 131072;
            newObj.initNewObj(tempPos, null, subType);
            ObjHuman human = (ObjHuman) newObj;
            human.fpAIWanderXMin = spawnX0;
            human.fpAIWanderXMax = spawnX1;
            newObj.fpNoCullTimer = 131072;
            newObj.parentSpawner = this;
            this.numSpawnedChildren++;
        }
    }

    public static void spawnRandomPowerUp(int[] fpSpawnPos) {
        int powerup;
        int param;
        if (GameLogic.randRange(0, 100) > 20) {
            powerup = 0;
            param = GameApp.shipStats.fpShieldTime;
        } else {
            powerup = 2;
            param = 524288;
        }
        ObjPowerUp.spawn(fpSpawnPos, powerup, param);
    }

    public void checkSpawnRandomCrystal(int[] fpSpawnPos) {
        int crystalSpawnType;
        if (this.id >= 0 && this.id < 236 && (crystalSpawnType = SpawnerManager.spawnTable[this.id][6]) != 0) {
            checkSpawnRandomCrystal(fpSpawnPos, crystalSpawnType);
        }
    }

    public static void checkSpawnRandomCrystal(int[] fpSpawnPos, int crystalSpawnType) {
        if (GameLogic.randRange(0, 99) <= GameApp.shipStats.globalCrystalSpawnPerc) {
            int[] table = SpawnerManager.crystalSpawnTable[crystalSpawnType];
            int r = GameLogic.randRange(0, 99);
            int limit = 0;
            for (int i = 0; i < 4; i++) {
                limit += table[i];
                if (r < limit) {
                    ObjCrystal.spawnAtSafeRandomPos(fpSpawnPos, i, 0, 655360, false);
                    return;
                }
            }
        }
    }

    private int getRandomCrystalSpawnerType() {
        int[] table = SpawnerManager.crystalSpawnTable[44];
        int r = GameLogic.randRange(0, 99);
        int limit = 0;
        for (int i = 0; i < 4; i++) {
            limit += table[i];
            if (r < limit) {
                return i;
            }
        }
        return -1;
    }

    public int getRespawnTime() {
        switch (this.id) {
            case 4:
            case 6:
            case 7:
            case 8:
            case 9:
            case 45:
            case 46:
            case 47:
            case 48:
            case 90:
            case 91:
                return GameLogic.randRange(cfpRespawnTimeMin, cfpRespawnTimeMax) * 2;
            case 28:
            case 29:
            case 30:
                return 7864320;
            default:
                return GameLogic.randRange(cfpRespawnTimeMin, cfpRespawnTimeMax);
        }
    }

    public int getRandomParkedCarType() {
        switch (GameLogic.randRange(0, 4)) {
            case 0:
                return 2;
            case 1:
                return 27;
            case 2:
                return 28;
            case 3:
                return 29;
            default:
                return 30;
        }
    }

    public void saveState(DataOutputStream outputStream) throws IOException {
        outputStream.writeInt(this.id);
        outputStream.writeInt(this.index);
        GameApp.outputStreamWriteIntArray(outputStream, this.fpPos);
        outputStream.writeInt(this.state);
        outputStream.writeInt(this.numSpawned);
        outputStream.writeInt(this.numActive);
        outputStream.writeInt(this.numSleeping);
        outputStream.writeInt(this.fpRespawnTime);
        outputStream.writeLong(this.lfpRespawnStartTime);
        GameLogic gameLogic = game;
        outputStream.writeInt(GameLogic.getObjSaveIndex(this.lastSpawnedObj));
        outputStream.writeInt(this.minSpawnProgress);
        outputStream.writeInt(this.savedNumDamageHits);
        outputStream.writeInt(this.numSpawnedChildren);
        outputStream.writeInt(this.numChildrenSleeping);
        outputStream.writeInt(this.childFlags);
        outputStream.writeInt(this.disableChildSpawning ? 1 : 0);
        outputStream.writeInt(this.hasAttachedSign ? 1 : 0);
        outputStream.writeInt(this.isDisabled ? 1 : 0);
        outputStream.writeInt(this.randomType);
        outputStream.writeInt(this.rubbleActive ? 1 : 0);
        outputStream.writeInt(this.rubbleType);
        outputStream.writeInt(this.rubbleWidth);
        outputStream.writeInt(this.rubbleOnFire ? 1 : 0);
    }

    public void loadState(DataInputStream inputStream) throws IOException {
        this.id = inputStream.readInt();
        this.index = inputStream.readInt();
        GameApp.inputStreamReadIntArray(inputStream, this.fpPos);
        this.state = inputStream.readInt();
        this.numSpawned = inputStream.readInt();
        this.numActive = inputStream.readInt();
        this.numSleeping = inputStream.readInt();
        this.fpRespawnTime = inputStream.readInt();
        this.lfpRespawnStartTime = inputStream.readLong();
        GameLogic gameLogic = game;
        this.lastSpawnedObj = GameLogic.getObjFromSaveIndex(inputStream.readInt());
        this.minSpawnProgress = inputStream.readInt();
        this.savedNumDamageHits = inputStream.readInt();
        this.numSpawnedChildren = inputStream.readInt();
        this.numChildrenSleeping = inputStream.readInt();
        this.childFlags = inputStream.readInt();
        this.disableChildSpawning = inputStream.readInt() != 0;
        this.hasAttachedSign = inputStream.readInt() != 0;
        this.isDisabled = inputStream.readInt() != 0;
        this.randomType = inputStream.readInt();
        this.rubbleActive = inputStream.readInt() != 0;
        this.rubbleType = inputStream.readInt();
        this.rubbleWidth = inputStream.readInt();
        this.rubbleOnFire = inputStream.readInt() != 0;
    }
}
