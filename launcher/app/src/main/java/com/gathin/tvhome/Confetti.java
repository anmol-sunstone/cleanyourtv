package com.gathin.tvhome;

import android.graphics.Canvas;
import android.graphics.Paint;

import java.util.Random;

/**
 * The New Year finale's confetti, drawn by {@link SnowfallView}: gold, champagne and silver slips that flutter down
 * for the first seconds of the year. Those that come down over the dock (or the screensaver's snow) come to rest on
 * the snow there and lie on it until the plough, or the broom's wake, throws them off; the others fall past.
 * Everything lives in fixed arrays: nothing is allocated while it falls.
 */
final class Confetti {

    /** When it falls, seconds into the finale. */
    static final float FROM = 2f, UNTIL = 26f;
    private static final int SLIPS = 260;
    private static final byte FREE = 0, FLUTTERS = 1, LIES = 2, FLUNG = 3;
    private static final int[] COLOURS = {0xFFFFD75E, 0xFFF2B33D, 0xFFFFF4D6, 0xFFDCE5F0};

    private final Random rnd = new Random();
    private final Paint ink = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final byte[] state = new byte[SLIPS];
    /** Place, px; for a slip that lies on the snow {@code x} is dp along the ledge. */
    private final float[] x = new float[SLIPS], y = new float[SLIPS], vx = new float[SLIPS], vy = new float[SLIPS],
            turn = new float[SLIPS], spin = new float[SLIPS];
    private float owed;

    /**
     * Moves every slip on by {@code dt} seconds and draws it.
     *
     * @param into  seconds into the finale, negative once it is over: then nothing new falls
     * @param drift the snow to come to rest on, or null while there is none on screen
     * @param left  the ledge's left end and {@code top} its surface, px in this view
     * @param unit  one dp of the snow scene, px
     */
    void step(Canvas c, float dt, float w, float h, float into, SnowDrift drift, float left, float top, float unit,
              float density, boolean ploughing) {
        owed = into >= FROM && into < UNTIL ? owed + dt * 12f : 0f;
        for (int i = 0; i < SLIPS; i++) {
            if (state[i] == FREE) {
                if (owed < 1f) continue;
                owed -= 1f;
                state[i] = FLUTTERS;
                x[i] = rnd.nextFloat() * w;
                y[i] = -8f * density;
                vx[i] = (rnd.nextFloat() - 0.5f) * 30f;
                vy[i] = 75f + rnd.nextFloat() * 60f;
                turn[i] = rnd.nextFloat() * 360f;
                spin[i] = (rnd.nextFloat() - 0.5f) * 420f;
            }
            float px, py, flat = 1f;
            if (state[i] == LIES) {
                if (drift == null) continue;      // the dock is off the screen, and its snow with it
                px = left + x[i] * unit;
                py = top - drift.depth(x[i]) * unit - 0.6f * density;
                float past = (drift.blade() - x[i]) * drift.direction();
                if (ploughing && past >= 0f && past < 40f) {
                    state[i] = FLUNG;
                    vx[i] = drift.direction() * (60f + rnd.nextFloat() * 140f);
                    vy[i] = -(120f + rnd.nextFloat() * 200f);
                    x[i] = px;
                    y[i] = py;
                }
                flat = 0.45f;
            } else {
                turn[i] += spin[i] * dt;
                if (state[i] == FLUNG) vy[i] = Math.min(260f, vy[i] + 420f * dt);
                x[i] += (vx[i] + (state[i] == FLUNG ? 0f : 26f * (float) Math.sin(turn[i] * 0.02f))) * dt * density;
                float before = y[i];
                y[i] += vy[i] * dt * density;
                if (y[i] > h + 8f * density) {
                    state[i] = FREE;
                    continue;
                }
                if (state[i] == FLUTTERS && drift != null) {
                    float along = (x[i] - left) / unit;
                    if (along > 0f && along < drift.width()) {
                        float surface = top - drift.depth(along) * unit;
                        if (before < surface && y[i] >= surface) {
                            state[i] = LIES;
                            x[i] = along;
                            turn[i] = (rnd.nextFloat() - 0.5f) * 50f;
                            continue;
                        }
                    }
                }
                px = x[i];
                py = y[i];
                // it tumbles as it falls: seen edge on, then flat
                flat = 0.25f + 0.75f * Math.abs((float) Math.cos(turn[i] * 0.03f));
            }
            c.save();
            c.translate(px, py);
            c.rotate(turn[i]);
            ink.setColor(COLOURS[i % COLOURS.length]);
            c.drawRect(-3.2f * density, -1.9f * density * flat, 3.2f * density, 1.9f * density * flat, ink);
            c.restore();
        }
    }
}
