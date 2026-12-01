package com.fgol.lib.gui.layout;

import com.fgol.lib.gfx.ClipRect;
import com.fgol.lib.gui.control.GuiControl;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class MenuLayout extends ScreenLayout {
    public int iLayoutFlags = 1;

    @Override // com.fgol.lib.gui.layout.ScreenLayout, com.fgol.lib.gui.control.GuiContainer
    public void layout() {
        int iControls = this.controlList.size();
        int vertical_size = 0;
        int visible_controls = 0;
        int max_width = 0;
        for (int i = 0; i < iControls; i++) {
            GuiControl control = (GuiControl) this.controlList.elementAt(i);
            if (!control.hidden) {
                vertical_size += control.clipRect.h;
                if (control.clipRect.w > max_width) {
                    max_width = control.clipRect.w;
                }
                visible_controls++;
            }
        }
        int spacing = (this.clipRect.h - vertical_size) / (visible_controls + 1);
        int vertical_size2 = spacing;
        for (int i2 = 0; i2 < iControls; i2++) {
            GuiControl control2 = (GuiControl) this.controlList.elementAt(i2);
            if (!control2.hidden) {
                ClipRect itemRect = control2.clipRect;
                if ((this.iLayoutFlags & 1) != 0) {
                    itemRect.x0 = (short) ((this.clipRect.w - itemRect.w) / 2);
                } else if ((this.iLayoutFlags & 512) != 0) {
                    itemRect.x0 = (short) (this.clipRect.w - itemRect.w);
                } else {
                    itemRect.x0 = (short) 0;
                }
                itemRect.y0 = (short) vertical_size2;
                vertical_size2 += itemRect.h + spacing;
            }
        }
    }
}
