package com.fgol.platform.graphics.primitives;

import com.fgol.platform.graphics.fgolGraphics;
import com.fgol.platform.graphics.glGraphics;

/*
 * Recovered from Android 1.5.5 (classes.dex); public surface as shipped (the class has no fields).
 * PLATFORM_ADAPTER NO-OP: the original declared every method below `native` (a PowerVR POD loader / renderer in a
 * JNI library the APK does not need for this game). Reachability check: nothing in the original sources or in
 * Port\core\src\main\java constructs a PODModel (only SimpleGLRenderer / BatchGLRenderer and display.GdxRenderer test
 * `instanceof PODModel`; lib.gfx.Software3D is a software rasteriser that draws through fgolGraphics fillTriangle,
 * not through PODModel). So the 3D path is unreachable: the native methods become empty bodies instead of
 * UnsatisfiedLinkError. paint() and the shader / animation stubs are kept exactly as shipped.
 */
public class PODModel {
    public void destroy() {
    }

    public void loadPOD(String str) {
    }

    public void loadTextures() {
    }

    /** NO-OP (native in the original, unreachable). */
    public void render(int i) {
    }

    public void setCameraFOV(int i) {
    }

    public void setCameraFrom(float f, float f2, float f3) {
    }

    public void setCameraTo(float f, float f2, float f3) {
    }

    public void setCameraUp(float f, float f2, float f3) {
    }

    public void setLightAmbient(int i, float f, float f2, float f3) {
    }

    public void setLightDiffuse(int i, float f, float f2, float f3) {
    }

    public void setLightDirection(int i, float f, float f2, float f3) {
    }

    public void setLightEnabled(int i, boolean z) {
    }

    public void setLightPosition(int i, float f, float f2, float f3) {
    }

    public void setLightSpecular(int i, float f, float f2, float f3) {
    }

    public void setLightType(int i, int i2) {
    }

    public void setMaterial(int i) {
    }

    public void setOrientation(float f, float f2, float f3, float f4) {
    }

    public void setPosition(float f, float f2, float f3) {
    }

    public void setScale(float f, float f2, float f3) {
    }

    public void setTexture(int i, String str) {
    }

    public void unloadTextures() {
    }

    public void paint(fgolGraphics g) {
        glGraphics.drawList.addElement(this);
    }

    public void setPixelShader(String shader) {
    }

    public void setVertexShader(String shader) {
    }

    public void playAnimation(int id) {
    }

    public void updateAnimation(float t) {
    }
}
