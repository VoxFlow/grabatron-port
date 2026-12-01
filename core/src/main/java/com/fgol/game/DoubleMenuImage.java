package com.fgol.game;

import com.fgol.lib.gfx.ImageSequence;
import com.fgol.lib.gui.image.IconImage;
import com.fgol.lib.sys.FixedPoint;
import com.fgol.platform.graphics.fgolGraphics;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class DoubleMenuImage extends IconImage {
    static int count = 0;
    private int anchorFlags;
    private int border;
    private int bounce_time;
    private int fpScale;
    public int fp_scale;
    int img_cx;
    int img_cy;
    private boolean m_bDoBounce;
    private MenuImage menuImg2;
    public float scale;
    private short xOffset;
    private short yOffset;

    public DoubleMenuImage(ImageSequence _imgSeq, int _image, ImageSequence _imgSeq2, int _image2) {
        super(_imgSeq, _image);
        this.border = 0;
        this.bounce_time = 0;
        this.m_bDoBounce = false;
        this.fp_scale = 65536;
        this.scale = 1.0f;
        this.xOffset = (short) 0;
        this.yOffset = (short) 0;
        this.anchorFlags = 0;
        this.fpScale = 65536;
        this.menuImg2 = new MenuImage(_imgSeq2, _image2);
        int i = count;
        count = i + 1;
        this.bounce_time = i * 16384;
    }

    public void positionAnchor(int _anchorFlags) {
        this.anchorFlags = _anchorFlags;
        recalculateAnchorOffsets();
    }

    private void recalculateAnchorOffsets() {
        boolean left = (this.anchorFlags & 16) != 0;
        boolean centreHorz = (this.anchorFlags & 1) != 0;
        boolean right = (this.anchorFlags & 32) != 0;
        boolean top = (this.anchorFlags & 64) != 0;
        boolean centreVert = (this.anchorFlags & 2) != 0;
        boolean bottom = (this.anchorFlags & 128) != 0;
        if (left) {
            this.xOffset = (short) 0;
        } else if (right) {
            this.xOffset = (short) (this.clipRect.w - this.menuImg2.clipRect.w);
        } else if (centreHorz) {
            this.xOffset = (short) ((this.clipRect.w / 2) - (this.menuImg2.clipRect.w / 2));
        }
        if (top) {
            this.yOffset = (short) 0;
        } else if (bottom) {
            this.yOffset = (short) (this.clipRect.h - this.menuImg2.clipRect.h);
        } else if (centreVert) {
            this.yOffset = (short) ((this.clipRect.h / 2) - (this.menuImg2.clipRect.h / 2));
        }
    }

    public void initialise() {
        if (this.imgSeq != null) {
            this.clipRect.w = (short) (this.imgSeq.getRectWidth(this.image) + (this.border * 2));
            this.clipRect.h = (short) (this.imgSeq.getRectHeight(this.image) + (this.border * 2));
        }
        this.menuImg2.initialise();
    }

    public void DoBounce(boolean bounceState) {
        this.m_bDoBounce = bounceState;
        if (!this.m_bDoBounce) {
            count = 0;
            this.bounce_time = 0;
        }
    }

    @Override // com.fgol.lib.gui.image.IconImage, com.fgol.lib.gui.control.GuiContainer
    public void paint(fgolGraphics g) {
        if (this.m_bDoBounce) {
            this.bounce_time += GameApp.fp_deltatime / 4;
            while (this.bounce_time < 0) {
                this.bounce_time += 65537;
            }
            while (this.bounce_time > 65536) {
                this.bounce_time -= 65537;
            }
            this.fp_scale = (FixedPoint.sinLut(this.bounce_time * 256) / 8) + 65536;
        }
        this.scale = this.fp_scale * 1.5258789E-5f;
        this.img_cx = this.clipRect.x0 + (this.clipRect.w / 2);
        this.img_cy = this.clipRect.y0 + (this.clipRect.h / 2);
        this.imgSeq.drawImageRotated(g, this.image, this.img_cx, this.img_cy, 0, this.fp_scale, 0);
        this.menuImg2.fp_scale = this.fp_scale;
        recalculateAnchorOffsets();
        short diffFromMidptX = (short) (this.xOffset - (this.clipRect.w / 2));
        short diffFromMidptY = (short) (this.yOffset - (this.clipRect.h / 2));
        short diffFromMidptX2 = (short) (diffFromMidptX * this.scale);
        short diffFromMidptY2 = (short) (diffFromMidptY * this.scale);
        this.xOffset = (short) ((this.clipRect.w / 2) + diffFromMidptX2);
        this.yOffset = (short) ((this.clipRect.h / 2) + diffFromMidptY2);
        this.menuImg2.clipRect.x0 = (short) (this.clipRect.x0 + this.xOffset);
        this.menuImg2.clipRect.y0 = (short) (this.clipRect.y0 + this.yOffset);
        this.menuImg2.paint(g);
    }
}
