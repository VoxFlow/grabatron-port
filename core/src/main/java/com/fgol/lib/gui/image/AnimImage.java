package com.fgol.lib.gui.image;

import com.fgol.lib.gfx.ImageSequence;
import com.fgol.platform.system.Host;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class AnimImage extends IconImage {
    private int frametime;
    private int intframe;
    public boolean pingpong;
    private int time;

    public AnimImage(ImageSequence _imgSeq, int _fps) {
        super(_imgSeq, 0);
        this.time = 0;
        this.intframe = 0;
        this.pingpong = false;
        this.frametime = 65536 / _fps;
    }

    @Override // com.fgol.lib.gui.control.GuiContainer
    public void process() {
        this.time += Host.fp_deltatime;
        if (this.time > this.frametime) {
            this.time -= this.frametime;
            this.intframe++;
            if (this.pingpong) {
                while (this.intframe < 0) {
                    this.intframe += ((this.imgSeq.numFrames * 2) - 3) + 0 + 1;
                }
                while (this.intframe > (this.imgSeq.numFrames * 2) - 3) {
                    this.intframe -= (((this.imgSeq.numFrames * 2) - 3) + 0) + 1;
                }
                if (this.intframe < this.imgSeq.numFrames) {
                    this.image = this.intframe;
                } else {
                    this.image = ((this.imgSeq.numFrames - 1) - (this.intframe - this.imgSeq.numFrames)) - 1;
                }
            } else {
                while (this.intframe < 0) {
                    this.intframe += (this.imgSeq.numFrames - 1) + 0 + 1;
                }
                while (this.intframe > this.imgSeq.numFrames - 1) {
                    this.intframe -= ((this.imgSeq.numFrames - 1) + 0) + 1;
                }
                this.image = this.intframe;
            }
        }
        super.process();
    }
}
