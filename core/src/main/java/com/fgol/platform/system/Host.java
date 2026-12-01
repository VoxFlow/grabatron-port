package com.fgol.platform.system;

import com.fgol.platform.graphics.fgolCanvas;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.lang.reflect.Array;

/*
 * STAGE-1 STAND-IN for com.fgol.platform.system.Host (Android 1.5.5), which extended android.app.Activity.
 *
 * Kept as shipped (recovered by jadx): the static state, startup(), processInternal() frame timing,
 * setAppLoading(), gc(), and the tilt-sensor calibration and filter maths.
 * PLATFORM_ADAPTER (COMPAT_DEBT D1-D4): everything that called Android or a third-party SDK. Those bodies are
 * placeholders until stage 4; each says what the original did.
 * Removed and not replaced: the Activity lifecycle and key handlers, the Facebook / Flurry / Apsalar / AdColony
 * sessions with their embedded keys, the market-version probe and the in-app billing observer.
 */
public abstract class Host {
    public static final String GFX_16B_EXTENSION = "_16b";
    public static final String GFX_ATI_EXTENSION = "_ati";
    public static final String GFX_DEFAULT_EXTENSION = "_16b";
    public static final String GFX_DXT_EXTENSION = "_dxt";
    public static final String GFX_PVR_EXTENSION = "_pvr";
    public static final String TAG = "Grabatron";
    private static final float cLowPassFilter = 0.4f;
    public static final int cMinFrameTime = 25;
    public static final int eLandscape = 0;
    public static final int ePortrait = 1;
    public static Host instance = null;
    private long timeLastFrame;
    public static String strResourcePackage = null;
    public static boolean applicationPaused = false;
    public static boolean isLoading = false;
    public static boolean hasFocus = false;
    public static boolean crapDevice = false;
    public static boolean loaded = false;
    public static boolean billingAvailable = false;
    public static int lastFrameTime = 20;
    public static int fp_deltatime = 0;
    public static int defaultOrientation = 1;
    public static boolean dodgyCurrentSensorPosition = false;
    public static boolean dodgyCalibratePosition = false;
    public static float[] sensorTilt = new float[2];
    public static String GFX_EXTENSION = "_16b";
    public static boolean isPVR = false;
    public static boolean isATI = false;
    public static boolean isDXT = false;
    private static float[][] nmat = (float[][]) Array.newInstance((Class<?>) Float.TYPE, 3, 3);
    private static float[][] cmat = (float[][]) Array.newInstance((Class<?>) Float.TYPE, 3, 3);
    private static float[] sensorVals = new float[3];
    public static float loadingPercent = 0.0f;
    public static boolean doFinishedLoading = false;

    /** PLATFORM_ADAPTER: directory standing in for the Android app-private files directory. */
    public static File saveDir = new File(".");

    public abstract void init();

    public abstract void pause();

    public abstract void process();

    protected abstract void purchaseComplete(String str);

    protected abstract void purchasesUpdated();

    public abstract void resume();

    /** PLATFORM_ADAPTER: the original set these in Activity.onCreate on first launch. */
    protected Host() {
        instance = this;
        initSensor();
    }

    public void startup() {
        init();
        initBilling();
        loaded = true;
        this.timeLastFrame = now();
        hasFocus = true;
    }

    /** PLATFORM_ADAPTER: a clock for frame-locked test runs and the fixed 60 Hz steps (COMPAT_DEBT D12); null = the system clock, as shipped. */
    public interface Clock {
        long millis();
    }

    public static Clock clock = null;

    /** PORT (COMPAT_DEBT D12): frames the shipped clock clamped (shorter than 10 ms / longer than 67 ms), for FrameMonitor. */
    public static int clampedShort, clampedLong;

    private static long now() {
        return clock == null ? System.currentTimeMillis() : clock.millis();
    }

    public void processInternal() {
        int i = 10;
        if (applicationPaused) {
            this.timeLastFrame = now();
            return;
        }
        long time = now();
        if (isLoading) {
            isLoading = false;
            this.timeLastFrame = time;
        }
        lastFrameTime = (int) (time - this.timeLastFrame);
        this.timeLastFrame = time;
        if (lastFrameTime < 10) clampedShort++; // PORT (COMPAT_DEBT D12): FrameMonitor's count of clamped frames; the clamp
        else if (lastFrameTime > 67) clampedLong++; // itself is as shipped
        if (lastFrameTime >= 10) {
            i = lastFrameTime > 67 ? 67 : lastFrameTime;
        }
        lastFrameTime = i;
        fp_deltatime = lastFrameTime * 66;
        if (store != null) {
            deliverStoreCallbacks(); // PLATFORM_ADAPTER: the billing observer's callbacks, between frames
        }
        SoundBank.process();
        if (hasFocus) {
            fgolCanvas.beginInputProcessing();
            try {
                process();
            } catch (Exception e) {
                e.printStackTrace();
            }
            fgolCanvas.endInputProcessing();
        }
    }

    public static void setAppLoading() {
        isLoading = true;
    }

    public static void setAppLoading(float pc) {
        loadingPercent = pc;
    }

    /** Original: the package's versionName. The 1.5.5 APK declares versionName 1.5.5. */
    public String getVersionString() {
        return "1.5.5";
    }

    /**
     * NEW (PLATFORM_ADAPTER, COMPAT_DEBT D7): the device services the original took from Android (Vibrator, ACTION_VIEW
     * intents). Each launcher installs its own; null (the replay harness) = do nothing, which has no game-state effect.
     */
    public interface Services {
        void vibrate(int durationMs);

        void openURL(String url);
    }

    public static Services services = null;

    /**
     * NEW (owner decision 2026-11-12, "match iOS", COMPAT_DEBT D8): the iOS 1.5.7 audio behaviour, from its code
     * (decrypted 1.5.7 HS executable, Port\docs\IOS_AUDIO.md):
     *  - iOS SoundBank never measures sound durations (no sfxGetDurations; the array stays 0), so sfxIsPlaying is always
     *    false: queued voice lines play at once instead of waiting for the current one, lines keep their first volume,
     *    ship lines are never blocked, and sfxStopAll (which stops only "playing" or tracked sounds) leaves the
     *    "Grabatron" line started by FrontEnd.open audible on exit to the menu;
     *  - level start (GameLogic.nextGameState(1)) plays sound 181 (multiplier_01, the "saucer appearing" sound).
     * false = Android 1.5.5 as shipped (the replay harness never sets it); the launchers set it true.
     */
    public static boolean iosAudio = false;

    /** Original: Vibrator.vibrate(duration) (when the device had a vibrator). */
    public void vibrate(int duration) {
        if (services != null) {
            services.vibrate(duration);
        }
    }

    /** Original: logged the event (analytics, dropped), then opened the URL with an ACTION_VIEW intent. */
    public void openURL(String URL) {
        if (services != null) {
            services.openURL(URL);
        }
    }

    public static final void gc() {
        System.gc();
    }

    /** Original: Flurry and Apsalar analytics. Dropped. */
    public static void flurryLog(String eventID) {
    }

    public static void flurryLog(String eventID, String key, String value) {
    }

    public static void flurryLogBeginTimed(String eventID) {
    }

    public static void flurryLogEndTimed(String eventID) {
    }

    public static void apsalarEvent(String name) {
    }

    public static void apsalarEvent(String name, String key, float val) {
    }

    public InputStream openFileNative(String name) {
        return openResourceAsStream("/" + name);
    }

    // ------------------------------------------------------------------ raw resources (PLATFORM_ADAPTER, D6)
    /**
     * Directory holding the APK's res/raw files. A resource's name is its file name up to the first dot, as in
     * Android (common4444.is.idx is resource "common4444"); ids come from raw_resources.tsv (the APK's public.xml).
     */
    public static File resourceDir = null;

    /**
     * PLATFORM_ADAPTER: where raw resources come from when they are not plain files (Android: the APK's assets).
     * null = the files in resourceDir (desktop, replay harness).
     */
    public interface RawSource {
        String[] list();

        InputStream open(String fileName) throws java.io.IOException;
    }

    public static RawSource rawSource = null;
    private static java.util.HashMap<String, String> rawFiles = null;
    private static java.util.HashMap<String, Integer> rawIds = null;
    private static java.util.HashMap<Integer, String> rawNames = null;

    private static synchronized void indexResources() {
        if (rawFiles != null) return;
        rawFiles = new java.util.HashMap<String, String>();
        rawIds = new java.util.HashMap<>();
        rawNames = new java.util.HashMap<>();
        String[] fs = rawSource != null ? rawSource.list() : (resourceDir == null ? null : resourceDir.list());
        if (fs != null) {
            for (String n : fs) {
                int d = n.indexOf('.');
                rawFiles.put(d < 0 ? n : n.substring(0, d), n); // no two shipped files share a base name
            }
        }
        try (InputStream in = Host.class.getResourceAsStream("/raw_resources.tsv")) {
            if (in != null) {
                java.io.BufferedReader r = new java.io.BufferedReader(new java.io.InputStreamReader(in, "UTF-8"));
                for (String line; (line = r.readLine()) != null; ) {
                    if (line.startsWith("#") || line.isEmpty()) continue;
                    String[] p = line.split("\t");
                    rawIds.put(p[0], Integer.valueOf(p[1]));
                    rawNames.put(Integer.valueOf(p[1]), p[0]);
                }
            }
        } catch (java.io.IOException e) {
            throw new RuntimeException("raw_resources.tsv", e);
        }
    }

    /** Resources.getIdentifier(pkg + ":raw" + basename): the original passes basename with its leading "/". */
    public static int resourceId(String rawSuffix) {
        indexResources();
        if (!rawSuffix.startsWith("/")) return 0; // ":raw" + "x" is not a valid identifier: 0, as on Android
        Integer id = rawIds.get(rawSuffix.substring(1));
        return id == null ? 0 : id;
    }

    /** Resource name of a raw resource id, or null. */
    public static String resourceName(int id) {
        indexResources();
        return rawNames.get(id);
    }

    /** File name (with extension) shipped for a raw resource id, or null. */
    public static String rawFileName(int id) {
        indexResources();
        String n = rawNames.get(id);
        return n == null ? null : rawFiles.get(n);
    }

    /** Resources.openRawResource(id): the file, or null when the id is unknown. */
    public static InputStream openRawResource(int id) {
        String f = rawFileName(id);
        if (f == null) return null;
        try {
            InputStream in = rawSource != null ? rawSource.open(f) : new FileInputStream(new File(resourceDir, f));
            return new java.io.BufferedInputStream(in);
        } catch (java.io.IOException e) {
            return null;
        }
    }

    /** As shipped: lookup by name, then name + GFX_EXTENSION, then name + "_16b"; null if not found. */
    public static InputStream openResourceAsStream(String name) {
        int dot = name.indexOf(".");
        if (dot == -1) {
            dot = name.length();
        }
        String basename = name.substring(0, dot);
        int resID = resourceId(basename);
        if (resID == 0 && (resID = resourceId(basename + GFX_EXTENSION)) == 0) {
            resID = resourceId(basename + "_16b");
        }
        return openRawResource(resID); // original: openRawResource threw for id 0 and the catch returned null
    }

    /** PLATFORM_ADAPTER for Activity.openFileInput. */
    public FileInputStream openFileInput(String name) throws FileNotFoundException {
        return new FileInputStream(new File(saveDir, name));
    }

    /** PLATFORM_ADAPTER for Activity.openFileOutput (the game always passes mode 0, private). */
    public FileOutputStream openFileOutput(String name, int mode) throws FileNotFoundException {
        return new FileOutputStream(new File(saveDir, name));
    }

    public static void calibrateSensor() {
        if (!dodgyCalibratePosition) {
            cmat[0][0] = nmat[0][0];
            cmat[0][1] = nmat[1][0];
            cmat[0][2] = nmat[2][0];
            cmat[1][0] = nmat[0][1];
            cmat[1][1] = nmat[1][1];
            cmat[1][2] = nmat[2][1];
            cmat[2][0] = nmat[0][2];
            cmat[2][1] = nmat[1][2];
            cmat[2][2] = nmat[2][2];
        }
    }

    public static void calibrateSensorFlat() {
        sensorVals[0] = 0.0f;
        sensorVals[1] = 0.0f;
        sensorVals[2] = 1.0f;
        instance.getSensorMatrix(nmat, sensorVals);
        calibrateSensor();
    }

    public static void calibrateSensor30Degrees() {
        sensorVals[0] = 1.0f;
        sensorVals[1] = 0.0f;
        sensorVals[2] = 2.0f;
        instance.getSensorMatrix(nmat, sensorVals);
        calibrateSensor();
    }

    public static void calibrateSensor45Degrees() {
        sensorVals[0] = 1.0f;
        sensorVals[1] = 0.0f;
        sensorVals[2] = 1.0f;
        instance.getSensorMatrix(nmat, sensorVals);
        calibrateSensor();
    }

    private void initSensor() {
        sensorVals[0] = 0.0f;
        sensorVals[1] = 0.0f;
        sensorVals[2] = 1.0f;
        instance.getSensorMatrix(nmat, sensorVals);
        calibrateSensor();
    }

    /** As shipped. The original called this from the accelerometer listener at most every 16 ms. */
    public void updateSensor(float x, float y, float z) {
        sensorVals[0] = (cLowPassFilter * x) + (sensorVals[0] * 0.6f);
        sensorVals[1] = (cLowPassFilter * y) + (sensorVals[1] * 0.6f);
        sensorVals[2] = (cLowPassFilter * z) + (sensorVals[2] * 0.6f);
        getSensorMatrix(nmat, sensorVals);
        float vx = (nmat[0][0] * cmat[0][1]) + (nmat[0][1] * cmat[1][1]) + (nmat[0][2] * cmat[2][1]);
        float vy = (nmat[1][0] * cmat[0][1]) + (nmat[1][1] * cmat[1][1]) + (nmat[1][2] * cmat[2][1]);
        float vz = (nmat[2][0] * cmat[0][1]) + (nmat[2][1] * cmat[1][1]) + (nmat[2][2] * cmat[2][1]);
        float delta0 = (float) Math.atan2(-vx, vy);
        float delta1 = (float) Math.atan2(-vz, vy);
        if (delta0 < -3.1415927f) {
            delta0 += 6.2831855f;
        } else if (delta0 > 3.1415927f) {
            delta0 -= 6.2831855f;
        }
        if (delta1 < -3.1415927f) {
            delta1 += 6.2831855f;
        } else if (delta1 > 3.1415927f) {
            delta1 -= 6.2831855f;
        }
        sensorTilt[0] = delta0 * 0.31830987f;
        sensorTilt[1] = delta1 * 0.31830987f;
    }

    private void getSensorMatrix(float[][] m, float[] v) {
        float v0 = v[0];
        float v1 = v[1];
        float v2 = v[2];
        float h = (float) Math.sqrt((v0 * v0) + (v1 * v1) + (v2 * v2));
        float v3 = v0 / h;
        float v4 = v1 / h;
        float v5 = v2 / h;
        dodgyCalibratePosition = Math.abs(v5) < 0.475f;
        dodgyCurrentSensorPosition = Math.abs(v5) < 0.5f;
        float m01 = -v4;
        float m00 = (v5 * 1.0f) - (0.0f * v3);
        float m10 = (v3 * 0.0f) - (1.0f * m01);
        float m20 = (m01 * 0.0f) - (0.0f * v5);
        float h2 = (float) Math.sqrt((m00 * m00) + (m10 * m10) + (m20 * m20));
        float m02 = m00 / h2;
        float m11 = m10 / h2;
        float m21 = m20 / h2;
        float m03 = (m11 * v3) - (v5 * m21);
        float m12 = (m21 * m01) - (v3 * m02);
        float m22 = (m02 * v5) - (m01 * m11);
        m[0][0] = m02;
        m[0][1] = m01;
        m[0][2] = m03;
        m[1][0] = m11;
        m[1][1] = v5;
        m[1][2] = m12;
        m[2][0] = m21;
        m[2][1] = v3;
        m[2][2] = m22;
    }

    /**
     * Original type kept (com.facebook.android.Facebook, a compat stub here) so the shipped bytecode links against
     * this class unchanged. Null until initFacebook(); the service integration is dropped (COMPAT_DEBT D4).
     */
    public com.facebook.android.Facebook mFacebook = null;

    /** Original: created the Facebook session object and returned whether it was logged in. */
    public boolean initFacebook() {
        return false;
    }

    /**
     * Original: opened the Facebooker activity (login plus a button to http://www.facebook.com/grabatron, smali
     * Facebooker$1). The login service is gone (D4), so the port opens that page directly (owner request 2026-11-12, D7).
     */
    public void showFacebookLogin() {
        openURL("http://www.facebook.com/grabatron");
    }

    /** Original: posted the score to the Facebook scores API when logged in; did nothing otherwise. */
    public void publishScoreOnFb(int score) {
    }

    /** PLATFORM_ADAPTER for Activity.finish(): set when the game asks to exit; the launcher acts on it. */
    public static boolean exitRequested = false;

    public void finish() {
        exitRequested = true;
    }

    // ------------------------------------------------------------------ store (PLATFORM_ADAPTER, COMPAT_DEBT D4a)
    /**
     * Replacement for the dead Google in-app billing service. Contract of the original: tryBuyItem returns 0 when
     * the request was sent (the store then calls purchaseComplete(sku) or purchasesUpdated() later, between frames),
     * or -1 / -2 / -3 for "store too old" / "airplane mode" / "request failed".
     * null = no store: purchases fail exactly as the shipped game does with billing unavailable (the replay oracle
     * runs this way). The port's launchers install com.fgol.game.CrystalStore.
     */
    public interface Store {
        int buy(String sku);

        /** Price label for the upgrade screen's weapon button (original text "$0.99"). */
        String priceLabel(String sku);
    }

    public static Store store = null;
    private static final java.util.ArrayList<String> pendingPurchases = new java.util.ArrayList<String>();
    private static final java.util.ArrayList<String> pendingUpdates = new java.util.ArrayList<String>();

    /** Store callback "purchase complete"; delivered at the start of the next frame, like the billing observer. */
    public static void deliverPurchase(String sku) {
        pendingPurchases.add(sku);
    }

    /** Store callback "purchases updated" (cancelled / failed / restored). */
    public static void deliverPurchasesUpdated() {
        pendingUpdates.add("");
    }

    private void deliverStoreCallbacks() {
        while (!pendingPurchases.isEmpty()) {
            purchaseComplete(pendingPurchases.remove(0));
        }
        while (!pendingUpdates.isEmpty()) {
            pendingUpdates.remove(0);
            purchasesUpdated();
        }
    }

    /** Original: started the in-app billing v2 service and set billingAvailable from it. */
    protected void initBilling() {
        billingAvailable = store != null;
    }

    /** Original: BillingService.restoreTransactions(). */
    public static void restorePurchases() {
    }

    /** Original return codes: 0 request sent, -1 store app too old, -2 airplane mode, -3 request failed. */
    protected static int tryBuyItem(String sku) {
        return store == null ? -3 : store.buy(sku);
    }
}
