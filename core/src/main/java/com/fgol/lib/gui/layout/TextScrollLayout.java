package com.fgol.lib.gui.layout;

import com.fgol.lib.gfx.BaseScreen;
import com.fgol.lib.gui.control.ScrollBar;
import com.fgol.platform.system.Host;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class TextScrollLayout extends CellLayout {
    public ScrollBar scrollBar;
    public TextLayout textLayout;

    public TextScrollLayout() {
        super(1);
        this.textLayout = new TextLayout();
        this.scrollBar = new ScrollBar(2);
        super.setRow(0, 2, -1);
        super.setCell(0, 0, this.textLayout, 1, 0);
        super.setCell(0, 1, this.scrollBar, -1, 0);
    }

    @Override // com.fgol.lib.gui.layout.CellLayout, com.fgol.lib.gui.layout.ScreenLayout, com.fgol.lib.gui.control.GuiContainer
    public void layout() {
        this.textLayout.clipRect.w = this.clipRect.w;
        this.textLayout.clipRect.h = this.clipRect.h;
        this.textLayout.layout();
        this.scrollBar.clipRect.w = (short) 6;
        this.scrollBar.clipRect.h = this.clipRect.h;
        this.scrollBar.iSize = this.clipRect.h;
        this.scrollBar.iTotal = this.textLayout.rectDocument.h;
        super.layout();
        this.textLayout.layout();
    }

    @Override // com.fgol.lib.gui.layout.CellLayout, com.fgol.lib.gui.layout.ScreenLayout
    public void open() {
        super.open();
        this.scrollBar.setPosition(-this.textLayout.iYScroll);
    }

    @Override // com.fgol.lib.gui.layout.CellLayout, com.fgol.lib.gui.layout.ScreenLayout, com.fgol.lib.gui.control.GuiContainer
    public void process() {
        super.process();
        this.scrollBar.setPosition(-this.textLayout.iYScroll);
        if (!this.scrollBar.visible && this.cellProportions[0][1] != 0) {
            this.cellProportions[0][1] = 0;
            layout();
        } else if (this.scrollBar.visible && this.cellProportions[0][1] == 0) {
            this.cellProportions[0][1] = -1;
            layout();
        }
        int speed = BaseScreen.fp_sy;
        if (this.textLayout.rectDocument.h > this.clipRect.h) {
            int fp_speed = (int) ((8388608 * ((long) speed)) >> 16);
            int fp_diff = (int) ((((long) Host.fp_deltatime) * ((long) fp_speed)) >> 16);
            if (keysDown(1)) {
                this.textLayout.scroll(fp_diff);
            } else if (keysDown(8)) {
                this.textLayout.scroll(-fp_diff);
            }
            this.scrollBar.setPosition(-this.textLayout.iYScroll);
        }
        if (keysDown(256) && isOver(BaseScreen.pointerStartX[0], BaseScreen.pointerStartY[0])) {
            scroll(BaseScreen.pointerStartX[0], BaseScreen.pointerStartY[0] - BaseScreen.pointerY[0]);
            BaseScreen.pointerStartY[0] = BaseScreen.pointerY[0];
        }
    }

    public void scroll(int x, int dy) {
        int i;
        this.textLayout.iYScroll -= dy;
        TextLayout textLayout = this.textLayout;
        if (this.textLayout.iYScroll < (-(this.textLayout.rectDocument.h - this.textLayout.clipRect.h < 0 ? 0 : this.textLayout.rectDocument.h - this.textLayout.clipRect.h))) {
            i = -(this.textLayout.rectDocument.h - this.textLayout.clipRect.h >= 0 ? this.textLayout.rectDocument.h - this.textLayout.clipRect.h : 0);
        } else {
            i = this.textLayout.iYScroll > (-this.textLayout.rectDocument.y0) ? -this.textLayout.rectDocument.y0 : this.textLayout.iYScroll;
        }
        textLayout.iYScroll = i;
        this.textLayout.fp_y = this.textLayout.iYScroll << 16;
        this.scrollBar.setPosition(-this.textLayout.iYScroll);
    }
}
