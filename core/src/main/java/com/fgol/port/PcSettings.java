package com.fgol.port;

import com.badlogic.gdx.Input;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/*
 * NEW (PLATFORM_ADAPTER). PC control settings in <saves>/controls.properties, written with defaults on first start.
 * Edit the file to change sensitivity, inversion, the mouse scheme or key bindings (libGDX key names, comma-separated,
 * e.g. key.claw=SPACE,C; Enter, the arrows and Alt+Enter are fixed and win over bindings). Not part of the original game.
 */
public final class PcSettings {
    /**
     * "claw" (default, 2026-11-30 owner decision): in tilt-mode gameplay the mouse only works the claw (left: hold to
     * lower at the cursor, flick and release to throw) and the weapon (right); the keyboard or gamepad flies.
     * "steer": as "claw", plus the ship flies toward the cursor. "finger": the mouse is only a finger, as on a phone.
     */
    public String mouseScheme = "claw";
    /** Keyboard flying speed while the slow key (Shift) is held, as a fraction of full speed (0.1 .. 1). */
    public float slowSpeed = 0.4f;
    /**
     * Claw toggle (default off: owner decision 2026-11-30, reversed the same day; hold to lower, release to let go, as
     * on the phone). When on: a click (or a Space tap) shorter than 0.25 s locks the claw down and the next click lets go.
     */
    public boolean clawToggle = false;
    /**
     * One hold-and-release throws (default on, owner request 2026-11-30). false = as on the phone: TILT mode ignores the
     * first release after the claw goes down, so a grabbed object stays held until a second press and release.
     */
    public boolean singleReleaseThrow = true;
    /**
     * Debug keys (off by default): in gameplay F5 blue shield power-up, F6 ultimate power-up, F7 blue crystal; anywhere
     * F8 HD textures on / off live, F9 snapshot of the frame (screenshot + draw list) to <saves>/debug.
     */
    public boolean debugKeys = false;
    /** Throw assist: multiplies mouse motion fed to the held claw finger (the game's swipe), for mouse speed / DPI. */
    public float throwScale = 1.0f;
    /** Seconds the keyboard takes to reach the target speed. */
    public float keyRamp = 0.15f;
    /** Multiplies every tilt the schemes produce (0.2 .. 3). */
    public float sensitivity = 1.0f;
    public boolean invertY = false;
    /** Gamepad stick dead zone (0 .. 0.9). */
    public float deadzone = 0.2f;
    /** Mouse steering: cursor distance from the ship (view units) that gives full speed. */
    public float steerRadius = 70f;
    /** Gamepad rumble where the phone vibrated (the game's own Vibration option must be on too). */
    public boolean rumble = true;
    /** Rumble motor strength (0.1 .. 1). */
    public float rumbleStrength = 0.6f;
    public int[] keyUp, keyDown, keyLeft, keyRight, keySlow, keyClaw, keyWeapon, keyBack, keyMenu, keyFullscreen;

    private static final String[][] DEFAULT_KEYS = {
        {"key.up", "W,UP"}, {"key.down", "S,DOWN"}, {"key.left", "A,LEFT"}, {"key.right", "D,RIGHT"},
        {"key.slow", "SHIFT_LEFT,SHIFT_RIGHT"},
        {"key.claw", "SPACE"}, {"key.weapon", "F"}, {"key.back", "ESCAPE,BACKSPACE"},
        {"key.menu", "TAB,M"}, {"key.fullscreen", "F11"},
    };

    public static PcSettings load(File dir) {
        PcSettings s = new PcSettings();
        File f = new File(dir, "controls.properties");
        Properties p = new Properties();
        if (f.isFile()) {
            try (FileInputStream in = new FileInputStream(f)) {
                p.load(in);
            } catch (IOException e) {
                System.err.println("controls.properties: " + e);
            }
        }
        boolean changed = false;
        String ver = p.getProperty("controls.version", "1").trim();
        if ("3".equals(ver)) {
            // version 3 made the claw toggle the default; the owner went back to hold / release
            if (p.getProperty("claw.toggle", "true").trim().equalsIgnoreCase("true")) p.setProperty("claw.toggle", "false");
            p.setProperty("controls.version", "4");
            changed = true;
        } else if (!"4".equals(ver)) {
            // older files: move settings still at an old default to the new default; hand-edited values are kept
            if (!"2".equals(ver) && p.getProperty("mouse.scheme", "steer").trim().equalsIgnoreCase("steer")) p.setProperty("mouse.scheme", "claw");
            String w = p.getProperty("key.weapon", "F").trim();
            if (w.equalsIgnoreCase("SHIFT_LEFT,F") || w.equalsIgnoreCase("F,E")) p.setProperty("key.weapon", "F");
            p.remove("key.fast"); // version 2: Shift was "fast"; it is "slow" now
            p.remove("keyboard.walkSpeed");
            p.setProperty("controls.version", "4");
            changed = true;
        }
        if (!p.containsKey("keyboard.slowSpeed")) { p.setProperty("keyboard.slowSpeed", "" + s.slowSpeed); changed = true; }
        if (!p.containsKey("claw.singleReleaseThrow")) { p.setProperty("claw.singleReleaseThrow", "" + s.singleReleaseThrow); changed = true; }
        if (!p.containsKey("debug.keys")) { p.setProperty("debug.keys", "" + s.debugKeys); changed = true; }
        if (!p.containsKey("claw.toggle")) { p.setProperty("claw.toggle", "" + s.clawToggle); changed = true; }
        if (!p.containsKey("mouse.throwScale")) { p.setProperty("mouse.throwScale", "" + s.throwScale); changed = true; }
        if (!p.containsKey("keyboard.ramp")) { p.setProperty("keyboard.ramp", "" + s.keyRamp); changed = true; }
        if (!p.containsKey("mouse.scheme")) { p.setProperty("mouse.scheme", s.mouseScheme); changed = true; }
        if (!p.containsKey("sensitivity")) { p.setProperty("sensitivity", "" + s.sensitivity); changed = true; }
        if (!p.containsKey("invertY")) { p.setProperty("invertY", "" + s.invertY); changed = true; }
        if (!p.containsKey("gamepad.deadzone")) { p.setProperty("gamepad.deadzone", "" + s.deadzone); changed = true; }
        if (!p.containsKey("mouse.steerRadius")) { p.setProperty("mouse.steerRadius", "" + s.steerRadius); changed = true; }
        if (!p.containsKey("gamepad.rumble")) { p.setProperty("gamepad.rumble", "" + s.rumble); changed = true; }
        if (!p.containsKey("gamepad.rumbleStrength")) { p.setProperty("gamepad.rumbleStrength", "" + s.rumbleStrength); changed = true; }
        for (String[] kv : DEFAULT_KEYS) if (!p.containsKey(kv[0])) { p.setProperty(kv[0], kv[1]); changed = true; }
        String ms = p.getProperty("mouse.scheme").trim().toLowerCase();
        s.mouseScheme = ms.equals("finger") || ms.equals("steer") ? ms : "claw";
        s.slowSpeed = clamp(parse(p.getProperty("keyboard.slowSpeed"), 0.4f), 0.1f, 1f);
        s.keyRamp = clamp(parse(p.getProperty("keyboard.ramp"), 0.15f), 0.01f, 1f);
        s.clawToggle = Boolean.parseBoolean(p.getProperty("claw.toggle").trim());
        s.debugKeys = Boolean.parseBoolean(p.getProperty("debug.keys").trim());
        s.singleReleaseThrow = Boolean.parseBoolean(p.getProperty("claw.singleReleaseThrow").trim());
        s.throwScale = clamp(parse(p.getProperty("mouse.throwScale"), 1f), 0.25f, 4f);
        s.keySlow = keys(p, "key.slow");
        s.sensitivity = clamp(parse(p.getProperty("sensitivity"), 1f), 0.2f, 3f);
        s.invertY = Boolean.parseBoolean(p.getProperty("invertY").trim());
        s.deadzone = clamp(parse(p.getProperty("gamepad.deadzone"), 0.2f), 0f, 0.9f);
        s.steerRadius = clamp(parse(p.getProperty("mouse.steerRadius"), 70f), 10f, 300f);
        s.rumble = Boolean.parseBoolean(p.getProperty("gamepad.rumble").trim());
        s.rumbleStrength = clamp(parse(p.getProperty("gamepad.rumbleStrength"), 0.6f), 0.1f, 1f);
        s.keyUp = keys(p, "key.up"); s.keyDown = keys(p, "key.down"); s.keyLeft = keys(p, "key.left");
        s.keyRight = keys(p, "key.right"); s.keyClaw = keys(p, "key.claw"); s.keyWeapon = keys(p, "key.weapon");
        s.keyBack = keys(p, "key.back"); s.keyMenu = keys(p, "key.menu"); s.keyFullscreen = keys(p, "key.fullscreen");
        if (changed) {
            dir.mkdirs();
            try (FileOutputStream out = new FileOutputStream(f)) {
                p.store(out, "Grabatron PC controls. mouse.scheme = claw | steer | finger; keys are libGDX key names, comma-separated.");
            } catch (IOException e) {
                System.err.println("controls.properties: " + e);
            }
        }
        return s;
    }

    private static int[] keys(Properties p, String name) {
        List<Integer> l = new ArrayList<Integer>();
        for (String k : p.getProperty(name, "").split(",")) {
            String t = k.trim().toUpperCase().replace(' ', '_');
            if (t.isEmpty()) continue;
            int code = -1;
            try {
                // the constant names of com.badlogic.gdx.Input.Keys: SPACE, SHIFT_LEFT, ESCAPE, F11, W, UP ...
                code = Input.Keys.class.getField(t).getInt(null);
            } catch (ReflectiveOperationException e) {
                code = Input.Keys.valueOf(k.trim()); // also accept libGDX display names ("L-Shift")
            }
            if (code >= 0) l.add(code); else System.err.println("controls.properties: unknown key " + k + " in " + name);
        }
        int[] a = new int[l.size()];
        for (int i = 0; i < a.length; i++) a[i] = l.get(i);
        return a;
    }

    private static float parse(String s, float def) {
        try { return Float.parseFloat(s.trim()); } catch (Exception e) { return def; }
    }

    static float clamp(float v, float lo, float hi) {
        return v < lo ? lo : (v > hi ? hi : v);
    }

    static boolean contains(int[] a, int k) {
        for (int x : a) if (x == k) return true;
        return false;
    }
}
