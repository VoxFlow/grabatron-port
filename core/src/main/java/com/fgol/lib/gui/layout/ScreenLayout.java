package com.fgol.lib.gui.layout;

import com.fgol.lib.gfx.BaseScreen;
import com.fgol.lib.gui.control.ControlHandler;
import com.fgol.lib.gui.control.GuiContainer;
import com.fgol.platform.graphics.fgolGraphics;
import java.util.Vector;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class ScreenLayout extends GuiContainer {
    public ControlHandler controlHandler;
    public Vector controlList = new Vector();

    public void addControl(GuiContainer item) {
        this.controlList.addElement(item);
        item.parentLayout = this;
        item.layout();
    }

    public void open() {
        ScreenLayout screen;
        for (int i = 0; i < this.controlList.size(); i++) {
            if ((this.controlList.elementAt(i) instanceof ScreenLayout) && (screen = (ScreenLayout) this.controlList.elementAt(i)) != null) {
                screen.open();
            }
        }
        layout();
    }

    public void close() {
        ScreenLayout screen;
        for (int i = 0; i < this.controlList.size(); i++) {
            if ((this.controlList.elementAt(i) instanceof ScreenLayout) && (screen = (ScreenLayout) this.controlList.elementAt(i)) != null) {
                screen.close();
            }
        }
    }

    @Override // com.fgol.lib.gui.control.GuiContainer
    public void layout() {
        for (int i = 0; i < this.controlList.size(); i++) {
            GuiContainer control = (GuiContainer) this.controlList.elementAt(i);
            control.layout();
        }
    }

    @Override // com.fgol.lib.gui.control.GuiContainer
    public void paint(fgolGraphics g) {
        for (int i = 0; i < this.controlList.size(); i++) {
            GuiContainer ctrl = (GuiContainer) this.controlList.elementAt(i);
            ctrl.clipRect.translate(this.clipRect);
            ctrl.paint(g);
            ctrl.clipRect.untranslate(this.clipRect);
        }
    }

    @Override // com.fgol.lib.gui.control.GuiContainer
    public void process() {
        for (int i = 0; i < this.controlList.size(); i++) {
            GuiContainer ctrl = (GuiContainer) this.controlList.elementAt(i);
            ctrl.clipRect.translate(this.clipRect);
            ctrl.process();
            ctrl.clipRect.untranslate(this.clipRect);
        }
    }

    public static final boolean keysDown(int keys) {
        return BaseScreen.keysDown(keys);
    }

    public static final boolean keysPressed(int keys) {
        return BaseScreen.keysPressed(keys);
    }

    public static final boolean keysReleased(int keys) {
        return BaseScreen.keysReleased(keys);
    }

    public static final int getScaledX(int x) {
        return BaseScreen.getScaledX(x);
    }

    public static final int getScaledY(int y) {
        return BaseScreen.getScaledY(y);
    }
}
