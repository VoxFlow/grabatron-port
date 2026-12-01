package com.fgol.game;

import com.fgol.lib.gfx.BaseScreen;
import com.fgol.lib.sys.FixedPoint;
import com.fgol.lib.sys.VecMath;
import com.fgol.lib.util.Rand;
import com.fgol.platform.system.Host;
import com.fgol.platform.system.SoundBank;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.util.Vector;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class GameLogic {
    public static final int cInitLives = 1;
    public static final int cKillChainComboBonusLimit = 4;
    public static final int cKillChainComboMultiplier = 2;
    public static final int cKillChainLevel1 = 8;
    public static final int cKillChainLevel2 = 16;
    public static final int cKillChainLevel3 = 24;
    public static final int cKillChainMultiplier1 = 2;
    public static final int cKillChainMultiplier2 = 4;
    public static final int cKillChainMultiplier3 = 8;
    public static final int cMaxLives = 6;
    public static final int cMaxScoreMultiplier = 12;
    public static final int cMaxScoreTimes = 32;
    public static final int cMinRepeatVibrateTimeMillis = 500;
    public static final int cNumFramesToCache = 10;
    public static final int cProgressDamageInc0 = 250;
    public static final int cProgressDamageInc1 = 1000;
    public static final int cProgressEasy = 150;
    public static final int cProgressHard = 500;
    public static final int cProgressMax = 1000;
    public static final int cScoreTimeMask = 31;
    public static final int cStreakMinKills = 5;
    public static final int cStreakMinScore = 1500;
    public static final int cStreakMinScoreForShipVox = 1000;
    public static final int cStreakTimeLimitMillis = 3000;
    public static final int cfpCameraFloorClampMargin = 524288;
    public static final int cfpCameraZoomOutHeightMargin = 524288;
    public static final int cfpControlTiltDeadZone = 0;
    public static final int cfpKillChainComboBonusTimeLimit = 65536;
    public static final int cfpMaxDamageMultiplier = 196608;
    public static final int cfpPlayerStartShieldTime = 327680;
    public static final int eStateDying = 3;
    public static final int eStateDyingGameOverMenu = 1;
    public static final int eStateDyingSaucerCrashing = 0;
    public static final int eStateGameplay = 2;
    public static final int eStateIntro = 1;
    public static final int eStateIntroParticleWibbling = 0;
    public static final int eStateNone = 0;
    public static int fpScreenShakeAmount = 0;
    public static ObjPlayer player = null;
    public static Rand random = null;
    public static final String strComboBonusX2 = "COMBO BONUS! x2";
    public static final String strStreakBonusX2 = "SUPER MULTIPLIER X2";
    public static final String strStreakBonusX4 = "MEGA MULTIPLIER X4";
    public static final String strStreakBonusX8 = "ULTRA MULTIPLIER X8";
    public int comboKillChain;
    public int comboMultiplier;
    public long forceAbductClasses;
    public long forceKillClasses;
    public long forceKillSubTypes;
    private int fpCameraClampYOffset;
    private int fpCameraFocusXOffset;
    private int fpCameraFocusYOffset;
    public int fpComboKillChainTimer;
    public int fpDamageMultiplier;
    public int fpDifficulty;
    public int fpGameStateTime;
    public int fpIntroParticleSpawnTimer;
    public int fpPlayerKillChainTimer;
    public int fpSwipeSpeed;
    public int gameFrames;
    public int gameState;
    public int gameSubState;
    public int gameTime;
    public int lastVibrateTime;
    public int maxLives;
    public int nextScoreStreakIndex;
    public int numLives;
    public int numRescuedAliens;
    private int oldCameraX;
    private int oldCameraY;
    public int playerCrystals;
    public int playerKillChain;
    public int playerScore;
    public int progress;
    private boolean reqSnapCamera;
    public int scoreMultiplier;
    public boolean scoringLocked;
    public int touchLastDragUpdate;
    public static final int cfpCullSpawnerRange = FixedPoint.stringToFP("3.0");
    public static final int cfpActivateSpawnerRange = FixedPoint.stringToFP("1.5");
    public static final int cfpIntroFadeTime = FixedPoint.stringToFP("0.7");
    public static final int cfpIntroFadeRate = (int) (4294967296L / ((long) cfpIntroFadeTime));
    public static final int cfpGameOverRespawnTime = FixedPoint.stringToFP("1.5");
    public static final int cfpGameOverMenuAppearTime = FixedPoint.stringToFP("4.0");
    public static final int cfpGameOverFadeAmount = FixedPoint.stringToFP("0");
    public static final int cfpCameraZoomRate = FixedPoint.stringToFP("0.5");
    public static final int cfpCameraZoomDefault = FixedPoint.stringToFP("1");
    public static final int cfpCameraZoomAbduction = FixedPoint.stringToFP("1.67");
    public static final int cfpCameraZoomGrabbed = FixedPoint.stringToFP("0.75");
    public static final int cfpCameraZoomHelicopter = FixedPoint.stringToFP("0.85");
    public static final int cfpCameraZoomForcedTurn = FixedPoint.stringToFP("1.25");
    public static final int cfpCameraZoomDropped = FixedPoint.stringToFP("0.65");
    public static final int cfpCameraZoomShowGround = FixedPoint.stringToFP("0.8");
    public static final int cfpCameraMaxXOffset = FixedPoint.stringToFP("20");
    public static final int cfpCameraMaxYOffset = FixedPoint.stringToFP("12");
    public static final int cfpMaxSwipeSpeed = FixedPoint.stringToFP("100");
    public static final int cfpSwipeSensitivity = FixedPoint.stringToFP("0.75");
    public static final int cfpKillChainTimeLimit = FixedPoint.stringToFP("3");
    public static final int[] cStreakSfxLimits = {500, 1000, 2000};
    public static final int[] cStreakSfx = {174, 175, 176};
    private static final int cfpScreenShakeDecayRate = FixedPoint.stringToFP("8.0");
    public static World world = null;
    public static ParallaxObjects parallaxObjects = null;
    public static SpawnerManager spawnerManager = null;
    public static RoadManager roadManager = null;
    public static PlaneManager planeManager = null;
    public static GameSoundManager gameSoundManager = null;
    public static int fpInvDeltaTime = 3932160;
    public static int fpLastDeltaTime = 1092;
    public static int fpLastInvDeltaTime = 3932160;
    public static int[] tempPos = new int[2];
    public static int[] tempPos2 = new int[2];
    public static int[] tempRect = new int[4];
    public static int[] initialDragPosition = new int[2];
    public static int[] currentDragPosition = new int[2];
    public static boolean updateCameraForHelicopter = false;
    public static int[] helicopterPosition = new int[2];
    public int fpControlTiltX = 0;
    public int fpControlTiltY = 0;
    public int[] fpLastControlTiltX = new int[10];
    public int[] fpLastControlTiltY = new int[10];
    public int numControlCaches = 0;
    public int fpControlSensitivity = FixedPoint.stringToFP("0.75");
    public int[] playerCrystalCount = new int[4];
    public int[] scoreTimeStamps = new int[32];
    public int[] scoreStreak = new int[32];
    private int[] fpDebugCamInitPos = new int[2];
    private int[] fpDebugCamFlyPos = new int[2];
    private int[] fpDebugCamFlyVel = new int[2];
    private int[] debugSelectedTile = new int[2];
    public int[] rectDebugMenu = new int[4];
    public int[] rectVisible = new int[4];
    public int[] rectCullSpawner = new int[4];
    public int[] rectActivateSpawner = new int[4];
    public int[] rectVisibleActual = new int[4];
    public int[] fpTouchPos = new int[2];
    public int[] fpOldScreenTouchPos = new int[2];
    public int[] fpSwipeVel = new int[2];
    public int[] fpSwipeDir = new int[2];
    public int[] lastPointsFromKills = new int[4];

    public void resetCachedTilts(boolean resetX, boolean resetY) {
        this.numControlCaches = 0;
        for (int i = 0; i < 10; i++) {
            if (resetX) {
                this.fpLastControlTiltX[i] = 0;
            }
            if (resetY) {
                this.fpLastControlTiltY[i] = 0;
            }
        }
    }

    public GameLogic() {
        random = new Rand();
        parallaxObjects = ParallaxObjects.instance;
        int seed = (int) System.currentTimeMillis();
        random.setSeed(seed);
        world = new World();
        World.game = this;
        GameObj.game = this;
        Spawner.game = this;
        spawnerManager = new SpawnerManager();
        SpawnerManager spawnerManager2 = spawnerManager;
        roadManager = SpawnerManager.roadManager;
        SpawnerManager spawnerManager3 = spawnerManager;
        planeManager = SpawnerManager.planeManager;
        PlaneManager planeManager2 = planeManager;
        PlaneManager.game = this;
        gameSoundManager = new GameSoundManager();
        initScreenRects();
        this.gameState = 0;
    }

    public static int randRange(int min, int max) {
        return (Math.abs(random.val()) % ((max - min) + 1)) + min;
    }

    public static boolean randBoolean() {
        return (random.val() & 1) == 1;
    }

    public static int randAngle() {
        return random.val() & 16777215;
    }

    public void newGame() {
        world.resetGameObjs(FrontEnd.level);
        SoundBank.sfxClearSavedLoops();
        this.gameState = 0;
        this.fpGameStateTime = 0;
        this.gameTime = 0;
        this.gameFrames = 0;
        this.playerScore = 0;
        this.playerCrystals = 0;
        for (int i = 0; i < this.playerCrystalCount.length; i++) {
            this.playerCrystalCount[i] = 0;
        }
        GameApp.gameScreen.setShipStats();
        this.numRescuedAliens = 0;
        this.scoringLocked = false;
        this.scoreMultiplier = 1;
        this.playerKillChain = 0;
        this.fpPlayerKillChainTimer = 0;
        this.numLives = ScreenUpgrades.getPowerupCount(ScreenUpgrades.ePowerupExtraLives) + 1;
        this.maxLives = GameApp.shipStats.maxExtraLives + 1;
        this.progress = 0;
        this.fpDifficulty = 0;
        this.fpDamageMultiplier = 65536;
        this.comboMultiplier = 1;
        this.comboKillChain = 0;
        this.fpComboKillChainTimer = 0;
        resetScoreTimeStamps();
        this.lastVibrateTime = 0;
        int[] iArr = this.fpSwipeVel;
        this.fpSwipeVel[1] = 0;
        iArr[0] = 0;
        int[] iArr2 = this.fpSwipeDir;
        this.fpSwipeDir[1] = 0;
        iArr2[0] = 0;
        this.fpSwipeSpeed = 0;
        this.touchLastDragUpdate = 0;
        this.forceAbductClasses = 0L;
        this.forceKillClasses = 0L;
        this.forceKillSubTypes = 0L;
        MissionManager.get().reset();
        TiledLevel tl = GameScreen.tiledLevel;
        tl.createSpawners();
        MissionManager.get().revisitMissionInterestInSpawners();
        int area = FrontEnd.startArea;
        int variant = TiledLevel.nextStartPointForArea[area];
        int[] iArr3 = TiledLevel.nextStartPointForArea;
        iArr3[area] = iArr3[area] + 1;
        if (TiledLevel.nextStartPointForArea[area] >= TiledLevel.numStartPointsInArea[area]) {
            TiledLevel.nextStartPointForArea[area] = 0;
        }
        tempPos[0] = TiledLevel.startPoints[FrontEnd.startArea][variant][0];
        tempPos[1] = TiledLevel.startPoints[FrontEnd.startArea][variant][1];
        player.initNewObj(tempPos, null, 0);
        initScreenRects();
        this.fpCameraFocusYOffset = 0;
        this.fpCameraClampYOffset = 0;
        this.oldCameraX = player.fpPos[0];
        this.oldCameraY = player.fpPos[1];
        this.reqSnapCamera = true;
        updateCameraForHelicopter = false;
        updateCamera();
        ObjPlayer.refreshHealthBarSize();
        nextGameState(1);
        resetCachedTilts(true, true);
        AbducteeManager.get().reset();
        ObjDebris.initLevel();
        ObjPowerUp.initLevel();
        ObjCrystal.initLevel();
        MissionManager.get().setStartPoint(FrontEnd.startArea);
    }

    public void notifyEndGame() {
        Host.flurryLogEndTimed("GameDuration");
        this.gameState = 0;
    }

    public void initGame() {
    }

    public void initScreenRects() {
        this.rectVisible[0] = 0;
        this.rectVisible[1] = 0;
        this.rectVisible[2] = TiledLevel.cfpDisplayWidthMetres;
        this.rectVisible[3] = TiledLevel.cfpDisplayHeightMetres;
        this.rectCullSpawner[0] = 0;
        this.rectCullSpawner[1] = 0;
        this.rectCullSpawner[2] = (int) ((((long) TiledLevel.cfpDisplayWidthMetres) * ((long) cfpCullSpawnerRange)) >> 16);
        this.rectCullSpawner[3] = (int) ((((long) TiledLevel.cfpDisplayHeightMetres) * ((long) cfpCullSpawnerRange)) >> 16);
        this.rectActivateSpawner[0] = 0;
        this.rectActivateSpawner[1] = 0;
        this.rectActivateSpawner[2] = (int) ((((long) TiledLevel.cfpDisplayWidthMetres) * ((long) cfpActivateSpawnerRange)) >> 16);
        this.rectActivateSpawner[3] = (int) ((((long) TiledLevel.cfpDisplayHeightMetres) * ((long) cfpActivateSpawnerRange)) >> 16);
        for (int i = 0; i < 4; i++) {
            this.rectVisibleActual[i] = this.rectVisible[i];
        }
    }

    public void process() {
        this.gameTime += GameApp.lastFrameTime;
        this.gameFrames++;
        fpInvDeltaTime = (int) (4294967296L / ((long) GameApp.fp_deltatime));
        refreshControlTilt();
        refreshControlTouch();
        updateGameState();
        checkDeletedObjs();
        updateCamera();
        world.refreshGameObjList();
        MissionManager.get().process();
        fpLastDeltaTime = GameApp.fp_deltatime;
        fpLastInvDeltaTime = fpInvDeltaTime;
    }

    public void refreshControlTilt() {
        this.fpLastControlTiltX[this.numControlCaches % 10] = this.fpControlTiltX;
        this.fpLastControlTiltY[this.numControlCaches % 10] = this.fpControlTiltY;
        this.numControlCaches++;
        if (FrontEnd.dpad_enabled) {
            boolean neg_x = GameScreen.dpad[0] < 0;
            boolean neg_y = GameScreen.dpad[1] < 0;
            this.fpControlTiltX = (int) ((((long) GameScreen.dpad[0]) * ((long) GameScreen.dpad[0])) >> 16);
            this.fpControlTiltY = -((int) ((((long) GameScreen.dpad[1]) * ((long) GameScreen.dpad[1])) >> 16));
            if (neg_x) {
                this.fpControlTiltX = -this.fpControlTiltX;
            }
            if (neg_y) {
                this.fpControlTiltY = -this.fpControlTiltY;
            }
        } else if (GameApp.defaultOrientation == 1) {
            this.fpControlTiltX = (int) (GameApp.sensorTilt[0] * 65536.0f);
            this.fpControlTiltY = (int) (GameApp.sensorTilt[1] * 65536.0f);
        } else {
            this.fpControlTiltX = (int) (GameApp.sensorTilt[1] * 65536.0f);
            this.fpControlTiltY = -((int) (GameApp.sensorTilt[0] * 65536.0f));
        }
        if (this.fpControlTiltX > 0 && this.fpControlTiltX < 0) {
            this.fpControlTiltX = 0;
        } else if (this.fpControlTiltX < 0 && this.fpControlTiltX > 0) {
            this.fpControlTiltX = 0;
        }
        if (this.fpControlTiltY > 0 && this.fpControlTiltY < 0) {
            this.fpControlTiltY = 0;
        } else if (this.fpControlTiltY < 0 && this.fpControlTiltY > 0) {
            this.fpControlTiltY = 0;
        }
    }

    /* MERGED from vineflower: bytecode fingerprint matches (tools/merge_methods.py) */
   public static int getSwipeFingerIndex() {
      byte var0;
      if (FrontEnd.dpad_enabled) {
         var0 = 1;
      } else {
         var0 = 0;
      }

      return var0;
   }

    private void refreshControlTouch() {
        int finger = getSwipeFingerIndex();
        int numDragUpdates = BaseScreen.numPointerDragUpdates[finger];
        if (numDragUpdates <= 0 || numDragUpdates != this.touchLastDragUpdate) {
            this.touchLastDragUpdate = numDragUpdates;
            boolean swipeActive = (FrontEnd.dpad_enabled && BaseScreen.numFingersDown == 2) || BaseScreen.keysDown(256);
            if (swipeActive) {
                tempPos[0] = BaseScreen.pointerX[finger];
                tempPos[1] = BaseScreen.pointerY[finger];
                currentDragPosition[0] = tempPos[0];
                currentDragPosition[1] = tempPos[1];
                if (numDragUpdates == 0) {
                    int[] iArr = tempPos2;
                    tempPos2[1] = 0;
                    iArr[0] = 0;
                    initialDragPosition[0] = currentDragPosition[0];
                    initialDragPosition[1] = currentDragPosition[1];
                } else {
                    tempPos2[0] = tempPos[0] - this.fpOldScreenTouchPos[0];
                    tempPos2[1] = tempPos[1] - this.fpOldScreenTouchPos[1];
                    int[] iArr2 = tempPos2;
                    iArr2[0] = iArr2[0] * TiledLevel.cfpMetresPerScreenPixelX;
                    int[] iArr3 = tempPos2;
                    iArr3[1] = iArr3[1] * TiledLevel.cfpMetresPerScreenPixelY;
                    tempPos2[0] = (int) ((((long) tempPos2[0]) * ((long) fpInvDeltaTime)) >> 16);
                    tempPos2[1] = (int) ((((long) tempPos2[1]) * ((long) fpInvDeltaTime)) >> 16);
                }
                TiledLevel.screenToWorldPos(this.fpTouchPos, tempPos);
            } else {
                int[] iArr4 = tempPos2;
                tempPos2[1] = 0;
                iArr4[0] = 0;
                int[] iArr5 = currentDragPosition;
                currentDragPosition[1] = 0;
                iArr5[0] = 0;
                int[] iArr6 = initialDragPosition;
                initialDragPosition[1] = 0;
                iArr6[0] = 0;
            }
            tempPos2[0] = (int) ((((long) tempPos2[0]) * ((long) cfpSwipeSensitivity)) >> 16);
            tempPos2[1] = (int) ((((long) tempPos2[1]) * ((long) cfpSwipeSensitivity)) >> 16);
            this.fpSwipeVel[0] = ((this.fpSwipeVel[0] * 7) + (tempPos2[0] * 3)) / 10;
            this.fpSwipeVel[1] = ((this.fpSwipeVel[1] * 7) + (tempPos2[1] * 3)) / 10;
            if (this.fpSwipeVel[0] > -16 && this.fpSwipeVel[0] < 16 && this.fpSwipeVel[1] > -16 && this.fpSwipeVel[1] < 16) {
                int[] iArr7 = this.fpSwipeDir;
                this.fpSwipeDir[1] = 0;
                iArr7[0] = 0;
                this.fpSwipeSpeed = 0;
            } else {
                this.fpSwipeSpeed = VecMath.norm2d(this.fpSwipeDir, this.fpSwipeVel);
            }
            this.fpOldScreenTouchPos[0] = BaseScreen.pointerX[finger];
            this.fpOldScreenTouchPos[1] = BaseScreen.pointerY[finger];
            if (this.fpSwipeSpeed > cfpMaxSwipeSpeed) {
                this.fpSwipeSpeed = cfpMaxSwipeSpeed;
                this.fpSwipeVel[0] = (int) ((((long) this.fpSwipeDir[0]) * ((long) this.fpSwipeSpeed)) >> 16);
                this.fpSwipeVel[1] = (int) ((((long) this.fpSwipeDir[1]) * ((long) this.fpSwipeSpeed)) >> 16);
            }
        }
    }

    private void updatePlayerMovement() {
        player.updateMovementControl();
    }

    private void updatePlayerCrashing() {
        player.updateMovementCrashing();
    }

    private void updateGameObjects() {
        world.updateObjectMovementAndCollision();
        Vector v = world.vecObjectList;
        int n = v.size();
        for (int i = 0; i < n; i++) {
            GameObj obj = (GameObj) v.elementAt(i);
            if (!obj.deleted) {
                obj.process();
            }
        }
    }

    private void checkDeletedObjs() {
        if (player.lastGrabbedObj != null && player.lastGrabbedObj.deleted) {
            player.lastGrabbedObj = null;
        }
        world.clearTempObjectRefs();
        planeManager.checkDeletedObjs();
    }

    private void updateCamera() {
        int fpDesiredYOffset;
        int dt = GameApp.fp_deltatime;
        if (this.gameState == 3) {
            fpDesiredYOffset = 0;
        } else {
            fpDesiredYOffset = ObjPlayer.cfpChainLength;
            if (player.chainState == 0) {
                fpDesiredYOffset >>= 1;
            }
        }
        int helicopterCameraTargetXOffset = 0;
        if (updateCameraForHelicopter) {
            helicopterCameraTargetXOffset = -((player.fpPos[0] - helicopterPosition[0]) / 2);
            int helicopterCameraTargetYOffset = -((player.fpPos[1] - helicopterPosition[1]) / 2);
            fpDesiredYOffset += helicopterCameraTargetYOffset;
        }
        if (updateCameraForHelicopter) {
            if (fpDesiredYOffset < (-cfpCameraMaxYOffset)) {
                fpDesiredYOffset = -cfpCameraMaxYOffset;
            } else if (fpDesiredYOffset > cfpCameraMaxYOffset) {
                fpDesiredYOffset = cfpCameraMaxYOffset;
            }
        }
        this.fpCameraFocusYOffset = moveValueWithDamping(this.fpCameraFocusYOffset, fpDesiredYOffset, (int) ((524288 * ((long) dt)) >> 16), 65536, 8192);
        int fpDesiredXOffset = 0;
        if (updateCameraForHelicopter) {
            fpDesiredXOffset = helicopterCameraTargetXOffset;
            if (fpDesiredXOffset < (-cfpCameraMaxXOffset)) {
                fpDesiredXOffset = -cfpCameraMaxXOffset;
            } else if (fpDesiredXOffset > cfpCameraMaxXOffset) {
                fpDesiredXOffset = cfpCameraMaxXOffset;
            }
        } else if (this.gameState != 3) {
            if ((player.fpVel[0] < 0 ? -player.fpVel[0] : player.fpVel[0]) > 327680) {
                fpDesiredXOffset = (int) ((((long) ((int) ((((long) player.fpVel[0]) << 16) / 3276800))) * 655360) >> 16);
            }
        }
        this.fpCameraFocusXOffset = moveValueWithDamping(this.fpCameraFocusXOffset, fpDesiredXOffset, (int) ((1048576 * ((long) dt)) >> 16), 65536, 8192);
        int fpDesiredScale = getDesiredCameraZoomScale();
        int invDesired = (int) (4294967296L / ((long) fpDesiredScale));
        int invActual = (int) (4294967296L / ((long) TiledLevel.fpCameraZoomScale));
        int fpCameraZoomRate = cfpCameraZoomRate;
        if (TiledLevel.fpCameraZoomScale < 49152) {
            fpCameraZoomRate += fpCameraZoomRate >> 1;
        }
        TiledLevel.fpCameraZoomScale = (int) (4294967296L / ((long) moveValueWithDamping(invActual, invDesired, (int) ((((long) fpCameraZoomRate) * ((long) dt)) >> 16), 16384, 8192)));
        int shakeX = 0;
        int shakeY = 0;
        if (fpScreenShakeAmount != 0) {
            shakeX = randRange(-fpScreenShakeAmount, fpScreenShakeAmount);
            shakeY = randRange(-fpScreenShakeAmount, fpScreenShakeAmount);
            fpScreenShakeAmount -= (int) ((((long) cfpScreenShakeDecayRate) * ((long) dt)) >> 16);
            if (fpScreenShakeAmount < 0) {
                fpScreenShakeAmount = 0;
            }
        }
        int camX = player.fpPos[0] + this.fpCameraFocusXOffset + shakeX;
        int camY = player.fpPos[1] + this.fpCameraFocusYOffset;
        int bottomY = camY + (TiledLevel.fpDisplayHeightMetres >> 1);
        int clampY = TiledLevel.fpLowestVisibleFloor + 524288;
        int clampOffsetY = bottomY - clampY;
        if (clampOffsetY <= 0) {
            clampOffsetY = 0;
        }
        this.fpCameraClampYOffset = moveValueWithDamping(this.fpCameraClampYOffset, clampOffsetY, (int) ((1048576 * ((long) dt)) >> 16), 262144, 8192);
        int camY2 = (camY - this.fpCameraClampYOffset) + shakeY;
        TiledLevel.fpGameCameraX = camX;
        TiledLevel.fpGameCameraY = camY2;
        this.rectVisible[2] = TiledLevel.fpDisplayWidthMetres;
        this.rectVisible[3] = TiledLevel.fpDisplayHeightMetres;
        this.rectVisible[0] = camX - (this.rectVisible[2] >> 1);
        this.rectVisible[1] = camY2 - (this.rectVisible[3] >> 1);
        this.rectCullSpawner[2] = (int) ((((long) TiledLevel.fpDisplayWidthMetres) * ((long) cfpCullSpawnerRange)) >> 16);
        this.rectCullSpawner[3] = (int) ((((long) TiledLevel.fpDisplayHeightMetres) * ((long) cfpCullSpawnerRange)) >> 16);
        this.rectCullSpawner[0] = camX - (this.rectCullSpawner[2] >> 1);
        this.rectCullSpawner[1] = camY2 - (this.rectCullSpawner[3] >> 1);
        this.rectVisibleActual[2] = this.rectVisible[2];
        this.rectVisibleActual[3] = this.rectVisible[3];
        this.rectVisibleActual[0] = this.rectVisible[0];
        this.rectVisibleActual[1] = this.rectVisible[1];
        updateCameraForHelicopter = false;
    }

    public void snapCamera() {
        this.reqSnapCamera = true;
    }

    public void requestScreenShake(int amount) {
        if (fpScreenShakeAmount > amount) {
            amount = fpScreenShakeAmount;
        }
        fpScreenShakeAmount = amount;
    }

    /* MERGED from vineflower: bytecode fingerprint matches (tools/merge_methods.py) */
   private int getDesiredCameraZoomScale() {
      int var2 = cfpCameraZoomDefault;
      int var1;
      if (player.inForcedTurn) {
         if (player.grabbedObj != null) {
            var1 = 65536;
         } else {
            var1 = cfpCameraZoomForcedTurn;
         }
      } else if (player.fpAbductPauseTimer > 0) {
         var1 = cfpCameraZoomAbduction;
      } else if (player.grabbedObj != null && !player.grabbedObj.isAbductionTarget) {
         var1 = cfpCameraZoomGrabbed;
      } else if (player.smartBombTimer > 0) {
         var1 = cfpCameraZoomForcedTurn;
      } else {
         var1 = var2;
         if (player.lastGrabbedObj != null) {
            if (player.lastGrabbedObj.deleted) {
               player.lastGrabbedObj = null;
               var1 = var2;
            } else {
               label80: {
                  if (player.lastGrabbedObj.fpVel[0] < 0) {
                     var1 = -player.lastGrabbedObj.fpVel[0];
                  } else {
                     var1 = player.lastGrabbedObj.fpVel[0];
                  }

                  if (var1 < 1048576) {
                     if (player.lastGrabbedObj.fpVel[1] < 0) {
                        var1 = -player.lastGrabbedObj.fpVel[1];
                     } else {
                        var1 = player.lastGrabbedObj.fpVel[1];
                     }

                     if (var1 < 1048576) {
                        if (player.lastGrabbedObj.getHeightAboveGround(true, false, false) < 983040) {
                           player.lastGrabbedObj = null;
                           var1 = var2;
                        } else {
                           var1 = cfpCameraZoomDropped;
                        }
                        break label80;
                     }
                  }

                  var1 = cfpCameraZoomDropped;
               }
            }
         }
      }

      var2 = var1;
      if (updateCameraForHelicopter) {
         var2 = var1;
         if (var1 > cfpCameraZoomHelicopter) {
            var2 = cfpCameraZoomHelicopter;
         }
      }

      int var3 = TiledLevel.fpHighestVisibleFloor - TiledLevel.fpGameCameraY;
      var1 = var3;
      if (player.grabbedObj == null) {
         var1 = var3 - 524288;
      }

      int var4 = TiledLevel.cfpDisplayHeightMetres >> 1;
      var3 = var2;
      if (var1 > var4) {
         var3 = (int)(((long)var4 << 16) / var1);
         if (player.grabbedObj == null) {
            var1 = cfpCameraZoomShowGround;
         } else {
            var1 = cfpCameraZoomDropped;
         }

         if (var3 >= var1) {
            var1 = var3;
            if (var3 > 65536) {
               var1 = 65536;
            }
         }

         if (var2 < var1) {
            var3 = var2;
         } else {
            var3 = var1;
         }
      }

      return var3;
   }

    public static int moveValue(int from, int to, int step) {
        if (to > from) {
            return from + step < to ? from + step : to;
        }
        return from - step > to ? from - step : to;
    }

    public static int moveValueWithDamping(int from, int to, int step, int dampingRange, int fpMaxDampingScale) {
        if (to > from) {
            if (to - from < dampingRange) {
                int slowdown = (int) ((((long) (to - from)) << 16) / ((long) dampingRange));
                if (slowdown < fpMaxDampingScale) {
                    slowdown = fpMaxDampingScale;
                } else if (slowdown > 65536) {
                    slowdown = 65536;
                }
                step = (int) ((((long) step) * ((long) slowdown)) >> 16);
            }
            return from + step < to ? from + step : to;
        }
        if (to < from) {
            if (from - to < dampingRange) {
                int slowdown2 = (int) ((((long) (from - to)) << 16) / ((long) dampingRange));
                if (slowdown2 < fpMaxDampingScale) {
                    slowdown2 = fpMaxDampingScale;
                } else if (slowdown2 > 65536) {
                    slowdown2 = 65536;
                }
                step = (int) ((((long) step) * ((long) slowdown2)) >> 16);
            }
            return from - step > to ? from - step : to;
        }
        return from;
    }

    public static int moveAngle(int from, int to, int step) {
        int d = (((to - from) + 8388608) & 16777215) - 8388608;
        int s = moveValue(0, d, step);
        return (from + s) & 16777215;
    }

    public static int moveAngleWithDamping(int from, int to, int step, int dampingRange, int fpMaxDampingScale) {
        int d = (((to - from) + 8388608) & 16777215) - 8388608;
        int s = moveValueWithDamping(0, d, step, dampingRange, fpMaxDampingScale);
        return (from + s) & 16777215;
    }

    public void updateComboChain(int points) {
        int old = this.comboMultiplier;
        if (this.comboKillChain < 100) {
            int actualMultiplier = this.scoreMultiplier * this.comboMultiplier < 12 ? this.scoreMultiplier * this.comboMultiplier : 12;
            this.lastPointsFromKills[this.comboKillChain % 4] = points * actualMultiplier;
            this.comboKillChain++;
        }
        this.fpComboKillChainTimer = 65536;
        if (this.comboKillChain == 4) {
            this.comboMultiplier = 2;
            for (int i = 0; i < 4; i++) {
                player.awardPointsOnly(this.lastPointsFromKills[i]);
                this.lastPointsFromKills[i] = 0;
            }
        } else if (this.comboKillChain > 4) {
            this.comboMultiplier = 2;
        } else {
            this.comboMultiplier = 1;
        }
        if (this.comboMultiplier != old && this.comboMultiplier > 1) {
            GameApp.gameScreen.addWorldTextMessageFixed("COMBO BONUS! x2", -6883003, true);
        }
    }

    public void updateKillChain() {
        int old = this.scoreMultiplier;
        int timeLimit = cfpKillChainTimeLimit;
        if (this.fpDifficulty > 0) {
            timeLimit = (int) ((((long) timeLimit) * ((long) (65536 + (this.fpDifficulty * 2)))) >> 16);
        }
        if (this.playerKillChain < 24) {
            this.playerKillChain++;
        }
        this.fpPlayerKillChainTimer = timeLimit;
        if (this.playerKillChain >= 24) {
            this.scoreMultiplier = 8;
        } else if (this.playerKillChain >= 16) {
            this.scoreMultiplier = 4;
        } else if (this.playerKillChain >= 8) {
            this.scoreMultiplier = 2;
        } else {
            this.scoreMultiplier = 1;
        }
        if (this.scoreMultiplier != old) {
            int sfx = -1;
            if (this.scoreMultiplier > 1) {
                String str = null;
                switch (this.scoreMultiplier) {
                    case 2:
                        str = "SUPER MULTIPLIER X2";
                        sfx = 181;
                        break;
                    case 4:
                        str = "MEGA MULTIPLIER X4";
                        sfx = 182;
                        break;
                    case 8:
                        str = "ULTRA MULTIPLIER X8";
                        sfx = 183;
                        break;
                }
                GameApp.gameScreen.addWorldTextMessageFixed(str, -395451, true);
            }
            if (sfx != -1) {
                SoundBank.sfxPlay(sfx, false, 100, 0);
            }
        }
    }

    public void resetKillChain() {
        this.fpPlayerKillChainTimer = 0;
        this.playerKillChain = 0;
        this.scoreMultiplier = 1;
    }

    public void updateKillChainTimer() {
        this.fpPlayerKillChainTimer -= GameApp.fp_deltatime;
        if (this.fpPlayerKillChainTimer <= 0) {
            resetKillChain();
        }
    }

    public void resetComboChain() {
        this.fpComboKillChainTimer = 0;
        this.comboKillChain = 0;
        this.comboMultiplier = 1;
    }

    public void updateComboKillChainTimer() {
        this.fpComboKillChainTimer -= GameApp.fp_deltatime;
        if (this.fpComboKillChainTimer <= 0) {
            resetComboChain();
        }
    }

    public boolean updateScoreStreak(int score) {
        this.scoreTimeStamps[this.nextScoreStreakIndex] = this.gameTime;
        this.scoreStreak[this.nextScoreStreakIndex] = score;
        int oldIndex = this.nextScoreStreakIndex;
        this.nextScoreStreakIndex = (this.nextScoreStreakIndex + 1) & 31;
        int idx = oldIndex;
        int total = 0;
        int numFound = 0;
        do {
            int t = this.scoreTimeStamps[idx];
            if (t > 0) {
                if (this.gameTime - t > 3000) {
                    break;
                }
                int s = this.scoreStreak[idx];
                if (s > 0) {
                    total += s;
                    numFound++;
                }
                idx = (idx - 1) & 31;
            } else {
                idx = (idx - 1) & 31;
            }
        } while (idx != oldIndex);
        if (this.gameState == 2) {
            if (total > 1000) {
                GameSoundManager.playRandomShipStreakVox();
            }
            for (int i = cStreakSfxLimits.length - 1; i >= 0; i--) {
                if (total >= cStreakSfxLimits[i]) {
                    GameSoundManager.sfxPlay(cStreakSfx[i]);
                    break;
                }
            }
        }
        if (total > 1500 && numFound > 5) {
            resetScoreTimeStamps();
            return true;
        }
        return false;
    }

    public void resetScoreTimeStamps() {
        for (int i = 0; i < 32; i++) {
            this.scoreTimeStamps[i] = 0;
            this.scoreStreak[i] = 0;
        }
        this.nextScoreStreakIndex = 0;
    }

    public void nextGameState(int newState) {
        if (newState != this.gameState) {
            this.gameState = newState;
            this.fpGameStateTime = 0;
            switch (newState) {
                case 1:
                    GameScreen.fpFullScreenFade = 65536;
                    GameScreen.fpGameFade = 0;
                    this.gameSubState = 0;
                    this.fpIntroParticleSpawnTimer = 0;
                    snapCamera();
                    if (Host.iosAudio) {
                        // PORT (COMPAT_DEBT D8): iOS 1.5.7 GameLogic.nextGameState case 1 ends with
                        // SoundBank.sfxPlay(181, false, 100, 0) (multiplier_01; iOS code at 0x9D4A4)
                        SoundBank.sfxPlay(181, false, 100, 0);
                    }
                    break;
                case 3:
                    GameScreen.fpGameFade = 0;
                    this.gameSubState = 0;
                    player.startCrashing();
                    if (this.numLives == 1 && GameScreen.cellExtraLife.numSaveMes < 3) {
                        GameScreen.pushExtraLifeDialog();
                    }
                    MissionManager.get().onPlayerDeath();
                    break;
            }
        }
    }

    public void updateGameState() {
        int dt = GameApp.fp_deltatime;
        this.fpGameStateTime += dt;
        switch (this.gameState) {
            case 1:
                switch (this.gameSubState) {
                    case 0:
                        GameScreen.fpFullScreenFade -= (int) ((((long) cfpIntroFadeRate) * ((long) dt)) >> 16);
                        if (GameScreen.fpFullScreenFade <= 0) {
                            GameScreen.fpFullScreenFade = 0;
                        }
                        this.fpIntroParticleSpawnTimer -= dt;
                        if (this.fpIntroParticleSpawnTimer <= 0) {
                            this.fpIntroParticleSpawnTimer = 4096;
                            GameScreen.effects.create(35, 1, player.fpPos, 65536);
                            GameScreen.effects.create(35, 1, player.fpPos, 65536);
                            GameScreen.effects.create(35, 1, player.fpPos, 65536);
                            GameScreen.effects.create(35, 1, player.fpPos, 65536);
                        }
                        if (this.fpGameStateTime > 65536) {
                            GameScreen.fpFullScreenFade = 0;
                            nextGameState(2);
                            GameSoundManager.playShipVox(51, true);
                            player.awardShieldPowerUp(327680, false);
                        }
                        break;
                }
                spawnerManager.process();
                updateGameObjects();
                break;
            case 2:
                spawnerManager.process();
                updatePlayerMovement();
                updateGameObjects();
                GameSoundManager gameSoundManager2 = gameSoundManager;
                GameSoundManager.process();
                break;
            case 3:
                switch (this.gameSubState) {
                    case 0:
                        updatePlayerCrashing();
                        updateGameObjects();
                        int fpAppearTime = this.numLives <= 1 ? cfpGameOverMenuAppearTime : cfpGameOverRespawnTime;
                        if (player.crashState == 2 || player.crashState == 3) {
                            TiledLevel tiledLevel = GameScreen.tiledLevel;
                            if (TiledLevel.fpCameraZoomScale > 32768) {
                            }
                            if (player.fpCrashStateTime >= fpAppearTime) {
                                this.numLives--;
                                GameApp.gameScreen.refreshLifeCounter();
                                if (this.numLives == 0) {
                                    this.gameSubState = 1;
                                    this.scoringLocked = true;
                                    GameSoundManager gameSoundManager3 = gameSoundManager;
                                    GameSoundManager.musicStop();
                                    GameSoundManager gameSoundManager4 = gameSoundManager;
                                    GameSoundManager.sfxStopAll(32768);
                                    if (this.playerScore > FrontEnd.bestScore) {
                                        GameApp.instance.publishScoreOnFb(this.playerScore);
                                    }
                                    GameScreen.pushGameOverDialog();
                                    GameScreen.fpFullScreenFade = 65536;
                                } else {
                                    GameScreen.fpFullScreenFade = 0;
                                    GameScreen.fpGameFade = 0;
                                    player.comeBackToLife();
                                    ScreenUpgrades.usedPowerup(ScreenUpgrades.ePowerupExtraLives);
                                    nextGameState(2);
                                }
                            } else if (player.fpCrashStateTime >= fpAppearTime - 131072) {
                                if (this.numLives == 1) {
                                    GameScreen.fpGameFade = ((131072 + player.fpCrashStateTime) - fpAppearTime) >> 1;
                                } else {
                                    GameScreen.fpGameFade = 0;
                                }
                            }
                        }
                        break;
                    case 1:
                        if (GameScreen.fpGameFade < cfpGameOverFadeAmount) {
                            GameScreen.fpGameFade += dt;
                            GameScreen.fpGameFade = GameScreen.fpGameFade < cfpGameOverFadeAmount ? GameScreen.fpGameFade : cfpGameOverFadeAmount;
                        }
                        if (GameScreen.isGameOverSeq) {
                            GameScreen.fpFullScreenFade = GameScreen.fpFullScreenFade - dt < 0 ? 0 : GameScreen.fpFullScreenFade - dt;
                        }
                        break;
                }
                break;
        }
    }

    public void incProgress(int inc) {
        int i = 1000;
        this.progress += inc;
        if (this.progress < 0) {
            i = 0;
        } else if (this.progress <= 1000) {
            i = this.progress;
        }
        this.progress = i;
        if (this.progress <= 150) {
            this.fpDifficulty = 0;
        } else if (this.progress >= 500) {
            this.fpDifficulty = 65536;
        } else {
            int cappedProgress = this.progress < 500 ? this.progress : 500;
            if (cappedProgress < 325) {
                this.fpDifficulty = 16384;
            } else {
                this.fpDifficulty = 32768;
            }
        }
        if (this.progress >= 250) {
            int diff = this.progress - 250;
            int t = (diff << 16) / 750;
            if (t < 0) {
                t = 0;
            } else if (t > 65536) {
                t = 65536;
            }
            this.fpDamageMultiplier = FixedPoint.linearInterpolate(t, 65536, 196608);
        }
    }

    public void vibrateAtPos(int[] pos, int amount) {
        int dt = this.gameTime - this.lastVibrateTime;
        if (dt >= 500) {
            tempPos[0] = TiledLevel.fpGameCameraX;
            tempPos[1] = TiledLevel.fpGameCameraY;
            int d = VecMath.dist2d(pos, tempPos);
            if (d < 4194304) {
                int s = 65536 - ((int) ((((long) d) << 16) / ((long) 4194304)));
                FrontEnd.vibrate((amount * s) >> 16);
                this.lastVibrateTime = this.gameTime;
            }
        }
    }

    public boolean isGameOverPaused() {
        return false;
    }

    public boolean isForcedAbductionEnabled(int objClass) {
        long bit = 1L << objClass;  // REPAIR R8: shl-long in the dex
        return (this.forceAbductClasses & bit) != 0;
    }

    public void setForcedAbduction(long objClassFlags, boolean on) {
        if (objClassFlags != -1) {
            if (on) {
                this.forceAbductClasses = objClassFlags;
            } else {
                this.forceAbductClasses = 0L;
            }
            Vector v = world.vecObjectList;
            int n = v.size();
            for (int i = 0; i < n; i++) {
                GameObj obj = (GameObj) v.elementAt(i);
                if (((1L << obj.objClass) & objClassFlags) != 0) {  // REPAIR R8: shl-long in the dex
                    obj.setTempAbductable(on);
                }
            }
            if (player.grabbedObj != null && player.chainState != 2 && !player.grabbedObj.isAbductionTarget) {
                player.abductAbort();
            }
        }
    }

    public boolean isForcedKillEnabled(int objClass, int objSubType) {
        long bit = 1L << objClass;  // REPAIR R8: shl-long in the dex
        boolean classesMatch = (this.forceKillClasses & bit) != 0;
        long bit2 = 1L << objSubType;  // REPAIR R8: shl-long in the dex
        boolean subTypesMatch = this.forceKillSubTypes == -1 || (this.forceKillSubTypes & bit2) != 0;
        return classesMatch && subTypesMatch;
    }

    public void setForcedKill(long objClassFlags, long objSubTypeFlags, boolean on) {
        if (objClassFlags != -1) {
            if (on) {
                this.forceKillClasses = objClassFlags;
            } else {
                this.forceKillClasses = 0L;
            }
            if (objSubTypeFlags == -1) {
                this.forceKillSubTypes = -1L;
            } else if (on) {
                this.forceKillSubTypes = objSubTypeFlags;
            } else {
                this.forceKillSubTypes = 0L;
            }
            Vector v = world.vecObjectList;
            int n = v.size();
            for (int i = 0; i < n; i++) {
                GameObj obj = (GameObj) v.elementAt(i);
                boolean objClassMatches = objClassFlags == -1 || ((1L << obj.objClass) & objClassFlags) != 0;  // REPAIR R8: shl-long in the dex
                boolean objSubTypeMatches = objSubTypeFlags == -1 || ((1L << obj.subType) & objSubTypeFlags) != 0;  // REPAIR R8: shl-long in the dex
                if (objClassMatches && objSubTypeMatches) {
                    obj.setKillTarget(on);
                    obj.setAbductionTarget(-1);
                }
            }
        }
    }

    public void clearAllForcedAbduction() {
        this.forceAbductClasses = 0L;
    }

    public void clearAllForcedKill() {
        this.forceKillClasses = 0L;
        this.forceKillSubTypes = 0L;
    }

    public void addRescuedAlien() {
        this.numRescuedAliens++;
    }

    public static int getObjSaveIndex(GameObj obj) {
        if (obj == null) {
            return -1;
        }
        return obj.allocIndex;
    }

    public static GameObj getObjFromSaveIndex(int idx) {
        if (idx < 0) {
            return null;
        }
        Vector v = world.vecObjectList;
        return (GameObj) v.elementAt(idx);
    }

    public void saveState(DataOutputStream outputStream) {
        try {
            outputStream.writeInt(FrontEnd.level);
            outputStream.writeInt(FrontEnd.startArea);
            outputStream.writeInt(this.gameFrames);
            outputStream.writeInt(this.playerScore);
            outputStream.writeInt(this.playerCrystals);
            for (int i = 0; i < this.playerCrystalCount.length; i++) {
                outputStream.writeInt(this.playerCrystalCount[i]);
            }
            outputStream.writeInt(this.numRescuedAliens);
            outputStream.writeInt(this.scoringLocked ? 1 : 0);
            outputStream.writeInt(this.scoreMultiplier);
            outputStream.writeInt(this.playerKillChain);
            outputStream.writeInt(this.fpPlayerKillChainTimer);
            outputStream.writeInt(this.numLives);
            outputStream.writeInt(this.progress);
            outputStream.writeInt(this.fpDifficulty);
            outputStream.writeInt(this.fpDamageMultiplier);
            outputStream.writeInt(this.comboMultiplier);
            outputStream.writeInt(this.comboKillChain);
            outputStream.writeInt(this.fpComboKillChainTimer);
            GameApp.outputStreamWriteIntArray(outputStream, this.rectVisible);
            GameApp.outputStreamWriteIntArray(outputStream, this.rectCullSpawner);
            GameApp.outputStreamWriteIntArray(outputStream, this.rectActivateSpawner);
            GameApp.outputStreamWriteIntArray(outputStream, this.rectVisibleActual);
            outputStream.writeInt(this.fpCameraFocusXOffset);
            outputStream.writeInt(this.fpCameraFocusYOffset);
            outputStream.writeInt(this.fpCameraClampYOffset);
            outputStream.writeInt(fpScreenShakeAmount);
            outputStream.writeInt(this.gameState);
            outputStream.writeInt(this.gameSubState);
            outputStream.writeInt(this.fpGameStateTime);
            outputStream.writeLong(this.forceAbductClasses);
            outputStream.writeInt(updateCameraForHelicopter ? 1 : 0);
            GameApp.outputStreamWriteIntArray(outputStream, helicopterPosition);
            world.refreshGameObjList();
            world.setSaveIndices();
            world.saveObjectsFirstPass(outputStream);
            spawnerManager.saveState(outputStream);
            roadManager.saveState(outputStream);
            planeManager.saveState(outputStream);
            world.saveState(outputStream);
            MissionManager.get().saveState(outputStream);
        } catch (Exception e) {
        }
    }

    public void loadState(DataInputStream inputStream) {
        try {
            FrontEnd.level = inputStream.readInt();
            FrontEnd.startArea = inputStream.readInt();
            this.gameFrames = inputStream.readInt();
            this.playerScore = inputStream.readInt();
            this.playerCrystals = inputStream.readInt();
            for (int i = 0; i < this.playerCrystalCount.length; i++) {
                this.playerCrystalCount[i] = inputStream.readInt();
            }
            this.numRescuedAliens = inputStream.readInt();
            this.scoringLocked = inputStream.readInt() != 0;
            this.scoreMultiplier = inputStream.readInt();
            this.playerKillChain = inputStream.readInt();
            this.fpPlayerKillChainTimer = inputStream.readInt();
            this.numLives = inputStream.readInt();
            this.progress = inputStream.readInt();
            this.fpDifficulty = inputStream.readInt();
            this.fpDamageMultiplier = inputStream.readInt();
            this.comboMultiplier = inputStream.readInt();
            this.comboKillChain = inputStream.readInt();
            this.fpComboKillChainTimer = inputStream.readInt();
            GameApp.inputStreamReadIntArray(inputStream, this.rectVisible);
            GameApp.inputStreamReadIntArray(inputStream, this.rectCullSpawner);
            GameApp.inputStreamReadIntArray(inputStream, this.rectActivateSpawner);
            GameApp.inputStreamReadIntArray(inputStream, this.rectVisibleActual);
            this.fpCameraFocusXOffset = inputStream.readInt();
            this.fpCameraFocusYOffset = inputStream.readInt();
            this.fpCameraClampYOffset = inputStream.readInt();
            fpScreenShakeAmount = inputStream.readInt();
            this.gameState = inputStream.readInt();
            this.gameSubState = inputStream.readInt();
            this.fpGameStateTime = inputStream.readInt();
            this.forceAbductClasses = inputStream.readLong();
            updateCameraForHelicopter = inputStream.readInt() != 0;
            GameApp.inputStreamReadIntArray(inputStream, helicopterPosition);
            world.loadObjectsFirstPass(inputStream);
            spawnerManager.loadState(inputStream);
            roadManager.loadState(inputStream);
            planeManager.loadState(inputStream);
            world.loadState(inputStream);
            MissionManager.get().loadState(inputStream);
            GameApp.gameScreen.setScoreText(this.playerScore);
            GameApp.gameScreen.setCrystalsText(this.playerCrystals);
        } catch (Exception e) {
        }
    }

    public static String formatNumber(int n) {
        if (n == 0) {
            return "0";
        }
        String s = "";
        while (n > 0) {
            int r = n % 1000;
            if (n >= 1000) {
                s = "," + GameApp.formatNumber(r, 3, '0') + s;
            } else {
                s = "" + r + s;
            }
            n = (n - r) / 1000;
        }
        return s;
    }

    public boolean canSave() {
        if (this.gameState == 2) {
            return true;
        }
        return this.gameState == 3 && this.gameSubState != 1;
    }
}
