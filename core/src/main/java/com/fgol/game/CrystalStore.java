package com.fgol.game;

import com.fgol.lib.gui.image.TextImage;
import com.fgol.platform.graphics.fgolGraphics;
import com.fgol.platform.system.Host;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.Properties;

/*
 * NEW, PORT-ONLY CLASS (not part of the original game; lives in com.fgol.game because ScreenUpgrades is package-private). Offline replacement for the in-app purchase store, decided by the project
 * owner on 2026-11-11 (COMPAT_DEBT D4a, divergence class PLATFORM_ADAPTER + owner-decided gameplay change, switchable):
 *  - The missile weapon (store item 7) is bought with crystals at the price the original data already holds but
 *    never uses: ScreenUpgrades.cWeaponCosts[ship] (4000 for every ship). The crystals are taken here, then the
 *    game's own purchaseComplete runs unchanged (unlocks the weapon on all ships, 10 ammo, saves).
 *  - Free crystal packs (owner decision 2026-12-01, COMPAT_DEBT D4a): the crystal packs (items 0-5) and the
 *    Independence Day pack (item 6) cost nothing; a tap grants the pack through the game's own purchaseComplete
 *    (original amounts, iapCrystalAmounts). Unlimited, but a pack that would take the total past cCrystalCap is
 *    refused, so the saved int can never overflow. A small "FREE" label is drawn at the top of each pack button
 *    (paintFreeLabels); the pack size printed on the original art stays visible.
 *    Switch: freeCrystalPacks=true|false in <saves>/game.properties (written with the default on first start).
 *    Off: the packs show "not available" as in the 2026-11-11 store.
 * Off (Host.store == null) the game behaves exactly as shipped with billing unavailable; the replay oracle uses that.
 */
public final class CrystalStore implements Host.Store {
    /** Owner decision 2026-11-11: on by default; launchers call install(). */
    public static boolean enabled = true;

    static final String WEAPON_SKU = "com.fgol.grabatron1.missileweapon";

    /** Owner decision 2026-12-01: crystal packs are free (default on, switchable in game.properties). */
    public static boolean freePacks = false;

    /** Highest crystal total a free pack may reach: 7 digits, the most the shop counters show without running off screen. */
    public static final int cCrystalCap = 9999999;

    /** Store only, free packs off (the replay harness calls this). */
    public static void install() {
        Host.store = enabled ? new CrystalStore() : null;
    }

    /** Store plus the free-pack switch from <saveDir>/game.properties (the launchers call this). */
    public static void install(File saveDir) {
        freePacks = readFreePacks(saveDir);
        install();
    }

    static boolean readFreePacks(File saveDir) {
        File f = new File(saveDir, "game.properties");
        Properties p = new Properties();
        if (f.isFile()) {
            try (FileInputStream in = new FileInputStream(f)) {
                p.load(in);
            } catch (Exception e) {
                System.err.println("game.properties: " + e);
            }
        }
        String v = p.getProperty("freeCrystalPacks");
        if (v == null) {
            p.setProperty("freeCrystalPacks", "true");
            try (FileOutputStream out = new FileOutputStream(f)) {
                p.store(out, "Grabatron port game settings. freeCrystalPacks=true: the shop's crystal packs are free; false: not available");
            } catch (Exception e) {
                System.err.println("game.properties: " + e);
            }
            return true;
        }
        return !"false".equalsIgnoreCase(v.trim());
    }

    private static TextImage freeLabel;

    /** Draws "FREE" over each crystal-pack button of the IAP shop (one call in IAPScreen.paint). */
    public static void paintFreeLabels(fgolGraphics g) {
        if (!freePacks || Host.store == null) {
            return;
        }
        if (freeLabel == null || freeLabel.font != FrontEnd.font) {
            freeLabel = new TextImage(FrontEnd.font, "FREE", 45875, 0xFF66FF33);
        }
        for (int i = 0; i < IAPScreen.ctrlBuyCrystals.length; i++) {
            com.fgol.lib.gui.control.GuiControl c = IAPScreen.ctrlBuyCrystals[i];
            if (c == null || c.hidden) {
                continue;
            }
            freeLabel.clipRect.x0 = (short) (c.getAbsoluteXCentre() - freeLabel.clipRect.w / 2);
            freeLabel.clipRect.y0 = (short) (c.getAbsoluteY() + c.clipRect.h / 14); // top of the button: the art's pack size stays readable
            freeLabel.paint(g);
        }
    }

    static int weaponCost() {
        return ScreenUpgrades.cWeaponCosts[ScreenUpgrades.ship];
    }

    @Override
    public int buy(String sku) {
        if (WEAPON_SKU.equals(sku)) {
            int cost = weaponCost();
            if (FrontEnd.totalCrystals < cost) {
                FrontEnd.screenIAP.displayCustomErrorDialog("You need " + cost + " crystals for the " + ScreenUpgrades.strWeaponNames[ScreenUpgrades.ship] + ".");
                return 0; // handled here: no store dialog on top
            }
            FrontEnd.totalCrystals -= cost;
            Host.deliverPurchase(sku);
            return 0;
        }
        for (int i = 0; i < IAPScreen.iapKeyNames.length; i++) {
            if (IAPScreen.iapKeyNames[i].equals(sku)) {
                if (!freePacks) {
                    FrontEnd.screenIAP.displayCustomErrorDialog("Crystal packs are not available in this version. Earn crystals by playing.");
                    return 0;
                }
                if ((long) FrontEnd.totalCrystals + IAPScreen.iapCrystalAmounts[i] > cCrystalCap) {
                    FrontEnd.screenIAP.displayCustomErrorDialog("You have reached the free crystal limit (9,999,999).");
                    return 0;
                }
                Host.deliverPurchase(sku); // the game's own purchaseComplete adds iapCrystalAmounts[i] and saves
                return 0;
            }
        }
        return -3;
    }

    @Override
    public String priceLabel(String sku) {
        return WEAPON_SKU.equals(sku) ? weaponCost() + "\n" : "$0.99\n";
    }
}
