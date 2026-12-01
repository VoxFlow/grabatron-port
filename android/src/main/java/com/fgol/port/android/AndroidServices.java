package com.fgol.port.android;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import com.fgol.platform.system.Host;
import com.fgol.port.LinkPolicy;

/*
 * NEW (PLATFORM_ADAPTER, COMPAT_DEBT D7). The original Host's Vibrator and ACTION_VIEW intents.
 *   vibrate: Vibrator.vibrate(ms) as shipped (VibrationEffect one-shot at default amplitude on API 26+).
 *   openURL: LinkPolicy.forAndroid (allow-list; market:// kept for the Play app), ACTION_VIEW on the UI thread; a
 *            market:// link without a store app falls back to the Play web page.
 */
final class AndroidServices implements Host.Services {
    private final Activity activity;
    private final Vibrator vibrator;

    AndroidServices(Activity activity) {
        this.activity = activity;
        this.vibrator = (Vibrator) activity.getSystemService(Context.VIBRATOR_SERVICE);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void vibrate(int durationMs) {
        com.fgol.platform.system.Perf.log("VIBRATE " + durationMs + " ms (vibrator " + (vibrator == null ? "none" : vibrator.hasVibrator() ? "present" : "absent") + ")");
        if (vibrator == null || durationMs <= 0 || !vibrator.hasVibrator()) return;
        if (Build.VERSION.SDK_INT >= 26) {
            vibrator.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE));
        } else {
            vibrator.vibrate(durationMs);
        }
    }

    @Override
    public void openURL(final String url) {
        final String u = LinkPolicy.forAndroid(url);
        if (u == null) {
            android.util.Log.i("Grabatron", "link not opened (not on the port's allow-list): " + url);
            return;
        }
        activity.runOnUiThread(new Runnable() {
            public void run() {
                if (!view(u) && u.startsWith("market://")) view(LinkPolicy.forDesktop(u));
            }
        });
    }

    private boolean view(String u) {
        if (u == null) return false;
        try {
            activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(u)));
            return true;
        } catch (ActivityNotFoundException e) {
            return false;
        }
    }
}
