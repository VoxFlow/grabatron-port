package com.fgol.lib.gui.control;

import com.fgol.lib.gfx.BaseScreen;
import com.fgol.lib.gui.image.IconImage;
import com.fgol.lib.gui.image.TextImage;
import com.fgol.lib.gui.layout.ScreenLayout;
import com.fgol.platform.graphics.fgolGraphics;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class SliderControl extends GuiControl {
    public IconImage buttonImage;
    public int fp_value;
    public TextImage textLabel;

    public SliderControl(boolean _enabled) {
        super(_enabled);
    }

    public SliderControl(ScreenLayout _menu) {
        super(_menu);
    }

    @Override // com.fgol.lib.gui.control.GuiControl, com.fgol.lib.gui.control.GuiContainer
    public void layout() {
        super.layout();
        this.textLabel.layout();
        this.buttonImage.layout();
    }

    @Override // com.fgol.lib.gui.control.GuiControl, com.fgol.lib.gui.control.GuiContainer
    public void process() {
        int i = 0;
        if (this.buttonImage != null) {
            if (BaseScreen.keysDown(256) && !this.hidden && !this.greyed && this.enabled) {
                if (this.buttonImage.isOver(BaseScreen.pointerX[0], BaseScreen.pointerY[0]) || this.buttonImage.image == 1) {
                    this.buttonImage.image = 1;
                    this.fp_value = ((BaseScreen.pointerX[0] - this.clipRect.x0) * 65536) / this.clipRect.w;
                    if (this.fp_value >= 0) {
                        i = this.fp_value > 65536 ? 65536 : this.fp_value;
                    }
                    this.fp_value = i;
                    execute();
                }
            } else if (this.buttonImage instanceof IconImage) {
                this.buttonImage.image = 0;
            }
            this.buttonImage.clipRect.x0 = (short) ((this.clipRect.x0 + ((this.fp_value * this.clipRect.w) >> 16)) - (this.buttonImage.clipRect.w / 2));
            this.buttonImage.clipRect.y0 = (short) (this.clipRect.y0 + ((this.clipRect.h - this.buttonImage.clipRect.h) / 2));
            if (this.textLabel != null) {
                this.textLabel.clipRect.x0 = (short) (this.clipRect.x0 + ((this.clipRect.w - this.textLabel.clipRect.w) / 2));
                this.textLabel.clipRect.y0 = (short) (this.clipRect.y0 + this.clipRect.h);
            }
        }
    }

    @Override // com.fgol.lib.gui.control.GuiControl, com.fgol.lib.gui.control.GuiContainer
    public void paint(fgolGraphics g) {
        super.paint(g);
        if (!this.hidden) {
            if (this.greyed) {
                g.setBlendColor(1610612735);
            }
            if (this.buttonImage != null) {
                this.buttonImage.paint(g);
            }
            if (this.textLabel != null) {
                this.textLabel.paint(g);
            }
            if (this.greyed) {
                g.setBlendColor(-1);
            }
        }
    }
}
