package com.fgol.lib.gui;

import com.fgol.lib.gui.control.GuiContainer;
import com.fgol.lib.gui.layout.ScreenStack;
import com.fgol.lib.sys.FixedPoint;
import com.fgol.platform.system.Host;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class Transition {
    int duration;
    int dx;
    int dy;
    int event;
    GuiContainer target;
    int time;
    int x0;
    int y0;

    public Transition(int _delay, int _duration, GuiContainer _target, int _event, int _dx, int _dy) {
        this.time = -_delay;
        this.duration = _duration;
        this.target = _target;
        this.event = _event;
        this.x0 = this.target.clipRect.x0;
        this.y0 = this.target.clipRect.y0;
        this.dx = _dx;
        this.dy = _dy;
    }

    public void process() {
        this.time += Host.lastFrameTime;
        if (this.time > this.duration) {
            if (this.event > 0) {
                ScreenStack.instance.handleEvent(this.event);
            }
            ScreenStack.finishTask(this);
            this.time = this.duration;
            this.target.clipRect.x0 = (short) (this.x0 + this.dx);
            this.target.clipRect.y0 = (short) (this.y0 + this.dy);
            return;
        }
        if (this.time > 0) {
            long t = (((long) this.time) << 22) / ((long) this.duration);
            int s = FixedPoint.sinLut((int) t);
            this.target.clipRect.x0 = (short) (this.x0 + ((this.dx * s) >> 16));
            this.target.clipRect.y0 = (short) (this.y0 + ((this.dy * s) >> 16));
        }
    }
}
