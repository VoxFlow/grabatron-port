package com.fgol.platform.graphics;

import java.io.InputStream;
import java.nio.Buffer;

/*
 * Recovered from Android 1.5.5; public members as shipped except the android.graphics.Bitmap field.
 * PLATFORM_ADAPTER (COMPAT_DEBT D1a): GPU upload / delete go to an optional listener (the renderer, stage 4);
 * CPU-canvas images (createImage(w, h) + getGraphics) and pixel read-back are not ported yet.
 */
public class fgolImage {
    /** Receives the original SimpleGLRenderer.markImageForUpload / markImageForDeletion calls. */
    public interface UploadListener {
        void upload(fgolImage img);
        void delete(fgolImage img);
    }

    public static UploadListener uploadListener = null;

    public static int dynamicImageCount = 0;
    public int compressedFormat;
    public Buffer compressedTexture;
    public String filename;
    public float ooHeight;
    public float ooWidth;
    public int origHeight;
    public int origWidth;
    public int resourceID;
    public String strTextureFormat;
    public int vramFootprint;
    public boolean isDynamic = false;
    public boolean invalidated = false;
    public boolean pointSampling = false;
    public int pixelFormat = -1;
    public boolean alpha = false;

    public static fgolImage createImage(int width, int height) {
        fgolImage img = new fgolImage(0);
        img.origWidth = width;
        img.origHeight = height;
        img.resourceID = 511;
        img.isDynamic = true;
        return img;
    }

    public static fgolImage createImage(fgolImage source) {
        return new fgolImage(source.resourceID);
    }

    public static fgolImage createImage(byte[] imageData, int imageOffset, int imageLength) {
        return createImage(16, 16);
    }

    public static fgolImage createImage(InputStream stream) {
        return createImage(16, 16);
    }

    public static fgolImage createImage(String name) {
        fgolImage img = ImageLoader.createImage(name);
        if (img != null && uploadListener != null) {
            uploadListener.upload(img);
        }
        return img;
    }

    public static fgolImage createRGBImage(int[] rgb, int width, int height, boolean processAlpha) {
        return createImage(16, 16);
    }

    public static fgolImage createImage(fgolImage bitmap, int x, int y, int width, int height, int transform) {
        return createImage(16, 16);
    }

    /** Stand-in for the original fgolImage(Bitmap, int). */
    public fgolImage(int resourceID) {
        this.resourceID = resourceID;
    }

    public fgolImage(Buffer buffer, int resourceID) {
        this.resourceID = 0;
        this.compressedTexture = buffer;
        this.resourceID = resourceID;
    }

    public void reload() {
        fgolImage freshImg = ImageLoader.createImage(this.filename);
        if (freshImg != null) {
            this.compressedTexture = freshImg.compressedTexture;
        }
    }

    public void deleteFromGraphicsMemory() {
        if (uploadListener != null) {
            uploadListener.delete(this);
        }
    }

    public void invalidate() {
        this.invalidated = true;
    }

    public cpuGraphics getGraphics() {
        throw new UnsupportedOperationException("stage 4: CPU canvas backend");
    }

    public int getWidth() {
        return this.origWidth;
    }

    public int getHeight() {
        return this.origHeight;
    }

    public void getRGB(int[] rgbData, int offset, int scanlength, int x, int y, int width, int height) {
        throw new UnsupportedOperationException("stage 4: pixel read-back backend");
    }

    public boolean isMutable() {
        throw new UnsupportedOperationException("stage 4: CPU canvas backend");
    }
}
