package com.fgol.game;

import com.fgol.lib.gfx.BaseScreen;
import com.fgol.lib.gfx.ImageSet;
import com.fgol.lib.gui.layout.ScreenLayout;
import com.fgol.platform.graphics.fgolGraphics;
import com.fgol.platform.graphics.fgolImage;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
class SplashScreen extends ScreenLayout {
    public static fgolImage imgBackground;
    private static final String[] strSplashImage = {"/title.png"};
    int splash_screen = 0;
    int cNumSplashScreens = 1;
    int splash_time = 0;
    int cSplashDuration = 196608;

    @Override // com.fgol.lib.gui.layout.ScreenLayout
    public void open() {
        FrontEnd.fade_time = FrontEnd.cFadeDuration;
        imgBackground = ImageSet.loadImage(strSplashImage[0]);
        this.clipRect.w = (short) BaseScreen.displayWidth;
        this.clipRect.h = (short) BaseScreen.displayHeight;
    }

    @Override // com.fgol.lib.gui.layout.ScreenLayout
    public void close() {
        if (imgBackground != null) {
            imgBackground.deleteFromGraphicsMemory();
            imgBackground = null;
        }
    }

    @Override // com.fgol.lib.gui.layout.ScreenLayout, com.fgol.lib.gui.control.GuiContainer
    public void process() {
        if (keysPressed(1048575)) {
            this.splash_time = 0;
            FrontEnd.fade_time = 0;
            FrontEnd.instance.open();
        }
        if (this.splash_time > this.cSplashDuration) {
            this.splash_time = 0;
            int i = this.splash_screen + 1;
            this.splash_screen = i;
            if (i < strSplashImage.length) {
                if (imgBackground != null) {
                    imgBackground.deleteFromGraphicsMemory();
                    imgBackground = null;
                }
                imgBackground = ImageSet.loadImage(strSplashImage[this.splash_screen]);
                return;
            }
            FrontEnd.fade_time = 0;
            FrontEnd.instance.open();
        }
    }

    @Override // com.fgol.lib.gui.layout.ScreenLayout, com.fgol.lib.gui.control.GuiContainer
    public void paint(fgolGraphics g) {
        this.splash_time += GameApp.fp_deltatime;
        if (this.splash_time < FrontEnd.cFadeDuration) {
            FrontEnd.fade_time = this.splash_time;
        } else if (this.splash_time > this.cSplashDuration - FrontEnd.cFadeDuration) {
            FrontEnd.fade_time = this.cSplashDuration - this.splash_time;
        } else {
            FrontEnd.fade_time = FrontEnd.cFadeDuration;
        }
        if (imgBackground != null) {
            int height = (BaseScreen.displayHeight * imgBackground.getWidth()) / BaseScreen.displayWidth;
            int y0 = (imgBackground.getHeight() - height) / 2;
            g.drawRegionStretched(imgBackground, 0, y0, imgBackground.getWidth(), height, 0, 0, 0, BaseScreen.displayWidth, BaseScreen.displayHeight);
        }
    }
}
