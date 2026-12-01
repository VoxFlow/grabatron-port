package com.fgol.lib.gui.image;

import com.fgol.lib.gui.BitmapFont;
import com.fgol.lib.gui.control.GuiContainer;
import com.fgol.lib.gui.layout.TextLayout;
import com.fgol.platform.graphics.fgolGraphics;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class TextLayoutImage extends GuiContainer {
    public boolean visible = true;
    public TextLayout textLayout = new TextLayout();

    public TextLayoutImage(int layoutFlags) {
        this.textLayout.iLayoutFlags = layoutFlags;
    }

    public TextLayoutImage(int layoutFlags, BitmapFont font, String text) {
        this.textLayout.iLayoutFlags = layoutFlags;
        this.textLayout.iLineHeight = font.getFontHeight();
        this.textLayout.formatText(font, text, 65536);
    }

    public TextLayoutImage(int layoutFlags, BitmapFont font, String text, int scale) {
        this.textLayout.iLayoutFlags = layoutFlags;
        this.textLayout.iLineHeight = ((int) ((((long) scale) * ((long) (font.getFontHeight() << 16))) >> 16)) >> 16;
        this.textLayout.formatText(font, text, scale);
    }

    public TextLayoutImage(int layoutFlags, BitmapFont font, String text, int scale, int colour) {
        this.textLayout.iLayoutFlags = layoutFlags;
        this.textLayout.iLineHeight = ((int) ((((long) scale) * ((long) (font.getFontHeight() << 16))) >> 16)) >> 16;
        this.textLayout.formatText(font, text, scale, colour);
    }

    public void setText(BitmapFont font, String text) {
        this.textLayout.clearText();
        this.textLayout.formatText(font, text);
        layout();
    }

    public void setText(BitmapFont font, String text, int scale) {
        this.textLayout.clearText();
        this.textLayout.iLineHeight = ((int) ((((long) scale) * ((long) (font.getFontHeight() << 16))) >> 16)) >> 16;
        this.textLayout.formatText(font, text, scale);
        layout();
    }

    @Override // com.fgol.lib.gui.control.GuiContainer
    public void layout() {
        this.textLayout.clipRect.x0 = this.clipRect.x0;
        this.textLayout.clipRect.y0 = this.clipRect.y0;
        this.textLayout.clipRect.w = this.clipRect.w;
        this.textLayout.clipRect.h = this.clipRect.h;
        this.textLayout.layout();
        this.clipRect.w = this.textLayout.rectDocument.w;
        this.clipRect.h = this.textLayout.rectDocument.h;
    }

    @Override // com.fgol.lib.gui.control.GuiContainer
    public void paint(fgolGraphics g) {
        if (this.visible) {
            this.textLayout.clipRect.x0 = this.clipRect.x0;
            this.textLayout.clipRect.y0 = this.clipRect.y0;
            this.textLayout.paint(g);
        }
    }
}
