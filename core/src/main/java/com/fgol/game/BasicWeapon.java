package com.fgol.game;

import com.fgol.lib.gfx.BaseScreen;
import com.fgol.lib.gui.control.GuiControl;
import com.fgol.platform.graphics.fgolGraphics;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public abstract class BasicWeapon implements Weapon {
    protected int weaponState;

    public BasicWeapon() {
        reset();
    }

    public int getWeaponState() {
        return this.weaponState;
    }

    public String getWeaponStateAsString() {
        switch (this.weaponState) {
            case 0:
                return "not pressed";
            case 1:
                return "pressed";
            case 2:
                return "held";
            case 3:
                return "released";
            default:
                return "invalid state";
        }
    }

    @Override // com.fgol.game.Weapon
    public void press() {
        if (this.weaponState == 0) {
            this.weaponState = 1;
        }
    }

    @Override // com.fgol.game.Weapon
    public void hold() {
        if (this.weaponState == 1) {
            this.weaponState = 2;
        } else if (this.weaponState == 2) {
            this.weaponState = 2;
        }
    }

    @Override // com.fgol.game.Weapon
    public void release() {
        if (this.weaponState == 1 || this.weaponState == 2) {
            this.weaponState = 3;
        }
    }

    @Override // com.fgol.game.Weapon
    public void reset() {
        this.weaponState = 0;
    }

    public static boolean isPointerInsideWeaponIcon(int pointerIndex) {
        GuiControl ctrlWeapon = GameScreen.ctrlWeapon;
        return BaseScreen.pointerX[pointerIndex] >= ctrlWeapon.getAbsoluteX() && BaseScreen.pointerY[pointerIndex] >= ctrlWeapon.getAbsoluteY() && BaseScreen.pointerX[pointerIndex] <= ctrlWeapon.getAbsoluteX() + ctrlWeapon.clipRect.w && BaseScreen.pointerY[pointerIndex] <= ctrlWeapon.getAbsoluteY() + ctrlWeapon.clipRect.h;
    }

    /* MERGED from vineflower: bytecode fingerprint matches (tools/merge_methods.py) */
   @Override
   public void update() {
      byte var1;
      if (FrontEnd.dpad_enabled) {
         var1 = 1;
      } else {
         var1 = 0;
      }

      short var3;
      if (FrontEnd.dpad_enabled) {
         var3 = 512;
      } else {
         var3 = 256;
      }

      boolean var2;
      if (GameScreen.game.gameState == 2) {
         var2 = true;
      } else {
         var2 = false;
      }

      boolean var4;
      if (var2 && BaseScreen.keysPressed(var3)) {
         var4 = true;
      } else {
         var4 = false;
      }

      if (var4 && isPointerInsideWeaponIcon(var1) && this.weaponState == 0) {
         this.press();
      }

      if (var2 && BaseScreen.keysDown(var3)) {
         var4 = true;
      } else {
         var4 = false;
      }

      if (var4 && (this.weaponState == 1 || this.weaponState == 2)) {
         if (isPointerInsideWeaponIcon(var1)) {
            this.hold();
         } else {
            this.reset();
         }
      }

      boolean var8;
      if (var2 && BaseScreen.keysReleased(var3)) {
         var8 = true;
      } else {
         var8 = false;
      }

      if (var8 && (this.weaponState == 1 || this.weaponState == 2)) {
         if (isPointerInsideWeaponIcon(var1)) {
            this.release();
         } else {
            this.reset();
         }
      }

      boolean var6 = BaseScreen.keysPressed(256);
      boolean var5 = BaseScreen.keysPressed(512);
      if (FrontEnd.dpad_enabled && var2 && (var6 || var5) && !var4 && !var8) {
         if (var6) {
            var1 = 0;
         } else {
            var1 = 1;
         }

         if (isPointerInsideWeaponIcon(var1) && this.weaponState == 0) {
            this.press();
            this.release();
         }
      }

      if (this.weaponState == 3) {
         this.weaponState = 0;
      }
   }

    @Override // com.fgol.game.Weapon
    public void draw(fgolGraphics g) {
    }
}
