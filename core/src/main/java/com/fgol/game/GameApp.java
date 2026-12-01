package com.fgol.game;

import com.fgol.lib.gfx.BaseScreen;
import com.fgol.lib.sys.FixedPoint;
import com.fgol.platform.system.Host;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;

/* JADX INFO: loaded from: Original/apk_1.5.5/classes.dex (Grabatron 1.5.5 APK) */
public class GameApp extends Host {
    public static GameScreen gameScreen = null;
    public static FrontEnd frontEnd = null;
    public static ParallaxObjects parallaxObjects = null;
    public static Effects effects = null;
    public static ShipStats shipStats = null;
    public static boolean continueGameAvailable = false;
    public static boolean finishedLoading = false;
    public static boolean isSaving = false;
    public static boolean isProcessing = false;

    @Override // com.fgol.platform.system.Host
    public void init() {
        FixedPoint.startup();
        Host.setAppLoading(0.1f);
        BaseScreen.setDefaultRes(480, 320);
        frontEnd = new FrontEnd();
        Host.setAppLoading(0.2f);
        parallaxObjects = new ParallaxObjects();
        Host.setAppLoading(0.3f);
        effects = new Effects();
        Host.setAppLoading(0.4f);
        ShipStats shipStats2 = new ShipStats();
        GameObj.shipStats = shipStats2;
        shipStats = shipStats2;
        frontEnd.setBackgroundColour(-1);
        loadOptions();
        GameSoundManager.load();
        Host.setAppLoading(0.5f);
        try {
            frontEnd.startup();
        } catch (Exception e) {
            e.printStackTrace();
        }
        Host.setAppLoading(0.8f);
        frontEnd.loadTitleScreen();
        Host.setAppLoading(1.0f);
        try {
            gameScreen = new GameScreen();
        } catch (Exception e2) {
            e2.printStackTrace();
        }
        autoLoad();
        if (!FrontEnd.upgradingFromPreviousVersion) {
            continueGameAvailable = loadGame(true);
        }
        finishedLoading = true;
    }

    @Override // com.fgol.platform.system.Host
    public void process() {
        if (Host.loaded) {
            while (isSaving) {
            }
            isProcessing = true;
            frontEnd.process();
            isProcessing = false;
        }
    }

    @Override // com.fgol.platform.system.Host
    public void pause() {
        if (!finishedLoading) {
            System.exit(0);
        }
        if (!Host.applicationPaused) {
            GameSoundManager.pause();
        }
        autoSave();
    }

    @Override // com.fgol.platform.system.Host
    public void resume() {
        if (Host.applicationPaused) {
            GameSoundManager.unpause();
            FrontEnd frontEnd2 = FrontEnd.instance;
            if (FrontEnd.currentContainer == gameScreen) {
                if (!GameScreen.isPaused()) {
                    GameScreen.ctrlMenu.execute();
                }
            } else {
                FrontEnd frontEnd3 = FrontEnd.instance;
                if (FrontEnd.currentContainer == FrontEnd.screenIAP && FrontEnd.screenIAP != null) {
                    FrontEnd.screenIAP.layout();
                }
            }
        }
    }

    public static final String formatNumber(int num, int length, char blank) {
        String s = "";
        int i = 1;
        for (int j = 1; j < length; j++) {
            if (num / i < 10) {
                s = s + blank;
            }
            i *= 10;
        }
        return num == 0 ? s + blank : s + num;
    }

    public static void loadOptions() {
        frontEnd.defaultOptions();
        try {
            FileInputStream instream = instance.openFileInput("options.bin");
            DataInputStream dis = new DataInputStream(instream);
            frontEnd.loadOptions(dis);
            instream.close();
        } catch (Exception e) {
        }
    }

    public static void saveOptions() {
        try {
            FileOutputStream outstream = instance.openFileOutput("options.bin", 0);
            DataOutputStream dos = new DataOutputStream(outstream);
            frontEnd.saveOptions(dos);
            outstream.close();
        } catch (Exception e) {
        }
    }

    public static void loadMissions() {
        try {
            FileInputStream instream = instance.openFileInput("missions.bin");
            DataInputStream dis = new DataInputStream(instream);
            MissionManager.get().loadAchState(dis);
            instream.close();
        } catch (Exception e) {
            MissionManager.get().initAchState();
        }
    }

    public static void saveMissions() {
        try {
            FileOutputStream outstream = instance.openFileOutput("missions.bin", 0);
            DataOutputStream dos = new DataOutputStream(outstream);
            MissionManager.get().saveAchState(dos);
            outstream.close();
        } catch (Exception e) {
        }
    }

    public static void autoLoad() {
        loadOptions();
        loadMissions();
    }

    public static void autoSave() {
        saveMissions();
        saveOptions();
        saveGame();
    }

    public static void outputStreamWriteIntArray(DataOutputStream outputStream, int[] data) {
        try {
            outputStream.writeInt(data.length);
            for (int i : data) {
                outputStream.writeInt(i);
            }
        } catch (Exception e) {
        }
    }

    public static void inputStreamReadIntArray(DataInputStream inputStream, int[] out) {
        try {
            int len = inputStream.readInt();
            for (int i = 0; i < len; i++) {
                out[i] = inputStream.readInt();
            }
        } catch (Exception e) {
        }
    }

    public static void saveGame() {
        if (!continueGameAvailable) {
            while (isProcessing) {
            }
            isSaving = true;
            try {
                FileOutputStream outstream = instance.openFileOutput("savegame.bin", 0);
                DataOutputStream dos = new DataOutputStream(outstream);
                GameScreen gameScreen2 = gameScreen;
                boolean continueGame = GameScreen.game.canSave();
                dos.writeInt(4);
                dos.writeInt(continueGame ? 1 : 0);
                if (continueGame) {
                    GameScreen gameScreen3 = gameScreen;
                    GameScreen.game.saveState(dos);
                }
                outstream.close();
            } catch (Exception e) {
            }
            isSaving = false;
        }
    }

    public static boolean loadGame(boolean onlyCheckExists) {
        try {
            FileInputStream instream = instance.openFileInput("savegame.bin");
            DataInputStream dis = new DataInputStream(instream);
            int version = dis.readInt();
            if (version != 4) {
                instream.close();
                return false;
            }
            boolean continueGame = dis.readInt() != 0;
            if (continueGame && !onlyCheckExists) {
                GameScreen gameScreen2 = gameScreen;
                GameScreen.game.loadState(dis);
            }
            instream.close();
            return continueGame;
        } catch (Exception e) {
            return false;
        }
    }

    public static int tryBuyItem(int iapIndex) {
        return Host.tryBuyItem(IAPScreen.iapKeyNames[iapIndex]);
    }

    @Override // com.fgol.platform.system.Host
    protected void purchaseComplete(String itemId) {
        int itemNum = -1;
        for (int a = 0; a < IAPScreen.iapKeyNames.length; a++) {
            if (IAPScreen.iapKeyNames[a].equals(itemId)) {
                itemNum = a;
                break;
            }
        }
        FrontEnd frontEnd2 = frontEnd;
        FrontEnd.screenIAP.purchaseComplete(itemNum);
        saveOptions();
    }

    @Override // com.fgol.platform.system.Host
    protected void purchasesUpdated() {
        FrontEnd frontEnd2 = frontEnd;
        FrontEnd.screenIAP.purchasesUpdated();
    }
}
