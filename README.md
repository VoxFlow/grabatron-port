# Grabatron for modern Android and Windows

**Grabatron** (Future Games of London, 2012) running on current Android devices and on Windows. This is a port of the
Android version 1.5.5 to libGDX: the original game, with a new layer for graphics, sound, input and saves.

Grabatron and all of its art, music and sounds belong to Future Games of London. This is a private, non-commercial
preservation project and is not affiliated with FGOL.

The main goal is a faithful game that works on modern Android. The Windows version is playable, but its controls are a
first draft (see [PC controls](#pc-controls)).

## Download and install
Get the files from the [Releases](../../releases) page.

**Android** (5.0 or newer; 64-bit-only devices supported): `Grabatron-1.5.5-port.2-android.apk`.
- Install the APK. It installs beside the original game if you still have it.
- Pick **TILT** or **TOUCH** controls on first start, as in the original.

**Windows** (10/11, 64-bit): `Grabatron-1.5.5-port.2-windows-x64.zip`.
- Unzip it and run `Grabatron\Grabatron.exe`. Nothing else needs installing.
- Keep the whole `Grabatron` folder together; the .exe alone does not run.

## What's different from the 2012 release
- Sharper graphics: the HD textures from the iOS version, where they show the same art. Set `hd=false` in
  `graphics.properties` (next to your saves) for the original look.
- Sound behaves as in the iOS version.
- Facebook, ads, analytics and real-money purchases are gone. The weapon, a paid item in the original, is bought with
  the crystals you collect. The crystal packs in **GET CRYSTALS** are free: tap one to get its crystals, as often as you
  like, up to 9,999,999 crystals. Set `freeCrystalPacks=false` in `game.properties` (next to your saves) to turn that off.
- High refresh rate screens (90, 120, 144 Hz and up): the picture updates at your screen's rate, while the game itself
  runs at the 60 steps per second it was made for, so it plays the same on every screen.
- Saves: Android keeps them in the app's own storage. On Windows they are in `%APPDATA%\Grabatron`.
- One bug of the original is fixed: in very busy moments (lots of explosions, smoke and crystals at once) some
  particles turned into black squares, because the 2012 engine ran out of room for blend changes in a frame. The
  original 1.5.5 shows the same squares; this version doesn't. Nothing else about the game changes.

## PC controls
**A note from the developer:** I haven't come up with a good PC control scheme yet. My focus is making the modern
Android port work, so these PC controls are a first draft: playable, but not final. Suggestions for a better scheme are
welcome. Some ideas are listed below.

On the game's "Choose Controls" screen, pick **TILT**. On PC that means the keyboard or gamepad flies the ship; nothing
is tilted. **TOUCH** is meant for touch screens: it flies with an on-screen joystick dragged by the mouse, and the
keyboard and gamepad stick don't fly in that mode.

| Action | Keyboard + mouse | Gamepad |
|---|---|---|
| Fly | WASD or arrow keys (hold **Shift** to fly slowly for precise grabs) | left stick or d-pad |
| Claw down / up | hold / release the **left mouse button** (anywhere on screen) or **Space**; a quick click drops the claw all the way and it comes back a moment later, as a tap does on the phone | hold A or the right trigger |
| Swing / throw what you hold | flick the mouse while holding the button, release mid-flick: one hold-and-release throws (the phone needed a second tap) | right stick while holding |
| Weapon | **right mouse button** or **F** (the claw lets go first if it is down) | right bumper |
| Pause / back | Esc or Backspace | B or Start |
| Windowed fullscreen / window | F11 or Alt+Enter (the game starts in windowed fullscreen, or in a window if that's what you used last; the window keeps your screen's shape when you resize it) | |

In gameplay the mouse cursor is a large lime crosshair, shown also while you hold the claw.

You can change the keys, sensitivity, slow speed, throw strength, gamepad dead zone and rumble in
`%APPDATA%\Grabatron\controls.properties`.

**For testing** (off by default): `debug.keys=true` in `controls.properties` enables F5 (blue shield power-up at the
ship), F6 (ultimate power-up), F7 (blue crystal), F8 (HD textures on / off), F9 (saves a screenshot and a list of
what was drawn to `%APPDATA%\Grabatron\debug`) and F10 (frame rate on screen; also `showFps=true` in `game.properties`).

### Why this game is tricky on PC
On a phone you play with two inputs at once: tilting flies the ship, and one finger works the claw. A quick swipe of
that finger swings and throws what you're holding. A PC has no tilt, and one mouse can't both fly and flick without the
two getting in each other's way. So on PC the keyboard flies and the mouse works the claw.

### Ideas for better PC controls
1. **Gamepad first:** an analog stick is the closest thing to tilting, and the right stick makes a natural throw.
2. **Throwing from the keyboard:** a throw key plus a direction, so the whole game can be played without a mouse.
3. **A mouse-only option:** drag to fly like the phone's on-screen joystick, right button for the claw.
4. **Gentler aimed throws:** almost any mouse flick reaches full power now; a curve would let soft tosses stay soft.
5. **Weapon without dropping your catch:** fire after the claw lets go instead of dropping what you carry.
6. **An in-game controls screen** for changing keys, instead of editing a file.
7. **On-screen hints** for the PC keys at the start of the first level.

Already tried and dropped: flying toward the mouse cursor (it fights the flick used for throwing) and a click-to-lock
claw (holding and releasing feels more natural).

## Building from source
Needs JDK 17 or newer. For Android, also the Android SDK (`sdk.dir=...` in a `local.properties` file).
```
.\gradlew.bat :lwjgl3:run                 # play on Windows from the source
.\gradlew.bat :lwjgl3:packageExe          # Windows folder with Grabatron.exe (lwjgl3\build\dist\Grabatron)
.\gradlew.bat :android:assembleDebug      # Android debug APK
```
`assets/` holds the game data the build packs in: the original Android 1.5.5 files and the iOS HD textures.

## Credits
Grabatron by Future Games of London (2012). Port built with [libGDX](https://libgdx.com/).
