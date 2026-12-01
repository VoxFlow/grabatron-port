package com.fgol.lib.gfx;

import com.fgol.lib.sys.FixedPoint;
import com.fgol.platform.graphics.fgolGraphics;
import com.fgol.platform.graphics.fgolImage;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class GfxUtils {
    private static int colour = -1;
    public static final int rgbToGreyR = FixedPoint.stringToFP("0.30") / 3;
    public static final int rgbToGreyG = FixedPoint.stringToFP("0.59") / 3;
    public static final int rgbToGreyB = FixedPoint.stringToFP("0.11") / 3;

    public static final void fillRectClipped(fgolGraphics g, int x0, int y0, int w, int h) {
        int y1;
        int y2;
        if (y0 < BaseScreen.visibleRect.y0) {
            y1 = BaseScreen.visibleRect.y0;
        } else {
            y1 = y0 > BaseScreen.visibleRect.y0 + BaseScreen.visibleRect.h ? BaseScreen.visibleRect.y0 + BaseScreen.visibleRect.h : y0;
        }
        if (y0 + h < BaseScreen.visibleRect.y0) {
            y2 = BaseScreen.visibleRect.y0;
        } else {
            y2 = y0 + h > BaseScreen.visibleRect.y0 + BaseScreen.visibleRect.h ? BaseScreen.visibleRect.y0 + BaseScreen.visibleRect.h : y0 + h;
        }
        g.fillRect(x0, y1, w, y2 - y1);
    }

    public static final void drawCircle(fgolGraphics g, int x, int y, int r, int points) {
        int x0 = 0;
        int y0 = 0;
        int fp_r = r << 16;
        int fp_i_to_angle = (int) (1099511627776L / ((long) (points << 16)));
        for (int i = 0; i <= points; i++) {
            int fp_i = i << 16;
            int x1 = FixedPoint.sinLut((int) ((((long) fp_i) * ((long) fp_i_to_angle)) >> 16));
            int y1 = FixedPoint.sinLut(((int) ((((long) fp_i) * ((long) fp_i_to_angle)) >> 16)) + 4194304);
            int x2 = x + (((int) ((((long) x1) * ((long) fp_r)) >> 16)) >> 16);
            int y2 = y + (((int) ((((long) y1) * ((long) fp_r)) >> 16)) >> 16);
            if (i > 0) {
                g.drawLine(x0, y0, x2, y2);
            }
            x0 = x2;
            y0 = y2;
        }
    }

    public static final void drawPoint(fgolGraphics g, int x, int y) {
        g.drawLine(x - 1, y, x + 1, y);
        g.drawLine(x, y - 1, x, y + 1);
    }

    public static void setColor(fgolGraphics g, int col) {
        colour = (-16777216) | col;
        g.setColor(colour);
    }

    public static void drawTriangle(fgolGraphics g, int x0, int y0, int x1, int y1, int x2, int y2) {
        g.fillTriangle(x0, y0, x1, y1, x2, y2);
    }

    public static final void drawCrossHatch(fgolGraphics g, int col, int x0, int y0, int w, int h) {
        g.setColor(col);
        for (int x = 0; x < w; x += 2) {
            g.drawLine(x0 + x, y0, x0 + x + w, y0 + w);
        }
        for (int y = 0; y < h; y += 2) {
            g.drawLine(x0, y0 + y, x0 + h, y0 + y + h);
        }
    }

    public static final int lerpColour(int t, int rgb0, int rgb1) {
        int red = ((rgb1 >> 16) & 255) - ((rgb0 >> 16) & 255);
        int green = ((rgb1 >> 8) & 255) - ((rgb0 >> 8) & 255);
        int blue = (rgb1 & 255) - (rgb0 & 255);
        return (-16777216) | ((((((int) ((((long) (red << 16)) * ((long) t)) >> 16)) >> 16) + ((rgb0 >> 16) & 255)) & 255) << 16) | ((((((int) ((((long) (green << 16)) * ((long) t)) >> 16)) >> 16) + ((rgb0 >> 8) & 255)) & 255) << 8) | (((((int) ((((long) (blue << 16)) * ((long) t)) >> 16)) >> 16) + (rgb0 & 255)) & 255);
    }

    public static final int modulateColour(int rgb0, int rgb1) {
        int red = (((rgb1 >> 16) & 255) * ((rgb0 >> 16) & 255)) >> 8;
        int green = (((rgb1 >> 8) & 255) * ((rgb0 >> 8) & 255)) >> 8;
        int blue = ((rgb1 & 255) * (rgb0 & 255)) >> 8;
        return (-16777216) | ((red & 255) << 16) | ((green & 255) << 8) | (blue & 255);
    }

    public static final int lerpColourWithAlpha(int t, int rgb0, int rgb1) {
        int red = ((rgb1 >> 16) & 255) - ((rgb0 >> 16) & 255);
        int green = ((rgb1 >> 8) & 255) - ((rgb0 >> 8) & 255);
        int blue = (rgb1 & 255) - (rgb0 & 255);
        int alpha = ((rgb1 >> 24) & 255) - ((rgb0 >> 24) & 255);
        return ((((((int) ((((long) (alpha << 16)) * ((long) t)) >> 16)) >> 16) + ((rgb0 >> 24) & 255)) & 255) << 24) | ((((((int) ((((long) (red << 16)) * ((long) t)) >> 16)) >> 16) + ((rgb0 >> 16) & 255)) & 255) << 16) | ((((((int) ((((long) (green << 16)) * ((long) t)) >> 16)) >> 16) + ((rgb0 >> 8) & 255)) & 255) << 8) | (((((int) ((((long) (blue << 16)) * ((long) t)) >> 16)) >> 16) + (rgb0 & 255)) & 255);
    }

    public static final int[] resampleImage(fgolImage src, int dst_width, int dst_height) {
        if (src == null) {
            return null;
        }
        int src_width = src.getWidth();
        int src_height = src.getHeight();
        try {
            int[] src_rgb = new int[src_width * src_height];
            if (src_rgb == null) {
                return null;
            }
            src.getRGB(src_rgb, 0, src_width, 0, 0, src_width, src_height);
            int[] dst_rgb = new int[dst_width * dst_height];
            int fp_scale_x = (int) ((((long) (src_width << 16)) << 16) / ((long) (dst_width << 16)));
            int fp_scale_y = (int) ((((long) (src_height << 16)) << 16) / ((long) (dst_height << 16)));
            for (int y = 0; y < dst_height; y++) {
                for (int x = 0; x < dst_width; x++) {
                    int count = 0;
                    long r = 0;
                    long g = 0;
                    long b = 0;
                    for (int y0 = (y * fp_scale_y) >> 16; y0 < (((y + 1) * fp_scale_y) >> 16); y0++) {
                        for (int x0 = (x * fp_scale_x) >> 16; x0 < (((x + 1) * fp_scale_x) >> 16); x0++) {
                            int pixel = src_rgb[(y0 * src_width) + x0];
                            r += (long) ((pixel >> 16) & 255);
                            g += (long) ((pixel >> 8) & 255);
                            b += (long) (pixel & 255);
                            count++;
                        }
                    }
                    if (count == 0) {
                        int y1 = (y * fp_scale_y) >> 16;
                        int x1 = (x * fp_scale_x) >> 16;
                        int pixel2 = src_rgb[(y1 * src_width) + x1];
                        r = (pixel2 >> 16) & 255;
                        g = (pixel2 >> 8) & 255;
                        b = pixel2 & 255;
                        count = 1;
                    }
                    int ir = (int) (r / ((long) count));
                    int ig = (int) (g / ((long) count));
                    int ib = (int) (b / ((long) count));
                    dst_rgb[(y * dst_width) + x] = (-16777216) | ((ir & 255) << 16) | ((ig & 255) << 8) | (ib & 255);
                }
            }
            return dst_rgb;
        } catch (Exception e) {
            return null;
        }
    }

    public void colourizePng(byte[] png_file, int colour2) {
        int palOffset = 0;
        for (int i = 0; i < png_file.length - 4; i++) {
            if (png_file[i] == 80 && png_file[i + 1] == 76 && png_file[i + 2] == 84) {
                palOffset = i;
                break;
            }
        }
        int dataOffset = palOffset - 4;
        int numColors = (((png_file[dataOffset] & 255) << 24) | ((png_file[dataOffset + 1] & 255) << 16) | ((png_file[dataOffset + 2] & 255) << 8) | (png_file[dataOffset + 3] & 255)) & (-1);
        int dataOffset2 = dataOffset + 8;
        int r = (colour2 >> 16) & 255;
        int g = (colour2 >> 8) & 255;
        int b = colour2 & 255;
        for (int i2 = dataOffset2; i2 < dataOffset2 + numColors; i2 += 3) {
            int r_c = png_file[i2] & 255;
            int g_c = png_file[i2 + 1] & 255;
            int b_c = png_file[i2 + 2] & 255;
            png_file[i2] = (byte) ((r * r_c) >> 8);
            png_file[i2 + 1] = (byte) ((g * g_c) >> 8);
            png_file[i2 + 2] = (byte) ((b * b_c) >> 8);
        }
    }

    public static final fgolImage createDarkImage(fgolImage image, int x0, int y0, int w, int h) {
        int area = w * h;
        try {
            int[] rgb = new int[area];
            if (rgb == null) {
                return null;
            }
            image.getRGB(rgb, 0, image.getWidth(), x0, y0, w, h);
            for (int i = 0; i < area; i++) {
                int old = rgb[i];
                int grey = (((rgbToGreyR * ((old >> 16) & 255)) + (rgbToGreyG * ((old >> 8) & 255))) + (rgbToGreyB * (old & 255))) >> 16;
                int old2 = lerpColour(16384, (-16777216) | ((grey & 255) << 16) | ((grey & 255) << 8) | (grey & 255), old);
                int r = (old2 >> 16) & 255;
                int g = (old2 >> 8) & 255;
                int b = old2 & 255;
                rgb[i] = (-16777216) | (((r - (r >> 2)) & 255) << 16) | (((g - (g >> 2)) & 255) << 8) | ((b - (b >> 2)) & 255);
            }
            return fgolImage.createRGBImage(rgb, w, h, false);
        } catch (Exception e) {
            return null;
        }
    }
}
