package com.fgol.port;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.badlogic.gdx.utils.ScreenUtils;
import com.fgol.platform.graphics.fgolCanvas;
import com.fgol.platform.system.Host;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/*
 * NEW, test mode only (DEBUG_ONLY). Plays a replay tape (Port\harness\tapes format) into the real application with
 * a frame-locked clock, saves screenshots of chosen frames and exits after a given frame. Not used in normal play.
 */
public final class TestDriver {
    final Map<Integer, List<String[]>> tape = new HashMap<Integer, List<String[]>>();
    final java.util.Set<Integer> shots = new java.util.HashSet<Integer>();
    final File shotDir;
    final int exitAfter;
    int frame = -1;
    long millis = 1349092800000L; // same start as the replay harness (Det)
    final long stepMs;
    boolean usesMouse = false;
    private final float[] tapeTilt = new float[2];
    private boolean tapeTiltSet = false;

    public TestDriver(File tapeFile, String shotList, File shotDir, int exitAfter, long stepMs) throws IOException {
        this.shotDir = shotDir;
        this.exitAfter = exitAfter;
        this.stepMs = stepMs;
        if (tapeFile != null) {
            BufferedReader r = new BufferedReader(new InputStreamReader(new FileInputStream(tapeFile), "UTF-8"));
            for (String line; (line = r.readLine()) != null; ) {
                if (line.trim().isEmpty() || line.startsWith("#")) continue;
                String[] p = line.split("\t");
                int f = Integer.parseInt(p[0]);
                List<String[]> l = tape.get(f);
                if (l == null) tape.put(f, l = new ArrayList<String[]>());
                l.add(p);
                if (p[1].equals("mouse") || p[1].equals("pckey")) usesMouse = true;
            }
            r.close();
        }
        if (shotList != null) for (String s : shotList.split(",")) if (!s.trim().isEmpty()) shots.add(Integer.parseInt(s.trim()));
        if (stepMs > 0) {
            Host.clock = new Host.Clock() {
                public long millis() { return millis; }
            };
        }
    }

    /** Before the game's frame: advance the clock, apply this frame's tape events (as diff.Replay does). */
    void beforeFrame(GrabatronGame game) {
        frame++;
        millis += stepMs;
        if (frame == 0 && Host.services != null) {
            // DEBUG_ONLY: log every vibration / link request, then pass it on to the real services
            final Host.Services real = Host.services;
            Host.services = new Host.Services() {
                public void vibrate(int ms) { System.out.println("frame " + frame + " vibrate " + ms + " ms"); real.vibrate(ms); }
                public void openURL(String url) { System.out.println("frame " + frame + " openURL " + url + " -> " + LinkPolicy.forDesktop(url)); }
            };
        }
        if (usesMouse && stepMs > 0) game.controls().testDt = stepMs / 1000f;
        if (usesMouse) game.controls().update();
        // DEBUG_ONLY: a tape's tilt holds until the next tilt event, also when the PC schemes run (they write tilt)
        if (usesMouse && tapeTiltSet) { Host.sensorTilt[0] = tapeTilt[0]; Host.sensorTilt[1] = tapeTilt[1]; } // PC control checks: the schemes run as in normal play
        List<String[]> ev = tape.get(frame);
        if (ev == null) return;
        fgolCanvas c = fgolCanvas.instance;
        for (String[] e : ev) {
            switch (e[1]) {
                case "down": c.pointerPressed(Integer.parseInt(e[2]), Integer.parseInt(e[3]), Integer.parseInt(e[4])); break;
                case "drag": c.pointerDragged(Integer.parseInt(e[2]), Integer.parseInt(e[3]), Integer.parseInt(e[4])); break;
                case "up": c.pointerReleased(Integer.parseInt(e[2]), Integer.parseInt(e[3]), Integer.parseInt(e[4])); break;
                case "tilt": Host.sensorTilt[0] = tapeTilt[0] = Float.parseFloat(e[2]); Host.sensorTilt[1] = tapeTilt[1] = Float.parseFloat(e[3]); tapeTiltSet = true; break;
                case "key": c.keyPressed(Integer.parseInt(e[2])); break;
                case "keyup": c.keyReleased(Integer.parseInt(e[2])); break;
                // PC control checks: mouse events in VIEW units, routed through PcControls like real mouse input
                case "mouse": game.controls().testMouse(Integer.parseInt(e[2]), Integer.parseInt(e[3]), e.length > 4 ? e[4] : ""); break;
                // PC keyboard checks: pckey<TAB>KEYNAME<TAB>+|-  (libGDX Input.Keys name), held for the per-frame polling
                case "pckey": {
                    int code = com.badlogic.gdx.Input.Keys.valueOf(e[2]);
                    if (e[3].equals("+")) { game.controls().testKeys.add(code); game.controls().keyDown(code); }
                    else { game.controls().testKeys.remove(code); game.controls().keyUp(code); }
                    break;
                }
                case "log": logState(); break; // DEBUG_ONLY: a state line on this frame
                // DEBUG_ONLY: effect<TAB>preset<TAB>count  spawns Effects preset particles at the ship (renderer checks)
                case "abductall": com.fgol.game.DebugBridge.forceAbductAll(true); break;
                case "blendmem": com.fgol.game.DebugBridge.setAnimSpriteBlendMemory(Integer.parseInt(e[2])); break;
                case "powerup": com.fgol.game.DebugBridge.powerUp(Integer.parseInt(e[2]), e.length > 3 && e[3].equals("1")); break;
                case "effect": {
                    com.fgol.game.DebugBridge.spawnEffectAtPlayer(Integer.parseInt(e[2]), Integer.parseInt(e[3]));
                    break;
                }
                case "freepacks": com.fgol.game.CrystalStore.freePacks = e[2].equals("1"); break; // DEBUG_ONLY: free crystal packs on/off (test mode starts off)
                case "pause": game.pause(); break;
                case "resume": game.resume(); break;
                default: break; // reboot is harness-only
            }
        }
    }

    /** DEBUG_ONLY: one state line every 50 frames (screen, player position, tilt) to compare with harness probes. */
    private void logState() {
        try {
            Object cont = Class.forName("com.fgol.game.FrontEnd").getField("currentContainer").get(null);
            String pos = "-";
            java.lang.reflect.Field pf = Class.forName("com.fgol.game.GameLogic").getDeclaredField("player");
            pf.setAccessible(true);
            Object player = pf.get(null);
            if (player != null) {
                java.lang.reflect.Field fp = Class.forName("com.fgol.game.GameObj").getDeclaredField("fpPos");
                fp.setAccessible(true);
                int[] p = (int[]) fp.get(player);
                pos = (p[0] >> 16) + "," + (p[1] >> 16);
                java.lang.reflect.Field cs = Class.forName("com.fgol.game.ObjPlayer").getField("chainState");
                Object gl = Class.forName("com.fgol.game.GameScreen").getField("game").get(null);
                pos += " held=" + (Class.forName("com.fgol.game.ObjPlayer").getField("grabbedObj").get(player) != null)
                        + " firstRelease=" + com.fgol.game.PcBridge.firstReleasePending();
                pos += " chain=" + cs.get(player) + " swipe=" + (gl == null ? "-" : "" + ((Integer) gl.getClass().getField("fpSwipeSpeed").get(gl) >> 16))
                        + " score=" + (gl == null ? "-" : "" + gl.getClass().getField("playerScore").get(gl))
                        + " blendReq=" + com.fgol.platform.graphics.glGraphics.debugBlendRequests
                        + " animBlendMem=" + com.fgol.game.DebugBridge.animSpriteBlendMemory();
            }
            System.out.println("frame " + frame + " screen=" + (cont == null ? null : cont.getClass().getSimpleName()) + " player=" + pos
                    + " tilt=" + Host.sensorTilt[0] + "," + Host.sensorTilt[1]);
        } catch (Exception e) {
            System.out.println("frame " + frame + " state: " + e);
        }
    }

    /** After drawing: screenshot if requested, exit when done. */
    /**
     * HD comparison (--hd-pairs): at every screenshot frame the same draw list is rendered twice, SD then HD, and both
     * are saved (frame_N_sd.png, frame_N_hd.png). Same game state by construction: only the textures differ.
     */
    public boolean hdPairs = false;

    boolean shotFrame() {
        return shots.contains(frame);
    }

    void capture(String suffix) {
        shotDir.mkdirs();
        Pixmap pm = ScreenUtils.getFrameBufferPixmap(0, 0, Gdx.graphics.getBackBufferWidth(), Gdx.graphics.getBackBufferHeight());
        // GL rows are bottom-up; flip for the PNG
        Pixmap flipped = new Pixmap(pm.getWidth(), pm.getHeight(), pm.getFormat());
        for (int y = 0; y < pm.getHeight(); y++) flipped.drawPixmap(pm, 0, y, 0, pm.getHeight() - 1 - y, pm.getWidth(), 1);
        PixmapIO.writePNG(new FileHandle(new File(shotDir, String.format("frame_%05d%s.png", frame, suffix))), flipped);
        pm.dispose();
        flipped.dispose();
    }

    /** DEBUG_ONLY (--hd-pairs): the frame's sprites with their screen rectangles (window px, top-down) and HD frames. */
    void dumpDraws(java.util.Vector list, com.fgol.platform.display.GdxRenderer r) {
        try {
            java.io.PrintWriter w = new java.io.PrintWriter(new File(shotDir, String.format("frame_%05d_draws.tsv", frame)), "UTF-8");
            w.println("i	type	res	u	v	w	h	x0	y0	x1	y1	trans	hd");
            float sx = r.scaleX(), sy = r.scaleY();
            for (int i = 0; i < list.size(); i++) {
                Object o = list.elementAt(i);
                if (o instanceof com.fgol.platform.graphics.primitives.Sprite) {
                    com.fgol.platform.graphics.primitives.Sprite s = (com.fgol.platform.graphics.primitives.Sprite) o;
                    w.println(i + "	sprite	" + Host.resourceName(s.image.resourceID) + "	" + s.u + "	" + s.v + "	" + s.w + "	" + s.h
                            + "	" + (int) (s.x * sx) + "	" + (int) (s.y * sy) + "	" + (int) ((s.x + s.dw) * sx) + "	" + (int) ((s.y + s.dh) * sy)
                            + "	" + s.trans + "	" + com.fgol.platform.display.HdTextures.describe(s.image, s.u, s.v, s.w, s.h));
                } else if (o instanceof com.fgol.platform.graphics.primitives.SpriteEx) {
                    com.fgol.platform.graphics.primitives.SpriteEx s = (com.fgol.platform.graphics.primitives.SpriteEx) o;
                    float half = Math.max(s.w, s.h) * s.s * 1.5258789E-5f * 0.5f * 1.5f;
                    w.println(i + "	spriteEx	" + Host.resourceName(s.image.resourceID) + "	" + s.u + "	" + s.v + "	" + s.w + "	" + s.h
                            + "	" + (int) ((s.x - half) * sx) + "	" + (int) ((s.y - half) * sy) + "	" + (int) ((s.x + half) * sx) + "	" + (int) ((s.y + half) * sy)
                            + "	" + s.trans + "	" + com.fgol.platform.display.HdTextures.describe(s.image, s.u, s.v, s.w, s.h));
                }
            }
            w.close();
        } catch (java.io.IOException e) {
            System.out.println("draw dump: " + e);
        }
    }

    void afterFrame() {
        if (frame % 50 == 0) logState();
        if (shots.contains(frame) && !hdPairs) capture("");
        if (exitAfter >= 0 && frame >= exitAfter) Gdx.app.exit();
    }
}
