package com.fgol.game;

import com.fgol.lib.gfx.BaseScreen;
import com.fgol.lib.gfx.ImageSequence;
import com.fgol.lib.gfx.ImageSet;
import com.fgol.platform.graphics.fgolGraphics;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
class Background {
    public static Background instance = null;
    ImageSequence gfxSky;
    int skyHeight;
    private int level = -1;
    ImageSet[] isBackground = new ImageSet[1];

    public Background() {
        this.skyHeight = 0;
        instance = this;
        int fpSkyScaleFactor = (int) ((((long) (BaseScreen.displayHeight << 16)) << 16) / 20971520);
        this.skyHeight = ((int) ((33554432 * ((long) fpSkyScaleFactor)) >> 16)) >> 16;
        this.skyHeight++;
        reset();
    }

    public void reset() {
    }

    public void loadImages(int newLevel) {
        reset();
    }

    public void process() {
    }

    private int MakeColour(int r, int g, int b, int a) {
        return (a << 24) + (b << 16) + (g << 8) + r;
    }

    public void paint(fgolGraphics g) {
        int displayWidth = BaseScreen.displayWidth;
        int displayHeight = BaseScreen.displayHeight;
        TiledLevel tl = GameScreen.tiledLevel;
        int horizonY = tl.getHorizonY();
        int skyY = horizonY - this.skyHeight;
        if (skyY > 0) {
            g.setColor(-14931914);
            g.fillRect(0, 0, displayWidth, skyY);
        }
        g.setColor(-1);
        g.fillRectVertexColoured(0, skyY, displayWidth, (this.skyHeight / 3) + 1, MakeColour(28, 40, 54, 255), MakeColour(28, 40, 54, 255), MakeColour(117, 131, 140, 255), MakeColour(117, 131, 140, 255));
        g.fillRectVertexColoured(0, skyY + (this.skyHeight / 3), displayWidth, (this.skyHeight / 3) + 1, MakeColour(117, 131, 140, 255), MakeColour(117, 131, 140, 255), MakeColour(206, 173, 150, 255), MakeColour(206, 173, 150, 255));
        g.fillRectVertexColoured(0, skyY + ((this.skyHeight / 3) * 2), displayWidth, (this.skyHeight / 3) + 1, MakeColour(206, 173, 150, 255), MakeColour(206, 173, 150, 255), MakeColour(246, 200, 156, 255), MakeColour(246, 200, 156, 255));
        if (GameScreen.reducedBackgroundFX && horizonY < displayHeight) {
            int undergroundBlendSize = this.skyHeight / 3;
            g.fillRectVertexColoured(0, horizonY, displayWidth, undergroundBlendSize, MakeColour(246, 200, 156, 255), MakeColour(246, 200, 156, 255), MakeColour(24, 12, 1, 255), MakeColour(24, 12, 1, 255));
            int blendBottomY = horizonY + undergroundBlendSize;
            if (blendBottomY < displayHeight) {
                g.setColor(-15201279);
                g.fillRect(0, blendBottomY, displayWidth, displayHeight - blendBottomY);
            }
        }
    }
}
