package com.fgol.port;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Graphics;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.controllers.Controller;
import com.badlogic.gdx.controllers.ControllerMapping;
import com.badlogic.gdx.controllers.Controllers;
import com.badlogic.gdx.graphics.Cursor;
import com.fgol.game.PcBridge;
import com.fgol.platform.graphics.fgolCanvas;
import com.fgol.platform.system.Host;

/*
 * NEW (PLATFORM_ADAPTER, COMPAT_DEBT D3c; owner decision 2026-11-11: mouse steering + gamepad + keyboard).
 * Every scheme drives the ORIGINAL inputs only: the tilt value Host.sensorTilt (what the phone's accelerometer
 * filter produced), the two fingers of fgolCanvas.pointer* and the Back / Menu key codes. No game rule changes.
 *
 * Gameplay in TILT mode (the game's "recommended" choice):
 *   mouse (scheme "claw", default since 2026-11-30) claw and weapon only, no flying (the owner flicks the mouse to
 *                           throw, so it must not also steer); scheme "steer" adds: the ship flies toward the cursor
 *   keyboard                WASD / arrows tilt at full speed (ramped), hold Shift = keyboard.slowSpeed (precision),
 *                           Space = claw, F = weapon
 *   gamepad                 left stick tilt, A or right trigger = claw (right stick swings the held claw finger
 *                           to throw), right bumper = weapon, B / Start = Back (pause)
 *   left mouse button = claw finger, right mouse button = weapon
 * Claw: hold to lower, release to let go (as on the phone). Option claw.toggle (default off since 2026-11-30): a click /
 * Space tap under cToggleTapSeconds locks the claw finger down, the next click lets go; the lock ends when the game
 * itself pulls the chain back. Gameplay ending with the claw held lifts the finger off-screen (liftClawAway).
 * Throw: the game reads the claw finger's drag speed every frame while it is held (GameLogic.refreshControlTouch ->
 * fpSwipeVel, which swings the chain and pushes the held object). Throw assist for the mouse: the cursor is captured
 * while the claw finger is down, so a flick is not cut off at the window edge; the motion is scaled by
 * mouse.throwScale; and a still mouse re-sends the finger where it is every frame, as a touch screen reports a resting
 * finger, so the swipe dies away instead of keeping the last flick's speed.
 * Weapon while the claw finger is held (TILT mode: both listen to finger 0): the claw lets go first, the weapon
 * button is touched cWeaponDelayFrames later.
 * In TOUCH mode, in menus, dialogs and the pause menu, the mouse is a plain finger (left = finger 0, right = finger 1)
 * and the gamepad drives a visible cursor (left stick or d-pad moves, A taps, B = Back).
 * The phone's tilt range is small: the game saturates at about |tilt| 0.072 (ObjPlayer.updateMovementControl clamps
 * 1.75 * tilt at 0.125); full deflection of any scheme maps to cMaxTilt.
 */
public final class PcControls extends InputAdapter {
    static final float cMaxTilt = 0.08f;
    static final float cCursorSpeed = 260f; // gamepad menu cursor, view units per second
    static final float cToggleTapSeconds = 0.25f;
    static final int cWeaponDelayFrames = 2;
    static final float cFingerLimit = 4000f; // virtual claw finger range (view units) while the cursor is captured

    // claw toggle / throw assist
    private float clock; // seconds, advanced by update() (frame-locked in test mode)
    private boolean mouseClawLocked, keyClawLocked, leftConsumed, clawSeenOut;
    private float mouseClawPressAt, keyClawPressAt;
    private float fingerVX, fingerVY; // the mouse-held claw finger, view units, unbounded while captured
    private int lastScreenX, lastScreenY;
    private boolean fingerMoved, captured;
    private int weaponWait = -1, weaponSrc;
    // one-press throw: the claw finger's swallowed first release is spent right after the press
    private int primeFinger = -1;

    private final GrabatronGame game;
    private final PcSettings s;
    private final int[] tmp = new int[2];

    // finger state as the game sees it
    private final boolean[] fingerDown = new boolean[2];
    private final int[] fingerX = new int[2], fingerY = new int[2];
    // sources holding each finger: bit 0 mouse-left, 1 mouse-right, 2 key claw, 3 key weapon, 4 pad claw, 5 pad weapon, 6 pad tap
    private final int[] holders = new int[2];

    private int mouseX, mouseY; // view units
    private boolean mouseLeft, mouseRight;
    private float keyTiltX, keyTiltY;
    private boolean keyClaw, keyWeapon;

    // gamepad
    private Controller pad;
    /**
     * Mouse steering applies only while the mouse is the device used last (2026-11-12 audit: a still cursor away
     * from the ship kept pulling it while the player steered with keys or a gamepad, the strongest source winning).
     */
    private long lastMouseMs = Long.MIN_VALUE / 2, lastOtherMs = Long.MIN_VALUE / 2;
    private long padLastUsedMs = Long.MIN_VALUE / 2;

    /** The connected gamepad if it was used in the last 30 s (rumble target), else null. */
    Controller activePad() {
        if (pad == null || !pad.isConnected()) return null;
        return System.currentTimeMillis() - padLastUsedMs < 30000L ? pad : null;
    }
    private boolean padClaw, padWeapon, padTap, padBack, padStart;
    public boolean padCursorVisible;
    public float padCursorX = 240, padCursorY = 160;
    private Cursor.SystemCursor currentCursor = null;

    public PcControls(GrabatronGame game, PcSettings settings) {
        this.game = game;
        this.s = settings;
    }

    /** Test mode only: a mouse event in view units ("" = move, "L+"/"L-"/"R+"/"R-" = button press / release). */
    void testMouse(int vx, int vy, String button) {
        float sx = game.fromViewX(vx);
        float sy = game.fromViewY(vy);
        int b = button.startsWith("R") ? Input.Buttons.RIGHT : Input.Buttons.LEFT;
        if (button.endsWith("+")) touchDown((int) sx, (int) sy, 0, b);
        else if (button.endsWith("-")) touchUp((int) sx, (int) sy, 0, b);
        else if (mouseLeft || mouseRight) touchDragged((int) sx, (int) sy, 0);
        else mouseMoved((int) sx, (int) sy);
    }

    // ------------------------------------------------------------------ helpers
    private int viewX(int screenX) { return (int) game.toViewX(screenX); }

    private int viewY(int screenY) { return (int) game.toViewY(screenY); }

    private static fgolCanvas canvas() { return fgolCanvas.instance; }

    /** Tilt-mode gameplay with a gameplay mouse scheme: left = claw finger, right = the weapon button. */
    private boolean mouseGameplay() { return !"finger".equals(s.mouseScheme) && PcBridge.inGameplay() && !PcBridge.touchControls(); }

    /** Hold finger f for the given source at (x, y); the first holder presses, later holders only move it. */
    private void hold(int f, int src, int x, int y) {
        if (canvas() == null) return;
        boolean was = holders[f] != 0;
        holders[f] |= 1 << src;
        fingerX[f] = x;
        fingerY[f] = y;
        if (!was) {
            fingerDown[f] = true;
            canvas().pointerPressed(f, x, y);
        } else {
            canvas().pointerDragged(f, x, y);
        }
    }

    private void move(int f, int src, int x, int y) {
        if (canvas() == null || (holders[f] & (1 << src)) == 0) return;
        fingerX[f] = x;
        fingerY[f] = y;
        canvas().pointerDragged(f, x, y);
    }

    private void release(int f, int src) {
        if (canvas() == null || (holders[f] & (1 << src)) == 0) return;
        holders[f] &= ~(1 << src);
        if (holders[f] == 0) {
            fingerDown[f] = false;
            canvas().pointerReleased(f, fingerX[f], fingerY[f]);
        }
    }

    private void keyCode(boolean down, int code) {
        if (canvas() == null) return;
        if (down) canvas().keyPressed(code); else canvas().keyReleased(code);
    }

    // ------------------------------------------------------------------ mouse
    private static final int CLAW_SRCS = (1 << 0) | (1 << 2) | (1 << 4); // mouse-left, key claw, pad claw

    private static boolean desktop() { return Gdx.app.getType() == com.badlogic.gdx.Application.ApplicationType.Desktop; }

    private boolean resyncMouse = true, mouseHoldsClaw;

    /** Throw assist: move the mouse-held claw finger by the mouse motion (scaled), unbounded while captured. */
    private void clawFingerMotion(int sx, int sy) {
        int cf = PcBridge.clawFinger();
        if (!resyncMouse && (holders[cf] & 1) != 0 && mouseGameplay()) {
            crossX = PcSettings.clamp(crossX + (sx - lastScreenX), 0, Gdx.graphics.getWidth() - 1);
            crossY = PcSettings.clamp(crossY + (sy - lastScreenY), 0, Gdx.graphics.getHeight() - 1);
            float kx = game.viewPerScreenX(), ky = game.viewPerScreenY();
            fingerVX = PcSettings.clamp(fingerVX + (sx - lastScreenX) * kx * s.throwScale, -cFingerLimit, cFingerLimit);
            fingerVY = PcSettings.clamp(fingerVY + (sy - lastScreenY) * ky * s.throwScale, -cFingerLimit, cFingerLimit);
            move(cf, 0, Math.round(fingerVX), Math.round(fingerVY));
            fingerMoved = true;
        }
        resyncMouse = false;
        lastScreenX = sx;
        lastScreenY = sy;
    }

    @Override
    public boolean mouseMoved(int screenX, int screenY) {
        mouseX = viewX(screenX);
        lastMouseMs = System.currentTimeMillis();
        mouseY = viewY(screenY);
        padCursorVisible = false;
        if (desktop()) clawFingerMotion(screenX, screenY); // a locked claw follows the mouse without a button held
        return true;
    }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        mouseX = viewX(screenX);
        lastMouseMs = System.currentTimeMillis();
        mouseY = viewY(screenY);
        padCursorVisible = false;
        if (!desktop()) {
            if (pointer < 2) hold(pointer, 0, mouseX, mouseY); // real touch screen: fingers as they are
            return true;
        }
        if (button == Input.Buttons.LEFT) {
            mouseLeft = true;
            if (!mouseGameplay()) {
                hold(0, 0, mouseX, mouseY);
            } else if (mouseClawLocked) {
                // second click of the toggle: let go (the release is the throw)
                mouseClawLocked = false;
                leftConsumed = true;
                release(0, 0);
                release(1, 0);
            } else {
                fingerVX = mouseX;
                fingerVY = mouseY;
                crossX = screenX;
                crossY = screenY;
                lastScreenX = screenX;
                lastScreenY = screenY;
                resyncMouse = false;
                mouseClawPressAt = clock;
                mouseHoldsClaw = true;
                hold(PcBridge.clawFinger(), 0, mouseX, mouseY);
            }
        } else if (button == Input.Buttons.RIGHT) {
            mouseRight = true;
            if (mouseGameplay()) {
                pressWeapon(1);
            } else {
                hold(1, 1, mouseX, mouseY);
            }
        }
        return true;
    }

    @Override
    public boolean touchDragged(int screenX, int screenY, int pointer) {
        mouseX = viewX(screenX);
        lastMouseMs = System.currentTimeMillis();
        mouseY = viewY(screenY);
        if (!desktop()) {
            if (pointer < 2) move(pointer, 0, mouseX, mouseY);
            return true;
        }
        if (mouseGameplay()) {
            clawFingerMotion(screenX, screenY);
            return true;
        }
        for (int f = 0; f < 2; f++) {
            move(f, 0, mouseX, mouseY);
            if ((holders[f] & 2) != 0) move(f, 1, mouseX, mouseY);
        }
        return true;
    }

    @Override
    public boolean touchUp(int screenX, int screenY, int pointer, int button) {
        mouseX = viewX(screenX);
        lastMouseMs = System.currentTimeMillis();
        mouseY = viewY(screenY);
        if (!desktop()) {
            if (pointer < 2) release(pointer, 0);
            return true;
        }
        if (button == Input.Buttons.LEFT) {
            mouseLeft = false;
            if (leftConsumed) {
                leftConsumed = false;
            } else if (s.clawToggle && mouseGameplay() && (holders[PcBridge.clawFinger()] & 1) != 0
                    && clock - mouseClawPressAt < cToggleTapSeconds) {
                mouseClawLocked = true; // a short click locks the claw down
            } else {
                release(0, 0);
                release(1, 0);
            }
        } else if (button == Input.Buttons.RIGHT) {
            mouseRight = false;
            releaseWeapon(1);
        }
        return true;
    }

    /** Let go of the claw finger for every source (mouse, Space, gamepad) and end any toggle lock. */
    /**
     * Gameplay ended (crash, pause, dialog) while a claw was held: lift the claw finger OFF the screen. Released where
     * it was, it is a tap on whatever opened: on a crash that is the "Extra Life: N crystals" box, which buys a life
     * on any release inside it (ExtraLifeScreen.process), so every crash with the claw down respawned the player and
     * spent crystals (owner report 2026-11-30). A deliberate click on the box is a new press and still works.
     */
    private void liftClawAway() {
        boolean any = mouseHoldsClaw || keyClaw || padClaw || mouseClawLocked || keyClawLocked;
        if (!any) return;
        for (int f = 0; f < 2; f++) {
            if ((holders[f] & CLAW_SRCS) != 0 && (holders[f] & ~CLAW_SRCS) == 0) {
                fingerX[f] = -10000;
                fingerY[f] = -10000;
            }
        }
        releaseClaw();
        mouseHoldsClaw = false;
        keyClaw = false;
        padClaw = false;
        leftConsumed = mouseLeft; // the button still down: its release must not act on the new screen either
    }

    private void releaseClaw() {
        mouseClawLocked = false;
        keyClawLocked = false;
        for (int f = 0; f < 2; f++) {
            release(f, 0);
            release(f, 2);
            release(f, 4);
        }
    }

    /**
     * Weapon: touch the game's own weapon button with the finger it listens to. If the claw holds that finger (TILT
     * mode, and TOUCH mode's finger 1), the claw lets go first and the button is touched a moment later.
     */
    private void pressWeapon(int src) {
        if (!PcBridge.inGameplay() || !PcBridge.weaponAvailable()) return;
        int f = PcBridge.weaponFinger();
        if (holders[f] != 0) {
            if ((holders[f] & ~CLAW_SRCS) == 0) {
                releaseClaw();
                weaponWait = cWeaponDelayFrames;
                weaponSrc = src;
            }
            return;
        }
        PcBridge.weaponButtonCentre(tmp);
        hold(f, src, tmp[0], tmp[1]);
    }

    private void releaseWeapon(int src) {
        if (weaponSrc == src) weaponWait = -1;
        release(0, src);
        release(1, src);
    }

    private boolean weaponHeld(int src) {
        return src == 1 ? mouseRight : src == 3 ? keyWeapon : padWeapon;
    }

    // ------------------------------------------------------------------ keyboard
    private boolean keyClawConsumed;

    @Override
    public boolean keyDown(int k) {
        if (PcSettings.contains(s.keyFullscreen, k) || (k == Input.Keys.ENTER && (Gdx.input.isKeyPressed(Input.Keys.ALT_LEFT) || Gdx.input.isKeyPressed(Input.Keys.ALT_RIGHT)))) {
            toggleFullscreen();
            return true;
        }
        if (PcSettings.contains(s.keyBack, k)) { keyCode(true, 65536); return true; }
        if (PcSettings.contains(s.keyMenu, k)) { keyCode(true, 32768); return true; }
        if (k == Input.Keys.ENTER) { keyCode(true, 16); return true; }
        // debug keys (debug.keys=true in controls.properties; off by default): pickups dropped at the ship
        if (s.debugKeys && PcBridge.inGameplay()) {
            if (k == Input.Keys.F5) { com.fgol.game.DebugBridge.dropPowerUp(false); return true; }
            if (k == Input.Keys.F6) { com.fgol.game.DebugBridge.dropPowerUp(true); return true; }
            if (k == Input.Keys.F7) { com.fgol.game.DebugBridge.dropCrystal(2); return true; }
        }
        if (s.debugKeys) {
            if (k == Input.Keys.F8) { // HD textures on / off live (does not change graphics.properties)
                com.fgol.platform.display.HdTextures.enabled = !com.fgol.platform.display.HdTextures.enabled;
                System.out.println("debug: HD " + (com.fgol.platform.display.HdTextures.enabled ? "on" : "off"));
                return true;
            }
            if (k == Input.Keys.F9) { game.snapshotRequested = true; return true; } // DebugSnapshot after this frame
            if (k == Input.Keys.F10) { // frame-rate readout on / off (FrameMonitor, COMPAT_DEBT D12)
                com.fgol.platform.system.FrameMonitor.showOverlay = !com.fgol.platform.system.FrameMonitor.showOverlay;
                return true;
            }
        }
        if (PcSettings.contains(s.keyClaw, k) && PcBridge.inGameplay()) {
            keyClaw = true;
            if (keyClawLocked) {
                keyClawLocked = false;
                keyClawConsumed = true;
                release(0, 2);
                release(1, 2);
            } else {
                keyClawPressAt = clock;
                PcBridge.playerScreenPos(tmp);
                hold(PcBridge.clawFinger(), 2, tmp[0], tmp[1]);
            }
            return true;
        }
        if (PcSettings.contains(s.keyWeapon, k)) { keyWeapon = true; pressWeapon(3); return true; }
        // arrows also send the original d-pad codes (used by scrolling text screens)
        if (k == Input.Keys.UP) keyCode(true, 1);
        if (k == Input.Keys.LEFT) keyCode(true, 2);
        if (k == Input.Keys.RIGHT) keyCode(true, 4);
        if (k == Input.Keys.DOWN) keyCode(true, 8);
        return false;
    }

    @Override
    public boolean keyUp(int k) {
        if (PcSettings.contains(s.keyBack, k)) { keyCode(false, 65536); return true; }
        if (PcSettings.contains(s.keyMenu, k)) { keyCode(false, 32768); return true; }
        if (k == Input.Keys.ENTER) { keyCode(false, 16); return true; }
        if (PcSettings.contains(s.keyClaw, k)) {
            keyClaw = false;
            if (keyClawConsumed) {
                keyClawConsumed = false;
            } else if (s.clawToggle && (holders[0] & 4 | holders[1] & 4) != 0 && clock - keyClawPressAt < cToggleTapSeconds) {
                keyClawLocked = true; // a short tap locks the claw down
            } else {
                release(0, 2);
                release(1, 2);
            }
            return true;
        }
        if (PcSettings.contains(s.keyWeapon, k)) { keyWeapon = false; releaseWeapon(3); return true; }
        if (k == Input.Keys.UP) keyCode(false, 1);
        if (k == Input.Keys.LEFT) keyCode(false, 2);
        if (k == Input.Keys.RIGHT) keyCode(false, 4);
        if (k == Input.Keys.DOWN) keyCode(false, 8);
        return false;
    }

    /** Test mode only (DEBUG_ONLY): keys a tape holds down ("pckey" events), seen by the per-frame polling. */
    final java.util.Set<Integer> testKeys = new java.util.HashSet<Integer>();
    /** Test mode only (DEBUG_ONLY): the tape's fixed frame time in seconds, so ramps match normal play. */
    float testDt = -1;

    private boolean anyKey(int[] keys) {
        for (int k : keys) if (Gdx.input.isKeyPressed(k) || testKeys.contains(k)) return true;
        return false;
    }

    private void toggleFullscreen() {
        if (GrabatronGame.windowToggle != null) { // desktop launcher: windowed fullscreen <-> window, remembered
            GrabatronGame.windowToggle.run();
            return;
        }
        if (Gdx.graphics.isFullscreen()) {
            Gdx.graphics.setWindowedMode(960, 640);
        } else {
            Graphics.DisplayMode m = Gdx.graphics.getDisplayMode();
            Gdx.graphics.setFullscreenMode(m);
        }
    }

    // ------------------------------------------------------------------ per frame
    /** Called once per frame before the game's own frame. */
    public void update() {
        float dt = Math.min(testDt > 0 ? testDt : Gdx.graphics.getDeltaTime(), 0.1f);
        clock += dt;
        boolean play = PcBridge.inGameplay();
        boolean tiltMode = play && !PcBridge.touchControls();
        if (!play) liftClawAway(); // before anything else can release the claw finger onto a new screen

        // keyboard tilt (ramped)
        float kx = 0, ky = 0;
        if (anyKey(s.keyLeft)) kx -= 1;
        if (anyKey(s.keyRight)) kx += 1;
        if (anyKey(s.keyUp)) ky += 1;
        if (anyKey(s.keyDown)) ky -= 1;
        // walk speed by default, full speed while the fast key (Shift) is held; diagonals are not faster
        float klen = (float) Math.sqrt(kx * kx + ky * ky);
        float kspeed = anyKey(s.keySlow) ? s.slowSpeed : 1f;
        if (klen > 0) { kx = kx / klen * kspeed; ky = ky / klen * kspeed; }
        float step = dt / s.keyRamp;
        keyTiltX = approach(keyTiltX, kx, step);
        keyTiltY = approach(keyTiltY, ky, step);

        // gamepad
        float px = 0, py = 0, rx = 0, ry = 0;
        boolean padA = false, padB = false, padRB = false, padRT = false, padStartNow = false;
        pad = Controllers.getCurrent();
        if (pad != null && pad.isConnected()) {
            ControllerMapping m = pad.getMapping();
            px = dz(pad.getAxis(m.axisLeftX));
            py = -dz(pad.getAxis(m.axisLeftY));
            rx = dz(pad.getAxis(m.axisRightX));
            ry = dz(pad.getAxis(m.axisRightY));
            if (pad.getButton(m.buttonDpadLeft)) px = -1;
            if (pad.getButton(m.buttonDpadRight)) px = 1;
            if (pad.getButton(m.buttonDpadUp)) py = 1;
            if (pad.getButton(m.buttonDpadDown)) py = -1;
            padA = pad.getButton(m.buttonA);
            padB = pad.getButton(m.buttonB);
            padRB = pad.getButton(m.buttonR1);
            padRT = pad.getButton(m.buttonR2);
            padStartNow = pad.getButton(m.buttonStart);
            if (px != 0 || py != 0 || padA || padB) padCursorVisible = !play || PcBridge.touchControls();
            if (px != 0 || py != 0 || rx != 0 || ry != 0 || padA || padB || padRB || padRT || padStartNow) {
                padLastUsedMs = System.currentTimeMillis();
            }
        }
        if (padB != padBack) { padBack = padB; keyCode(padB, 65536); }
        if (padStartNow != padStart) { padStart = padStartNow; keyCode(padStartNow, 65536); }

        // tilt: the strongest source wins, so schemes can be mixed
        if (Math.abs(keyTiltX) > 0.01f || Math.abs(keyTiltY) > 0.01f || px != 0 || py != 0 || padA || padRT || padRB) {
            lastOtherMs = System.currentTimeMillis();
        }
        float tx = 0, ty = 0;
        if (tiltMode) {
            if ("steer".equals(s.mouseScheme) && !padCursorVisible && lastMouseMs >= lastOtherMs) {
                PcBridge.playerScreenPos(tmp);
                float dx = (mouseX - tmp[0]) / s.steerRadius, dy = (tmp[1] - mouseY) / s.steerRadius;
                float len = (float) Math.sqrt(dx * dx + dy * dy);
                if (len > 0.08f) { // small dead zone around the ship
                    if (len > 1) { dx /= len; dy /= len; }
                    tx = dx;
                    ty = dy;
                }
            }
            if (Math.abs(keyTiltX) > Math.abs(tx)) tx = keyTiltX;
            if (Math.abs(keyTiltY) > Math.abs(ty)) ty = keyTiltY;
            if (Math.abs(px) > Math.abs(tx)) tx = px;
            if (Math.abs(py) > Math.abs(ty)) ty = py;
            if (s.invertY) ty = -ty;
        }
        Host.sensorTilt[0] = PcSettings.clamp(tx, -1, 1) * cMaxTilt * s.sensitivity;
        Host.sensorTilt[1] = PcSettings.clamp(ty, -1, 1) * cMaxTilt * s.sensitivity;

        // gamepad claw / weapon in gameplay, cursor taps elsewhere
        if (play && !padCursorVisible) {
            boolean claw = padA || padRT;
            int cf = PcBridge.clawFinger();
            if (claw && !padClaw) {
                PcBridge.playerScreenPos(tmp);
                hold(cf, 4, tmp[0], tmp[1]);
            } else if (claw) {
                // the right stick swings the held claw finger: a fast swing is the phone's swipe-to-throw
                PcBridge.playerScreenPos(tmp);
                move(cf, 4, tmp[0] + (int) (rx * 60), tmp[1] + (int) (ry * 60));
            } else if (padClaw) {
                release(0, 4);
                release(1, 4);
            }
            padClaw = claw;
            if (padRB && !padWeapon) pressWeapon(5);
            if (!padRB && padWeapon) releaseWeapon(5);
            padWeapon = padRB;
        } else {
            if (padClaw) { release(0, 4); release(1, 4); padClaw = false; }
            if (padWeapon) { releaseWeapon(5); padWeapon = false; }
            if (padCursorVisible) {
                padCursorX = PcSettings.clamp(padCursorX + px * cCursorSpeed * dt, 0, game.getViewWidth() - 1);
                padCursorY = PcSettings.clamp(padCursorY - py * cCursorSpeed * dt, 0, game.getViewHeight() - 1);
                if (padA && !padTap) hold(0, 6, (int) padCursorX, (int) padCursorY);
                else if (padA) move(0, 6, (int) padCursorX, (int) padCursorY);
                else if (padTap) release(0, 6);
                padTap = padA;
            }
        }

        // keyboard claw: a still finger held where it went down (it does not follow the ship; no swipe)
        if (keyClaw && !play) { keyClaw = false; release(0, 2); release(1, 2); }

        // claw toggle: no lock outside gameplay; the lock ends when the game itself pulls the chain back
        int cf = PcBridge.clawFinger();
        if (!play) {
            if (mouseClawLocked || keyClawLocked) releaseClaw();
            if (mouseHoldsClaw) { release(0, 0); release(1, 0); } // a gameplay claw finger is not a menu finger
        }
        if ((holders[0] & 1) == 0 && (holders[1] & 1) == 0) mouseHoldsClaw = false;
        if ((holders[cf] & CLAW_SRCS) == 0) {
            clawSeenOut = false;
        } else if (play) {
            if (PcBridge.clawOut()) clawSeenOut = true;
            else if (clawSeenOut && PcBridge.clawRetracting() && (mouseClawLocked || keyClawLocked)) releaseClaw();
        }

        // One-press throw (owner requests 2026-11-30 / 2026-12-01): TILT mode ignores the first claw release after the
        // claw leaves the ship (ObjPlayer.firstRelease), so on the phone a grabbed object stays held when the finger
        // lifts and a second tap (with a swipe) throws it, while a quick tap drops the claw all the way and the game's
        // auto-retract brings it back ~0.5 s later. On PC the ignored release is spent only when the claw GRABS
        // something while the button is still held: the finger lifts for one frame (the release the game swallows, so
        // the object stays held) and touches again, and the player's own release then drops / throws it. Taps and
        // empty holds behave as on the phone. Input only; the game rule is unchanged.
        if (canvas() != null) {
            int cf2 = PcBridge.clawFinger();
            if (primeFinger >= 0) {
                // second frame: touch again, unless the player let go meanwhile (then their release already happened)
                if (play && (holders[primeFinger] & CLAW_SRCS) != 0) {
                    canvas().pointerPressed(primeFinger, fingerX[primeFinger], fingerY[primeFinger]);
                }
                primeFinger = -1;
            } else if (s.singleReleaseThrow && play && !PcBridge.touchControls() && (holders[cf2] & CLAW_SRCS) != 0
                    && PcBridge.clawHolding() && PcBridge.firstReleasePending()) {
                canvas().pointerReleased(cf2, fingerX[cf2], fingerY[cf2]); // swallowed by the game: the object stays held
                primeFinger = cf2;
            }
        }

        // weapon queued behind a claw that had to let go first
        if (weaponWait > 0) {
            weaponWait--;
        } else if (weaponWait == 0) {
            weaponWait = -1;
            if (weaponHeld(weaponSrc)) pressWeapon(weaponSrc);
        }

        // throw assist: a still mouse re-sends the held claw finger where it is (a resting finger on a touch screen)
        boolean mouseClaw = play && mouseGameplay() && (holders[cf] & 1) != 0;
        if (mouseClaw && !fingerMoved) move(cf, 0, Math.round(fingerVX), Math.round(fingerVY));
        fingerMoved = false;
        // ... and the cursor is captured while the mouse holds the claw, so a flick is not cut off at the window edge
        boolean wantCapture = mouseClaw && desktop() && !"steer".equals(s.mouseScheme) && testDt <= 0;
        if (wantCapture != captured) {
            Gdx.input.setCursorCatched(wantCapture);
            if (!wantCapture) Gdx.input.setCursorPosition(Math.round(crossX), Math.round(crossY)); // no jump on release
            captured = wantCapture;
            resyncMouse = true;
        }
        // the system hides a captured cursor: the game draws the crosshair itself meanwhile (GrabatronGame.render);
        // in test mode the cursor is never captured, so it is drawn whenever the mouse holds the claw (screenshots)
        softCross = mouseClaw && desktop() && (captured || testDt > 0);

        // cursor: a large, high-contrast crosshair while the mouse works the claw in gameplay (owner request 2026-12-01:
        // the system crosshair was thin and black, lost on the dark sky and the desert); the arrow elsewhere
        boolean wantCross = mouseGameplay();
        if (desktop() && (currentCursor == null || wantCross != crossShown)) {
            if (wantCross && crosshair() != null) {
                Gdx.graphics.setCursor(crosshair);
            } else {
                Gdx.graphics.setSystemCursor(Cursor.SystemCursor.Arrow);
            }
            crossShown = wantCross;
            currentCursor = Cursor.SystemCursor.Arrow; // marks "set at least once"
        }
    }

    private Cursor crosshair;
    private boolean crossShown, crosshairFailed;

    // drawn crosshair while the cursor is captured (claw held): position in window coordinates (logical, y down)
    private float crossX, crossY;
    private boolean softCross;

    /** True while the game must draw the crosshair itself (the cursor is captured while the claw is held). */
    public boolean softCrosshair() { return softCross; }

    public float crosshairX() { return crossX; }

    public float crosshairY() { return crossY; }

    static final int cCrossSize = 64, cCrossHot = 32;

    /** 64x64 crosshair: lime lines and ring with a black outline (visible on sky, desert and dark scenes), centre dot. */
    static com.badlogic.gdx.graphics.Pixmap crosshairPixmap() {
        final int n = cCrossSize, c = cCrossHot;
        com.badlogic.gdx.graphics.Pixmap pm = new com.badlogic.gdx.graphics.Pixmap(n, n, com.badlogic.gdx.graphics.Pixmap.Format.RGBA8888);
        pm.setBlending(com.badlogic.gdx.graphics.Pixmap.Blending.None);
        pm.setColor(0, 0, 0, 0);
        pm.fill();
        for (int pass = 0; pass < 2; pass++) {
            boolean outline = pass == 0;
            int grow = outline ? 2 : 0; // black outline 2 px around the coloured shape
            if (outline) pm.setColor(0f, 0f, 0f, 1f); else pm.setColor(0.45f, 1f, 0.1f, 1f); // lime
            int half = 2 + grow; // line thickness 4 px (outline 8)
            // four arms with a gap in the middle (the target stays visible)
            pm.fillRectangle(c - 30 - grow, c - half, 20 + 2 * grow, 2 * half);
            pm.fillRectangle(c + 10 - grow, c - half, 20 + 2 * grow, 2 * half);
            pm.fillRectangle(c - half, c - 30 - grow, 2 * half, 20 + 2 * grow);
            pm.fillRectangle(c - half, c + 10 - grow, 2 * half, 20 + 2 * grow);
            // ring
            for (int r = 13 - grow; r <= 15 + grow; r++) pm.drawCircle(c, c, r);
            // centre dot
            pm.fillCircle(c, c, 2 + grow);
        }
        return pm;
    }

    private Cursor crosshair() {
        if (crosshair != null || crosshairFailed) return crosshair;
        try {
            com.badlogic.gdx.graphics.Pixmap pm = crosshairPixmap();
            crosshair = Gdx.graphics.newCursor(pm, cCrossHot, cCrossHot);
            pm.dispose();
        } catch (Throwable t) {
            crosshairFailed = true; // fall back to the system crosshair
            System.err.println("custom crosshair: " + t);
            try { Gdx.graphics.setSystemCursor(Cursor.SystemCursor.Crosshair); } catch (Throwable ignored) { }
        }
        return crosshair;
    }

    private float dz(float v) {
        float a = Math.abs(v);
        if (a < s.deadzone) return 0;
        return Math.signum(v) * (a - s.deadzone) / (1 - s.deadzone);
    }

    private static float approach(float v, float target, float step) {
        if (v < target) return Math.min(target, v + step);
        if (v > target) return Math.max(target, v - step);
        return v;
    }
}
