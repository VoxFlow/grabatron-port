package com.fgol.game;

import com.fgol.platform.system.Host;

/*
 * NEW, PORT-ONLY CLASS (not part of the original game; lives in com.fgol.game because ScreenUpgrades is package-private). Offline replacement for the in-app purchase store, decided by the project
 * owner on 2026-11-11 (COMPAT_DEBT D4a, divergence class PLATFORM_ADAPTER + owner-decided gameplay change, switchable):
 *  - The missile weapon (store item 7) is bought with crystals at the price the original data already holds but
 *    never uses: ScreenUpgrades.cWeaponCosts[ship] (4000 for every ship). The crystals are taken here, then the
 *    game's own purchaseComplete runs unchanged (unlocks the weapon on all ships, 10 ammo, saves).
 *  - The crystal packs (items 0-5) and the Independence Day pack (item 6) are not available: buying crystals with
 *    crystals means nothing and real-money sales no longer exist.
 * Off (Host.store == null) the game behaves exactly as shipped with billing unavailable; the replay oracle uses that.
 */
public final class CrystalStore implements Host.Store {
    /** Owner decision 2026-11-11: on by default; launchers call install(). */
    public static boolean enabled = true;

    static final String WEAPON_SKU = "com.fgol.grabatron1.missileweapon";

    public static void install() {
        Host.store = enabled ? new CrystalStore() : null;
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
                FrontEnd.screenIAP.displayCustomErrorDialog("Crystal packs are not available in this version. Earn crystals by playing.");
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
