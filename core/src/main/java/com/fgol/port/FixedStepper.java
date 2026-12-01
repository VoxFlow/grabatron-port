package com.fgol.port;

import com.fgol.platform.system.Host;

/*
 * NEW, PLATFORM_ADAPTER (COMPAT_DEBT D12, owner go-ahead 2026-12-01 "Yes, stage 1"). Runs the game in fixed steps at the
 * cadence of the 60 Hz phones it was made for, whatever the display's refresh rate: the game's physics and many of its
 * rules act once per step (Port/tools/framerate census), so one step per display frame would change how it plays at
 * 90 - 540 Hz.
 *  - Real time accumulates; each presented frame runs the steps that are due: 0 or 1 at 60 - 540 Hz, sometimes 2 below 60.
 *  - The game clock (Host.clock) advances by the 60 Hz frame times the phones produced: 16, 17, 17 ms, ... (exact on
 *    average: 1000 ms per 60 steps), so the shipped clock code sees what it saw on a 60 Hz phone.
 *  - At most 2 steps per frame. A device too slow for that (3 or more steps due) runs ONE step with the real elapsed time,
 *    which the shipped clock clamps to 67 ms: what the original did on a slow phone.
 *  - reset() after a pause, focus loss or a stall: the next frame runs one step, no catching up.
 * Test mode does not use it (its clock is frame-locked: one step per frame, as before).
 */
final class FixedStepper implements Host.Clock {
    static final long cStepNs = 1_000_000_000L / 60;
    static final int cMaxSteps = 2;
    static final long cStallNs = 250_000_000L;
    static final long cSlackNs = 2_500_000L;

    long slackNs = cSlackNs; // selfCheck plants slack 0 to prove the jitter check can fail
    private long lastNs = 0;
    private long accNs = 0;
    private long stepIndex = 0;
    private long clockMs = 1_000_000L; // any start; the game measures differences

    /** The ms of each step due this frame (length = number of steps); an empty array = no step this frame. */
    private final int[] due = new int[cMaxSteps];
    private int dueCount;

    /** Number of steps due now; stepMs(i) gives each step's game-clock time. */
    int plan(long nowNs) {
        dueCount = 0;
        if (lastNs == 0) {
            lastNs = nowNs;
            accNs = 0;
            due[dueCount++] = cadenceMs();
            return dueCount;
        }
        long elapsed = nowNs - lastNs;
        lastNs = nowNs;
        if (elapsed < 0) elapsed = 0;
        if (elapsed > cStallNs) {
            // a stall (loading, a long hitch): one step, no catching up (the shipped clock clamps it the same way)
            accNs = 0;
            due[dueCount++] = 67;
            stepIndex++;
            return dueCount;
        }
        accNs += elapsed;
        if (accNs >= (cMaxSteps + 1) * cStepNs) {
            // too slow for 2 steps per frame: one step with the real time, as the shipped variable clock
            int ms = (int) Math.min(67, accNs / 1_000_000L);
            accNs = 0;
            due[dueCount++] = ms;
            stepIndex++;
            return dueCount;
        }
        // slack: a frame that arrives up to cSlackNs early still runs its step (vsync timestamps jitter by a millisecond or
        // two), so a 60 Hz display never alternates 0 and 2 steps; the debt is repaid by the next frames (acc may go
        // slightly negative)
        while (accNs >= cStepNs - slackNs && dueCount < cMaxSteps) {
            accNs -= cStepNs;
            due[dueCount++] = cadenceMs();
        }
        return dueCount;
    }

    /** Advances the game clock for step i of this frame (call right before the step's processInternal). */
    void beginStep(int i) {
        clockMs += due[i];
    }

    /** 16, 17, 17, 16, 17, 17, ...: the whole-ms frame times of an exact 60 Hz clock. */
    private int cadenceMs() {
        long a = (stepIndex * 1000L) / 60, b = ((stepIndex + 1) * 1000L) / 60;
        stepIndex++;
        return (int) (b - a);
    }

    void reset() {
        lastNs = 0;
        accNs = 0;
    }

    @Override
    public long millis() {
        return clockMs;
    }

    /** Self-check of the cadence and the step plan at several display rates (FixedStepperCheck / test mode). */
    static String selfCheck() {
        return selfCheck(cSlackNs);
    }

    static String selfCheck(long jitterSlack) {
        StringBuilder sb = new StringBuilder();
        FixedStepper c = new FixedStepper();
        long sum = 0;
        for (int i = 0; i < 600; i++) sum += c.cadenceMs();
        boolean ok = sum == 10_000;
        sb.append("cadence 600 steps = ").append(sum).append(" ms (want 10000)\n");
        int[] rates = {30, 50, 60, 75, 90, 120, 144, 165, 185, 240, 360, 540};
        for (int hz : rates) {
            FixedStepper s = new FixedStepper();
            long t = 1_000_000_000L, period = 1_000_000_000L / hz;
            int steps = 0, frames = 0, maxPer = 0;
            long gameMs0 = s.clockMs;
            for (int f = 0; f < hz * 10; f++) {
                int n = s.plan(t);
                for (int i = 0; i < n; i++) s.beginStep(i);
                steps += n;
                maxPer = Math.max(maxPer, n);
                frames++;
                t += period;
            }
            long gameMs = s.clockMs - gameMs0;
            boolean rateOk = Math.abs(steps - 600) <= 2 && Math.abs(gameMs - 10_000) <= 40;
            ok &= rateOk;
            sb.append(String.format(java.util.Locale.ROOT, "%3d Hz: %d frames, %d steps (want ~600), game time %d ms (want ~10000), max %d steps/frame %s%n",
                    hz, frames, steps, gameMs, maxPer, rateOk ? "ok" : "FAIL"));
        }
        // vsync jitter: frame timestamps off by up to +-1.5 ms; at 60 Hz every frame must run exactly one step, at 120 Hz
        // the steps must fall on every other frame (no two adjacent frames both stepping or both idle more than rarely)
        java.util.Random rnd = new java.util.Random(1);
        for (int hz : new int[] {60, 120}) {
            FixedStepper s = new FixedStepper();
            s.slackNs = jitterSlack;
            long period = 1_000_000_000L / hz, base = 1_000_000_000L;
            int bad = 0, steps = 0;
            int prev = -1;
            for (int f = 0; f < hz * 10; f++) {
                long t = base + f * period + (long) ((rnd.nextDouble() * 2 - 1) * 1_500_000L);
                int n = s.plan(t);
                for (int i = 0; i < n; i++) s.beginStep(i);
                steps += n;
                if (f > 2) {
                    if (hz == 60 && n != 1) bad++;
                    if (hz == 120 && (n > 1 || n == prev)) bad++;
                }
                prev = n;
            }
            boolean jOk = bad <= hz / 60 && Math.abs(steps - 600) <= 2;
            ok &= jOk;
            sb.append(String.format(java.util.Locale.ROOT, "%3d Hz +-1.5 ms jitter: %d steps, %d irregular frames %s%n", hz, steps, bad, jOk ? "ok" : "FAIL"));
        }
        sb.append(ok ? "SELFCHECK PASS" : "SELFCHECK FAIL");
        return sb.toString();
    }

    /** Self-check; "--planted" also runs it with the jitter slack removed, which must FAIL (exit 1 if it does not). */
    public static void main(String[] args) {
        String r = selfCheck();
        System.out.println(r);
        boolean ok = r.endsWith("PASS");
        if (args.length > 0 && args[0].equals("--planted")) {
            String f = selfCheck(0);
            boolean caught = f.endsWith("FAIL");
            System.out.println("planted fault (no jitter slack): " + (caught ? "caught" : "MISSED"));
            ok &= caught;
        }
        System.exit(ok ? 0 : 1);
    }
}
