package com.fgol.game;

import com.fgol.lib.sys.VecMath;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.util.Vector;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class World {
    public static final int cMaxCollIterationsCrap = 2;
    public static final int cMaxCollIterationsNormal = 8;
    private static final int cMaxContacts = 80;
    private static final int cMaxTempObj = 80;
    public static final int cNumRestFrames = 60;
    public static final int cfpCellShift = 19;
    public static final int cfpCellWidth = 524288;
    public static final int cfpForceWakeUpImpactSpeed = 524288;
    public static final int cfpGravity = 3276800;
    public static final int cfpHackMaxPenetrationDepth = 65536;
    public static final int cfpRestEnterMaxRotSpeed = 393216;
    public static final int cfpRestEnterMaxSpeed = 262144;
    public static final int cfpRestExitMinRotSpeed = 786432;
    public static final int cfpRestExitMinSpeed = 524288;
    public static GameLogic game;
    public static boolean insertLoadedObjToCollWorld;
    public static World instance;
    public int lastCell;
    public int numCells;
    private int numContacts;
    public int numSavedObjects;
    private int numTempObj;
    private static CollRequest tempReq = new CollRequest();
    private static int[][] objPoolSizes = {new int[]{4, 40, 1, 15, 2, 10, 3, 10, 8, 10, 10, 30, 11, 20, 12, 10, 16, 15, 24, 5, 29, 5, 25, 10, 23, 5, 22, 5, 13, 10, 9, 10, 19, 15, 20, 10, 21, 10, 18, 10, 26, 5, 27, 1, 28, 5, 15, 10, 7, 2, 14, 5, 5, 5, 31, 8, 30, 1, 32, 80, 33, 5, 34, 1, 35, 1, 36, 10}};
    public static int[] tempPos = new int[2];
    public static int[] tempPos2 = new int[2];
    public static int[] tempPos3 = new int[2];
    public static int[] tempDir = new int[2];
    public static int[] tempRect = new int[4];
    public Vector vecObjectList = new Vector();
    public Vector[] vecFreeLists = new Vector[37];
    public Vector[] vecObjectDrawLists = new Vector[10];
    public Vector[] vecCells = null;
    public Vector activeCells = new Vector();
    private CollContactPair[] contactPairs = new CollContactPair[80];
    private GameObj[] tempObjList = new GameObj[80];
    public CollRequest ghReq = new CollRequest();
    public int[] ghEndPos = new int[2];

    public World() {
        instance = this;
        GameScreen.world = this;
        GameObj.world = this;
        Spawner.world = this;
        PlaneManager.world = this;
        for (int i = 0; i < 80; i++) {
            this.contactPairs[i] = new CollContactPair();
        }
    }

    public void reset() {
    }

    public void resetLevel() {
        int maxX = TiledLevel.fpWorldMaxX;
        this.numCells = maxX >> 19;
        this.lastCell = this.numCells - 1;
        this.vecCells = new Vector[this.numCells];
        for (int i = 0; i < this.numCells; i++) {
            this.vecCells[i] = new Vector();
        }
    }

    public void resetGameObjs(int level) {
        for (int i = 0; i < this.vecObjectList.size(); i++) {
            ((GameObj) this.vecObjectList.elementAt(i)).removeRefs(false);
        }
        this.vecObjectList.clear();
        for (int i2 = 0; i2 < 37; i2++) {
            Vector v = this.vecFreeLists[i2];
            if (v != null) {
                for (int j = 0; j < v.size(); j++) {
                    ((GameObj) v.elementAt(j)).removeRefs(false);
                }
                v.clear();
                this.vecFreeLists[i2] = null;
            }
        }
        int[] table = objPoolSizes[level];
        int numClasses = table.length >> 1;
        for (int i3 = 0; i3 < numClasses; i3++) {
            int classID = table[i3 * 2];
            int numAlloc = table[(i3 * 2) + 1];
            if (numAlloc == 0) {
                this.vecFreeLists[classID] = null;
            } else {
                Vector v2 = new Vector();
                this.vecFreeLists[classID] = v2;
                for (int j2 = 0; j2 < numAlloc; j2++) {
                    GameObj obj = GameObj.newObj(classID);
                    obj.reset();
                    obj.preallocated = true;
                    v2.addElement(obj);
                }
            }
        }
        for (int i4 = 0; i4 < 10; i4++) {
            Vector v3 = this.vecObjectDrawLists[i4];
            if (v3 == null) {
                this.vecObjectDrawLists[i4] = new Vector();
            } else {
                v3.clear();
            }
        }
        GameLogic gameLogic = game;
        GameLogic.player = (ObjPlayer) allocateGameObj(0);
    }

    public GameObj allocateGameObj(int objClass) {
        int lastElement;
        GameObj obj = null;
        Vector v = this.vecFreeLists[objClass];
        if (v != null && (lastElement = v.size() - 1) >= 0) {
            obj = (GameObj) v.elementAt(lastElement);
            v.removeElementAt(lastElement);
        }
        if (obj == null) {
            obj = GameObj.newObj(objClass);
        }
        obj.reset();
        obj.deleted = false;
        this.vecObjectList.addElement(obj);
        return obj;
    }

    public void refreshGameObjList() {
        Vector v = this.vecObjectList;
        int i = 0;
        while (i < v.size()) {
            GameObj obj = (GameObj) v.elementAt(i);
            if (obj.deleted) {
                obj.removeRefs(obj.preallocated);
                if (obj.preallocated) {
                    Vector vf = this.vecFreeLists[obj.objClass];
                    vf.addElement(obj);
                }
                v.removeElementAt(i);
                i--;
            }
            i++;
        }
    }

    public void setSaveIndices() {
        int idx;
        Vector v = this.vecObjectList;
        int n = v.size();
        int i = 0;
        int idx2 = 0;
        while (i < n) {
            GameObj obj = (GameObj) v.elementAt(i);
            if (obj.canSave()) {
                idx = idx2 + 1;
                obj.allocIndex = idx2;
            } else {
                obj.allocIndex = -1;
                idx = idx2;
            }
            i++;
            idx2 = idx;
        }
        this.numSavedObjects = idx2;
    }

    public void refreshObjectDrawOrder() {
        Vector v = this.vecObjectList;
        int n = v.size();
        for (int i = 0; i < n; i++) {
            GameObj obj = (GameObj) v.elementAt(i);
            if (!obj.deleted && !obj.hidden) {
                int layer = obj.getDrawLayer();
                if (layer != -1) {
                    this.vecObjectDrawLists[layer].addElement(obj);
                }
                if (layer == 6) {
                    this.vecObjectDrawLists[1].addElement(obj);
                }
            }
        }
    }

    public void clearObjectDrawOrder() {
        for (int i = 0; i < 10; i++) {
            this.vecObjectDrawLists[i].clear();
        }
    }

    public int getGroundHeight(int[] from, int testFlags, int typeFlags, int ignoreObjID) {
        this.ghEndPos[0] = from[0];
        this.ghEndPos[1] = TiledLevel.fpWorldMaxY - 1;
        CollRequest req = this.ghReq;
        req.set(131072 | testFlags, typeFlags, ignoreObjID);
        if (!testRay(req, from, this.ghEndPos)) {
            return 0;
        }
        if (req.inSolidSpace) {
            return from[1];
        }
        return req.fpHitPos[1];
    }

    public void insertObjToCollWorld(GameObj obj) {
        CollBody cb = obj.collBody;
        int cellMin = cb.primRough.pmin[0] >> 19;
        int cellMax = cb.primRough.pmax[0] >> 19;
        if (cellMin < 0) {
            cellMin = 0;
        } else if (cellMin > this.lastCell) {
            cellMin = this.lastCell;
        }
        if (cellMax < 0) {
            cellMax = 0;
        } else if (cellMax > this.lastCell) {
            cellMax = this.lastCell;
        }
        for (int i = cellMin; i <= cellMax; i++) {
            Vector v = this.vecCells[i];
            v.addElement(obj);
        }
        obj.collCellMin = cellMin;
        obj.collCellMax = cellMax;
    }

    public void removeObjFromCollWorld(GameObj obj) {
        for (int i = obj.collCellMin; i <= obj.collCellMax; i++) {
            Vector v = this.vecCells[i];
            v.removeElement(obj);
        }
        obj.collCellMin = -1;
        obj.collCellMax = -1;
    }

    public void refreshObjInCollWorld(GameObj obj) {
        CollBody cb = obj.collBody;
        int newMin = cb.primRough.pmin[0] >> 19;
        int newMax = cb.primRough.pmax[0] >> 19;
        if (newMin < 0) {
            newMin = 0;
        } else if (newMin > this.lastCell) {
            newMin = this.lastCell;
        }
        if (newMax < 0) {
            newMax = 0;
        } else if (newMax > this.lastCell) {
            newMax = this.lastCell;
        }
        int oldMin = obj.collCellMin;
        int oldMax = obj.collCellMax;
        if (oldMin != newMin || oldMax != newMax) {
            if (newMin > oldMin) {
                int removeMax = newMin + (-1) < oldMax ? newMin - 1 : oldMax;
                for (int i = oldMin; i <= removeMax; i++) {
                    this.vecCells[i].remove(obj);
                }
            }
            if (newMax < oldMax) {
                int removeMin = newMax + 1 > oldMin ? newMax + 1 : oldMin;
                for (int i2 = removeMin; i2 <= oldMax; i2++) {
                    this.vecCells[i2].remove(obj);
                }
            }
            if (newMin < oldMin) {
                int addMin = newMin;
                int addMax = oldMin + (-1) < newMax ? oldMin - 1 : newMax;
                for (int i3 = addMin; i3 <= addMax; i3++) {
                    this.vecCells[i3].addElement(obj);
                }
            }
            if (newMax > oldMax) {
                int addMin2 = oldMax + 1 > newMin ? oldMax + 1 : newMin;
                int addMax2 = newMax;
                for (int i4 = addMin2; i4 <= addMax2; i4++) {
                    this.vecCells[i4].addElement(obj);
                }
            }
            obj.collCellMin = newMin;
            obj.collCellMax = newMax;
        }
    }

    /* REPAIR R2: rewritten from smali (World.smali, testRay). jadx duplicated the cell loop and inverted the
       first-cell test in its copies; local names are the original debug names. */
    public boolean testRay(CollRequest req, int[] from, int[] to) {
        boolean coll = false;
        boolean booleanTest = (req.reqFlags & 255) == 0;
        boolean testTileMap = (req.reqFlags & 256) != 0;
        boolean testObjs = (req.reqFlags & 1536) != 0;
        if (testTileMap) {
            TiledLevel tl = GameScreen.tiledLevel;
            if (tl.collTestRay(req, from[0], from[1], to[0], to[1])) {
                coll = true;
                if (booleanTest) {
                    return true;
                }
            }
        }
        if (testObjs) {
            boolean testStatic = (req.reqFlags & 512) != 0;
            boolean testDynamic = (req.reqFlags & 1024) != 0;
            int testTypeFlags = req.typeFlags;
            int cell0 = from[0] >> 19;
            int cell1 = to[0] >> 19;
            if (cell0 < 0) {
                cell0 = 0;
            } else if (cell0 > this.lastCell) {
                cell0 = this.lastCell;
            }
            if (cell1 < 0) {
                cell1 = 0;
            } else if (cell1 > this.lastCell) {
                cell1 = this.lastCell;
            }
            int step = to[0] < from[0] ? -1 : 1;
            for (int i = cell0; (i == cell1 || (i < cell1) == (step > 0)) && req.hitObj == null; i += step) {
                Vector v = this.vecCells[i];
                int n = v.size();
                for (int j = 0; j < n; j++) {
                    GameObj obj = (GameObj) v.elementAt(j);
                    if (obj.uid == req.ignoreObjID) {
                        continue;
                    }
                    if (obj.collideType == 2 && !testStatic) {
                        continue;
                    }
                    if (obj.collideType == 3 && !testDynamic) {
                        continue;
                    }
                    if (((1 << obj.objType) & testTypeFlags) == 0) {
                        continue;
                    }
                    CollBody cb = obj.collBody;
                    int objCellMin = cb.primRough.pmin[0] >> 19;
                    int objCellMax = cb.primRough.pmax[0] >> 19;
                    if (i != cell0) {
                        if (step <= 0) {
                            objCellMin = objCellMax;
                        }
                        if (i != objCellMin) {
                            continue;
                        }
                    }
                    if (!cb.collTestRay(req, from, to)) {
                        continue;
                    }
                    coll = true;
                    req.hitObj = obj;
                    if (booleanTest) {
                        break;
                    }
                }
            }
        }
        return coll;
    }

    /* REPAIR R13: testColl rebuilt from smali; after player.forceDrop = true the original jumps to the j++ (goto :goto_e), i.e. a player/grabbedObj pair with gotTileMapColl is skipped (no hit, no numCollisions, no contact pair); jadx lost that continue and recorded an extra contact pair. */
    public boolean testColl(CollRequest req, GameObj obj) {
        boolean coll = false;
        CollBody cb = obj.collBody;
        if (cb == null) {
            return false;
        }
        boolean booleanTest = (req.reqFlags & 255) == 0;
        boolean testTileMap = (req.reqFlags & 256) != 0;
        boolean testObjs = (req.reqFlags & 1536) != 0;
        boolean thisInCollWorld = obj.collCellMin >= 0;
        boolean gotTileMapColl = false;
        if (testTileMap) {
            if (cb.collTestTileMap(req)) {
                coll = true;
                obj.numCollisions++;
                obj.maxNumCollisions = obj.numCollisions > obj.maxNumCollisions ? obj.numCollisions : obj.maxNumCollisions;
                if (booleanTest) {
                    return true;
                }
                if (!req.deepContact && !req.inSolidSpace) {
                    CollContactPair pair = this.contactPairs[this.numContacts++];
                    for (int k = 0; k < 2; k++) {
                        req.contacts[k].copyTo(pair.contacts[k]);
                    }
                    pair.objs[0] = obj;
                    pair.objs[1] = null;
                    pair.fpContactDepth = req.fpContactDepth;
                    pair.fpNormal[0] = req.fpHitNormal[0];
                    pair.fpNormal[1] = req.fpHitNormal[1];
                    obj.fpTotalPenetrationDepth += req.fpContactDepth;
                    obj.fpPenetrationNormal[0] = obj.fpPenetrationNormal[0] + req.fpHitNormal[0];
                    obj.fpPenetrationNormal[1] = obj.fpPenetrationNormal[1] + req.fpHitNormal[1];
                    gotTileMapColl = true;
                } else if (GameScreen.tiledLevel.collTestPointWorldSpace(obj.fpPos[0], obj.fpPos[1], false)) {
                    obj.gotDeepCollision = true;
                    if (obj.fpTotalCollDamage == 0) {
                        this.tempObjList[this.numTempObj++] = obj;
                        obj.fpDamagePos[0] = obj.fpPos[0];
                        obj.fpDamagePos[1] = obj.fpPos[1];
                        obj.fpTotalCollDamage++;
                    }
                }
            } else if (obj == GameLogic.player) {
                GameLogic.player.fpLastGoodPos[0] = obj.fpPos[0];
                GameLogic.player.fpLastGoodPos[1] = obj.fpPos[1];
            }
        }
        if (testObjs) {
            boolean testStatic = (req.reqFlags & 512) != 0;
            boolean testDynamic = (req.reqFlags & 1024) != 0;
            int testTypeFlags = req.typeFlags;
            int cellMin = cb.primRough.pmin[0] >> 19;
            int cellMax = cb.primRough.pmax[0] >> 19;
            if (cellMin < 0) {
                cellMin = 0;
            } else if (cellMin > this.lastCell) {
                cellMin = this.lastCell;
            }
            if (cellMax < 0) {
                cellMax = 0;
            } else if (cellMax > this.lastCell) {
                cellMax = this.lastCell;
            }
            for (int i = cellMin; i <= cellMax; i++) {
                Vector v = this.vecCells[i];
                int n = v.size();
                for (int j = 0; j < n; j++) {
                    GameObj obj2 = (GameObj) v.elementAt(j);
                    if (obj2 == obj || obj2.uid == req.ignoreObjID) {
                        continue;
                    }
                    if (obj2.numCollPasses >= obj.numCollPasses && thisInCollWorld) {
                        continue;
                    }
                    if (obj2.collideType == 2 && !testStatic) {
                        continue;
                    }
                    if (obj2.collideType == 3 && !testDynamic) {
                        continue;
                    }
                    if (((1 << obj2.objType) & testTypeFlags) == 0) {
                        continue;
                    }
                    if ((obj2.collideTypeFlags & (1 << obj.objType)) == 0) {
                        continue;
                    }
                    if (obj.ignoreTunnelCollision && obj2.objClass == 7) {
                        continue;
                    }
                    CollBody cb2 = obj2.collBody;
                    int obj2CellMin = cb2.primRough.pmin[0] >> 19;
                    int obj2CellMax = cb2.primRough.pmax[0] >> 19;
                    if (i != cellMin && i != obj2CellMin) {
                        continue;
                    }
                    if (!cb.collTest(req, cb2)) {
                        continue;
                    }
                    if ((obj == GameLogic.player && obj2 == GameLogic.player.grabbedObj)
                            || (obj2 == GameLogic.player && obj == GameLogic.player.grabbedObj)) {
                        if (gotTileMapColl) {
                            GameLogic.player.forceDrop = true;
                            continue;
                        }
                    }
                    coll = true;
                    req.hitObj = obj2;
                    obj.numCollisions++;
                    obj2.numCollisions++;
                    obj.maxNumCollisions = obj.numCollisions > obj.maxNumCollisions ? obj.numCollisions : obj.maxNumCollisions;
                    obj2.maxNumCollisions = obj2.numCollisions > obj2.maxNumCollisions ? obj2.numCollisions : obj2.maxNumCollisions;
                    if (booleanTest) {
                        break;
                    }
                    if (!req.deepContact && !req.inSolidSpace) {
                        CollContactPair pair2 = this.contactPairs[this.numContacts++];
                        for (int k2 = 0; k2 < 2; k2++) {
                            req.contacts[k2].copyTo(pair2.contacts[k2]);
                        }
                        pair2.objs[0] = obj;
                        pair2.objs[1] = obj2;
                        pair2.fpContactDepth = req.fpContactDepth;
                        pair2.fpNormal[0] = req.fpHitNormal[0];
                        pair2.fpNormal[1] = req.fpHitNormal[1];
                        obj.fpTotalPenetrationDepth += req.fpContactDepth;
                        obj2.fpTotalPenetrationDepth += req.fpContactDepth;
                        obj.fpPenetrationNormal[0] = obj.fpPenetrationNormal[0] + req.fpHitNormal[0];
                        obj.fpPenetrationNormal[1] = obj.fpPenetrationNormal[1] + req.fpHitNormal[1];
                        obj2.fpPenetrationNormal[0] = obj2.fpPenetrationNormal[0] + req.fpHitNormal[0];
                        obj2.fpPenetrationNormal[1] = obj2.fpPenetrationNormal[1] + req.fpHitNormal[1];
                    }
                }
            }
        }
        return coll;
    }

    public void updateObjectMovementAndCollision() {
        int i = GameApp.fp_deltatime;
        Vector v = this.vecObjectList;
        int n = v.size();
        int thisCollisionPass = 1;
        for (int i2 = 0; i2 < n; i2++) {
            GameObj obj = (GameObj) v.elementAt(i2);
            if (!obj.deleted) {
                obj.fpLastPos[0] = obj.fpPos[0];
                obj.fpLastPos[1] = obj.fpPos[1];
                obj.fpLastRot = obj.fpRot;
                if (obj.atRest) {
                    obj.resetAllForce();
                } else {
                    obj.updateMovement();
                }
                if (obj.collBody != null && (obj.collideType & 1) != 0 && !obj.atRest) {
                    checkFixObjTunneling(obj);
                }
                obj.numCollPasses = 0;
                obj.numCollisions = 0;
                obj.maxNumCollisions = 0;
                obj.fpTotalPenetrationDepth = 0;
                int[] iArr = obj.fpPenetrationNormal;
                obj.fpPenetrationNormal[1] = 0;
                iArr[0] = 0;
                obj.fpTotalCollDamage = 0;
                obj.instantDestructionHit = false;
            }
        }
        this.numContacts = 0;
        this.numTempObj = 0;
        for (int i3 = 0; i3 < n; i3++) {
            GameObj obj2 = (GameObj) v.elementAt(i3);
            if (!obj2.deleted && obj2.collBody != null && (obj2.collideType & 1) != 0) {
                obj2.numCollPasses = 1;
                CollRequest req = tempReq;
                req.set(1799, obj2.collideTypeFlags, -1);
                testColl(req, obj2);
            }
        }
        fixObjContactNormals();
        updateContactForces(false);
        int maxCollIterations = GameApp.crapDevice ? 2 : 8;
        int iter = maxCollIterations;
        while (true) {
            for (int i4 = 0; i4 < n; i4++) {
                GameObj obj3 = (GameObj) v.elementAt(i4);
                if (!obj3.deleted && (obj3.fpTotalPenaltyForce[0] != 0 || obj3.fpTotalPenaltyForce[1] != 0 || obj3.fpTotalPenaltyTorque != 0)) {
                    obj3.fpPos[0] = obj3.fpPos[0] + obj3.fpTotalPenaltyForce[0];
                    obj3.fpPos[1] = obj3.fpPos[1] + obj3.fpTotalPenaltyForce[1];
                    obj3.fpRot = (obj3.fpRot + obj3.fpTotalPenaltyTorque) & 16777215;
                    obj3.resetPenaltyForce();
                    obj3.refreshCollision();
                }
            }
            if (iter == 0) {
                break;
            }
            this.numContacts = 0;
            thisCollisionPass++;
            for (int i5 = 0; i5 < n; i5++) {
                GameObj obj4 = (GameObj) v.elementAt(i5);
                if (obj4.numCollPasses > 0) {
                    obj4.numCollisions = 0;
                    obj4.fpTotalPenetrationDepth = 0;
                    int[] iArr2 = obj4.fpPenetrationNormal;
                    obj4.fpPenetrationNormal[1] = 0;
                    iArr2[0] = 0;
                }
            }
            for (int i6 = 0; i6 < n; i6++) {
                GameObj obj5 = (GameObj) v.elementAt(i6);
                if (obj5.numCollPasses > 0 && (obj5.maxNumCollisions >= 2 || iter >= maxCollIterations - 1)) {
                    obj5.numCollPasses = thisCollisionPass;
                    CollRequest req2 = tempReq;
                    req2.set(1799, obj5.collideTypeFlags, -1);
                    testColl(req2, obj5);
                }
            }
            fixObjContactNormals();
            updateContactForces(true);
            iter--;
        }
        updateObjRest();
        ObjPlayer player = GameLogic.player;
        player.updateChainAndClawMovementAfterCollision();
        for (int i7 = 0; i7 < this.numTempObj; i7++) {
            this.tempObjList[i7].processCollDamage();
        }
    }

    public boolean checkFixObjTunneling(GameObj obj) {
        CollBody cb = obj.collBody;
        int fpApproxRadius = cb.primRough.r0 < cb.primRough.r1 ? cb.primRough.r0 : cb.primRough.r1;
        GameLogic gameLogic = game;
        if (obj == GameLogic.player) {
            fpApproxRadius >>= 3;
        }
        tempPos[0] = obj.fpPos[0] - obj.fpLastPos[0];
        tempPos[1] = obj.fpPos[1] - obj.fpLastPos[1];
        if (!GameObj.isVectorLengthInRange(tempPos, fpApproxRadius)) {
            CollRequest req = tempReq;
            req.set(66305, -1, obj.uid);
            if (testRay(req, obj.fpLastPos, obj.fpPos)) {
                GameLogic gameLogic2 = game;
                if (obj == GameLogic.player) {
                    obj.fpPos[0] = obj.fpLastPos[0];
                    obj.fpPos[1] = obj.fpLastPos[1];
                    obj.resetAllForce();
                } else {
                    int t = req.fpHitRayT >> 1;
                    tempPos[0] = obj.fpPos[0] - obj.fpLastPos[0];
                    tempPos[1] = obj.fpPos[1] - obj.fpLastPos[1];
                    VecMath.norm2d(tempPos, tempPos);
                    obj.fpPos[0] = obj.fpLastPos[0] + ((int) ((((long) tempPos[0]) * ((long) t)) >> 16));
                    obj.fpPos[1] = obj.fpLastPos[1] + ((int) ((((long) tempPos[1]) * ((long) t)) >> 16));
                }
                obj.refreshCollision();
                return true;
            }
        }
        return false;
    }

    public void checkFixClawTunneling(int[] fpLastClawPos) {
        GameLogic gameLogic = game;
        ObjPlayer player = GameLogic.player;
        CollBody cb = player.collBodyClaw;
        int[] fpClawPos = player.fpPosClaw;
        int fpApproxRadius = cb.primRough.r0 >> 3;
        tempPos[0] = fpClawPos[0] - fpLastClawPos[0];
        tempPos[1] = fpClawPos[1] - fpLastClawPos[1];
        if (!GameObj.isVectorLengthInRange(tempPos, fpApproxRadius)) {
            CollRequest req = tempReq;
            req.set(66305, -1, player.uid);
            if (testRay(req, fpLastClawPos, fpClawPos)) {
                player.fpPosClaw[0] = fpLastClawPos[0];
                player.fpPosClaw[1] = fpLastClawPos[1];
                player.refreshClawCollision();
                player.refreshClawGrabPos();
                if (player.grabbedObj != null && player.grabbedObj.objType == 2) {
                    player.grabbedObj.inflictPointDamage(655360, false, false, false, req.fpHitPos);
                }
                if (player.grabbedObj != null) {
                    player.forceDrop = true;
                    player.grabbedObj.fpPos[0] = player.fpPosClawGrab[0];
                    player.grabbedObj.fpPos[1] = player.fpPosClawGrab[1];
                    int[] iArr = player.grabbedObj.fpLocalPos;
                    player.grabbedObj.fpLocalPos[1] = 0;
                    iArr[0] = 0;
                    if (req.inSolidSpace) {
                        tempPos[0] = 0;
                        tempPos[1] = 65536;
                    } else {
                        tempPos[0] = req.fpHitNormal[0];
                        tempPos[1] = req.fpHitNormal[1];
                    }
                    tempPos[0] = (int) ((((long) tempPos[0]) * 131072) >> 16);
                    tempPos[1] = (int) ((((long) tempPos[1]) * 131072) >> 16);
                    player.grabbedObj.fpPos[0] = player.grabbedObj.fpPos[0] - tempPos[0];
                    player.grabbedObj.fpPos[1] = player.grabbedObj.fpPos[1] - tempPos[1];
                    player.grabbedObj.refreshCollision();
                    if (req.hitObj != null && req.hitObj.objClass == 15 && player.grabbedObj.objType != 2) {
                        ObjBridgeSegment bridge = (ObjBridgeSegment) req.hitObj;
                        if (!bridge.isEndPoint) {
                            bridge.triggerNextDamageState(true, false, false, false, null);
                            return;
                        }
                        return;
                    }
                    return;
                }
                player.forceRetract = true;
            }
        }
    }

    /* JADX WARN: Code duplicated, block: B:54:0x0254  */
    /* JADX WARN: Code duplicated, block: B:56:0x025e  */
    /* JADX WARN: Code duplicated, block: B:58:0x026a  */
    private void updateContactForces(boolean onlyPenaltyForces) {
        int fpForceScale1;
        int fpDamageScale1;
        int fpForceScale2;
        int fpDamageScale2;
        for (int i = 0; i < this.numContacts; i++) {
            CollContactPair pair = this.contactPairs[i];
            GameObj obj1 = pair.objs[0];
            GameObj obj2 = pair.objs[1];
            if (obj2 == null || obj2.collideType == 2) {
                fpForceScale1 = 65536;
                fpDamageScale1 = 65536;
                fpForceScale2 = 0;
                fpDamageScale2 = 0;
            } else if (obj1.collideType == 2) {
                fpForceScale1 = 0;
                fpDamageScale1 = 0;
                fpForceScale2 = 65536;
                fpDamageScale2 = 65536;
            } else if (onlyPenaltyForces) {
                fpForceScale2 = 32768;
                fpForceScale1 = 32768;
                fpDamageScale2 = 65536;
                fpDamageScale1 = 65536;
            } else {
                int fpTotalMass = obj1.fpMass + obj2.fpMass;
                fpForceScale1 = (int) ((((long) obj2.fpMass) << 16) / ((long) fpTotalMass));
                fpForceScale2 = 65536 - fpForceScale1;
                if (obj1.fpMass >= obj2.fpMass) {
                    fpDamageScale1 = (int) ((((long) obj2.fpMass) << 16) / ((long) obj1.fpMass));
                    fpDamageScale2 = 65536;
                } else {
                    fpDamageScale1 = 65536;
                    fpDamageScale2 = (int) ((((long) obj1.fpMass) << 16) / ((long) obj2.fpMass));
                }
            }
            if (!onlyPenaltyForces) {
                obj1.notifyCollision(obj2, pair);
                if (obj2 != null) {
                    obj2.notifyCollision(obj1, pair);
                }
                GameLogic gameLogic = game;
                if (obj1 == GameLogic.player) {
                    GameLogic gameLogic2 = game;
                    if (GameLogic.player.ultimatePower && obj2 != null) {
                        obj2.instantDestructionHit = true;
                    } else {
                        GameLogic gameLogic3 = game;
                        if (obj2 == GameLogic.player) {
                            GameLogic gameLogic4 = game;
                            if (GameLogic.player.ultimatePower) {
                                obj1.instantDestructionHit = true;
                            }
                        }
                    }
                } else {
                    GameLogic gameLogic5 = game;
                    if (obj2 == GameLogic.player) {
                        GameLogic gameLogic6 = game;
                        if (GameLogic.player.ultimatePower) {
                            obj1.instantDestructionHit = true;
                        }
                    }
                }
            }
            for (int j = 0; j < 2; j++) {
                CollContact c = pair.contacts[j];
                for (int k = 0; k < c.numPoints; k++) {
                    int depth = c.fpWeightedDepth[k];
                    if (depth > 65536) {
                        fpDamageScale1 <<= 2;
                        fpDamageScale2 <<= 2;
                        GameLogic gameLogic7 = game;
                        if (obj1 == GameLogic.player) {
                            fpForceScale1 = 65536;
                            fpForceScale2 = 0;
                        } else {
                            GameLogic gameLogic8 = game;
                            if (obj2 == GameLogic.player) {
                                fpForceScale1 = 0;
                                fpForceScale2 = 65536;
                            }
                        }
                        depth = 65536;
                    }
                    int pointWeight = pair.fpContactDepth > 0 ? (int) ((((long) depth) << 16) / ((long) pair.fpContactDepth)) : 0;
                    int force1 = (int) ((((long) depth) * ((long) fpForceScale1)) >> 16);
                    int force2 = (int) ((((long) depth) * ((long) (-fpForceScale2))) >> 16);
                    if (j == 0) {
                        int[] iArr = c.fpPointInside[k];
                        int[] iArr2 = c.fpPointSurface[k];
                    } else {
                        int[] iArr3 = c.fpPointSurface[k];
                        int[] iArr4 = c.fpPointInside[k];
                    }
                    int[] forceDir = pair.fpNormal;
                    int[] forcePos1 = c.fpPointInside[k];
                    int[] forcePos2 = c.fpPointInside[k];
                    if (force1 != 0) {
                        tempPos[0] = (int) ((((long) forceDir[0]) * ((long) force1)) >> 16);
                        tempPos[1] = (int) ((((long) forceDir[1]) * ((long) force1)) >> 16);
                        obj1.applyPenaltyForce(tempPos, forcePos1);
                    }
                    if (force2 != 0) {
                        tempPos[0] = (int) ((((long) forceDir[0]) * ((long) force2)) >> 16);
                        tempPos[1] = (int) ((((long) forceDir[1]) * ((long) force2)) >> 16);
                        obj2.applyPenaltyForce(tempPos, forcePos2);
                    }
                    if (!onlyPenaltyForces) {
                        obj1.getPointVelocity(tempPos, forcePos1);
                        int[] iArr5 = tempPos2;
                        tempPos2[1] = 0;
                        iArr5[0] = 0;
                        if (obj2 != null) {
                            obj2.getPointVelocity(tempPos2, forcePos2);
                        }
                        tempPos[0] = tempPos[0] - tempPos2[0];
                        tempPos[1] = tempPos[1] - tempPos2[1];
                        if (obj1.numCollisions >= 2 && obj1.fpTotalPenetrationDepth > 0 && ((int) ((((long) obj1.fpPenetrationNormal[0]) * ((long) pair.fpNormal[0])) >> 16)) + ((int) ((((long) obj1.fpPenetrationNormal[1]) * ((long) pair.fpNormal[1])) >> 16)) > 61440) {
                            int fpFixScale = (int) ((((long) pair.fpContactDepth) << 16) / ((long) obj1.fpTotalPenetrationDepth));
                            fpForceScale1 = (int) ((((long) fpForceScale1) * ((long) fpFixScale)) >> 16);
                        }
                        if (obj2 != null && obj2.numCollisions >= 2 && obj2.fpTotalPenetrationDepth > 0 && ((int) ((((long) obj2.fpPenetrationNormal[0]) * ((long) pair.fpNormal[0])) >> 16)) + ((int) ((((long) obj2.fpPenetrationNormal[1]) * ((long) pair.fpNormal[1])) >> 16)) > 61440) {
                            int fpFixScale2 = (int) ((((long) pair.fpContactDepth) << 16) / ((long) obj2.fpTotalPenetrationDepth));
                            fpForceScale2 = (int) ((((long) fpForceScale2) * ((long) fpFixScale2)) >> 16);
                        }
                        tempPos[0] = -tempPos[0];
                        tempPos[1] = -tempPos[1];
                        int dot = ((int) ((((long) tempPos[0]) * ((long) forceDir[0])) >> 16)) + ((int) ((((long) tempPos[1]) * ((long) forceDir[1])) >> 16));
                        tempPos2[0] = (int) ((((long) forceDir[0]) * ((long) dot)) >> 16);
                        tempPos2[1] = (int) ((((long) forceDir[1]) * ((long) dot)) >> 16);
                        tempPos3[0] = tempPos[0] - tempPos2[0];
                        tempPos3[1] = tempPos[1] - tempPos2[1];
                        obj1.notifyCollisionImpactSpeed(obj2, forcePos1, tempPos2, tempPos3);
                        if (obj2 != null) {
                            obj2.notifyCollisionImpactSpeed(obj1, forcePos2, tempPos2, tempPos3);
                        }
                        int vscale = pointWeight;
                        tempPos[0] = (int) ((((long) tempPos2[0]) * ((long) vscale)) >> 16);
                        tempPos[1] = (int) ((((long) tempPos2[1]) * ((long) vscale)) >> 16);
                        tempPos3[0] = (int) ((((long) tempPos3[0]) * ((long) vscale)) >> 16);
                        tempPos3[1] = (int) ((((long) tempPos3[1]) * ((long) vscale)) >> 16);
                        int fpRestitution = 81920;
                        int fpFriction = 32768;
                        if (obj1.objClass == 14 && obj2 == null) {
                            fpRestitution = 65536;
                            fpFriction = 8192;
                            ObjTank tank = (ObjTank) obj1;
                            if (tank.fpDrivingPauseTimer > 0 || tank.stopped) {
                                fpFriction = 65536;
                            }
                        }
                        if (obj1.objClass == 8 && fpForceScale2 == 0) {
                            ObjMovingCar car = (ObjMovingCar) obj1;
                            int d = ((int) ((((long) pair.fpNormal[0]) * ((long) car.upVector[0])) >> 16)) + ((int) ((((long) pair.fpNormal[1]) * ((long) car.upVector[1])) >> 16));
                            if (d > 58982) {
                                fpFriction = 0;
                                if (car.fpDrivingPauseTimer > 0 || car.forceStopped) {
                                    fpFriction = 65536;
                                }
                            } else if (obj2 != null && obj2.objClass == 15 && !obj1.grabbed) {
                                int nx = pair.fpNormal[0];
                                int cy = car.upVector[1];
                                if (nx < 0) {
                                    nx = -nx;
                                }
                                if (nx > 65470 && cy < -65470) {
                                    fpDamageScale1 = 0;
                                    fpForceScale1 = 0;
                                }
                            }
                        }
                        if (dot >= 0) {
                            tempPos2[0] = (int) ((((long) tempPos[0]) * ((long) fpForceScale1)) >> 16);
                            tempPos2[1] = (int) ((((long) tempPos[1]) * ((long) fpForceScale1)) >> 16);
                            tempPos2[0] = (int) ((((long) tempPos2[0]) * ((long) fpRestitution)) >> 16);
                            tempPos2[1] = (int) ((((long) tempPos2[1]) * ((long) fpRestitution)) >> 16);
                            obj1.applyImpulseForce(tempPos2, forcePos1);
                            tempPos2[0] = (int) ((((long) tempPos[0]) * ((long) fpDamageScale1)) >> 16);
                            tempPos2[1] = (int) ((((long) tempPos[1]) * ((long) fpDamageScale1)) >> 16);
                            int damage = VecMath.len2d(tempPos2);
                            if (damage > 0) {
                                if (obj1.fpTotalCollDamage == 0) {
                                    GameObj[] gameObjArr = this.tempObjList;
                                    int i2 = this.numTempObj;
                                    this.numTempObj = i2 + 1;
                                    gameObjArr[i2] = obj1;
                                    obj1.fpDamagePos[0] = forcePos1[0];
                                    obj1.fpDamagePos[1] = forcePos1[1];
                                }
                                obj1.fpTotalCollDamage += damage;
                            }
                            tempPos2[0] = (int) ((((long) tempPos3[0]) * ((long) fpForceScale1)) >> 16);
                            tempPos2[1] = (int) ((((long) tempPos3[1]) * ((long) fpForceScale1)) >> 16);
                            tempPos2[0] = (int) ((((long) tempPos2[0]) * ((long) fpFriction)) >> 16);
                            tempPos2[1] = (int) ((((long) tempPos2[1]) * ((long) fpFriction)) >> 16);
                            obj1.applyImpulseForce(tempPos2, forcePos1);
                            if (fpForceScale2 > 0) {
                                tempPos[0] = -tempPos[0];
                                tempPos[1] = -tempPos[1];
                                tempPos2[0] = (int) ((((long) tempPos[0]) * ((long) fpForceScale2)) >> 16);
                                tempPos2[1] = (int) ((((long) tempPos[1]) * ((long) fpForceScale2)) >> 16);
                                tempPos2[0] = (int) ((((long) tempPos2[0]) * ((long) fpRestitution)) >> 16);
                                tempPos2[1] = (int) ((((long) tempPos2[1]) * ((long) fpRestitution)) >> 16);
                                obj2.applyImpulseForce(tempPos2, forcePos2);
                                tempPos2[0] = (int) ((((long) tempPos[0]) * ((long) fpDamageScale2)) >> 16);
                                tempPos2[1] = (int) ((((long) tempPos[1]) * ((long) fpDamageScale2)) >> 16);
                                int damage2 = VecMath.len2d(tempPos2);
                                if (damage2 > 0) {
                                    if (obj2.fpTotalCollDamage == 0) {
                                        GameObj[] gameObjArr2 = this.tempObjList;
                                        int i3 = this.numTempObj;
                                        this.numTempObj = i3 + 1;
                                        gameObjArr2[i3] = obj2;
                                        obj2.fpDamagePos[0] = forcePos2[0];
                                        obj2.fpDamagePos[1] = forcePos2[1];
                                    }
                                    obj2.fpTotalCollDamage += damage2;
                                }
                                tempPos3[0] = -tempPos3[0];
                                tempPos3[1] = -tempPos3[1];
                                tempPos2[0] = (int) ((((long) tempPos3[0]) * ((long) fpForceScale2)) >> 16);
                                tempPos2[1] = (int) ((((long) tempPos3[1]) * ((long) fpForceScale2)) >> 16);
                                tempPos2[0] = (int) ((((long) tempPos2[0]) * ((long) fpFriction)) >> 16);
                                tempPos2[1] = (int) ((((long) tempPos2[1]) * ((long) fpFriction)) >> 16);
                                obj2.applyImpulseForce(tempPos2, forcePos2);
                            } else if (obj2 != null) {
                                tempPos2[0] = (int) ((((long) tempPos[0]) * (-32768)) >> 16);
                                tempPos2[1] = (int) ((((long) tempPos[1]) * (-32768)) >> 16);
                                int damage3 = VecMath.len2d(tempPos2);
                                GameLogic gameLogic9 = game;
                                if (obj1 == GameLogic.player.grabbedObj) {
                                    damage3 <<= 1;
                                }
                                int damage4 = (int) ((((long) damage3) * ((long) obj1.fpDamageInflictScaleModifier)) >> 16);
                                if (damage4 > 0) {
                                    if (obj2.fpTotalCollDamage == 0) {
                                        GameObj[] gameObjArr3 = this.tempObjList;
                                        int i4 = this.numTempObj;
                                        this.numTempObj = i4 + 1;
                                        gameObjArr3[i4] = obj2;
                                        obj2.fpDamagePos[0] = forcePos2[0];
                                        obj2.fpDamagePos[1] = forcePos2[1];
                                    }
                                    obj2.fpTotalCollDamage += damage4;
                                }
                            }
                        }
                    }
                }
            }
            if (obj1 != null && obj2 != null && !onlyPenaltyForces) {
                obj1.storeLastCollidedObjDetails(obj2);
                obj2.storeLastCollidedObjDetails(obj1);
            }
        }
    }

    public void fixObjContactNormals() {
        Vector v = this.vecObjectList;
        int n = v.size();
        for (int i = 0; i < n; i++) {
            GameObj obj = (GameObj) v.elementAt(i);
            if (!obj.deleted && obj.numCollisions >= 2) {
                VecMath.norm2d(obj.fpPenetrationNormal, obj.fpPenetrationNormal);
            }
        }
    }

    public void updateObjRest() {
        int i = GameApp.fp_deltatime;
        int invDT = GameLogic.fpInvDeltaTime;
        Vector v = this.vecObjectList;
        int n = v.size();
        for (int i2 = 0; i2 < n; i2++) {
            GameObj obj = (GameObj) v.elementAt(i2);
            if (!obj.deleted && obj.collBody != null && obj.objClass != 0) {
                if (!obj.canRest) {
                    if (obj.atRest) {
                        obj.wakeFromRest();
                    }
                } else if (obj.collideType == 3) {
                    GameLogic gameLogic = game;
                    if (obj == GameLogic.player.grabbedObj) {
                        if (obj.atRest) {
                            obj.wakeFromRest();
                        }
                    } else {
                        tempPos[0] = obj.fpPos[0] - obj.fpLastPos[0];
                        tempPos[1] = obj.fpPos[1] - obj.fpLastPos[1];
                        int approx = (tempPos[0] < 0 ? -tempPos[0] : tempPos[0]) > (tempPos[1] < 0 ? -tempPos[1] : tempPos[1]) ? tempPos[0] < 0 ? -tempPos[0] : tempPos[0] : tempPos[1] < 0 ? -tempPos[1] : tempPos[1];
                        int angdiff = (((obj.fpRot + 8388608) - obj.fpLastRot) & 16777215) - 8388608 < 0 ? -((((obj.fpRot + 8388608) - obj.fpLastRot) & 16777215) - 8388608) : (((obj.fpRot + 8388608) - obj.fpLastRot) & 16777215) - 8388608;
                        int approxSpeed = (int) ((((long) approx) * ((long) invDT)) >> 16);
                        int approxRotSpeed = (int) ((((long) angdiff) * ((long) invDT)) >> 16);
                        if (approxSpeed < 262144 && approxRotSpeed < 393216) {
                            obj.atRestFrames++;
                            if (obj.atRestFrames > 60) {
                                obj.atRest = true;
                                int[] iArr = obj.fpVel;
                                obj.fpVel[1] = 0;
                                iArr[0] = 0;
                                obj.fpRotSpeed = 0;
                                obj.atRestFrames--;
                                int h = obj.getHeightAboveGround(true, false, false);
                                if (h > 16384) {
                                    obj.wakeFromRest();
                                }
                            }
                        } else if (approxSpeed > 524288 || approxRotSpeed > 786432) {
                            obj.atRestFrames = 0;
                        } else {
                            obj.atRestFrames = obj.atRestFrames + (-1) > 0 ? obj.atRestFrames - 1 : 0;
                        }
                        if (obj.atRest && (approxSpeed > 524288 || approxRotSpeed > 786432)) {
                            obj.atRest = false;
                            obj.atRestFrames = 0;
                        }
                    }
                }
            }
        }
    }

    public void checkClawCollision() {
        ObjPlayer player = GameLogic.player;
        CollBody cb = player.collBodyClaw;
        if (player.grabbedObj == null) {
            this.numContacts = 0;
            CollRequest req = tempReq;
            req.set(1799, -1, player.uid);
            if (cb.collTestTileMap(req) && ((!req.deepContact || req.inSolidSpace) && (this.numContacts == 0 || this.contactPairs[0].fpContactDepth < req.fpContactDepth))) {
                this.numContacts = 1;
                CollContactPair pair = this.contactPairs[0];
                for (int k = 0; k < 2; k++) {
                    req.contacts[k].copyTo(pair.contacts[k]);
                }
                pair.objs[0] = null;
                pair.objs[1] = null;
                pair.fpContactDepth = req.fpContactDepth;
                pair.fpNormal[0] = req.fpHitNormal[0];
                pair.fpNormal[1] = req.fpHitNormal[1];
            }
            int cellMin = cb.primRough.pmin[0] >> 19;
            int cellMax = cb.primRough.pmax[0] >> 19;
            if (cellMin < 0) {
                cellMin = 0;
            } else if (cellMin > this.lastCell) {
                cellMin = this.lastCell;
            }
            if (cellMax < 0) {
                cellMax = 0;
            } else if (cellMax > this.lastCell) {
                cellMax = this.lastCell;
            }
            for (int i = cellMin; i <= cellMax; i++) {
                Vector v = this.vecCells[i];
                int n = v.size();
                for (int j = 0; j < n; j++) {
                    GameObj obj2 = (GameObj) v.elementAt(j);
                    if (obj2 != player) {
                        CollBody cb2 = obj2.collBody;
                        if (cb2 == null) {
                            obj2.printDebugText(true);
                        }
                        int obj2CellMin = cb2.primRough.pmin[0] >> 19;
                        int i2 = cb2.primRough.pmax[0] >> 19;
                        if ((i == cellMin || i == obj2CellMin) && ((obj2.collideType == 2 || obj2.objType == 8) && ((obj2.objClass != 3 || !((ObjInteractive) obj2).isAttachedSign()) && cb.collTest(req, cb2) && ((!req.deepContact || req.inSolidSpace) && (this.numContacts == 0 || this.contactPairs[0].fpContactDepth < req.fpContactDepth))))) {
                            this.numContacts = 1;
                            CollContactPair pair2 = this.contactPairs[0];
                            for (int k2 = 0; k2 < 2; k2++) {
                                req.contacts[k2].copyTo(pair2.contacts[k2]);
                            }
                            pair2.fpContactDepth = req.fpContactDepth;
                            pair2.objs[1] = obj2;
                            pair2.fpNormal[0] = req.fpHitNormal[0];
                            pair2.fpNormal[1] = req.fpHitNormal[1];
                        }
                    }
                }
            }
            for (int i3 = 0; i3 < this.numContacts; i3++) {
                CollContactPair pair3 = this.contactPairs[i3];
                if (0 != 0) {
                    player.grabbedObj.fpPos[0] = player.grabbedObj.fpPos[0] + ((int) ((((long) pair3.fpNormal[0]) * ((long) pair3.fpContactDepth)) >> 16));
                    player.grabbedObj.fpPos[1] = player.grabbedObj.fpPos[1] + ((int) ((((long) pair3.fpNormal[1]) * ((long) pair3.fpContactDepth)) >> 16));
                } else {
                    player.fpPosClaw[0] = player.fpPosClaw[0] + ((int) ((((long) pair3.fpNormal[0]) * ((long) pair3.fpContactDepth)) >> 16));
                    player.fpPosClaw[1] = player.fpPosClaw[1] + ((int) ((((long) pair3.fpNormal[1]) * ((long) pair3.fpContactDepth)) >> 16));
                    for (int j2 = 0; j2 < 2; j2++) {
                        CollContact c = pair3.contacts[j2];
                        for (int k3 = 0; k3 < c.numPoints; k3++) {
                            int dot = ((int) ((((long) c.fpNormal[0]) * ((long) player.fpVelClaw[0])) >> 16)) + ((int) ((((long) c.fpNormal[1]) * ((long) player.fpVelClaw[1])) >> 16));
                            tempPos[0] = (int) ((((long) c.fpNormal[0]) * ((long) dot)) >> 16);
                            tempPos[1] = (int) ((((long) c.fpNormal[1]) * ((long) dot)) >> 16);
                            tempPos[0] = player.fpVelClaw[0] - tempPos[0];
                            tempPos[1] = player.fpVelClaw[1] - tempPos[1];
                            player.checkImpactSparks(pair3.objs[1], c.fpPointSurface[k3], tempPos);
                        }
                    }
                }
            }
            if (this.numContacts > 0) {
                player.chainAffectedByCollision = true;
            }
        }
    }

    /* JADX WARN: Code duplicated, block: B:49:0x013b  */
    public int gatherObjectsInRange(GameObj[] outList, int[] fpScanPos, int fpScanRadius, int typeFlags) {
        int numFound;
        int maxObj = outList.length;
        int cell0 = (fpScanPos[0] - fpScanRadius) >> 19;
        int cell1 = (fpScanPos[0] + fpScanRadius) >> 19;
        if (cell0 < 0) {
            cell0 = 0;
        } else if (cell0 > this.lastCell) {
            cell0 = this.lastCell;
        }
        if (cell1 < 0) {
            cell1 = 0;
        } else if (cell1 > this.lastCell) {
            cell1 = this.lastCell;
        }
        int numFound2 = 0;
        int i = cell0;
        while (i <= cell1) {
            Vector v = this.vecCells[i];
            int n = v.size();
            int j = 0;
            int numFound3 = numFound2;
            while (j < n) {
                GameObj obj = (GameObj) v.elementAt(j);
                CollBody cb = obj.collBody;
                if (((1 << obj.objType) & typeFlags) == 0) {
                    numFound = numFound3;
                } else {
                    int objCellMin = cb.primRough.pmin[0] >> 19;
                    if (i == cell0 || i == objCellMin) {
                        int[] fpObjPos = cb.primRough.p0;
                        int fpApproxRadius = cb.primRough.r0 > cb.primRough.r1 ? cb.primRough.r0 : cb.primRough.r1;
                        int fpTotalRadius = fpApproxRadius + fpScanRadius;
                        tempPos[0] = fpObjPos[0] - fpScanPos[0];
                        tempPos[1] = fpObjPos[1] - fpScanPos[1];
                        if ((tempPos[0] < 0 ? -tempPos[0] : tempPos[0]) >= fpTotalRadius) {
                            numFound = numFound3;
                        } else {
                            if ((tempPos[1] < 0 ? -tempPos[1] : tempPos[1]) < fpTotalRadius) {
                                int r2 = (int) ((((long) fpTotalRadius) * ((long) fpTotalRadius)) >> 16);
                                if (VecMath.lensq2d(tempPos) >= r2) {
                                    numFound = numFound3;
                                } else if (numFound3 < maxObj) {
                                    numFound = numFound3 + 1;
                                    outList[numFound3] = obj;
                                } else {
                                    return maxObj;
                                }
                            } else {
                                numFound = numFound3;
                            }
                        }
                    } else {
                        numFound = numFound3;
                    }
                }
                j++;
                numFound3 = numFound;
            }
            i++;
            numFound2 = numFound3;
        }
        return numFound2;
    }

    public int gatherObjectsInAABB(GameObj[] outList, int[] scanMin, int[] scanMax, int typeFlags) {
        int numFound;
        int maxObj = outList.length;
        int cell0 = scanMin[0] >> 19;
        int cell1 = scanMax[0] >> 19;
        if (cell0 < 0) {
            cell0 = 0;
        } else if (cell0 > this.lastCell) {
            cell0 = this.lastCell;
        }
        if (cell1 < 0) {
            cell1 = 0;
        } else if (cell1 > this.lastCell) {
            cell1 = this.lastCell;
        }
        int numFound2 = 0;
        int i = cell0;
        while (i <= cell1) {
            Vector v = this.vecCells[i];
            int n = v.size();
            int j = 0;
            int numFound3 = numFound2;
            while (j < n) {
                GameObj obj = (GameObj) v.elementAt(j);
                CollBody cb = obj.collBody;
                if (((1 << obj.objType) & typeFlags) == 0) {
                    numFound = numFound3;
                } else {
                    int objCellMin = cb.primRough.pmin[0] >> 19;
                    if (i == cell0 || i == objCellMin) {
                        int[] objMin = cb.primRough.pmin;
                        int[] objMax = cb.primRough.pmax;
                        if (objMin[0] > scanMax[0] || objMin[1] > scanMax[1] || objMax[0] < scanMin[0]) {
                            numFound = numFound3;
                        } else if (objMax[1] < scanMin[1]) {
                            numFound = numFound3;
                        } else if (numFound3 < maxObj) {
                            numFound = numFound3 + 1;
                            outList[numFound3] = obj;
                        } else {
                            return maxObj;
                        }
                    } else {
                        numFound = numFound3;
                    }
                }
                j++;
                numFound3 = numFound;
            }
            i++;
            numFound2 = numFound3;
        }
        return numFound2;
    }

    public void checkTelefrag(GameObj obj, int typeFlags) {
        CollBody cb = obj.collBody;
        if (cb != null) {
            int cellMin = cb.primRough.pmin[0] >> 19;
            int cellMax = cb.primRough.pmax[0] >> 19;
            if (cellMin < 0) {
                cellMin = 0;
            } else if (cellMin > this.lastCell) {
                cellMin = this.lastCell;
            }
            if (cellMax < 0) {
                cellMax = 0;
            } else if (cellMax > this.lastCell) {
                cellMax = this.lastCell;
            }
            for (int i = cellMin; i <= cellMax; i++) {
                Vector v = this.vecCells[i];
                int j = 0;
                while (j < v.size()) {
                    GameObj obj2 = (GameObj) v.elementAt(j);
                    if (!obj2.deleted && ((1 << obj2.objType) & typeFlags) != 0) {
                        CollBody cb2 = obj2.collBody;
                        int obj2CellMin = cb2.primRough.pmin[0] >> 19;
                        int i2 = cb2.primRough.pmax[0] >> 19;
                        if (i == cellMin || i == obj2CellMin) {
                            CollRequest req = tempReq;
                            req.set(1536, typeFlags, -1);
                            if (cb.collTest(req, cb2)) {
                                obj2.forceCull();
                                j--;
                            }
                        }
                    }
                    j++;
                }
            }
        }
    }

    public void clearTempObjectRefs() {
        for (int i = 0; i < 80; i++) {
            this.contactPairs[i].objs[0] = null;
            this.contactPairs[i].objs[1] = null;
        }
        for (int i2 = 0; i2 < 80; i2++) {
            this.tempObjList[i2] = null;
        }
        for (int i3 = 0; i3 < 40; i3++) {
            GameObj.foundObjList[i3] = null;
        }
        CollBody.tempReq.hitObj = null;
        GameObj.tempReq.hitObj = null;
        TiledLevel.tempReq.hitObj = null;
        tempReq.hitObj = null;
        this.ghReq.hitObj = null;
    }

    public void saveObjectsFirstPass(DataOutputStream outputStream) {
        try {
            outputStream.writeInt(this.numSavedObjects);
            Vector v = this.vecObjectList;
            int n = v.size();
            int verifyIndex = 0;
            for (int i = 0; i < n; i++) {
                GameObj obj = (GameObj) v.elementAt(i);
                if (obj.allocIndex >= 0) {
                    outputStream.writeInt(obj.objClass);
                    verifyIndex++;
                }
            }
        } catch (Exception e) {
        }
    }

    public void loadObjectsFirstPass(DataInputStream inputStream) {
        try {
            this.numSavedObjects = inputStream.readInt();
            for (int i = 0; i < this.numSavedObjects; i++) {
                int classID = inputStream.readInt();
                if (i == 0) {
                    GameLogic gameLogic = game;
                    GameLogic.player.allocIndex = 0;
                } else {
                    GameObj obj = allocateGameObj(classID);
                    obj.allocIndex = i;
                }
            }
        } catch (Exception e) {
        }
    }

    public void saveState(DataOutputStream outputStream) {
        try {
            outputStream.writeInt(GameObj.nextUID);
            Vector v = this.vecObjectList;
            int n = v.size();
            int verifyIndex = 0;
            for (int i = 0; i < n; i++) {
                GameObj obj = (GameObj) v.elementAt(i);
                if (obj.allocIndex >= 0) {
                    obj.saveState(outputStream);
                    verifyIndex++;
                }
            }
        } catch (Exception e) {
        }
    }

    public void loadState(DataInputStream inputStream) {
        try {
            GameObj.nextUID = inputStream.readInt();
            Vector v = this.vecObjectList;
            for (int i = 0; i < this.numSavedObjects; i++) {
                GameObj obj = (GameObj) v.elementAt(i);
                obj.loadState(inputStream);
                if (insertLoadedObjToCollWorld) {
                    insertObjToCollWorld(obj);
                }
            }
        } catch (Exception e) {
        }
    }
}
