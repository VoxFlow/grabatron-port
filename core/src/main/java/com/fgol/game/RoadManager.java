package com.fgol.game;

import java.io.DataInputStream;
import java.io.DataOutputStream;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
class RoadManager {
    public static final int cMaxFloatingBridges = 4;
    public static final int cMaxRoads = 6;
    public static final int cfpRoadMinActiveTime = 131072;
    public static RoadManager instance = null;
    public int numFloatingBridges;
    public int numRoads;
    public boolean scanInRoad;
    public Spawner scanLeftSpawner;
    public boolean scanSectionL2R;
    public RoadSection[] roads = new RoadSection[6];
    public Bridge[] floatingBridges = new Bridge[4];

    public RoadManager() {
        instance = this;
        ObjMovingCar.roadManager = this;
        reset();
    }

    public void reset() {
        this.numRoads = 0;
        this.numFloatingBridges = 0;
    }

    public void resetLevel() {
        clearRoadArray();
    }

    private void clearRoadArray() {
        for (int i = 0; i < 6; i++) {
            this.roads[i] = null;
        }
        this.numRoads = 0;
        this.numFloatingBridges = 0;
    }

    public void initScan() {
        this.scanInRoad = false;
        this.scanLeftSpawner = null;
    }

    public void scan(Spawner s) {
        int id = s.id;
        if (id == 28 || id == 29 || id == 30) {
            if (!this.scanInRoad) {
                addFloatingBridgeSection(s);
            } else {
                RoadSection road = this.roads[this.numRoads - 1];
                road.addBridgeSegment(s);
            }
        }
        if (id == 21 || id == 22 || id == 23 || id == 24) {
            if (this.scanInRoad) {
                RoadSection road2 = this.roads[this.numRoads - 1];
                road2.finalize(this.scanLeftSpawner, s, this.scanSectionL2R);
                this.scanInRoad = false;
                this.scanLeftSpawner = null;
                return;
            }
            this.roads[this.numRoads] = new RoadSection();
            this.roads[this.numRoads].index = this.numRoads;
            this.numRoads++;
            this.scanInRoad = true;
            this.scanLeftSpawner = s;
            this.scanSectionL2R = id == 21;
        }
    }

    public void endScan() {
        int last = this.numRoads - 1;
        if (last >= 0) {
            this.roads[last].isArmyRoad = true;
        }
    }

    public void process() {
        int camX = TiledLevel.fpGameCameraX;
        int x0 = camX - 6291456;
        int x1 = camX + 6291456;
        for (int i = 0; i < this.numRoads; i++) {
            RoadSection road = this.roads[i];
            if (road.fpLeft > x1 || road.fpRight < x0) {
                if (road.active && road.fpActiveTime > 131072) {
                    road.deactivate();
                }
            } else if (!road.active) {
                road.activate();
            }
            if (road.active) {
                road.process();
            }
        }
        for (int i2 = 0; i2 < this.numFloatingBridges; i2++) {
            Bridge b = this.floatingBridges[i2];
            if (b.fpBoundsLeft > x1 || b.fpBoundsRight < x0) {
                if (b.active) {
                    b.deactivate();
                }
            } else if (!b.active) {
                b.activate();
            }
        }
    }

    public boolean isInRoadSection(int x) {
        return getRoadSection(x) != null;
    }

    public RoadSection getRoadSection(int x) {
        for (int i = 0; i < this.numRoads; i++) {
            RoadSection road = this.roads[i];
            if (x >= road.fpLeft && x <= road.fpRight) {
                return road;
            }
        }
        return null;
    }

    public Spawner findNearestTunnelEnd(int x, boolean dirRight) {
        if (dirRight) {
            for (int i = 0; i < this.numRoads; i++) {
                RoadSection road = this.roads[i];
                Spawner s = road.spawnerRight;
                if (s.fpPos[0] > x) {
                    return s;
                }
            }
            return null;
        }
        for (int i2 = this.numRoads - 1; i2 >= 0; i2--) {
            RoadSection road2 = this.roads[i2];
            Spawner s2 = road2.spawnerLeft;
            if (s2.fpPos[0] < x) {
                return s2;
            }
        }
        return null;
    }

    private void addFloatingBridgeSection(Spawner s) {
        boolean added = false;
        for (int i = 0; i < this.numFloatingBridges; i++) {
            if (this.floatingBridges[i].attemptToAddPart(s)) {
                added = true;
                break;
            }
        }
        if (!added) {
            this.floatingBridges[this.numFloatingBridges] = new Bridge();
            this.floatingBridges[this.numFloatingBridges].attemptToAddPart(s);
            this.numFloatingBridges++;
        }
    }

    /* REPAIR R3: one try block covers both loops in the bytecode (RoadManager.smali, saveState); jadx left the
       second loop outside it. */
    public void saveState(DataOutputStream outputStream) {
        try {
            for (int i = 0; i < this.numRoads; i++) {
                this.roads[i].saveState(outputStream);
            }
            for (int i = 0; i < this.numFloatingBridges; i++) {
                this.floatingBridges[i].saveState(outputStream);
            }
        } catch (Exception e) {
        }
    }

    /* REPAIR R4: one try block covers both loops in the bytecode (RoadManager.smali, loadState); jadx left the
       second loop outside it. */
    public void loadState(DataInputStream inputStream) {
        try {
            for (int i = 0; i < this.numRoads; i++) {
                this.roads[i].loadState(inputStream);
            }
            for (int i = 0; i < this.numFloatingBridges; i++) {
                this.floatingBridges[i].loadState(inputStream);
            }
        } catch (Exception e) {
        }
    }

    public RoadSection getRoadSectionByIndex(int idx) {
        if (idx < 0) {
            return null;
        }
        return this.roads[idx];
    }

    public int getRoadSectionIndex(RoadSection r) {
        if (r == null) {
            return -1;
        }
        return r.index;
    }
}
