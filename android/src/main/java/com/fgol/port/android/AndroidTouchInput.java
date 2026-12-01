package com.fgol.port.android;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputAdapter;
import com.fgol.platform.graphics.fgolCanvas;
import com.fgol.port.GrabatronGame;

/*
 * NEW (PLATFORM_ADAPTER, COMPAT_DEBT D3d). Touch and keys as the original delivered them:
 *   GLGameView.onTouchEvent: only pointer ids 0 and 1; coordinates divided by the renderer scale (screen pixels per
 *     view unit) and truncated to int. The original slept up to 50 ms on every ACTION_MOVE on the UI thread (smali:
 *     the sleep is followed by the drag loop; jadx shows a misleading `break`); libGDX delivers events on the render
 *     thread, where that sleep would stall the frame, so it is not reproduced.
 *   Host.onKeyDown / onKeyUp: Back 65536, d-pad up 1, down 8, left 2, right 4, centre 16, Menu 32768; Search is
 *     swallowed. libGDX key codes are the Android key codes.
 * Events arrive on the render thread before GrabatronGame.render (the original's came from the UI thread).
 */
final class AndroidTouchInput extends InputAdapter {
    private final GrabatronGame game;

    AndroidTouchInput(GrabatronGame game) {
        this.game = game;
    }

    private int vx(int screenX) {
        return (int) game.toViewX(screenX); // through the fit rectangle (GrabatronGame.resize; whole screen normally)
    }

    private int vy(int screenY) {
        return (int) game.toViewY(screenY);
    }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        fgolCanvas c = fgolCanvas.instance;
        if (c == null || pointer > 1) return c != null;
        c.pointerPressed(pointer, vx(screenX), vy(screenY));
        return true;
    }

    @Override
    public boolean touchDragged(int screenX, int screenY, int pointer) {
        fgolCanvas c = fgolCanvas.instance;
        if (c == null || pointer > 1) return c != null;
        c.pointerDragged(pointer, vx(screenX), vy(screenY));
        return true;
    }

    @Override
    public boolean touchUp(int screenX, int screenY, int pointer, int button) {
        fgolCanvas c = fgolCanvas.instance;
        if (c == null || pointer > 1) return c != null;
        c.pointerReleased(pointer, vx(screenX), vy(screenY));
        return true;
    }

    @Override
    public boolean touchCancelled(int screenX, int screenY, int pointer, int button) {
        return true; // original: ACTION_CANCEL ignored
    }

    private static int gameKey(int keycode) {
        switch (keycode) {
            case 4: return 65536;  // Back
            case 19: return 1;     // d-pad up
            case 20: return 8;     // d-pad down
            case 21: return 2;     // d-pad left
            case 22: return 4;     // d-pad right
            case 23: return 16;    // d-pad centre
            case 82: return 32768; // Menu
            case 84: return -1;    // Search: consumed, nothing sent
            default: return 0;
        }
    }

    @Override
    public boolean keyDown(int keycode) {
        fgolCanvas c = fgolCanvas.instance;
        if (c == null) return false;
        int k = gameKey(keycode);
        if (k > 0) c.keyPressed(k);
        return k != 0;
    }

    @Override
    public boolean keyUp(int keycode) {
        fgolCanvas c = fgolCanvas.instance;
        if (c == null) return false;
        int k = gameKey(keycode);
        if (k > 0) c.keyReleased(k);
        return k != 0;
    }
}
