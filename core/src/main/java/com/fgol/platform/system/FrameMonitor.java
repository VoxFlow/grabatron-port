package com.fgol.platform.system;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

/*
 * NEW, PLATFORM_ADAPTER (COMPAT_DEBT D12, 2026-12-01). Watches frame pacing in normal play so a broken frame rate does not go
 * unnoticed: the game runs at the display's refresh rate (owner rule, KB OPERATOR_CONVENTIONS "Porting preferences"), and
 * three things can go wrong silently:
 *  - frames do not arrive at the display rate (vsync ignored or forced off, the OS or the device lowering the rate):
 *    measured fps vs the display's refresh rate;
 *  - the game clock had to clamp frames (Host, as shipped: shorter than 10 ms = the game runs fast, longer than 67 ms =
 *    it runs slow): Host.clampedShort / clampedLong. With the fixed 60 Hz steps neither should happen;
 *  - uneven frames (one frame much longer than the refresh interval: a hitch or a missed vsync).
 * Every 5 s of play it measures a window; pacing.log in the save folder gets the first window, every change of status and
 * a line every 60 s (at most 2,000 lines per launch, written fresh at each start). The last window is shown on screen when
 * showOverlay is on (game.properties showFps=true, or F10 with the PC debug keys).
 * Not used in test mode (its clock is frame-locked). Cost: one nanoTime per frame and a few compares.
 */
public final class FrameMonitor {
    public static final long cWindowNs = 5_000_000_000L;
    public static final int cMaxLogLines = 2000;

    public static boolean enabled = false;
    public static boolean showOverlay = false;
    /** The game runs in fixed 60 Hz steps (GrabatronGame, COMPAT_DEBT D12): steps/s should be 60. */
    public static boolean fixedSteps = false;

    /** Display refresh rate in Hz, supplied each window by the launcher layer (0 = unknown). */
    public interface RefreshSource {
        int refreshHz();
    }

    public static RefreshSource refreshSource = null;

    private static File logFile;
    private static long startNs;
    private static int logLines;
    private static long lastNs, windowStartNs, minuteStartNs;
    private static int frames, uneven, steps;

    /** One call per game logic step (GrabatronGame's fixed-step loop). */
    public static void step() {
        steps++;
    }
    private static long longestNs;
    private static int lastClampShort, lastClampLong;
    private static String status = "";
    private static volatile String summary = "";

    private FrameMonitor() {
    }

    public static void start(File saveDir) {
        enabled = true;
        logFile = new File(saveDir, "pacing.log");
        logLines = 0;
        try (PrintWriter w = new PrintWriter(new OutputStreamWriter(new FileOutputStream(logFile, false), StandardCharsets.UTF_8))) {
            w.println("# Grabatron port frame pacing log (FrameMonitor, COMPAT_DEBT D12). One line per 5 s window: first window,");
            w.println("# every status change, then every 60 s. fps = measured frames per second; refresh = the display's rate;");
            w.println("# uneven = frames longer than 1.5x the refresh interval; clamp = frames the game clock clamped (<10 ms / >67 ms).");
        } catch (Exception e) {
            System.err.println("pacing.log: " + e);
            logFile = null;
        }
        lastNs = 0;
        startNs = System.nanoTime();
    }

    /** One call per presented frame (normal play only). */
    public static void frame() {
        if (!enabled) return;
        long now = System.nanoTime();
        if (lastNs == 0) {
            lastNs = windowStartNs = minuteStartNs = now;
            lastClampShort = Host.clampedShort;
            lastClampLong = Host.clampedLong;
            return;
        }
        long d = now - lastNs;
        lastNs = now;
        if (Host.applicationPaused || !Host.hasFocus || d > 1_000_000_000L) {
            // paused, unfocused or resumed after a stall: start a new window, do not count it
            windowStartNs = now;
            frames = uneven = steps = 0;
            longestNs = 0;
            lastClampShort = Host.clampedShort;
            lastClampLong = Host.clampedLong;
            return;
        }
        frames++;
        if (d > longestNs) longestNs = d;
        int hz = refreshHz();
        long interval = hz > 0 ? 1_000_000_000L / hz : 16_666_667L;
        if (d > interval * 3 / 2) uneven++;
        if (now - windowStartNs >= cWindowNs) {
            endWindow(now, hz);
        }
    }

    private static int cachedHz = 0;
    private static long cachedHzAt = 0;

    private static int refreshHz() {
        long now = lastNs;
        if (cachedHzAt == 0 || now - cachedHzAt > 1_000_000_000L) {
            int hz = 0;
            try {
                if (refreshSource != null) hz = refreshSource.refreshHz();
            } catch (Exception e) {
                hz = 0;
            }
            cachedHz = hz;
            cachedHzAt = now;
        }
        return cachedHz;
    }

    private static void endWindow(long now, int hz) {
        double secs = (now - windowStartNs) / 1e9;
        double fps = frames / secs;
        int cs = Host.clampedShort - lastClampShort, cl = Host.clampedLong - lastClampLong;
        String st;
        double sps = steps / secs;
        if (fixedSteps && fps >= 58 && Math.abs(sps - 60) > 1.5) {
            st = "WARN logic not at 60 steps/s"; // the fixed-step loop (COMPAT_DEBT D12) is not keeping the 60 Hz game rate
        } else if (cs > 0 || cl > 0) {
            st = "WARN clock clamped";
        } else if (hz > 0 && fps > hz * 1.1) {
            st = "WARN above refresh (vsync not working)";
        } else if (hz > 0 && fps < hz * 0.9) {
            st = "INFO below refresh (device, OS or game slower than the display)";
        } else if (hz > 0 && uneven > frames / 50) {
            st = "INFO uneven frames";
        } else {
            st = hz > 0 ? "OK" : "OK (refresh unknown)";
        }
        String line = String.format(java.util.Locale.ROOT,
                "%s fps %.1f refresh %d steps/s %.1f uneven %d/%d longest %.1f ms clamp <10ms %d >67ms %d",
                st, fps, hz, sps, uneven, frames, longestNs / 1e6, cs, cl);
        summary = String.format(java.util.Locale.ROOT, "%.0f fps / %d Hz  logic %.0f/s  uneven %d  clamp %d", fps, hz, sps, uneven, cs + cl);
        boolean minute = now - minuteStartNs >= 60_000_000_000L;
        if (!st.equals(status) || minute) {
            write(line);
            status = st;
            if (minute) minuteStartNs = now;
        }
        windowStartNs = now;
        frames = uneven = steps = 0;
        longestNs = 0;
        lastClampShort = Host.clampedShort;
        lastClampLong = Host.clampedLong;
    }

    private static void write(String line) {
        System.out.println("pacing: " + line);
        if (logFile == null || logLines >= cMaxLogLines) return;
        logLines++;
        try (PrintWriter w = new PrintWriter(new OutputStreamWriter(new FileOutputStream(logFile, true), StandardCharsets.UTF_8))) {
            w.println(String.format(java.util.Locale.ROOT, "t+%5ds ", (System.nanoTime() - startNs) / 1_000_000_000L) + line); // time since start: no clock time or zone in a log a player may share
        } catch (Exception e) {
            System.err.println("pacing.log: " + e);
        }
    }

    /** The last window in one short line, for the on-screen readout. */
    public static String summary() {
        return summary;
    }
}
