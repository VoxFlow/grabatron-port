package com.fgol.game;

import com.fgol.lib.gfx.GfxUtils;
import com.fgol.lib.gfx.ImageSequence;
import com.fgol.lib.gui.image.IconImage;
import com.fgol.lib.gui.image.TextImage;
import com.fgol.lib.gui.layout.CellLayout;
import com.fgol.lib.sys.FixedPoint;
import com.fgol.lib.sys.VecMath;
import com.fgol.platform.graphics.fgolGraphics;
import com.fgol.platform.system.Host;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
class TiltSteadyScreen extends CellLayout {
    public static int cSteadyTime = 131072;
    private int[] fpTilt;
    private int fp_timeLeft;
    private ImageSequence gfxCircle;
    private ImageSequence gfxDot;
    private IconImage iconCircle;
    private TextImage textInfo;

    public TiltSteadyScreen() {
        super(3);
        this.fpTilt = new int[2];
        this.fp_timeLeft = cSteadyTime;
        this.gfxCircle = FrontEnd.imageset.getImageSequence("circle");
        this.gfxDot = FrontEnd.imageset.getImageSequence("dot");
        this.iconCircle = new IconImage(this.gfxCircle, 0);
        this.textInfo = new TextImage(FrontEnd.font, "Move dot into center to start");
        setRow(0, 1, 1);
        setRow(1, 1, -1);
        setRow(2, 1, 1);
        setCell(0, 0, new TextImage(FrontEnd.font, "CENTER TILT"), 1, 3);
        setCell(1, 0, this.iconCircle, 1, 3);
        setCell(2, 0, this.textInfo, 1, 3);
    }

    @Override // com.fgol.lib.gui.layout.CellLayout, com.fgol.lib.gui.layout.ScreenLayout
    public void open() {
        Host.flurryLog("UIFlow-TiltSteady");
        super.open();
        this.fp_timeLeft = cSteadyTime;
    }

    @Override // com.fgol.lib.gui.layout.CellLayout, com.fgol.lib.gui.layout.ScreenLayout
    public void close() {
        super.close();
    }

    @Override // com.fgol.lib.gui.layout.CellLayout, com.fgol.lib.gui.layout.ScreenLayout, com.fgol.lib.gui.control.GuiContainer
    public void process() {
        int i;
        super.process();
        GameScreen.game.refreshControlTilt();
        if (this.fp_timeLeft < 0) {
            i = 0;
        } else {
            i = this.fp_timeLeft > cSteadyTime ? cSteadyTime : this.fp_timeLeft;
        }
        this.fp_timeLeft = i;
        if (this.fp_timeLeft > 0) {
            if (this.fp_timeLeft == cSteadyTime) {
                this.textInfo.setText("Move dot into center to start");
            } else {
                this.textInfo.setText("GET READY: " + FixedPoint.toString_fp(this.fp_timeLeft).substring(0, 3));
            }
        } else {
            this.textInfo.setText("GO!");
        }
        layout();
        if (this.fp_timeLeft == 0) {
            FrontEnd.instance.replaceScreen(GameApp.gameScreen, true);
        }
    }

    @Override // com.fgol.lib.gui.layout.CellLayout, com.fgol.lib.gui.layout.ScreenLayout, com.fgol.lib.gui.control.GuiContainer
    public void paint(fgolGraphics g) {
        int i;
        int i2;
        int col;
        super.paint(g);
        int iw = this.iconCircle.clipRect.w;
        int ih = this.iconCircle.clipRect.h;
        int x0 = this.iconCircle.getAbsoluteXCentre();
        int y0 = this.iconCircle.getAbsoluteYCentre();
        int fpSensitivity = 65536 + GameScreen.game.fpControlSensitivity;
        int[] iArr = this.fpTilt;
        if (((int) ((((long) GameScreen.game.fpControlTiltX) * ((long) fpSensitivity)) >> 16)) < -8192) {
            i = -8192;
        } else {
            i = ((int) ((((long) GameScreen.game.fpControlTiltX) * ((long) fpSensitivity)) >> 16)) > 8192 ? 8192 : (int) ((((long) GameScreen.game.fpControlTiltX) * ((long) fpSensitivity)) >> 16);
        }
        iArr[0] = i << 3;
        int[] iArr2 = this.fpTilt;
        if (((int) ((((long) GameScreen.game.fpControlTiltY) * ((long) fpSensitivity)) >> 16)) < -8192) {
            i2 = -8192;
        } else {
            i2 = ((int) ((((long) GameScreen.game.fpControlTiltY) * ((long) fpSensitivity)) >> 16)) > 8192 ? 8192 : (int) ((((long) GameScreen.game.fpControlTiltY) * ((long) fpSensitivity)) >> 16);
        }
        iArr2[1] = i2 << 3;
        int len = ((int) ((((long) this.fpTilt[0]) * ((long) this.fpTilt[0])) >> 16)) + ((int) ((((long) this.fpTilt[1]) * ((long) this.fpTilt[1])) >> 16));
        if (len > 65536) {
            VecMath.norm2d(this.fpTilt, this.fpTilt);
            len = 65536;
        }
        int vx = ((this.fpTilt[0] * iw) / 2) >> 16;
        int vy = (((-this.fpTilt[1]) * ih) / 2) >> 16;
        if (len < 4096) {
            col = -16711936;
            this.fp_timeLeft -= GameApp.fp_deltatime;
        } else {
            col = GfxUtils.lerpColour(len, -256, -65536);
            this.fp_timeLeft = cSteadyTime;
        }
        g.setBlendColor(col);
        this.gfxDot.drawImage(g, 0, (x0 + vx) - (this.gfxDot.getRectWidth(0) / 2), (y0 + vy) - (this.gfxDot.getRectHeight(0) / 2));
        g.setBlendColor(-1);
    }
}
