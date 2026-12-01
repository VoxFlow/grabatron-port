package com.fgol.game;

/*
 * NEW, PORT-ONLY (COMPAT_DEBT D3c). Read-only facts the PC control schemes need, in this package because several game
 * classes are package-private. Nothing here changes game state.
 */
public final class PcBridge {
    private static final int[] tmp = new int[2];

    private PcBridge() { }

    /** True while level gameplay is running and no dialog / pause menu is open (GameScreen.isPaused). */
    public static boolean inGameplay() {
        return FrontEnd.currentContainer == GameApp.gameScreen && GameApp.gameScreen != null && GameScreen.game != null
                && GameScreen.game.gameState == 2 && !GameScreen.isPaused() && GameLogic.player != null;
    }

    /** The game's own control choice: true = TOUCH (floating d-pad on finger 0, claw on finger 1), false = TILT. */
    public static boolean touchControls() {
        return FrontEnd.dpad_enabled;
    }

    /** Ship position on screen in view units (TiledLevel.worldToScreenPos, the game's own transform). */
    public static void playerScreenPos(int[] out) {
        TiledLevel.worldToScreenPos(tmp, GameLogic.player.fpPos);
        out[0] = tmp[0];
        out[1] = tmp[1];
    }

    /**
     * TILT mode swallows the first claw release after the claw leaves the ship (ObjPlayer.firstRelease,
     * updateClawControl: `if (firstRelease && released) released = false`, as shipped): true while it is still pending.
     */
    public static boolean firstReleasePending() {
        return ObjPlayer.firstRelease;
    }

    /** The claw holds something (ObjPlayer.grabbedObj). */
    public static boolean clawHolding() {
        return GameLogic.player != null && GameLogic.player.grabbedObj != null;
    }

    /** The chain is extending or out (ObjPlayer.chainState 1 or 2). */
    public static boolean clawOut() {
        return GameLogic.player != null && (GameLogic.player.chainState == 1 || GameLogic.player.chainState == 2);
    }

    /**
     * The chain is pulling back (ObjPlayer.chainState 3). With the claw finger still held this happens only when the
     * game itself retracts it (abduction, forced drop: updateClawControl case 2).
     */
    public static boolean clawRetracting() {
        return GameLogic.player != null && GameLogic.player.chainState == 3;
    }

    /** Whether the weapon button is on screen and usable (the game hides it until the weapon is owned). */
    public static boolean weaponAvailable() {
        return !GameScreen.ctrlWeapon.hidden && !GameScreen.ctrlWeapon.greyed;
    }

    /** Centre of the weapon button in view units (the rect BasicWeapon.isPointerInsideWeaponIcon tests). */
    public static void weaponButtonCentre(int[] out) {
        out[0] = GameScreen.ctrlWeapon.getAbsoluteX() + GameScreen.ctrlWeapon.clipRect.w / 2;
        out[1] = GameScreen.ctrlWeapon.getAbsoluteY() + GameScreen.ctrlWeapon.clipRect.h / 2;
    }

    /** The finger the game's weapon button listens to: 1 in TOUCH mode, 0 in TILT mode (BasicWeapon.update). */
    public static int weaponFinger() {
        return FrontEnd.dpad_enabled ? 1 : 0;
    }

    /** The finger the claw listens to: 1 in TOUCH mode (key 512), 0 in TILT mode (key 256) (ObjPlayer.updateClawControl). */
    public static int clawFinger() {
        return FrontEnd.dpad_enabled ? 1 : 0;
    }
}
