package com.fgol.platform.system;

import java.lang.reflect.Array;

/*
 * Recovered from Android 1.5.5 (jadx). Bookkeeping is as shipped.
 * PLATFORM_ADAPTER (COMPAT_DEBT D2): android.media.SoundPool / MediaPlayer calls go through SoundBackend.
 * The original created SoundPool(8 streams, STREAM_MUSIC, 0).
 */
public class SoundBank {
    public static final int cDefaultVolume = 100;
    public static final int cNumSFXStreams = 8;
    private static final int channelLeft = 0;
    private static final int channelNum = 2;
    private static final int channelRight = 1;
    private static int[] musicFiles;
    private static boolean musicLooping;
    private static boolean musicPaused;
    private static int musicVolume;
    private static int[] sfxFadeTimeCurrent;
    private static int[] sfxFadeTimeTotal;
    private static boolean[] sfxFadingOut;
    private static int[] sfxFiles;
    private static boolean[] sfxLooping;
    private static boolean[] sfxPaused;
    private static int[] sfxPlayDuration;
    private static int[] sfxPlayTimer;
    private static boolean[] sfxPlaying;
    private static int[] sfxRate;
    private static boolean[] sfxSavedLooping;
    private static int[] sfxSoundID;
    private static int[] sfxStreamID;
    private static int[][] sfxVolume;
    private static SoundBank instance = null;
    public static boolean soundEnabled = true;
    public static boolean soundLoaded = false;
    private static int musicNumFiles = 0;
    private static int musicCurrent = -1;
    private static int sfxNumFiles = 0;
    private static int sfxSavedLoopsCallCount = 0;
    public static SoundBackend backend = SoundBackend.SILENT;
    private static boolean musicPlayer = false;
    private static boolean sfxPool = false;

    public static void musicSetFiles(int[] audioFiles) {
        if (instance == null) {
            instance = new SoundBank();
        }
        musicFiles = audioFiles;
        musicVolume = 100;
        musicCurrent = -1;
        musicPaused = false;
        musicLooping = false;
        musicNumFiles = audioFiles.length;
        for (int i = 0; i < musicNumFiles; i++) {
        }
    }

    public static void sfxSetFiles(int[] audioFiles) {
        if (instance == null) {
            instance = new SoundBank();
        }
        sfxFiles = audioFiles;
        sfxNumFiles = audioFiles.length;
        sfxPool = true;
        sfxStreamID = new int[sfxNumFiles];
        sfxSoundID = new int[sfxNumFiles];
        sfxVolume = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, sfxNumFiles, 2);
        sfxRate = new int[sfxNumFiles];
        sfxPaused = new boolean[sfxNumFiles];
        sfxLooping = new boolean[sfxNumFiles];
        sfxSavedLooping = new boolean[sfxNumFiles];
        sfxFadeTimeTotal = new int[sfxNumFiles];
        sfxFadeTimeCurrent = new int[sfxNumFiles];
        sfxFadingOut = new boolean[sfxNumFiles];
        sfxPlayDuration = new int[sfxNumFiles];
        sfxPlayTimer = new int[sfxNumFiles];
        sfxPlaying = new boolean[sfxNumFiles];
        for (int i = 0; i < sfxNumFiles; i++) {
            sfxLoad(i);
            sfxStreamID[i] = 0;
            int[] iArr = sfxVolume[i];
            sfxVolume[i][1] = 0;
            iArr[0] = 0;
            sfxRate[i] = 65536;
            sfxPaused[i] = false;
            sfxLooping[i] = false;
            sfxSavedLooping[i] = false;
            sfxFadeTimeTotal[i] = 0;
            sfxPlayDuration[i] = 0;
            sfxPlayTimer[i] = 0;
            sfxPlaying[i] = false;
        }
        soundLoaded = true;
    }

    public static void sfxGetDurations(Host currentActivity) {
        try {
            for (int i = 0; i < sfxNumFiles; i++) {
                sfxPlayDuration[i] = (backend.sfxDurationMillis(sfxFiles[i]) << 16) / 1000;
            }
        } catch (Exception e) {
        }
    }

    public static boolean musicLoad(int idx) {
        try {
            if (musicPlayer) {
                backend.musicRelease();
                musicPlayer = false;
            }
            musicPlayer = backend.musicLoad(musicFiles[idx]);
            musicCurrent = idx;
            return true;
        } catch (Exception e) {
            musicCurrent = -1;
            return false;
        }
    }

    public static boolean sfxLoad(int idx) {
        try {
            sfxSoundID[idx] = backend.sfxLoad(sfxFiles[idx]);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        } catch (Exception e2) {
            return false;
        }
    }

    public static void shutdown() {
        if (musicPlayer) {
            backend.musicStop();
            backend.musicRelease();
            musicPlayer = false;
        }
        if (sfxPool) {
            for (int i = 0; i < sfxNumFiles; i++) {
                if (sfxStreamID[i] != 0) {
                    backend.sfxSetLoop(sfxStreamID[i], 0);
                    backend.sfxSetVolume(sfxStreamID[i], 0.0f, 0.0f);
                }
            }
            backend.sfxRelease();
            sfxPool = false;
            sfxSoundID = null;
            sfxStreamID = null;
        }
        musicCurrent = -1;
        Host.gc();
    }

    public static int musicGetCurrent() {
        return musicCurrent;
    }

    public static int musicGetVolume() {
        return musicVolume;
    }

    public static void musicPlay(int idx, boolean _looping, int volume) {
        if (soundEnabled) {
            if (musicCurrent != idx) {
                musicLoad(idx);
            }
            if (!musicPlayer) {
                throw new NullPointerException("musicPlayer"); // as shipped: MediaPlayer.create returned null
            }
            backend.musicStart();
            backend.musicSetLooping(_looping);
            float fVol = volume == 100 ? 1.0f : volume * 0.01f;
            backend.musicSetVolume(fVol, fVol);
            musicCurrent = idx;
            musicVolume = volume;
            musicPaused = false;
            musicLooping = _looping;
        }
    }

    public static void sfxPlay(int idx, boolean _looping, int volume, int fpFadeInTime) {
        if (soundLoaded) {
            sfxPlayStereo(idx, _looping, volume, volume, fpFadeInTime);
        }
    }

    public static void sfxPlayStereo(int idx, boolean _looping, int volumeLeft, int volumeRight, int fpFadeInTime) {
        if (soundLoaded) {
            if (volumeLeft < 0) {
                volumeLeft = 0;
            } else if (volumeLeft > 100) {
                volumeLeft = 100;
            }
            if (volumeRight < 0) {
                volumeRight = 0;
            } else if (volumeRight > 100) {
                volumeRight = 100;
            }
            if (soundEnabled && sfxPool) {
                int id = sfxSoundID[idx];
                if (id != 0) {
                    if (sfxLooping[idx] && sfxStreamID[idx] != 0) {
                        backend.sfxSetLoop(sfxStreamID[idx], 0);
                    }
                    backend.sfxSetVolume(sfxStreamID[idx], 0.0f, 0.0f);
                    sfxVolume[idx][0] = volumeLeft;
                    sfxVolume[idx][1] = volumeRight;
                    sfxFadeTimeTotal[idx] = fpFadeInTime;
                    if (fpFadeInTime > 0) {
                        sfxFadeTimeCurrent[idx] = 0;
                        sfxFadingOut[idx] = false;
                        volumeRight = 0;
                        volumeLeft = 0;
                    }
                    float fVolLeft = volumeLeft * 0.01f;
                    float fVolRight = volumeRight * 0.01f;
                    int loopCount = _looping ? -1 : 0;
                    int priority = _looping ? 1 : 0;
                    sfxStreamID[idx] = backend.sfxPlay(id, fVolLeft, fVolRight, priority, loopCount, 1.0f);
                    if (!_looping && sfxPlayDuration[idx] != 0) {
                        sfxPlayTimer[idx] = 0;
                        sfxPlaying[idx] = true;
                    }
                }
                sfxPaused[idx] = false;
                sfxLooping[idx] = _looping;
            }
        }
    }

    public static void musicStop() {
        if (musicPlayer) {
            backend.musicStop();
        }
        musicCurrent = -1;
    }

    public static void sfxStop(int idx, int fpFadeOutTime) {
        if (soundLoaded) {
            if (fpFadeOutTime > 0) {
                sfxFadeTimeTotal[idx] = fpFadeOutTime;
                sfxFadeTimeCurrent[idx] = 0;
                sfxFadingOut[idx] = true;
            } else if (sfxPool && sfxStreamID[idx] != 0) {
                backend.sfxSetLoop(sfxStreamID[idx], 0);
                backend.sfxSetVolume(sfxStreamID[idx], 0.0f, 0.0f);
                sfxStreamID[idx] = 0;
                sfxPlaying[idx] = false;
            }
        }
    }

    public static void sfxStopAll() {
        if (soundLoaded && sfxPool) {
            for (int i = 0; i < sfxNumFiles; i++) {
                if (sfxStreamID[i] != 0) {
                    backend.sfxSetLoop(sfxStreamID[i], 0);
                    backend.sfxSetVolume(sfxStreamID[i], 0.0f, 0.0f);
                    sfxStreamID[i] = 0;
                    sfxPlaying[i] = false;
                }
            }
        }
    }

    public static void sfxPause(int idx, boolean p) {
        if (soundLoaded && sfxPool && sfxStreamID[idx] != 0) {
            if (p) {
                backend.sfxPause(sfxStreamID[idx]);
            } else {
                backend.sfxResume(sfxStreamID[idx]);
            }
            sfxPaused[idx] = p;
        }
    }

    public static boolean sfxIsPaused(int idx) {
        if (soundLoaded) {
            return sfxPaused[idx];
        }
        return false;
    }

    public static boolean sfxIsLooping(int idx) {
        return soundLoaded && sfxLooping[idx] && sfxStreamID[idx] != 0;
    }

    public static boolean sfxIsFadingIn(int idx) {
        return soundLoaded && sfxFadeTimeTotal[idx] > 0 && !sfxFadingOut[idx];
    }

    public static boolean sfxIsFadingOut(int idx) {
        return soundLoaded && sfxFadeTimeTotal[idx] > 0 && sfxFadingOut[idx];
    }

    public static boolean sfxIsPlaying(int idx) {
        if (soundLoaded) {
            return sfxPlaying[idx];
        }
        return false;
    }

    public static void musicSetVolume(int vol) {
        musicVolume = vol;
        if (musicPlayer) {
            float fVol = vol == 100 ? 1.0f : vol * 0.01f;
            backend.musicSetVolume(fVol, fVol);
        }
    }

    public static void sfxSetVolume(int idx, int vol) {
        sfxSetVolumeStereo(idx, vol, vol);
    }

    public static void sfxSetVolumeStereo(int idx, int volLeft, int volRight) {
        if (soundLoaded) {
            if (volLeft < 0) {
                volLeft = 0;
            } else if (volLeft > 100) {
                volLeft = 100;
            }
            if (volRight < 0) {
                volRight = 0;
            } else if (volRight > 100) {
                volRight = 100;
            }
            if (sfxPool && sfxStreamID[idx] != 0) {
                sfxVolume[idx][0] = volLeft;
                sfxVolume[idx][1] = volRight;
                if (sfxFadeTimeTotal[idx] == 0) {
                    float fVolLeft = volLeft * 0.01f;
                    float fVolRight = volRight * 0.01f;
                    backend.sfxSetVolume(sfxStreamID[idx], fVolLeft, fVolRight);
                }
            }
        }
    }

    public static void sfxSetRate(int idx, int rate) {
        if (soundLoaded && sfxPool && sfxStreamID[idx] != 0) {
            sfxRate[idx] = rate;
            backend.sfxSetRate(sfxStreamID[idx], rate * 1.5258789E-5f);
        }
    }

    public static void sfxSaveLoops() {
    }

    public static void sfxRestoreLoops() {
    }

    public static void sfxClearSavedLoops() {
        if (soundLoaded) {
            for (int i = 0; i < sfxNumFiles; i++) {
                sfxSavedLooping[i] = false;
            }
            sfxSavedLoopsCallCount = 0;
        }
    }

    public static void enableSound(boolean enabled) {
        soundEnabled = enabled;
        if (!soundEnabled) {
            musicStop();
            sfxStopAll();
        }
    }

    public static void process() {
        if (soundLoaded) {
            int dt = Host.fp_deltatime;
            for (int i = 0; i < sfxNumFiles; i++) {
                if (sfxPlaying[i]) {
                    int[] iArr = sfxPlayTimer;
                    iArr[i] = iArr[i] + dt;
                    if (sfxPlayTimer[i] >= sfxPlayDuration[i]) {
                        sfxPlayTimer[i] = 0;
                        sfxPlaying[i] = false;
                    }
                }
                if (sfxFadeTimeTotal[i] > 0) {
                    if (sfxFadingOut[i]) {
                        int[] iArr2 = sfxFadeTimeCurrent;
                        iArr2[i] = iArr2[i] + dt;
                        if (sfxFadeTimeCurrent[i] >= sfxFadeTimeTotal[i]) {
                            sfxFadeTimeTotal[i] = 0;
                            sfxStop(i, 0);
                        } else {
                            float fVol = 1.0f - (((float) sfxFadeTimeCurrent[i]) / ((float) sfxFadeTimeTotal[i]));
                            float fVolLeft = 1.0f;
                            float fVolRight = 1.0f;
                            if (sfxVolume[i][0] < 100) {
                                fVolLeft = sfxVolume[i][0] * fVol * 0.01f;
                            }
                            if (sfxVolume[i][1] < 100) {
                                fVolRight = sfxVolume[i][1] * fVol * 0.01f;
                            }
                            backend.sfxSetVolume(sfxStreamID[i], fVolLeft, fVolRight);
                        }
                    } else {
                        int[] iArr3 = sfxFadeTimeCurrent;
                        iArr3[i] = iArr3[i] + dt;
                        if (sfxFadeTimeCurrent[i] >= sfxFadeTimeTotal[i]) {
                            sfxFadeTimeTotal[i] = 0;
                            float fVolLeft2 = 1.0f;
                            float fVolRight2 = 1.0f;
                            if (sfxVolume[i][0] < 100) {
                                fVolLeft2 = sfxVolume[i][0] * 0.01f;
                            }
                            if (sfxVolume[i][1] < 100) {
                                fVolRight2 = sfxVolume[i][1] * 0.01f;
                            }
                            backend.sfxSetVolume(sfxStreamID[i], fVolLeft2, fVolRight2);
                        } else {
                            float fVol2 = ((float) sfxFadeTimeCurrent[i]) / ((float) sfxFadeTimeTotal[i]);
                            float fVolLeft3 = 1.0f;
                            float fVolRight3 = 1.0f;
                            if (sfxVolume[i][0] < 100) {
                                fVolLeft3 = sfxVolume[i][0] * fVol2 * 0.01f;
                            }
                            if (sfxVolume[i][1] < 100) {
                                fVolRight3 = sfxVolume[i][1] * fVol2 * 0.01f;
                            }
                            backend.sfxSetVolume(sfxStreamID[i], fVolLeft3, fVolRight3);
                        }
                    }
                }
            }
        }
    }
}
