package com.fgol.game;

import com.fgol.lib.gfx.BaseScreen;
import com.fgol.lib.gui.control.GuiContainer;
import com.fgol.lib.gui.image.TextImage;
import com.fgol.platform.graphics.fgolGraphics;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
class KeyImage extends GuiContainer {
    boolean autoHighlight = true;
    boolean manualHighlight = false;
    public TextImage textKey;

    public KeyImage(String key) {
        this.textKey = new TextImage(FrontEnd.font, key);
        this.textKey.layout();
    }

    @Override // com.fgol.lib.gui.control.GuiContainer
    public void paint(fgolGraphics g) {
        int col = -1354809537;
        if (this.autoHighlight) {
            if (BaseScreen.keysDown(256) && isOver(BaseScreen.pointerX[0], BaseScreen.pointerY[0])) {
                col = -1347440721;
            }
        } else if (this.manualHighlight) {
            col = -1347440721;
        }
        g.setColor(col);
        g.fillRect(this.clipRect.x0 + 1, this.clipRect.y0 + 1, this.clipRect.w - 2, this.clipRect.h - 2);
        this.textKey.clipRect.x0 = (short) (this.clipRect.x0 + ((this.clipRect.w - this.textKey.clipRect.w) / 2));
        this.textKey.clipRect.y0 = (short) (this.clipRect.y0 + ((this.clipRect.h - this.textKey.clipRect.h) / 2));
        this.textKey.paint(g);
    }
}
