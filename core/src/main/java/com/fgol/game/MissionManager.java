package com.fgol.game;

import com.fgol.lib.sys.FixedPoint;
import com.fgol.platform.system.SoundBank;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.lang.reflect.Array;
import java.util.Vector;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class MissionManager {
    public static final int cMaxMissionsInStack = 3;
    public static final int cMaxMissionsPerPlace = 20;
    public static final int cSamDisplayInterval = 5;
    private static final int cfpWarningDisplayInterval = 327680;
    public static final int eAbductCivilians = 10;
    public static final int eAbductCommandos = 31;
    public static final int eAbductCows = 2;
    public static final int eAbductFarmers = 3;
    public static final int eAbductGoats = 30;
    public static final int eAbductHumans = 32;
    public static final int eAbductPigs = 7;
    public static final int eAbductPolicemen = 28;
    public static final int eAbductPresident = 40;
    public static final int eAbductRednecks = 21;
    public static final int eAbductScientists = 12;
    public static final int eAbductSoldiers = 24;
    public static final int eChopperTakeout = 36;
    public static final int eCrushPeopleWithDonut1 = 9;
    public static final int eCrushPeopleWithDonut2 = 16;
    public static final int eCrushPeopleWithSigns = 22;
    public static final int eDestroyArmyOutpost = 11;
    public static final int eDestroyBarns = 1;
    public static final int eDestroyCasinos = 23;
    public static final int eDestroyHangars = 26;
    public static final int eDestroyHouses1 = 5;
    public static final int eDestroyHouses2 = 17;
    public static final int eDestroyMilitaryVehicles = 19;
    public static final int eDestroyPoliceCars = 8;
    public static final int eDestroyPowerPlant = 13;
    public static final int eDestroyRadar = 29;
    public static final int eDestroyTrailers = 20;
    public static final int eDestroyWindmills = 4;
    public static final int eFindPowerclaw = 38;
    public static final int eFriendlyFire = 39;
    public static final int eKillFarmersWithTractor = 0;
    public static final int eKillPeople = 33;
    public static final int eLetMeIn = 34;
    public static final int eMissionBonusDuration = 2;
    public static final int eMissionBonusPointsMult = 1;
    public static final int eMissionBonusPowerupType = 3;
    public static final int eMissionBonusTriggeredAfter = 0;
    public static final int eNumMissions = 41;
    public static final int ePoliticianPickup = 35;
    public static final int eRescueComrades = 27;
    public static final int eSquishSheepWithHaybails = 6;
    public static final int eWillItBlend = 37;
    public static final int eWreckBridges = 18;
    public static final int eWreckCars1 = 14;
    public static final int eWreckCars2 = 15;
    public static final int eWreckTanks = 25;
    public int activeMissionIndex;
    private static MissionManager instance = null;
    private static int[] animsetFarmers = {31, 75};
    private static int[] animsetBarn = {67};
    private static int[] animsetCow = {71};
    private static int[] animsetWindmill = {68};
    private static int[] animsetHouse1 = {4};
    private static int[] animsetSheep = {72};
    private static int[] animsetPig = {73};
    private static int[] animsetPoliceCar = {12};
    private static int[] animsetCivilian = {3};
    private static int[] animsetArmy = {97, 98, 106, 41};
    private static int[] animsetScientist = {79};
    private static int[] animsetPowerPlant = {94, 93};
    private static int[] animsetCars = {7};
    private static int[] animsetBridges = {37};
    private static int[] animsetMilitaryVehicles = {97, 98, 99};
    private static int[] animsetTrailers = {47, 48, 49};
    private static int[] animsetRednecks = {80, 81};
    private static int[] animsetCasinos = {58, 59};
    private static int[] animsetSoldier = {34};
    private static int[] animsetTank = {13};
    private static int[] animsetHangar = {44};
    private static int[] animsetAlien = {144};
    private static int[] animsetCop = {35};
    private static int[] animsetGoat = {70};
    private static int[] animsetKempy = {74};
    private static int[] animsetPresident = {147};
    private static int[][] areaHouses = {new int[]{180224000, -1, 198705152, -1}};
    private static int[][] areaCivilians = {new int[]{414842880, -1, 436862976, -1}, new int[]{133693440, -1, 184811520, -1}};
    private static int[][] areaRadar = {new int[]{859904278, -1, 881664720, -1}};
    private static int[][] areaGoats = {new int[]{590479360, -1, 603848704, -1}};
    private static int[][] areaPowerClaw = {new int[]{217579520, -1, 241434624, -1}};
    private static int[][] areaMilitaryOutpost = {new int[]{88866816, 6881280, -1, -1}};
    private static int[] animsetArrayOfAllPeople = {3, 80, 31, 35, 34, 74};
    public static final String[] missionNames = {"KILL FARMERS WITH TRACTOR", "DESTROY THE BARNS", "ABDUCT COWS", "ABDUCT FARMERS", "DESTROY WINDMILLS", "DESTROY HOUSES", "SQUISH SHEEP WITH HAY BAILS", "ABDUCT PIGS", "DESTROY POLICE CARS", "CRUSH PEOPLE WITH DONUT", "ABDUCT CIVILIANS", "DESTROY ARMY OUTPOST", "ABDUCT SCIENTISTS", "DESTROY THE POWER PLANT", "WRECK CARS", "WRECK CARS", "CRUSH PEOPLE WITH DONUT", "DESTROY HOUSES", "WRECK BRIDGES", "DESTROY MILITARY VEHICLES", "DESTROY THE TRAILERS", "ABDUCT REDNECKS", "CRUSH PEOPLE WITH SIGNS", "DESTROY THE CASINOS", "ABDUCT SOLDIERS", "WRECK TANKS", "DESTROY THE HANGARS", "RESCUE YOUR COMRADES", "ABDUCT THE POLICEMEN", "DESTROY THE RADAR", "ABDUCT GOATS", "ABDUCT COMMANDOS", "ABDUCT HUMANS", "KILL PEOPLE", "LET ME IN!", "POLITICIAN PICKUP", "CHOPPER TAKEOUT", "WILL IT BLEND?", "FIND THE POWER CLAW", "FRIENDLY FIRE", "ABDUCT THE PRESIDENT"};
    public static final int[][] cMissionBonusTable = {new int[]{3, 2, 655360, 2}, new int[]{6, 3, 655360, 2}, new int[]{9, 4, 655360, 2}, new int[]{12, 5, 655360, 2}, new int[]{15, 6, 655360, 2}, new int[]{18, 7, 655360, 2}, new int[]{21, 8, 655360, 2}, new int[]{24, 9, 655360, 2}, new int[]{27, 10, 655360, 2}};
    public static boolean isSettingStartPoint = false;
    public Mission[] mMissions = new Mission[41];
    public int[][] cfpAreasTopLeftBottomRight = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, 14, 4);
    public int[] numMissionsInPlace = new int[15];
    public Mission[][] missionsInPlace = (Mission[][]) Array.newInstance((Class<?>) Mission.class, 15, 20);
    public Mission[] missionsAvailable = new Mission[3];
    public int[] missionsAvailableIndices = new int[3];
    public int currentPlace = -1;
    public int previousPlace = -1;
    public int numMissionsCompleted = 0;
    public int missionBonusMultiplier = 1;
    public int fpMissionBonusTimer = 0;
    public int cfpBrownoutSAMSPowerDownTime = FixedPoint.stringToFP("300");
    public int fpBrownoutSAMSPowerDownTimer = 0;
    private int last_sam_time = -1;
    private int lastSamDisplayTime = 0;
    public boolean shouldCheckSAMSTimer = false;
    public boolean isDisplayingDeathZoneWarning = false;
    private int fpWarningDisplayTimer = 0;

    public static MissionManager get() {
        if (instance == null) {
            instance = new MissionManager();
        }
        return instance;
    }

    private MissionManager() {
        this.mMissions[0] = new Mission(0, 1, 1, 0, 5, 4L, 512L, -1L, FixedPoint.stringToFP("30"), 4, 16L, 8L, 131072L, true, 2, (int[][]) null, 2500, true, animsetFarmers, 0, 1207952, 2, 1);
        this.mMissions[1] = new Mission(1, 1, 1, 3, 3, 8L, 4L, 131072L, 1966080, 4, -1L, -1L, -1L, false, 1, (int[][]) null, 2750, true, animsetBarn, 0, 1207962, 2, 2);
        this.mMissions[2] = new Mission(2, 1, 1, 1, 8, 4L, 524288L, 2L, FixedPoint.stringToFP("30"), 4, -1L, -1L, -1L, false, 1, (int[][]) null, 2500, true, animsetCow, 0, 1207972, 2, 1);
        this.mMissions[3] = new Mission(3, 1, 1, 1, 6, 4L, 512L, 2L, 1966080, 4, -1L, -1L, -1L, false, 1, (int[][]) null, 2750, true, animsetFarmers, 0, 1207982, 2, 1);
        this.mMissions[4] = new Mission(4, 1, 1, 3, 2, 8L, 4L, 262144L, FixedPoint.stringToFP("30"), 4, -1L, -1L, -1L, false, 1, (int[][]) null, 3250, true, animsetWindmill, 0, 1207992, 2, 1);
        this.mMissions[5] = new Mission(5, 1, 1, 3, 3, 8L, 4L, 50331681L, 1966080, 4, -1L, -1L, -1L, false, 1, areaHouses, 5000, true, animsetHouse1, 0, 1208002, 2, 2);
        this.mMissions[6] = new Mission(6, 1, 1, 0, 5, 4L, 1048576L, -1L, 1966080, 4, 16L, 8L, 65536L, false, 2, (int[][]) null, 3500, true, animsetSheep, 0, 1208012, 2, 1);
        this.mMissions[7] = new Mission(7, 1, 1, 1, 8, 4L, 2097152L, 2L, FixedPoint.stringToFP("30"), 4, -1L, -1L, -1L, false, 1, (int[][]) null, 2500, true, animsetPig, 0, 1208022, 2, 1);
        this.mMissions[8] = new Mission(8, 1, 1, 3, 4, 16L, 8L, 128L, 1310720, 4, -1L, -1L, -1L, false, 1, (int[][]) null, 5000, true, animsetPoliceCar, 0, 1208032, 2, 1);
        this.mMissions[9] = new Mission(9, 1, 1, 0, 15, 4L, GameObj.getHumanFlags(), -1L, 1638400, 2048, 16L, 8L, 4294967296L, true, 2, (int[][]) null, 7500, true, animsetArrayOfAllPeople, 0, 1208042, 2, 2);
        this.mMissions[10] = new Mission(10, 1, 1, 1, 6, 4L, 2L, 2L, 1638400, 18436, -1L, -1L, -1L, false, 1, areaCivilians, 5000, true, animsetCivilian, 0, 1208052, 2, 1);
        this.mMissions[11] = new Mission(11, 1, 2, 3, -4, 24L, 268435468L, 1191182592L, FixedPoint.stringToFP("45"), 1024, -1L, -1L, -1L, false, 1, areaMilitaryOutpost, 15000, false, animsetArmy, 0, 1208062, 3, 1);
        this.mMissions[12] = new Mission(12, 1, 1, 1, 3, 4L, 8388608L, 2L, 1966080, 65, -1L, -1L, -1L, false, 1, (int[][]) null, 10000, true, animsetScientist, 0, 1208072, 2, 1);
        this.mMissions[13] = new Mission(13, 1, 3, 3, -4, 8L, 4L, 1006632960L, FixedPoint.stringToFP("90"), 1, -1L, -1L, -1L, false, 5, (int[][]) null, 25000, false, animsetPowerPlant, 0, 1208082, 3, 1);
        this.mMissions[14] = new Mission(14, 1, 1, 3, 6, 16L, 256L, -1L, 1966080, 8, -1L, -1L, -1L, false, 1, (int[][]) null, 5000, true, animsetCars, 0, 1208092, 2, 2);
        this.mMissions[15] = new Mission(15, 1, 1, 3, 6, 16L, 256L, -1L, 1966080, 128, -1L, -1L, -1L, false, 1, (int[][]) null, 7500, true, animsetCars, 0, 1208102, 2, 2);
        this.mMissions[16] = new Mission(16, 1, 1, 0, 10, 4L, GameObj.getHumanFlags(), -1L, 1966080, 2, 16L, 8L, 4294967296L, true, 2, (int[][]) null, 7500, true, animsetArrayOfAllPeople, 0, 1208112, 2, 2);
        this.mMissions[17] = new Mission(17, 1, 1, 3, 5, 8L, 4L, 50331681L, 1966080, 2, -1L, -1L, -1L, false, 1, (int[][]) null, 10000, true, animsetHouse1, 0, 1363742, 2, 2);
        this.mMissions[18] = new Mission(18, 1, 1, 3, -4, 32L, 32768L, 4L, 1966080, 256, -1L, -1L, -1L, false, 1, (int[][]) null, 10000, true, animsetBridges, 0, 1363762, 2, 2);
        this.mMissions[19] = new Mission(19, 1, 1, 3, 8, 16L, 256L, 117440512L, 1966080, 512, -1L, -1L, -1L, false, 1, (int[][]) null, 10000, true, animsetMilitaryVehicles, 0, 1363772, 2, 2);
        this.mMissions[20] = new Mission(20, 1, 1, 3, -4, 16L, 8L, 3584L, FixedPoint.stringToFP("35"), 16, -1L, -1L, -1L, false, 1, (int[][]) null, 7500, true, animsetTrailers, 0, 1363782, 2, 2);
        this.mMissions[21] = new Mission(21, 1, 1, 1, 8, 4L, 33554432L, 2L, FixedPoint.stringToFP("30"), 16, -1L, -1L, -1L, false, 1, (int[][]) null, 7500, true, animsetRednecks, 0, 1363792, 2, 1);
        this.mMissions[22] = new Mission(22, 1, 1, 0, 25, 4L, GameObj.getHumanFlags(), -1L, FixedPoint.stringToFP("30"), 32, 16L, 8L, ObjInteractive.getSignFlags(0L), false, 2, (int[][]) null, 10000, true, animsetArrayOfAllPeople, 0, 1363802, 2, 2);
        this.mMissions[23] = new Mission(23, 1, 1, 3, -4, 8L, 4L, 49152L, FixedPoint.stringToFP("45"), 32, -1L, -1L, -1L, false, 1, (int[][]) null, 10000, true, animsetCasinos, 0, 1363812, 3, 1);
        this.mMissions[24] = new Mission(24, 1, 1, 1, 6, 4L, 4096L, 2L, 1966080, 8192, -1L, -1L, -1L, false, 1, (int[][]) null, 15000, true, animsetSoldier, 0, 1363832, 2, 2);
        this.mMissions[25] = new Mission(25, 1, 1, 3, 5, 16L, 16384L, 8589934848L, FixedPoint.stringToFP("30"), 8192, -1L, -1L, -1L, false, 1, (int[][]) null, 15000, true, animsetTank, 0, 1363842, 3, 1);
        this.mMissions[26] = new Mission(26, 1, 2, 3, -4, 8L, 4L, 2048L, FixedPoint.stringToFP("90"), 64, -1L, -1L, -1L, false, 5, (int[][]) null, 35000, false, animsetHangar, 0, 1363852, 3, 2);
        this.mMissions[27] = new Mission(27, 1, 3, 1, 5, 4L, 8589934592L, 2L, FixedPoint.stringToFP("240"), 4096, -1L, -1L, -1L, false, 1, (int[][]) null, 100000, false, animsetAlien, 0, 1363862, 3, 1);
        this.mMissions[28] = new Mission(28, 1, 1, 1, 5, 4L, 8192L, 2L, 1966080, 4, -1L, -1L, -1L, false, 1, (int[][]) null, 3500, true, animsetCop, 0, 1363872, 2, 1);
        this.mMissions[29] = new Mission(29, 1, 3, 3, 1, 8L, 4L, 512L, FixedPoint.stringToFP("45"), 16384, -1L, -1L, -1L, false, 5, areaRadar, 35000, false, null, 0, 1363882, 3, 1);
        this.mMissions[30] = new Mission(30, 1, 1, 1, 6, 4L, 262144L, 2L, 1966080, 16384, -1L, -1L, -1L, false, 1, areaGoats, 6500, false, animsetGoat, 0, 1363892, 2, 1);
        this.mMissions[31] = new Mission(31, 1, 1, 1, 10, 4L, 4194304L, 2L, FixedPoint.stringToFP("60"), (int) GameObj.getFlagAllTypesExcept(15, 4096L), -1L, -1L, -1L, false, 1, (int[][]) null, 50000, false, animsetKempy, 1000000, 1363902, 3, 1);
        this.mMissions[32] = new Mission(32, 1, 1, 1, 50, 4L, GameObj.getHumanFlags(), 2L, FixedPoint.stringToFP("180"), (int) GameObj.getFlagAllTypesExcept(15, 4096L), -1L, -1L, -1L, false, 1, (int[][]) null, 75000, false, animsetArrayOfAllPeople, 1400000, 1363912, 3, 5);
        this.mMissions[33] = new Mission(33, 1, 1, 0, 50, 4L, GameObj.getHumanFlags(), -1L, FixedPoint.stringToFP("90"), (int) GameObj.getFlagAllTypesExcept(15, 4096L), -1L, -1L, -1L, false, 1, (int[][]) null, 25000, false, animsetArrayOfAllPeople, 1200000, 1363922, 3, 5);
        this.mMissions[34] = new Mission(34, 1, 1, -1, 0, -1L, -1L, -1L, 3932160, 4096, -1L, -1L, -1L, false, 4, (int[][]) null, 5000, true, null, 0, 1363962, 2, 1);
        this.mMissions[35] = new Mission(35, 1, 1, 1, 1, 4L, 131072L, -1L, 3932160, 4160, -1L, -1L, -1L, false, 1, (int[][]) null, 10000, true, null, 0, 1363982, 2, 1);
        this.mMissions[36] = new Mission(36, 1, 1, 3, -4, 256L, 134217728L, -1L, 3932160, 8256, -1L, -1L, -1L, false, 1, (int[][]) null, 0, true, null, 0, 1364002, 2, 1);
        this.mMissions[37] = new Mission(37, 1, 1, 0, 1, 4L, GameObj.getHumanFlags(), -1L, 3932160, Mission.getAnywhereFlags(), 256L, -1L, -1L, false, 2, (int[][]) null, 3000, true, null, 0, 1364012, 2, 1);
        this.mMissions[38] = new Mission(38, 1, 1, 0, 1, 32L, 16777216L, 32L, 3932160, 4, -1L, -1L, -1L, false, 5, areaPowerClaw, 1000, true, null, 0, 1364032, 2, 1);
        this.mMissions[39] = new Mission(39, 1, 1, 3, 1, 8L, 4L, -1L, 3932160, 4, 64L, 67109888L, -1L, false, 1, (int[][]) null, 5000, true, null, 0, 1364052, 2, 1);
        this.mMissions[40] = new Mission(40, 1, 3, 1, 1, 4L, 34359738368L, 2L, FixedPoint.stringToFP("240"), 4096, -1L, -1L, -1L, false, 1, (int[][]) null, 100000, false, animsetPresident, 0, 1375412, 2, 1);
    }

    public void reset() {
        for (int i = 0; i < 14; i++) {
            for (int j = 0; j < 4; j++) {
                this.cfpAreasTopLeftBottomRight[i][j] = 0;
            }
        }
        for (int i2 = 0; i2 < 15; i2++) {
            this.missionsInPlace[i2] = new Mission[20];
        }
        for (int i3 = 0; i3 < 15; i3++) {
            this.numMissionsInPlace[i3] = 0;
        }
        for (int i4 = 0; i4 < this.mMissions.length; i4++) {
            this.mMissions[i4].reset();
            for (int j2 = 0; j2 < 15; j2++) {
                if (this.mMissions[i4].isGoalPlace(j2)) {
                    Mission[] missionArr = this.missionsInPlace[j2];
                    int[] iArr = this.numMissionsInPlace;
                    int i5 = iArr[j2];
                    iArr[j2] = i5 + 1;
                    missionArr[i5] = this.mMissions[i4];
                }
            }
        }
        for (int i6 = 0; i6 < this.missionsAvailable.length; i6++) {
            this.missionsAvailable[i6] = null;
            this.missionsAvailableIndices[i6] = -1;
        }
        this.activeMissionIndex = -1;
        this.currentPlace = -1;
        this.previousPlace = -1;
        this.numMissionsCompleted = 0;
        this.missionBonusMultiplier = 1;
        this.fpMissionBonusTimer = 0;
        this.fpBrownoutSAMSPowerDownTimer = 0;
        this.last_sam_time = -1;
        this.lastSamDisplayTime = 0;
        this.shouldCheckSAMSTimer = false;
        GameScreen.hideMissionInfo();
    }

    public void loadState(DataInputStream inputStream) {
        try {
            int size = inputStream.readInt();
            for (int i = 0; i < size; i++) {
                this.mMissions[i].loadState(inputStream);
            }
            for (int i2 = 0; i2 < 14; i2++) {
                for (int j = 0; j < 4; j++) {
                    this.cfpAreasTopLeftBottomRight[i2][j] = inputStream.readInt();
                }
            }
            for (int i3 = 0; i3 < 15; i3++) {
                this.numMissionsInPlace[i3] = 0;
            }
            for (int i4 = 0; i4 < this.mMissions.length; i4++) {
                for (int j2 = 0; j2 < 15; j2++) {
                    if (this.mMissions[i4].isGoalPlace(j2)) {
                        Mission[] missionArr = this.missionsInPlace[j2];
                        int[] iArr = this.numMissionsInPlace;
                        int i5 = iArr[j2];
                        iArr[j2] = i5 + 1;
                        missionArr[i5] = this.mMissions[i4];
                    }
                }
            }
            GameApp.inputStreamReadIntArray(inputStream, this.missionsAvailableIndices);
            for (int i6 = 0; i6 < 3; i6++) {
                int missionEnum = this.missionsAvailableIndices[i6];
                if (missionEnum != -1) {
                    this.missionsAvailable[i6] = getMissionByEnum(missionEnum);
                } else {
                    this.missionsAvailable[i6] = null;
                }
            }
            this.activeMissionIndex = inputStream.readInt();
            if (this.activeMissionIndex != -1) {
                Mission activeMission = this.missionsAvailable[this.activeMissionIndex];
                activeMission.showInfo();
            }
            this.currentPlace = inputStream.readInt();
            this.previousPlace = inputStream.readInt();
            this.numMissionsCompleted = inputStream.readInt();
            this.missionBonusMultiplier = inputStream.readInt();
            this.fpMissionBonusTimer = inputStream.readInt();
            this.fpBrownoutSAMSPowerDownTimer = inputStream.readInt();
            this.shouldCheckSAMSTimer = inputStream.readBoolean();
            AbducteeManager.get().loadState(inputStream);
        } catch (Exception e) {
        }
    }

    public void saveState(DataOutputStream outputStream) {
        try {
            outputStream.writeInt(this.mMissions.length);
            for (int i = 0; i < this.mMissions.length; i++) {
                this.mMissions[i].saveState(outputStream);
            }
            for (int i2 = 0; i2 < 14; i2++) {
                for (int j = 0; j < 4; j++) {
                    outputStream.writeInt(this.cfpAreasTopLeftBottomRight[i2][j]);
                }
            }
            for (int i3 = 0; i3 < 3; i3++) {
                if (this.missionsAvailable[i3] != null) {
                    this.missionsAvailableIndices[i3] = this.missionsAvailable[i3].mEnum;
                } else {
                    this.missionsAvailableIndices[i3] = -1;
                }
            }
            GameApp.outputStreamWriteIntArray(outputStream, this.missionsAvailableIndices);
            outputStream.writeInt(this.activeMissionIndex);
            outputStream.writeInt(this.currentPlace);
            outputStream.writeInt(this.previousPlace);
            outputStream.writeInt(this.numMissionsCompleted);
            outputStream.writeInt(this.missionBonusMultiplier);
            outputStream.writeInt(this.fpMissionBonusTimer);
            outputStream.writeInt(this.fpBrownoutSAMSPowerDownTimer);
            outputStream.writeBoolean(this.shouldCheckSAMSTimer);
            AbducteeManager.get().saveState(outputStream);
        } catch (Exception e) {
        }
    }

    public void initAchState() {
        for (int i = 0; i < this.mMissions.length; i++) {
            this.mMissions[i].status = 2;
        }
        initOpenFeintAchs();
    }

    public void initOpenFeintAchs() {
    }

    public void loadAchState(DataInputStream inputStream) {
        try {
            int numLoad = inputStream.readInt();
            if (numLoad >= 41) {
                numLoad = 41;
            }
            for (int i = 0; i < 41; i++) {
                this.mMissions[i].status = 2;
            }
            for (int i2 = 0; i2 < numLoad; i2++) {
                this.mMissions[i2].status = inputStream.readInt();
            }
            initOpenFeintAchs();
        } catch (Exception e) {
        }
    }

    public void saveAchState(DataOutputStream outputStream) {
        try {
            outputStream.writeInt(41);
            for (int i = 0; i < 41; i++) {
                outputStream.writeInt(this.mMissions[i].status);
            }
        } catch (Exception e) {
        }
    }

    public void displayMissionActivity(String text) {
        GameApp.gameScreen.addMissionMessage(text, -16732217, false);
    }

    public static String getName(int missionEnum) {
        return missionNames[missionEnum];
    }

    public void displayMissionProgress() {
        if (this.activeMissionIndex != -1 && this.missionsAvailable[this.activeMissionIndex] != null) {
            if (this.missionsAvailable[this.activeMissionIndex].mType == 1) {
                int goalTimer = this.missionsAvailable[this.activeMissionIndex].fpGoalTimer >> 16;
                int goalLimit = this.missionsAvailable[this.activeMissionIndex].mfpGoalTimeLimit >> 16;
                GameScreen.updateMissionTime(goalLimit - goalTimer);
            }
            GameScreen.updateMissionProgress(this.missionsAvailable[this.activeMissionIndex].goalNumberCounter, this.missionsAvailable[this.activeMissionIndex].getTotalNumGoals());
        }
    }

    public int checkAvailableMissionsFor(Mission m) {
        for (int i = 0; i < this.missionsAvailable.length; i++) {
            if (this.missionsAvailable[i] == m) {
                return i;
            }
        }
        return -1;
    }

    public int getPlaceFromPos(int fpPosX, int fpPosY) {
        for (int i = 0; i < 14; i++) {
            if (fpPosX >= this.cfpAreasTopLeftBottomRight[i][0] && fpPosY >= this.cfpAreasTopLeftBottomRight[i][1] && fpPosX <= this.cfpAreasTopLeftBottomRight[i][2] && fpPosY <= this.cfpAreasTopLeftBottomRight[i][3]) {
                return i;
            }
        }
        return 14;
    }

    public Mission getMissionByEnum(int missionEnum) {
        return this.mMissions[missionEnum];
    }

    public boolean grantMission(int missionEnum) {
        Mission m = getMissionByEnum(missionEnum);
        if (m == null) {
            return false;
        }
        m.numTimesAttempted++;
        m.stopSuccess();
        return true;
    }

    public Mission getActiveMission() {
        if (this.activeMissionIndex != -1) {
            return this.missionsAvailable[this.activeMissionIndex];
        }
        return null;
    }

    public void checkToFillAvailableMissions() {
        if (this.currentPlace != -1) {
            Mission[] missions = this.missionsInPlace[this.currentPlace];
            int freeIndex = checkAvailableMissionsFor(null);
            boolean filledAllSlots = freeIndex == -1;
            if (!filledAllSlots) {
                for (int i = 0; i < missions.length; i++) {
                    boolean filledASlot = false;
                    if (missions[i] != null && missions[i].status == 2) {
                        int fillIndex = tryGetFilledMissionIndex(missions[i], freeIndex);
                        if (fillIndex != -1 && checkAvailableMissionsFor(missions[i]) == -1 && missions[i].isMissionDoableHereAndNow() && missions[i].checkIfPlayerInArea()) {
                            Vector v = GameLogic.world.vecObjectList;
                            int n = v.size();
                            for (int j = 0; j < n; j++) {
                                GameObj obj = (GameObj) v.elementAt(j);
                                if (!obj.deleted && !obj.hidden && missions[i].checkIfObjIsOfInterest(obj)) {
                                    forceToFillMission(missions[i], freeIndex);
                                    freeIndex = checkAvailableMissionsFor(null);
                                    filledAllSlots = freeIndex == -1;
                                    filledASlot = true;
                                    break;
                                }
                            }
                            if (!filledAllSlots) {
                                if (filledASlot) {
                                    continue;
                                } else {
                                    Mission m = missions[i];
                                    if ((m.mDetectTypes & 4) != 0 && m.isGoalPlace(this.currentPlace) && m.isInSpecificRegion(GameLogic.player.fpPos[0], GameLogic.player.fpPos[1])) {
                                        forceToFillMission(m, freeIndex);
                                        freeIndex = checkAvailableMissionsFor(null);
                                        filledAllSlots = freeIndex == -1;
                                        if (filledAllSlots) {
                                            return;
                                        }
                                    }
                                }
                            } else {
                                return;
                            }
                        }
                    }
                }
            }
        }
    }

    public int findLeastPriorityMissionInAvailableList() {
        int leastPriority = Integer.MAX_VALUE;
        int leastPriorityIndex = -1;
        for (int i = 0; i < this.missionsAvailable.length; i++) {
            if (this.missionsAvailable[i] != null && this.missionsAvailable[i].mPriority < leastPriority) {
                leastPriority = this.missionsAvailable[i].mPriority;
                leastPriorityIndex = i;
            }
        }
        return leastPriorityIndex;
    }

    public boolean tryToFillMission(Mission m, int freeIndex) {
        if (freeIndex != -1) {
            this.missionsAvailable[freeIndex] = m;
            return true;
        }
        int leastPriorityIndex = findLeastPriorityMissionInAvailableList();
        if (leastPriorityIndex != -1 && m.mPriority > this.missionsAvailable[leastPriorityIndex].mPriority) {
            this.missionsAvailable[leastPriorityIndex] = m;
            return true;
        }
        return false;
    }

    public int tryGetFilledMissionIndex(Mission m, int freeIndex) {
        if (freeIndex == -1) {
            int leastPriorityIndex = findLeastPriorityMissionInAvailableList();
            if (leastPriorityIndex == -1 || m.mPriority <= this.missionsAvailable[leastPriorityIndex].mPriority) {
                return -1;
            }
            this.missionsAvailable[leastPriorityIndex] = m;
            return leastPriorityIndex;
        }
        return freeIndex;
    }

    public void forceToFillMission(Mission m, int index) {
        if (index != -1) {
            this.missionsAvailable[index] = m;
        }
    }

    public void checkToMakeFailedMissionsAvailable() {
        if (this.currentPlace != -1) {
            Mission[] missions = this.missionsInPlace[this.currentPlace];
            for (int i = 0; i < missions.length; i++) {
                if (missions[i] != null) {
                    missions[i].checkForRestart();
                }
            }
        }
    }

    public void checkToStartActionlessMissions() {
        for (int i = 0; i < this.missionsAvailable.length; i++) {
            Mission m = this.missionsAvailable[i];
            if (m != null && m.mGoalAction == -1) {
                checkToStartAvailableMission(i);
            }
        }
    }

    public void setStartPoint(int startpoint) {
        isSettingStartPoint = true;
        if (startpoint >= 2) {
            Mission powerplantMission = getMissionByEnum(13);
            powerplantMission.stopSuccess();
        }
        if (startpoint >= 3) {
            Mission radarMission = getMissionByEnum(29);
            radarMission.stopSuccess();
        }
        isSettingStartPoint = false;
    }

    public void checkForNearingDeathZone() {
        int deathZone = GameLogic.spawnerManager.isInDeathZoneWarningRange();
        if (deathZone != -1) {
            if (deathZone == 2) {
                Mission radarMission = getMissionByEnum(29);
                GameScreen.game.setForcedKill(radarMission.mGoalObjSubClasses, radarMission.mGoalObjSubTypes, true);
            }
            SpawnerManager spawnerManager = GameLogic.spawnerManager;
            String warning = SpawnerManager.deathZoneWarnings[deathZone][0];
            SpawnerManager spawnerManager2 = GameLogic.spawnerManager;
            String suggestion = SpawnerManager.deathZoneWarnings[deathZone][1];
            if (!this.isDisplayingDeathZoneWarning && PlaneManager.instance.fpWarnLimitTimer == 0) {
                this.fpWarningDisplayTimer = 0;
                GameApp.gameScreen.addWorldTextMessageFixed(warning, -65536, true);
                displayMissionActivity(suggestion);
                this.isDisplayingDeathZoneWarning = true;
                return;
            }
            this.fpWarningDisplayTimer += GameApp.fp_deltatime;
            if (this.fpWarningDisplayTimer >= 327680) {
                this.isDisplayingDeathZoneWarning = false;
                return;
            }
            return;
        }
        this.isDisplayingDeathZoneWarning = false;
    }

    public void process() {
        if (this.activeMissionIndex != -1 && this.missionsAvailable[this.activeMissionIndex] != null) {
            this.missionsAvailable[this.activeMissionIndex].process();
        }
        for (int i = 0; i < this.missionsAvailable.length; i++) {
            if (this.missionsAvailable[i] != null && this.missionsAvailable[i].status != 3) {
                this.missionsAvailable[i] = null;
            }
        }
        checkToMakeFailedMissionsAvailable();
        checkToFillAvailableMissions();
        checkToStartActionlessMissions();
        this.currentPlace = getPlaceFromPos(GameLogic.player.fpPos[0], GameLogic.player.fpPos[1]);
        if (this.currentPlace != this.previousPlace) {
            onPlaceChange(GameLogic.player.fpPos[0], GameLogic.player.fpPos[1]);
        }
        this.previousPlace = this.currentPlace;
        displayMissionProgress();
        if (this.fpMissionBonusTimer >= 0) {
            this.fpMissionBonusTimer -= GameApp.fp_deltatime;
        } else {
            this.missionBonusMultiplier = 1;
        }
        if (this.shouldCheckSAMSTimer) {
            this.fpBrownoutSAMSPowerDownTimer += GameApp.fp_deltatime;
            if (this.fpBrownoutSAMSPowerDownTimer < 1966080 && this.last_sam_time != (this.fpBrownoutSAMSPowerDownTimer >> 16)) {
                this.last_sam_time = this.fpBrownoutSAMSPowerDownTimer >> 16;
                int diff = this.last_sam_time - this.lastSamDisplayTime;
                if (diff > 5) {
                    this.lastSamDisplayTime = this.last_sam_time;
                    if (this.activeMissionIndex == -1) {
                        get().displayMissionActivity("POWER DOWN! GET PAST THE SAMS!");
                    }
                }
            }
            checkPlayerPassedSAMS();
        }
        checkForNearingDeathZone();
    }

    public void checkSAMSPowerDownTime() {
        if (this.fpBrownoutSAMSPowerDownTimer >= this.cfpBrownoutSAMSPowerDownTime) {
            this.shouldCheckSAMSTimer = false;
            GameLogic.spawnerManager.setSpecialMissileLaunchersEnable(true);
            this.fpBrownoutSAMSPowerDownTimer = 0;
        }
    }

    public void checkPlayerPassedSAMS() {
        SpawnerManager spawnerManager = GameLogic.spawnerManager;
        int fpSamsRight = SpawnerManager.arrayDeathSpawns[0][1][0];
        if (GameLogic.player.fpPos[0] > fpSamsRight) {
            this.shouldCheckSAMSTimer = false;
        }
    }

    public void start(Mission m) {
        if (m.status == 2) {
            m.start();
        }
    }

    public void start(int indexInAvailable) {
        if (this.missionsAvailable[indexInAvailable] != null && this.missionsAvailable[indexInAvailable].status == 2) {
            this.activeMissionIndex = indexInAvailable;
            this.missionsAvailable[indexInAvailable].start();
        }
    }

    public void onMissionSuccess(Mission m) {
        Vector v;
        if (!isSettingStartPoint) {
            GameScreen.hideMissionInfo();
            spawnSuccessCrystals(m);
            this.numMissionsCompleted++;
        }
        if (this.activeMissionIndex != -1 && this.missionsAvailable[this.activeMissionIndex] == m) {
            this.missionsAvailable[this.activeMissionIndex] = null;
            this.activeMissionIndex = -1;
        }
        if (m.mEnum == 13) {
            GameLogic.spawnerManager.setSpecialMissileLaunchersEnable(false);
            this.shouldCheckSAMSTimer = true;
            if (!isSettingStartPoint) {
                get().displayMissionActivity("MISSION ACCOMPLISHED - SAMS DISABLED!");
            }
            ObjSpecialTrigger.forceTrigger(1);
        }
        if (m.mEnum == 29 && (v = m.spawnersOfInterest) != null) {
            int n = v.size();
            for (int i = 0; i < n; i++) {
                Spawner s = (Spawner) v.elementAt(i);
                if (s.id == 37) {
                    s.kill();
                }
            }
        }
        if (!isSettingStartPoint) {
            for (int j = 0; j < cMissionBonusTable.length; j++) {
                if (this.numMissionsCompleted == cMissionBonusTable[j][0]) {
                    this.missionBonusMultiplier = cMissionBonusTable[j][1];
                    this.fpMissionBonusTimer = cMissionBonusTable[j][2];
                    displayMissionActivity("" + this.numMissionsCompleted + " missions completed! Bonus =  " + this.missionBonusMultiplier + "x");
                    switch (cMissionBonusTable[j][3]) {
                        case 0:
                            GameApp.gameScreen.addWorldTextMessageAtWorldPos("SHIELD POWER!", -61424, GameLogic.player.fpPos);
                            SoundBank.sfxPlay(41, false, 100, 0);
                            GameLogic.player.awardShieldPowerUp(this.fpMissionBonusTimer, false);
                            break;
                        case 2:
                            GameApp.gameScreen.addWorldTextMessageAtWorldPos("ULTIMATE POWER!", -61424, GameLogic.player.fpPos);
                            SoundBank.sfxPlay(41, false, 100, 0);
                            GameLogic.player.awardShieldPowerUp(this.fpMissionBonusTimer, true);
                            break;
                    }
                }
            }
        }
    }

    public void spawnSuccessCrystals(Mission m) {
        int crystalType = m.mSuccessCrystalType;
        int num = m.mSuccessCrystalNum;
        int[] playerPos = GameLogic.player.fpPos;
        for (int i = 0; i < num; i++) {
            ObjCrystal.spawnAtSafeRandomPos(playerPos, crystalType, 131072, 131072, true);
        }
    }

    public void onMissionFailure(Mission m) {
        GameScreen.hideMissionInfo();
        if (this.activeMissionIndex != -1 && this.missionsAvailable[this.activeMissionIndex] == m) {
            this.missionsAvailable[this.activeMissionIndex] = null;
            this.activeMissionIndex = -1;
        }
    }

    public void onMissionStoppage(Mission m) {
        GameScreen.hideMissionInfo();
        if (this.activeMissionIndex != -1 && this.missionsAvailable[this.activeMissionIndex] == m) {
            this.missionsAvailable[this.activeMissionIndex] = null;
            this.activeMissionIndex = -1;
        }
    }

    public void onPlayerDeath() {
        Mission m;
        if (this.activeMissionIndex != -1 && (m = this.missionsAvailable[this.activeMissionIndex]) != null && m.status == 3) {
            m.onPlayerDeath();
        }
    }

    public void onPlaceChange(int fpPosX, int fpPosY) {
        if (this.currentPlace != 14) {
            for (int i = 0; i < this.missionsAvailable.length; i++) {
                if (this.missionsAvailable[i] != null) {
                    boolean isThisAnActiveMission = this.missionsAvailable[i].status == 3;
                    if (isThisAnActiveMission) {
                        if (!this.missionsAvailable[i].isGoalPlace(this.currentPlace)) {
                            int neighbouringPlacesFlags = Mission.getNeighbouringPlaces(this.currentPlace);
                            if ((this.missionsAvailable[i].mGoalPlace & neighbouringPlacesFlags) != 0) {
                                displayMissionActivity("WARNING! LEAVING MISSION AREA!");
                            } else {
                                this.missionsAvailable[i].onPlaceChange();
                            }
                        }
                    } else if (!this.missionsAvailable[i].isGoalPlace(this.currentPlace)) {
                        this.missionsAvailable[i] = null;
                    } else if ((this.missionsAvailable[i].mDetectTypes & 4) != 0 && this.missionsAvailable[i].isInSpecificRegion(fpPosX, fpPosY)) {
                        checkToStartAvailableMission(i);
                    }
                }
            }
        }
    }

    public boolean checkToStartAvailableMission(int availableMissionIndex) {
        if (this.activeMissionIndex != -1) {
            return false;
        }
        start(availableMissionIndex);
        return true;
    }

    public void onClawGrab(GameObj grabbedObj, int fpPosX, int fpPosY) {
        if (grabbedObj != null) {
            int actionPlace = getPlaceFromPos(fpPosX, fpPosY);
            for (int i = 0; i < this.missionsAvailable.length; i++) {
                if (this.missionsAvailable[i] != null && this.missionsAvailable[i].mGoalObjTypesInClaw != -1 && this.missionsAvailable[i].isObjOfThingInClawInterest(grabbedObj) && this.missionsAvailable[i].isGoalPlace(actionPlace) && this.missionsAvailable[i].isInSpecificRegion(fpPosX, fpPosY) && checkToStartAvailableMission(i)) {
                    Mission m = this.missionsAvailable[this.activeMissionIndex];
                    if (m.mGoalAction == 0 || m.mGoalAction == 3) {
                        GameScreen.game.setForcedKill(m.mGoalObjSubClasses, m.mGoalObjSubTypes, true);
                    }
                }
            }
        }
    }

    public void onAction(int actionType, GameObj actionObj, int fpPosX, int fpPosY) {
        int ami;
        if (actionType == 1) {
            AbducteeManager.get().addAbductee(actionObj);
        }
        int actionPlace = getPlaceFromPos(fpPosX, fpPosY);
        if (actionObj.objType == 4 && actionType == 3 && (ami = this.activeMissionIndex) != -1) {
            Mission m = this.missionsAvailable[ami];
            if (m.mFailOnThingInClawDestruction && m.isObjOfThingInClawInterest(actionObj) && m.mGoalObjTypesInClaw != -1) {
                m.stopFailure();
            }
        }
        for (int i = 0; i < this.missionsAvailable.length; i++) {
            if (this.missionsAvailable[i] != null) {
                boolean startMissionOnAction = this.missionsAvailable[i].onAction(actionType, actionObj, actionPlace, false);
                if (startMissionOnAction) {
                    if (checkToStartAvailableMission(i)) {
                        Mission m2 = this.missionsAvailable[this.activeMissionIndex];
                        m2.onGoalStep();
                        if (m2.mGoalAction == 1) {
                            GameScreen.game.setForcedAbduction(m2.mGoalObjSubClasses, true);
                        } else {
                            GameScreen.game.setForcedKill(m2.mGoalObjSubClasses, m2.mGoalObjSubTypes, true);
                        }
                    } else {
                        int leastPriorityIndex = findLeastPriorityMissionInAvailableList();
                        if (leastPriorityIndex != -1) {
                            Mission leastPriorityMission = this.missionsAvailable[leastPriorityIndex];
                            if (leastPriorityMission.mPriority < this.missionsAvailable[i].mPriority) {
                                leastPriorityMission.stopWithoutPrejudice();
                                start(i);
                                this.missionsAvailable[i].onGoalStep();
                                if (this.missionsAvailable[i].mGoalAction == 1) {
                                    GameScreen.game.setForcedAbduction(this.missionsAvailable[i].mGoalObjSubClasses, true);
                                } else {
                                    GameScreen.game.setForcedKill(this.missionsAvailable[i].mGoalObjSubClasses, this.missionsAvailable[i].mGoalObjSubTypes, true);
                                }
                            } else {
                                Mission thisMission = this.missionsAvailable[i];
                                if (thisMission.mEnum == 40) {
                                    grantMission(thisMission.mEnum);
                                    leastPriorityMission.showInfo();
                                }
                            }
                        }
                    }
                } else if ((actionObj.isHuman() || actionObj.isAnimal()) && actionObj.isTempAbductionTarget) {
                    this.missionsAvailable[i].onAction(actionType, actionObj, actionPlace, true);
                }
            }
        }
    }

    public void checkMissionInterestInSpawner(Spawner s) {
        int[] spawnTable = SpawnerManager.spawnTable[s.id];
        int objSubClasses = spawnTable[0];
        int objSubType = spawnTable[1];
        for (int i = 0; i < this.mMissions.length; i++) {
            if (this.mMissions[i].isInterestedInSpawn(objSubClasses, objSubType)) {
                this.mMissions[i].registerInterestInSpawner(s);
            }
        }
    }

    public void revisitMissionInterestInSpawners() {
        for (int i = 0; i < this.mMissions.length; i++) {
            this.mMissions[i].revisitInterestInSpawners();
        }
    }
}
