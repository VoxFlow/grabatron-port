package com.fgol.port;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import java.io.File;

/*
 * NEW (PLATFORM_ADAPTER, COMPAT_DEBT D10): the original's FGOL logo splash, as GLQueryRenderer drew it while
 * Host.startup() ran on its "loading thread" (Recovered\jadx_1.5.5\...\platform\display\GLQueryRenderer.java):
 *   - image: res/drawable/splash.png (480x320), copied into a 512x512 RGB_565 bitmap (16-bit colour), linear filtering,
 *     drawn stretched over the whole view (w = viewWidth, h = viewHeight), on black
 *   - alpha = framecount / 25 (fade in over 25 frames); after that an additive glow: additive = alpha - 1 rising 0..1
 *     over frames 25..50, falling 1..0 over 50..75, then 0; drawn twice with blend (SRC_ALPHA, ONE) at 0.5 * additive
 *   - the loading thread starts when framecount > 5; Host.finishedLoading() swaps to the game view when it ends
 * Port choices: frames are counted at 60 per second of real time (GLSurfaceView rendered at the display's 60 Hz; PC
 * monitors may be faster), and the game view comes only after frame 75 (the end of the glow), because loading takes
 * a fraction of the time it took on a 2012 phone, where the whole animation was seen.
 */
final class FgolSplash {
    static final float cFramesPerSecond = 60f;
    static final int cStartLoadingAfter = 5;
    static final int cMinFrames = 75;

    private final Texture tex;
    private final SpriteBatch batch = new SpriteBatch();
    private float seconds;

    FgolSplash(File resourceDir) {
        FileHandle fh = null;
        if (resourceDir != null) {
            File f = new File(resourceDir.getAbsoluteFile().getParentFile(), "splash/splash.png"); // beside raw/
            if (f.isFile()) fh = Gdx.files.absolute(f.getAbsolutePath());
        }
        if (fh == null) fh = Gdx.files.internal("splash/splash.png"); // Android: APK assets
        Pixmap src = new Pixmap(fh);
        Pixmap p565 = new Pixmap(src.getWidth(), src.getHeight(), Pixmap.Format.RGB565); // the original's RGB_565 copy
        p565.setBlending(Pixmap.Blending.None);
        p565.drawPixmap(src, 0, 0);
        src.dispose();
        tex = new Texture(p565);
        p565.dispose();
        tex.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        tex.setWrap(Texture.TextureWrap.ClampToEdge, Texture.TextureWrap.ClampToEdge);
    }

    /** The original's framecount for this moment. */
    int frame() { return (int) (seconds * cFramesPerSecond); }

    /** Draws one splash frame over the whole view; dt = seconds since the last frame. */
    void render(float dt, int viewWidth, int viewHeight) {
        seconds += Math.min(dt, 0.1f);
        int framecount = frame();
        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        float alpha = framecount / 25.0f, additive = 0f;
        if (alpha < 0f) alpha = 0f;
        if (alpha > 1f) {
            additive = alpha - 1f;
            if (additive > 1f && additive < 2f) additive = 2f - additive;
            if (additive > 1f) additive = 0f;
            alpha = 1f;
        }
        batch.getProjectionMatrix().setToOrtho2D(0, 0, viewWidth, viewHeight);
        batch.begin();
        batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        batch.setColor(1f, 1f, 1f, alpha);
        batch.draw(tex, 0, 0, viewWidth, viewHeight);
        if (additive > 0f) {
            batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE);
            batch.setColor(1f, 1f, 1f, 0.5f * additive);
            batch.draw(tex, 0, 0, viewWidth, viewHeight);
            batch.draw(tex, 0, 0, viewWidth, viewHeight);
        }
        batch.end();
        batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
    }

    void dispose() {
        tex.dispose();
        batch.dispose();
    }
}
