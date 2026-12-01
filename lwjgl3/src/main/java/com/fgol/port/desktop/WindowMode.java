package com.fgol.port.desktop;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Graphics;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Graphics;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

/*
 * NEW (PLATFORM_ADAPTER, desktop only; owner request 2026-12-01). Window mode of the PC build:
 *   "fullscreen" (default): windowed fullscreen, a borderless window exactly covering the monitor (not exclusive
 *                fullscreen: alt-tab and other windows behave as with any window)
 *   "windowed"  : a normal window two thirds the size of the monitor and the same shape (1280x720 on 1920x1080), so
 *                switching never changes the game's view shape (GrabatronGame.resize: the view is fixed per session)
 * F11 / Alt+Enter switch between them (PcControls -> GrabatronGame.windowToggle), and the mode last used is the one the
 * next launch opens in: "window=fullscreen|windowed" in graphics.properties in the save folder.
 * Test mode and --size always open windowed and do not change the saved mode.
 */
final class WindowMode {
    /** Windowed size: this fraction of the monitor, same shape. */
    static final float cWindowFraction = 2f / 3f;
    private static final String KEY = "window";

    private final File file;
    private final boolean persist;
    private boolean fullscreen;

    WindowMode(File saveDir, boolean persist) {
        this.file = new File(saveDir, "graphics.properties");
        this.persist = persist;
        Properties p = load();
        this.fullscreen = persist && !"windowed".equalsIgnoreCase(p.getProperty(KEY, "fullscreen").trim());
        if (persist && !p.containsKey(KEY)) save(); // first start: write the default so the setting is visible
    }

    boolean isFullscreen() { return fullscreen; }

    /** Start-up window: borderless over the primary monitor, or the given window size. */
    void configure(Lwjgl3ApplicationConfiguration config, int windowW, int windowH) {
        Graphics.Monitor m = Lwjgl3ApplicationConfiguration.getPrimaryMonitor();
        Graphics.DisplayMode dm = Lwjgl3ApplicationConfiguration.getDisplayMode(m);
        if (persist && !fullscreen) { // saved "windowed": the monitor shape (--size and test mode keep the given size)
            windowW = Math.round(dm.width * cWindowFraction);
            windowH = Math.round(dm.height * cWindowFraction);
        }
        if (fullscreen) {
            config.setDecorated(false);
            config.setWindowedMode(dm.width, dm.height);
            config.setWindowPosition(m.virtualX, m.virtualY);
        } else {
            config.setDecorated(true);
            config.setWindowedMode(windowW, windowH);
        }
    }

    /** F11 / Alt+Enter: switch on the monitor the window is on now, and remember the new mode. */
    void toggle() {
        Lwjgl3Graphics g = (Lwjgl3Graphics) Gdx.graphics;
        Graphics.Monitor m = g.getMonitor();
        Graphics.DisplayMode dm = g.getDisplayMode(m);
        fullscreen = !fullscreen;
        if (fullscreen) {
            g.setUndecorated(true);
            g.setWindowedMode(dm.width, dm.height);
            g.getWindow().setPosition(m.virtualX, m.virtualY);
        } else {
            int w = Math.round(dm.width * cWindowFraction), h = Math.round(dm.height * cWindowFraction);
            g.setUndecorated(false);
            g.setWindowedMode(w, h);
            g.getWindow().setPosition(m.virtualX + (dm.width - w) / 2, m.virtualY + (dm.height - h) / 2);
        }
        if (persist) save();
    }

    private Properties load() {
        Properties p = new Properties();
        if (file.isFile()) {
            try (FileInputStream in = new FileInputStream(file)) {
                p.load(in);
            } catch (IOException e) {
                System.err.println("graphics.properties: " + e);
            }
        }
        return p;
    }

    private void save() {
        Properties p = load(); // keep the other settings (hd, perf) as they are on disk
        p.setProperty(KEY, fullscreen ? "fullscreen" : "windowed");
        file.getParentFile().mkdirs();
        try (FileOutputStream out = new FileOutputStream(file)) {
            p.store(out, "Grabatron graphics. hd = true: iOS 1.5.7 HD textures (Port/HD_MODE.md); window = fullscreen | windowed");
        } catch (IOException e) {
            System.err.println("graphics.properties: " + e);
        }
    }
}
