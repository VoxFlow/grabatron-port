package com.fgol.lib.gfx;

import com.fgol.platform.graphics.cpuGraphics;
import com.fgol.platform.graphics.fgolGraphics;
import com.fgol.platform.graphics.fgolImage;
import java.util.Vector;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class ImageSequence {
    public static final int IS_HEIGHT = 3;
    public static final int IS_MAX = 8;
    public static final int IS_OFFSETX = 4;
    public static final int IS_OFFSETY = 5;
    public static final int IS_ORIGHEIGHT = 7;
    public static final int IS_ORIGWIDTH = 6;
    public static final int IS_SHIFT = 3;
    public static final int IS_WIDTH = 2;
    public static final int IS_X = 0;
    public static final int IS_Y = 1;
    public short[] clipRects;
    public byte clipRectsStride;
    public int currentFrame;
    byte flags;
    public fgolImage[] imageFrame;
    public byte[] imageIndex;
    public int numFrames;
    public Vector vecImageFilenames = new Vector();
    private static int[] tempClip = new int[4];
    private static int[] clip = new int[4];

    public void setup(byte lFlags, int lFrames, int liTotalNumPages) {
        this.flags = lFlags;
        this.numFrames = lFrames;
        this.clipRectsStride = (this.flags & 2) != 0 ? (byte) 8 : (byte) 4;
        this.clipRects = new short[this.numFrames * this.clipRectsStride];
        if (liTotalNumPages > 1) {
            this.imageIndex = new byte[this.numFrames];
        }
        this.imageFrame = new fgolImage[liTotalNumPages];
    }

    public short getRectWidth(int frame) {
        return (this.flags & 2) != 0 ? this.clipRects[(this.clipRectsStride * frame) + 6] : this.clipRects[(this.clipRectsStride * frame) + 2];
    }

    public short getRectHeight(int frame) {
        return (this.flags & 2) != 0 ? this.clipRects[(this.clipRectsStride * frame) + 7] : this.clipRects[(this.clipRectsStride * frame) + 3];
    }

    public short getClipRectX(int frame) {
        return this.clipRects[(this.clipRectsStride * frame) + 0];
    }

    public short getClipRectY(int frame) {
        return this.clipRects[(this.clipRectsStride * frame) + 1];
    }

    public short getClipRectWidth(int frame) {
        return this.clipRects[(this.clipRectsStride * frame) + 2];
    }

    public short getClipRectHeight(int frame) {
        return this.clipRects[(this.clipRectsStride * frame) + 3];
    }

    private short getOffsetX(int frame) {
        if ((this.flags & 2) != 0) {
            return this.clipRects[(this.clipRectsStride * frame) + 4];
        }
        return (short) 0;
    }

    private short getOffsetY(int frame) {
        if ((this.flags & 2) != 0) {
            return this.clipRects[(this.clipRectsStride * frame) + 5];
        }
        return (short) 0;
    }

    public void setRect(int frame, int x0, int y0, int w, int h, int offsetX, int offsetY, int originalWidth, int originalHeight) {
        if ((this.flags & 2) != 0) {
            this.clipRects[(this.clipRectsStride * frame) + 0] = (short) x0;
            this.clipRects[(this.clipRectsStride * frame) + 1] = (short) y0;
            this.clipRects[(this.clipRectsStride * frame) + 4] = (short) offsetX;
            this.clipRects[(this.clipRectsStride * frame) + 5] = (short) offsetY;
            this.clipRects[(this.clipRectsStride * frame) + 2] = (short) originalWidth;
            this.clipRects[(this.clipRectsStride * frame) + 3] = (short) originalHeight;
            this.clipRects[(this.clipRectsStride * frame) + 6] = (short) w;
            this.clipRects[(this.clipRectsStride * frame) + 7] = (short) h;
            return;
        }
        this.clipRects[(this.clipRectsStride * frame) + 0] = (short) x0;
        this.clipRects[(this.clipRectsStride * frame) + 1] = (short) y0;
        this.clipRects[(this.clipRectsStride * frame) + 2] = (short) w;
        this.clipRects[(this.clipRectsStride * frame) + 3] = (short) h;
    }

    public void copyRect(int dst_frame, ImageSequence other, int src_frame) {
        this.clipRects[(this.clipRectsStride * dst_frame) + 0] = other.clipRects[(this.clipRectsStride * src_frame) + 0];
        this.clipRects[(this.clipRectsStride * dst_frame) + 1] = other.clipRects[(this.clipRectsStride * src_frame) + 1];
        this.clipRects[(this.clipRectsStride * dst_frame) + 2] = other.clipRects[(this.clipRectsStride * src_frame) + 2];
        this.clipRects[(this.clipRectsStride * dst_frame) + 3] = other.clipRects[(this.clipRectsStride * src_frame) + 3];
        if ((this.flags & 2) != 0 && (other.flags & 2) != 0) {
            this.clipRects[(this.clipRectsStride * dst_frame) + 4] = other.clipRects[(this.clipRectsStride * src_frame) + 4];
            this.clipRects[(this.clipRectsStride * dst_frame) + 5] = other.clipRects[(this.clipRectsStride * src_frame) + 5];
            this.clipRects[(this.clipRectsStride * dst_frame) + 6] = other.clipRects[(this.clipRectsStride * src_frame) + 6];
            this.clipRects[(this.clipRectsStride * dst_frame) + 7] = other.clipRects[(this.clipRectsStride * src_frame) + 7];
        }
    }

    public int addImageIfNew(String filename) {
        int i = getImageIndex(filename);
        if (i == -1) {
            int i2 = this.vecImageFilenames.size();
            this.vecImageFilenames.addElement(filename);
            return i2;
        }
        return i;
    }

    public int getImageIndex(String filename) {
        for (int i = 0; i < this.vecImageFilenames.size(); i++) {
            String str = (String) this.vecImageFilenames.elementAt(i);
            if (str.equals(filename)) {
                return i;
            }
        }
        return -1;
    }

    public fgolImage getImage(int frame) {
        return this.imageIndex == null ? this.imageFrame[0] : this.imageFrame[this.imageIndex[frame]];
    }

    public static ImageSequence createFromImage(String filename) {
        ImageSequence seq = new ImageSequence();
        if (filename.startsWith("/")) {
            filename = filename.substring(1, filename.length());
        }
        seq.vecImageFilenames = new Vector();
        seq.addImageIfNew(filename);
        seq.setup((byte) 0, 1, 1);
        seq.imageFrame[0] = ImageSet.loadImage("/" + filename);
        if (seq.imageFrame[0] != null) {
            seq.setRect(0, 0, 0, seq.imageFrame[0].getWidth(), seq.imageFrame[0].getHeight(), 0, 0, 0, 0);
        } else {
            seq.setRect(0, 0, 0, 0, 0, 0, 0, 0, 0);
        }
        return seq;
    }

    public static ImageSequence createFromImage(fgolImage image) {
        ImageSequence seq = new ImageSequence();
        seq.setup((byte) 0, 1, 1);
        seq.imageFrame[0] = image;
        if (seq.imageFrame[0] != null) {
            seq.setRect(0, 0, 0, image.getWidth(), image.getHeight(), 0, 0, 0, 0);
            seq.numFrames = 1;
            return seq;
        }
        seq.setRect(0, 0, 0, 0, 0, 0, 0, 0, 0);
        return null;
    }

    public static ImageSequence createBlank(int width, int height, int frames, byte flags) {
        try {
            ImageSequence seq = new ImageSequence();
            seq.setup(flags, frames, 1);
            for (int i = 0; i < frames; i++) {
                seq.clipRects[(seq.clipRectsStride * i) + 0] = (short) ((i * width) / frames);
                seq.clipRects[(seq.clipRectsStride * i) + 1] = 0;
                seq.clipRects[(seq.clipRectsStride * i) + 2] = (short) (width / frames);
                seq.clipRects[(seq.clipRectsStride * i) + 3] = (short) height;
            }
            seq.imageFrame[0] = fgolImage.createImage(width, height);
            return seq;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public void copyFrame(ImageSequence seq, int src_frame, int dst_frame) {
        try {
            setRect(dst_frame, dst_frame * seq.getClipRectWidth(src_frame), 0, seq.getClipRectWidth(src_frame), seq.getClipRectHeight(src_frame), seq.getOffsetX(src_frame), seq.getOffsetY(src_frame), seq.getRectWidth(src_frame), seq.getRectHeight(src_frame));
            if (seq.getImage(src_frame) != null) {
                cpuGraphics g = getImage(dst_frame).getGraphics();
                seq.drawImage(g, src_frame, getClipRectX(dst_frame), getClipRectY(dst_frame));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void copyFrame(fgolImage imgSrc, int dst_frame) {
        try {
            cpuGraphics g = getImage(dst_frame).getGraphics();
            g.drawImage(imgSrc, getClipRectX(dst_frame), 0);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void drawIntoFrame(fgolImage src_img, int dst_frame) {
        try {
            setRect(dst_frame, dst_frame * src_img.getWidth(), 0, src_img.getWidth(), src_img.getHeight(), 0, 0, 0, 0);
            cpuGraphics g = getImage(dst_frame).getGraphics();
            g.drawImage(src_img, src_img.getWidth() * dst_frame, 0);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void unload() {
        for (int i = 0; i < this.imageFrame.length; i++) {
            if (this.imageFrame[i] != null) {
                this.imageFrame[i].deleteFromGraphicsMemory();
            }
            this.imageFrame[i] = null;
        }
    }

    public void reload() {
        for (int i = 0; i < this.vecImageFilenames.size(); i++) {
            String filename = (String) this.vecImageFilenames.elementAt(i);
            if (this.imageFrame[i] == null) {
                this.imageFrame[i] = ImageSet.loadImage("/" + filename);
            }
        }
    }

    public void drawImage(fgolGraphics g, int frame, int x, int y) {
        tempClip[0] = BaseScreen.visibleRect.x0;
        tempClip[1] = BaseScreen.visibleRect.y0;
        tempClip[2] = BaseScreen.visibleRect.w;
        tempClip[3] = BaseScreen.visibleRect.h;
        drawImageClipped(g, frame, x, y, tempClip);
    }

    public void drawImageCropEdges(fgolGraphics g, int frame, int x, int y) {
        if (getImage(frame) != null) {
            if ((this.flags & 2) != 0) {
                x += getOffsetX(frame);
                y += getOffsetY(frame);
            }
            tempClip[0] = BaseScreen.visibleRect.x0;
            tempClip[1] = BaseScreen.visibleRect.y0;
            tempClip[2] = BaseScreen.visibleRect.w;
            tempClip[3] = BaseScreen.visibleRect.h;
            int[] rect = tempClip;
            clip[0] = x > rect[0] ? x : rect[0];
            clip[1] = y > rect[1] ? y : rect[1];
            int w = (getClipRectX(frame) + getClipRectWidth(frame) < getImage(frame).getWidth() ? getClipRectX(frame) + getClipRectWidth(frame) : getImage(frame).getWidth()) - getClipRectX(frame);
            int h = (getClipRectY(frame) + getClipRectHeight(frame) < getImage(frame).getHeight() ? getClipRectY(frame) + getClipRectHeight(frame) : getImage(frame).getHeight()) - getClipRectY(frame);
            clip[2] = (x + w < rect[0] + rect[2] ? x + w : rect[0] + rect[2]) - clip[0];
            clip[3] = (y + h < rect[1] + rect[3] ? y + h : rect[1] + rect[3]) - clip[1];
            if (clip[2] > 0 && clip[3] > 0) {
                g.drawRegion(getImage(frame), getClipRectX(frame) + (clip[0] - x) + 1, getClipRectY(frame) + (clip[1] - y) + 1, clip[2] - 2, clip[3] - 2, 0, clip[0], clip[1]);
            }
        }
    }

    public void drawImageTrans(fgolGraphics g, int frame, int x, int y, int trans) {
        if (getImage(frame) != null) {
            if ((this.flags & 2) != 0) {
                x += getOffsetX(frame);
                y += getOffsetY(frame);
            }
            if (getClipRectWidth(frame) + x > BaseScreen.visibleRect.x0 && x - BaseScreen.visibleRect.x0 < BaseScreen.displayWidth && getClipRectHeight(frame) + y > BaseScreen.visibleRect.y0 && y - BaseScreen.visibleRect.y0 < BaseScreen.displayHeight) {
                g.drawRegion(getImage(frame), getClipRectX(frame), getClipRectY(frame), getClipRectWidth(frame), getClipRectHeight(frame), trans, x, y);
            }
        }
    }

    public void drawImageStretched(fgolGraphics g, int frame, int x, int y, int trans, int w, int h) {
        if (getImage(frame) != null) {
            if ((this.flags & 2) != 0) {
                x += getOffsetX(frame);
                y += getOffsetY(frame);
            }
            if (x + w > BaseScreen.visibleRect.x0 && x - BaseScreen.visibleRect.x0 < BaseScreen.displayWidth && y + h > BaseScreen.visibleRect.y0 && y - BaseScreen.visibleRect.y0 < BaseScreen.displayHeight) {
                g.drawRegionStretched(getImage(frame), getClipRectX(frame), getClipRectY(frame), getClipRectWidth(frame), getClipRectHeight(frame), trans, x, y, w, h);
            }
        }
    }

    public void drawImageStretchedUVNudge(fgolGraphics g, int frame, int x, int y, int trans, int w, int h) {
        if (getImage(frame) != null) {
            if ((this.flags & 2) != 0) {
                x += getOffsetX(frame);
                y += getOffsetY(frame);
            }
            if (x + w > BaseScreen.visibleRect.x0 && x - BaseScreen.visibleRect.x0 < BaseScreen.displayWidth && y + h > BaseScreen.visibleRect.y0 && y - BaseScreen.visibleRect.y0 < BaseScreen.displayHeight) {
                g.drawRegionStretched(getImage(frame), getClipRectX(frame) + 1, getClipRectY(frame) + 1, getClipRectWidth(frame) - 2, getClipRectHeight(frame) - 2, trans, x, y, w, h);
            }
        }
    }

    public void drawImageStretched2(fgolGraphics g, int frame, int x, int y, int trans, int w, int h, boolean bOffsetY, int offsetY) {
        if (getImage(frame) != null) {
            if ((this.flags & 2) != 0) {
                x += getOffsetX(frame);
                y += getOffsetY(frame);
            }
            if (x + w > BaseScreen.visibleRect.x0 && x - BaseScreen.visibleRect.x0 < BaseScreen.displayWidth && y + h > BaseScreen.visibleRect.y0 && y - BaseScreen.visibleRect.y0 < BaseScreen.displayHeight) {
                g.drawRegionStretched(getImage(frame), getClipRectX(frame), getClipRectY(frame) + (bOffsetY ? offsetY : 0), getClipRectWidth(frame), getClipRectHeight(frame) - offsetY, trans, x, y, w, h);
            }
        }
    }

    public void drawImageScaledClipped(fgolGraphics g, int frame, int cx, int cy, int fp_scale, int trans) {
        if (getImage(frame) != null) {
            int fp_x = (cx << 16) - ((getRectWidth(frame) * fp_scale) >> 1);
            int fp_y = (cy << 16) - ((getRectHeight(frame) * fp_scale) >> 1);
            if ((this.flags & 2) != 0) {
                fp_x += getOffsetX(frame) * fp_scale;
                fp_y += getOffsetY(frame) * fp_scale;
            }
            int x = fp_x >> 16;
            int y = fp_y >> 16;
            int w = getClipRectWidth(frame);
            int h = getClipRectHeight(frame);
            int sw = (fp_scale * w) >> 16;
            int sh = (fp_scale * h) >> 16;
            clip[0] = x > BaseScreen.visibleRect.x0 ? x : BaseScreen.visibleRect.x0;
            clip[1] = y > BaseScreen.visibleRect.y0 ? y : BaseScreen.visibleRect.y0;
            int _w = (getClipRectX(frame) + getClipRectWidth(frame) < getImage(frame).getWidth() ? getClipRectX(frame) + getClipRectWidth(frame) : getImage(frame).getWidth()) - getClipRectX(frame);
            int _h = (getClipRectY(frame) + getClipRectHeight(frame) < getImage(frame).getHeight() ? getClipRectY(frame) + getClipRectHeight(frame) : getImage(frame).getHeight()) - getClipRectY(frame);
            clip[2] = (x + sw < BaseScreen.visibleRect.x0 + BaseScreen.visibleRect.w ? x + sw : BaseScreen.visibleRect.x0 + BaseScreen.visibleRect.w) - clip[0];
            clip[3] = (y + sh < BaseScreen.visibleRect.y0 + BaseScreen.visibleRect.h ? y + sh : BaseScreen.visibleRect.y0 + BaseScreen.visibleRect.h) - clip[1];
            int dy0 = (clip[1] - y) << 16;
            int dy1 = (sh - clip[3]) << 16;
            int dy2 = ((int) ((((long) dy0) << 16) / ((long) fp_scale))) >> 16;
            int dy3 = ((int) ((((long) dy1) << 16) / ((long) fp_scale))) >> 16;
            if (clip[2] > 0 && clip[3] > 0) {
                g.drawRegionStretched(getImage(frame), getClipRectX(frame), getClipRectY(frame) + dy2, _w, _h - dy3, trans, clip[0], clip[1], clip[2], clip[3]);
            }
        }
    }

    public void drawImageScaled(fgolGraphics g, int frame, int cx, int cy, int fp_scale, int trans) {
        if (getImage(frame) != null) {
            int fp_x = (cx << 16) - ((getRectWidth(frame) * fp_scale) >> 1);
            int fp_y = (cy << 16) - ((getRectHeight(frame) * fp_scale) >> 1);
            if ((this.flags & 2) != 0) {
                fp_x += getOffsetX(frame) * fp_scale;
                fp_y += getOffsetY(frame) * fp_scale;
            }
            int x = fp_x >> 16;
            int y = fp_y >> 16;
            int w = getClipRectWidth(frame);
            int h = getClipRectHeight(frame);
            int sw = (fp_scale * w) >> 16;
            int sh = (fp_scale * h) >> 16;
            if (x + sw > BaseScreen.visibleRect.x0 && x - BaseScreen.visibleRect.x0 < BaseScreen.displayWidth && y + sh > BaseScreen.visibleRect.y0 && y - BaseScreen.visibleRect.y0 < BaseScreen.displayHeight) {
                g.drawRegionStretched(getImage(frame), getClipRectX(frame) + 1, getClipRectY(frame) + 1, w - 2, h - 2, trans, x, y, sw, sh);
            }
        }
    }

    public void drawImageRotated(fgolGraphics g, int frame, int cx, int cy, int fp_zrot, int fp_scale, int trans) {
        if (getImage(frame) != null) {
            if ((this.flags & 2) != 0) {
                int fp_halfscale = (int) ((((long) fp_scale) * 32768) >> 16);
                int fp_ox = fp_halfscale * (getOffsetX(frame) - ((getRectWidth(frame) - getClipRectWidth(frame)) - getOffsetX(frame)));
                int fp_oy = fp_halfscale * (getOffsetY(frame) - ((getRectHeight(frame) - getClipRectHeight(frame)) - getOffsetY(frame)));
                cx += fp_ox >> 16;
                cy += fp_oy >> 16;
            }
            g.drawSpriteRotated(getImage(frame), getClipRectX(frame), getClipRectY(frame), getClipRectWidth(frame), getClipRectHeight(frame), trans, cx, cy, fp_zrot, fp_scale);
        }
    }

    public void drawImageClipped(fgolGraphics g, int frame, int x, int y, int[] rect) {
        if (getImage(frame) != null) {
            if ((this.flags & 2) != 0) {
                x += getOffsetX(frame);
                y += getOffsetY(frame);
            }
            clip[0] = x > rect[0] ? x : rect[0];
            clip[1] = y > rect[1] ? y : rect[1];
            int w = (getClipRectX(frame) + getClipRectWidth(frame) < getImage(frame).getWidth() ? getClipRectX(frame) + getClipRectWidth(frame) : getImage(frame).getWidth()) - getClipRectX(frame);
            int h = (getClipRectY(frame) + getClipRectHeight(frame) < getImage(frame).getHeight() ? getClipRectY(frame) + getClipRectHeight(frame) : getImage(frame).getHeight()) - getClipRectY(frame);
            clip[2] = (x + w < rect[0] + rect[2] ? x + w : rect[0] + rect[2]) - clip[0];
            clip[3] = (y + h < rect[1] + rect[3] ? y + h : rect[1] + rect[3]) - clip[1];
            if (clip[2] > 0 && clip[3] > 0) {
                g.drawRegion(getImage(frame), (clip[0] - x) + getClipRectX(frame), (clip[1] - y) + getClipRectY(frame), clip[2], clip[3], 0, clip[0], clip[1]);
            }
        }
    }
}
