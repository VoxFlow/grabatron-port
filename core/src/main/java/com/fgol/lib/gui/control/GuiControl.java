package com.fgol.lib.gui.control;

import com.fgol.lib.gfx.BaseScreen;
import com.fgol.lib.gfx.ClipRect;
import com.fgol.lib.gui.image.AnimImage;
import com.fgol.lib.gui.image.IconImage;
import com.fgol.lib.gui.layout.ScreenLayout;
import com.fgol.lib.gui.layout.ScreenStack;
import com.fgol.platform.graphics.fgolGraphics;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class GuiControl extends GuiContainer {
    public static final int cNumDeactivates = 4;
    public boolean activated;
    public int border;
    public GuiContainer controlImage;
    public GuiControl[] deactivateThese;
    public boolean enabled;
    public boolean greyed;
    public boolean hidden;
    public boolean highlighted;
    ClipRect newRect;
    ClipRect oldRect;
    private ScreenLayout screen;
    public boolean staticHighlight;

    public GuiControl(boolean isenabled) {
        this.border = 0;
        this.highlighted = false;
        this.staticHighlight = false;
        this.activated = false;
        this.deactivateThese = new GuiControl[4];
        this.hidden = false;
        this.enabled = false;
        this.greyed = false;
        this.screen = null;
        this.newRect = new ClipRect(0, 0, 0, 0);
        this.enabled = isenabled;
    }

    public GuiControl(ScreenLayout _screen) {
        this.border = 0;
        this.highlighted = false;
        this.staticHighlight = false;
        this.activated = false;
        this.deactivateThese = new GuiControl[4];
        this.hidden = false;
        this.enabled = false;
        this.greyed = false;
        this.screen = null;
        this.newRect = new ClipRect(0, 0, 0, 0);
        this.screen = _screen;
        this.enabled = true;
    }

    @Override // com.fgol.lib.gui.control.GuiContainer
    public void layout() {
        if (this.controlImage != null) {
            this.controlImage.layout();
            this.clipRect.w = this.controlImage.clipRect.w;
            this.clipRect.h = this.controlImage.clipRect.h;
        }
    }

    /* MERGED from vineflower: bytecode fingerprint matches (tools/merge_methods.py) */
   @Override
   public void paint(fgolGraphics var1) {
      if (!this.hidden && this.controlImage != null) {
         this.oldRect = this.controlImage.clipRect;
         this.newRect.x0 = (short)(this.clipRect.x0 + this.controlImage.clipRect.x0);
         this.newRect.y0 = (short)(this.clipRect.y0 + this.controlImage.clipRect.y0);
         ClipRect var3 = this.newRect;
         int var2;
         if (this.newRect.x0 + this.controlImage.clipRect.w < this.clipRect.x0 + this.clipRect.w) {
            var2 = this.newRect.x0 + this.controlImage.clipRect.w;
         } else {
            var2 = this.clipRect.x0 + this.clipRect.w;
         }

         var3.w = (short)(var2 - this.newRect.x0);
         var3 = this.newRect;
         if (this.newRect.y0 + this.controlImage.clipRect.h < this.clipRect.y0 + this.clipRect.h) {
            var2 = this.newRect.y0 + this.controlImage.clipRect.h;
         } else {
            var2 = this.clipRect.y0 + this.clipRect.h;
         }

         var3.h = (short)(var2 - this.newRect.y0);
         this.controlImage.clipRect = this.newRect;
         if (this.greyed) {
            var1.setBlendColor(1610612735);
         }

         this.controlImage.paint(var1);
         if (this.greyed) {
            var1.setBlendColor(-1);
         }

         if (this.highlighted || this.activated) {
            if (this.activated) {
               var2 = -2139062144;
            } else {
               var2 = -2132746016;
            }

            var1.setBlendMode(1);
            var1.setBlendColor(var2);
            this.controlImage.paint(var1);
            var1.setBlendColor(-1);
            var1.setBlendMode(0);
         }

         this.controlImage.clipRect = this.oldRect;
      }
   }

    @Override // com.fgol.lib.gui.control.GuiContainer
    public void process() {
        if (!this.hidden && !this.greyed) {
            if (BaseScreen.keysDown(256)) {
                int rw = this.clipRect.w / 2;
                int rh = this.clipRect.h / 2;
                int dx = (this.clipRect.x0 + rw) - BaseScreen.pointerX[0];
                int dy = (this.clipRect.y0 + rh) - BaseScreen.pointerY[0];
                this.highlighted = false;
                if (dx < 0) {
                    dx = -dx;
                }
                if (dx < this.border + rw) {
                    if (dy < 0) {
                        dy = -dy;
                    }
                    if (dy < this.border + rh && (this.controlImage instanceof IconImage) && !(this.controlImage instanceof AnimImage)) {
                        this.highlighted = true;
                    }
                }
            }
            if (BaseScreen.keysReleased(256)) {
                int rw2 = this.clipRect.w / 2;
                int rh2 = this.clipRect.h / 2;
                int dx2 = (this.clipRect.x0 + rw2) - BaseScreen.pointerX[0];
                int dy2 = (this.clipRect.y0 + rh2) - BaseScreen.pointerY[0];
                this.highlighted = false;
                if (dx2 < 0) {
                    dx2 = -dx2;
                }
                if (dx2 < this.border + rw2) {
                    if (dy2 < 0) {
                        dy2 = -dy2;
                    }
                    if (dy2 < this.border + rh2) {
                        if (this.staticHighlight) {
                            this.activated = true;
                            for (int i = 0; i < 4; i++) {
                                if (this.deactivateThese[i] != null) {
                                    this.deactivateThese[i].activated = false;
                                }
                            }
                        }
                        execute();
                    }
                }
            }
            if (this.controlImage != null) {
                this.controlImage.process();
            }
        }
    }

    public void execute() {
        if (this.enabled) {
            this.clipRect.untranslate(this.parentLayout.clipRect);
            this.parentLayout.controlHandler.controlExecuted(this.parentLayout, this);
            this.clipRect.translate(this.parentLayout.clipRect);
            if (this.screen != null) {
                ScreenStack.instance.pushScreen(this.screen, true);
            }
        }
    }
}
