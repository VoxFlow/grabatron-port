package com.fgol.port.desktop;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.fgol.port.GrabatronGame;
import java.io.File;

/*
 * NEW. Windows / Linux / macOS launcher.
 *   --res <dir>     the game's raw resources (default assets/raw in the working folder: the Android 1.5.5 res/raw, part of the source tree)
 *   --saves <dir>   save folder (default: %APPDATA%\Grabatron or ~/.grabatron)
 *   --size WxH      window size (default 960x640, the original's 3:2 shape at 2x)
 *   --hd on|off     HD textures (default: graphics.properties in the save folder; Port/HD_MODE.md)
 *   --res defaults to assets/raw in the working folder (the source tree ships the assets)
 */
public class DesktopLauncher {
    public static void main(String[] args) {
        File res = null, saves = null, tape = null, shotDir = new File("build/shots");
        String shots = null;
        int exitAfter = -1;
        long step = 0;
        int w = 960, h = 640;
        Boolean hd = null;
        boolean hdPairs = false;
        for (int i = 0; i + 1 < args.length; i += 2) {
            switch (args[i]) {
                case "--res": res = new File(args[i + 1]); break;
                case "--hd-pairs": hdPairs = "on".equalsIgnoreCase(args[i + 1]); break;
                case "--hd": hd = "on".equalsIgnoreCase(args[i + 1]) || "true".equalsIgnoreCase(args[i + 1]); break;
                case "--saves": saves = new File(args[i + 1]); break;
                case "--size": {
                    String[] p = args[i + 1].toLowerCase().split("x");
                    w = Integer.parseInt(p[0]);
                    h = Integer.parseInt(p[1]);
                    break;
                }
                // test mode (com.fgol.port.TestDriver)
                case "--tape": tape = new File(args[i + 1]); break;
                case "--shots": shots = args[i + 1]; break;
                case "--shot-dir": shotDir = new File(args[i + 1]); break;
                case "--exit-after": exitAfter = Integer.parseInt(args[i + 1]); break;
                case "--step": step = Long.parseLong(args[i + 1]); break;
                default: throw new IllegalArgumentException("unknown option " + args[i]);
            }
        }
        if (res == null) res = new File("assets/raw");
        // Grabatron.exe (jpackage app image, `gradlew :lwjgl3:packageExe`): the assets sit in <image>/app/assets/raw.
        String exe = System.getProperty("jpackage.app-path");
        if (exe != null && !new File(res, "level1.bin").isFile()) res = new File(new File(exe).getParentFile(), "app/assets/raw");
        if (!new File(res, "level1.bin").isFile()) {
            System.err.println("Grabatron: game files not found (no level1.bin in " + res.getAbsolutePath() + "). Start from the Port folder, or pass --res <path to Port/assets/raw>");
            System.exit(1);
        }
        if (saves == null) {
            String appData = System.getenv("APPDATA");
            saves = appData != null ? new File(appData, "Grabatron") : new File(System.getProperty("user.home"), ".grabatron");
        }
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setTitle("Grabatron");
        File icon = new File(res.getAbsoluteFile().getParentFile(), "icon/ic.png"); // the original 2012 launcher icon
        if (icon.isFile()) config.setWindowIcon(com.badlogic.gdx.Files.FileType.Absolute, icon.getAbsolutePath());
        config.setWindowedMode(w, h);
        config.useVsync(true);
        config.setForegroundFPS(60);
        config.setPauseWhenMinimized(true);
        GrabatronGame game = new GrabatronGame(res, saves);
        game.hdOverride = hd;
        if (tape != null || shots != null || exitAfter >= 0 || step > 0) {
            try {
                game.test = new com.fgol.port.TestDriver(tape, shots, shotDir, exitAfter, step);
                game.test.hdPairs = hdPairs;
            } catch (java.io.IOException e) {
                throw new RuntimeException(e);
            }
            config.useVsync(false);
            config.setForegroundFPS(0); // test mode: as fast as possible, the clock is frame-locked anyway
        }
        new Lwjgl3Application(game, config);
    }
}
