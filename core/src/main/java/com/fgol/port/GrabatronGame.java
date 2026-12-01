package com.fgol.port;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.fgol.game.CrystalStore;
import com.fgol.grabatron1.Grabatron;
import com.fgol.platform.display.GdxRenderer;
import com.fgol.platform.graphics.fgolCanvas;
import com.fgol.platform.graphics.fgolImage;
import com.fgol.platform.graphics.glGraphics;
import com.fgol.platform.system.GdxSoundBackend;
import com.fgol.platform.system.Host;
import com.fgol.platform.system.SoundBank;
import java.io.File;

/*
 * NEW (PLATFORM_ADAPTER, COMPAT_DEBT D3c). The libGDX application that drives the original game the way the
 * Android Activity and its GL views did (Recovered\...\platform\system\Host.java, display\GLQueryRenderer.java,
 * GLGameView.java, SimpleGLRenderer.java):
 *   boot   : Host.onCreate (instance, sensor calibration) -> GLQueryRenderer: texture extension "_16b" (no PVR / ATC /
 *            DXT here), Host.instance.startup() -> GLGameView surface: SimpleGLRenderer.onSurfaceChanged ->
 *            fgolCanvas.instance.sizeChanged(viewWidth, 320)
 *   frame  : SimpleGLRenderer.onDrawFrame -> GLGameView.process(): if (Host.hasFocus) { processInternal();
 *            glGraphics.setCanvas(null); fgolCanvas.instance.paint(g); } -> uploads/deletions -> draw list
 *   pause  : Host.onPause: pause() (the game autosaves), applicationPaused = true, hasFocus = false
 *   resume : Host.onResume: resume(), applicationPaused = false, hasFocus = true
 * The view is 320 units high and (int)(480 * (width / height) / 1.5) wide, as onSurfaceChanged computes it.
 */
public class GrabatronGame extends ApplicationAdapter {
    private final File resourceDir;
    private final File saveDir;
    private Host host;
    private glGraphics g;
    private GdxRenderer renderer;
    private PcControls input;
    private com.badlogic.gdx.graphics.glutils.ShapeRenderer cursorShapes;
    private int viewWidth = 480;
    private final int viewHeight = 320;

    public GrabatronGame(File resourceDir, File saveDir) {
        this.resourceDir = resourceDir;
        this.saveDir = saveDir;
    }

    public int getViewWidth() { return viewWidth; }

    PcControls controls() { return input; }

    public int getViewHeight() { return viewHeight; }

    @Override
    public void create() {
        Host.resourceDir = resourceDir;
        saveDir.mkdirs();
        Host.saveDir = saveDir;
        setUpHd();
        SoundBank.backend = new GdxSoundBackend();
        // owner decisions 2026-11-11 + 2026-12-01 (COMPAT_DEBT D4a); CrystalStore.enabled = false for the shipped behaviour.
        // Free crystal packs: freeCrystalPacks in <saves>/game.properties; test mode keeps them off (tapes stay comparable).
        if (test != null) CrystalStore.install(); else CrystalStore.install(saveDir);
        // before the game starts, so the shipped clock never mixes two time bases
        if (test == null && readBool(saveDir, "fixedStep", true)) {
            stepper = new FixedStepper(); // COMPAT_DEBT D12: fixed 60 Hz game steps (fixedStep=false: one per frame)
            Host.clock = stepper;
        }
        Host.iosAudio = true; // owner decision 2026-11-12 (COMPAT_DEBT D8): iOS 1.5.7 audio behaviour
        renderer = new GdxRenderer();
        fgolImage.uploadListener = renderer;
        g = new glGraphics();
        host = new Grabatron();
        if (test != null) {
            // test mode: no splash, so tape frame numbers stay those of the replay harness
            host.startup();
            finishCreate();
        } else {
            splash = new FgolSplash(resourceDir); // the original's FGOL logo while startup() loads (COMPAT_DEBT D10)
            resize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        }
    }

    private FgolSplash splash;
    private Thread loadingThread;
    private volatile boolean loadingDone;
    private volatile Throwable loadingError;
    private boolean started;

    /** The original's LoadingThread: Host.instance.startup() off the render thread (image uploads are queued). */
    private void startLoading() {
        loadingThread = new Thread(new Runnable() {
            public void run() {
                try {
                    host.startup();
                } catch (Throwable t) {
                    loadingError = t;
                }
                loadingDone = true;
            }
        }, "loading thread");
        loadingThread.setDaemon(true); // closing the window during the splash must not wait for it
        loadingThread.start();
    }

    /** Host.finishedLoading(): the game view takes over. */
    private void finishCreate() {
        started = true;
        if (test == null) {
            // COMPAT_DEBT D12: frame pacing watch (pacing.log in the save folder); test mode's clock is frame-locked
            com.fgol.platform.system.FrameMonitor.refreshSource = new com.fgol.platform.system.FrameMonitor.RefreshSource() {
                public int refreshHz() { return Gdx.graphics.getDisplayMode().refreshRate; }
            };
            com.fgol.platform.system.FrameMonitor.showOverlay = readShowFps(saveDir);
            com.fgol.platform.system.FrameMonitor.fixedSteps = stepper != null;
            com.fgol.platform.system.FrameMonitor.start(saveDir);
        }
        if (platformInput != null) {
            // Android: the launcher's touch / key adapter and Host.services (no PC control schemes)
            Gdx.input.setInputProcessor(platformInput);
        } else {
            PcSettings settings = PcSettings.load(saveDir);
            input = new PcControls(this, settings);
            Host.services = new PcServices(input, settings); // vibration -> gamepad rumble, links -> browser (COMPAT_DEBT D7)
            cursorShapes = new com.badlogic.gdx.graphics.glutils.ShapeRenderer();
            Gdx.input.setInputProcessor(input);
        }
        resize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
    }

    // PORT (PLATFORM_ADAPTER, 2026-12-01): the view size is fixed once the game has laid itself out with it. The game
    // keeps the width it started with in places a later sizeChanged does not reach (TiledLevel.cfpDisplayWidthMetres is
    // a static final; screens lay out only when they open), so a window whose shape changes later (window <-> windowed
    // fullscreen on a monitor of another shape, the user resizing the window) gets the same view scaled to fit, with
    // black bars, instead of misaligned UI. The original never changed shape: Android kept it landscape at one size.
    private boolean viewLocked;
    private int fitX, fitY, fitW = 480, fitH = 320; // where the view is drawn in the window (logical units, y down)

    @Override
    public void resize(int width, int height) {
        if (width <= 0 || height <= 0) return;
        if (!viewLocked) viewWidth = (int) (480.0f * ((((float) width) / ((float) height)) / 1.5f));
        float s = Math.min(width / (float) viewWidth, height / (float) viewHeight);
        // same shape within 1% (the view width is a whole number, so 16:9 is 568 rather than 568.9 units): fill the
        // window as at start-up instead of leaving 1-2 pixel bars
        boolean sameShape = Math.abs((width / (float) height) / (viewWidth / (float) viewHeight) - 1f) < 0.01f;
        boolean fill = !viewLocked || sameShape;
        fitW = fill ? width : Math.round(viewWidth * s);
        fitH = fill ? height : Math.round(viewHeight * s);
        fitX = (width - fitW) / 2;
        fitY = (height - fitH) / 2;
        renderer.resize(width, height, viewWidth, viewHeight, fitX, fitY, fitW, fitH);
        if (started && fgolCanvas.instance != null && !viewLocked) { // during the splash the loading thread builds the game
            fgolCanvas.instance.sizeChanged(viewWidth, viewHeight);
            viewLocked = true;
        }
    }

    /** Window position (logical units) to view units, through the fit rectangle. */
    public float toViewX(float screenX) { return (screenX - fitX) * viewWidth / (float) fitW; }

    public float toViewY(float screenY) { return (screenY - fitY) * viewHeight / (float) fitH; }

    /** View units to a window position (logical units): test-mode mouse events. */
    public float fromViewX(float viewX) { return fitX + viewX * fitW / (float) viewWidth; }

    public float fromViewY(float viewY) { return fitY + viewY * fitH / (float) viewHeight; }

    /** View units per window unit (mouse motion). */
    public float viewPerScreenX() { return viewWidth / (float) fitW; }

    public float viewPerScreenY() { return viewHeight / (float) fitH; }

    /** HD mode switch from the command line (PC --hd on|off); null = graphics.properties in the save folder. */
    public Boolean hdOverride = null;

    /**
     * HD mode (COMPAT_DEBT D5, Port\HD_MODE.md): graphics.properties in the save folder, "hd=true|false", written with
     * the default (true, owner decision 2026-11-12; false = the original's SD textures) on first start. HD data: the launcher's source, else the "hd"
     * folder beside the res/raw folder.
     */
    private void setUpHd() {
        java.util.Properties p = new java.util.Properties();
        File f = new File(saveDir, "graphics.properties");
        if (f.isFile()) {
            try (java.io.FileInputStream in = new java.io.FileInputStream(f)) {
                p.load(in);
            } catch (java.io.IOException e) {
                System.err.println("graphics.properties: " + e);
            }
        }
        if (!p.containsKey("hd")) {
            p.setProperty("hd", "true"); // owner decision 2026-11-12: HD by default
            try (java.io.FileOutputStream out = new java.io.FileOutputStream(f)) {
                p.store(out, "Grabatron graphics. hd = true: iOS 1.5.7 HD textures where they are the same art (Port/HD_MODE.md)");
            } catch (java.io.IOException e) {
                System.err.println("graphics.properties: " + e);
            }
        }
        com.fgol.platform.display.HdTextures.enabled = hdOverride != null ? hdOverride : Boolean.parseBoolean(p.getProperty("hd").trim());
        com.fgol.platform.system.Perf.enabled = Boolean.parseBoolean(p.getProperty("perf", "false").trim()); // DEBUG_ONLY
        if (com.fgol.platform.display.HdTextures.source == null && resourceDir != null) {
            final File hd = new File(resourceDir.getAbsoluteFile().getParentFile(), "hd");
            if (new File(hd, "hd_map.tsv").isFile()) {
                com.fgol.platform.display.HdTextures.source = new Host.RawSource() {
                    public String[] list() { return hd.list(); }

                    public java.io.InputStream open(String name) throws java.io.IOException {
                        return new java.io.BufferedInputStream(new java.io.FileInputStream(new File(hd, name)));
                    }
                };
            }
        }
        System.out.println("HD mode " + (com.fgol.platform.display.HdTextures.enabled ? "on" : "off")
                + (com.fgol.platform.display.HdTextures.source == null ? " (no HD data found)" : ""));
    }

    /** DEBUG_ONLY (debug keys, F9): save a DebugSnapshot of the next finished frame. */
    volatile boolean snapshotRequested;

    /** Set by the desktop launcher: F11 / Alt+Enter switch between windowed fullscreen and a window (WindowMode). */
    public static Runnable windowToggle = null;

    /** Set by a launcher that brings its own input (Android): used instead of the PC control schemes. */
    public com.badlogic.gdx.InputProcessor platformInput = null;

    /** Test mode (tape, frame-locked clock, screenshots); null in normal play. */
    public TestDriver test = null;

    @Override
    public void render() {
        if (!started) {
            splash.render(Gdx.graphics.getDeltaTime(), viewWidth, viewHeight);
            if (loadingThread == null && splash.frame() > FgolSplash.cStartLoadingAfter) startLoading();
            if (loadingDone) {
                if (loadingError != null) throw new RuntimeException("startup failed", loadingError);
                if (splash.frame() >= FgolSplash.cMinFrames) {
                    try { loadingThread.join(); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                    splash.dispose();
                    splash = null;
                    finishCreate();
                }
            }
            return;
        }
        long perfT0 = com.fgol.platform.system.Perf.enabled ? System.nanoTime() : 0L, perfT1 = 0L, perfT2 = 0L;
        if (com.fgol.platform.system.Perf.enabled) com.fgol.platform.system.Perf.beginFrame();
        if (stepper == null) {
            // test mode or fixedStep=false: one game step per presented frame (the shipped loop)
            if (test != null) {
                test.beforeFrame(this);
            } else if (input != null) {
                input.update();
            }
            if (Host.hasFocus) {
                host.processInternal();
                com.fgol.platform.system.FrameMonitor.step();
                if (com.fgol.platform.system.Perf.enabled) perfT1 = System.nanoTime();
                glGraphics.setCanvas(null);
                fgolCanvas.instance.paint(g);
            }
        } else if (!Host.hasFocus) {
            stepper.reset(); // no catching up after focus returns
        } else {
            // COMPAT_DEBT D12: the game's input, logic and paint in fixed 60 Hz steps; the last step's draw list is
            // presented at the display rate (0 or 1 step per frame above 60 Hz)
            int n = stepper.plan(System.nanoTime());
            for (int i = 0; i < n && Host.hasFocus; i++) {
                if (input != null) input.update(); // PC controls per step: a release and the next press never share a step
                stepper.beginStep(i);
                host.processInternal();
                com.fgol.platform.system.FrameMonitor.step();
                if (com.fgol.platform.system.Perf.enabled) perfT1 = System.nanoTime();
                glGraphics.setCanvas(null);
                fgolCanvas.instance.paint(g);
            }
        }
        if (Host.hasFocus) com.fgol.platform.system.FrameMonitor.frame();
        if (com.fgol.platform.system.Perf.enabled) {
            if (perfT1 == 0L) perfT1 = System.nanoTime();
            perfT2 = System.nanoTime();
        }
        renderer.render(glGraphics.drawList);
        if (com.fgol.platform.system.Perf.enabled) {
            long t3 = System.nanoTime();
            com.fgol.platform.system.Perf.endFrame(t3 - perfT0, perfT1 - perfT0, perfT2 - perfT1, t3 - perfT2);
        }
        if (test != null && test.hdPairs && test.shotFrame()) {
            // DEBUG_ONLY: the same draw list in SD and in HD (TestDriver.hdPairs)
            boolean was = com.fgol.platform.display.HdTextures.enabled;
            com.fgol.platform.display.HdTextures.enabled = false;
            renderer.render(glGraphics.drawList);
            test.capture("_sd");
            com.fgol.platform.display.HdTextures.enabled = true;
            renderer.render(glGraphics.drawList);
            test.capture("_hd");
            test.dumpDraws(glGraphics.drawList, renderer);
            com.fgol.platform.display.HdTextures.enabled = was;
        }
        drawPadCursor();
        drawSoftCrosshair();
        drawFrameReadout();
        if (snapshotRequested) { // DEBUG_ONLY (debug keys, F9)
            snapshotRequested = false;
            String name = DebugSnapshot.write(saveDir, glGraphics.drawList, renderer);
            System.out.println("debug snapshot: " + name);
        }
        if (test != null) {
            test.afterFrame();
        }
        if (Host.exitRequested) {
            Gdx.app.exit();
        }
    }

    /** game.properties showFps=true: the frame-rate readout on screen (FrameMonitor, COMPAT_DEBT D12). */
    /** Fixed 60 Hz game steps (COMPAT_DEBT D12); null in test mode or with fixedStep=false. */
    private FixedStepper stepper;

    static boolean readShowFps(java.io.File dir) {
        return readBool(dir, "showFps", false);
    }

    /** A true/false setting from game.properties in the save folder. */
    static boolean readBool(java.io.File dir, String key, boolean dflt) {
        java.util.Properties p = new java.util.Properties();
        java.io.File f = new java.io.File(dir, "game.properties");
        if (f.isFile()) {
            try (java.io.FileInputStream in = new java.io.FileInputStream(f)) {
                p.load(in);
            } catch (Exception e) {
                System.err.println("game.properties: " + e);
            }
        }
        String v = p.getProperty(key);
        return v == null ? dflt : Boolean.parseBoolean(v.trim());
    }

    private com.badlogic.gdx.graphics.g2d.BitmapFont readoutFont;
    private com.badlogic.gdx.graphics.g2d.SpriteBatch readoutBatch;

    /** The frame-rate readout (top left, window pixels) while FrameMonitor.showOverlay is on. */
    private void drawFrameReadout() {
        if (!com.fgol.platform.system.FrameMonitor.showOverlay || test != null) return;
        String t = com.fgol.platform.system.FrameMonitor.summary();
        if (t.isEmpty()) t = "measuring...";
        if (readoutFont == null) {
            readoutFont = new com.badlogic.gdx.graphics.g2d.BitmapFont(); // libGDX's built-in font
            readoutFont.getData().setScale(Math.max(1f, Gdx.graphics.getHeight() / 540f));
            readoutBatch = new com.badlogic.gdx.graphics.g2d.SpriteBatch();
        }
        int w = Gdx.graphics.getWidth(), h = Gdx.graphics.getHeight();
        Gdx.gl.glViewport(0, 0, Gdx.graphics.getBackBufferWidth(), Gdx.graphics.getBackBufferHeight());
        readoutBatch.getProjectionMatrix().setToOrtho2D(0, 0, w, h);
        readoutBatch.begin();
        readoutFont.setColor(0f, 0f, 0f, 1f);
        readoutFont.draw(readoutBatch, t, 9, h - 7);
        readoutFont.setColor(0.4f, 1f, 0.2f, 1f);
        readoutFont.draw(readoutBatch, t, 8, h - 6);
        readoutBatch.end();
    }

    /** PC adapter overlay: the gamepad's menu cursor (a ring), drawn on top of the game's frame. */
    private com.badlogic.gdx.graphics.Texture crossTex;
    private com.badlogic.gdx.graphics.g2d.SpriteBatch crossBatch;

    /** PC adapter overlay: the crosshair while the mouse holds the claw (the captured system cursor is hidden). */
    private void drawSoftCrosshair() {
        if (input == null || !input.softCrosshair()) return;
        if (crossTex == null) {
            com.badlogic.gdx.graphics.Pixmap pm = PcControls.crosshairPixmap();
            crossTex = new com.badlogic.gdx.graphics.Texture(pm);
            pm.dispose();
            crossBatch = new com.badlogic.gdx.graphics.g2d.SpriteBatch();
        }
        int w = Gdx.graphics.getWidth(), h = Gdx.graphics.getHeight();
        Gdx.gl.glViewport(0, 0, Gdx.graphics.getBackBufferWidth(), Gdx.graphics.getBackBufferHeight()); // whole window
        crossBatch.getProjectionMatrix().setToOrtho2D(0, 0, w, h);
        crossBatch.begin();
        float x = input.crosshairX() - PcControls.cCrossHot, y = h - input.crosshairY() - PcControls.cCrossHot;
        crossBatch.draw(crossTex, x, y, PcControls.cCrossSize, PcControls.cCrossSize);
        crossBatch.end();
    }

    private void drawPadCursor() {
        if (input == null || !input.padCursorVisible) return;
        cursorShapes.getProjectionMatrix().setToOrtho(0, viewWidth, viewHeight, 0, -1, 1);
        cursorShapes.begin(com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType.Line);
        cursorShapes.setColor(1f, 1f, 1f, 1f);
        cursorShapes.circle(input.padCursorX, input.padCursorY, 7f, 20);
        cursorShapes.setColor(0f, 0f, 0f, 1f);
        cursorShapes.circle(input.padCursorX, input.padCursorY, 8f, 20);
        cursorShapes.end();
    }

    @Override
    public void pause() {
        com.fgol.platform.system.Perf.log("LIFECYCLE pause");
        if (!started) return; // splash: the game is still loading (the original's query view only paused its GL view)
        host.pause();
        Host.applicationPaused = true;
        Host.hasFocus = false;
    }

    @Override
    public void resume() {
        com.fgol.platform.system.Perf.log("LIFECYCLE resume");
        if (!started) return;
        host.resume();
        Host.applicationPaused = false;
        Host.hasFocus = true;
        if (stepper != null) stepper.reset();
    }

    @Override
    public void dispose() {
        SoundBank.shutdown();
        renderer.dispose();
    }
}
