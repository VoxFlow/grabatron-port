package com.fgol.game;

import com.fgol.lib.gfx.BaseScreen;
import com.fgol.lib.gfx.ImageSequence;
import com.fgol.lib.gui.control.GuiControl;
import com.fgol.lib.gui.image.TextImage;
import com.fgol.lib.gui.image.TextLayoutImage;
import com.fgol.lib.gui.layout.CellLayout;
import com.fgol.platform.graphics.fgolGraphics;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
class ConfirmScreen extends CellLayout {
    public GuiControl ctrlNo;
    public GuiControl ctrlYes;
    public TextLayoutImage textMessage;
    public TextImage textTitle;

    public ConfirmScreen(String title, String message, ImageSequence gfxYes, ImageSequence gfxNo) {
        super(3);
        this.ctrlYes = new GuiControl(true);
        this.ctrlNo = new GuiControl(true);
        setRow(0, 1, 2);
        setRow(1, 1, 3);
        setRow(2, 3, 2);
        this.textTitle = new TextImage(GameScreen.fontGame, title);
        this.textMessage = new TextLayoutImage(3, FrontEnd.font, message, 49152);
        this.ctrlYes.controlImage = new MenuImage(gfxYes, 0);
        this.ctrlNo.controlImage = new MenuImage(gfxNo, 0);
        setCell(0, 0, this.textTitle, 1, 3);
        setCell(1, 0, this.textMessage, 1, 0);
        setCell(2, 0, this.ctrlYes, 2, 3);
        setCell(2, 1, null, 1, 0);
        setCell(2, 2, this.ctrlNo, 2, 3);
        layout();
    }

    @Override // com.fgol.lib.gui.layout.CellLayout, com.fgol.lib.gui.layout.ScreenLayout, com.fgol.lib.gui.control.GuiContainer
    public void layout() {
        this.clipRect.w = (short) ((BaseScreen.displayWidth * 2) / 3);
        this.clipRect.h = (short) (BaseScreen.displayHeight / 2);
        this.clipRect.x0 = (short) ((BaseScreen.displayWidth - this.clipRect.w) / 2);
        this.clipRect.y0 = (short) ((BaseScreen.displayHeight - this.clipRect.h) / 2);
        super.layout();
    }

    @Override // com.fgol.lib.gui.layout.CellLayout, com.fgol.lib.gui.layout.ScreenLayout, com.fgol.lib.gui.control.GuiContainer
    public void paint(fgolGraphics g) {
        FrontEnd.drawAssembledImgBox(g, this.clipRect, "");
        super.paint(g);
    }
}
