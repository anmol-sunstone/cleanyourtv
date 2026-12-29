package com.gathin.tvhome;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;
import android.os.Handler;
import android.os.HandlerThread;

import java.util.Random;

/**
 * The sound of the New Year finale, for a theme with {@code midnight_sound}: distant booms, some with a crackle
 * after them, one for most of the bursts {@link Fireworks} draws in the first minute of the year. There is no sound
 * file: the booms are worked out when the last seconds of the year are counted down, on a thread of their own that
 * also plays them, and everything is let go when the finale ends. They play as media, at the TV's own volume, and
 * not at all when something else is already playing.
 */
final class Booms {

    static final int RATE = 22050, KINDS = 3;
    private static final int VOICES = 6;
    /** How loud the booms are against the TV's volume, at most. */
    private static final float GAIN = 0.7f;

    private final Random rnd = new Random();
    private final AudioTrack[] voices = new AudioTrack[VOICES];
    private final HandlerThread thread = new HandlerThread("booms");
    private final Handler handler;
    private int next;

    Booms(Context context) {
        AudioManager audio = context.getApplicationContext().getSystemService(AudioManager.class);
        thread.start();
        handler = new Handler(thread.getLooper());
        handler.post(() -> {
            if (audio == null || audio.isMusicActive()) return;
            for (int i = 0; i < VOICES; i++) voices[i] = voice(synth(i % KINDS, 2027L + i));
        });
    }

    /** A burst was drawn: one boom, a little after the light, as from some way off. */
    void burst() {
        handler.postDelayed(() -> {
            AudioTrack v = voices[next];
            next = (next + 1) % VOICES;
            if (v == null) return;
            try {
                // the oldest voice starts over: more than six booms at once are only noise
                v.stop();
                v.reloadStaticData();
                v.setVolume(GAIN * (0.45f + 0.55f * rnd.nextFloat()));
                v.play();
            } catch (IllegalStateException e) {
                // a TV that took the track back; the picture goes on without it
            }
        }, 120 + rnd.nextInt(160));
    }

    /** Stops every boom and lets the tracks go; for when the finale is over or its screen is left. */
    void release() {
        handler.removeCallbacksAndMessages(null);
        handler.post(() -> {
            for (int i = 0; i < VOICES; i++) {
                if (voices[i] != null) voices[i].release();
                voices[i] = null;
            }
            thread.quit();
        });
    }

    private static AudioTrack voice(short[] pcm) {
        try {
            AudioTrack t = new AudioTrack.Builder()
                    .setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
                    .setAudioFormat(new AudioFormat.Builder().setSampleRate(RATE)
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .setBufferSizeInBytes(pcm.length * 2)
                    .build();
            if (t.write(pcm, 0, pcm.length) == pcm.length) return t;
            t.release();
        } catch (RuntimeException e) {
            // no track to be had: the finale stays silent
        }
        return null;
    }

    /**
     * One boom, about two seconds: a low thump that sinks in pitch, a rumble of dull noise that dies away, and an
     * echo of both off the houses across the street. Kind 1 is deeper and longer; kind 2 crackles after the thump.
     */
    static short[] synth(int kind, long seed) {
        Random r = new Random(seed);
        int n = (int) (RATE * (kind == 0 ? 1.7f : 2.2f)), echo = (int) (RATE * (0.23f + 0.05f * kind));
        float[] out = new float[n];
        double phase = 0;
        float dull = 0f, duller = 0f, snap = 0f;
        for (int i = 0; i < n; i++) {
            double t = i / (double) RATE;
            double attack = Math.min(1.0, t / 0.004);
            phase += 2 * Math.PI * ((kind == 1 ? 46 : 58) + 70 * Math.exp(-t * 16)) / RATE;
            float noise = r.nextFloat() * 2f - 1f;
            // two gentle low-pass steps; they close as the boom dies, so its end is duller than its start
            float open = (float) (0.035 + 0.16 * Math.exp(-t * 9));
            dull += open * (noise - dull);
            duller += open * (dull - duller);
            double v = 0.75 * Math.sin(phase) * Math.exp(-t * (kind == 1 ? 4.2 : 6.5))
                    + 4.2 * duller * Math.exp(-t * (kind == 1 ? 2.6 : 3.6));
            if (kind == 2 && t > 0.35) {
                if (r.nextFloat() < 0.0035f) snap = (r.nextFloat() * 2f - 1f) * 0.5f;
                v += snap * noise * Math.exp(-(t - 0.35) * 2.4);
                snap *= 0.985f;
            }
            out[i] = (float) (v * attack);
        }
        for (int i = n - 1; i >= echo; i--) out[i] += 0.32f * out[i - echo];
        float peak = 0.001f;
        for (float v : out) peak = Math.max(peak, Math.abs(v));
        short[] pcm = new short[n];
        int tail = RATE / 5;
        for (int i = 0; i < n; i++) {
            float fade = Math.min(1f, (n - 1 - i) / (float) tail);   // ends on silence, without a click
            pcm[i] = (short) (out[i] / peak * 0.9f * fade * Short.MAX_VALUE);
        }
        return pcm;
    }
}
