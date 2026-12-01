package com.fgol.game;

import com.fgol.lib.sys.FixedPoint;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.util.Vector;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class Mission {
    public static final int cfpGoalTimeLimitMultiplier = 81920;
    public static final int cfpMissionRestartDuration = FixedPoint.stringToFP("5");
    public static final int eActionAbduct = 1;
    public static final int eActionDamage = 2;
    public static final int eActionDestroy = 3;
    public static final int eActionKill = 0;
    public static final int eDetectGoalObj = 0;
    public static final int eDetectPlace = 2;
    public static final int eDetectThingInClawObj = 1;
    public static final int eEverything = -4;
    public static final int eMaxActions = 4;
    public static final int eMaxMissionTypes = 3;
    public static final int eMaxPlaces = 15;
    public static final int eMaxValidPlaces = 14;
    public static final int eMissionCompleted = 0;
    public static final int eMissionFailed = 1;
    public static final int eMissionNotStarted = 2;
    public static final int eMissionSpecial = 2;
    public static final int eMissionStarted = 3;
    public static final int eMissionStopped = 4;
    public static final int eMissionTarget = 0;
    public static final int eMissionTimed = 1;
    public static final int eNonPlace = 14;
    public static final int eNotApplicable = -1;
    public static final int ePlaceArea51 = 6;
    public static final int ePlaceArea51Bunker = 12;
    public static final int ePlaceCasino = 5;
    public static final int ePlaceCommercial = 1;
    public static final int ePlaceCommercial2 = 10;
    public static final int ePlaceCommercial3 = 11;
    public static final int ePlaceFarm = 2;
    public static final int ePlaceFreeway = 3;
    public static final int ePlaceFreeway2 = 7;
    public static final int ePlaceFreeway3 = 8;
    public static final int ePlaceFreeway4 = 9;
    public static final int ePlacePowerPlant = 0;
    public static final int ePlacePreArea51Buffer = 13;
    public static final int ePlaceTrailerPark = 4;
    public int mDetectTypes;
    public int mEnum;
    public boolean mFailOnDeath;
    public boolean mFailOnThingInClawDestruction;
    public int mGoalAction;
    public int mGoalNumber;
    public long mGoalObjSubClasses;
    public long mGoalObjSubClassesInClaw;
    public long mGoalObjSubTypes;
    public long mGoalObjSubTypesInClaw;
    public long mGoalObjTypes;
    public long mGoalObjTypesInClaw;
    public int mGoalPlace;
    public int[] mIndicatorAnimsets;
    public int mMinScoreRequired;
    public int mOpenFeintID;
    public int mPointsBase;
    public int mPriority;
    public int[][] mSpecificRegions;
    public int mSuccessCrystalNum;
    public int mSuccessCrystalType;
    public int mType;
    public int mfpGoalTimeLimit;
    public Vector spawnersOfInterest = null;
    private int[] pointsPos = new int[2];
    public int goalNumberCounter = 0;
    public int minGoalObjs = 0;
    public int fpGoalTimer = 0;
    public int fpGoalTicker = 0;
    public int numSecondsTaken = 0;
    public int status = 2;
    public int numTimesAttempted = 0;
    public int fpMissionRestartTimer = 0;

    public static int getCommercialFlags() {
        return 3074;
    }

    public static int getFreewaysFlags() {
        return 904;
    }

    public static int getAnywhereFlags() {
        int flags = 0;
        for (int i = 0; i < 15; i++) {
            flags |= 1 << i;
        }
        return flags;
    }

    public static int getAnywhereValidFlags() {
        int flags = 0;
        for (int i = 0; i < 14; i++) {
            flags |= 1 << i;
        }
        return flags;
    }

    public static final int getNeighbouringPlaces(int placeID) {
        switch (placeID) {
            case 0:
            case 4:
            case 5:
            case 9:
                return 16384;
            case 1:
                return 384;
            case 2:
                return 18432;
            case 3:
                return 19456;
            case 6:
                return 28672;
            case 7:
                return 16386;
            case 8:
                return 16386;
            case 10:
                return 16392;
            case 11:
                return 16388;
            case 12:
                return 24640;
            case 13:
                return 16448;
            default:
                return 0;
        }
    }

    public Mission(int missionEnum, int missionType, int priority, int goalAction, int goalNumber, long goalObjTypes, long goalObjClasses, long goalObjSubTypes, int goalTimeLimit, int goalPlace, long goalObjTypeInClaw, long goalObjSubClassInClaw, long goalObjSubTypeInClaw, boolean failOnThingInClawDeath, int detectTypes, int[][] specificRegions, int basePoints, boolean failOnDeath, int[] indicatorAnimsets, int minScoreRequired, int openFeintID, int successCrystalType, int successCrystalNum) {
        this.mEnum = missionEnum;
        this.mType = missionType;
        this.mPriority = priority;
        this.mGoalAction = goalAction;
        this.mGoalNumber = goalNumber;
        this.mGoalObjTypes = goalObjTypes;
        this.mGoalObjSubClasses = goalObjClasses;
        this.mGoalObjSubTypes = goalObjSubTypes;
        this.mfpGoalTimeLimit = (int) ((((long) goalTimeLimit) * 81920) >> 16);
        this.mGoalPlace = goalPlace;
        this.mGoalObjTypesInClaw = goalObjTypeInClaw;
        this.mGoalObjSubClassesInClaw = goalObjSubClassInClaw;
        this.mGoalObjSubTypesInClaw = goalObjSubTypeInClaw;
        this.mFailOnThingInClawDestruction = failOnThingInClawDeath;
        this.mDetectTypes = detectTypes;
        this.mSpecificRegions = specificRegions;
        this.mPointsBase = basePoints;
        this.mFailOnDeath = failOnDeath;
        this.mIndicatorAnimsets = indicatorAnimsets;
        this.mMinScoreRequired = minScoreRequired;
        this.mOpenFeintID = openFeintID;
        this.mSuccessCrystalType = successCrystalType;
        this.mSuccessCrystalNum = successCrystalNum;
    }

    public void reset() {
        this.goalNumberCounter = 0;
        this.minGoalObjs = 0;
        this.fpGoalTimer = 0;
        this.fpGoalTicker = 0;
        this.numSecondsTaken = 0;
        this.status = 2;
        this.numTimesAttempted = 0;
        this.spawnersOfInterest = new Vector();
        this.fpMissionRestartTimer = 0;
    }

    public void loadState(DataInputStream inputStream) {
        try {
            this.goalNumberCounter = inputStream.readInt();
            this.minGoalObjs = inputStream.readInt();
            this.fpGoalTimer = inputStream.readInt();
            this.fpGoalTicker = inputStream.readInt();
            this.numSecondsTaken = inputStream.readInt();
            this.status = inputStream.readInt();
            this.numTimesAttempted = inputStream.readInt();
            this.spawnersOfInterest.clear();
            int numSpawners = inputStream.readInt();
            for (int i = 0; i < numSpawners; i++) {
                Spawner s = Spawner.manager.getSpawnerByIndex(inputStream.readInt());
                this.spawnersOfInterest.add(s);
            }
            this.fpMissionRestartTimer = inputStream.readInt();
        } catch (Exception e) {
        }
    }

    public void saveState(DataOutputStream outputStream) {
        try {
            outputStream.writeInt(this.goalNumberCounter);
            outputStream.writeInt(this.minGoalObjs);
            outputStream.writeInt(this.fpGoalTimer);
            outputStream.writeInt(this.fpGoalTicker);
            outputStream.writeInt(this.numSecondsTaken);
            outputStream.writeInt(this.status);
            outputStream.writeInt(this.numTimesAttempted);
            outputStream.writeInt(this.spawnersOfInterest.size());
            for (int i = 0; i < this.spawnersOfInterest.size(); i++) {
                Spawner s = (Spawner) this.spawnersOfInterest.elementAt(i);
                outputStream.writeInt(Spawner.manager.getSpawnerIndex(s));
            }
            outputStream.writeInt(this.fpMissionRestartTimer);
        } catch (Exception e) {
        }
    }

    public void showInfo() {
        if (this.mIndicatorAnimsets != null) {
            GameScreen.showMissionInfo(this.mIndicatorAnimsets, this.mGoalAction, this.mfpGoalTimeLimit >> 16);
        }
    }

    public void start() {
        this.goalNumberCounter = 0;
        this.fpGoalTimer = 0;
        this.fpGoalTicker = 0;
        this.numSecondsTaken = 0;
        this.status = 3;
        MissionManager.get().displayMissionActivity("Mission: " + MissionManager.getName(this.mEnum));
        this.numTimesAttempted++;
        showInfo();
    }

    public void stopSuccess() {
        if (this.status != 0) {
            this.status = 0;
            int points = this.mPointsBase;
            int points2 = points / (1 << (this.numTimesAttempted - 1));
            int[] iArr = this.pointsPos;
            iArr[0] = iArr[0] + GameLogic.player.fpPos[0] + 1310720;
            this.pointsPos[1] = GameLogic.player.fpPos[1];
            if (!MissionManager.isSettingStartPoint) {
                GameLogic.player.awardPointsAndSpawnEnergyBall(points2, 0, this.pointsPos, false, false, true);
            }
            if (this.mEnum == 29) {
                PlaneManager.instance.shouldPlanesSpawn = false;
                if (!MissionManager.isSettingStartPoint) {
                    MissionManager.get().displayMissionActivity("MISSION ACCOMPLISHED - FIGHTER JETS DISABLED!");
                }
                SpawnerManager.setDeathZoneEnabled(2, false);
            } else if (!MissionManager.isSettingStartPoint) {
                MissionManager.get().displayMissionActivity("MISSION ACCOMPLISHED");
            }
            MissionManager.get().onMissionSuccess(this);
            this.spawnersOfInterest.clear();
            clearTempAbductablesAndKills();
        }
    }

    public void clearTempAbductablesAndKills() {
        if (this.mGoalAction == 1) {
            GameScreen.game.setForcedAbduction(this.mGoalObjSubClasses, false);
        } else {
            GameScreen.game.setForcedKill(this.mGoalObjSubClasses, this.mGoalObjSubTypes, false);
        }
    }

    public void stopFailure() {
        this.status = 1;
        MissionManager.get().displayMissionActivity("MISSION OVER");
        MissionManager.get().onMissionFailure(this);
        clearTempAbductablesAndKills();
    }

    public void stopWithoutPrejudice() {
        this.status = 4;
        MissionManager.get().onMissionStoppage(this);
        clearTempAbductablesAndKills();
        this.numTimesAttempted--;
    }

    public void onPlayerDeath() {
        if (this.mFailOnDeath) {
            this.status = 1;
            MissionManager.get().onMissionFailure(this);
            clearTempAbductablesAndKills();
        }
    }

    public void onPlaceChange() {
        this.status = 1;
        MissionManager.get().displayMissionActivity("LEFT MISSION AREA");
        MissionManager.get().onMissionFailure(this);
        clearTempAbductablesAndKills();
    }

    public boolean isMissionDoableHereAndNow() {
        if ((this.mGoalObjSubClasses & 256) != 0) {
            return true;
        }
        int currentPlace = MissionManager.get().currentPlace;
        boolean placeIsOk = isGoalPlace(currentPlace) && isInSpecificRegion(GameLogic.player.fpPos[0], GameLogic.player.fpPos[1]);
        boolean scoreIsOk = GameScreen.game.playerScore >= this.mMinScoreRequired;
        int minGoalObjsStillInLevel = 0;
        for (int i = 0; i < this.spawnersOfInterest.size(); i++) {
            Spawner s = (Spawner) this.spawnersOfInterest.elementAt(i);
            int[] spawnTable = SpawnerManager.spawnTable[s.id];
            int minSpawn = spawnTable[2];
            if (s.numSpawned == 0) {
                minGoalObjsStillInLevel += minSpawn;
            } else if (s.numSleeping > 0) {
                minGoalObjsStillInLevel += s.numSleeping;
            } else if (s.numActive > 0) {
                minGoalObjsStillInLevel += s.numActive;
            }
        }
        int numberToCheck = this.mGoalNumber == -4 ? this.minGoalObjs : this.mGoalNumber;
        int diff = minGoalObjsStillInLevel - numberToCheck;
        if (diff < 0 && this.mGoalAction != 1) {
            if (this.mGoalNumber == -4) {
                this.minGoalObjs = minGoalObjsStillInLevel;
            } else {
                this.mGoalNumber = minGoalObjsStillInLevel;
            }
        }
        return placeIsOk && scoreIsOk;
    }

    public String getProgressString() {
        return this.mGoalNumber != -4 ? "" + this.goalNumberCounter + " of " + this.mGoalNumber : "" + this.goalNumberCounter + " of " + this.minGoalObjs;
    }

    public void onGoalStep() {
        if (this.status == 3) {
            this.goalNumberCounter++;
        }
    }

    public boolean isGoalPlace(int placeID) {
        return (this.mGoalPlace & (1 << placeID)) != 0;
    }

    public boolean isInSpecificRegion(int fpPosX, int fpPosY) {
        if (this.mSpecificRegions == null) {
            return true;
        }
        for (int i = 0; i < this.mSpecificRegions.length; i++) {
            int[] currentRegion = this.mSpecificRegions[i];
            int xmin = currentRegion[0] == -1 ? 0 : currentRegion[0];
            int ymin = currentRegion[1] == -1 ? 0 : currentRegion[1];
            int xmax = currentRegion[2] == -1 ? TiledLevel.fpWorldMaxX : currentRegion[2];
            int ymax = currentRegion[3] == -1 ? TiledLevel.fpWorldMaxY : currentRegion[3];
            if (fpPosX >= xmin && fpPosY >= ymin && fpPosX <= xmax && fpPosY <= ymax) {
                return true;
            }
        }
        return false;
    }

    public void registerInterestInSpawner(Spawner s) {
        this.spawnersOfInterest.add(s);
    }

    public void revisitInterestInSpawners() {
        int i = 0;
        while (i < this.spawnersOfInterest.size()) {
            Spawner s = (Spawner) this.spawnersOfInterest.elementAt(i);
            int placeID = MissionManager.get().getPlaceFromPos(s.fpPos[0], s.fpPos[1]);
            if (isGoalPlace(placeID) && isInSpecificRegion(s.fpPos[0], s.fpPos[1])) {
                int[] spawnTable = SpawnerManager.spawnTable[s.id];
                int minSpawn = spawnTable[2];
                this.minGoalObjs += minSpawn;
                s.registerInterest(this);
                i++;
            } else {
                this.spawnersOfInterest.remove(i);
            }
        }
    }

    public void process() {
        if (this.status == 3) {
            if (this.mType == 1) {
                this.fpGoalTimer += GameApp.fp_deltatime;
                this.fpGoalTicker += GameApp.fp_deltatime;
                if (this.fpGoalTicker >= 65536) {
                    this.numSecondsTaken++;
                    int i = (this.mfpGoalTimeLimit >> 16) - this.numSecondsTaken;
                    this.fpGoalTicker = 0;
                }
            }
            check();
        }
    }

    public void checkForRestart() {
        if (this.mEnum != 27) {
            if (this.status == 1 || this.status == 4) {
                this.fpMissionRestartTimer += GameApp.fp_deltatime;
                int duration = cfpMissionRestartDuration;
                if (this.mEnum == 14 || this.mEnum == 15 || this.mEnum == 19) {
                    duration = FixedPoint.stringToFP("15");
                } else if (this.mEnum == 33 || this.mEnum == 32) {
                    duration = FixedPoint.stringToFP("120");
                } else if (this.mEnum == 31) {
                    duration = FixedPoint.stringToFP("60");
                } else if (this.mEnum == 11) {
                    duration = FixedPoint.stringToFP("30");
                } else if (this.mEnum == 13) {
                    duration = 0;
                }
                if (this.fpMissionRestartTimer >= duration) {
                    this.status = 2;
                    this.fpMissionRestartTimer = 0;
                }
            }
        }
    }

    public boolean checkIfObjIsOfInterest(GameObj obj) {
        int objPlace = MissionManager.get().getPlaceFromPos(obj.fpPos[0], obj.fpPos[1]);
        if (isGoalPlace(objPlace) && isInSpecificRegion(obj.fpPos[0], obj.fpPos[1])) {
            boolean objIsOfGoalInterest = isObjOfGoalInterest(obj);
            boolean objIsOfThingInClawInterest = isObjOfThingInClawInterest(obj);
            boolean objIsOfThingInClawInterest2 = objIsOfThingInClawInterest && this.mGoalObjTypesInClaw != -1;
            boolean objIsOfGoalInterest2 = objIsOfGoalInterest && (this.mDetectTypes & 1) != 0;
            boolean objIsOfThingInClawInterest3 = objIsOfThingInClawInterest2 && (this.mDetectTypes & 2) != 0;
            if (objIsOfGoalInterest2 || objIsOfThingInClawInterest3) {
                return true;
            }
        }
        return false;
    }

    public boolean checkIfPlayerInArea() {
        int[] playerPos = GameLogic.player.fpPos;
        int playerPlace = MissionManager.get().getPlaceFromPos(playerPos[0], playerPos[1]);
        return isGoalPlace(playerPlace) && isInSpecificRegion(playerPos[0], playerPos[1]);
    }

    public boolean isObjOfGoalInterest(GameObj obj) {
        return isObjOfInterest(this.mGoalObjTypes, this.mGoalObjSubClasses, this.mGoalObjSubTypes, obj);
    }

    public boolean isObjOfThingInClawInterest(GameObj obj) {
        return isObjOfInterest(this.mGoalObjTypesInClaw, this.mGoalObjSubClassesInClaw, this.mGoalObjSubTypesInClaw, obj);
    }

    public boolean isObjOfInterest(long typesOfInterest, long subClassesOfInterest, long subTypesOfInterest, int objType, int objSubClass, int objSubType) {
        if (typesOfInterest == -1) {
            return true;
        }
        if (((1L << objType) & typesOfInterest) == 0) {  // REPAIR R8: shl-long in the dex
            return false;
        }
        if (subClassesOfInterest == -1) {
            return true;
        }
        if (((1L << objSubClass) & subClassesOfInterest) == 0) {  // REPAIR R8: shl-long in the dex
            return false;
        }
        if (subTypesOfInterest != -1 && ((1L << objSubType) & subTypesOfInterest) == 0) {  // REPAIR R8: shl-long in the dex
            return false;
        }
        return true;
    }

    public boolean isObjOfInterest(long typesOfInterest, long subClassesOfInterest, long subTypesOfInterest, GameObj obj) {
        return isObjOfInterest(typesOfInterest, subClassesOfInterest, subTypesOfInterest, obj.objType, obj.objClass, obj.subType);
    }

    public boolean onAction(int actionType, GameObj actionObj, int actionPlace, boolean goalObjSubTypeHack) {
        boolean goalThingMatches;
        boolean thingInClawMatches;
        boolean goalActionPerformed = false;
        boolean placeMatches = false;
        if ((this.mGoalPlace & (1 << actionPlace)) != 0) {
            placeMatches = true;
        }
        GameObj grabbedObj = GameLogic.player.grabbedObj;
        if (this.mGoalAction == actionType) {
            goalActionPerformed = true;
        }
        if (!goalObjSubTypeHack) {
            goalThingMatches = isObjOfGoalInterest(actionObj);
        } else {
            boolean goalThingMatchesNonAbductable = isObjOfInterest(this.mGoalObjTypes, this.mGoalObjSubClasses, this.mGoalObjSubTypes, actionObj.objType, actionObj.objClass, 1);
            boolean goalThingMatchesAbductable = isObjOfInterest(this.mGoalObjTypes, this.mGoalObjSubClasses, this.mGoalObjSubTypes, actionObj.objType, actionObj.objClass, 2);
            goalThingMatches = goalThingMatchesNonAbductable || goalThingMatchesAbductable;
        }
        if (grabbedObj != null) {
            thingInClawMatches = isObjOfThingInClawInterest(grabbedObj);
        } else {
            thingInClawMatches = isObjOfInterest(this.mGoalObjTypesInClaw, this.mGoalObjSubClassesInClaw, this.mGoalObjSubTypesInClaw, actionObj.lastCollidedObjType, actionObj.lastCollidedObjSubClass, actionObj.lastCollidedObjSubType) || this.mGoalObjTypesInClaw == -1;
        }
        if (goalActionPerformed && goalThingMatches && thingInClawMatches) {
            if (this.status == 3) {
                if (placeMatches) {
                    onGoalStep();
                } else {
                    int neighbouringPlacesFlags = getNeighbouringPlaces(actionPlace);
                    if ((this.mGoalPlace & neighbouringPlacesFlags) != 0) {
                        onGoalStep();
                    }
                }
            } else if (this.status == 2 && placeMatches) {
                return true;
            }
        }
        return false;
    }

    public boolean isInterestedInSpawn(int spawnSubClass, int spawnSubType) {
        if (this.mGoalObjSubClasses == -1 || (this.mGoalObjSubClasses & (1L << spawnSubClass)) == 0) {  // REPAIR R8: shl-long in the dex
            return false;
        }
        if (this.mGoalObjSubTypes != -1 && (this.mGoalObjSubTypes & (1L << spawnSubType)) == 0) {  // REPAIR R8: shl-long in the dex
            return false;
        }
        return true;
    }

    public int getTotalNumGoals() {
        return this.mGoalNumber != -4 ? this.mGoalNumber : this.minGoalObjs;
    }

    public void check() {
        boolean numberOK;
        if (this.status == 3) {
            boolean timeOK = this.fpGoalTimer <= this.mfpGoalTimeLimit || this.mfpGoalTimeLimit == -1;
            if (this.mGoalNumber != -4) {
                numberOK = this.goalNumberCounter >= this.mGoalNumber;
            } else {
                numberOK = this.goalNumberCounter >= this.minGoalObjs;
            }
            if (timeOK && numberOK) {
                stopSuccess();
            } else if (!timeOK || numberOK) {
                stopFailure();
            }
        }
    }
}
