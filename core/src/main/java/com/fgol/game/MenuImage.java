package com.fgol.game;

import com.fgol.lib.gfx.ImageSequence;
import com.fgol.lib.gui.image.IconImage;
import com.fgol.lib.sys.FixedPoint;
import com.fgol.platform.graphics.fgolGraphics;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class MenuImage extends IconImage {
    static int count = 0;
    private int border;
    private int bounce_time;
    public int fp_scale;
    private boolean m_bDoBounce;

    public MenuImage(ImageSequence _imgSeq, int _image) {
        super(_imgSeq, _image);
        this.border = 0;
        this.bounce_time = 0;
        this.m_bDoBounce = false;
        this.fp_scale = 65536;
        int i = count;
        count = i + 1;
        this.bounce_time = i * 16384;
    }

    public void initialise() {
        if (this.imgSeq != null) {
            this.clipRect.w = (short) (this.imgSeq.getRectWidth(this.image) + (this.border * 2));
            this.clipRect.h = (short) (this.imgSeq.getRectHeight(this.image) + (this.border * 2));
        }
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
        this.imgSeq.drawImageScaledClipped(g, this.image, (this.clipRect.w / 2) + this.clipRect.x0, (this.clipRect.h / 2) + this.clipRect.y0, this.fp_scale, 0);
    }
}
