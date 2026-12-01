package com.fgol.game;

import com.fgol.lib.gfx.BaseScreen;
import com.fgol.lib.gfx.GfxUtils;
import com.fgol.lib.gfx.ImageSequence;
import com.fgol.lib.gfx.ImageSet;
import com.fgol.lib.sys.FixedPoint;
import com.fgol.platform.graphics.fgolGraphics;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
class Effects {
    public static final int cMaxEffects = 400;
    public static final int eBlendAdd = 1;
    public static final int eBlendNormal = 0;
    public static final int eDrawLayerBack = 0;
    public static final int eDrawLayerDefault = 2;
    public static final int eDrawLayerFront = 2;
    public static final int eDrawLayerMiddle = 1;
    public static final int eEffectBloodSplatter = 5;
    public static final int eEffectBloodSquash = 6;
    public static final int eEffectCloudParticle = 3;
    public static final int eEffectCrystalRing = 17;
    public static final int eEffectDustExplosion = 0;
    public static final int eEffectDustParticle = 4;
    public static final int eEffectFlame = 11;
    public static final int eEffectHeadLight = 15;
    public static final int eEffectLargeExplosion = 2;
    public static final int eEffectMuzzleFlash = 13;
    public static final int eEffectOnFire = 7;
    public static final int eEffectRing = 8;
    public static final int eEffectShipSpark = 14;
    public static final int eEffectSmallExplosion = 1;
    public static final int eEffectSmoke = 12;
    public static final int eEffectSpark = 9;
    public static final int eEffectStrobe = 10;
    public static final int eEffectTailLight = 16;
    public static final int eFlagFireColors = 4;
    public static final int eFlagPointInMoveDir = 2;
    public static final int eFlagScaleAnimToFitLifeTime = 1;
    public static final int eNumEffects = 18;
    public static final int eNumParams = 23;
    public static final int eNumPresets = 50;
    public static final int eParamAnimRate = 21;
    public static final int eParamBlendMode = 6;
    public static final int eParamColor0 = 7;
    public static final int eParamColor1 = 8;
    public static final int eParamColorBlendDelay = 9;
    public static final int eParamEffectMax = 1;
    public static final int eParamEffectMin = 0;
    public static final int eParamFlags = 22;
    public static final int eParamLifeMax = 17;
    public static final int eParamLifeMin = 16;
    public static final int eParamRotSpeedMax = 19;
    public static final int eParamRotSpeedMin = 18;
    public static final int eParamSize0Max = 3;
    public static final int eParamSize0Min = 2;
    public static final int eParamSize1Max = 5;
    public static final int eParamSize1Min = 4;
    public static final int eParamSpawnRadiusX = 10;
    public static final int eParamSpawnRadiusY = 11;
    public static final int eParamSpawnRotRange = 20;
    public static final int eParamSpeedMax = 15;
    public static final int eParamSpeedMin = 14;
    public static final int eParamSpreadMax = 13;
    public static final int eParamSpreadMin = 12;
    public static final int ePresetAlienExplosion = 43;
    public static final int ePresetAlienSmokeCloud = 42;
    public static final int ePresetBlackSmokeCloud = 4;
    public static final int ePresetBlackSmokeTrail = 8;
    public static final int ePresetBlobFire = 24;
    public static final int ePresetBloodSplatter = 18;
    public static final int ePresetBloodSquash = 19;
    public static final int ePresetBlueSpark = 46;
    public static final int ePresetBlueStrobe = 49;
    public static final int ePresetBuildingBlackSmoke = 14;
    public static final int ePresetCarBlackSmoke = 13;
    public static final int ePresetCollectCrystalBlack = 31;
    public static final int ePresetCollectCrystalBlue = 30;
    public static final int ePresetCollectCrystalGreen = 29;
    public static final int ePresetCollectCrystalRed = 28;
    public static final int ePresetCollectCrystalRing = 32;
    public static final int ePresetDustExplosion = 0;
    public static final int ePresetElectricitySmokeCloud = 5;
    public static final int ePresetExhaustSmoke = 9;
    public static final int ePresetFireySpark = 23;
    public static final int ePresetFlame = 20;
    public static final int ePresetGroundDust = 27;
    public static final int ePresetLargeExplosion = 2;
    public static final int ePresetLongSmokeTrail = 7;
    public static final int ePresetLowHealthSmokeTrail = 12;
    public static final int ePresetMuzzleFlash = 26;
    public static final int ePresetNeonSpark = 22;
    public static final int ePresetPowerStationSmoke = 16;
    public static final int ePresetPowerStationThinSmoke = 17;
    public static final int ePresetRedSpark = 44;
    public static final int ePresetRedStrobe = 47;
    public static final int ePresetRing = 21;
    public static final int ePresetRocketSmokeTrail = 10;
    public static final int ePresetRocketSmokeTrail2 = 41;
    public static final int ePresetRubbleBlackSmoke = 15;
    public static final int ePresetRubbleFire = 25;
    public static final int ePresetShipGroundDust = 40;
    public static final int ePresetShipSparkBig = 37;
    public static final int ePresetShipSparkSmall = 36;
    public static final int ePresetShipWarpInRing = 38;
    public static final int ePresetShipWarpInRingSmall = 39;
    public static final int ePresetShortSmokeTrail = 6;
    public static final int ePresetSmallExplosion = 1;
    public static final int ePresetSmokeCloud = 3;
    public static final int ePresetTankShellSmokeTrail = 11;
    public static final int ePresetWarpIntro = 35;
    public static final int ePresetWarpRing = 33;
    public static final int ePresetWarpVanish = 34;
    public static final int ePresetWhiteSpark = 45;
    public static final int ePresetWhiteStrobe = 48;
    private ImageSequence[] gfxEffects = new ImageSequence[18];
    private ImageSet isEffects;
    public static Effects instance = null;
    private static String[] effectNames = {"dust-explosion", "small-explosion", "large-explosion", "cloud-particle", "dust-particle", "gib-explode", "gib-explode-wide", "onfire", "fx-ring", "spark", "strobe-flare", "flame", "smoke", "muzzle-flash", "saucer-arc", "headlights", "brakelight", "crystal-pickup-ring"};
    private static int[][] presetTable = {new int[]{0, 0, 98304, 98304, 65536, 65536, 0, -1, -1, 0, 0, 0, 0, 0, 0, 0, 65536, 98304, 0, 0, 8388608, 65536, 1}, new int[]{1, 1, 65536, 65536, 65536, 65536, 1, -8355712, -8355712, 0, 65536, 65536, 0, 0, 0, 0, 65536, 98304, 0, 0, 0, 65536, 1}, new int[]{2, 2, 114688, 131072, 65536, 65536, 0, -1, -1, 0, 0, 0, 0, 0, 0, 0, 49152, 65536, 0, 0, 8388608, 65536, 1}, new int[]{3, 3, 16384, 32768, 98304, 131072, 0, -8355712, 8421504, 49152, 262144, 32768, 65536, 32768, 65536, 98304, 131072, 163840, -2097152, 2097152, 8388608, 65536, 0}, new int[]{3, 3, 16384, 32768, 98304, 131072, 0, -12566464, 4210752, 49152, 262144, 32768, 65536, 32768, 65536, 98304, 131072, 163840, -2097152, 2097152, 8388608, 65536, 0}, new int[]{3, 3, 16384, 32768, 98304, 131072, 0, -12566464, 4210752, 49152, 262144, 32768, 65536, 32768, 65536, 98304, 65536, 81920, -2097152, 2097152, 8388608, 65536, 0}, new int[]{3, 3, 8192, 10922, 98304, 131072, 0, -10461088, 6316128, 49152, 32768, 32768, -65536, 65536, 0, 32768, 32768, 49152, -2097152, 2097152, 8388608, 65536, 0}, new int[]{3, 3, 8192, 10922, 98304, 131072, 0, -10461088, 6316128, 49152, 32768, 32768, -65536, 65536, 0, 32768, 131072, 163840, -2097152, 2097152, 8388608, 65536, 0}, new int[]{3, 3, 8192, 10922, 98304, 131072, 0, -15724528, 1052688, 49152, 32768, 32768, -65536, 65536, 0, 32768, 131072, 163840, -2097152, 2097152, 8388608, 65536, 0}, new int[]{12, 12, 8192, 16384, 0, 0, 1, -1, -16777216, 49152, 0, 0, -65536, 65536, 0, 32768, 8192, 16384, -2097152, 2097152, 8388608, 65536, 0}, new int[]{12, 12, 16384, 21845, 131072, 196608, 1, -1, -16777216, 32768, 16384, 16384, -65536, 65536, 0, 16384, FixedPoint.stringToFP("0.4"), FixedPoint.stringToFP("0.5"), -2097152, 2097152, 8388608, 65536, 0}, new int[]{12, 12, 21845, 32768, 98304, 131072, 1, -4144960, -16777216, 32768, 32768, 65536, -65536, 65536, 16384, 32768, FixedPoint.stringToFP("0.8"), FixedPoint.stringToFP("1.0"), -2097152, 2097152, 8388608, 65536, 0}, new int[]{3, 3, 8192, 10922, 98304, 131072, 0, 1348493408, 6316128, 49152, 32768, 32768, -65536, 65536, 0, 32768, 32768, 49152, -2097152, 2097152, 8388608, 65536, 0}, new int[]{3, 3, 16384, 32768, 98304, 131072, 0, -12566464, 4210752, 49152, 262144, 32768, 49152, 65536, 655360, 786432, 81920, 98304, -2097152, 2097152, 8388608, 65536, 0}, new int[]{3, 3, 16384, 32768, 98304, 131072, 0, -12566464, 4210752, 49152, 262144, 32768, 49152, 65536, 327680, 393216, 163840, 196608, -2097152, 2097152, 8388608, 65536, 0}, new int[]{3, 3, 16384, 32768, 98304, 131072, 0, -12566464, 4210752, 49152, 655360, 32768, 49152, 65536, 65536, 81920, 163840, 196608, -1048576, 1048576, 8388608, 65536, 0}, new int[]{12, 12, 65536, 131072, 163840, 196608, 1, -8355712, -16777216, 49152, 262144, 32768, FixedPoint.stringToFP("0.9"), 65536, 458752, 524288, 163840, 196608, -2097152, 2097152, 8388608, 65536, 0}, new int[]{12, 12, 65536, 131072, 163840, 196608, 1, -8355712, -16777216, 49152, 262144, 32768, FixedPoint.stringToFP("0.9"), 65536, 983040, 1048576, 163840, 196608, -2097152, 2097152, 8388608, 65536, 0}, new int[]{5, 5, 65536, 98304, 65536, 65536, 0, -1, -1, 0, 0, 0, 0, 0, 0, 0, 49152, 65536, 0, 0, 8388608, 65536, 1}, new int[]{6, 6, 262144, 327680, 65536, 65536, 0, -1, -1, 0, 0, 0, 0, 0, 0, 0, 49152, 65536, 0, 0, 8388608, 65536, 1}, new int[]{7, 7, 65536, 98304, 65536, 65536, 1, -1, -1, 0, 0, 0, 0, 0, 0, 0, 131072, 196608, 0, 0, 0, 65536, 0}, new int[]{8, 8, 32768, 32768, 131072, 131072, 1, -8323200, -16777216, 0, 131072, 131072, 0, 0, 0, 0, 32768, 49152, -8388608, 8388608, 8388608, 65536, 0}, new int[]{9, 9, 65536, 65536, 65536, 65536, 1, -12549889, -16777216, 0, 0, 0, -65536, 65536, 786432, 1310720, FixedPoint.stringToFP("0.1"), FixedPoint.stringToFP("0.15"), 0, 0, 0, 65536, 2}, new int[]{9, 9, 65536, 65536, 65536, 65536, 1, -32704, -16777216, 0, 0, 0, -65536, 65536, 786432, 1310720, FixedPoint.stringToFP("0.1"), FixedPoint.stringToFP("0.15"), 0, 0, 0, 65536, 2}, new int[]{11, 11, 65536, 65536, 65536, 65536, 1, -32704, -8388608, 49152, 32768, 32768, 49152, 65536, 524288, 655360, 65536, 81920, -2097152, 2097152, 8388608, 65536, 4}, new int[]{11, 11, 65536, 65536, 65536, 65536, 1, -49120, -16777216, 49152, 196608, 0, 49152, 65536, 131072, 163840, 131072, 163840, -2097152, 2097152, 8388608, 65536, 4}, new int[]{13, 13, 65536, 65536, 65536, 65536, 1, -32704, -32704, 0, 0, 0, 0, 0, 0, 0, 4096, 4096, 0, 0, 0, 65536, 1}, new int[]{4, 4, 16384, 32768, 98304, 131072, 0, -1, 16777215, 0, 32768, 32768, 65536, 32768, 524288, 98304, 32768, 49152, -2097152, 2097152, 8388608, 65536, 0}, new int[]{10, 10, 131072, 196608, 98304, 131072, 1, -32640, -16777216, 0, 131072, 131072, -65536, 65536, 393216, 786432, 16384, 21845, -524288, 524288, 8388608, 65536, 0}, new int[]{10, 10, 131072, 196608, 98304, 131072, 1, -8323200, -16777216, 0, 131072, 131072, -65536, 65536, 393216, 786432, 16384, 21845, -524288, 524288, 8388608, 65536, 0}, new int[]{10, 10, 131072, 196608, 98304, 131072, 1, -8355585, -16777216, 0, 131072, 131072, -65536, 65536, 393216, 786432, 16384, 21845, -524288, 524288, 8388608, 65536, 0}, new int[]{10, 10, 131072, 196608, 98304, 131072, 1, -1, -16777216, 0, 131072, 131072, -65536, 65536, 393216, 786432, 32768, 49152, -524288, 524288, 8388608, 65536, 0}, new int[]{17, 17, 65536, 98304, 98304, 131072, 1, -1, -16777216, 0, 0, 0, -65536, 65536, 196608, 393216, 16384, 16384, -524288, 524288, 8388608, 65536, 0}, new int[]{8, 8, 131072, 32768, 0, 0, 1, -12566273, -12566273, 0, 0, 0, 65536, 65536, 2097152, 2097152, 65536, 65536, 0, 0, 0, 65536, 0}, new int[]{10, 10, 131072, 196608, 196608, 262144, 1, -1, -16777216, 0, 131072, 98304, -65536, 65536, 524288, 786432, 65536, 98304, -524288, 524288, 8388608, 65536, 0}, new int[]{10, 10, 524288, 393216, 0, 0, 1, -16777216, -8355585, 0, 262144, 196608, -65536, 65536, 524288, 786432, 65536, 98304, -524288, 524288, 8388608, 65536, 0}, new int[]{14, 14, 65536, 65536, 65536, 98304, 1, -65281, -16777216, 0, 0, 0, 131072, 131072, 0, 0, 65536, 65536, 0, 0, 0, 65536, 0}, new int[]{14, 14, 98304, 98304, 98304, 98304, 1, -8355585, -16777216, 0, 0, 0, 131072, 131072, 0, 0, 196608, 196608, 0, 0, 0, 65536, 0}, new int[]{8, 8, 65536, 65536, 131072, 131072, 0, -1, -1, 0, 0, 0, 131072, 131072, 0, 0, 196608, 196608, 0, 0, 0, 65536, 0}, new int[]{8, 8, 6553, 6553, 65536, 65536, 0, -1, -1, 0, 0, 0, 131072, 131072, 0, 0, 65536, 65536, 0, 0, 0, 65536, 0}, new int[]{4, 4, 16384, 32768, 81920, 98304, 0, -1, -1, 0, 131072, 32768, 65536, 98304, 65536, 131072, 65536, 65536, -1048576, 1048576, 8388608, 65536, 0}, new int[]{12, 12, 16384, 21845, 131072, 196608, 1, -16712718, -16777216, 32768, 16384, 16384, -65536, 65536, 0, 16384, FixedPoint.stringToFP("0.4"), FixedPoint.stringToFP("0.5"), -2097152, 2097152, 8388608, 65536, 0}, new int[]{3, 3, 16384, 32768, 98304, 131072, 0, -16712718, 64498, 49152, 262144, 32768, 65536, 32768, 65536, 98304, 131072, 163840, -2097152, 2097152, 8388608, 65536, 0}, new int[]{2, 2, 114688, 131072, 65536, 65536, 0, -16712718, -16712718, 0, 0, 0, 0, 0, 0, 0, 49152, 65536, 0, 0, 8388608, 65536, 1}, new int[]{9, 9, 65536, 65536, 65536, 131072, 1, -65536, -16777216, 0, 0, 0, -262144, 262144, 262144, 524288, FixedPoint.stringToFP("0.25"), FixedPoint.stringToFP("1.0"), 0, 0, 0, 65536, 2}, new int[]{9, 9, 65536, 65536, 65536, 131072, 1, -1, -16777216, 0, 0, 0, -262144, 262144, 262144, 524288, FixedPoint.stringToFP("0.25"), FixedPoint.stringToFP("1.0"), 0, 0, 0, 65536, 2}, new int[]{9, 9, 65536, 65536, 65536, 131072, 1, -16776961, -16777216, 0, 0, 0, -262144, 262144, 262144, 524288, FixedPoint.stringToFP("0.25"), FixedPoint.stringToFP("1.0"), 0, 0, 0, 65536, 2}, new int[]{10, 10, 131072, 196608, 98304, 131072, 1, -65536, -16777216, 0, 0, 0, 0, 0, 0, 0, FixedPoint.stringToFP("0.25"), FixedPoint.stringToFP("1.0"), 0, 0, 0, 65536, 0}, new int[]{10, 10, 131072, 196608, 98304, 131072, 1, -1, -16777216, 0, 0, 0, 0, 0, 0, 0, FixedPoint.stringToFP("0.25"), FixedPoint.stringToFP("1.0"), 0, 0, 0, 65536, 0}, new int[]{10, 10, 131072, 196608, 98304, 131072, 1, -16776961, -16777216, 0, 0, 0, 0, 0, 0, 0, FixedPoint.stringToFP("0.25"), FixedPoint.stringToFP("1.0"), 0, 0, 0, 65536, 0}};
    public static AnimSprite[] animSprite = new AnimSprite[400];
    public static boolean[] active = new boolean[400];
    public static int[] presetID = new int[400];
    public static int[] fpPosX = new int[400];
    public static int[] fpPosY = new int[400];
    public static int[] fpVelX = new int[400];
    public static int[] fpVelY = new int[400];
    public static int[] fpRot = new int[400];
    public static int[] fpRotSpeed = new int[400];
    public static int[] fpLifeTime = new int[400];
    public static int[] fpLifeTimeMax = new int[400];
    public static int[] color0 = new int[400];
    public static int[] color1 = new int[400];
    public static int[] fpColorBlendStartTime = new int[400];
    public static int[] fpSize0 = new int[400];
    public static int[] fpSize1 = new int[400];
    public static int[] fpSize = new int[400];
    public static int[] flags = new int[400];
    public static int[] drawLayer = new int[400];
    public static boolean[] useScreenCoordinates = new boolean[400];

    public Effects() {
        instance = this;
        this.isEffects = new ImageSet("/effects.is", false);
        for (int i = 0; i < 18; i++) {
            this.gfxEffects[i] = this.isEffects.getImageSequence(effectNames[i]);
            if (this.gfxEffects[i] == null) {
            }
        }
        reset();
    }

    public void reset() {
        for (int i = 0; i < 400; i++) {
            if (animSprite[i] == null) {
                animSprite[i] = new AnimSprite();
            }
            active[i] = false;
        }
    }

    public void reload() {
        this.isEffects.reloadImages();
    }

    public void unload() {
        this.isEffects.unloadImages();
    }

    public int create(int preset, int numSpawn, int[] pos, int fpLocalScale) {
        return create(preset, numSpawn, pos, fpLocalScale, 2, false);
    }

    public int create(int preset, int numSpawn, int[] pos, int fpLocalScale, int _drawLayer) {
        return create(preset, numSpawn, pos, fpLocalScale, _drawLayer, false);
    }

    public int create(int preset, int numSpawn, int[] pos, int fpLocalScale, int _drawLayer, boolean _useScreenCoordinates) {
        int lastCreatedIndex = -1;
        for (int i = 0; i < 400; i++) {
            if (!active[i]) {
                presetID[i] = preset;
                int[] table = presetTable[preset];
                int id = GameLogic.randRange(table[0], table[1]);
                fpSize0[i] = GameLogic.randRange(table[2], table[3]);
                fpSize1[i] = (int) ((((long) fpSize0[i]) * ((long) GameLogic.randRange(table[4], table[5]))) >> 16);
                if (fpLocalScale != 65536) {
                    fpSize0[i] = (int) ((((long) fpSize0[i]) * ((long) fpLocalScale)) >> 16);
                    fpSize1[i] = (int) ((((long) fpSize1[i]) * ((long) fpLocalScale)) >> 16);
                }
                fpSize[i] = fpSize0[i];
                fpLifeTime[i] = 0;
                fpLifeTimeMax[i] = GameLogic.randRange(table[16], table[17]);
                fpColorBlendStartTime[i] = (int) ((((long) fpLifeTimeMax[i]) * ((long) table[9])) >> 16);
                int spawnRX = table[10];
                int spawnRY = table[11];
                if (fpLocalScale != 65536) {
                    spawnRX = (int) ((((long) spawnRX) * ((long) fpLocalScale)) >> 16);
                    spawnRY = (int) ((((long) spawnRY) * ((long) fpLocalScale)) >> 16);
                }
                if (_useScreenCoordinates) {
                    spawnRX = (int) ((((long) spawnRX) * ((long) TiledLevel.cfpScreenPixelsPerMetreX)) >> 16);
                    spawnRY = (int) ((((long) spawnRY) * ((long) TiledLevel.cfpScreenPixelsPerMetreY)) >> 16);
                }
                fpPosX[i] = pos[0] + GameLogic.randRange(-spawnRX, spawnRX);
                fpPosY[i] = pos[1] + GameLogic.randRange(-spawnRY, spawnRY);
                int speed = GameLogic.randRange(table[14], table[15]);
                int spread = GameLogic.randRange(table[12], table[13]);
                int ang = spread << 6;
                if (GameLogic.randBoolean()) {
                    ang = 8388608 - ang;
                }
                int ang2 = ang & 16777215;
                int speed2 = (int) ((((long) speed) * ((long) fpLocalScale)) >> 16);
                fpVelX[i] = (int) ((((long) speed2) * ((long) FixedPoint.sinLut(4194304 + ang2))) >> 16);
                fpVelY[i] = (int) ((((long) speed2) * ((long) (-FixedPoint.sinLut(ang2)))) >> 16);
                if (_useScreenCoordinates) {
                    fpVelX[i] = (int) ((((long) fpVelX[i]) * ((long) TiledLevel.cfpScreenPixelsPerMetreX)) >> 16);
                    fpVelY[i] = (int) ((((long) fpVelY[i]) * ((long) TiledLevel.cfpScreenPixelsPerMetreY)) >> 16);
                }
                flags[i] = table[22];
                drawLayer[i] = _drawLayer;
                int fpRotRange = table[20];
                fpRot[i] = fpRotRange == 0 ? 0 : GameLogic.randRange(-fpRotRange, fpRotRange) & 16777215;
                int fpRotSpeedMin = table[18];
                int fpRotSpeedMax = table[19];
                fpRotSpeed[i] = (fpRotSpeedMin == 0 && fpRotSpeedMax == 0) ? 0 : GameLogic.randRange(fpRotSpeedMin, fpRotSpeedMax);
                if ((flags[i] & 2) != 0) {
                    fpRot[i] = (4194304 - ang2) & 16777215;
                    fpRotSpeed[i] = 0;
                }
                color0[i] = table[7];
                color1[i] = table[8];
                if ((flags[i] & 4) != 0) {
                    int t = GameLogic.randRange(0, 65536);
                    color0[i] = GfxUtils.lerpColourWithAlpha(t, -61424, -32736);
                    color1[i] = -16777216;
                }
                useScreenCoordinates[i] = _useScreenCoordinates;
                active[i] = true;
                int fpRateScale = table[21];
                boolean loop = fpLifeTimeMax[i] > 0;
                if ((flags[i] & 1) != 0) {
                    int defaultAnimTime = this.gfxEffects[id].numFrames * 6553;
                    fpRateScale = fpLifeTimeMax[i] > 0 ? (int) ((((long) defaultAnimTime) << 16) / ((long) fpLifeTimeMax[i])) : 65536;
                    loop = false;
                }
                animSprite[i].startAnim(this.gfxEffects[id], id, loop, false, false, fpRateScale);
                animSprite[i].fpScale = (int) ((((long) fpSize[i]) * ((long) TiledLevel.fpCameraZoomScale)) >> 16);
                animSprite[i].tintColor = color0[i];
                animSprite[i].blendMode = table[6];
                lastCreatedIndex = i;
                numSpawn--;
                if (numSpawn == 0) {
                    break;
                }
            }
        }
        return lastCreatedIndex;
    }

    public void createMuzzleFlash(int[] muzzlePos, int[] dir, int fpLocalScale) {
        for (int j = 0; j < 2; j++) {
            int i = create(26, 1, muzzlePos, fpLocalScale, 2);
            if (i >= 0) {
                fpRot[i] = GameObj.getRotFromDirection(dir);
                int w = fpSize[i] >> 1;
                int[] iArr = fpPosX;
                iArr[i] = iArr[i] + ((int) ((((long) w) * ((long) dir[0])) >> 16));
                int[] iArr2 = fpPosY;
                iArr2[i] = iArr2[i] + ((int) ((((long) w) * ((long) dir[1])) >> 16));
            }
            fpLocalScale += fpLocalScale >> 2;
        }
    }

    public void process() {
        int dt = GameApp.fp_deltatime;
        for (int i = 0; i < 400; i++) {
            if (active[i]) {
                animSprite[i].animate(dt);
                boolean deleteUsingTimer = fpLifeTimeMax[i] > 0;
                if (!deleteUsingTimer && (animSprite[i].playFlags & 16) != 0) {
                    if (presetID[i] == 1 || presetID[i] == 2) {
                        GameSoundManager.playShipVox(171, false);
                    }
                    active[i] = false;
                } else {
                    int preset = presetID[i];
                    if (preset >= 0) {
                        int lifeTime = fpLifeTime[i];
                        int lifeTimeMax = fpLifeTimeMax[i];
                        int t = (int) ((((long) lifeTime) << 16) / ((long) lifeTimeMax));
                        int size0 = fpSize0[i];
                        int size1 = fpSize1[i];
                        if (size0 != size1) {
                            fpSize[i] = FixedPoint.linearInterpolate(t, size0, size1);
                        }
                        int[] iArr = presetTable[presetID[i]];
                        int col0 = color0[i];
                        int col1 = color1[i];
                        if (col0 != col1) {
                            int startTime = fpColorBlendStartTime[i];
                            if (startTime > 0) {
                                t = lifeTime <= startTime ? 0 : (int) ((((long) (lifeTime - startTime)) << 16) / ((long) (lifeTimeMax - startTime)));
                            }
                            AnimSprite animSprite2 = animSprite[i];
                            if (t != 0) {
                                col0 = t == 1 ? col1 : GfxUtils.lerpColourWithAlpha(t, col0, col1);
                            }
                            animSprite2.tintColor = col0;
                        }
                    }
                    if (deleteUsingTimer) {
                        int[] iArr2 = fpLifeTime;
                        iArr2[i] = iArr2[i] + dt;
                        if (fpLifeTime[i] >= fpLifeTimeMax[i]) {
                            active[i] = false;
                        }
                    }
                    int[] iArr3 = fpPosX;
                    iArr3[i] = iArr3[i] + ((int) ((((long) fpVelX[i]) * ((long) dt)) >> 16));
                    int[] iArr4 = fpPosY;
                    iArr4[i] = iArr4[i] + ((int) ((((long) fpVelY[i]) * ((long) dt)) >> 16));
                    int[] iArr5 = fpRot;
                    iArr5[i] = iArr5[i] + ((int) ((((long) fpRotSpeed[i]) * ((long) dt)) >> 16));
                    int[] iArr6 = fpRot;
                    iArr6[i] = iArr6[i] & 16777215;
                }
            }
        }
    }

    public void paint(fgolGraphics g, int layer) {
        for (int i = 0; i < 400; i++) {
            if (active[i] && drawLayer[i] == layer) {
                int wx = fpPosX[i];
                int wy = fpPosY[i];
                int sx = ((int) ((((long) (wx - TiledLevel.fpGameCameraX)) * ((long) TiledLevel.fpGameCameraScaleX)) >> 16)) >> 16;
                int sy = ((int) ((((long) (wy - TiledLevel.fpGameCameraY)) * ((long) TiledLevel.fpGameCameraScaleY)) >> 16)) >> 16;
                int sx2 = sx + (BaseScreen.displayWidth >> 1);
                int sy2 = sy + (BaseScreen.displayHeight >> 1);
                if (useScreenCoordinates[i]) {
                    sx2 = wx >> 16;
                    sy2 = wy >> 16;
                }
                animSprite[i].fpScale = (int) ((((long) fpSize[i]) * ((long) TiledLevel.fpCameraZoomScale)) >> 16);
                animSprite[i].fpRot = fpRot[i];
                animSprite[i].paint(g, sx2, sy2);
            }
        }
    }

    public ImageSequence getImageSequence(int effectID) {
        return this.gfxEffects[effectID];
    }

    public ImageSequence[] getGfxTable() {
        return this.gfxEffects;
    }
}
