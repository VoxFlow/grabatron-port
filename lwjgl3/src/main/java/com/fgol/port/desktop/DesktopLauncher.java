package com.fgol.port.desktop;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.fgol.port.GrabatronGame;
import java.io.File;

/*
 * NEW. Windows / Linux / macOS launcher.
 *   --res <dir>     the game's raw resources (default assets/raw in the working folder: the Android 1.5.5 res/raw, part of the source tree)
 *   --saves <dir>   save folder (default: %APPDATA%\Grabatron or ~/.grabatron)
 *   --size WxH      open in a window of that size this time (default: the saved window mode, WindowMode: windowed
 *                   fullscreen first, or a 960x640 window, the original's 3:2 shape at 2x)
 *   --hd on|off     HD textures (default: graphics.properties in the save folder; Port/HD_MODE.md)
 *   --fps N         DEBUG: vsync off, present N frames per second (tests the fixed 60 Hz game steps on any monitor)
 *   --res defaults to assets/raw in the working folder (the source tree ships the assets)
 */
public class DesktopLauncher {
    public static void main(String[] args) {
        File res = null, saves = null, tape = null, shotDir = new File("build/shots");
        String shots = null;
        int exitAfter = -1;
        long step = 0;
        int forceFps = 0; // DEBUG_ONLY --fps N: vsync off, present N frames/s (tests the fixed 60 Hz steps, COMPAT_DEBT D12)
        int w = 960, h = 640;
        Boolean hd = null;
        boolean hdPairs = false, sizeGiven = false;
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
                    sizeGiven = true;
                    break;
                }
                // test mode (com.fgol.port.TestDriver)
                case "--tape": tape = new File(args[i + 1]); break;
                case "--shots": shots = args[i + 1]; break;
                case "--shot-dir": shotDir = new File(args[i + 1]); break;
                case "--exit-after": exitAfter = Integer.parseInt(args[i + 1]); break;
                case "--step": step = Long.parseLong(args[i + 1]); break;
                case "--fps": forceFps = Integer.parseInt(args[i + 1]); break;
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
        // Frame rate (COMPAT_DEBT D12, owner rule 2026-12-01: the display's refresh rate): vsync paces the frames; the
        // limiter is only a backstop for a driver that ignores vsync, at the fastest connected monitor's rate + 1
        // (it must not interfere with vsync on any monitor the window may move to).
        config.useVsync(true);
        config.setForegroundFPS(maxMonitorRefresh() + 1);
        if (forceFps > 0) { // DEBUG_ONLY: simulate a display of forceFps Hz on any monitor
            config.useVsync(false);
            config.setForegroundFPS(forceFps);
        }
        config.setPauseWhenMinimized(true);
        boolean testMode = tape != null || shots != null || exitAfter >= 0 || step > 0;
        // windowed fullscreen by default; F11 / Alt+Enter switch and the choice is kept (not in test mode or with --size)
        final WindowMode window = new WindowMode(saves, !testMode && !sizeGiven);
        window.configure(config, w, h);
        // drag-resizing keeps the window's starting shape (the monitor's on a normal launch), so the game scales evenly
        // and never gets black bars from a hand-resized window (GrabatronGame.resize fixes the view shape per session)
        config.setWindowListener(new com.badlogic.gdx.backends.lwjgl3.Lwjgl3WindowAdapter() {
            @Override
            public void created(com.badlogic.gdx.backends.lwjgl3.Lwjgl3Window win) {
                int[] cw = new int[1], ch = new int[1];
                org.lwjgl.glfw.GLFW.glfwGetWindowSize(win.getWindowHandle(), cw, ch);
                if (cw[0] > 0 && ch[0] > 0) org.lwjgl.glfw.GLFW.glfwSetWindowAspectRatio(win.getWindowHandle(), cw[0], ch[0]);
            }
        });
        GrabatronGame game = new GrabatronGame(res, saves);
        game.hdOverride = hd;
        GrabatronGame.windowToggle = new Runnable() {
            public void run() { window.toggle(); }
        };
        if (testMode) {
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

    /** The highest refresh rate among the connected monitors (60 if none can be read). */
    static int maxMonitorRefresh() {
        int best = 0;
        try {
            for (com.badlogic.gdx.Graphics.Monitor m : Lwjgl3ApplicationConfiguration.getMonitors()) {
                best = Math.max(best, Lwjgl3ApplicationConfiguration.getDisplayMode(m).refreshRate);
            }
        } catch (Exception e) {
            System.err.println("monitor refresh: " + e);
        }
        return best > 0 ? best : 60;
    }
}
