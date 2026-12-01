package com.fgol.game;

import com.fgol.lib.gfx.BaseScreen;
import com.fgol.lib.gfx.ImageSequence;
import com.fgol.lib.gfx.ImageSet;
import com.fgol.lib.gui.control.ControlHandler;
import com.fgol.lib.gui.control.GuiControl;
import com.fgol.lib.gui.image.IconImage;
import com.fgol.lib.gui.image.TextImage;
import com.fgol.lib.gui.image.TextLayoutImage;
import com.fgol.lib.gui.layout.CellLayout;
import com.fgol.lib.gui.layout.ScreenLayout;
import com.fgol.platform.graphics.fgolGraphics;
import com.fgol.platform.system.Host;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
class ExtraLifeScreen extends CellLayout implements ControlHandler {
    public static final int cMaxSaveMes = 3;
    static final int cfpMessageFlashDuration = 32768;
    private static String message;
    public boolean autoDetectOnOpen;
    public GuiControl ctrlSaveMe;
    ConfirmScreen dialogNotEnoughCrystals;
    int fpTimer;
    ImageSequence gfxLives;
    ImageSequence gfxNo;
    ImageSequence gfxYes;
    public IconImage imgLives;
    ImageSet isGame;
    boolean messageOn;
    public int numSaveMes;
    public TextImage textMessage;
    public TextImage textTitle;
    private static String title = "Save Me!";
    public static int[] saveMeCosts = {3000, 6000, 9000};

    public ExtraLifeScreen() {
        super(2);
        this.ctrlSaveMe = new GuiControl(true);
        this.isGame = null;
        this.fpTimer = 0;
        this.messageOn = true;
        this.autoDetectOnOpen = false;
        this.numSaveMes = 0;
        this.controlHandler = this;
        setRow(0, 1, 2);
        setRow(1, 1, 1);
        this.isGame = GameScreen.isGame;
        this.gfxLives = this.isGame.getImageSequence("powerup");
        this.gfxYes = this.isGame.getImageSequence("yes");
        this.gfxNo = this.isGame.getImageSequence("no");
        this.dialogNotEnoughCrystals = new ConfirmScreen("ALERT", "Not enough crystals!\nGet more crystals?", this.gfxYes, this.gfxNo);
        this.dialogNotEnoughCrystals.controlHandler = this;
        int priceOfLife = saveMeCosts[this.numSaveMes];
        message = "Extra Life: " + priceOfLife + " crystals";
        this.textMessage = new TextImage(FrontEnd.fontSmall, message);
        this.imgLives = new IconImage(this.gfxLives, 3);
        this.textTitle = new TextImage(GameScreen.fontGame, title);
        this.ctrlSaveMe.controlImage = new TextLayoutImage(3, GameScreen.fontGame, "SAVE ME!", 65536);
        layout();
    }

    @Override // com.fgol.lib.gui.layout.CellLayout, com.fgol.lib.gui.layout.ScreenLayout
    public void open() {
        this.fpTimer = 0;
        int i = GameScreen.game.numLives;
        if (this.autoDetectOnOpen) {
            this.autoDetectOnOpen = false;
            int priceOfLife = saveMeCosts[this.numSaveMes];
            if (FrontEnd.totalCrystals >= priceOfLife) {
                GameScreen.popExtraLifeDialog();
                FrontEnd.totalCrystals -= priceOfLife;
                GameScreen.game.numLives = 1;
                GameScreen.fpFullScreenFade = 0;
                GameScreen.fpGameFade = 0;
                GameLogic.player.comeBackToLife();
                GameScreen.game.nextGameState(2);
                this.numSaveMes++;
            } else {
                FrontEnd.instance.pushDialog(this.dialogNotEnoughCrystals);
            }
        }
        layout();
    }

    public void resetSaves() {
        this.numSaveMes = 0;
    }

    @Override // com.fgol.lib.gui.layout.CellLayout, com.fgol.lib.gui.layout.ScreenLayout, com.fgol.lib.gui.control.GuiContainer
    public void layout() {
        int priceOfLife = saveMeCosts[this.numSaveMes < saveMeCosts.length + (-1) ? this.numSaveMes : saveMeCosts.length - 1];
        message = "Extra Life: " + priceOfLife + " crystals";
        this.textMessage.text = message;
        setCell(0, 0, this.ctrlSaveMe.controlImage, 1, 3);
        setCell(1, 0, this.textMessage, 1, 1);
        this.clipRect.w = (short) (BaseScreen.displayWidth / 2);
        this.clipRect.h = (short) (BaseScreen.displayHeight / 4);
        this.clipRect.x0 = (short) ((BaseScreen.displayWidth - this.clipRect.w) / 2);
        this.clipRect.y0 = (short) ((BaseScreen.displayHeight - this.clipRect.h) - 32);
        super.layout();
    }

    @Override // com.fgol.lib.gui.layout.CellLayout, com.fgol.lib.gui.layout.ScreenLayout, com.fgol.lib.gui.control.GuiContainer
    public void process() {
        if (BaseScreen.keysReleased(256)) {
            int rw = this.clipRect.w / 2;
            int rh = this.clipRect.h / 2;
            int dx = (this.clipRect.x0 + rw) - BaseScreen.pointerX[0];
            int dy = (this.clipRect.y0 + rh) - BaseScreen.pointerY[0];
            if (dx < 0) {
                dx = -dx;
            }
            if (dx < rw + 10) {
                if (dy < 0) {
                    dy = -dy;
                }
                if (dy < rh + 10) {
                    controlExecuted(this, this.ctrlSaveMe);
                }
            }
        }
    }

    @Override // com.fgol.lib.gui.control.ControlHandler
    public void controlExecuted(ScreenLayout container, GuiControl control) {
        GameScreen gameScreen = GameApp.gameScreen;
        GameLogic gameLogic = GameScreen.game;
        if (control == this.ctrlSaveMe) {
            FrontEnd.clearTasks();
            int priceOfLife = saveMeCosts[this.numSaveMes];
            if (FrontEnd.totalCrystals >= priceOfLife) {
                GameScreen.popExtraLifeDialog();
                FrontEnd.totalCrystals -= priceOfLife;
                GameScreen.game.numLives = 1;
                GameScreen.fpFullScreenFade = 0;
                GameScreen.fpGameFade = 0;
                GameLogic.player.comeBackToLife();
                GameScreen.game.nextGameState(2);
                this.numSaveMes++;
                Host.flurryLog("ExtraLifeScreen", "BuyLife", "Yes");
            } else {
                FrontEnd.instance.pushDialog(this.dialogNotEnoughCrystals);
            }
        }
        if (control == this.dialogNotEnoughCrystals.ctrlYes) {
            Host.flurryLog("ExtraLifeScreen", "NotEnoughCrystals", "Yes");
            FrontEnd.instance.popDialog();
            FrontEnd.instance.pushScreen(FrontEnd.screenIAP, true);
            this.autoDetectOnOpen = true;
            return;
        }
        if (control == this.dialogNotEnoughCrystals.ctrlNo) {
            Host.flurryLog("ExtraLifeScreen", "NotEnoughCrystals", "No");
            FrontEnd.instance.popDialog();
            GameScreen.popExtraLifeDialog();
        }
    }

    @Override // com.fgol.lib.gui.layout.CellLayout, com.fgol.lib.gui.layout.ScreenLayout, com.fgol.lib.gui.control.GuiContainer
    public void paint(fgolGraphics g) {
        FrontEnd.drawAssembledImgBox(g, this.clipRect, "");
        super.paint(g);
    }
}
