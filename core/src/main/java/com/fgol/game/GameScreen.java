package com.fgol.game;

import com.fgol.lib.gfx.BaseScreen;
import com.fgol.lib.gfx.ClipRect;
import com.fgol.lib.gfx.GfxUtils;
import com.fgol.lib.gfx.ImageSequence;
import com.fgol.lib.gfx.ImageSet;
import com.fgol.lib.gui.BitmapFont;
import com.fgol.lib.gui.control.ControlHandler;
import com.fgol.lib.gui.control.GuiControl;
import com.fgol.lib.gui.image.AnimImage;
import com.fgol.lib.gui.image.IconImage;
import com.fgol.lib.gui.image.TextImage;
import com.fgol.lib.gui.layout.CellLayout;
import com.fgol.lib.gui.layout.MenuLayout;
import com.fgol.lib.gui.layout.ScreenLayout;
import com.fgol.lib.sys.FixedPoint;
import com.fgol.lib.sys.VecMath;
import com.fgol.platform.graphics.fgolGraphics;
import com.fgol.platform.system.Host;
import com.fgol.platform.system.SoundBank;
import java.util.Vector;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class GameScreen extends CellLayout implements ControlHandler {
    public static final int cBombFadeCol = 16777215;
    public static final int cColMultiplier = 16736352;
    public static final int cGameOverFadeCol = 0;
    public static final int cMaxAbductText = 3;
    public static final int cMaxFixedWorldText = 3;
    public static final int cMaxLifeIcons = 5;
    public static final int cMaxMissionText = 2;
    public static final int cMultiplierFadeRate = 196608;
    public static final int cPauseFadeDuration = 16384;
    public static ExtraLifeScreen cellExtraLife;
    public static GameOverScreen cellGameOver;
    public static CellMissionInfo cellMissionInfo;
    public static ScreenLayout currentDialog;
    public static int currentObjDrawLayer;
    public static int displayHeight;
    public static int displayWidth;
    public static int dpad_x;
    public static int dpad_y;
    public static BitmapFont fontGame;
    public static BitmapFont fontScore;
    public static int fpMultiplierFade;
    public static int fpWidescreenBorderBlend;
    public static GameLogic game;
    public static ImageSequence gfxAbductionArrow;
    public static ImageSequence gfxAchievementBoxBar;
    public static ImageSequence gfxAchievementBoxCorner;
    public static ImageSequence gfxAchievementBoxMiddle;
    public static ImageSequence gfxAchievementBoxTop;
    public static ImageSequence gfxBestScoreIcon;
    public static ImageSequence gfxDPad;
    public static ImageSequence gfxDPadDot;
    public static ImageSequence gfxDestroyArrow;
    public static ImageSequence gfxGuiBomb;
    public static ImageSequence gfxGuiHealth;
    public static ImageSequence gfxGuiMenu;
    public static ImageSequence gfxGuiScore;
    public static ImageSequence gfxInfoBox;
    public static ImageSequence gfxKillArrow;
    public static ImageSequence gfxMenuButton;
    public static ImageSequence gfxMenuMenu;
    public static ImageSequence gfxMenuNext;
    public static ImageSequence gfxMenuNo;
    public static ImageSequence gfxMenuYes;
    public static ImageSequence gfxShipLife;
    public static PowerBarImage iconHealth;
    public static IconImageMissionIndicator iconMissionTarget;
    public static IconImageMissionIndicator iconMissionTargetOverlay;
    public static IconImage iconScore;
    private static int indicatorAnimsetIndex;
    private static int[] indicatorAnimsets;
    public static ImageSet isGame;
    public static int lastMultiplierDrawn;
    public static TextImage textBestScore;
    public static TextImage textCrystalScore;
    public static TextImage textMissionProgress;
    public static TextImage textMissionTime;
    public static TextImage textMissionType;
    public static TextImage textScore;
    public static TextImage textWeapons;
    public static World world;
    boolean continuePause;
    int fp_pausefade;
    int numMissionText;
    boolean pauseFadeIn;
    boolean pauseFadeOut;
    ConfirmScreen screenConfirm;
    int screenShotNum;
    public static TiledLevel tiledLevel = new TiledLevel();
    public static ParallaxObjects parallaxObjects = null;
    public static Effects effects = null;
    public static Background background = null;
    public static boolean loaded = false;
    public static boolean skipDrawFirstFrame = false;
    public static boolean openingNewGame = false;
    public static long gameDuration = 0;
    public static boolean reducedBackgroundFX = false;
    public static ImageSet[] isAnims = null;
    public static ImageSequence[] gfxCrystalIcon = new ImageSequence[4];
    public static int[] animImageSets = {0, 1, 2, 3, 4, 5, 6, 7};
    public static MenuLayout menuPause = new MenuLayout();
    public static GuiControl ctrlPauseTitle = new GuiControl(true);
    public static GuiControl ctrlPauseResume = new GuiControl(true);
    public static GuiControl ctrlPauseOptions = new GuiControl(true);
    public static GuiControl ctrlPauseControls = new GuiControl(true);
    public static GuiControl ctrlPauseHelp = new GuiControl(true);
    public static GuiControl ctrlPauseEndGame = new GuiControl(true);
    public static GuiControl ctrlMenu = new GuiControl(true);
    public static GuiControl ctrlWeapon = new GuiControl(true);
    public static CellLayout cellBestScore = new CellLayout(1);
    public static IconImage[] iconLives = new IconImage[5];
    public static CellLayout cellCrystalScore = new CellLayout(1);
    public static TextImage[] textMultiplier = new TextImage[3];
    public static CellLayout cellMissionText = new CellLayout(3);
    public static int fpFullScreenFade = 0;
    public static final int cFullScreenFadeCol = FrontEnd.colFade & 16777215;
    public static int fpGameFade = 0;
    public static final int cPauseFadeCol = cFullScreenFadeCol;
    public static int fpFlashTimer = 0;
    public static boolean fastFlash = false;
    public static int fpFastFlashTimer = 0;
    public static int worldTextOffset = 0;
    public static int numFixedWorldText = 0;
    public static int numAchTexts = 0;
    public static Vector vecDebugPrimsTemp = new Vector();
    public static Vector vecDebugPrimsPermanent = new Vector();
    private static int last_mission_time = -1;
    private static int last_mission_progress = -1;
    private static String[] strMissionActions = {"KILL", "ABDUCT", "DAMAGE", "DESTROY"};
    public static int numAbductText = 0;
    private static boolean showExtraLifeDialog = false;
    public static boolean isGameOverSeq = false;
    static float time = 0.0f;
    public static int[] dpad = {0, 0};
    public static boolean dpad_pressed = false;
    public static boolean dpad_boost = false;
    public static int dpad_blendcol = 16777215;
    public static int last_time = -1;
    public static int last_score = -1;
    public static int last_crystals = -1;
    static Vector vecWorldText = new Vector();
    static Vector vecAchText = new Vector();
    static int[] tempRect = new int[4];
    static int[] tempPos = new int[2];

    public GameScreen() {
        super(4);
        this.fp_pausefade = 0;
        this.pauseFadeIn = false;
        this.pauseFadeOut = false;
        this.continuePause = false;
        this.numMissionText = 0;
        this.screenShotNum = 0;
        setRow(0, 5, 4);
        setRow(1, 6, 1);
        setRow(2, 2, 20);
        setRow(3, 1, 4);
        this.controlHandler = this;
        displayWidth = BaseScreen.displayWidth;
        displayHeight = BaseScreen.displayHeight;
        game = new GameLogic();
        ParallaxObjects parallaxObjects2 = parallaxObjects;
        parallaxObjects = ParallaxObjects.instance;
        effects = Effects.instance;
        background = new Background();
        int numAnimImageSets = animImageSets.length;
        isAnims = new ImageSet[numAnimImageSets];
        for (int i = 0; i < numAnimImageSets; i++) {
            isAnims[i] = new ImageSet(AnimData.imageSetNames[animImageSets[i]], false);
        }
        isGame = isAnims[2];
        gfxGuiHealth = isGame.getImageSequence("health");
        gfxGuiScore = isGame.getImageSequence("score");
        gfxGuiMenu = isGame.getImageSequence("menu");
        gfxGuiBomb = isGame.getImageSequence("weaponmissile");
        gfxAbductionArrow = isGame.getImageSequence("abduct-arrow");
        gfxKillArrow = isGame.getImageSequence("kill-arrow");
        gfxDestroyArrow = isGame.getImageSequence("destroy-arrow");
        gfxShipLife = isGame.getImageSequence("ship-life");
        gfxMenuButton = isGame.getImageSequence("button");
        gfxMenuMenu = isGame.getImageSequence("menubutton");
        gfxMenuYes = isGame.getImageSequence("yes");
        gfxMenuNo = isGame.getImageSequence("no");
        gfxMenuNext = isGame.getImageSequence("next");
        gfxInfoBox = isGame.getImageSequence("info-box");
        gfxBestScoreIcon = isGame.getImageSequence("trophy");
        gfxCrystalIcon[0] = isGame.getImageSequence("red-crystal");
        gfxCrystalIcon[1] = isGame.getImageSequence("green-crystal");
        gfxCrystalIcon[2] = isGame.getImageSequence("blue-crystal");
        gfxCrystalIcon[3] = isGame.getImageSequence("black-crystal");
        gfxAchievementBoxTop = isGame.getImageSequence("achievementbox-up");
        gfxAchievementBoxMiddle = isGame.getImageSequence("achievementbox-middle");
        gfxAchievementBoxCorner = isGame.getImageSequence("achievementbox-corner");
        gfxAchievementBoxBar = isGame.getImageSequence("achievement-bar");
        gfxDPad = isGame.getImageSequence("dpad");
        gfxDPadDot = isGame.getImageSequence("dpad-dot");
        this.screenConfirm = new ConfirmScreen("End Game", "Are you sure?", gfxMenuYes, gfxMenuNo);
        ctrlMenu.controlImage = new IconImage(gfxGuiMenu, 0);
        ctrlMenu.border = getScaledX(8);
        ctrlWeapon.controlImage = new IconImage(gfxGuiBomb, 0);
        textScore = new TextImage(fontScore, "00000");
        textBestScore = new TextImage(fontScore, "00000", FixedPoint.stringToFP("0.85"), -1342177281);
        textWeapons = new TextImage(fontScore, "0", 65536, -1549734);
        iconScore = new IconImage(gfxGuiScore, 0);
        iconScore.overlay = textScore;
        iconHealth = new PowerBarImage(gfxGuiHealth);
        for (int i2 = 0; i2 < 5; i2++) {
            iconLives[i2] = new IconImage(gfxShipLife, 0);
        }
        textMultiplier[0] = new TextImage(fontGame, "X2");
        textMultiplier[1] = new TextImage(fontGame, "X4");
        textMultiplier[2] = new TextImage(fontGame, "X8");
        cellBestScore.setRow(0, 2, -1);
        cellBestScore.setCell(0, 0, new IconImage(gfxBestScoreIcon, 0), -1, 3);
        cellBestScore.setCell(0, 1, textBestScore, -1, 3);
        cellBestScore.layout();
        textCrystalScore = new TextImage(fontScore, "00000", FixedPoint.stringToFP("0.9"), -1342197841);
        cellCrystalScore.setRow(0, 2, -1);
        cellCrystalScore.setCell(0, 0, new AnimImage(gfxCrystalIcon[0], 10), -1, 3);
        cellCrystalScore.setCell(0, 1, textCrystalScore, -1, 3);
        cellCrystalScore.layout();
        setCell(0, 0, ctrlMenu, 1, 3);
        setCell(0, 1, cellBestScore, 4, 3);
        setCell(0, 2, iconScore, 4, 3);
        setCell(0, 3, cellCrystalScore, 3, 3);
        setCell(0, 4, iconHealth, 3, 3);
        setCell(1, 0, null, 1, 0);
        for (int i3 = 0; i3 < 5; i3++) {
            setCell(1, i3 + 1, iconLives[i3], -1, 3);
            if (i3 < 5) {
                iconLives[i3].image = -1;
            }
        }
        setCell(2, 0, null, 1, 0);
        setCell(2, 1, null, 3, 0);
        setCell(3, 0, null, 1, 0);
        layout();
        addControl(ctrlWeapon);
        addControl(textWeapons);
        for (int i4 = 0; i4 < animImageSets.length; i4++) {
            AnimData.initAnimImageSet(animImageSets[i4], isAnims[i4]);
        }
        CollData.initAllData();
        iconMissionTarget = new IconImageMissionIndicator(AnimData.animSets[3][0], 0);
        iconMissionTargetOverlay = new IconImageMissionIndicator(AnimData.animSets[3][0], 0);
        textMissionTime = new TextImage(fontGame, "0:34", 32768, -8655955);
        textMissionType = new TextImage(fontGame, "ABDUCT", 32768, -1549734);
        textMissionProgress = new TextImage(fontGame, "0 OF 4", 32768, -8655955);
        cellMissionInfo = new CellMissionInfo(gfxInfoBox);
        cellMissionInfo.setRow(0, 4, 1);
        cellMissionInfo.setCell(0, 0, null, 0, 0);
        cellMissionInfo.setCell(0, 1, cellMissionText, 4, 0);
        cellMissionInfo.setCell(0, 2, null, 1, 0);
        cellMissionInfo.setCell(0, 3, iconMissionTarget, 4, 0);
        cellMissionText.setRow(0, 1, 1);
        cellMissionText.setRow(1, 1, 1);
        cellMissionText.setRow(2, 1, 1);
        cellMissionText.setCell(0, 0, textMissionTime, 1, 2);
        cellMissionText.setCell(1, 0, textMissionType, 1, 2);
        cellMissionText.setCell(2, 0, textMissionProgress, 1, 2);
        ctrlPauseTitle.controlImage = new TextImage(fontScore, "PAUSED");
        ctrlPauseResume.controlImage = new IconImage(gfxMenuButton, 0);
        ctrlPauseOptions.controlImage = new IconImage(gfxMenuButton, 0);
        ctrlPauseControls.controlImage = new IconImage(gfxMenuButton, 0);
        ctrlPauseHelp.controlImage = new IconImage(gfxMenuButton, 0);
        ctrlPauseEndGame.controlImage = new IconImage(gfxMenuButton, 0);
        ctrlPauseResume.controlImage.overlay = new TextImage(FrontEnd.font, "RESUME", 65536);
        ctrlPauseOptions.controlImage.overlay = new TextImage(FrontEnd.font, "OPTIONS", 65536);
        ctrlPauseControls.controlImage.overlay = new TextImage(FrontEnd.font, "CONTROLS", 65536);
        ctrlPauseHelp.controlImage.overlay = new TextImage(FrontEnd.font, "HELP", 65536);
        ctrlPauseEndGame.controlImage.overlay = new TextImage(FrontEnd.font, "END GAME", 65536);
        int offset = (displayHeight / 320) * (-2);
        ((IconImage) ctrlPauseResume.controlImage).setOverlayOffset(1, 1, 0, offset);
        ((IconImage) ctrlPauseOptions.controlImage).setOverlayOffset(1, 1, 0, offset);
        ((IconImage) ctrlPauseControls.controlImage).setOverlayOffset(1, 1, 0, offset);
        ((IconImage) ctrlPauseHelp.controlImage).setOverlayOffset(1, 1, 0, offset);
        ((IconImage) ctrlPauseEndGame.controlImage).setOverlayOffset(1, 1, 0, offset);
        menuPause.addControl(ctrlPauseTitle);
        menuPause.addControl(ctrlPauseResume);
        menuPause.addControl(ctrlPauseOptions);
        menuPause.addControl(ctrlPauseControls);
        menuPause.addControl(ctrlPauseHelp);
        menuPause.addControl(ctrlPauseEndGame);
        updateMenuHeight(menuPause);
        cellGameOver = new GameOverScreen();
        cellExtraLife = new ExtraLifeScreen();
        menuPause.layout();
        menuPause.open();
        loaded = true;
        if (GameApp.crapDevice) {
            reducedBackgroundFX = true;
        }
    }

    public static void showMissionInfo(int[] indicator_animsets, int mission_action, int secs_left) {
        indicatorAnimsetIndex = 0;
        indicatorAnimsets = indicator_animsets;
        setMissionTargetAnimset(indicator_animsets[0]);
        textMissionType.setText(strMissionActions[mission_action]);
        cellMissionInfo.clipRect.x0 = (short) getScaledX(8);
        cellMissionInfo.clipRect.y0 = (short) getScaledY(50);
        cellMissionInfo.clipRect.w = (short) getScaledX(140);
        cellMissionInfo.clipRect.h = (short) (gfxInfoBox.getRectHeight(0) - (gfxInfoBox.getRectWidth(0) * 2));
        GameApp.gameScreen.addControl(cellMissionInfo);
    }

    public static void setMissionTargetAnimset(int animset) {
        iconMissionTarget.imgSeq = AnimData.animSets[animset][0];
        if (animset == 13 || animset == 106) {
            if (animset == 13) {
                iconMissionTarget.imgSeq = AnimData.animSets[animset][0];
                iconMissionTargetOverlay.imgSeq = AnimData.animSets[animset][0];
                iconMissionTargetOverlay.image = 0;
            }
            if (animset == 106) {
                iconMissionTarget.imgSeq = AnimData.animSets[animset][1];
                iconMissionTargetOverlay.imgSeq = AnimData.animSets[animset][3];
                iconMissionTargetOverlay.image = 6;
            }
            iconMissionTarget.overlay = iconMissionTargetOverlay;
            return;
        }
        iconMissionTarget.overlay = null;
    }

    public static void hideMissionInfo() {
        last_mission_time = -1;
        last_mission_progress = -1;
        GameApp.gameScreen.controlList.removeElement(cellMissionInfo);
    }

    public static void updateMissionTime(int secs_left) {
        if (last_mission_time != secs_left) {
            int mins = secs_left / 60;
            int secs = secs_left % 60;
            textMissionTime.setText("" + mins + ":" + (secs < 10 ? "0" : "") + secs);
            if (indicatorAnimsets != null && indicatorAnimsets.length > 1) {
                indicatorAnimsetIndex++;
                while (indicatorAnimsetIndex < 0) {
                    indicatorAnimsetIndex += (indicatorAnimsets.length - 1) + 0 + 1;
                }
                while (indicatorAnimsetIndex > indicatorAnimsets.length - 1) {
                    indicatorAnimsetIndex -= ((indicatorAnimsets.length - 1) + 0) + 1;
                }
                setMissionTargetAnimset(indicatorAnimsets[indicatorAnimsetIndex]);
            }
            last_mission_time = secs_left;
        }
    }

    public static void updateMissionProgress(int done, int out_of) {
        if (last_mission_progress != done) {
            textMissionProgress.setText("" + done + " OF " + out_of);
            last_mission_progress = done;
        }
    }

    public static boolean isPaused() {
        if (currentDialog == cellGameOver) {
            return game.isGameOverPaused();
        }
        return currentDialog != null;
    }

    public static boolean isOnGameOverScreen() {
        return currentDialog == cellGameOver;
    }

    public static void addAbductText(String text) {
        WorldText wt = WorldText.create(FrontEnd.font, text, -1358909601, displayWidth / 2, ((numAbductText % 3) * getScaledY(16)) + ((displayHeight * 2) / 3), true, false, -1);
        vecWorldText.addElement(wt);
        numAbductText++;
    }

    @Override // com.fgol.lib.gui.layout.CellLayout, com.fgol.lib.gui.layout.ScreenLayout, com.fgol.lib.gui.control.GuiContainer
    public void layout() {
        super.layout();
        displayWidth = BaseScreen.displayWidth;
        displayHeight = BaseScreen.displayHeight;
        for (int i = 0; i < 3; i++) {
            ClipRect cr = textMultiplier[i].clipRect;
            cr.x0 = (short) ((displayWidth - cr.w) - getScaledX(5));
            cr.y0 = (short) ((displayHeight - cr.h) - getScaledY(5));
        }
        ctrlWeapon.greyed = ScreenUpgrades.getAmmoCount() <= 0;
        ctrlWeapon.clipRect.x0 = (short) getScaledX(4);
        ctrlWeapon.clipRect.y0 = (short) ((displayHeight - gfxGuiBomb.getRectHeight(0)) - getScaledY(4));
        textWeapons.clipRect.x0 = (short) (gfxGuiBomb.getRectWidth(0) + ctrlWeapon.clipRect.x0 + getScaledX(4));
        textWeapons.clipRect.y0 = (short) ((displayHeight - fontScore.getFontHeight()) - getScaledY(4));
    }

    public void updateBestScore() {
        textBestScore.setText(GameApp.formatNumber(FrontEnd.bestScore, 5, '0'));
        cellBestScore.layout();
    }

    public void setShipStats() {
        if (ScreenUpgrades.ship != GameApp.shipStats.shipLevel) {
            isAnims[GameApp.shipStats.shipImageSet].unloadImages();
        }
        GameApp.shipStats.set(ScreenUpgrades.ship, ScreenUpgrades.getUpgradeCount(ScreenUpgrades.eUpgradeSpeed), ScreenUpgrades.getUpgradeCount(ScreenUpgrades.eUpgradeShield), ScreenUpgrades.getPowerupCount(ScreenUpgrades.ePowerupCrystalRate), ScreenUpgrades.getUpgradeCount(ScreenUpgrades.eUpgradeMagnet));
        isAnims[GameApp.shipStats.shipImageSet].reloadImages();
    }

    @Override // com.fgol.lib.gui.layout.CellLayout, com.fgol.lib.gui.layout.ScreenLayout
    public void open() {
        if (FrontEnd.firstBootEver) {
            Host.flurryLog("UIFlow-GameScreen-FirstTime");
        } else {
            Host.flurryLog("UIFlow-GameScreen");
        }
        FrontEnd.instance.unload();
        super.open();
        GameApp.gameScreen.setShipStats();
        tiledLevel.reload();
        for (int i = 0; i <= 2; i++) {
            isAnims[i].reloadImages();
        }
        effects.reload();
        updateBestScore();
        if (openingNewGame) {
            openingNewGame = false;
            newGame();
            Host.flurryLogBeginTimed("GameDuration");
        }
        if (GameApp.continueGameAvailable) {
            FrontEnd.instance.popPreviousScreen();
            GameApp.continueGameAvailable = false;
            GameApp.loadGame(false);
            skipDrawFirstFrame = true;
            fpFullScreenFade = 0;
            fpGameFade = 0;
            refreshLifeCounter();
            this.continuePause = true;
            pushScreen(menuPause, true);
            this.fp_pausefade = 0;
            this.pauseFadeIn = true;
        }
        dpad_blendcol = 16777215;
    }

    @Override // com.fgol.lib.gui.layout.CellLayout, com.fgol.lib.gui.layout.ScreenLayout
    public void close() {
        super.close();
        for (int i = 1; i < isAnims.length; i++) {
            isAnims[i].unloadImages();
        }
        effects.unload();
        tiledLevel.unload();
        FrontEnd.instance.reload();
    }

    public void prepareForNewGame() {
        tiledLevel.loadLevel("/level1.bin");
        background.loadImages(FrontEnd.level);
        tiledLevel.reload();
        for (int i = 0; i <= 0; i++) {
            isAnims[i].reloadImages();
        }
        effects.reload();
        currentDialog = null;
        this.fp_pausefade = 16384;
        this.pauseFadeOut = false;
        this.pauseFadeIn = false;
        fpGameFade = 0;
        this.continuePause = false;
        openingNewGame = true;
    }

    private CellLayout createGameOverScreen() {
        return null;
    }

    public static void pushExtraLifeDialog() {
        if (!showExtraLifeDialog) {
            GameApp.gameScreen.addControl(cellExtraLife);
            showExtraLifeDialog = true;
        }
        cellExtraLife.open();
        FrontEnd.doTransition(cellExtraLife, 40, 3500, 500);
        FrontEnd.doTransition(cellExtraLife, 24, 0, 500);
    }

    public static void popExtraLifeDialog() {
        FrontEnd.doTransition(cellExtraLife, 40, 0, 500);
    }

    private void removeExtraLifeDialog() {
        if (showExtraLifeDialog) {
            GameApp.gameScreen.controlList.removeElement(cellExtraLife);
            cellExtraLife.close();
            showExtraLifeDialog = false;
        }
    }

    public static void pushGameOverDialog() {
        GameApp.gameScreen.pushScreen(cellGameOver, true);
    }

    public static void updateMenuHeight(MenuLayout menu) {
        menu.clipRect.h = (short) ((displayHeight * 2) / 3);
        menu.clipRect.w = (short) (displayWidth / 2);
        menu.clipRect.x0 = (short) ((displayWidth - menu.clipRect.w) / 2);
        menu.clipRect.y0 = (short) ((displayHeight - menu.clipRect.h) / 2);
        menu.layout();
    }

    public void pushScreen(ScreenLayout container, boolean transition) {
        currentDialog = container;
        if (currentDialog.controlHandler == null) {
            currentDialog.controlHandler = this;
        }
        if (currentDialog instanceof MenuLayout) {
            updateMenuHeight((MenuLayout) currentDialog);
        } else if (currentDialog == cellGameOver) {
            currentDialog.clipRect.w = (short) (displayWidth >> 1);
            currentDialog.clipRect.h = (short) ((displayHeight * 2) / 5);
            currentDialog.clipRect.x0 = (short) (displayWidth >> 2);
            currentDialog.clipRect.y0 = (short) (displayHeight >> 2);
        } else {
            currentDialog.clipRect.w = (short) BaseScreen.displayWidth;
            currentDialog.clipRect.h = (short) BaseScreen.displayHeight;
        }
        currentDialog.open();
    }

    private void htcDesireNexusOneWorkaround() {
        Host.gc();
    }

    @Override // com.fgol.lib.gui.control.ControlHandler
    public void controlExecuted(ScreenLayout container, GuiControl control) {
        SoundBank.sfxPlay(0, false, 100, 0);
        if (control == ctrlMenu && game.gameState == 2) {
            if (currentDialog == null) {
                pushScreen(menuPause, true);
                this.fp_pausefade = 0;
                this.pauseFadeIn = true;
            } else {
                this.fp_pausefade = 0;
                this.pauseFadeOut = true;
                htcDesireNexusOneWorkaround();
            }
        }
        if (control == ctrlPauseEndGame) {
            pushScreen(this.screenConfirm, true);
        }
        if (control == ctrlPauseOptions) {
            FrontEnd.instance.pushScreen(FrontEnd.screenOptions, true);
        }
        if (control == ctrlPauseHelp) {
            FrontEnd.instance.pushScreen(FrontEnd.screenTips, true);
        }
        if (control == ctrlPauseControls) {
            FrontEnd.instance.pushScreen(FrontEnd.cellChooseControls, true);
            this.fp_pausefade = 0;
            this.pauseFadeOut = true;
        }
        if (control == this.screenConfirm.ctrlYes) {
            game.notifyEndGame();
            FrontEnd.instance.open();
            this.fp_pausefade = 0;
            this.pauseFadeOut = true;
            GameSoundManager.musicPlay(-1);
            GameSoundManager.sfxStopAll(0);
            SoundBank.sfxClearSavedLoops();
        }
        if (control == this.screenConfirm.ctrlNo || control == ctrlPauseResume) {
            this.fp_pausefade = 0;
            this.pauseFadeOut = true;
            htcDesireNexusOneWorkaround();
        }
    }

    public void newGame() {
        gameDuration = 0L;
        if (!reducedBackgroundFX) {
            parallaxObjects.loadBackgroundImages();
        }
        textScore.setText(GameApp.formatNumber(0, 5, '0'));
        fpWidescreenBorderBlend = 0;
        fpMultiplierFade = 0;
        lastMultiplierDrawn = -1;
        resetWorldText();
        game.newGame();
        if (ScreenUpgrades.getAmmoCount() > 0) {
            textWeapons.setText("" + ScreenUpgrades.getAmmoCount());
        } else {
            textWeapons.setText("");
        }
        refreshLifeCounter();
        removeExtraLifeDialog();
        GameLogic gameLogic = game;
        GameLogic.player.updateHealthBar();
        refreshHealthBarScale();
        iconHealth.resetToCurrent();
        cellExtraLife.resetSaves();
        isGameOverSeq = false;
    }

    /* MERGED from vineflower: bytecode fingerprint matches (tools/merge_methods.py) */
   @Override
   public void process() {
      boolean var2 = true;
      if (!GameApp.isLoading) {
         boolean var3 = ScreenUpgrades.weaponUnlocked[ScreenUpgrades.ship];
         GuiControl var4 = ctrlWeapon;
         boolean var1;
         if (!var3) {
            var1 = true;
         } else {
            var1 = false;
         }

         var4.hidden = var1;
         if (var3) {
            var4 = ctrlWeapon;
            if (ScreenUpgrades.getAmmoCount() <= 0) {
               var1 = var2;
            } else {
               var1 = false;
            }

            var4.greyed = var1;
            if (game.gameState == 2 && !isPaused()) {
               textWeapons.setText("" + ScreenUpgrades.getAmmoCount());
            }
         }

         if (FrontEnd.dpad_enabled && !isPaused() && game.gameState == 2) {
            this.processDPad();
         }

         super.process();
         if (currentDialog != null) {
            currentDialog.process();
         }

         if (!isPaused()) {
            if (game.gameState == 2) {
               gameDuration = gameDuration + GameApp.lastFrameTime;
            }

            game.process();
            background.process();
            effects.process();
            if (!reducedBackgroundFX) {
               parallaxObjects.process();
            }

            tiledLevel.process();
            this.setScoreText(game.playerScore);
            this.setCrystalsText(game.playerCrystals);
            this.processWorldText();
            this.updateFlashing();
         }
      }
   }

    /* MERGED from vineflower: bytecode fingerprint matches (tools/merge_methods.py) */
   public void updateFlashing() {
      boolean var2 = false;
      int var1 = GameApp.fp_deltatime;
      fpFastFlashTimer += var1;
      if (fpFastFlashTimer > 16384) {
         fpFastFlashTimer = 0;
         if (!fastFlash) {
            var2 = true;
         }

         fastFlash = var2;
      }
   }

    public static boolean isControlBeingTouched(GuiControl ctrl) {
        int px = BaseScreen.pointerX[0];
        int py = BaseScreen.pointerY[0];
        int x0 = ctrl.clipRect.x0;
        int y0 = ctrl.clipRect.y0;
        int w = ctrl.clipRect.w;
        int h = ctrl.clipRect.h;
        int x1 = x0 + w;
        int y1 = y0 + h;
        return px >= x0 && px <= x1 && py >= y0 && py <= y1;
    }

    @Override // com.fgol.lib.gui.layout.CellLayout, com.fgol.lib.gui.layout.ScreenLayout, com.fgol.lib.gui.control.GuiContainer
    public void paint(fgolGraphics g) {
        if (!isGameOverSeq) {
            if (skipDrawFirstFrame) {
                skipDrawFirstFrame = false;
                g.setColor(FrontEnd.colFade);
                g.fillRect(0, 0, displayWidth, displayHeight);
                return;
            }
            if (this.continuePause) {
                skipDrawFirstFrame = false;
                g.setColor(FrontEnd.colFade);
                g.fillRect(0, 0, displayWidth, displayHeight);
                super.paint(g);
                drawDialog(g);
                if (currentDialog == null) {
                    this.continuePause = false;
                    return;
                }
                return;
            }
            background.paint(g);
            initDrawGameObjects();
            if (!reducedBackgroundFX) {
                parallaxObjects.paintBackClouds(g);
                tiledLevel.drawTiles(g, 2);
                tiledLevel.drawTiles(g, 1);
                parallaxObjects.paintBird(g);
                parallaxObjects.paintObjects(g);
            }
            effects.paint(g, 0);
            drawGameObjects(g, 0, 3);
            effects.paint(g, 1);
            AnimSprite.resetTintColor(g);
            tiledLevel.drawTiles(g, 0);
            drawGameObjects(g, 4, 9);
            if (!reducedBackgroundFX) {
                parallaxObjects.paintFrontClouds(g);
            }
            finishDrawGameObjects();
            effects.paint(g, 2);
            AnimSprite.resetTintColor(g);
            drawGameFade(g);
            drawWidescreenBorders(g);
            if (game.gameState == 2) {
                super.paint(g);
                drawMultiplier(g);
                if (FrontEnd.dpad_enabled && !isPaused() && game.gameState == 2) {
                    drawDPad(g);
                }
            }
            drawWorldText(g);
        }
        if (showExtraLifeDialog) {
            cellExtraLife.paint(g);
        }
        drawDialog(g);
        drawFullScreenFade(g);
        drawDebugStuff(g);
    }

    public void drawTempBackground(fgolGraphics g) {
        g.setColor(-15720352);
        g.fillRect(0, 0, displayWidth, displayHeight);
    }

    public void drawGameObjects(fgolGraphics g, int firstLayer, int lastLayer) {
        for (int i = firstLayer; i <= lastLayer; i++) {
            currentObjDrawLayer = i;
            Vector v = world.vecObjectDrawLists[i];
            int n = v.size();
            for (int j = 0; j < n; j++) {
                GameObj obj = (GameObj) v.elementAt(j);
                obj.paint(g);
            }
        }
    }

    protected void initDrawGameObjects() {
        world.refreshObjectDrawOrder();
    }

    protected void finishDrawGameObjects() {
        world.clearObjectDrawOrder();
    }

    public void drawFullScreenFade(fgolGraphics g) {
        if (fpFullScreenFade != 0) {
            int alpha = (fpFullScreenFade * 255) >> 16;
            g.setColor(cFullScreenFadeCol | (alpha << 24));
            g.fillRect(0, 0, displayWidth, displayHeight);
        }
    }

    public void drawGameFade(fgolGraphics g) {
        int fpFadeAmount;
        int fadeCol;
        if (fpGameFade == 0) {
            GameLogic gameLogic = game;
            if (GameLogic.player.smartBombTimer == 0) {
                return;
            }
        }
        GameLogic gameLogic2 = game;
        if (GameLogic.player.smartBombTimer == 0) {
            fpFadeAmount = fpGameFade;
        } else {
            GameLogic gameLogic3 = game;
            fpFadeAmount = GameLogic.player.smartBombTimer;
        }
        int fadeCol2 = ((fpFadeAmount * 255) >> 16) << 24;
        if (game.gameState == 3) {
            fadeCol = fadeCol2 | 0;
        } else {
            GameLogic gameLogic4 = game;
            if (GameLogic.player.smartBombTimer > 0) {
                fadeCol = fadeCol2 | 16777215;
            } else {
                fadeCol = fadeCol2 | cPauseFadeCol;
            }
        }
        g.setColor(fadeCol);
        g.fillRect(0, 0, displayWidth, displayHeight);
    }

    public void processDPad() {
        int w = gfxDPad.getRectWidth(0) * 2;
        int h = gfxDPad.getRectHeight(0) * 2;
        if (keysPressed(256)) {
            dpad_pressed = true;
            dpad_x = BaseScreen.pointerX[0];
            dpad_y = BaseScreen.pointerY[0];
        }
        if (keysDown(256) && dpad_pressed) {
            int dx = (BaseScreen.pointerX[0] - dpad_x) << 16;
            int dy = (BaseScreen.pointerY[0] - dpad_y) << 16;
            if ((dx < 0 ? -dx : dx) > 0) {
                dpad[0] = (dx * 2) / w;
                dpad[1] = (dy * 2) / h;
                int len = VecMath.len2d(dpad);
                if (len > 65536) {
                    len = VecMath.norm2d(dpad, dpad);
                }
                if (len < 8192) {
                    VecMath.norm2d(dpad, dpad);
                    dpad[0] = (int) ((((long) dpad[0]) * 8192) >> 16);
                    dpad[1] = (int) ((((long) dpad[1]) * 8192) >> 16);
                    len = 8192;
                }
                dpad_boost = len > 81920;
                return;
            }
            return;
        }
        if (dpad[0] < 0) {
        }
        dpad[0] = (dpad[0] * 9) / 10;
        dpad[1] = (dpad[1] * 9) / 10;
        if ((dpad[0] < 0 ? -dpad[0] : dpad[0]) < 8192) {
            if ((dpad[1] < 0 ? -dpad[1] : dpad[1]) < 8192) {
                dpad[0] = 0;
                dpad[1] = 0;
            }
        }
        dpad_pressed = false;
        dpad_boost = false;
    }

    public void drawDPad(fgolGraphics g) {
        int targetcol;
        int w = gfxDPad.getRectWidth(0);
        int h = gfxDPad.getRectHeight(0);
        int dw = gfxDPadDot.getRectWidth(0);
        int dh = gfxDPadDot.getRectHeight(0);
        int dx = ((dpad[0] * w) >> 16) / 2;
        int dy = ((dpad[1] * h) >> 16) / 2;
        int cx = dpad_x;
        int cy = dpad_y;
        if (dpad_pressed) {
            if (dpad_boost) {
                targetcol = -12582913;
            } else {
                targetcol = -1;
            }
        } else {
            targetcol = 16777215;
        }
        dpad_blendcol = GfxUtils.lerpColourWithAlpha(16384, dpad_blendcol, targetcol);
        if ((dpad_blendcol & (-268435456)) != 0) {
            g.setBlendColor(dpad_blendcol);
            gfxDPad.drawImage(g, 0, cx - (w / 2), cy - (h / 2));
            gfxDPadDot.drawImage(g, 0, (cx - (dw / 2)) + dx, (cy - (dh / 2)) + dy);
            g.setBlendColor(-1);
        }
    }

    public void drawDialog(fgolGraphics g) {
        if (currentDialog != null) {
            if (this.fp_pausefade < 16384) {
                this.fp_pausefade += GameApp.fp_deltatime;
            } else {
                if (this.pauseFadeOut) {
                    currentDialog = null;
                    this.pauseFadeOut = false;
                }
                if (this.pauseFadeIn) {
                    this.pauseFadeIn = false;
                }
            }
            int t = (int) ((((long) this.fp_pausefade) << 16) / 16384);
            if (t < 0) {
                t = 0;
            } else if (t > 65536) {
                t = 65536;
            }
            if (this.pauseFadeIn) {
                int alpha = (t * 255) >> 16;
                fpGameFade = t >> 1;
                g.setBlendColor((alpha << 24) | 16777215);
            }
            if (this.pauseFadeOut) {
                int alpha2 = ((65536 - t) * 255) >> 16;
                fpGameFade = (65536 - t) >> 1;
                g.setBlendColor((alpha2 << 24) | 16777215);
            }
            if (currentDialog != null) {
                if (currentDialog == this.screenConfirm) {
                    FrontEnd.drawAssembledImgBox(g, currentDialog.clipRect, "End Game");
                } else if (currentDialog == menuPause) {
                    g.setColor(1593835520);
                    g.fillRect(0, 0, displayWidth, displayHeight);
                }
                currentDialog.paint(g);
            }
            g.setBlendColor(-1);
        }
    }

    public void drawMultiplier(fgolGraphics g) {
        int idx;
        switch (game.scoreMultiplier) {
            case 1:
                idx = -1;
                break;
            case 2:
                idx = 0;
                break;
            case 3:
            case 5:
            case 6:
            case 7:
            default:
                idx = -1;
                break;
            case 4:
                idx = 1;
                break;
            case 8:
                idx = 2;
                break;
        }
        if (idx >= 0 && fpMultiplierFade < 65536) {
            fpMultiplierFade += (int) ((((long) GameApp.fp_deltatime) * 196608) >> 16);
            fpMultiplierFade = 65536 >= fpMultiplierFade ? fpMultiplierFade : 65536;
        } else if (idx == -1 && fpMultiplierFade > 0) {
            fpMultiplierFade -= (int) ((((long) GameApp.fp_deltatime) * 196608) >> 16);
            if (fpMultiplierFade <= 0) {
                fpMultiplierFade = 0;
            } else {
                idx = lastMultiplierDrawn;
            }
        }
        if (idx != -1) {
            int col = (((fpMultiplierFade * 255) >> 16) << 24) | 16736352;
            g.setBlendColor(col);
            textMultiplier[idx].paint(g);
            lastMultiplierDrawn = idx;
            g.setBlendColor(-1);
        }
    }

    public void setHealthBarPerc(int n) {
        iconHealth.setValue(n);
        refreshHealthBarScale();
    }

    public void setHealthBarSizePerc(int n) {
        iconHealth.max_value = n + 1;
    }

    public void setHealthBarScalePerc(int n) {
        iconHealth.setScaleX(n * 655);
    }

    public void snapHealthBarToCurrentValue() {
        refreshHealthBarScale();
        iconHealth.resetToCurrent();
    }

    public static void flashHealthBar() {
        iconHealth.flash();
    }

    public void refreshHealthBarScale() {
        iconHealth.setScaleX(GameApp.shipStats.fpHealthBarScale);
    }

    public void setScoreText(int n) {
        if (last_score != n) {
            last_score = n;
            textScore.setText(GameApp.formatNumber(n, 5, '0'));
        }
    }

    public void setCrystalsText(int n) {
        if (last_crystals != n) {
            last_crystals = n;
            textCrystalScore.setText(GameApp.formatNumber(n, 5, '0'));
            cellCrystalScore.layout();
        }
    }

    /* JADX WARN: Code duplicated, block: B:8:0x0019  */
    public void drawWidescreenBorders(fgolGraphics g) {
        int fpDesiredBlend;
        if (game.gameState == 1 || game.gameState == 3) {
            fpDesiredBlend = 65536;
        } else {
            GameLogic gameLogic = game;
            if (GameLogic.player.inForcedTurn) {
                fpDesiredBlend = 65536;
            } else {
                fpDesiredBlend = 0;
            }
        }
        fpWidescreenBorderBlend = GameLogic.moveValueWithDamping(fpWidescreenBorderBlend, fpDesiredBlend, (int) ((((long) 262144) * ((long) GameApp.fp_deltatime)) >> 16), 16384, 8192);
        if (fpWidescreenBorderBlend > 0) {
            g.setColor(-16777216);
            int borderHeight = displayHeight >> 4;
            if (fpWidescreenBorderBlend < 65536) {
                borderHeight = (int) ((((long) borderHeight) * ((long) fpWidescreenBorderBlend)) >> 16);
            }
            g.fillRect(0, 0, displayWidth, borderHeight);
            g.fillRect(0, displayHeight - borderHeight, displayWidth, borderHeight);
        }
    }

    public void refreshLifeCounter() {
        for (int i = 0; i < 5; i++) {
            setCell(1, i + 1, iconLives[i], -1, 3);
            if (i < 6 - game.numLives) {
                iconLives[i].image = -1;
            } else {
                iconLives[i].image = 0;
            }
        }
    }

    public void addWorldText(int points, String pointsText) {
        GameLogic gameLogic = game;
        addWorldTextAtWorldPos(points, pointsText, GameLogic.player.fpPos);
    }

    public void addWorldTextAtWorldPos(int points, String pointsText, int[] pos) {
        int scale;
        int t = 131072;
        if (points != 0) {
            if (points >= 5000) {
                scale = 131072;
            } else if (points < 1000) {
                int factor = (int) ((((long) (points << 16)) << 16) / 65536000);
                scale = factor + 65536;
            } else {
                int factor2 = (int) ((((long) ((points - 1000) << 16)) << 16) / 262144000);
                scale = 131072 + (factor2 / 2);
            }
            TiledLevel.worldToScreenPos(tempPos, pos);
            if ((65536 * points) / 2000 < 0) {
                t = 0;
            } else if ((65536 * points) / 2000 <= 131072) {
                t = (65536 * points) / 2000;
            }
            BitmapFont bitmapFont = fontGame;
            int iLerpColour = t < 65536 ? GfxUtils.lerpColour(t, -44989, -9830547) : GfxUtils.lerpColour(t - 65536, -9830547, -15073284);
            int i = tempPos[0];
            TiledLevel tiledLevel2 = tiledLevel;
            int i2 = i - TiledLevel.m_x;
            int i3 = tempPos[1] + worldTextOffset;
            TiledLevel tiledLevel3 = tiledLevel;
            WorldText wt = WorldText.create(bitmapFont, pointsText, iLerpColour, i2, i3 - TiledLevel.m_y, false, false, -1, scale);
            vecWorldText.addElement(wt);
            worldTextOffset += wt.textScore.clipRect.h;
        }
    }

    public void addWorldTextMessage(String message, int col) {
        BitmapFont bitmapFont = fontGame;
        int i = displayWidth / 2;
        TiledLevel tiledLevel2 = tiledLevel;
        int i2 = i - TiledLevel.m_x;
        int i3 = (displayHeight / 2) + worldTextOffset;
        TiledLevel tiledLevel3 = tiledLevel;
        WorldText wt = WorldText.create(bitmapFont, message, col, i2, i3 - TiledLevel.m_y, false, false, -1);
        vecWorldText.addElement(wt);
        worldTextOffset += wt.textScore.clipRect.h;
    }

    public void addWorldTextMessageFixed(String message, int col, boolean flashing) {
        WorldText wt = WorldText.create(fontGame, message, col, displayWidth / 2, (displayHeight / 4) + ((numFixedWorldText % 3) * getScaledY(24)), true, flashing, -1);
        vecWorldText.addElement(wt);
        numFixedWorldText++;
    }

    public void addMissionMessage(String message, int col, boolean flashing) {
        WorldText wt = WorldText.create(FrontEnd.font, message, col, displayWidth / 2, ((displayHeight * 7) / 8) + ((this.numMissionText % 2) * getScaledY(16)), true, flashing, -1);
        vecWorldText.addElement(wt);
        this.numMissionText++;
    }

    public void addAchTextMessage(String message, int ach, int col) {
    }

    public void addWorldTextMessageAtWorldPos(String message, int col, int[] pos) {
        TiledLevel.worldToScreenPos(tempPos, pos);
        int[] iArr = tempPos;
        int i = iArr[0];
        TiledLevel tiledLevel2 = tiledLevel;
        iArr[0] = i - TiledLevel.m_x;
        int[] iArr2 = tempPos;
        int i2 = iArr2[1];
        TiledLevel tiledLevel3 = tiledLevel;
        iArr2[1] = i2 - TiledLevel.m_y;
        WorldText wt = WorldText.create(fontGame, message, col, tempPos[0], tempPos[1], false, false, -1);
        vecWorldText.addElement(wt);
    }

    public void processWorldText() {
        int i = 0;
        while (i < vecWorldText.size()) {
            WorldText wt = (WorldText) vecWorldText.elementAt(i);
            wt.process();
            if (wt.time > wt.cFadeEnd) {
                vecWorldText.removeElementAt(i);
                wt.free();
                i--;
            }
            i++;
        }
        int i2 = 0;
        while (i2 < vecAchText.size()) {
            WorldText wt2 = (WorldText) vecAchText.elementAt(i2);
            wt2.process();
            if (wt2.time > wt2.cFadeEnd) {
                numAchTexts--;
                vecAchText.removeElementAt(i2);
                wt2.free();
                i2--;
            }
            i2++;
        }
        worldTextOffset = 0;
    }

    public void drawWorldText(fgolGraphics g) {
        for (int i = 0; i < vecWorldText.size(); i++) {
            WorldText wt = (WorldText) vecWorldText.elementAt(i);
            wt.paint(g);
        }
        for (int i2 = 0; i2 < vecAchText.size(); i2++) {
            WorldText wt2 = (WorldText) vecAchText.elementAt(i2);
            wt2.paint(g);
        }
    }

    public void resetWorldText() {
        vecWorldText.clear();
        vecAchText.clear();
        WorldText.initPools();
        worldTextOffset = 0;
        numFixedWorldText = 0;
        numAchTexts = 0;
        numAbductText = 0;
        this.numMissionText = 0;
    }

    public void drawDebugStuff(fgolGraphics g) {
    }

    public void drawDebugPrimitives(fgolGraphics g) {
    }

    public static void drawDebugPoint(int[] p0, int r, int color, boolean persist) {
    }

    public static void drawDebugPoint(int px, int py, int r, int color, boolean persist) {
    }

    public static void drawDebugCross(int[] p0, int r, int color, boolean persist) {
    }

    public static void drawDebugCross(int px, int py, int r, int color, boolean persist) {
    }

    public static void drawDebugLine(int[] p0, int[] p1, int color, boolean persist) {
    }

    public static void drawDebugLine(int sx, int sy, int ex, int ey, int color, boolean persist) {
    }

    public static void drawDebugArrow(int[] p0, int[] p1, int fpHeadLength, int color, boolean persist) {
    }

    public static void drawDebugArrow(int[] p0, int[] dir, int fpLength, int fpHeadLength, int color, boolean persist) {
    }

    public static void drawDebugCircle(int[] p0, int r, int divisions, int color, boolean persist) {
    }

    public static void drawDebugRect(int[] rect, int color, boolean persist) {
    }

    public static void drawDebugRect(int[] rmin, int[] rmax, int color, boolean persist) {
    }

    public static void drawDebugRectRotated(int[] rect, int rot, int color, boolean persist) {
    }

    public static void drawDebugRectRotated(int[] centre, int[] dimensions, int rot, int color, boolean persist) {
    }

    public static void drawDebugText(int[] pos, String text, boolean persist) {
    }

    public void renderScreenShot() {
    }
}
