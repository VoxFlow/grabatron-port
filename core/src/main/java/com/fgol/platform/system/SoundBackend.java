package com.fgol.platform.system;

/*
 * NEW FILE (PLATFORM_ADAPTER, COMPAT_DEBT D2). Not part of the original game.
 * The calls SoundBank made on android.media.SoundPool and android.media.MediaPlayer, as an interface,
 * so SoundBank's own bookkeeping stays as shipped. Method names and argument order follow the Android
 * calls they replace. The default implementation is silent.
 */
public interface SoundBackend {
    /** SoundPool.load: returns a sound id, 0 on failure. */
    int sfxLoad(int resourceId);

    /** SoundPool.play: returns a stream id, 0 on failure. */
    int sfxPlay(int soundId, float leftVolume, float rightVolume, int priority, int loop, float rate);

    void sfxSetLoop(int streamId, int loop);

    void sfxSetVolume(int streamId, float leftVolume, float rightVolume);

    void sfxSetRate(int streamId, float rate);

    void sfxPause(int streamId);

    void sfxResume(int streamId);

    void sfxRelease();

    /** MediaPlayer.getDuration of the given resource, in milliseconds; 0 if unknown. */
    int sfxDurationMillis(int resourceId);

    /** MediaPlayer.create: false on failure. Replaces any music already loaded. */
    boolean musicLoad(int resourceId);

    void musicStart();

    void musicSetLooping(boolean looping);

    void musicSetVolume(float leftVolume, float rightVolume);

    void musicStop();

    void musicRelease();

    SoundBackend SILENT = new SoundBackend() {
        public int sfxLoad(int resourceId) { return 0; }
        public int sfxPlay(int soundId, float l, float r, int priority, int loop, float rate) { return 0; }
        public void sfxSetLoop(int streamId, int loop) { }
        public void sfxSetVolume(int streamId, float l, float r) { }
        public void sfxSetRate(int streamId, float rate) { }
        public void sfxPause(int streamId) { }
        public void sfxResume(int streamId) { }
        public void sfxRelease() { }
        public int sfxDurationMillis(int resourceId) { return 0; }
        public boolean musicLoad(int resourceId) { return false; }
        public void musicStart() { }
        public void musicSetLooping(boolean looping) { }
        public void musicSetVolume(float l, float r) { }
        public void musicStop() { }
        public void musicRelease() { }
    };
}
