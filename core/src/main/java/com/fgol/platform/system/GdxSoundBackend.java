package com.fgol.platform.system;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.files.FileHandle;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;

/*
 * NEW FILE (PLATFORM_ADAPTER, COMPAT_DEBT D2). Not part of the original game.
 * libGDX implementation of SoundBackend, reproducing the android.media.SoundPool(8, STREAM_MUSIC, 0) and
 * android.media.MediaPlayer behaviour the shipped SoundBank relied on.
 *
 * Threads. SoundBank.sfxSetFiles runs on the game's background loading thread (GameSoundManager.load), so
 * sfxLoad and sfxDurationMillis are called off the render thread; everything else is called from the render
 * thread. All state is guarded by this object's monitor. The gdx-backend-lwjgl3 1.14.2 jar is not in the local
 * Gradle cache (only its .pom/.module), so whether Audio.newSound is safe off the render thread could not be
 * checked against the backend source; it is therefore treated as unsafe: sfxLoad only resolves the file and
 * reads its duration (plain file IO), and the libGDX Sound is created on the render thread, one per frame by a
 * self-reposting Gdx.app.postRunnable pump, or synchronously by sfxPlay if the game plays a sound whose turn has
 * not come yet. Like SoundPool.play before its asynchronous load finished, sfxPlay returns 0 for a sound that
 * is not decoded yet when called off the render thread. The render thread is the constructing thread (the
 * launcher creates the backend after libGDX started) and is re-learned in every posted runnable.
 *
 * Streams. SoundPool's channel table is modelled here: at most 8 streams; a stream occupies its channel until
 * it ends (position tracked from the OGG duration, the rate and pauses), is stolen, or the pool is released.
 * SoundBank "stops" a sound with setLoop(0) + setVolume(0, 0), never SoundPool.stop, so a stopped stream keeps
 * its channel, silently, until the end of its current iteration, exactly as on Android.
 * Allocation follows AOSP SoundPool::allocateChannel_l: an idle channel if there is one; otherwise the channel
 * of lowest priority, the oldest allocated among equals, is stolen when the new priority is >= its priority;
 * otherwise play fails and returns 0.
 */
public class GdxSoundBackend implements SoundBackend {
    /** new SoundPool(8, AudioManager.STREAM_MUSIC, 0). */
    public static final int MAX_STREAMS = 8;
    /** SoundPool clamps the playback rate to [0.5, 2.0]. */
    private static final float MIN_RATE = 0.5f;
    private static final float MAX_RATE = 2.0f;

    private static final class Sample {
        final int soundId;
        final FileHandle file;
        volatile int durationMs; // 0 = unknown (yet): measured by the duration thread after loading
        Sound sound;
        boolean failed;

        int resourceId;
        boolean durationTried; // the duration thread has measured (or failed to measure) this sample

        Sample(int soundId, FileHandle file, int durationMs) {
            this.soundId = soundId;
            this.file = file;
            this.durationMs = durationMs;
        }
    }

    private static final class Stream {
        int streamId;
        Sample sample;
        long gdxId;
        int priority;
        int loop; // SoundPool semantics: -1 forever, 0 once, n = n more repeats
        float rate;
        boolean paused;
        double positionMs; // position in the sample, in sample time
        long lastNanos;
        long allocSeq;
        float volume; // DEBUG_ONLY (audio diagnostics): the libGDX volume last set
    }

    // ------------------------------------------------------------------ DEBUG_ONLY audio diagnostics (Perf.enabled)
    private long diagPlays, diagRejected, diagSteals, diagLoopSteals, diagLastSummary;

    private String channelsDesc() {
        StringBuilder b = new StringBuilder();
        int silent = 0;
        for (Stream c : channels) {
            if (c.volume <= 0.0f) silent++;
            b.append(' ').append(Host.resourceName(c.sample.resourceId)).append(c.loop != 0 ? "(loop" : "(").append(" p").append(c.priority)
                    .append(c.volume <= 0.0f ? " SILENT)" : ")");
        }
        return silent + " of " + channels.size() + " busy channels silent:" + b;
    }

    private void diagSummary(long now) {
        if (now - diagLastSummary < 10000000000L) return;
        diagLastSummary = now;
        Perf.log("AUDIO summary: plays " + diagPlays + ", rejected (no channel) " + diagRejected + ", steals " + diagSteals
                + " (loops stolen " + diagLoopSteals + "); now " + channelsDesc());
    }

    private final HashMap<Integer, Sample> samples = new HashMap<Integer, Sample>();
    private final ArrayList<Sample> pendingLoads = new ArrayList<Sample>();
    private final ArrayList<Stream> channels = new ArrayList<Stream>();
    private final HashMap<Integer, Integer> durationCache = new HashMap<Integer, Integer>();
    /** Android: asset folder holding the raw resources (with Host.rawSource); null = files in Host.resourceDir. */
    public static String internalRawDir = null;
    private int nextSoundId = 1;
    private int nextStreamId = 1;
    private long allocCounter = 0;
    private boolean pumpPosted = false;
    private volatile Thread renderThread;

    private Music music = null;

    public GdxSoundBackend() {
        renderThread = Thread.currentThread();
    }

    // ------------------------------------------------------------------ resources

    /** The raw resource file of an id (Host's lookup: file name up to the first dot = resource name). */
    private FileHandle resolve(int resourceId) {
        String fn = Host.rawFileName(resourceId);
        if (fn == null) return null;
        if (internalRawDir != null) return Gdx.files.internal(internalRawDir + "/" + fn);
        return Gdx.files.absolute(new File(Host.resourceDir, fn).getAbsolutePath());
    }

    private Thread durationThread = null;

    /** Measures the durations of loaded samples that have none yet (low priority, after the load requests). */
    private synchronized void startDurationThread() {
        if (durationThread != null && durationThread.isAlive()) return;
        durationThread = new Thread(new Runnable() {
            public void run() {
                while (true) {
                    Sample next = null;
                    synchronized (GdxSoundBackend.this) {
                        for (Sample s : samples.values()) {
                            if (s.durationMs == 0 && !s.durationTried) {
                                next = s;
                                break;
                            }
                        }
                        if (next == null) {
                            durationThread = null;
                            return;
                        }
                        next.durationTried = true;
                    }
                    next.durationMs = sfxDurationMillis(next.resourceId); // reads the file outside the monitor
                }
            }
        }, "sound durations");
        durationThread.setDaemon(true);
        durationThread.setPriority(Thread.MIN_PRIORITY);
        durationThread.start();
    }

    private boolean onRenderThread() {
        return Thread.currentThread() == renderThread;
    }

    // ------------------------------------------------------------------ SoundPool

    public int sfxLoad(int resourceId) {
        FileHandle f = resolve(resourceId);
        if (f == null || !f.exists()) return 0;
        // The duration is NOT measured here (2026-11-12 audit): reading every OGG in full (18 MB) inside sfxLoad delayed
        // SoundBank.soundLoaded far past the original, whose sfxLoad was the instant SoundPool.load, and SoundBank drops
        // sfxPlay silently until that flag is set (the start-up "Grabatron" line was lost). Known durations are used at
        // once; the rest are measured by a background thread (startDurationThread) and filled in when ready.
        Integer known;
        synchronized (this) {
            known = durationCache.get(resourceId);
        }
        int duration = known != null ? known : 0;
        boolean post = false;
        int id;
        synchronized (this) {
            id = nextSoundId++;
            if (nextSoundId <= 0) nextSoundId = 1;
            Sample s = new Sample(id, f, duration);
            s.resourceId = resourceId;
            samples.put(id, s);
            if (known == null) startDurationThread();
            if (onRenderThread()) {
                decode(s);
            } else {
                pendingLoads.add(s);
                if (!pumpPosted) {
                    pumpPosted = true;
                    post = true;
                }
            }
        }
        if (post) postPump(); // outside the monitor: postRunnable takes the application's own lock
        return id;
    }

    /**
     * Sounds handed to libGDX per frame by the load pump. 1 on desktop (OpenAL decodes each OGG synchronously, so one per
     * frame keeps the loading screen smooth). Android sets it high: there newSound is SoundPool.load, which returns at once
     * and decodes asynchronously, as the original's loading thread did for every sound at start-up. With 1 per frame the
     * start-up "Grabatron" line was requested before its turn, loaded on demand and played before SoundPool had it
     * ("play soundID .. not READY": silent), found on the tablet 2026-11-12.
     */
    public static int loadsPerFrame = 1;

    private void postPump() {
        Gdx.app.postRunnable(new Runnable() {
            public void run() {
                renderThread = Thread.currentThread();
                boolean more;
                synchronized (GdxSoundBackend.this) {
                    for (int k = 0; k < loadsPerFrame && !pendingLoads.isEmpty(); k++) decode(pendingLoads.remove(0));
                    more = !pendingLoads.isEmpty();
                    pumpPosted = more;
                }
                if (more) postPump(); // runs next frame: spreads decoding over the loading screen
            }
        });
    }

    /** Render thread only, under the monitor. */
    private void decode(Sample s) {
        if (s.sound != null || s.failed) return;
        long perfT0 = Perf.enabled ? System.nanoTime() : 0L;
        try {
            s.sound = Gdx.audio.newSound(s.file);
            if (Perf.enabled) {
                Perf.sounds++;
                Perf.soundNanos += System.nanoTime() - perfT0;
            }
        } catch (Exception e) {
            s.failed = true;
            System.out.println("GdxSoundBackend: cannot load " + s.file + ": " + e);
        }
    }

    public synchronized int sfxPlay(int soundId, float leftVolume, float rightVolume, int priority, int loop, float rate) {
        Sample s = samples.get(soundId);
        if (s == null) return 0;
        if (s.sound == null && !s.failed) {
            if (!onRenderThread()) {
                if (Perf.enabled) Perf.log("AUDIO not played (requested off the render thread before loading): " + Host.resourceName(s.resourceId));
                return 0; // SoundPool: "sample not ready"
            }
            pendingLoads.remove(s);
            decode(s);
        }
        if (s.sound == null) {
            if (Perf.enabled) Perf.log("AUDIO not played (sample " + (s.failed ? "failed to load" : "not loaded yet") + "): " + Host.resourceName(s.resourceId));
            return 0;
        }
        long now = System.nanoTime();
        reap(now);
        if (channels.size() >= MAX_STREAMS) {
            Stream victim = null;
            for (Stream c : channels) {
                if (victim == null || c.priority < victim.priority
                        || (c.priority == victim.priority && c.allocSeq < victim.allocSeq)) {
                    victim = c;
                }
            }
            if (priority < victim.priority) {
                if (Perf.enabled) {
                    diagRejected++;
                    Perf.log("AUDIO rejected " + Host.resourceName(s.resourceId) + " p" + priority + ": " + channelsDesc());
                }
                return 0; // no channel: SoundPool.play returns 0
            }
            if (Perf.enabled) {
                diagSteals++;
                if (victim.loop != 0) {
                    diagLoopSteals++;
                    Perf.log("AUDIO loop stolen: " + Host.resourceName(victim.sample.resourceId) + " by " + Host.resourceName(s.resourceId));
                }
            }
            victim.sample.sound.stop(victim.gdxId);
            channels.remove(victim);
        }
        float r = clampRate(rate);
        float vol = gdxVolume(leftVolume, rightVolume);
        float pan = gdxPan(leftVolume, rightVolume);
        long gdxId = loop != 0 ? s.sound.loop(vol, r, pan) : s.sound.play(vol, r, pan);
        if (gdxId == -1) {
            if (Perf.enabled) Perf.log("AUDIO not played (libGDX/SoundPool refused, e.g. not READY): " + Host.resourceName(s.resourceId));
            return 0;
        }
        Stream st = new Stream();
        st.streamId = nextStreamId++;
        if (nextStreamId <= 0) nextStreamId = 1;
        st.sample = s;
        st.gdxId = gdxId;
        st.priority = priority;
        st.loop = loop;
        st.rate = r;
        st.lastNanos = now;
        st.allocSeq = allocCounter++;
        st.volume = vol;
        channels.add(st);
        if (Perf.enabled) {
            diagPlays++;
            diagSummary(now);
        }
        return st.streamId;
    }

    public synchronized void sfxSetLoop(int streamId, int loop) {
        Stream st = find(streamId);
        if (st == null) return;
        st.loop = loop;
        st.sample.sound.setLooping(st.gdxId, loop != 0);
    }

    public synchronized void sfxSetVolume(int streamId, float leftVolume, float rightVolume) {
        Stream st = find(streamId);
        if (st == null) return;
        st.volume = gdxVolume(leftVolume, rightVolume);
        st.sample.sound.setPan(st.gdxId, gdxPan(leftVolume, rightVolume), gdxVolume(leftVolume, rightVolume));
    }

    public synchronized void sfxSetRate(int streamId, float rate) {
        Stream st = find(streamId); // advances the position at the old rate first
        if (st == null) return;
        st.rate = clampRate(rate);
        st.sample.sound.setPitch(st.gdxId, st.rate);
    }

    public synchronized void sfxPause(int streamId) {
        Stream st = find(streamId);
        if (st == null || st.paused) return;
        st.paused = true;
        st.sample.sound.pause(st.gdxId);
    }

    public synchronized void sfxResume(int streamId) {
        Stream st = find(streamId);
        if (st == null || !st.paused) return;
        st.paused = false;
        st.lastNanos = System.nanoTime();
        st.sample.sound.resume(st.gdxId);
    }

    public void sfxRelease() {
        final ArrayList<Sound> toDispose = new ArrayList<Sound>();
        synchronized (this) {
            for (Stream c : channels) c.sample.sound.stop(c.gdxId);
            channels.clear();
            for (Sample s : samples.values()) {
                if (s.sound != null) toDispose.add(s.sound);
                s.sound = null;
                s.failed = true;
            }
            samples.clear();
            pendingLoads.clear();
        }
        Runnable dispose = new Runnable() {
            public void run() {
                for (Sound snd : toDispose) snd.dispose();
            }
        };
        if (onRenderThread()) dispose.run();
        else Gdx.app.postRunnable(dispose);
    }

    /** The live stream with this id, position brought up to date; null for 0, stale or finished ids. */
    private Stream find(int streamId) {
        if (streamId == 0) return null;
        reap(System.nanoTime());
        for (Stream c : channels) {
            if (c.streamId == streamId) return c;
        }
        return null;
    }

    /** Advances every stream's position and frees the channels of streams that have ended. */
    private void reap(long now) {
        for (int i = channels.size() - 1; i >= 0; i--) {
            if (advance(channels.get(i), now)) channels.remove(i);
        }
    }

    /** True when the stream has played to its end. A sample of unknown duration holds its channel until stolen. */
    private static boolean advance(Stream st, long now) {
        long dt = now - st.lastNanos;
        st.lastNanos = now;
        if (st.paused || dt <= 0) return false;
        int dur = st.sample.durationMs;
        if (dur <= 0) return false;
        st.positionMs += dt / 1.0e6 * st.rate;
        while (st.positionMs >= dur) {
            if (st.loop == 0) return true;
            if (st.loop < 0) {
                st.positionMs %= dur;
                break;
            }
            st.positionMs -= dur;
            st.loop--;
            if (st.loop == 0) st.sample.sound.setLooping(st.gdxId, false); // last repeat now playing
        }
        return false;
    }

    private static float clampRate(float rate) {
        return rate < MIN_RATE ? MIN_RATE : rate > MAX_RATE ? MAX_RATE : rate;
    }

    private static float clamp01(float v) {
        return v < 0f ? 0f : v > 1f ? 1f : v;
    }

    /**
     * SoundPool applies two independent linear channel gains L and R. libGDX takes one gain and a pan in [-1, 1]
     * and applies its backend's pan law. Assuming a constant-power law (left = v * cos t, right = v * sin t,
     * t = (pan + 1) * pi / 4), choosing t = atan2(R, L) and v = sqrt((L^2 + R^2) / 2) reproduces SoundPool's L:R
     * ratio exactly and scales both channels by the same 1/sqrt(2) for every setting, so equal L = R maps to
     * pan 0 at volume L and the relative mix (distance attenuation, stereo placement, sfx vs music) is kept.
     */
    /**
     * Android: libGDX's AndroidSound.play(volume, pitch, pan) calls SoundPool.play(L, R) with L = R = volume and
     * scales one side linearly: pan < 0 -> R *= 1 - |pan|, pan > 0 -> L *= 1 - |pan| (read from gdx-backend-android
     * 1.14.2). So volume = max(L, R) and pan = -(1 - R / L) or 1 - L / R give SoundPool the original's L and R exactly.
     * Set by the Android launcher (2026-11-12; before, the constant-power mapping below played off-centre sounds up
     * to about 20 % quieter on their louder side than the original).
     */
    public static boolean linearPan = false;

    static float gdxVolume(float left, float right) {
        float l = clamp01(left), r = clamp01(right);
        if (linearPan) return Math.max(l, r);
        return (float) Math.sqrt((l * l + r * r) * 0.5);
    }

    static float gdxPan(float left, float right) {
        float l = clamp01(left), r = clamp01(right);
        if (l <= 0f && r <= 0f) return 0f;
        if (l == r) return 0f;
        if (linearPan) return l > r ? -(1f - r / l) : (1f - l / r);
        float pan = (float) (Math.atan2(r, l) * (4.0 / Math.PI) - 1.0);
        return pan < -1f ? -1f : pan > 1f ? 1f : pan;
    }

    // ------------------------------------------------------------------ MediaPlayer.getDuration

    public int sfxDurationMillis(int resourceId) {
        synchronized (this) {
            Integer cached = durationCache.get(resourceId);
            if (cached != null) return cached;
        }
        FileHandle f = resolve(resourceId);
        int ms = 0;
        if (f != null) {
            try {
                ms = oggDurationMillis(f.readBytes());
            } catch (RuntimeException e) { // GdxRuntimeException from readBytes
                ms = 0;
            }
        }
        synchronized (this) {
            durationCache.put(resourceId, ms);
        }
        return ms;
    }

    private static byte[] readAll(File f) throws IOException {
        InputStream in = new FileInputStream(f);
        try {
            long len = f.length();
            if (len > Integer.MAX_VALUE) throw new IOException("too large");
            byte[] b = new byte[(int) len];
            int off = 0;
            while (off < b.length) {
                int n = in.read(b, off, b.length - off);
                if (n < 0) break;
                off += n;
            }
            if (off == b.length) return b;
            byte[] t = new byte[off];
            System.arraycopy(b, 0, t, 0, off);
            return t;
        } finally {
            in.close();
        }
    }

    private static final int[] CRC_TABLE = new int[256];

    static {
        for (int i = 0; i < 256; i++) {
            int r = i << 24;
            for (int k = 0; k < 8; k++) r = (r & 0x80000000) != 0 ? (r << 1) ^ 0x04C11DB7 : r << 1;
            CRC_TABLE[i] = r;
        }
    }

    private static long le(byte[] b, int off, int n) {
        long v = 0;
        for (int i = n - 1; i >= 0; i--) v = (v << 8) | (b[off + i] & 0xFF);
        return v;
    }

    /**
     * Duration of an Ogg Vorbis file in ms: granule position of the last valid page of the Vorbis logical stream
     * divided by the sample rate of its identification header, rounded to the nearest ms. Pages are validated by
     * capture pattern, version, bounds and CRC; on any mismatch the parser resyncs on the next "OggS".
     * Returns 0 when there is no Vorbis stream or no page with a granule position.
     */
    public static int oggDurationMillis(byte[] d) {
        int pos = 0;
        long rate = 0;
        long serial = -1;
        long lastGranule = -1;
        int len = d.length;
        while (pos + 27 <= len) {
            if (d[pos] != 'O' || d[pos + 1] != 'g' || d[pos + 2] != 'g' || d[pos + 3] != 'S' || d[pos + 4] != 0) {
                pos++;
                continue;
            }
            int nseg = d[pos + 26] & 0xFF;
            if (pos + 27 + nseg > len) break;
            int body = 0;
            for (int i = 0; i < nseg; i++) body += d[pos + 27 + i] & 0xFF;
            int pageLen = 27 + nseg + body;
            if (pos + pageLen > len) { // truncated page: try a later one
                pos++;
                continue;
            }
            int crc = 0;
            for (int i = 0; i < pageLen; i++) {
                int b = (i >= 22 && i < 26) ? 0 : d[pos + i] & 0xFF;
                crc = (crc << 8) ^ CRC_TABLE[((crc >>> 24) ^ b) & 0xFF];
            }
            if (crc != (int) le(d, pos + 22, 4)) {
                pos++;
                continue;
            }
            int headerType = d[pos + 5] & 0xFF;
            long granule = le(d, pos + 6, 8);
            long pageSerial = le(d, pos + 14, 4);
            int bodyOff = pos + 27 + nseg;
            if (serial < 0) {
                if ((headerType & 0x02) != 0 && body >= 30 && d[bodyOff] == 1 && d[bodyOff + 1] == 'v'
                        && d[bodyOff + 2] == 'o' && d[bodyOff + 3] == 'r' && d[bodyOff + 4] == 'b'
                        && d[bodyOff + 5] == 'i' && d[bodyOff + 6] == 's') {
                    rate = le(d, bodyOff + 12, 4);
                    serial = pageSerial;
                }
            } else if (pageSerial == serial && granule != -1L) {
                lastGranule = granule;
            }
            pos += pageLen;
        }
        if (rate <= 0 || lastGranule < 0) return 0;
        long ms = (lastGranule * 1000L + rate / 2) / rate;
        return ms > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) ms;
    }

    // ------------------------------------------------------------------ MediaPlayer (music)

    public synchronized boolean musicLoad(int resourceId) {
        musicRelease();
        FileHandle f = resolve(resourceId);
        if (f == null || !f.exists()) return false; // MediaPlayer.create returned null
        try {
            music = Gdx.audio.newMusic(f);
            return true;
        } catch (Exception e) {
            System.out.println("GdxSoundBackend: cannot load music " + f + ": " + e);
            music = null;
            return false;
        }
    }

    /**
     * MediaPlayer.start: no-op while playing; from prepared, paused or playback-completed it (re)starts, from the
     * beginning after completion. libGDX Music.play behaves the same; after Music.stop it starts from the
     * beginning. (SoundBank never starts a stopped player: musicStop sets musicCurrent = -1, so the next musicPlay
     * re-creates the player, which also starts at the beginning.)
     */
    public synchronized void musicStart() {
        if (music != null && !music.isPlaying()) music.play();
    }

    public synchronized void musicSetLooping(boolean looping) {
        if (music != null) music.setLooping(looping);
    }

    public synchronized void musicSetVolume(float leftVolume, float rightVolume) {
        if (music == null) return;
        if (clamp01(leftVolume) == clamp01(rightVolume)) {
            music.setVolume(clamp01(leftVolume)); // SoundBank always passes equal volumes
        } else {
            music.setPan(gdxPan(leftVolume, rightVolume), gdxVolume(leftVolume, rightVolume));
        }
    }

    public synchronized void musicStop() {
        if (music != null) music.stop();
    }

    public synchronized void musicRelease() {
        if (music != null) {
            music.stop();
            music.dispose();
            music = null;
        }
    }
}
