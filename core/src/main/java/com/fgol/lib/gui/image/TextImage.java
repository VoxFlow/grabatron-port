package com.fgol.lib.gui.image;

import com.fgol.lib.gfx.BaseScreen;
import com.fgol.lib.gui.BitmapFont;
import com.fgol.lib.gui.control.GuiContainer;
import com.fgol.platform.graphics.fgolGraphics;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class TextImage extends GuiContainer {
    public int colour;
    public BitmapFont font;
    public int fp_scale;
    public String text;
    public boolean visible;

    public TextImage() {
        this.fp_scale = 65536;
        this.colour = -1;
        this.visible = true;
        this.text = "";
    }

    public TextImage(BitmapFont _font, String _text) {
        this.fp_scale = 65536;
        this.colour = -1;
        this.visible = true;
        this.font = _font;
        setText(_text);
    }

    public TextImage(BitmapFont _font, String _text, int _fp_scale) {
        this.fp_scale = 65536;
        this.colour = -1;
        this.visible = true;
        this.font = _font;
        this.fp_scale = _fp_scale;
        setText(_text);
    }

    public TextImage(BitmapFont _font, String _text, int _fp_scale, int _colour) {
        this.fp_scale = 65536;
        this.colour = -1;
        this.visible = true;
        this.font = _font;
        this.fp_scale = _fp_scale;
        this.colour = _colour;
        setText(_text);
    }

    @Override // com.fgol.lib.gui.control.GuiContainer
    public void layout() {
        if (this.font != null) {
            this.clipRect.w = (short) ((this.font.getTextWidth(this.text) * this.fp_scale) >> 16);
            this.clipRect.h = (short) ((this.font.getFontHeight() * this.fp_scale) >> 16);
        }
    }

    public void setText(String _text) {
        if (this.font.uppercaseOnly) {
            this.text = BitmapFont.slgToUpperCase(_text);
        } else {
            this.text = _text;
        }
        layout();
    }

    @Override // com.fgol.lib.gui.control.GuiContainer
    public void paint(fgolGraphics g) {
        if (this.visible) {
            int old_colour = g.getBlendColor();
            if (this.colour != -1) {
                g.setBlendColor(this.colour);
            }
            this.font.drawTextWithScale(g, this.text, this.clipRect.x0, this.clipRect.y0, BaseScreen.visibleRect, this.fp_scale);
            if (this.colour != -1) {
                g.setBlendColor(old_colour);
            }
        }
    }
}
