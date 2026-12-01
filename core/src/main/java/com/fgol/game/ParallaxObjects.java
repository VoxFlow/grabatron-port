package com.fgol.game;

import com.fgol.lib.gfx.BaseScreen;
import com.fgol.lib.gfx.ImageSequence;
import com.fgol.lib.gfx.ImageSet;
import com.fgol.lib.sys.FixedPoint;
import com.fgol.platform.graphics.fgolGraphics;
import com.fgol.platform.graphics.fgolImage;
import java.lang.reflect.Array;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
class ParallaxObjects {
    private static final int cCloudMaxScale = 131072;
    private static final int cCloudMinScale = 32768;
    private static final int cMaxBirds = 5;
    private static final int cNumClouds = 40;
    private static final int cfpRoughWorldClip = 5242880;
    private static final int cfpScrollXFactor = 196608;
    private static final int cfpVirtualCanvasHeight = 67108864;
    private static final int cfpVirtualCanvasWidth = 67108864;
    private static final int eCloudAttrFrame = 3;
    private static final int eCloudAttrMax = 5;
    private static final int eCloudAttrTempScale = 4;
    private static final int eCloudAttrXpos = 0;
    private static final int eCloudAttrYpos = 1;
    private static final int eCloudAttrZpos = 2;
    private static final int eStarAttrAlpha = 3;
    private static final int eStarAttrAnim = 2;
    private static final int eStarAttrMax = 4;
    private static final int eStarAttrXpos = 0;
    private static final int eStarAttrYpos = 1;
    private static ImageSequence gfxBird = null;
    private static ImageSequence gfxClouds = null;
    private static ImageSequence gfxStars1 = null;
    private static ImageSequence gfxStars2 = null;
    private static int iCloudMaxWidth = 0;
    public static fgolImage imgBackground = null;
    private static int numActiveBirds = 0;
    public static final int poA51ParallaxAircraft = 4;
    public static final int poA51ParallaxFence = 6;
    public static final int poA51ParallaxHanger = 2;
    public static final int poA51ParallaxOutbuilding = 0;
    public static final int poA51ParallaxRaydome = 3;
    public static final int poA51ParallaxSpyplane = 5;
    public static final int poA51ParallaxWatertower = 1;
    public static final int poDesertClutterCactus1 = 13;
    public static final int poDesertClutterCactus2 = 14;
    public static final int poDesertClutterCactus3 = 15;
    public static final int poDesertClutterCactus4 = 16;
    public static final int poDesertClutterRock1 = 17;
    public static final int poDesertClutterRock2 = 18;
    public static final int poDesertClutterRock3 = 20;
    public static final int poDesertClutterRock4 = 19;
    public static final int poFarmParallaxFence1 = 12;
    public static final int poFarmParallaxFence2 = 11;
    public static final int poFarmParallaxFence3 = 10;
    public static final int poFarmParallaxHarvester = 9;
    public static final int poFarmParallaxHaybale2 = 8;
    public static final int poFarmParallaxShack = 7;
    public static final int poHighwaySign1 = 35;
    public static final int poHighwaySign2 = 36;
    public static final int poHighwaySign3 = 37;
    public static final int poHighwaySign4 = 38;
    public static final int poNumParallaxObjects = 39;
    public static final int poRoadsign1 = 26;
    public static final int poRoadsign2 = 27;
    public static final int poRoadsign3 = 28;
    public static final int poRoadsign4 = 29;
    public static final int poRoadsign5 = 30;
    public static final int poRoadsign6 = 31;
    public static final int poRoadsign7 = 32;
    public static final int poRoadsign8 = 33;
    public static final int poRoadsign9 = 34;
    public static final int poVegas1 = 25;
    public static final int poVegas2 = 24;
    public static final int poVegas3 = 23;
    public static final int poVegas4 = 22;
    public static final int poVegas5 = 21;
    private static ImageSequence testIS;
    ImageSet isBackground;
    ImageSet isSky;
    private boolean objectAdded;
    TiledLevel tiledLevel;
    public static ParallaxObjects instance = null;
    private static int numUsedObjects = 0;
    private static int currentDisplayIndex = 0;
    private static int[][] objectList = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, 300, 3);
    private static final int cfpCloudTops = FixedPoint.stringToFP("140");
    private static final int cfpCloudBase = FixedPoint.stringToFP("60");
    private static int[][] cloudAttributes = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, 40, 5);
    private static final int cfpBirdMinXVel = FixedPoint.stringToFP("0.0");
    private static final int cfpBirdMaxXVel = FixedPoint.stringToFP("0.0");
    private static final int cfpBirdDeactivateDistance = FixedPoint.stringToFP("55.0");
    private static final int cfpBirdActivateDistance = FixedPoint.stringToFP("10.0");
    private static final int cfpBirdGenerateMaxTime = FixedPoint.stringToFP("2.0");
    private static final int cfpBirdGenerateMinTime = FixedPoint.stringToFP("1.0");
    private static final int cfpBirdGenerateMaxYpos = FixedPoint.stringToFP("220.0");
    private static final int cfpBirdGenerateMinYpos = FixedPoint.stringToFP("210.0");
    private static final int cfpBirdVelocity = FixedPoint.stringToFP("10.0");
    private static final int cfpBirdParallaxFactor = FixedPoint.stringToFP("0.7");
    private static int fpBirdTimer = 0;
    private static int[][] fpBirdsPos = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, 5, 2);
    private static int[][] fpBirdsVel = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, 5, 2);
    private static boolean[] birdsActive = new boolean[5];
    private static int cNumStars = 100;
    private static int cfpStarMinXPos = FixedPoint.stringToFP("0.0");
    private static int cfpStarMaxXPos = FixedPoint.stringToFP("1.0");
    private static int cfpStarMinYPos = FixedPoint.stringToFP("0.0");
    private static int cfpStarMaxYPos = FixedPoint.stringToFP("1.0");
    private static int cfpStarMinSeparation = FixedPoint.stringToFP("6.0");
    private static int cfpStarFalloffStart = FixedPoint.stringToFP("-10.0");
    private static int cfpStarFalloffDistance = FixedPoint.stringToFP("100.0");
    private static int[][] starAttributes = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, cNumStars, 4);
    private static String[] objectFilenames = {"a51-parallax-outbuilding", "a51-parallax-watertower", "a51-parallax-hanger", "a51-parallax-raydome", "a51-parallax-aircraft", "a51-parallax-spyplane", "a51-parallax-fence", "farm-parallax-shack", "farm-parallax-haybale2", "farm-parallax-harvester", "farm-parallax-fence3", "farm-parallax-fence2", "farm-parallax-fence1", "desert-clutter-cactus1", "desert-clutter-cactus2", "desert-clutter-cactus3", "desert-clutter-cactus4", "desert-clutter-rock1", "desert-clutter-rock2", "desert-clutter-rock4", "desert-clutter-rock3", "vegas4", "vegas3", "vegas2", "vegas1", "vegas0", "roadsign1", "roadsign2", "roadsign3", "roadsign4", "roadsign5", "roadsign6", "roadsign7", "roadsign8", "roadsign8", "highway-sign1", "highway-sign2", "highway-sign3", "highway-sign4"};
    static int[][] objectOffsets = {new int[]{0, 0, 49152, 65536}, new int[]{0, 0, 49152, 65536}, new int[]{0, 0, 49152, 65536}, new int[]{0, 0, 49152, 65536}, new int[]{0, 0, 49152, 65536}, new int[]{0, 0, 49152, 65536}, new int[]{0, 0, 49152, 65536}, new int[]{0, 0, 49152, 65536}, new int[]{0, 0, 49152, 65536}, new int[]{0, 0, 49152, 65536}, new int[]{0, 0, 57344, 65536}, new int[]{0, 0, 57344, 65536}, new int[]{0, 0, 57344, 65536}, new int[]{0, 0, 57344, 65536}, new int[]{0, 0, 57344, 65536}, new int[]{0, 0, 57344, 65536}, new int[]{0, 0, 57344, 65536}, new int[]{0, 0, 49152, 65536}, new int[]{0, 0, 49152, 65536}, new int[]{0, 0, 49152, 65536}, new int[]{0, 0, 49152, 65536}, new int[]{0, 0, 49152, 65536}, new int[]{0, 0, 49152, 65536}, new int[]{0, 0, 49152, 65536}, new int[]{0, 0, 49152, 65536}, new int[]{0, 0, 49152, 65536}, new int[]{0, 0, 49152, 65536}, new int[]{0, 0, 49152, 65536}, new int[]{0, 0, 49152, 65536}, new int[]{0, 0, 49152, 65536}, new int[]{0, 0, 49152, 65536}, new int[]{0, 0, 49152, 65536}, new int[]{0, 0, 49152, 65536}, new int[]{0, 0, 49152, 65536}, new int[]{0, 0, 49152, 65536}, new int[]{0, 0, 49152, 65536}, new int[]{0, 0, 49152, 65536}, new int[]{0, 0, 49152, 65536}, new int[]{0, 0, 49152, 65536}};
    private int level = -1;
    ImageSequence[] gfxParallaxObjects = new ImageSequence[39];
    AnimSprite animSpriteTemp = new AnimSprite();
    private AnimSprite[] animSpritesBird = new AnimSprite[5];
    int fp_t = 0;
    int fp_time = 0;
    private int[] objectExtents = new int[4];
    int[] tempStart = new int[2];

    public ParallaxObjects() {
        instance = this;
        this.isBackground = new ImageSet("/background.is", false);
        this.isSky = new ImageSet("/sky.is", false);
        this.objectAdded = false;
        fpBirdTimer = 0;
        numActiveBirds = 0;
        for (int i = 0; i < 5; i++) {
            birdsActive[i] = false;
            this.animSpritesBird[i] = new AnimSprite();
        }
    }

    public void loadBackgroundImages() {
        numUsedObjects = 0;
        this.isSky.reloadImages();
        this.isBackground.reloadImages();
        for (int i = 0; i < 39; i++) {
            this.gfxParallaxObjects[i] = this.isBackground.getImageSequence(objectFilenames[i]);
        }
        gfxBird = this.isBackground.getImageSequence("bird-flying");
        gfxClouds = this.isSky.getImageSequence("cloud");
        int widestCloudWidth = 0;
        for (int i2 = 0; i2 < gfxClouds.numFrames; i2++) {
            int width = gfxClouds.getRectWidth(i2);
            if (width > widestCloudWidth) {
                widestCloudWidth = width;
            }
        }
        iCloudMaxWidth = ((int) ((((long) (widestCloudWidth << 16)) * 131072) >> 16)) >> 16;
        for (int i3 = 0; i3 < 40; i3++) {
            cloudAttributes[i3][0] = GameLogic.randRange(0, 67108864);
            cloudAttributes[i3][1] = GameLogic.randRange(0, 67108864);
            cloudAttributes[i3][2] = GameLogic.randRange(0, 67108864);
            cloudAttributes[i3][3] = GameLogic.randRange(0, 7);
            cloudAttributes[i3][4] = GameLogic.randRange(32768, 131072);
        }
        gfxStars1 = this.isSky.getImageSequence("star1");
        gfxStars2 = this.isSky.getImageSequence("star2");
        for (int i4 = 0; i4 < cNumStars; i4++) {
            int[] myPos = new int[2];
            int[] theirPos = new int[2];
            int fpYFrac = 0;
            int numberOfStarsThatWeAreFarEnoughAwayFrom = 0;
            while (numberOfStarsThatWeAreFarEnoughAwayFrom < i4) {
                myPos[0] = GameLogic.randRange(cfpStarMinXPos, cfpStarMaxXPos) * BaseScreen.displayWidth;
                fpYFrac = GameLogic.randRange(cfpStarMinYPos, cfpStarMaxYPos);
                myPos[1] = BaseScreen.displayHeight * fpYFrac;
                for (int j = 0; j < i4; j++) {
                    theirPos[0] = starAttributes[j][0];
                    theirPos[1] = starAttributes[j][1];
                    if (!GameObj.isPointInsideRangeOfPoint(myPos, theirPos, cfpStarMinSeparation)) {
                        numberOfStarsThatWeAreFarEnoughAwayFrom++;
                    }
                }
            }
            starAttributes[i4][0] = myPos[0];
            starAttributes[i4][1] = myPos[1];
            starAttributes[i4][2] = GameLogic.randRange(0, 1);
            starAttributes[i4][3] = 65536 - fpYFrac;
        }
    }

    void process() {
        int birdDistance;
        int dt = GameApp.fp_deltatime;
        if (numActiveBirds != 0) {
            for (int i = 0; i < 5; i++) {
                if (birdsActive[i]) {
                    int fpMovement = (int) ((((long) dt) * ((long) fpBirdsVel[i][0])) >> 16);
                    int[] iArr = fpBirdsPos[i];
                    iArr[0] = iArr[0] + fpMovement;
                    int deactivateDistance = (int) ((((long) (TiledLevel.fpDisplayWidthMetres / 2)) * ((long) FixedPoint.stringToFP("1.1"))) >> 16);
                    int deactivateDistance2 = (int) ((((long) deactivateDistance) << 16) / ((long) cfpBirdParallaxFactor));
                    int i2 = fpBirdsPos[i][0];
                    TiledLevel tiledLevel = this.tiledLevel;
                    if (i2 - TiledLevel.fpGameCameraX < 0) {
                        int i3 = fpBirdsPos[i][0];
                        TiledLevel tiledLevel2 = this.tiledLevel;
                        birdDistance = -(i3 - TiledLevel.fpGameCameraX);
                    } else {
                        int i4 = fpBirdsPos[i][0];
                        TiledLevel tiledLevel3 = this.tiledLevel;
                        birdDistance = i4 - TiledLevel.fpGameCameraX;
                    }
                    if (birdDistance > deactivateDistance2) {
                        birdsActive[i] = false;
                        numActiveBirds--;
                        if (numActiveBirds == 0) {
                            fpBirdTimer = GameLogic.randRange(cfpBirdGenerateMinTime, cfpBirdGenerateMaxTime);
                        }
                    }
                    this.animSpritesBird[i].animate(dt);
                }
            }
            return;
        }
        fpBirdTimer -= GameApp.fp_deltatime;
        if (fpBirdTimer <= 0) {
            fpBirdTimer = 0;
            int numBirdsToSpawn = GameLogic.randRange(1, 5);
            int yposbase = GameLogic.randRange(cfpBirdGenerateMinYpos, cfpBirdGenerateMaxYpos);
            for (int i5 = 0; i5 < numBirdsToSpawn; i5++) {
                this.animSpritesBird[i5].startAnim(gfxBird, 0, true, false, false, 65536);
                this.animSpritesBird[i5].flipped = GameLogic.player.fpVel[0] > 0;
                this.animSpritesBird[i5].fpRot = 0;
                this.animSpritesBird[i5].fpScale = 65536;
                this.animSpritesBird[i5].frame = GameLogic.randRange(0, this.animSpritesBird[i5].gfx.numFrames - 1);
                birdsActive[i5] = true;
                int fpHorizontalDisplacement = (int) ((((long) (TiledLevel.fpDisplayWidthMetres / 2)) << 16) / ((long) cfpBirdParallaxFactor));
                if (!this.animSpritesBird[i5].flipped) {
                    fpHorizontalDisplacement = -fpHorizontalDisplacement;
                }
                int[] iArr2 = fpBirdsPos[i5];
                TiledLevel tiledLevel4 = this.tiledLevel;
                iArr2[0] = TiledLevel.fpGameCameraX + fpHorizontalDisplacement;
                int[] iArr3 = fpBirdsPos[i5];
                iArr3[0] = iArr3[0] + GameLogic.randRange(-131072, 131072);
                fpBirdsPos[i5][1] = ((GameLogic.randRange(-5, 5) * 2) << 16) + yposbase;
                fpBirdsVel[i5][0] = this.animSpritesBird[i5].flipped ? -cfpBirdVelocity : cfpBirdVelocity;
                numActiveBirds++;
            }
        }
    }

    void draw(fgolGraphics g, ImageSequence gfx, int idx, int y, int fp_z) {
    }

    private int MakeColour(int r, int g, int b, int a) {
        return (a << 24) + (b << 16) + (g << 8) + r;
    }

    void paintUndergroundGradient(fgolGraphics g) {
        int totalXScale = (int) ((((long) TiledLevel.fpCameraZoomScale) * ((long) TiledLevel.mapXScale[1])) >> 16);
        int totalYScale = (int) ((((long) TiledLevel.fpCameraZoomScale) * ((long) TiledLevel.mapYScale[1])) >> 16);
        int x0 = (int) ((((long) (TiledLevel.m_x << 16)) * ((long) totalXScale)) >> 16);
        int y0 = (int) ((((long) (TiledLevel.m_y << 16)) * ((long) totalYScale)) >> 16);
        int x1 = x0 + ((BaseScreen.displayWidth >> 1) << 16);
        int y1 = y0 + ((BaseScreen.displayHeight >> 1) << 16) + ((int) ((((long) TiledLevel.realTileHeight) * ((long) TiledLevel.cfpLayer1Offset)) >> 16));
        int x2 = -x1;
        int y2 = -y1;
        int rectX0 = 67108864 - x2;
        int rectY0 = 67108864 - y2;
        int rectX1 = 83886080 - x2;
        int rectY1 = 83886080 - y2;
        int rectX2 = ((int) ((((long) rectX0) * ((long) totalXScale)) >> 16)) >> 16;
        int rectX3 = ((int) ((((long) rectX1) * ((long) totalXScale)) >> 16)) >> 16;
        int rectY2 = ((int) ((((long) rectY0) * ((long) totalYScale)) >> 16)) >> 16;
        int rectY3 = ((int) ((((long) rectY1) * ((long) totalYScale)) >> 16)) >> 16;
        if (rectX2 < 0) {
            rectX2 = 0;
        }
        if (rectX3 < 0) {
            rectX3 = 0;
        }
        if (rectY2 < 0) {
            rectY2 = 0;
        }
        if (rectY3 < 0) {
            rectY3 = 0;
        }
        if (rectX2 > BaseScreen.displayWidth) {
            rectX2 = BaseScreen.displayWidth;
        }
        if (rectX3 > BaseScreen.displayWidth) {
            rectX3 = BaseScreen.displayWidth;
        }
        if (rectY2 > BaseScreen.displayHeight) {
            rectY2 = BaseScreen.displayHeight;
        }
        if (rectY3 > BaseScreen.displayHeight) {
            rectY3 = BaseScreen.displayHeight;
        }
        g.fillRectVertexColoured(rectX2, rectY2, rectX3 - rectX2, rectY3 - rectY2, MakeColour(0, 0, 0, 255), MakeColour(0, 0, 0, 255), MakeColour(255, 255, 255, 255), MakeColour(255, 255, 255, 255));
    }

    void paintBackClouds(fgolGraphics g) {
        paint(g, false);
    }

    void paintFrontClouds(fgolGraphics g) {
        paint(g, true);
    }

    void paintFrontStars(fgolGraphics g) {
        paint(g, true);
    }

    void paintBird(fgolGraphics g) {
        for (int i = 0; i < 5; i++) {
            if (birdsActive[i]) {
                drawAnimSpriteAtDistance(g, this.animSpritesBird[i], fpBirdsPos[i][0], fpBirdsPos[i][1], cfpBirdParallaxFactor, cfpBirdParallaxFactor);
            }
        }
    }

    void paintObjects(fgolGraphics g) {
        TiledLevel tiledLevel = this.tiledLevel;
        int minX = TiledLevel.fpGameCameraX - 5242880;
        TiledLevel tiledLevel2 = this.tiledLevel;
        int maxX = TiledLevel.fpGameCameraX + 5242880;
        if (this.objectAdded) {
            boolean haveSwapped = true;
            while (haveSwapped) {
                haveSwapped = false;
                for (int i = 0; i < numUsedObjects - 1; i++) {
                    if (objectList[i + 1][1] < objectList[i][1]) {
                        int temp = objectList[i + 1][0];
                        objectList[i + 1][0] = objectList[i][0];
                        objectList[i][0] = temp;
                        int temp2 = objectList[i + 1][1];
                        objectList[i + 1][1] = objectList[i][1];
                        objectList[i][1] = temp2;
                        int temp3 = objectList[i + 1][2];
                        objectList[i + 1][2] = objectList[i][2];
                        objectList[i][2] = temp3;
                        haveSwapped = true;
                    }
                }
            }
            this.objectAdded = false;
            currentDisplayIndex = 0;
            for (int i2 = 0; i2 < numUsedObjects; i2++) {
                if (objectList[i2][1] > minX) {
                    currentDisplayIndex = i2;
                    break;
                }
            }
        }
        for (int i3 = currentDisplayIndex; i3 > 0; i3--) {
            if (objectList[i3][1] < minX) {
                currentDisplayIndex = i3;
                break;
            }
        }
        for (int i4 = currentDisplayIndex; i4 < numUsedObjects; i4++) {
            if (objectList[i4][1] > minX) {
                currentDisplayIndex = i4;
                break;
            }
        }
        this.animSpriteTemp.tintColor = -1;
        for (int i5 = currentDisplayIndex; i5 < numUsedObjects && objectList[i5][1] <= maxX; i5++) {
            drawAtDistance(g, objectList[i5][0], 0, objectList[i5][1], objectList[i5][2], true);
        }
    }

    void paint(fgolGraphics g, boolean isFrontLayer) {
        if (!isFrontLayer) {
            TiledLevel tiledLevel = this.tiledLevel;
            int fpWorldYPos = TiledLevel.fpGameCameraY;
            int falloffDistance = fpWorldYPos - cfpStarFalloffStart;
            for (int i = 0; i < cNumStars && falloffDistance <= cfpStarFalloffDistance; i++) {
                int fpStarX = starAttributes[i][0];
                int fpStarY = starAttributes[i][1];
                int staranim = starAttributes[i][2];
                this.animSpriteTemp.startAnim(staranim == 1 ? gfxStars2 : gfxStars1, 0, true, false, false, 65536);
                if (starAttributes[i][2] == 0) {
                    GameLogic.randRange(0, 1);
                }
                this.animSpriteTemp.flipped = false;
                this.animSpriteTemp.fpRot = 0;
                this.animSpriteTemp.fpScale = 65536;
                this.animSpriteTemp.blendMode = 0;
                int alpha = starAttributes[i][3];
                int alpha2 = 65536 - ((int) ((((long) falloffDistance) << 16) / ((long) cfpStarFalloffDistance)));
                int alpha3 = (int) ((16711680 * ((long) ((int) ((((long) alpha2) * ((long) alpha)) >> 16)))) >> 16);
                int tempalpha = alpha3 >> 16;
                this.animSpriteTemp.tintColor = (tempalpha << 24) | 16777215;
                this.animSpriteTemp.paint(g, fpStarX >> 16, fpStarY >> 16);
            }
        }
        this.animSpriteTemp.tintColor = isFrontLayer ? -2130706433 : -1;
        TiledLevel tiledLevel2 = this.tiledLevel;
        int fpCameraXPos = TiledLevel.fpGameCameraX;
        TiledLevel tiledLevel3 = this.tiledLevel;
        int fpCameraYPos = TiledLevel.fpGameCameraY;
        int i2 = 0;
        while (true) {
            if (i2 < (isFrontLayer ? 40 : 20)) {
                int fpCloudX = cloudAttributes[i2][0];
                int fpCloudY = cloudAttributes[i2][1];
                int scrollSpeedFactor = (int) ((((long) ((int) ((((long) (fpCameraXPos >> 1)) * 98304) >> 16))) * ((long) (cloudAttributes[i2][4] >> 1))) >> 16);
                if (isFrontLayer) {
                    scrollSpeedFactor *= 2;
                }
                int fpCloudX2 = (fpCloudX - (scrollSpeedFactor << 2)) & 67108863;
                int fpCloudY2 = fpCloudY & 67108863;
                int iOutputCanvasWidth = BaseScreen.displayWidth + iCloudMaxWidth;
                if (isFrontLayer) {
                    iOutputCanvasWidth *= 2;
                }
                int xfactor = (int) ((((long) (iOutputCanvasWidth << 16)) << 16) / 67108864);
                int fpCloudX3 = ((int) ((((long) fpCloudX2) * ((long) xfactor)) >> 16)) - ((iCloudMaxWidth / 2) << 16);
                int yfactor = (int) ((((long) cfpCloudBase) << 16) / 67108864);
                int fpCloudY3 = (((int) ((((long) fpCloudY2) * ((long) yfactor)) >> 16)) + cfpCloudTops) - (isFrontLayer ? (int) ((((long) fpCameraYPos) * 98304) >> 16) : fpCameraYPos);
                TiledLevel tiledLevel4 = this.tiledLevel;
                int fpCloudY4 = (int) ((((long) TiledLevel.fpGameCameraScaleX) * ((long) fpCloudY3)) >> 16);
                this.animSpriteTemp.startAnim(gfxClouds, 0, false, false, false, 65536);
                int frame = cloudAttributes[i2][3];
                this.animSpriteTemp.setFrame(frame & 3);
                this.animSpriteTemp.flipped = (frame & 4) != 0;
                this.animSpriteTemp.fpRot = 0;
                this.animSpriteTemp.fpScale = cloudAttributes[i2][4];
                if (isFrontLayer) {
                    this.animSpriteTemp.fpScale += this.animSpriteTemp.fpScale >> 1;
                }
                this.animSpriteTemp.blendMode = 0;
                this.animSpriteTemp.paint(g, fpCloudX3 >> 16, fpCloudY4 >> 16);
                i2++;
            } else {
                return;
            }
        }
    }

    private boolean onScreen() {
        return this.objectExtents[0] <= BaseScreen.displayWidth && this.objectExtents[1] <= BaseScreen.displayHeight && this.objectExtents[2] >= 0 && this.objectExtents[3] >= 0;
    }

    private void drawAtDistance(fgolGraphics g, int obj, int frame, int xpos, int ypos, boolean applyParallaxFactor) {
        int rectWidth = this.gfxParallaxObjects[obj].getClipRectWidth(0);
        int rectHeight = this.gfxParallaxObjects[obj].getClipRectHeight(0);
        TiledLevel tiledLevel = this.tiledLevel;
        int fpWorldWidth = rectWidth * TiledLevel.cfpMetresPerScreenPixelX;
        TiledLevel tiledLevel2 = this.tiledLevel;
        int fpWorldHeight = rectHeight * TiledLevel.cfpMetresPerScreenPixelY;
        int[] rv = GameScreen.game.rectVisibleActual;
        int fpScreenWorldCentreX = rv[0] + (rv[2] >> 1);
        int fpScreenWorldCentreY = rv[1] + (rv[3] >> 1);
        if (applyParallaxFactor) {
            xpos = ((int) ((((long) (xpos - fpScreenWorldCentreX)) * ((long) objectOffsets[obj][2])) >> 16)) + fpScreenWorldCentreX;
            ypos = ((int) ((((long) (ypos - fpScreenWorldCentreY)) * ((long) objectOffsets[obj][3])) >> 16)) + fpScreenWorldCentreY;
        }
        int x0 = xpos - (fpWorldWidth >> 1);
        int x1 = x0 + fpWorldWidth;
        int y0 = ypos - fpWorldHeight;
        int y1 = ypos;
        if (x0 <= rv[0] + rv[2] && x1 >= rv[0] && y0 <= rv[1] + rv[3] && y1 >= rv[1]) {
            int yc = (y0 + y1) >> 1;
            GameObj.tempPos[0] = xpos;
            GameObj.tempPos[1] = yc;
            TiledLevel.worldToScreenPos(GameObj.tempPos, GameObj.tempPos);
            int[] iArr = GameObj.tempPos;
            iArr[1] = iArr[1] + 2;
            this.animSpriteTemp.startAnim(this.gfxParallaxObjects[obj], frame, false, false, false, 65536);
            this.animSpriteTemp.flipped = false;
            this.animSpriteTemp.fpRot = 0;
            this.animSpriteTemp.fpScale = TiledLevel.fpCameraZoomScale;
            this.animSpriteTemp.blendMode = 0;
            this.animSpriteTemp.paint(g, GameObj.tempPos[0], GameObj.tempPos[1]);
        }
    }

    private void drawAnimSpriteAtDistance(fgolGraphics g, AnimSprite animSprite, int fpXpos, int fpYpos, int fpParallaxFactorX, int fpParallaxFactorY) {
        int rectWidth = animSprite.gfx.getClipRectWidth(0);
        int rectHeight = animSprite.gfx.getClipRectHeight(0);
        TiledLevel tiledLevel = this.tiledLevel;
        int fpWorldWidth = rectWidth * TiledLevel.cfpMetresPerScreenPixelX;
        TiledLevel tiledLevel2 = this.tiledLevel;
        int fpWorldHeight = rectHeight * TiledLevel.cfpMetresPerScreenPixelY;
        int[] rv = GameScreen.game.rectVisibleActual;
        int fpScreenWorldCentreX = rv[0] + (rv[2] >> 1);
        int fpScreenWorldCentreY = rv[1] + (rv[3] >> 1);
        int fpXpos2 = ((int) ((((long) (fpXpos - fpScreenWorldCentreX)) * ((long) fpParallaxFactorX)) >> 16)) + fpScreenWorldCentreX;
        int fpYpos2 = ((int) ((((long) (fpYpos - fpScreenWorldCentreY)) * ((long) fpParallaxFactorY)) >> 16)) + fpScreenWorldCentreY;
        int x0 = fpXpos2 - (fpWorldWidth >> 1);
        int x1 = x0 + fpWorldWidth;
        int y0 = fpYpos2 - fpWorldHeight;
        if (x0 <= rv[0] + rv[2] && x1 >= rv[0] && y0 <= rv[1] + rv[3] && fpYpos2 >= rv[1]) {
            int yc = (y0 + fpYpos2) >> 1;
            GameObj.tempPos[0] = fpXpos2;
            GameObj.tempPos[1] = yc;
            TiledLevel.worldToScreenPos(GameObj.tempPos, GameObj.tempPos);
            animSprite.paint(g, GameObj.tempPos[0], GameObj.tempPos[1]);
        }
    }

    public void AddObject(int obj, int px, int py) {
        objectList[numUsedObjects][0] = obj;
        objectList[numUsedObjects][1] = (objectOffsets[obj][0] << 16) + px;
        this.tempStart[0] = px;
        this.tempStart[1] = py;
        int h = GameObj.world.getGroundHeight(this.tempStart, 257, -1, -1);
        if (h > 0) {
            py = h;
        }
        objectList[numUsedObjects][2] = (objectOffsets[obj][1] << 16) + py;
        numUsedObjects++;
        this.objectAdded = true;
    }
}
