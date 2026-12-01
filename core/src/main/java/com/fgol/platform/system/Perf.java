package com.fgol.platform.system;

/*
 * NEW, DEBUG_ONLY. Frame-time breakdown for finding stutters (enabled by "perf=true" in graphics.properties).
 * GrabatronGame times the frame phases; the renderer, HdTextures and the sound backend add the time they spend on
 * texture uploads, HD file loads and sound decodes. Frames slower than SLOW_MS are logged with the breakdown
 * (garbage collections: read ART's own "GC freed" log lines at the same timestamps).
 * No effect on the game when disabled (one boolean test per call site).
 */
public final class Perf {
    public static boolean enabled = false;
    public static final long SLOW_MS = 25;

    public static long uploadNanos, hdLoadNanos, soundNanos;
    public static int uploads, hdLoads, sounds;
    private static long frames, slow;

    private Perf() {
    }

    private static java.io.PrintWriter file;

    /**
     * A diagnostics line: to System.out and, while enabled, appended to perf.log in the save folder (Android: the app's
     * files folder), so a play session is recorded even when no adb log stream is attached.
     */
    public static synchronized void log(String line) {
        System.out.println(line);
        if (!enabled) return;
        try {
            if (file == null) {
                file = new java.io.PrintWriter(new java.io.OutputStreamWriter(
                        new java.io.FileOutputStream(new java.io.File(Host.saveDir, "perf.log"), true), "UTF-8"), true);
                file.println("---- session " + new java.util.Date());
            }
            file.println(System.currentTimeMillis() + " " + line);
        } catch (java.io.IOException e) {
            System.out.println("perf.log: " + e);
        }
    }

    public static void beginFrame() {
        uploadNanos = hdLoadNanos = soundNanos = 0;
        uploads = hdLoads = sounds = 0;
    }

    /** End of a frame: phase durations in nanoseconds. */
    public static void endFrame(long totalNs, long processNs, long paintNs, long renderNs) {
        frames++;
        if (totalNs / 1000000 >= SLOW_MS) {
            slow++;
            log(String.format("PERF slow frame %d (%d slow so far): total %.1f ms | process %.1f paint %.1f render %.1f | uploads %d (%.1f ms) hd loads %d (%.1f ms) sounds %d (%.1f ms)",
                    frames, slow, totalNs / 1e6, processNs / 1e6, paintNs / 1e6, renderNs / 1e6, uploads, uploadNanos / 1e6,
                    hdLoads, hdLoadNanos / 1e6, sounds, soundNanos / 1e6));
        }
    }
}
