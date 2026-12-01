package com.fgol.game;

import com.fgol.lib.sys.FixedPoint;
import com.fgol.platform.system.SoundBank;
import java.lang.reflect.Array;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class GameSoundManager {
    public static final int RMsfxBulletImpact3 = 62;
    public static final int RMsfxCivilianFemaleFalling2 = 105;
    public static final int RMsfxCivilianFemalePickedUp3 = 110;
    public static final int RMsfxCivilianFemaleRun2 = 112;
    public static final int RMsfxCivilianMaleFalling2 = 92;
    public static final int RMsfxCivilianMaleFalling3 = 93;
    public static final int RMsfxCivilianMalePickedUp3 = 98;
    public static final int RMsfxCivilianMaleRunAargh2 = 102;
    public static final int RMsfxClawGrabMetal2 = 32;
    public static final int RMsfxClawGrabSoft2 = 86;
    public static final int RMsfxClawGrabStone2 = 34;
    public static final int RMsfxCow2 = 65;
    public static final int RMsfxGenericVehicle3 = 69;
    public static final int RMsfxGlassBottleSmash2 = 71;
    public static final int RMsfxGoat2 = 73;
    public static final int RMsfxImpactBodyCrush2 = 7;
    public static final int RMsfxImpactBodyOnGround2 = 9;
    public static final int RMsfxImpactBuildingCollapse2 = 133;
    public static final int RMsfxImpactBuildingKnock2 = 130;
    public static final int RMsfxImpactSoftObjectMetal2 = 76;
    public static final int RMsfxImpactSoftObjectStone2 = 78;
    public static final int RMsfxImpactStone3 = 14;
    public static final int RMsfxImpactVehicleCrashBuilding2 = 16;
    public static final int RMsfxImpactVehicleCrashOnVehicle2 = 18;
    public static final int RMsfxImpactVehicleDropOnVehicle2 = 20;
    public static final int RMsfxMissileLauncher2 = 22;
    public static final int RMsfxMotorbike = 79;
    public static final int RMsfxPig2 = 82;
    public static final int RMsfxPistol2 = 24;
    public static final int RMsfxPoliceSiren = 83;
    public static final int RMsfxPrototypeAircraft = 124;
    public static final int RMsfxRocketLauncher2 = 26;
    public static final int RMsfxShipExplode2 = 36;
    public static final int RMsfxShipHardObjectCrash2 = 38;
    public static final int RMsfxShipHardObjectKnock2 = 40;
    public static final int RMsfxShipSoftObjectCrash2 = 88;
    public static final int RMsfxShipVoxHurt2 = 49;
    public static final int RMsfxShipVoxHurt3 = 50;
    public static final int RMsfxShotgun2 = 56;
    public static final int RMsfxTank2 = 58;
    public static final int RMsfxTankDrop2 = 128;
    public static final int RMsfxThrustChangeDirection = 43;
    public static final int RMsfxThrustDamaged = 44;
    public static final int RMsfxThrustHigh = 45;
    public static final int RMsfxThrustLow = 46;
    public static final int RMsfxmissle_lock = 172;
    public static final int RMsfxship_vox_laughter_02 = 161;
    private static final int cMaxObjectsRequesting = 20;
    private static final int cMusicPlaylistMax = 10;
    private static final int cNumAbductedVox = 2;
    private static final int cNumLotsDamageVox = 7;
    private static final int cNumShipVox = 10;
    private static final int cVoxPlaylistMax = 10;
    private static final int cVoxPlaylistSize = 11;
    private static final int cfpMusicFadeSecs = 196608;
    private static final int cfpShipScraperMaxTime = 10;
    public static final int musAmbienceCountry = 3;
    public static final int musAmbienceDesert = 4;
    public static final int musGame = 1;
    public static final int musGameOver = 2;
    public static final int musMenu = 0;
    public static final int musNumberOfTunes = 5;
    public static final int sfxArmyShooting1 = 114;
    public static final int sfxArmyShooting2 = 115;
    public static final int sfxArmyShooting3 = 116;
    public static final int sfxArmySuccessfulHit1 = 117;
    public static final int sfxArmySuccessfulHit2 = 118;
    public static final int sfxBillboardRip = 59;
    public static final int sfxBulletImpact1 = 60;
    public static final int sfxBulletImpact2 = 61;
    public static final int sfxButton = 0;
    public static final int sfxCasino = 63;
    public static final int sfxCivilianFemaleFalling1 = 104;
    public static final int sfxCivilianFemaleLookingUp1 = 106;
    public static final int sfxCivilianFemaleLookingUp2 = 107;
    public static final int sfxCivilianFemalePickedUp1 = 108;
    public static final int sfxCivilianFemalePickedUp2 = 109;
    public static final int sfxCivilianFemaleRun1 = 111;
    public static final int sfxCivilianFemaleSuckedIntoUFO = 113;
    public static final int sfxCivilianMaleFalling1 = 91;
    public static final int sfxCivilianMaleLookingUp1 = 94;
    public static final int sfxCivilianMaleLookingUp2 = 95;
    public static final int sfxCivilianMalePickedUp1 = 96;
    public static final int sfxCivilianMalePickedUp2 = 97;
    public static final int sfxCivilianMaleRun1 = 99;
    public static final int sfxCivilianMaleRun2 = 100;
    public static final int sfxCivilianMaleRunAargh1 = 101;
    public static final int sfxCivilianMaleSuckedIntoUFO = 103;
    public static final int sfxClawExtendStart = 27;
    public static final int sfxClawExtendStop = 28;
    public static final int sfxClawGrabMetal1 = 31;
    public static final int sfxClawGrabSoft1 = 85;
    public static final int sfxClawGrabStone1 = 33;
    public static final int sfxClawRetractStart = 29;
    public static final int sfxClawRetractStop = 30;
    public static final int sfxCow1 = 64;
    public static final int sfxCrystal = 184;
    public static final int sfxElectricShockLoop = 66;
    public static final int sfxExplosionGiant = 1;
    public static final int sfxExplosionLarge = 2;
    public static final int sfxExplosionMedium = 3;
    public static final int sfxExplosionSmall = 4;
    public static final int sfxFarmerPickedUpByUFO = 134;
    public static final int sfxFarmerShooting1 = 135;
    public static final int sfxFarmerShooting2 = 136;
    public static final int sfxFarmerShooting3 = 137;
    public static final int sfxFireLoop = 5;
    public static final int sfxGenericVehicle1 = 67;
    public static final int sfxGenericVehicle2 = 68;
    public static final int sfxGlassBottleSmash1 = 70;
    public static final int sfxGoat1 = 72;
    public static final int sfxHealthUp1 = 142;
    public static final int sfxHelicopter = 74;
    public static final int sfxImpactBodyCrush1 = 6;
    public static final int sfxImpactBodyOnGround1 = 8;
    public static final int sfxImpactBuildingCollapse1 = 132;
    public static final int sfxImpactBuildingDamage1 = 131;
    public static final int sfxImpactBuildingKnock1 = 129;
    public static final int sfxImpactRockOnGroundLarge = 10;
    public static final int sfxImpactRockOnGroundMedium = 119;
    public static final int sfxImpactRockOnGroundSmall = 11;
    public static final int sfxImpactSoftObjectMetal1 = 75;
    public static final int sfxImpactSoftObjectStone1 = 77;
    public static final int sfxImpactStone1 = 12;
    public static final int sfxImpactStone2 = 13;
    public static final int sfxImpactVehicleCrashBuilding1 = 15;
    public static final int sfxImpactVehicleCrashOnVehicle1 = 17;
    public static final int sfxImpactVehicleDropOnVehicle1 = 19;
    public static final int sfxMissileLauncher1 = 21;
    public static final int sfxNeonRip = 80;
    public static final int sfxNo = 145;
    public static final int sfxNumberOfSfx = 185;
    public static final int sfxPig1 = 81;
    public static final int sfxPistol1 = 23;
    public static final int sfxPoliceIntoRadio1 = 120;
    public static final int sfxPoliceIntoRadio2 = 121;
    public static final int sfxPoliceShooting1 = 122;
    public static final int sfxPoliceShooting2 = 123;
    public static final int sfxPowerStation = 84;
    public static final int sfxRedneckConfused = 140;
    public static final int sfxRedneckPickedUpByUFO = 138;
    public static final int sfxRedneckRun = 139;
    public static final int sfxRedneckTaunt = 141;
    public static final int sfxRocketLauncher1 = 25;
    public static final int sfxScrape1 = 144;
    public static final int sfxShipEnergyRegain = 125;
    public static final int sfxShipExplode1 = 35;
    public static final int sfxShipHardObjectCrash1 = 37;
    public static final int sfxShipHardObjectKnock1 = 39;
    public static final int sfxShipImpactGround1 = 143;
    public static final int sfxShipLevelUp = 41;
    public static final int sfxShipLowEnergyAlert = 42;
    public static final int sfxShipSoftObjectCrash1 = 87;
    public static final int sfxShipSuction = 126;
    public static final int sfxShipVoxDeath = 47;
    public static final int sfxShipVoxHurt1 = 48;
    public static final int sfxShipVoxVictory1 = 51;
    public static final int sfxShipVoxVictory2 = 52;
    public static final int sfxShipVoxVictory3 = 53;
    public static final int sfxShipVoxVictory4 = 54;
    public static final int sfxShotgun1 = 55;
    public static final int sfxTank1 = 57;
    public static final int sfxTankDrive = 89;
    public static final int sfxTankDrop1 = 127;
    public static final int sfxTankTurret = 90;
    public static final int sfxcow_thrown = 146;
    public static final int sfxgoat_thrown = 147;
    public static final int sfxmenu_button = 177;
    public static final int sfxmultiplier_01 = 181;
    public static final int sfxmultiplier_02 = 182;
    public static final int sfxmultiplier_03 = 183;
    public static final int sfxpickup_armour = 179;
    public static final int sfxpickup_powerclaw = 180;
    public static final int sfxpig_thrown = 148;
    public static final int sfxscore_big = 174;
    public static final int sfxscore_massive = 175;
    public static final int sfxscore_mega = 176;
    public static final int sfxship_vox_anothervictim = 166;
    public static final int sfxship_vox_bacon = 163;
    public static final int sfxship_vox_boom = 171;
    public static final int sfxship_vox_brains = 169;
    public static final int sfxship_vox_burn = 164;
    public static final int sfxship_vox_burnanate = 168;
    public static final int sfxship_vox_crush = 158;
    public static final int sfxship_vox_donut = 162;
    public static final int sfxship_vox_fools = 167;
    public static final int sfxship_vox_grabatron = 165;
    public static final int sfxship_vox_ihunger = 157;
    public static final int sfxship_vox_laughter_01 = 160;
    public static final int sfxship_vox_readyprobe = 170;
    public static final int sfxship_vox_run = 159;
    public static final int sfxship_vox_submit = 156;
    public static final int sfxsplat = 149;
    public static final int sfxultimate_power_loop = 173;
    public static final int sfxvehicle_fighterjet = 178;
    public static final int sfxvo_army_abducted = 150;
    public static final int sfxvo_farmer_abducted = 153;
    public static final int sfxvo_police_abducted = 151;
    public static final int sfxvo_politician_abducted = 155;
    public static final int sfxvo_redneck_abducted = 152;
    public static final int sfxvo_scientist_abducted = 154;
    public static final int tuneAmbienceCountry = 3;
    public static final int tuneAmbienceDesert = 4;
    public static final int tuneGame = 1;
    public static final int tuneGameOver = 2;
    public static final int tuneMenu = 0;
    private static final int cfpTimeoutCivilianSpotting = FixedPoint.stringToFP("20");
    private static final int cfpTimeoutCopShooting = FixedPoint.stringToFP("20");
    private static final int cfpTimeoutCopSpotting = FixedPoint.stringToFP("10");
    private static final int cfpTimeoutSoldierShooting = FixedPoint.stringToFP("5");
    private static final int cfpTimeoutSoldierSuccess = FixedPoint.stringToFP("10");
    private static final int cfpTimeoutRedneckShooting = FixedPoint.stringToFP("5");
    private static final int cfpTimeoutRedneckSpotting = FixedPoint.stringToFP("5");
    private static final int cfpTimeoutFarmerShooting = FixedPoint.stringToFP("10");
    private static final int cfpTimeoutCivilianRunning = FixedPoint.stringToFP("5");
    private static final int cfpTimeoutRedneckRunning = FixedPoint.stringToFP("10");
    private static final int cfpListenersXOffset = FixedPoint.stringToFP("10");
    public static final int[] midifiles = {2130968695, 2130968654, 2130968655, 2130968576, 2130968577};
    public static final int[] sfxfiles = {2130968605, 2130968642, 2130968643, 2130968644, 2130968645, 2130968650, 2130968666, -1, 2130968667, -1, 2130968671, 2130968673, 2130968676, 2130968677, -1, 2130968678, -1, 2130968679, -1, 2130968680, -1, 2130968696, -1, 2130968709, -1, 2130968725, -1, 2130968752, 2130968753, 2130968754, 2130968755, 2130968756, -1, 2130968758, -1, 2130968760, -1, 2130968761, -1, 2130968762, -1, 2130968764, 2130968765, -1, -1, -1, -1, 2130968775, 2130968779, -1, -1, 2130968785, 2130968786, 2130968787, 2130968788, 2130968789, -1, 2130968798, -1, 2130968587, 2130968603, 2130968604, -1, 2130968606, 2130968634, -1, 2130968640, 2130968656, 2130968657, -1, 2130968658, -1, 2130968659, -1, 2130968662, 2130968674, -1, 2130968675, -1, -1, 2130968701, 2130968707, -1, -1, 2130968714, 2130968757, -1, 2130968766, -1, 2130968799, 2130968801, 2130968614, -1, -1, 2130968615, 2130968616, 2130968617, 2130968618, -1, 2130968619, 2130968620, 2130968621, -1, 2130968622, 2130968607, -1, 2130968608, 2130968609, 2130968610, 2130968611, -1, 2130968612, -1, 2130968613, 2130968578, 2130968579, 2130968580, 2130968581, 2130968582, 2130968672, 2130968710, 2130968711, 2130968712, 2130968713, -1, 2130968759, 2130968767, 2130968800, -1, 2130968670, -1, 2130968669, 2130968668, -1, 2130968646, 2130968647, 2130968648, 2130968649, 2130968722, 2130968723, 2130968721, 2130968724, 2130968661, 2130968763, 2130968751, 2130968702, 2130968635, 2130968660, 2130968708, 2130968797, -1, -1, -1, -1, -1, -1, 2130968784, 2130968780, 2130968774, 2130968783, 2130968781, -1, 2130968776, 2130968769, 2130968772, 2130968778, 2130968768, 2130968777, 2130968773, 2130968771, 2130968782, 2130968770, -1, -1, 2130968746, 2130968747, 2130968748, 2130968694, 2130968812, 2130968705, 2130968706, 2130968698, 2130968699, 2130968700, 2130968636};
    private static final int[] musicVolumes = {100, 100, 100, 60, 60};
    public static int[] sfxVolumes = {100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 50, 50, 50, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 30, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100};
    public static int[] sfxDistance = {48, 48, 48, 48, 48, 48, 64, 64, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 50, 50, 50, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48, 48};
    public static boolean[] sfxKillWithObject = {false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, true, true, true, false, false, false, false, false, false, false, false, false, false, true, true, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false};
    private static final boolean[] cDoesSfxLoop = {false, false, false, false, false, true, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, true, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, true, false, false, false, true, true, true, false, false, false, false, true, false, false, false, false, false, false, false, false, false, true, false, false, false, false, true, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, true, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, true, false, false, false, false, true, false, false, false, false, false, false};
    private static final int[] shipVoxList = {47, 48, 51, 52, 53, 54, 156, 157, 158, 159};
    private static final int[] shipLotsOfDamageVox = {52, 53, 54, 156, 157, 158, 159};
    private static final int[] shipAbductedVox = {170, 160};
    private static GameSoundManager instance = null;
    private static int fpTimerCivilianSpotting = 0;
    private static int fpTimerCopShooting = 0;
    private static int fpTimerCopSpotting = 0;
    private static int fpTimerRedneckShooting = 0;
    private static int fpTimerRedneckSpotting = 0;
    private static int fpTimerFarmerShooting = 0;
    private static int fpTimerSoldierShooting = 0;
    private static int fpTimerSoldierSuccess = 0;
    private static int fpTimerCivilianRunning = 0;
    private static int fpTimerRedneckRunning = 0;
    private static GameObj[] objectTrackers = new GameObj[185];
    private static GameObj[][] objectsRequesting = (GameObj[][]) Array.newInstance((Class<?>) GameObj.class, 185, 20);
    private static int[] numObjectsRequesting = new int[185];
    private static boolean[] sfxLooping = new boolean[185];
    private static boolean[] sfxJustTriggered = new boolean[185];
    private static int fpMusicCurrentVolume = 0;
    private static int musicCurrentPlaying = -1;
    private static int musicPlaylistRP = 0;
    private static int musicPlaylistIP = 0;
    private static int musicPlaylistNumEntries = 0;
    private static int musicPlaylistPosition = 0;
    private static int fpMusicFadeTimer = 0;
    private static int musicFadeState = 0;
    private static int[] musicPlaylist = new int[10];
    private static int voxCurrentPlaying = -1;
    private static int voxPlaylistRP = 0;
    private static int voxPlaylistIP = 0;
    private static int voxPlaylistNumEntries = 0;
    private static int[] voxPlaylist = new int[11];
    private static GameObj[] voxPlaylistObj = new GameObj[11];
    private static int[] shipScraperTimes = new int[8];
    private static int[] fpMaxObjectDistanceSq = new int[185];
    private static int[] fpMaxObjectDistance = new int[185];
    private static boolean sfxPaused = false;

    public static int getRandomShipVox() {
        int rand = (int) (Math.random() * 10.0d);
        return shipVoxList[rand];
    }

    private static void reset() {
        musicPlaylistNumEntries = 0;
        musicPlaylistPosition = 0;
        musicPlaylistRP = 0;
        musicPlaylistIP = 0;
        fpMusicFadeTimer = 0;
        fpMusicCurrentVolume = 0;
        musicCurrentPlaying = -1;
        musicFadeState = 0;
        voxPlaylistNumEntries = 0;
        voxPlaylistRP = 0;
        voxPlaylistIP = 0;
        voxCurrentPlaying = -1;
        fpTimerCivilianSpotting = 0;
        fpTimerCopShooting = 0;
        fpTimerCopSpotting = 0;
        fpTimerSoldierShooting = 0;
        fpTimerSoldierSuccess = 0;
        fpTimerRedneckShooting = 0;
        fpTimerRedneckSpotting = 0;
        fpTimerFarmerShooting = 0;
        fpTimerCivilianRunning = 0;
        fpTimerRedneckRunning = 0;
        for (int i = 0; i < 8; i++) {
            shipScraperTimes[i] = 0;
        }
        for (int i2 = 0; i2 < 185; i2++) {
            objectTrackers[i2] = null;
            sfxLooping[i2] = false;
            sfxJustTriggered[i2] = false;
        }
        sfxPaused = false;
        clearObjectRequests();
        for (int i3 = 0; i3 < 185; i3++) {
            fpMaxObjectDistanceSq[i3] = (sfxDistance[i3] * sfxDistance[i3]) << 16;
            fpMaxObjectDistance[i3] = FixedPoint.sqrt_bits(fpMaxObjectDistanceSq[i3]);
        }
    }

    public static void load() {
        if (instance == null) {
            instance = new GameSoundManager();
        }
        reset();
        try {
            SoundBank.musicSetFiles(midifiles);
            Thread thread = new Thread(new Runnable() { // from class: com.fgol.game.GameSoundManager.1BGLoadSounds
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        System.out.println("--Stating Sound background loading...");
                        SoundBank.sfxSetFiles(GameSoundManager.sfxfiles);
                        if (!com.fgol.platform.system.Host.iosAudio) { // PORT (COMPAT_DEBT D8): iOS 1.5.7 has no duration pass; durations stay 0
                            SoundBank.sfxGetDurations(GameApp.instance);
                        }
                        System.out.println("--Finished Sound background loading.");
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            });
            thread.start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static boolean voxArePlaying() {
        if (voxCurrentPlaying == -1) {
            return false;
        }
        boolean isPlaying = SoundBank.sfxIsPlaying(voxCurrentPlaying);
        return isPlaying;
    }

    private static void queueVox(int sfx, GameObj obj) {
        if (voxPlaylistNumEntries < 10) {
            voxPlaylist[voxPlaylistIP] = sfx;
            voxPlaylistObj[voxPlaylistIP] = obj;
            voxPlaylistIP = (voxPlaylistIP + 1) % 11;
        }
    }

    private static void processVoxQueue() {
        if (voxPlaylistIP != voxPlaylistRP && !voxArePlaying()) {
            voxCurrentPlaying = voxPlaylist[voxPlaylistRP];
            GameObj obj = voxPlaylistObj[voxPlaylistRP];
            voxPlaylistRP = (voxPlaylistRP + 1) % 11;
            sfxPlayObject(obj, voxCurrentPlaying);
        }
        if (GameLogic.randRange(0, 5000) == 0) {
            playShipVox(165, false);
        }
    }

    public static void playRandomShipStreakVox() {
        int rand = GameLogic.randRange(0, 6);
        playShipVox(shipLotsOfDamageVox[rand], false);
    }

    public static void playRandomShipAbductionVox() {
        int rand = GameLogic.randRange(0, 1);
        playShipVox(shipAbductedVox[rand], false);
    }

    public static boolean playShipVox(int sfx, boolean override) {
        for (int i = 0; i < 10; i++) {
            if (SoundBank.sfxIsPlaying(shipVoxList[i])) {
                if (!override) {
                    return false;
                }
                sfxStop(sfx, 0);
            }
        }
        sfxPlayObject(GameLogic.player, sfx);
        return true;
    }

    public static void shipScraper() {
        int time = (int) System.currentTimeMillis();
        int mean = 0;
        for (int i = 0; i < 7; i++) {
            shipScraperTimes[i] = shipScraperTimes[i + 1];
            if (i == 6) {
                shipScraperTimes[7] = time;
            }
            mean += shipScraperTimes[i + 1] - shipScraperTimes[i];
        }
        if (mean / 8 > 10) {
            sfxStop(144, 0);
            if (SoundBank.sfxIsPlaying(143)) {
                sfxPlayObject(GameLogic.player, 143);
                return;
            }
            return;
        }
        sfxPlayObject(GameLogic.player, 144);
    }

    /* MERGED from vineflower: bytecode fingerprint matches (tools/merge_methods.py) */
   public static boolean civilianSpotting(ObjCivilian var0) {
      boolean var2;
      if (fpTimerCivilianSpotting > 0) {
         var2 = false;
      } else {
         int var1;
         if (var0.isMale) {
            var1 = GameLogic.randRange(94, 95);
         } else {
            var1 = GameLogic.randRange(106, 107);
         }

         queueVox(var1, var0);
         fpTimerCivilianSpotting = cfpTimeoutCivilianSpotting;
         var2 = true;
      }

      return var2;
   }

    public static boolean soldierShooting(ObjSoldier obj) {
        if (fpTimerSoldierShooting > 0) {
            return false;
        }
        int soundEffect = GameLogic.randRange(114, 116);
        queueVox(soundEffect, obj);
        fpTimerSoldierShooting = cfpTimeoutSoldierShooting;
        return true;
    }

    public static boolean soldierSuccess(ObjSoldier obj) {
        if (fpTimerSoldierSuccess > 0) {
            return false;
        }
        int soundEffect = GameLogic.randRange(117, 118);
        queueVox(soundEffect, obj);
        fpTimerSoldierSuccess = cfpTimeoutSoldierSuccess;
        return true;
    }

    public static boolean copShooting(ObjCop obj) {
        if (fpTimerCopShooting > 0) {
            return false;
        }
        int soundEffect = GameLogic.randRange(122, 123);
        queueVox(soundEffect, obj);
        fpTimerCopShooting = cfpTimeoutCopShooting;
        return true;
    }

    public static boolean copSpotting(ObjCop obj) {
        if (fpTimerCopSpotting > 0) {
            return false;
        }
        int soundEffect = GameLogic.randRange(120, 121);
        queueVox(soundEffect, obj);
        fpTimerCopSpotting = cfpTimeoutCopSpotting;
        return true;
    }

    public static boolean redneckSpotting(ObjRedneck obj) {
        if (fpTimerRedneckSpotting > 0) {
            return false;
        }
        int soundEffect = GameLogic.randRange(140, 141);
        queueVox(soundEffect, obj);
        fpTimerRedneckSpotting = cfpTimeoutRedneckSpotting;
        return true;
    }

    public static boolean redneckShooting(ObjRedneck obj) {
        if (fpTimerRedneckShooting > 0) {
            return false;
        }
        int soundEffect = GameLogic.randRange(120, 121);
        queueVox(soundEffect, obj);
        fpTimerRedneckShooting = cfpTimeoutRedneckShooting;
        return true;
    }

    public static boolean farmerShooting(ObjFarmer obj) {
        if (fpTimerFarmerShooting > 0) {
            return false;
        }
        if (obj.hasGun) {
        }
        int soundEffect = GameLogic.randRange(135, 137);
        queueVox(soundEffect, obj);
        fpTimerFarmerShooting = cfpTimeoutFarmerShooting;
        return true;
    }

    public static boolean civilianRunning(ObjCivilian obj, boolean doScream) {
        int soundEffect;
        if (fpTimerCivilianRunning > 0) {
            return false;
        }
        if (!doScream) {
            soundEffect = obj.isMale ? GameLogic.randRange(99, 100) : 111;
        } else {
            soundEffect = 101;
        }
        queueVox(soundEffect, obj);
        fpTimerCivilianRunning = cfpTimeoutCivilianRunning;
        return true;
    }

    public static boolean redneckRunning(ObjRedneck obj) {
        if (fpTimerRedneckRunning > 0) {
            return false;
        }
        queueVox(139, obj);
        fpTimerRedneckRunning = cfpTimeoutRedneckRunning;
        return true;
    }

    public static boolean energyBallCollected() {
        int healthFactor = (int) ((((long) GameLogic.player.fpHealth) << 16) / ((long) GameLogic.player.fpMaxHealth));
        int rate = 49152 + ((int) ((32768 * ((long) healthFactor)) >> 16));
        SoundBank.sfxPlay(142, false, 100, 0);
        SoundBank.sfxSetRate(142, rate);
        return true;
    }

    private static void clearObjectRequests() {
        for (int i = 0; i < 185; i++) {
            numObjectsRequesting[i] = 0;
            for (int j = 0; j < 20; j++) {
                objectsRequesting[i][j] = null;
            }
        }
    }

    private static void shipLowEnergyAlert() {
        ObjPlayer objPlayer = GameLogic.player;
        int i = ObjPlayer.game.gameState;
        ObjPlayer objPlayer2 = GameLogic.player;
        GameLogic gameLogic = ObjPlayer.game;
        if (i != 3) {
            ObjPlayer objPlayer3 = GameLogic.player;
            int i2 = ObjPlayer.game.gameSubState;
            ObjPlayer objPlayer4 = GameLogic.player;
            GameLogic gameLogic2 = ObjPlayer.game;
            if (i2 != 1) {
                boolean energyLow = GameLogic.player.fpHealth < 3276800;
                if (energyLow) {
                    sfxPlayObject(GameLogic.player, 42);
                }
            }
        }
    }

    private static int objectDistanceSquaredInteger(GameObj myObject1, GameObj myObject2) {
        int delX = (myObject1.fpPos[0] - myObject2.fpPos[0]) >> 16;
        int delY = (myObject1.fpPos[1] - myObject2.fpPos[1]) >> 16;
        int distsq = (delX * delX) + (delY * delY);
        return distsq;
    }

    public static void musicPlay(int mus) {
        if (mus == -1) {
            musicCurrentPlaying = -1;
            fpMusicCurrentVolume = 0;
            musicFadeState = 0;
            SoundBank.musicStop();
            return;
        }
        if (musicPlaylistNumEntries < 10) {
            musicPlaylist[musicPlaylistIP] = mus;
            musicPlaylistIP = (musicPlaylistIP + 1) % 10;
        }
    }

    public static void stopMusicAndKillQueue() {
        musicCurrentPlaying = -1;
        fpMusicCurrentVolume = 0;
        musicFadeState = 0;
        SoundBank.musicStop();
        musicPlaylistRP = 0;
        musicPlaylistIP = 0;
    }

    private static void processMusicFades() {
        int dt = GameApp.fp_deltatime;
        if (musicFadeState != 0) {
            if (dt < 65536) {
                fpMusicFadeTimer += dt;
                if (fpMusicFadeTimer > 196608) {
                    fpMusicFadeTimer = 196608;
                }
            }
            int factor = (int) ((((long) fpMusicFadeTimer) << 16) / 196608);
            int volume = ((int) ((((long) factor) * ((long) (musicVolumes[musicCurrentPlaying] << 16))) >> 16)) >> 16;
            if (musicFadeState == 1) {
                if (volume == musicVolumes[musicCurrentPlaying]) {
                    musicFadeState = 0;
                }
            } else if (musicFadeState == 2 && (volume = musicVolumes[musicCurrentPlaying] - volume) == 0) {
                musicFadeState = 0;
                musicCurrentPlaying = -1;
            }
            fpMusicCurrentVolume = volume;
            SoundBank.musicSetVolume(fpMusicCurrentVolume);
        }
    }

    private static void processMusicPlaylistQueue() {
        if (musicPlaylistIP != musicPlaylistRP) {
            if (musicCurrentPlaying == -1) {
                musicCurrentPlaying = musicPlaylist[musicPlaylistRP];
                musicPlaylistRP = (musicPlaylistRP + 1) % 10;
                if (musicCurrentPlaying != -1) {
                    fpMusicCurrentVolume = 0;
                    musicFadeState = 1;
                    fpMusicFadeTimer = 0;
                    SoundBank.musicPlay(musicCurrentPlaying, true, fpMusicCurrentVolume);
                    return;
                }
                SoundBank.musicStop();
                return;
            }
            if (musicFadeState != 2) {
                musicFadeState = 2;
                fpMusicFadeTimer = 0;
            }
        }
    }

    public static void musicStop() {
        SoundBank.musicStop();
    }

    public static void sfxStop(int sfx, int fade) {
        sfxLooping[sfx] = false;
        objectTrackers[sfx] = null;
        SoundBank.sfxStop(sfx, fade);
    }

    public static void sfxStopAll(int fade) {
        for (int i = 0; i < 185; i++) {
            if (objectTrackers[i] != null || SoundBank.sfxIsPlaying(i)) {
                sfxStop(i, fade);
            }
        }
    }

    public static void sfxPlay(int sfx) {
        SoundBank.sfxPlay(sfx, cDoesSfxLoop[sfx], 100, 0);
    }

    public static boolean sfxStopObject(GameObj obj, int sfx) {
        if (sfx >= 185 || obj == null || objectTrackers[sfx] != obj) {
            return false;
        }
        sfxStop(sfx, 0);
        return true;
    }

    public static boolean sfxPlayObject(GameObj obj, int sfx) {
        if (sfx >= 185 || obj == null || numObjectsRequesting[sfx] == 20) {
            return false;
        }
        for (int i = 0; i < numObjectsRequesting[sfx]; i++) {
            if (objectsRequesting[sfx][i] == obj) {
                return false;
            }
        }
        objectsRequesting[sfx][numObjectsRequesting[sfx]] = obj;
        int[] iArr = numObjectsRequesting;
        iArr[sfx] = iArr[sfx] + 1;
        return true;
    }

    public static void pause() {
        sfxPaused = true;
        musicPlay(-1);
        sfxStopAll(0);
        SoundBank.enableSound(false);
    }

    public static void unpause() {
        SoundBank.enableSound(FrontEnd.sound);
        sfxPaused = false;
    }

    public static void shutDown() {
        SoundBank.shutdown();
    }

    private static void processObjectEffects() {
        int distsq;
        for (int i = 0; i < 185; i++) {
            if (objectTrackers[i] != null && objectTrackers[i].deleted) {
                objectTrackers[i] = null;
                if (sfxLooping[i] || sfxKillWithObject[i]) {
                    SoundBank.sfxStop(i, 0);
                }
            }
            GameObj nearestObj = null;
            int bestDistSq = Integer.MAX_VALUE;
            for (int j = 0; j < numObjectsRequesting[i]; j++) {
                GameObj aObject = objectsRequesting[i][j];
                if (!aObject.deleted || !sfxKillWithObject[i]) {
                    int delX = (TiledLevel.fpGameCameraX - aObject.fpPos[0] < 0 ? -(TiledLevel.fpGameCameraX - aObject.fpPos[0]) : TiledLevel.fpGameCameraX - aObject.fpPos[0]) - cfpListenersXOffset;
                    if (delX <= (sfxDistance[i] << 16)) {
                        int delY = TiledLevel.fpGameCameraY - aObject.fpPos[1] < 0 ? -(TiledLevel.fpGameCameraY - aObject.fpPos[1]) : TiledLevel.fpGameCameraY - aObject.fpPos[1];
                        if (delY <= (sfxDistance[i] << 16) && (distsq = ((int) ((((long) delX) * ((long) delX)) >> 16)) + ((int) ((((long) delY) * ((long) delY)) >> 16))) < bestDistSq) {
                            bestDistSq = distsq;
                            nearestObj = aObject;
                        }
                    }
                }
            }
            if (nearestObj != null && bestDistSq < fpMaxObjectDistanceSq[i]) {
                if (!sfxLooping[i]) {
                    sfxJustTriggered[i] = true;
                }
                objectTrackers[i] = nearestObj;
            } else if (sfxLooping[i]) {
                objectTrackers[i] = null;
                sfxLooping[i] = false;
                SoundBank.sfxStop(i, 0);
            }
        }
        clearObjectRequests();
        for (int i2 = 0; i2 < 185; i2++) {
            GameObj aObject2 = objectTrackers[i2];
            if (aObject2 != null) {
                int delX2 = (TiledLevel.fpGameCameraX - cfpListenersXOffset) - aObject2.fpPos[0];
                int delY2 = TiledLevel.fpGameCameraY - aObject2.fpPos[1];
                int leftDist = FixedPoint.sqrt_bits(((int) ((((long) delX2) * ((long) delX2)) >> 16)) + ((int) ((((long) delY2) * ((long) delY2)) >> 16)));
                int delX3 = (TiledLevel.fpGameCameraX + cfpListenersXOffset) - aObject2.fpPos[0];
                int rightDist = FixedPoint.sqrt_bits(((int) ((((long) delX3) * ((long) delX3)) >> 16)) + ((int) ((((long) delY2) * ((long) delY2)) >> 16)));
                int baseVolume = sfxVolumes[i2];
                int factorLeft = (int) ((((long) leftDist) << 16) / ((long) fpMaxObjectDistance[i2]));
                int volumeLeft = baseVolume - (((int) ((((long) factorLeft) * ((long) (baseVolume << 16))) >> 16)) >> 16);
                int factorRight = (int) ((((long) rightDist) << 16) / ((long) fpMaxObjectDistance[i2]));
                int volumeRight = baseVolume - (((int) ((((long) factorRight) * ((long) (baseVolume << 16))) >> 16)) >> 16);
                if (sfxJustTriggered[i2]) {
                    sfxJustTriggered[i2] = false;
                    boolean playIt = true;
                    if (aObject2.deleted) {
                        objectTrackers[i2] = null;
                        if (sfxKillWithObject[i2]) {
                            playIt = false;
                        }
                    } else {
                        sfxLooping[i2] = cDoesSfxLoop[i2];
                    }
                    if (playIt) {
                        SoundBank.sfxPlayStereo(i2, cDoesSfxLoop[i2], volumeLeft, volumeRight, 0);
                    }
                } else {
                    SoundBank.sfxSetVolumeStereo(i2, volumeLeft, volumeRight);
                }
            }
            if (!sfxLooping[i2] && !SoundBank.sfxIsPlaying(i2)) {
                objectTrackers[i2] = null;
            }
        }
    }

    private static void processVox() {
        int dt = GameApp.fp_deltatime;
        fpTimerCivilianSpotting -= dt;
        if (fpTimerCivilianSpotting < 0) {
            fpTimerCivilianSpotting = 0;
        }
        fpTimerCopSpotting -= dt;
        if (fpTimerCopSpotting < 0) {
            fpTimerCopSpotting = 0;
        }
        fpTimerCopShooting -= dt;
        if (fpTimerCopShooting < 0) {
            fpTimerCopShooting = 0;
        }
        fpTimerSoldierShooting -= dt;
        if (fpTimerSoldierShooting < 0) {
            fpTimerSoldierShooting = 0;
        }
        fpTimerSoldierSuccess -= dt;
        if (fpTimerSoldierSuccess < 0) {
            fpTimerSoldierSuccess = 0;
        }
        fpTimerFarmerShooting -= dt;
        if (fpTimerFarmerShooting < 0) {
            fpTimerFarmerShooting = 0;
        }
        fpTimerRedneckSpotting -= dt;
        if (fpTimerRedneckSpotting < 0) {
            fpTimerRedneckSpotting = 0;
        }
        fpTimerRedneckShooting -= dt;
        if (fpTimerRedneckShooting < 0) {
            fpTimerRedneckShooting = 0;
        }
        fpTimerCivilianRunning -= dt;
        if (fpTimerCivilianRunning < 0) {
            fpTimerCivilianRunning = 0;
        }
        fpTimerRedneckRunning -= dt;
        if (fpTimerRedneckRunning < 0) {
            fpTimerRedneckRunning = 0;
        }
    }

    private static boolean amInDesert(int playerX) {
        return playerX < 1760 || playerX > 5584;
    }

    private static void processAmbient() {
        int playerXpos = GameLogic.player.fpPos[0] >> 16;
        boolean inDesert = amInDesert(playerXpos);
        if (musicFadeState == 0) {
            if (FrontEnd.gameMusic) {
                if (musicCurrentPlaying != 1) {
                    musicPlay(1);
                }
            } else if (inDesert && musicCurrentPlaying != 4) {
                musicPlay(4);
            } else if (!inDesert && musicCurrentPlaying != 3) {
                musicPlay(3);
            }
        }
    }

    public static void process() {
        if (!sfxPaused) {
            processAmbient();
            processVox();
            processVoxQueue();
            processMusicFades();
            processMusicPlaylistQueue();
            shipLowEnergyAlert();
            processObjectEffects();
        }
    }

    public static int getCurrentMusicPlaying() {
        return musicCurrentPlaying;
    }

    public static int getCurrentMusicVolume() {
        if (musicCurrentPlaying < 0) {
            return 0;
        }
        return musicVolumes[musicCurrentPlaying];
    }

    public static int getMusicVolume(int musicIndex) {
        if (musicIndex < 0) {
            return 0;
        }
        return musicVolumes[musicIndex];
    }
}
