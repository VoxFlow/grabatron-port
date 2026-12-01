package com.fgol.platform.graphics;

import com.fgol.platform.system.Host;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public abstract class fgolCanvas {
    public static final int cMaxFingers = 2;
    public static fgolCanvas instance;
    public static int displayWidth = 480;
    public static int displayHeight = 320;
    public static int[] pointerStartX = new int[2];
    public static int[] pointerStartY = new int[2];
    public static int[] pointerX = new int[2];
    public static int[] pointerY = new int[2];
    public static int numFingersDown = 0;
    public static int[] numPointerDragUpdates = new int[2];
    private static int liveInputState = 0;
    private static int liveQuickPressRelease = 0;
    private static int lastInputState = 0;
    private static int quickPressRelease = 0;
    private static int userInputState = 0;
    private static boolean isInProcessLoop = false;

    public abstract void paint(fgolGraphics fgolgraphics);

    protected fgolCanvas() {
        instance = this;
    }

    public int getHeight() {
        return displayHeight;
    }

    public int getWidth() {
        return displayWidth;
    }

    public void sizeChanged(int w, int h) {
        displayWidth = w;
        displayHeight = h;
    }

    public static boolean keysDown(int keys) {
        return ((userInputState | quickPressRelease) & keys) != 0;
    }

    public static boolean keysPressed(int keys) {
        return ((((userInputState ^ lastInputState) & userInputState) & keys) == 0 && (quickPressRelease & keys) == 0) ? false : true;
    }

    public static boolean keysReleased(int keys) {
        return ((((userInputState ^ lastInputState) & lastInputState) & keys) == 0 && (quickPressRelease & keys) == 0) ? false : true;
    }

    public static void beginInputProcessing() {
        userInputState = liveInputState;
        quickPressRelease = liveQuickPressRelease;
        isInProcessLoop = true;
    }

    public static void endInputProcessing() {
        isInProcessLoop = false;
        liveQuickPressRelease &= quickPressRelease ^ (-1);
        lastInputState = userInputState;
    }

    public static void resetKeys() {
        liveInputState = 0;
        liveQuickPressRelease = 0;
        userInputState = 0;
        lastInputState = 0;
        quickPressRelease = 0;
    }

    public final void keyPressed(int keyCode) {
        if (Host.loaded) {
            Host.applicationPaused = false;
            liveInputState |= keyCode;
        }
    }

    public final void keyReleased(int keyCode) {
        if (Host.loaded) {
            int stateBefore = liveInputState;
            liveInputState &= keyCode ^ (-1);
            int keyCleared = stateBefore ^ liveInputState;
            if (keyCleared != 0 && (userInputState & keyCleared) == 0) {
                liveQuickPressRelease |= keyCleared;
            }
        }
    }

    public final void pointerPressed(int pointerId, int x, int y) {
        if (pointerId < 2) {
            int[] iArr = pointerX;
            pointerStartX[pointerId] = x;
            iArr[pointerId] = x;
            int[] iArr2 = pointerY;
            pointerStartY[pointerId] = y;
            iArr2[pointerId] = y;
            numPointerDragUpdates[pointerId] = 0;
            numFingersDown++;
            if (pointerId == 0) {
                liveInputState |= 256;
            } else if (pointerId == 1) {
                liveInputState |= 512;
            }
        }
    }

    public final void pointerDragged(int pointerId, int x, int y) {
        if (pointerId < 2) {
            pointerX[pointerId] = x;
            pointerY[pointerId] = y;
            int[] iArr = numPointerDragUpdates;
            iArr[pointerId] = iArr[pointerId] + 1;
        }
    }

    public final void pointerReleased(int pointerId, int x, int y) {
        if (pointerId < 2) {
            numFingersDown--;
            if (numFingersDown < 0) {
                numFingersDown = 0;
            } else {
                pointerX[pointerId] = x;
                pointerY[pointerId] = y;
                numPointerDragUpdates[pointerId] = 0;
            }
            int stateBefore = liveInputState;
            if (pointerId == 0 && (liveInputState & 256) != 0) {
                liveInputState &= -257;
            } else {
                liveInputState &= -513;
            }
            int keyCleared = stateBefore ^ liveInputState;
            if (keyCleared != 0 && (userInputState & keyCleared) == 0) {
                liveQuickPressRelease |= keyCleared;
            }
        }
    }
}
