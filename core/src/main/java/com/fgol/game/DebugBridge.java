package com.fgol.game;

/*
 * NEW, DEBUG_ONLY (test mode tapes, com.fgol.port.TestDriver). Not used in normal play. Lives in this package because
 * Effects is package-private.
 */
public final class DebugBridge {
    private DebugBridge() { }

    /** Spawns numSpawn particles of an Effects preset at the player ship (renderer checks). */
    public static void spawnEffectAtPlayer(int preset, int numSpawn) {
        if (GameLogic.player == null || GameScreen.effects == null) return;
        int[] pos = new int[] {GameLogic.player.fpPos[0], GameLogic.player.fpPos[1]};
        GameScreen.effects.create(preset, numSpawn, pos, 65536);
    }

    /** The blue-crystal shield power-up (ObjPlayer.awardShieldPowerUp), time in fixed-point seconds. */
    public static void powerUp(int fpTime, boolean ultimate) {
        if (GameLogic.player != null) GameLogic.player.awardShieldPowerUp(fpTime, ultimate);
    }

    /** DEBUG_ONLY: AnimSprite's remembered blend mode (it only asks the renderer for a change). */
    public static int animSpriteBlendMemory() { return AnimSprite.lastBlendMode; }

    /**
     * Debug keys (controls.properties debug.keys=true): a power-up dropped at the ship, collected on the next frame as
     * any pickup touching the ship. ultimate false = the blue shield ("SHIELD POWER!", what helicopters drop, with
     * their duration shipStats.fpShieldTime), true = "ULTIMATE POWER!".
     */
    public static void dropPowerUp(boolean ultimate) {
        if (GameLogic.player == null) return;
        int[] pos = new int[] {GameLogic.player.fpPos[0], GameLogic.player.fpPos[1]};
        ObjPowerUp.spawn(pos, ultimate ? 2 : 0, GameObj.shipStats.fpShieldTime);
    }

    /** Debug keys: a crystal dropped at the ship (type 0 red 10, 1 green 50, 2 blue 250, 3 black 1000). */
    public static void dropCrystal(int type) {
        if (GameLogic.player == null) return;
        int[] pos = new int[] {GameLogic.player.fpPos[0], GameLogic.player.fpPos[1]};
        ObjCrystal.spawn(pos, type, true);
    }

    /** DEBUG_ONLY: GameLogic.setForcedAbduction for every object class: every object draws its abduction glow. */
    public static void forceAbductAll(boolean on) {
        if (GameScreen.game != null) GameScreen.game.setForcedAbduction(Long.MAX_VALUE, on);
    }

    /** DEBUG_ONLY: forces AnimSprite's blend memory (reproduces the out-of-step state the shipped code can reach). */
    public static void setAnimSpriteBlendMemory(int mode) { AnimSprite.lastBlendMode = mode; }
}
