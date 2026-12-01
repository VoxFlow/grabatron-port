package com.fgol.port;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.controllers.Controller;
import com.fgol.platform.system.Host;

/*
 * NEW (PLATFORM_ADAPTER, COMPAT_DEBT D7). PC stand-ins for the phone's vibrator and browser intents.
 *   vibrate: rumbles the gamepad the player is using (any pad input in the last 30 s), for the game's own duration,
 *            at gamepad.rumbleStrength. The game's own Vibration option still decides whether it asks at all
 *            (FrontEnd.vibrate). Mouse / keyboard players get nothing, as there is nothing to shake.
 *   openURL: LinkPolicy.forDesktop, then the system browser (Gdx.net.openURI).
 * Both are called on the render thread from the game's frame.
 */
final class PcServices implements Host.Services {
    private final PcControls controls;
    private final PcSettings settings;

    PcServices(PcControls controls, PcSettings settings) {
        this.controls = controls;
        this.settings = settings;
    }

    @Override
    public void vibrate(int durationMs) {
        if (!settings.rumble || durationMs <= 0) return;
        Controller p = controls.activePad();
        if (p == null || !p.canVibrate()) return;
        p.startVibration(durationMs, settings.rumbleStrength);
    }

    @Override
    public void openURL(String url) {
        String u = LinkPolicy.forDesktop(url);
        if (u == null) {
            Gdx.app.log("Grabatron", "link not opened (not on the port's allow-list): " + url);
            return;
        }
        if (!Gdx.net.openURI(u)) Gdx.app.log("Grabatron", "could not open the browser for " + u);
    }
}
