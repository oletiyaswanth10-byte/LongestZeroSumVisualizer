package util;

import javax.sound.sampled.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Fully synthesized sound engine — no audio files needed.
 * All sounds are generated in real-time using PCM math:
 * sine waves, square waves, noise bursts, ADSR envelopes,
 * chords, arpeggios, and pitch bends.
 *
 * Uses a single-thread executor so sounds never block the UI thread.
 */
public class SoundEngine {

    private static final int SAMPLE_RATE = 44100;
    private static final ExecutorService executor = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "SoundEngine");
        t.setDaemon(true);
        return t;
    });

    private static boolean muted = false;
    private static float masterVolume = 0.75f;

    public static void setMuted(boolean m) { muted = m; }
    public static boolean isMuted()        { return muted; }
    public static void setVolume(float v)  { masterVolume = Math.max(0, Math.min(1, v)); }

    // ── Public sound triggers ─────────────────────────────────────

    /** Cheerful ascending arpeggio on correct answer */
    public static void playCorrect() {
        executor.submit(() -> {
            playNote(523.25f, 0.08f, 0.55f, WaveType.SINE);   // C5
            sleep(90);
            playNote(659.25f, 0.08f, 0.55f, WaveType.SINE);   // E5
            sleep(90);
            playNote(783.99f, 0.08f, 0.55f, WaveType.SINE);   // G5
            sleep(90);
            playChord(new float[]{1046.5f,1318.5f,1567.9f}, 0.10f, 0.6f, WaveType.SINE); // C6 maj
        });
    }

    /** Dramatic fanfare when finding the LONGEST subarray */
    public static void playPerfect() {
        executor.submit(() -> {
            // Rising fanfare with harmonics
            float[] notes = {523.25f, 659.25f, 783.99f, 1046.5f, 1318.5f};
            for (float n : notes) {
                playNote(n, 0.07f, 0.35f, WaveType.SINE);
                sleep(65);
            }
            playChord(new float[]{1046.5f, 1318.5f, 1567.9f, 2093f}, 0.12f, 0.9f, WaveType.SINE);
            sleep(400);
            playChord(new float[]{1046.5f, 1318.5f, 1567.9f, 2093f}, 0.08f, 0.5f, WaveType.SINE);
        });
    }

    /** Buzzy descending sound on wrong answer */
    public static void playWrong() {
        executor.submit(() -> {
            playPitchBend(400f, 120f, 0.14f, 0.55f, WaveType.SQUARE);
            sleep(100);
            playPitchBend(300f, 100f, 0.12f, 0.4f,  WaveType.SQUARE);
        });
    }

    /** Short soft tick every second while timer runs */
    public static void playTick() {
        executor.submit(() -> playNote(880f, 0.025f, 0.07f, WaveType.SINE));
    }

    /** Urgent double-tick when timer ≤ 5 seconds */
    public static void playUrgentTick() {
        executor.submit(() -> {
            playNote(1200f, 0.045f, 0.08f, WaveType.SQUARE);
            sleep(60);
            playNote(1200f, 0.045f, 0.06f, WaveType.SQUARE);
        });
    }

    /** Sparkle arpeggio when a power-up is activated */
    public static void playPowerUp() {
        executor.submit(() -> {
            float[] sparkle = {800f,1000f,1260f,1587f,2000f,2520f};
            for (float n : sparkle) {
                playNote(n, 0.055f, 0.14f, WaveType.SINE);
                sleep(50);
            }
        });
    }

    /** Triumphant level-complete jingle */
    public static void playLevelComplete() {
        executor.submit(() -> {
            int[] semis = {0,4,7,12,16,19,24};
            float root = 523.25f;
            for (int s : semis) {
                playNote(root * (float)Math.pow(2, s/12.0), 0.09f, 0.28f, WaveType.SINE);
                sleep(80);
            }
            playChord(new float[]{
                root*2, root*2*(float)Math.pow(2,4/12.0),
                root*2*(float)Math.pow(2,7/12.0)
            }, 0.12f, 1.0f, WaveType.SINE);
        });
    }

    /** Sad descending wail on game over */
    public static void playGameOver() {
        executor.submit(() -> {
            float[] notes = {523.25f, 440f, 349.23f, 261.63f};
            for (float n : notes) {
                playNote(n, 0.12f, 0.4f, WaveType.SQUARE);
                sleep(300);
            }
            playPitchBend(261.63f, 60f, 0.14f, 1.2f, WaveType.SQUARE);
        });
    }

    /** Rising "combo!" sound that escalates with combo count */
    public static void playCombo(int comboCount) {
        executor.submit(() -> {
            float base = 440f * (float)Math.pow(2, (comboCount-1)/6.0);
            base = Math.min(base, 2200f);
            playNote(base,        0.07f, 0.18f, WaveType.SINE);
            sleep(70);
            playNote(base*1.26f,  0.07f, 0.18f, WaveType.SINE);
            sleep(70);
            playNote(base*1.5f,   0.09f, 0.22f, WaveType.SINE);
        });
    }

    /** Soft pop when user clicks a block */
    public static void playBlockClick() {
        executor.submit(() -> playNote(600f, 0.03f, 0.055f, WaveType.SINE));
    }

    /** Short whoosh when dragging a range selection */
    public static void playSelect() {
        executor.submit(() -> playNoise(0.03f, 0.07f, 2000f));
    }

    /** Button hover / UI click */
    public static void playUIClick() {
        executor.submit(() -> playNote(700f, 0.02f, 0.04f, WaveType.SINE));
    }

    /** Short freeze whoosh for freeze power-up */
    public static void playFreeze() {
        executor.submit(() -> {
            // Descending noise sweep
            for (int i = 0; i < 6; i++) {
                float freq = 2000f - i*280f;
                playNote(freq, 0.04f, 0.05f, WaveType.SINE);
                sleep(35);
            }
        });
    }

    // ── Synthesis core ────────────────────────────────────────────

    private enum WaveType { SINE, SQUARE, TRIANGLE, SAWTOOTH }

    /** Play a single tone with ADSR envelope */
    private static void playNote(float freq, float amplitude, float durationSec, WaveType wave) {
        if (muted) return;
        int samples = (int)(SAMPLE_RATE * durationSec);
        byte[] buf = new byte[samples * 2];

        float attack  = 0.01f * SAMPLE_RATE;
        float decay   = 0.03f * SAMPLE_RATE;
        float sustain = 0.75f;
        float release = 0.15f * SAMPLE_RATE;

        for (int i = 0; i < samples; i++) {
            double t  = (double)i / SAMPLE_RATE;
            double env = envelope(i, samples, attack, decay, sustain, release);
            double raw = generateWave(freq, t, wave);
            short s = (short)(raw * amplitude * env * masterVolume * 32767);
            buf[i*2]   = (byte)(s & 0xFF);
            buf[i*2+1] = (byte)((s >> 8) & 0xFF);
        }
        playBuffer(buf);
    }

    /** Play a chord (multiple frequencies simultaneously) */
    private static void playChord(float[] freqs, float amplitude, float durationSec, WaveType wave) {
        if (muted) return;
        int samples = (int)(SAMPLE_RATE * durationSec);
        byte[] buf = new byte[samples * 2];
        float perNote = amplitude / freqs.length;

        float attack  = 0.01f * SAMPLE_RATE;
        float decay   = 0.04f * SAMPLE_RATE;
        float sustain = 0.70f;
        float release = 0.20f * SAMPLE_RATE;

        for (int i = 0; i < samples; i++) {
            double t   = (double)i / SAMPLE_RATE;
            double env = envelope(i, samples, attack, decay, sustain, release);
            double mix = 0;
            for (float freq : freqs) mix += generateWave(freq, t, wave);
            short s = (short)(mix * perNote * env * masterVolume * 32767);
            buf[i*2]   = (byte)(s & 0xFF);
            buf[i*2+1] = (byte)((s >> 8) & 0xFF);
        }
        playBuffer(buf);
    }

    /** Pitch-bending tone: sweeps from startFreq to endFreq over duration */
    private static void playPitchBend(float startFreq, float endFreq, float amplitude,
                                       float durationSec, WaveType wave) {
        if (muted) return;
        int samples = (int)(SAMPLE_RATE * durationSec);
        byte[] buf = new byte[samples * 2];

        float attack  = 0.005f * SAMPLE_RATE;
        float decay   = 0.02f  * SAMPLE_RATE;
        float sustain = 0.65f;
        float release = 0.25f  * SAMPLE_RATE;

        double phase = 0;
        for (int i = 0; i < samples; i++) {
            float t    = (float)i / samples;
            float freq = startFreq + (endFreq - startFreq) * t;
            double env = envelope(i, samples, attack, decay, sustain, release);
            phase += 2 * Math.PI * freq / SAMPLE_RATE;
            double raw = (wave == WaveType.SQUARE) ? Math.signum(Math.sin(phase)) : Math.sin(phase);
            short s = (short)(raw * amplitude * env * masterVolume * 32767);
            buf[i*2]   = (byte)(s & 0xFF);
            buf[i*2+1] = (byte)((s >> 8) & 0xFF);
        }
        playBuffer(buf);
    }

    /** White noise burst with low-pass feel (for whoosh/selection sounds) */
    private static void playNoise(float amplitude, float durationSec, float cutoffApprox) {
        if (muted) return;
        int samples = (int)(SAMPLE_RATE * durationSec);
        byte[] buf = new byte[samples * 2];
        java.util.Random rng = new java.util.Random();

        float attack  = 0.005f * SAMPLE_RATE;
        float release = 0.15f  * SAMPLE_RATE;
        double prev = 0;
        double alpha = cutoffApprox / (SAMPLE_RATE + cutoffApprox);

        for (int i = 0; i < samples; i++) {
            double env  = envelope(i, samples, attack, 0, 1.0f, release);
            double white = rng.nextGaussian();
            prev = prev + alpha*(white - prev);  // simple 1-pole filter
            short s = (short)(prev * amplitude * env * masterVolume * 32767);
            buf[i*2]   = (byte)(s & 0xFF);
            buf[i*2+1] = (byte)((s >> 8) & 0xFF);
        }
        playBuffer(buf);
    }

    private static double generateWave(float freq, double t, WaveType wave) {
        double phase = 2 * Math.PI * freq * t;
        switch (wave) {
            case SINE:     return Math.sin(phase);
            case SQUARE:   return Math.signum(Math.sin(phase));
            case TRIANGLE: return 2.0/Math.PI * Math.asin(Math.sin(phase));
            case SAWTOOTH: return 2.0*(t*freq - Math.floor(0.5 + t*freq));
            default:       return Math.sin(phase);
        }
    }

    private static double envelope(int i, int total,
                                    float attackSamples, float decaySamples,
                                    float sustainLevel, float releaseSamples) {
        int releaseStart = total - (int)releaseSamples;
        if (i < attackSamples) {
            return i / attackSamples;
        } else if (i < attackSamples + decaySamples) {
            float t = (i - attackSamples) / decaySamples;
            return 1.0 - t*(1.0 - sustainLevel);
        } else if (i >= releaseStart) {
            float t = (float)(i - releaseStart) / releaseSamples;
            return sustainLevel * (1.0 - t);
        }
        return sustainLevel;
    }

    private static void playBuffer(byte[] buf) {
        try {
            AudioFormat fmt = new AudioFormat(SAMPLE_RATE, 16, 1, true, false);
            DataLine.Info info = new DataLine.Info(SourceDataLine.class, fmt);
            if (!AudioSystem.isLineSupported(info)) return;
            SourceDataLine line = (SourceDataLine) AudioSystem.getLine(info);
            line.open(fmt, buf.length);
            line.start();
            line.write(buf, 0, buf.length);
            line.drain();
            line.close();
        } catch (Exception ignored) {}
    }

    private static void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException ignored) {}
    }
}
