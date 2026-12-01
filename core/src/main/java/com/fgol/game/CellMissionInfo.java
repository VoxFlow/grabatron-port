package com.fgol.game;

import com.fgol.lib.gfx.ImageSequence;
import com.fgol.lib.gui.layout.CellLayout;
import com.fgol.platform.graphics.fgolGraphics;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
class CellMissionInfo extends CellLayout {
    private ImageSequence gfxInfoBox;

    public CellMissionInfo(ImageSequence _gfxInfoBox) {
        super(1);
        this.gfxInfoBox = _gfxInfoBox;
    }

    @Override // com.fgol.lib.gui.layout.CellLayout, com.fgol.lib.gui.layout.ScreenLayout, com.fgol.lib.gui.control.GuiContainer
    public void paint(fgolGraphics g) {
        int y = this.clipRect.y0 - this.gfxInfoBox.getRectWidth(0);
        this.gfxInfoBox.drawImage(g, 0, this.clipRect.x0 - this.gfxInfoBox.getRectWidth(0), y);
        this.gfxInfoBox.drawImageStretched(g, 1, this.clipRect.x0, y, 0, this.clipRect.w, this.gfxInfoBox.getRectHeight(1));
        this.gfxInfoBox.drawImageTrans(g, 0, this.clipRect.x0 + this.clipRect.w, y, 1);
        super.paint(g);
    }
}
