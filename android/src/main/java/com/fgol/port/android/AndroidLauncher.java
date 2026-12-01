package com.fgol.port.android;

import android.content.res.AssetManager;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.Display;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.backends.android.AndroidApplication;
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration;
import com.fgol.platform.system.GdxSoundBackend;
import com.fgol.platform.system.Host;
import com.fgol.port.GrabatronGame;
import java.io.IOException;
import java.io.InputStream;

/*
 * NEW (PLATFORM_ADAPTER, COMPAT_DEBT D3d). The Android launcher: what the original Activity (com.fgol.platform.system
 * .Host extends Activity, Recovered\jadx_noconst_1.5.5) did around the game, on top of libGDX's AndroidApplication.
 *   onCreate : checkCrapDevice() (defaultOrientation for landscape-native devices, crapDevice for <= 320 px high)
 *   onResume : accelerometer listener registered at SENSOR_DELAY_GAME; onPause unregisters it
 *   sensor   : at most every 16 ms, Host.updateSensor(values) (the game's own filter and calibration maths)
 *   focus    : onWindowFocusChanged sets Host.hasFocus (the game skips frames without focus)
 *   keys     : Back, d-pad, centre, Menu as the original onKeyDown / onKeyUp (AndroidTouchInput)
 *   touch    : first two pointers, scaled to the 320-high view (AndroidTouchInput)
 * Raw resources come from the APK's assets/raw (copied from the original APK's res/raw at build time).
 * libGDX's accelerometer is off: it remaps axes on landscape-native devices, which the game already does itself.
 */
public class AndroidLauncher extends AndroidApplication {
    private SensorManager sensors;
    private final SensorEventListener tilt = new SensorEventListener() {
        long lastUpdate = 0;

        @Override
        public void onSensorChanged(SensorEvent event) {
            long t = System.currentTimeMillis();
            if (t - lastUpdate >= 16 && Host.instance != null) {
                Host.instance.updateSensor(event.values[0], event.values[1], event.values[2]);
                lastUpdate = t;
            }
        }

        @Override
        public void onAccuracyChanged(Sensor sensor, int accuracy) {
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        checkCrapDevice();
        final AssetManager assets = getAssets();
        Host.rawSource = new Host.RawSource() {
            public String[] list() {
                try {
                    return assets.list("raw");
                } catch (IOException e) {
                    return new String[0];
                }
            }

            public InputStream open(String fileName) throws IOException {
                return assets.open("raw/" + fileName);
            }
        };
        GdxSoundBackend.internalRawDir = "raw";
        GdxSoundBackend.loadsPerFrame = 1000; // SoundPool.load is asynchronous: hand every sound over at once, as the original
        GdxSoundBackend.linearPan = true;     // libGDX Android's pan law: SoundPool gets the original's L / R exactly
        // HD mode data (COMPAT_DEBT D5): APK assets/hd; on/off from graphics.properties in the save folder
        com.fgol.platform.display.HdTextures.source = new Host.RawSource() {
            public String[] list() {
                try {
                    return assets.list("hd");
                } catch (IOException e) {
                    return new String[0];
                }
            }

            public InputStream open(String fileName) throws IOException {
                return assets.open("hd/" + fileName);
            }
        };
        Host.services = new AndroidServices(this);
        sensors = (SensorManager) getSystemService(SENSOR_SERVICE);

        AndroidApplicationConfiguration config = new AndroidApplicationConfiguration();
        config.useAccelerometer = false;
        config.useCompass = false;
        config.useGyroscope = false;
        config.useImmersiveMode = true;
        // owner decision 2026-11-12: draw over the camera cutout (notch) too; the view widens to the whole screen as the
        // original's onSurfaceChanged rule does for any surface size (the 2012 original ran on phones without cutouts)
        config.renderUnderCutout = true;
        config.useWakelock = true; // the original held a wake lock
        config.maxSimultaneousSounds = 16; // the game's own 8-stream model sits on top (GdxSoundBackend)
        GrabatronGame game = new GrabatronGame(null, getFilesDir()); // saves where Activity.openFileOutput put them
        game.platformInput = new AndroidTouchInput(game);
        initialize(game, config);
        requestHighestRefresh();
        Gdx.input.setCatchKey(Input.Keys.BACK, true);
        Gdx.input.setCatchKey(Input.Keys.MENU, true);
    }

    /**
     * COMPAT_DEBT D12 (owner rule 2026-12-01: run at the display's refresh rate): ask for the display mode with the highest
     * refresh rate at the current resolution (Android 6+). Without it many phones hold an app at 60 Hz. The system may still
     * lower it (battery saver, heat); FrameMonitor logs what was actually delivered.
     */
    private void requestHighestRefresh() {
        if (android.os.Build.VERSION.SDK_INT < 23) return;
        try {
            Display d = getWindowManager().getDefaultDisplay();
            Display.Mode cur = d.getMode(), best = cur;
            for (Display.Mode m : d.getSupportedModes()) {
                if (m.getPhysicalWidth() == cur.getPhysicalWidth() && m.getPhysicalHeight() == cur.getPhysicalHeight()
                        && m.getRefreshRate() > best.getRefreshRate()) {
                    best = m;
                }
            }
            android.view.WindowManager.LayoutParams lp = getWindow().getAttributes();
            lp.preferredDisplayModeId = best.getModeId();
            getWindow().setAttributes(lp);
            System.out.println("pacing: display mode " + best.getPhysicalWidth() + "x" + best.getPhysicalHeight() + " @ " + best.getRefreshRate() + " Hz requested");
        } catch (Exception e) {
            System.err.println("pacing: display mode request failed: " + e);
        }
    }

    /** As shipped (Host.checkCrapDevice): the API >= 8 branch. */
    @SuppressWarnings("deprecation")
    private void checkCrapDevice() {
        Display d = getWindowManager().getDefaultDisplay();
        DisplayMetrics metrics = new DisplayMetrics();
        d.getMetrics(metrics);
        int rotation = d.getRotation();
        if (rotation == 0 || rotation == 2) {
            Host.defaultOrientation = metrics.widthPixels > metrics.heightPixels ? 0 : 1;
        }
        Host.crapDevice = metrics.heightPixels <= 320;
    }

    @Override
    protected void onResume() {
        super.onResume();
        Sensor acc = sensors == null ? null : sensors.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        if (acc != null) sensors.registerListener(tilt, acc, SensorManager.SENSOR_DELAY_GAME);
    }

    @Override
    protected void onPause() {
        if (sensors != null) sensors.unregisterListener(tilt);
        super.onPause();
    }

    /**
     * As shipped (Host.onDestroy: super.onDestroy(); System.exit(0)): every launch starts with fresh statics. Without it
     * an Exit from the menu left Host.exitRequested (and FrontEnd / GameScreen / SoundBank "loaded" flags) set in the
     * still-living process, so a relaunch closed again on its first frame (2026-11-12 audit).
     */
    @Override
    protected void onDestroy() {
        super.onDestroy();
        System.exit(0);
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        Host.hasFocus = hasFocus;
    }
}
