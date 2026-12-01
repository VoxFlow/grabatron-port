package com.fgol.game;

import com.fgol.lib.gfx.BaseScreen;
import com.fgol.lib.gfx.ClipRect;
import com.fgol.lib.gfx.GfxUtils;
import com.fgol.lib.gfx.ImageSequence;
import com.fgol.lib.gfx.ImageSet;
import com.fgol.lib.gui.control.ControlHandler;
import com.fgol.lib.gui.control.GuiControl;
import com.fgol.lib.gui.control.ScrollBar;
import com.fgol.lib.gui.image.IconImage;
import com.fgol.lib.gui.image.TextImage;
import com.fgol.lib.gui.layout.CellLayout;
import com.fgol.lib.gui.layout.ScreenLayout;
import com.fgol.lib.gui.layout.TextLayout;
import com.fgol.platform.graphics.fgolGraphics;
import com.fgol.platform.system.Host;
import com.fgol.platform.system.SoundBank;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.lang.reflect.Array;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
class ScreenUpgrades extends CellLayout implements ControlHandler {
    public static final int cGUIBlocksPerEneryUnit = 25;
    public static final int cfpCongratsTimeLimit = 196608;
    public static final int cfpDefaultDustDuration = 16384;
    private static final int cfpJazzDuration = 163840;
    public static DoubleMenuImage dmi_buy = null;
    public static ImageSequence gfxBuyCrystals = null;
    public static ImageSequence gfxCrystals = null;
    public static ImageSequence gfxEnergyCell = null;
    public static ImageSequence gfxItemBuy = null;
    public static ImageSequence gfxItemUpgrade = null;
    public static ImageSequence gfxMainMenu = null;
    public static ImageSequence gfxReplay = null;
    public static ImageSequence gfxShipBuy = null;
    public static ImageSequence gfxUpgradeCell = null;
    public static ImageSet isUpgrades = null;
    public static SparklyMenuImage sparkly_buy = null;
    public static final String strAmmoName = "Ammo Pack - Consumable";
    private int[] bigShipLow1;
    private int[] bigShipLow2;
    private int[] bigShipLow3;
    private int[] bigShipMid;
    SparklyMenuImage buyShipIcon;
    CellLayout cellItems;
    GuiControl ctrlBuy;
    GuiControl ctrlMainMenu;
    GuiControl ctrlReplay;
    GuiControl[] ctrlShips;
    MenuImage[] ctrlShipsImg;
    GuiControl[][] ctrlUpgrade;
    OkScreen dialogCongrats;
    OkScreen dialogMaxedOut;
    ConfirmScreen dialogNotEnoughCrystals;
    private int fpCongratsTimer;
    private int fpDustTimer;
    private int fpJazzTimer;
    int fpLastSpeed;
    IconImage iconCrystalCount;
    MovingIconImage iconShip;
    public boolean isShipUnlockJazzHappening;
    int lastPressedY;
    private boolean queueCongratsDialog;
    boolean screenPressed;
    ScrollBar scrollBar;
    int scrollY;
    TextLayout textCrystalCount;
    TextLayout[][] textItemDesc;
    TextLayout[][] textNumCrystals;
    TextLayout textTitle;
    int totalItems;
    boolean wentDownOnScrollingArea;
    public static int eUpgradeSpeed = 0;
    public static int eUpgradeShield = 1;
    public static int eUpgradeMagnet = 2;
    public static int ePowerupCrystalRate = 0;
    public static int ePowerupExtraLives = 1;
    public static int eSectionDesc = 0;
    public static int eSectionWeapons = 1;
    public static int eSectionUpgrades = 2;
    public static int eSectionPowerups = 3;
    public static int ship = 0;
    public static boolean[] shipUnlocked = {true, false, false, false, false};
    public static boolean[] weaponUnlocked = {false, false, false, false, false};
    private static int[][] shipUpgrades = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, 5, 3);
    private static int shipAmmo = 0;
    private static final int[] cMaxShipAmmo = {3, 5, 10, 20, 999};
    private static int[] shipPowerups = new int[3];
    public static final int[] cMaxEnergy = {ShipStats.cShipData[0][2], ShipStats.cShipData[1][2], ShipStats.cShipData[2][2], ShipStats.cShipData[3][2], ShipStats.cShipData[4][2]};
    public static final int[][] cMinUpgrades = {new int[]{1, 1, 1}, new int[]{1, 2, 2}, new int[]{2, 3, 3}, new int[]{3, 3, 4}, new int[]{5, 5, 4}};
    public static final int[][] cMaxUpgrades = {new int[]{3, 3, 2}, new int[]{4, 3, 4}, new int[]{4, 6, 5}, new int[]{6, 4, 6}, new int[]{8, 8, 8}};
    public static final int[] cMaxPowerups = {8, 2};
    public static int[] cShipCosts = {0, 5000, 50000, 200000, 1000000};
    public static int[] cWeaponCosts = {4000, 4000, 4000, 4000, 4000};
    public static int cAmmoCost = 750;
    public static int[][][] cUpgradeCosts = {new int[][]{new int[]{250, 500}, new int[]{250, 500}, new int[]{250}}, new int[][]{new int[]{500, 1000, 1500}, new int[]{1000}, new int[]{1000, 1500}}, new int[][]{new int[]{2000, 2750}, new int[]{4000, 4750, 5500}, new int[]{4000, 4750}}, new int[][]{new int[]{5000, 6000, 7000}, new int[]{5000}, new int[]{6000, 7000}}, new int[][]{new int[]{8250, 9500, 10750}, new int[]{8250, 9500, 10750}, new int[]{7000, 8250, 9500, 10750}}};
    public static int[][] cPowerupCosts = {new int[]{500, 1000, 2000, 5000, 10000, 25000, 50000, 100000}, new int[]{2500, 5000}};
    private static int fpDustDuration = 16384;
    public static Effects effects = null;
    public static final String[] strShipIcons = {"ship-standard", "ship-yellow-upgrade", "ship-red-upgrade", "ship-pink-upgrade", "ship-black-upgrade"};
    public static final String[][] strItemIcons = {new String[]{"dummy", "symbol-energy"}, new String[]{"symbol-missiles"}, new String[]{"symbol-speed", "symbol-sheild", "symbol-magnet"}, new String[]{"symbol-crystals", "symbol-extralifes"}};
    public static final String[] strEnhancementNames = {"Speed", "Sheild", "Magnet"};
    public static final String[] strPowerupNames = {"MoreCrystals", "Lives"};
    public static final String[] strWeaponNames = {"Missile Launcher", "Missile Launcher", "Missile Launcher", "Missile Launcher", "Missile Launcher"};
    public static final String[] strTitles = {"SHIP DESCRIPTION", "WEAPONS", "SHIP ENHANCEMENTS", "POWERUPS"};
    public static final String[][] strItemDescs = {new String[]{"Name", "Energy"}, new String[]{"Weapon"}, new String[]{"Increase the speed of your ship", "Longer shield duration", "Enhance crystal attraction radius"}, new String[]{"More crystals awarded for kills", "Extra Lives - Consumable"}};
    public static final String[] strShipNames = {"Scout", "Mustax", "Hornet", "Talonator", "Xenoclaw"};
    public static final String[] strShipDescritions = {"Entry Level. Good for harassing native livestock and light combat situations.", "Faster and Tougher. Designed to repel light enemy fire.", "An agile all-round battle vessel with enhanced defensive capabilities.", "The attack workhorse. An invasion class ship designed for prolonged and intense battles.", "Prototype technology. Built with the single purpose of mankind's total annihilation."};
    private static int last_ship = -1;

    /* MERGED from vineflower: bytecode fingerprint matches (tools/merge_methods.py) */
   private static boolean showWeaponNotAmmo() {
      boolean var0;
      if (!weaponUnlocked[ship]) {
         var0 = true;
      } else {
         var0 = false;
      }

      return var0;
   }

    public static void validateUpgradeCosts() {
        boolean dataerror = false;
        for (int k = 0; k < 5; k++) {
            for (int j = 0; j < 2; j++) {
                if (cUpgradeCosts[k][j].length != cMaxUpgrades[k][j] - cMinUpgrades[k][j]) {
                    dataerror = true;
                }
            }
        }
        if (!dataerror) {
        }
    }

    public static int getUpgradeCost(int j) {
        int idx = getUpgradeCount(j) - cMinUpgrades[ship][j];
        return cUpgradeCosts[ship][j][idx];
    }

    public static int getPowerupCost(int j) {
        return cPowerupCosts[j][getPowerupCount(j)];
    }

    public static int getWeaponCost(int j) {
        return 0;
    }

    public static int getUpgradeCount(int stat) {
        if (shipUpgrades[ship][stat] < 0) {
            return 0;
        }
        return shipUpgrades[ship][stat] > cMaxUpgrades[ship][stat] ? cMaxUpgrades[ship][stat] : shipUpgrades[ship][stat];
    }

    public static void incUpgrade(int stat) {
        int[] iArr = shipUpgrades[ship];
        iArr[stat] = iArr[stat] + 1;
    }

    public static int getPowerupCount(int powerup) {
        if (shipPowerups[powerup] < 0) {
            return 0;
        }
        return shipPowerups[powerup] > cMaxPowerups[powerup] ? cMaxPowerups[powerup] : shipPowerups[powerup];
    }

    public static void usedPowerup(int powerup) {
        int[] iArr = shipPowerups;
        iArr[powerup] = iArr[powerup] - 1;
    }

    public static void incPowerup(int powerup) {
        int[] iArr = shipPowerups;
        iArr[powerup] = iArr[powerup] + 1;
    }

    public static int getAmmoCount() {
        return shipAmmo;
    }

    public static boolean incAmmo() {
        if (shipAmmo >= cMaxShipAmmo[ship]) {
            return false;
        }
        shipAmmo++;
        return true;
    }

    public static boolean useAmmo() {
        if (shipAmmo <= 0) {
            return false;
        }
        shipAmmo--;
        return true;
    }

    public ScreenUpgrades() {
        super(3);
        this.isShipUnlockJazzHappening = false;
        this.fpJazzTimer = 0;
        this.bigShipMid = new int[2];
        this.fpDustTimer = 0;
        this.bigShipLow1 = new int[2];
        this.bigShipLow2 = new int[2];
        this.bigShipLow3 = new int[2];
        this.queueCongratsDialog = false;
        this.fpCongratsTimer = 0;
        this.scrollY = 0;
        this.lastPressedY = 0;
        this.fpLastSpeed = 0;
        this.screenPressed = false;
        this.wentDownOnScrollingArea = false;
        this.ctrlBuy = new GuiControl(true);
        this.ctrlReplay = new GuiControl(true);
        this.ctrlMainMenu = new GuiControl(true);
        this.scrollBar = new ScrollBar(2);
        this.ctrlShips = new GuiControl[5];
        this.ctrlShipsImg = new MenuImage[5];
        this.totalItems = 0;
        this.controlHandler = this;
        validateUpgradeCosts();
        this.dialogNotEnoughCrystals = new ConfirmScreen("ALERT", "Not enough crystals!\nGet more crystals?", FrontEnd.gfxMenuYes, FrontEnd.gfxMenuNo);
        this.dialogNotEnoughCrystals.controlHandler = this;
        this.dialogMaxedOut = new OkScreen("Maxed out!", "You need a new ship!", FrontEnd.gfxMenuOk);
        this.dialogMaxedOut.controlHandler = this;
        this.dialogCongrats = new OkScreen("Congratulations!", "You have a new ship!", FrontEnd.gfxMenuOk);
        this.dialogCongrats.controlHandler = this;
        setRow(0, 4, 2);
        setRow(1, 5, 2);
        setRow(2, 1, 8);
        isUpgrades = new ImageSet("/upgrades.is", false);
        gfxBuyCrystals = isUpgrades.getImageSequence("buycrystals");
        gfxCrystals = isUpgrades.getImageSequence("crystal-icon");
        gfxItemUpgrade = isUpgrades.getImageSequence("upgradebutton");
        gfxItemBuy = isUpgrades.getImageSequence("buybutton");
        gfxShipBuy = isUpgrades.getImageSequence("buyshipbutton");
        gfxUpgradeCell = isUpgrades.getImageSequence("upgradecell");
        gfxEnergyCell = isUpgrades.getImageSequence("energycell");
        gfxMainMenu = isUpgrades.getImageSequence("menubutton");
        effects = Effects.instance;
        dmi_buy = new DoubleMenuImage(gfxBuyCrystals, 0, FrontEnd.gfxMenuIndependenceDayPackPointer, 0);
        sparkly_buy = new SparklyMenuImage(effects, gfxBuyCrystals, 0);
        if (IAPScreen.isIndependenceDayPackVisible) {
            dmi_buy.positionAnchor(96);
            dmi_buy.DoBounce(true);
            this.ctrlBuy.controlImage = dmi_buy;
        } else {
            sparkly_buy.DoBounce(true);
            this.ctrlBuy.controlImage = sparkly_buy;
        }
        this.ctrlReplay.controlImage = new IconImage(FrontEnd.gfxMenuNext, 0);
        this.ctrlMainMenu.controlImage = new IconImage(gfxMainMenu, 0);
        addControl(this.ctrlReplay);
        addControl(this.ctrlMainMenu);
        this.iconCrystalCount = new IconImage(gfxCrystals, 0);
        this.textTitle = new TextLayout();
        this.textTitle.iLayoutFlags = 3;
        this.textTitle.formatText(FrontEnd.font, "MOTHERSHIP\n");
        this.textTitle.formatText(FrontEnd.font, "UPGRADES", 57344);
        this.textCrystalCount = new TextLayout();
        this.textCrystalCount.iLayoutFlags = 2;
        this.textCrystalCount.formatText(FrontEnd.font, "" + FrontEnd.totalCrystals + "\n");
        this.textCrystalCount.formatText(FrontEnd.font, "CRYSTALS", 49152);
        setCell(0, 0, this.ctrlBuy, 8, 3);
        setCell(0, 1, this.textTitle, 11, 0);
        setCell(0, 2, this.iconCrystalCount, 3, 3);
        setCell(0, 3, this.textCrystalCount, 7, 0);
        for (int i = 0; i < this.ctrlShips.length; i++) {
            this.ctrlShips[i] = new GuiControl(true);
            this.ctrlShipsImg[i] = new MenuImage(isUpgrades.getImageSequence(strShipIcons[i]), 0);
            this.ctrlShips[i].controlImage = this.ctrlShipsImg[i];
            if (!shipUnlocked[i]) {
                this.ctrlShips[i].controlImage.overlay = new TextImage(FrontEnd.font, "" + cShipCosts[i], 32768);
            } else {
                this.ctrlShips[i].controlImage.overlay = null;
            }
            setCell(1, i, this.ctrlShips[i], 1, 3);
        }
        for (int i2 = 0; i2 < strItemIcons.length; i2++) {
            this.totalItems += strItemIcons[i2].length;
        }
        this.cellItems = new CellLayout(this.totalItems + strItemIcons.length);
        this.cellItems.controlHandler = this;
        this.ctrlUpgrade = new GuiControl[strItemIcons.length][];
        this.textNumCrystals = new TextLayout[strItemIcons.length][];
        this.textItemDesc = new TextLayout[strItemIcons.length][];
        ImageSequence bigShipIS = isUpgrades.getImageSequence(strShipIcons[ship]);
        this.iconShip = new MovingIconImage(bigShipIS, 1);
        if (!shipUnlocked[ship]) {
            setShipDormant();
        } else {
            setShipActive();
        }
        this.isShipUnlockJazzHappening = false;
        this.fpJazzTimer = 0;
        this.bigShipMid[0] = ((BaseScreen.displayWidth * 3) / 16) << 16;
        this.bigShipMid[1] = (BaseScreen.displayHeight / 2) << 16;
        this.bigShipLow1[0] = this.bigShipMid[0];
        this.bigShipLow1[1] = ((BaseScreen.displayHeight / 2) + ((bigShipIS.getClipRectHeight(1) * 3) / 4)) << 16;
        this.bigShipLow2[0] = (((BaseScreen.displayWidth * 3) / 16) + (bigShipIS.getClipRectWidth(1) / 4)) << 16;
        this.bigShipLow2[1] = this.bigShipLow1[1];
        this.bigShipLow3[0] = (((BaseScreen.displayWidth * 3) / 16) - (bigShipIS.getClipRectWidth(1) / 4)) << 16;
        this.bigShipLow3[1] = this.bigShipLow1[1];
        int row = 0;
        for (int i3 = 0; i3 < strItemIcons.length; i3++) {
            this.cellItems.setRow(row, 1, -1);
            this.cellItems.setCell(row, 0, new TextImage(FrontEnd.font, strTitles[i3], 49152, -11299610), 1, 0);
            row++;
            this.ctrlUpgrade[i3] = new GuiControl[strItemIcons[i3].length];
            this.textNumCrystals[i3] = new TextLayout[strItemIcons[i3].length];
            this.textItemDesc[i3] = new TextLayout[strItemIcons[i3].length];
            if (i3 == eSectionDesc) {
                this.ctrlUpgrade[i3][0] = new GuiControl(true);
                this.textItemDesc[i3][0] = new TextLayout();
                this.textItemDesc[i3][0].iLayoutFlags = 2;
                this.textItemDesc[i3][0].formatText(FrontEnd.font, strShipNames[ship] + "\n");
                this.textItemDesc[i3][0].formatText(FrontEnd.fontSmall, strShipDescritions[ship]);
                this.cellItems.setRow(row, 2, 2);
                this.cellItems.setCell(row, 0, this.iconShip, 2, 3);
                this.cellItems.setCell(row, 1, this.textItemDesc[i3][0], 3, 0);
                int row2 = row + 1;
                this.textItemDesc[i3][1] = new TextLayout();
                this.textItemDesc[i3][1].iLayoutFlags = 2;
                for (int c = 0; c < cMaxEnergy[ship]; c += 25) {
                    this.textItemDesc[i3][1].addImage(gfxEnergyCell, 0);
                }
                this.textItemDesc[i3][1].formatText(FrontEnd.fontSmall, "\n" + strItemDescs[i3][1], 65536);
                this.textNumCrystals[i3][1] = new TextLayout();
                this.textNumCrystals[i3][1].iLayoutFlags = 3;
                if (!shipUnlocked[ship]) {
                    int cost = cShipCosts[ship];
                    int colour = FrontEnd.totalCrystals >= cost ? -1 : -65536;
                    this.textNumCrystals[i3][1].formatText(FrontEnd.font, "COST:\n" + cost, 65536, colour);
                }
                this.ctrlUpgrade[i3][1] = new GuiControl(true);
                this.buyShipIcon = new SparklyMenuImage(effects, gfxShipBuy, 0);
                this.buyShipIcon.DoBounce(true);
                this.ctrlUpgrade[i3][1].controlImage = this.buyShipIcon;
                this.ctrlUpgrade[i3][1].hidden = shipUnlocked[ship];
                this.cellItems.setRow(row2, 4, 1);
                this.cellItems.setCell(row2, 0, new IconImage(isUpgrades.getImageSequence(strItemIcons[i3][1]), 0), 1, 3);
                this.cellItems.setCell(row2, 1, this.textItemDesc[i3][1], 4, 0);
                this.cellItems.setCell(row2, 2, this.textNumCrystals[i3][1], 3, 0);
                this.cellItems.setCell(row2, 3, this.ctrlUpgrade[i3][1], 2, 3);
                row = row2 + 1;
            } else {
                for (int j = 0; j < strItemIcons[i3].length; j++) {
                    this.ctrlUpgrade[i3][j] = new GuiControl(true);
                    this.textItemDesc[i3][j] = new TextLayout();
                    this.textItemDesc[i3][j].iLayoutFlags = 2;
                    if (i3 == eSectionUpgrades) {
                        int c2 = 0;
                        while (c2 < cMaxUpgrades[ship][j]) {
                            this.textItemDesc[i3][j].addImage(gfxUpgradeCell, c2 < getUpgradeCount(j) ? 1 : 0);
                            c2++;
                        }
                        this.ctrlUpgrade[i3][j].controlImage = new IconImage(gfxItemUpgrade, 0);
                    } else if (i3 == eSectionPowerups) {
                        if (j == 0) {
                            int c3 = 0;
                            while (c3 < cMaxPowerups[j]) {
                                this.textItemDesc[i3][j].addImage(gfxUpgradeCell, c3 < getPowerupCount(j) ? 1 : 0);
                                c3++;
                            }
                        } else {
                            this.textItemDesc[i3][j].formatText(FrontEnd.font, getPowerupCount(j) + " / " + cMaxPowerups[j], 65536);
                        }
                        this.ctrlUpgrade[i3][j].controlImage = new IconImage(gfxItemBuy, 0);
                    } else if (i3 == eSectionWeapons) {
                        this.ctrlUpgrade[i3][j].controlImage = new IconImage(gfxItemBuy, 0);
                        this.ctrlUpgrade[i3][j].greyed = !shipUnlocked[ship] || (showWeaponNotAmmo() ? weaponUnlocked[ship] : shipAmmo >= cMaxShipAmmo[ship]); // REPAIR R9: jadx negated both arms (smali if-ge / if-eqz targets)
                    }
                    if (i3 == eSectionWeapons) {
                        if (showWeaponNotAmmo()) {
                            this.textItemDesc[i3][j].formatText(FrontEnd.font, strWeaponNames[ship], 65536);
                        } else {
                            this.textItemDesc[i3][j].formatText(FrontEnd.font, "" + (getAmmoCount() < cMaxShipAmmo[ship] ? getAmmoCount() : cMaxShipAmmo[ship]) + " / " + cMaxShipAmmo[ship], 65536);
                            this.textItemDesc[i3][j].formatText(FrontEnd.fontSmall, "\nAmmo Pack - Consumable", 65536);
                        }
                    } else {
                        this.textItemDesc[i3][j].formatText(FrontEnd.fontSmall, "\n" + strItemDescs[i3][j], 65536);
                    }
                    this.textNumCrystals[i3][j] = new TextLayout();
                    this.textNumCrystals[i3][j].iLayoutFlags = 3;
                    this.textNumCrystals[i3][j].formatText(FrontEnd.font, "0\n", 40960);
                    this.textNumCrystals[i3][j].formatText(FrontEnd.font, "CRYSTALS", 32768);
                    this.cellItems.setRow(row, 4, 1);
                    this.cellItems.setCell(row, 0, new IconImage(isUpgrades.getImageSequence(strItemIcons[i3][j]), 0), 1, 3);
                    this.cellItems.setCell(row, 1, this.textItemDesc[i3][j], 3, 0);
                    this.cellItems.setCell(row, 2, this.textNumCrystals[i3][j], 1, 0);
                    this.cellItems.setCell(row, 3, this.ctrlUpgrade[i3][j], 1, 3);
                    row++;
                }
            }
        }
        this.cellItems.clipRect.w = (short) BaseScreen.displayWidth;
        int itemRowHeight = (isUpgrades.getImageSequence(strItemIcons[1][0]).getRectHeight(0) * 5) / 4;
        this.cellItems.clipRect.h = (short) (((this.totalItems + 2) * itemRowHeight) + (((FrontEnd.font.getFontHeight() * strItemIcons.length) * 3) / 4));
        this.cellItems.layout();
    }

    @Override // com.fgol.lib.gui.layout.CellLayout, com.fgol.lib.gui.layout.ScreenLayout, com.fgol.lib.gui.control.GuiContainer
    public void layout() {
        this.textCrystalCount.clearText();
        this.textCrystalCount.formatText(FrontEnd.font, "" + FrontEnd.totalCrystals + "\n");
        this.textCrystalCount.formatText(FrontEnd.font, "CRYSTALS", 49152);
        this.ctrlReplay.clipRect.x0 = (short) (this.clipRect.w - this.ctrlReplay.clipRect.w);
        this.ctrlReplay.clipRect.y0 = (short) (BaseScreen.displayHeight - this.ctrlReplay.clipRect.h);
        this.ctrlMainMenu.clipRect.x0 = (short) 0;
        this.ctrlMainMenu.clipRect.y0 = (short) (BaseScreen.displayHeight - this.ctrlMainMenu.clipRect.h);
        this.ctrlMainMenu.hidden = !FrontEnd.gameStarted;
        for (int i = 0; i < this.ctrlShips.length; i++) {
            this.ctrlShipsImg[i].colour = (shipUnlocked[i] || FrontEnd.totalCrystals >= cShipCosts[i]) ? -1 : Integer.MAX_VALUE;
            if (!shipUnlocked[i]) {
                this.ctrlShips[i].controlImage.overlay = new TextImage(FrontEnd.font, "" + cShipCosts[i], 32768, FrontEnd.totalCrystals >= cShipCosts[i] ? -1 : -65536);
            } else {
                this.ctrlShips[i].controlImage.overlay = null;
            }
        }
        int i2 = 0;
        while (i2 < strItemIcons.length) {
            if (i2 == eSectionDesc) {
                this.iconShip.imgSeq = isUpgrades.getImageSequence(strShipIcons[ship]);
                this.textItemDesc[i2][0].clearText();
                this.textItemDesc[i2][0].formatText(FrontEnd.font, strShipNames[ship] + "\n");
                this.textItemDesc[i2][0].formatText(FrontEnd.fontSmall, strShipDescritions[ship]);
                this.textItemDesc[i2][0].layout();
                this.textItemDesc[i2][1].clearText();
                for (int c = 0; c < cMaxEnergy[ship]; c += 25) {
                    this.textItemDesc[i2][1].addImage(gfxEnergyCell, 0);
                }
                this.textItemDesc[i2][1].formatText(FrontEnd.fontSmall, "\n" + strItemDescs[i2][1], 65536);
                this.textItemDesc[i2][1].layout();
                this.textNumCrystals[i2][1].clearText();
                if (!shipUnlocked[ship]) {
                    int cost = cShipCosts[ship];
                    this.textNumCrystals[i2][1].formatText(FrontEnd.font, "COST:\n" + cost, 65536, FrontEnd.totalCrystals >= cost ? -1 : -65536);
                }
                this.textNumCrystals[i2][1].layout();
                this.ctrlUpgrade[i2][1].hidden = shipUnlocked[ship] && !this.buyShipIcon.queueSparks;
            } else {
                for (int j = 0; j < strItemIcons[i2].length; j++) {
                    this.textItemDesc[i2][j].clearText();
                    if (i2 == eSectionUpgrades) {
                        int c2 = 0;
                        while (c2 < cMaxUpgrades[ship][j]) {
                            this.textItemDesc[i2][j].addImage(gfxUpgradeCell, c2 < getUpgradeCount(j) ? 1 : 0);
                            c2++;
                        }
                    } else if (i2 == eSectionPowerups) {
                        if (j == 0) {
                            int c3 = 0;
                            while (c3 < cMaxPowerups[j]) {
                                this.textItemDesc[i2][j].addImage(gfxUpgradeCell, c3 < getPowerupCount(j) ? 1 : 0);
                                c3++;
                            }
                        } else if (i2 == eSectionPowerups && cMaxPowerups[j] == 0) {
                            this.textItemDesc[i2][j].formatText(FrontEnd.font, "N/A");
                        } else {
                            this.textItemDesc[i2][j].formatText(FrontEnd.font, getPowerupCount(j) + " / " + cMaxPowerups[j], 65536);
                        }
                    }
                    if (i2 == eSectionWeapons) {
                        if (showWeaponNotAmmo()) {
                            this.textItemDesc[i2][j].formatText(FrontEnd.font, strWeaponNames[ship], 65536);
                        } else {
                            this.textItemDesc[i2][j].formatText(FrontEnd.font, "" + (getAmmoCount() < cMaxShipAmmo[ship] ? getAmmoCount() : cMaxShipAmmo[ship]) + " / " + cMaxShipAmmo[ship], 65536);
                            this.textItemDesc[i2][j].formatText(FrontEnd.fontSmall, "\nAmmo Pack - Consumable", 65536);
                        }
                        this.textItemDesc[i2][j].layout();
                        this.textNumCrystals[i2][j].clearText();
                        if (showWeaponNotAmmo()) {
                            if (com.fgol.platform.system.Host.store == null) {
                                this.textNumCrystals[i2][j].formatText(FrontEnd.font, "$0.99\n", 49152, -16711936);
                                this.textNumCrystals[i2][j].formatText(FrontEnd.font, "Purchase", 32768, -16711936);
                            } else {
                                // PORT (COMPAT_DEBT D4a): crystal price from the store adapter, coloured like the ammo price
                                int wcolour = FrontEnd.totalCrystals >= cWeaponCosts[ship] ? -1 : -65536;
                                this.textNumCrystals[i2][j].formatText(FrontEnd.font, com.fgol.platform.system.Host.store.priceLabel("com.fgol.grabatron1.missileweapon"), 49152, wcolour);
                                this.textNumCrystals[i2][j].formatText(FrontEnd.font, "CRYSTALS", 32768, wcolour);
                            }
                        } else {
                            int cost2 = cAmmoCost;
                            int colour = FrontEnd.totalCrystals >= cost2 ? -1 : -65536;
                            this.textNumCrystals[i2][j].formatText(FrontEnd.font, "" + cost2 + "\n", 49152, colour);
                            this.textNumCrystals[i2][j].formatText(FrontEnd.font, "CRYSTALS", 32768, colour);
                        }
                        this.ctrlUpgrade[i2][j].greyed = !shipUnlocked[ship] || (showWeaponNotAmmo() ? weaponUnlocked[ship] : shipAmmo >= cMaxShipAmmo[ship]); // REPAIR R9: jadx negated both arms (smali if-ge / if-eqz targets)
                        this.textNumCrystals[i2][j].layout();
                    } else {
                        this.textItemDesc[i2][j].formatText(FrontEnd.fontSmall, "\n" + strItemDescs[i2][j], 65536);
                        this.textItemDesc[i2][j].layout();
                        this.textNumCrystals[i2][j].clearText();
                        if ((i2 == eSectionUpgrades && getUpgradeCount(j) >= cMaxUpgrades[ship][j]) || (i2 == eSectionPowerups && getPowerupCount(j) >= cMaxPowerups[j])) {
                            this.textNumCrystals[i2][j].formatText(FrontEnd.font, "MAX");
                        } else if (i2 == eSectionUpgrades || i2 == eSectionPowerups) {
                            int cost3 = i2 == eSectionUpgrades ? getUpgradeCost(j) : getPowerupCost(j);
                            int colour2 = FrontEnd.totalCrystals >= cost3 ? -1 : -65536;
                            this.textNumCrystals[i2][j].formatText(FrontEnd.font, "" + cost3 + "\n", 49152, colour2);
                            this.textNumCrystals[i2][j].formatText(FrontEnd.font, "CRYSTALS", 32768, colour2);
                        }
                        this.textNumCrystals[i2][j].layout();
                        this.ctrlUpgrade[i2][j].greyed = !shipUnlocked[ship] || (i2 == eSectionPowerups && cMaxPowerups[j] == 0);
                    }
                }
            }
            i2++;
        }
        this.cellItems.layout();
        super.layout();
        this.scrollBar.clipRect.w = (short) 6;
        this.scrollBar.clipRect.h = (short) (this.cellClipRect[2][0].h - 6);
        this.scrollBar.clipRect.y0 = (short) (this.cellClipRect[2][0].y0 + 3);
        this.scrollBar.clipRect.x0 = (short) (this.clipRect.w - 6);
        this.scrollBar.iSize = this.cellClipRect[2][0].h;
        this.scrollBar.iTotal = this.cellItems.clipRect.h;
        this.scrollBar.colBackground = 2142220207;
        this.scrollBar.colBar = -1342177281;
    }

    @Override // com.fgol.lib.gui.layout.CellLayout, com.fgol.lib.gui.layout.ScreenLayout
    public void open() {
        effects.reset();
        if (FrontEnd.firstBootEver) {
            Host.flurryLog("UIFlow-ScreenUpgrades-FirstTime");
        } else {
            Host.flurryLog("UIFlow-ScreenUpgrades");
        }
        super.open();
        isUpgrades.reloadImages();
        effects.reload();
        if (!shipUnlocked[ship]) {
            ship = 0;
        }
        setShipActive();
        if (FrontEnd.instance.checkDateShipSaleWeekend()) {
            cShipCosts[1] = 2500;
            cShipCosts[2] = 25000;
            cShipCosts[3] = 100000;
            cShipCosts[4] = 500000;
        } else {
            cShipCosts[1] = 5000;
            cShipCosts[2] = 50000;
            cShipCosts[3] = 200000;
            cShipCosts[4] = 1000000;
        }
        last_ship = ship;
        this.scrollY = 0;
        this.cellItems.clipRect.x0 = (short) 0;
        this.cellItems.clipRect.y0 = (short) 0;
    }

    @Override // com.fgol.lib.gui.layout.CellLayout, com.fgol.lib.gui.layout.ScreenLayout
    public void close() {
        super.close();
        isUpgrades.unloadImages();
        if (!shipUnlocked[ship]) {
            ship = last_ship;
        }
        effects.unload();
    }

    @Override // com.fgol.lib.gui.layout.CellLayout, com.fgol.lib.gui.layout.ScreenLayout, com.fgol.lib.gui.control.GuiContainer
    public void process() {
        super.process();
        effects.process();
        this.scrollBar.setPosition(-this.scrollY);
        // PORT (INTENTIONAL_SHIPPED_BUG_CORRECTION, COMPAT_DEBT D9, owner report 2026-11-12): the original also pushed the
        // dialog while a second ship's unlock animation ran (bought within 3 s of the first); only the dialog is processed
        // then, so the animation never ended and controlExecuted ignored OK forever. Wait until no animation runs.
        if (this.queueCongratsDialog && !this.isShipUnlockJazzHappening) {
            this.fpCongratsTimer += GameApp.fp_deltatime;
            if (this.fpCongratsTimer > 196608) {
                this.fpCongratsTimer = 0;
                this.queueCongratsDialog = false;
                FrontEnd.instance.pushDialog(this.dialogCongrats);
                layout();
                SoundBank.sfxPlay(GameSoundManager.getRandomShipVox(), false, 100, 0);
            }
        }
        processShipUnlockJazz();
        for (int i = 0; i < this.ctrlShips.length; i++) {
            if (i == ship) {
                this.ctrlShipsImg[i].DoBounce(true);
            } else {
                this.ctrlShipsImg[i].DoBounce(false);
            }
        }
        this.cellItems.clipRect.translate(this.cellClipRect[2][0]);
        ClipRect clipRect = this.cellItems.clipRect;
        clipRect.y0 = (short) (clipRect.y0 + ((short) this.scrollY));
        this.cellItems.process();
        ClipRect clipRect2 = this.cellItems.clipRect;
        clipRect2.y0 = (short) (clipRect2.y0 - ((short) this.scrollY));
        this.cellItems.clipRect.untranslate(this.cellClipRect[2][0]);
        int i2 = BaseScreen.fp_sy;
        if (keysDown(256)) {
            if (this.cellClipRect[2][0].isOver(BaseScreen.pointerX[0], BaseScreen.pointerY[0])) {
                if (!this.screenPressed) {
                    this.screenPressed = true;
                    this.wentDownOnScrollingArea = true;
                    this.lastPressedY = BaseScreen.pointerY[0];
                    return;
                } else {
                    scroll(this.lastPressedY - BaseScreen.pointerY[0]);
                    this.fpLastSpeed = (this.fpLastSpeed + ((this.lastPressedY - BaseScreen.pointerY[0]) << 16)) / 2;
                    this.lastPressedY = BaseScreen.pointerY[0];
                    return;
                }
            }
            if (keysPressed(256)) {
                this.wentDownOnScrollingArea = false;
                return;
            }
            return;
        }
        this.screenPressed = false;
        this.fpLastSpeed = (int) ((((long) this.fpLastSpeed) * 58977) >> 16);
        if ((this.fpLastSpeed < 0 ? -this.fpLastSpeed : this.fpLastSpeed) < 65536) {
            this.fpLastSpeed = 0;
        } else {
            scroll(this.fpLastSpeed >> 16);
        }
    }

    public void scroll(int dy) {
        int maxScroll = this.cellClipRect[2][0].h - this.cellItems.clipRect.h;
        this.scrollY -= dy;
        if (this.scrollY >= maxScroll) {
            maxScroll = this.scrollY;
        }
        this.scrollY = maxScroll;
        this.scrollY = this.scrollY <= 0 ? this.scrollY : 0;
    }

    public boolean isTitleRow(int row) {
        return row == 0 || row == 3 || row == 5 || row == 9;
    }

    @Override // com.fgol.lib.gui.layout.CellLayout, com.fgol.lib.gui.layout.ScreenLayout, com.fgol.lib.gui.control.GuiContainer
    public void paint(fgolGraphics g) {
        int lineHeight = (BaseScreen.displayHeight / 320) + 1;
        g.setColor(1056964608);
        g.fillRect(0, this.cellClipRect[2][0].y0, BaseScreen.displayWidth, this.cellClipRect[2][0].h);
        for (int i = 0; i < 5; i++) {
            int col = -820238549;
            if (i == ship) {
                if (shipUnlocked[ship]) {
                    col = 2130771967;
                } else if (FrontEnd.totalCrystals >= cShipCosts[ship]) {
                    col = 2147483392;
                } else {
                    col = 2147418112;
                }
            }
            g.setColor(col);
            GfxUtils.fillRectClipped(g, this.cellClipRect[1][i].x0, this.cellClipRect[1][i].y0, this.cellClipRect[1][i].w, this.cellClipRect[1][i].h);
        }
        BaseScreen.pushVisibleRect(this.cellClipRect[2][0]);
        int y0 = this.cellClipRect[2][0].y0 + this.scrollY;
        for (int i2 = 0; i2 < this.cellItems.cellRows; i2++) {
            if (isTitleRow(i2)) {
                g.setColor(-14932181);
                GfxUtils.fillRectClipped(g, 0, this.cellItems.cellClipRect[i2][0].y0 + y0, this.clipRect.w, this.cellItems.cellClipRect[i2][0].h);
            }
            if (i2 != 2) {
                g.setColor(-16777216);
                GfxUtils.fillRectClipped(g, 0, (this.cellItems.cellClipRect[i2][0].y0 + y0) - (lineHeight / 2), this.clipRect.w, lineHeight);
            }
        }
        this.cellItems.clipRect.translate(this.cellClipRect[2][0]);
        ClipRect clipRect = this.cellItems.clipRect;
        clipRect.y0 = (short) (clipRect.y0 + ((short) this.scrollY));
        this.cellItems.paint(g);
        ClipRect clipRect2 = this.cellItems.clipRect;
        clipRect2.y0 = (short) (clipRect2.y0 - ((short) this.scrollY));
        this.cellItems.clipRect.untranslate(this.cellClipRect[2][0]);
        this.scrollBar.paint(g);
        BaseScreen.popVisibleRect();
        g.setColor(-820238549);
        g.fillRect(0, 0, BaseScreen.displayWidth, this.cellClipRect[1][0].y0);
        g.setColor(-16777216);
        g.fillRect(0, this.cellClipRect[1][0].y0 - (lineHeight / 2), this.clipRect.w, lineHeight);
        g.setColor(-820238549);
        g.fillRect(0, this.cellClipRect[2][0].y0 + this.cellClipRect[2][0].h, this.clipRect.w, BaseScreen.displayHeight - (this.cellClipRect[2][0].y0 + this.cellClipRect[2][0].h));
        g.setColor(-16777216);
        g.fillRect(0, (this.cellClipRect[2][0].y0 + this.cellClipRect[2][0].h) - (lineHeight / 2), this.clipRect.w, lineHeight);
        effects.paint(g, 2);
        super.paint(g);
    }

    @Override // com.fgol.lib.gui.control.ControlHandler
    public void controlExecuted(ScreenLayout container, GuiControl control) {
        if (!this.isShipUnlockJazzHappening) {
            SoundBank.sfxPlay(0, false, 100, 0);
            if (!this.wentDownOnScrollingArea) {
                if (control == this.ctrlBuy) {
                    FrontEnd.instance.pushScreen(FrontEnd.screenIAP, true);
                    return;
                }
                if (control == this.ctrlReplay) {
                    FrontEnd.instance.pushScreen(FrontEnd.screenMap, true);
                    FrontEnd.gameStarted = true;
                    return;
                }
                if (control == this.ctrlMainMenu) {
                    GameScreen gameScreen = GameApp.gameScreen;
                    GameScreen.isGameOverSeq = false;
                    FrontEnd.instance.open();
                }
                for (int i = 0; i < this.ctrlShips.length; i++) {
                    if (control == this.ctrlShips[i]) {
                        ship = i;
                        if (!shipUnlocked[ship]) {
                            this.scrollY = 0;
                            Host.flurryLog("UpgradeScreen", "ShipClicked-" + strShipNames[ship], "Locked");
                            setShipDormant();
                        } else {
                            Host.flurryLog("UpgradeScreen", "ShipClicked-" + strShipNames[ship], "Unlocked");
                            setShipActive();
                        }
                        layout();
                    }
                }
            }
            if (control == this.dialogNotEnoughCrystals.ctrlYes) {
                Host.flurryLog("UpgradeScreen", "NotEnoughCrystals", "Yes");
                FrontEnd.instance.popDialog();
                FrontEnd.instance.pushScreen(FrontEnd.screenIAP, true);
                return;
            }
            if (control == this.dialogNotEnoughCrystals.ctrlNo) {
                Host.flurryLog("UpgradeScreen", "NotEnoughCrystals", "No");
                FrontEnd.instance.popDialog();
                return;
            }
            if (control == this.dialogMaxedOut.ctrlOK) {
                Host.flurryLog("UpgradeScreen", "MaxedOut", "Ok");
                FrontEnd.instance.popDialog();
                return;
            }
            if (control == this.dialogCongrats.ctrlOK) {
                Host.flurryLog("UpgradeScreen", "NewShip", "Ok");
                FrontEnd.instance.popDialog();
                return;
            }
            if (this.cellClipRect[2][0].isOver(BaseScreen.pointerX[0], BaseScreen.pointerY[0])) {
                if (control == this.ctrlUpgrade[0][1]) {
                    if (!shipUnlocked[ship]) {
                        if (FrontEnd.totalCrystals >= cShipCosts[ship]) {
                            ((SparklyMenuImage) this.ctrlUpgrade[0][1].controlImage).onControlExecuted();
                            shipUnlocked[ship] = true;
                            FrontEnd.totalCrystals -= cShipCosts[ship];
                            onShipUnlockJazzStart();
                            Host.flurryLog("BoughtShip", "Ship", strShipNames[ship]);
                            String strSkipped = "";
                            boolean skipped = false;
                            for (int i2 = 0; i2 < ship; i2++) {
                                if (!shipUnlocked[i2]) {
                                    strSkipped = strSkipped + strShipNames[i2];
                                    skipped = true;
                                }
                            }
                            String str = strShipNames[ship] + "-SkippedList";
                            if (!skipped) {
                                strSkipped = "None";
                            }
                            Host.flurryLog("BoughtShip", str, strSkipped);
                            layout();
                            return;
                        }
                        FrontEnd.instance.pushDialog(this.dialogNotEnoughCrystals);
                        return;
                    }
                    return;
                }
                for (int i3 = 0; i3 < this.ctrlUpgrade.length; i3++) {
                    for (int j = 0; j < this.ctrlUpgrade[i3].length; j++) {
                        if (control == this.ctrlUpgrade[i3][j]) {
                            if (i3 == eSectionUpgrades) {
                                if (getUpgradeCount(j) < cMaxUpgrades[ship][j]) {
                                    if (FrontEnd.totalCrystals >= getUpgradeCost(j)) {
                                        FrontEnd.totalCrystals -= getUpgradeCost(j);
                                        incUpgrade(j);
                                        Host.flurryLog("BoughtEnhancement", strShipNames[ship], strEnhancementNames[j]);
                                    } else {
                                        FrontEnd.instance.pushDialog(this.dialogNotEnoughCrystals);
                                    }
                                } else if (cMaxUpgrades[ship][j] > 0 && ship < 4) {
                                    FrontEnd.instance.pushDialog(this.dialogMaxedOut);
                                }
                            } else if (i3 == eSectionPowerups) {
                                if (getPowerupCount(j) < cMaxPowerups[j]) {
                                    if (FrontEnd.totalCrystals >= getPowerupCost(j)) {
                                        FrontEnd.totalCrystals -= getPowerupCost(j);
                                        incPowerup(j);
                                        Host.flurryLog("BoughtPowerup", strShipNames[ship], strPowerupNames[j]);
                                    } else {
                                        FrontEnd.instance.pushDialog(this.dialogNotEnoughCrystals);
                                    }
                                } else if (cMaxPowerups[j] > 0 && ship < 4) {
                                    FrontEnd.instance.pushDialog(this.dialogMaxedOut);
                                }
                            } else if (i3 == eSectionWeapons) {
                                if (showWeaponNotAmmo()) {
                                    if (!weaponUnlocked[ship]) {
                                        FrontEnd.screenIAP.tryPurchaseItem(7);
                                    } else if (ship < 4) {
                                        FrontEnd.instance.pushDialog(this.dialogMaxedOut);
                                    }
                                } else if (getAmmoCount() < cMaxShipAmmo[ship]) {
                                    if (FrontEnd.totalCrystals >= cAmmoCost) {
                                        FrontEnd.totalCrystals -= cAmmoCost;
                                        incAmmo();
                                        Host.flurryLog("BoughtAmmo", strShipNames[ship], "AMMO");
                                    } else {
                                        FrontEnd.instance.pushDialog(this.dialogNotEnoughCrystals);
                                    }
                                } else if (cMaxShipAmmo[ship] > 0 && ship < 4) {
                                    FrontEnd.instance.pushDialog(this.dialogMaxedOut);
                                }
                            }
                            layout();
                        }
                    }
                }
            }
        }
    }

    public void grantSpecialWeapon(int weapon) {
        for (int k = 0; k < this.ctrlShips.length; k++) {
            weaponUnlocked[k] = true;
        }
        for (int i = 0; i < 10; i++) {
            incAmmo();
        }
        Host.flurryLog("BoughtWeapon", strShipNames[ship], strWeaponNames[weapon]);
        layout();
    }

    private void processShipUnlockJazz() {
        if (this.isShipUnlockJazzHappening) {
            this.fpJazzTimer += GameApp.fp_deltatime;
            if (this.fpJazzTimer >= 163840) {
                onShipUnlockJazzEnd();
                return;
            }
            int fpJazzProportionCompleted = (int) ((((long) this.fpJazzTimer) << 16) / 163840);
            int fpNewSpeed = 1966080 + ((int) ((((long) fpJazzProportionCompleted) * 4587520) >> 16));
            this.iconShip.setStripVelocity(fpNewSpeed);
            this.fpDustTimer += GameApp.fp_deltatime;
            if (this.fpDustTimer > fpDustDuration) {
                this.fpDustTimer = 0;
                effects.create(40, 1, this.bigShipLow1, 65536, 2, true);
                effects.create(40, 1, this.bigShipLow2, 65536, 2, true);
                effects.create(40, 1, this.bigShipLow3, 65536, 2, true);
                fpDustDuration = ((int) (Math.random() * ((double) 8192))) + 8192;
            }
        }
    }

    private void onShipUnlockJazzStart() {
        this.isShipUnlockJazzHappening = true;
        this.fpJazzTimer = 0;
        this.iconShip.resetStripTimer();
        this.iconShip.setStripVelocity(1966080);
        this.iconShip.setEffect(2);
        SoundBank.sfxPlay(126, false, 100, 0);
        effects.create(40, 1, this.bigShipLow1, 65536, 2, true);
        effects.create(40, 1, this.bigShipLow2, 65536, 2, true);
        effects.create(40, 1, this.bigShipLow3, 65536, 2, true);
    }

    private void onShipUnlockJazzEnd() {
        this.isShipUnlockJazzHappening = false;
        this.fpJazzTimer = 0;
        effects.create(36, 1, this.bigShipMid, 65536, 2, true);
        effects.create(37, 1, this.bigShipMid, 65536, 2, true);
        effects.create(38, 1, this.bigShipMid, 65536, 2, true);
        SoundBank.sfxPlay(66, false, 100, 0);
        this.iconShip.clearEffect(2);
        this.iconShip.clearEffect(1);
        this.iconShip.resetShip();
        this.iconShip.setEffect(0);
        this.iconShip.setStripVelocity(1966080);
        setShipActive();
        this.queueCongratsDialog = true;
    }

    private void setShipDormant() {
        this.iconShip.setEffect(1);
        this.iconShip.resetStripTimer();
        this.iconShip.clearEffect(0);
        this.iconShip.colour = 1627389951;
    }

    private void setShipActive() {
        this.iconShip.setEffect(0);
        this.iconShip.clearEffect(1);
        this.iconShip.resetStripTimer();
        this.iconShip.colour = -1;
    }

    public static void saveData(DataOutputStream dataStream) throws IOException {
        if (!shipUnlocked[ship]) {
            dataStream.writeInt(last_ship == -1 ? 0 : last_ship);
        } else {
            dataStream.writeInt(ship);
        }
        dataStream.writeInt(shipUnlocked.length);
        for (int i = 0; i < shipUnlocked.length; i++) {
            dataStream.writeBoolean(shipUnlocked[i]);
        }
        dataStream.writeInt(shipUpgrades.length);
        for (int i2 = 0; i2 < shipUpgrades.length; i2++) {
            dataStream.writeInt(shipUpgrades[i2].length);
            for (int j = 0; j < shipUpgrades[i2].length; j++) {
                dataStream.writeInt(shipUpgrades[i2][j]);
            }
        }
        dataStream.writeInt(shipPowerups.length);
        for (int i3 = 0; i3 < shipPowerups.length; i3++) {
            dataStream.writeInt(shipPowerups[i3]);
        }
        dataStream.writeInt(MapScreen.startPointLocked.length);
        for (int i4 = 0; i4 < MapScreen.startPointLocked.length; i4++) {
            dataStream.writeBoolean(MapScreen.startPointLocked[i4]);
        }
        dataStream.writeInt(MapScreen.startPointId);
    }

    public static void saveWeaponData(DataOutputStream dataStream) throws IOException {
        dataStream.writeInt(weaponUnlocked.length);
        for (int i = 0; i < weaponUnlocked.length; i++) {
            dataStream.writeBoolean(weaponUnlocked[i]);
        }
        dataStream.writeInt(shipAmmo);
    }

    public static void loadData(DataInputStream inputStream) throws IOException {
        ship = inputStream.readInt();
        int ships = inputStream.readInt();
        for (int i = 0; i < ships; i++) {
            shipUnlocked[i] = inputStream.readBoolean();
        }
        if (!shipUnlocked[ship]) {
            ship = 0;
        }
        int ships_upgrades = inputStream.readInt();
        for (int i2 = 0; i2 < ships_upgrades; i2++) {
            int upgrades = inputStream.readInt();
            for (int j = 0; j < upgrades; j++) {
                shipUpgrades[i2][j] = inputStream.readInt();
            }
        }
        int powerups = inputStream.readInt();
        for (int i3 = 0; i3 < powerups; i3++) {
            shipPowerups[i3] = inputStream.readInt();
        }
        int startpoints = inputStream.readInt();
        for (int i4 = 0; i4 < startpoints; i4++) {
            MapScreen.startPointLocked[i4] = inputStream.readBoolean();
        }
        MapScreen.startPointId = inputStream.readInt();
    }

    public static void loadWeaponData(DataInputStream inputStream) throws IOException {
        int numWeapons = inputStream.readInt();
        for (int i = 0; i < numWeapons; i++) {
            weaponUnlocked[i] = inputStream.readBoolean();
        }
        shipAmmo = inputStream.readInt();
    }

    public static void resetData() {
        ship = 0;
        int i = 0;
        while (i < shipUnlocked.length) {
            shipUnlocked[i] = i < 1;
            i++;
        }
        for (int i2 = 0; i2 < shipUpgrades.length; i2++) {
            for (int j = 0; j < shipUpgrades[i2].length; j++) {
                shipUpgrades[i2][j] = cMinUpgrades[i2][j];
            }
        }
        for (int i3 = 0; i3 < shipPowerups.length; i3++) {
            shipPowerups[i3] = 0;
        }
        int i4 = 0;
        while (i4 < MapScreen.startPointLocked.length) {
            MapScreen.startPointLocked[i4] = i4 >= 1;
            i4++;
        }
        MapScreen.startPointId = 0;
        for (int i5 = 0; i5 < weaponUnlocked.length; i5++) {
            weaponUnlocked[i5] = false;
        }
        shipAmmo = 0;
    }
}
