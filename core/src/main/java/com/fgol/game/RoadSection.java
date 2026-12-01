package com.fgol.game;

import com.fgol.lib.sys.FixedPoint;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
class RoadSection {
    public static final int cMaxBridges = 3;
    public static final int cMaxVehiclesInit = 10;
    public static final int cMaxVehiclesRespawn = 6;
    public static final int cNumDestroyedForLongRespawn = 5;
    public static final int cfpBigRespawnTime = FixedPoint.stringToFP("75");
    public static final int cfpRespawnTimeMax = 327680;
    public static final int cfpRespawnTimeMin = 131072;
    public static final int cfpVehicleInitSpacingMax = 2097152;
    public static final int cfpVehicleInitSpacingMin = 1310720;
    public static final int cfpVehicleInitSpawnMargin = 524288;
    public static final int cfpVehicleInitSpawnOffsetY = -262144;
    public boolean active;
    public boolean dirRight;
    public int fpActiveTime;
    public int fpCentre;
    public int fpLeft;
    public int fpRespawnTimer;
    public int fpRight;
    public int fpWidth;
    public boolean isArmyRoad;
    public long lfpTimeLastActivated;
    public long lfpTimeLastDeactivated;
    public int numActive;
    public int numBridges;
    public int numDestroyed;
    public int numSleeping;
    public Spawner spawnerLeft;
    public Spawner spawnerRight;
    public int[] tempPos = new int[2];
    public int[] tempPos2 = new int[2];
    public Bridge[] bridges = new Bridge[3];
    public int index = -1;

    public RoadSection() {
        reset();
    }

    public void reset() {
        this.numBridges = 0;
        this.spawnerLeft = null;
        this.spawnerRight = null;
        this.active = false;
        this.fpActiveTime = 0;
        this.isArmyRoad = false;
        this.numActive = 0;
        this.numSleeping = 0;
        this.numDestroyed = 0;
        this.fpRespawnTimer = 0;
        this.lfpTimeLastActivated = 0L;
        this.lfpTimeLastDeactivated = 0L;
    }

    public void finalize(Spawner l, Spawner r, boolean l2r) {
        this.spawnerLeft = l;
        this.spawnerRight = r;
        this.dirRight = l2r;
        this.fpLeft = l.fpPos[0];
        this.fpRight = r.fpPos[0];
        this.fpCentre = (this.fpLeft + this.fpRight) >> 1;
        this.fpWidth = this.fpRight - this.fpLeft;
    }

    public void addBridgeSegment(Spawner s) {
        boolean added = false;
        for (int i = 0; i < this.numBridges; i++) {
            if (this.bridges[i].attemptToAddPart(s)) {
                added = true;
                break;
            }
        }
        if (!added) {
            this.bridges[this.numBridges] = new Bridge();
            this.bridges[this.numBridges].attemptToAddPart(s);
            this.numBridges++;
        }
    }

    public void process() {
        this.fpActiveTime += GameApp.fp_deltatime;
        updateSpawning();
    }

    public void activate() {
        this.active = true;
        this.fpActiveTime = 0;
        this.spawnerLeft.notifyAppear();
        this.spawnerRight.notifyAppear();
        for (int i = 0; i < this.numBridges; i++) {
            this.bridges[i].activate();
        }
        populateWithRandomTraffic();
        this.lfpTimeLastActivated = Spawner.manager.lfpTime;
    }

    public void deactivate() {
        this.active = false;
        this.fpActiveTime = 0;
        this.spawnerLeft.notifyDisappear();
        this.spawnerRight.notifyDisappear();
        for (int i = 0; i < this.numBridges; i++) {
            this.bridges[i].deactivate();
        }
        this.lfpTimeLastDeactivated = Spawner.manager.lfpTime;
    }

    public void populateWithRandomTraffic() {
        int maxSpawn;
        if (this.lfpTimeLastActivated == 0) {
            maxSpawn = 10;
        } else {
            if (this.numSleeping - this.numActive < 0) {
                maxSpawn = 0;
            } else {
                maxSpawn = this.numSleeping - this.numActive > 10 ? 10 : this.numSleeping - this.numActive;
            }
            this.numSleeping = 0;
            int dt = (int) (Spawner.manager.lfpTime - this.lfpTimeLastDeactivated);
            this.fpRespawnTimer -= dt;
            this.fpRespawnTimer = this.fpRespawnTimer > 0 ? this.fpRespawnTimer : 0;
        }
        int x0 = this.fpLeft + 524288;
        int x1 = this.fpRight - 524288;
        int spawnY = this.spawnerLeft.fpPos[1] - 262144;
        if (this.dirRight) {
            for (int x = x0; x <= x1 && this.numActive < maxSpawn; x += GameLogic.randRange(1310720, 2097152)) {
                boolean broken = false;
                for (int i = 0; i < this.numBridges; i++) {
                    Bridge b = this.bridges[i];
                    if (!b.isPassable() && x >= b.fpBoundsLeft) {
                        broken = true;
                        break;
                    }
                }
                if (!broken) {
                    this.tempPos[0] = x;
                    this.tempPos[1] = spawnY;
                    int carType = getRandomVehicleType();
                    ObjMovingCar.spawn(carType, this.tempPos, this.dirRight, null, this);
                    this.numActive++;
                } else {
                    return;
                }
            }
            return;
        }
        for (int x2 = x1; x2 >= x0 && this.numActive < maxSpawn; x2 -= GameLogic.randRange(1310720, 2097152)) {
            boolean broken2 = false;
            for (int i2 = 0; i2 < this.numBridges; i2++) {
                Bridge b2 = this.bridges[i2];
                if (!b2.isPassable() && x2 <= b2.fpBoundsRight) {
                    broken2 = true;
                    break;
                }
            }
            if (!broken2) {
                this.tempPos[0] = x2;
                this.tempPos[1] = spawnY;
                int carType2 = getRandomVehicleType();
                ObjMovingCar.spawn(carType2, this.tempPos, this.dirRight, null, this);
                this.numActive++;
            } else {
                return;
            }
        }
    }

    public void updateSpawning() {
        if (this.numActive < 6) {
            ObjTunnel t = (ObjTunnel) (this.dirRight ? this.spawnerLeft.lastSpawnedObj : this.spawnerRight.lastSpawnedObj);
            if (!t.isEntranceBlocked()) {
                this.fpRespawnTimer -= GameApp.fp_deltatime;
                if (this.fpRespawnTimer <= 0) {
                    int carType = getRandomVehicleType();
                    ObjMovingCar.spawn(carType, t.fpPos, this.dirRight, t, this);
                    this.numActive++;
                    if (this.numDestroyed >= 5) {
                        this.fpRespawnTimer = cfpBigRespawnTime;
                        this.numDestroyed = 0;
                    } else {
                        this.fpRespawnTimer = GameLogic.randRange(131072, 327680);
                    }
                }
            }
        }
    }

    public void notifyVehicleDeleted(ObjMovingCar car, boolean culling, boolean disappearing) {
        this.numActive--;
        if (!disappearing) {
            if (culling) {
                if (!this.active) {
                    this.numSleeping++;
                    return;
                }
                return;
            }
            this.numDestroyed++;
        }
    }

    public int getRandomVehicleType() {
        if (this.isArmyRoad) {
            switch (GameLogic.randRange(0, 2)) {
                case 0:
                    return 24;
                case 1:
                    return 25;
                case 2:
                    return 26;
                default:
                    return 2;
            }
        }
        switch (GameLogic.randRange(0, 5)) {
            case 0:
            default:
                return 2;
            case 1:
                return 28;
            case 2:
                return 29;
            case 3:
                return 30;
            case 4:
                return 31;
            case 5:
                return 7;
        }
    }

    /* MERGED from vineflower: bytecode fingerprint matches (tools/merge_methods.py) */
   public void saveState(DataOutputStream var1) throws IOException {
      byte var3 = 1;
      var1.writeInt(this.index);
      var1.writeInt(this.spawnerLeft.index);
      var1.writeInt(this.spawnerRight.index);
      byte var2;
      if (this.dirRight) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      var1.writeInt(this.numBridges);

      for (int var4 = 0; var4 < this.numBridges; var4++) {
         this.bridges[var4].saveState(var1);
      }

      var1.writeInt(this.fpLeft);
      var1.writeInt(this.fpRight);
      var1.writeInt(this.fpCentre);
      var1.writeInt(this.fpWidth);
      if (this.active) {
         var2 = 1;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      var1.writeInt(this.fpActiveTime);
      if (this.isArmyRoad) {
         var2 = var3;
      } else {
         var2 = 0;
      }

      var1.writeInt(var2);
      var1.writeInt(this.numActive);
      var1.writeInt(this.numSleeping);
      var1.writeInt(this.numDestroyed);
      var1.writeInt(this.fpRespawnTimer);
      var1.writeLong(this.lfpTimeLastActivated);
      var1.writeLong(this.lfpTimeLastDeactivated);
   }

    public void loadState(DataInputStream inputStream) throws IOException {
        this.index = inputStream.readInt();
        this.spawnerLeft = Spawner.manager.getSpawnerByIndex(inputStream.readInt());
        this.spawnerRight = Spawner.manager.getSpawnerByIndex(inputStream.readInt());
        this.dirRight = inputStream.readInt() != 0;
        this.numBridges = inputStream.readInt();
        for (int i = 0; i < this.numBridges; i++) {
            this.bridges[i].loadState(inputStream);
        }
        this.fpLeft = inputStream.readInt();
        this.fpRight = inputStream.readInt();
        this.fpCentre = inputStream.readInt();
        this.fpWidth = inputStream.readInt();
        this.active = inputStream.readInt() != 0;
        this.fpActiveTime = inputStream.readInt();
        this.isArmyRoad = inputStream.readInt() != 0;
        this.numActive = inputStream.readInt();
        this.numSleeping = inputStream.readInt();
        this.numDestroyed = inputStream.readInt();
        this.fpRespawnTimer = inputStream.readInt();
        this.lfpTimeLastActivated = inputStream.readLong();
        this.lfpTimeLastDeactivated = inputStream.readLong();
    }
}
