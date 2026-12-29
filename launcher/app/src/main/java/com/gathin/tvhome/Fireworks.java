package com.gathin.tvhome;

import android.graphics.Canvas;
import android.graphics.Paint;

import java.util.Random;

/**
 * Fireworks for the turn of the year, drawn by {@link SnowfallView} over Home and over the clock screensaver. A
 * rocket climbs from behind the dock (on the screensaver, from the snow along the bottom) against gravity, trailing sparks, and bursts just before the top of its climb into a shell of sparks that
 * fly outwards, slow in the air, sink and fade, flickering as they die. A burst lights the snow on the dock
 * below it for a moment. About a third of the shells are gold willows, whose sparks hang and droop in long trails,
 * and a rocket can carry a word ({@link #launchWord}): its sparks fly out to the letters' outlines and hold them.
 * Everything lives in fixed arrays: nothing is allocated while they fly.
 */
final class Fireworks {

    private static final int ROCKETS = 8, SPARKS = 900;
    /** Sparks in a shell, and in a word. */
    private static final int SHELL = 84, WORD = 260;
    /** A willow's sparks fall slower than the others' and live about twice as long. */
    private static final float WILLOW_GRAVITY = 46f;
    /** Gravity on a climbing rocket and on a spark, dp/s²; a spark is light and the air slows it quickly. */
    private static final float ROCKET_GRAVITY = 300f, SPARK_GRAVITY = 70f, SPARK_DRAG = 1.9f;
    private static final int[] COLOURS = {0xFFFFD75E, 0xFFFF5A4D, 0xFF7CE38B, 0xFF8FD3FF, 0xFFFF8AD8, 0xFFFFF4D6};

    private final float density;
    private final Random rnd = new Random();
    private final Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG), tail = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final boolean[] rOn = new boolean[ROCKETS];
    private final float[] rx = new float[ROCKETS], ry = new float[ROCKETS], rvx = new float[ROCKETS],
            rvy = new float[ROCKETS], rFuse = new float[ROCKETS];
    private final boolean[] rWord = new boolean[ROCKETS];

    private final float[] sx = new float[SPARKS], sy = new float[SPARKS], svx = new float[SPARKS],
            svy = new float[SPARKS], sAge = new float[SPARKS], sLife = new float[SPARKS],
            sPull = new float[SPARKS], sTail = new float[SPARKS];
    /** Where the word's sparks go, dp from its middle, x and y in turn; empty until the first word. */
    private float[] word = new float[0];
    private final int[] sColour = new int[SPARKS];

    /** The last burst's light, 1 fading to 0, where it was and its colour. */
    private float flash, flashX, flashY;
    private int flashColour;
    private int flying;
    /** Runs at every burst, or null. */
    Runnable onBurst;

    Fireworks(float density) {
        this.density = density;
        tail.setStyle(Paint.Style.STROKE);
        tail.setStrokeCap(Paint.Cap.ROUND);
        for (int i = 0; i < SPARKS; i++) sLife[i] = -1f;
    }

    /** Whether anything is in the air or still glowing. */
    boolean busy() {
        return flying > 0 || flash > 0.01f;
    }

    /**
     * Sends a rocket up from ({@code x}, {@code from}) to burst near height {@code apex}, px. With every rocket
     * in the air it is not sent.
     */
    void launch(float x, float from, float apex) {
        launch(x, from, apex, false);
    }

    /**
     * Sends up a rocket that bursts into the outlines of {@code text} as {@code paint} would write it (its size
     * in px), centred on ({@code x}, {@code apex}).
     */
    void launchWord(String text, Paint paint, float x, float from, float apex) {
        android.graphics.Path outline = new android.graphics.Path();
        Paint left = new Paint(paint);
        left.setTextAlign(Paint.Align.LEFT);
        left.getTextPath(text, 0, text.length(), 0f, 0f, outline);
        android.graphics.RectF box = new android.graphics.RectF();
        outline.computeBounds(box, true);
        android.graphics.PathMeasure measure = new android.graphics.PathMeasure(outline, false);
        float total = 0f;
        do {
            total += measure.getLength();
        } while (measure.nextContour());
        if (total <= 0f) return;
        float step = total / WORD, at = 0f;
        float[] spots = new float[WORD * 2], spot = new float[2];
        int n = 0;
        measure.setPath(outline, false);
        do {
            for (; at < measure.getLength() && n < WORD; at += step) {
                if (!measure.getPosTan(at, spot, null)) continue;
                spots[2 * n] = (spot[0] - box.centerX()) / density;
                spots[2 * n + 1] = (spot[1] - box.centerY()) / density;
                n++;
            }
            at -= measure.getLength();
        } while (measure.nextContour());
        word = java.util.Arrays.copyOf(spots, 2 * n);
        launch(x, from, apex, true);
    }

    private void launch(float x, float from, float apex, boolean asWord) {
        for (int i = 0; i < ROCKETS; i++) {
            if (rOn[i]) continue;
            float climb = Math.max(40f, (from - apex) / density);
            float up = (float) Math.sqrt(2f * ROCKET_GRAVITY * climb);
            rOn[i] = true;
            rx[i] = x;
            ry[i] = from;
            rWord[i] = asWord;
            rvx[i] = asWord ? 0f : (rnd.nextFloat() - 0.5f) * 50f;
            rvy[i] = -up;
            rFuse[i] = up / ROCKET_GRAVITY * 0.9f;
            return;
        }
    }

    private void burst(float x, float y) {
        int colour = COLOURS[rnd.nextInt(COLOURS.length)];
        int kind = rnd.nextInt(6);
        boolean ring = kind == 0, willow = kind >= 4;
        if (willow) colour = 0xFFFFC94F;
        float power = 260f + rnd.nextFloat() * 130f;
        int made = 0;
        for (int i = 0; i < SPARKS && made < SHELL; i++) {
            if (sLife[i] >= 0f) continue;
            made++;
            double a = rnd.nextFloat() * 2.0 * Math.PI;
            float speed = power * (ring ? 0.92f + 0.08f * rnd.nextFloat() : 0.3f + 0.7f * (float) Math.sqrt(rnd.nextFloat()));
            sx[i] = x;
            sy[i] = y;
            svx[i] = speed * (float) Math.cos(a);
            svy[i] = speed * (float) Math.sin(a);
            sAge[i] = 0f;
            sLife[i] = (1.5f + rnd.nextFloat() * 0.8f) * (willow ? 1.8f : 1f);
            sPull[i] = willow ? WILLOW_GRAVITY : SPARK_GRAVITY;
            sTail[i] = willow ? 0.3f : 0.11f;
            sColour[i] = made % 5 == 0 ? (willow ? 0xFFFFF1C4 : 0xFFFFFFFF) : colour;
        }
        light(x, y, colour);
    }

    /** The word opens: each spark is thrown just hard enough for the air to stop it at its place in the letters. */
    private void burstWord(float x, float y) {
        int made = 0, n = word.length / 2;
        for (int i = 0; i < SPARKS && made < n; i++) {
            if (sLife[i] >= 0f) continue;
            sx[i] = x;
            sy[i] = y;
            svx[i] = word[2 * made] * SPARK_DRAG;
            svy[i] = word[2 * made + 1] * SPARK_DRAG;
            sAge[i] = 0f;
            sLife[i] = 5.2f + rnd.nextFloat() * 0.8f;
            sPull[i] = 0f;
            sTail[i] = 0f;      // no trail: how a spark of the word is told from the others
            sColour[i] = made % 4 == 0 ? 0xFFFFFFFF : 0xFFFFE08A;
            made++;
        }
        light(x, y, 0xFFFFD75E);
    }

    private void light(float x, float y, int colour) {
        if (onBurst != null) onBurst.run();
        flash = 1f;
        flashX = x;
        flashY = y;
        flashColour = colour;
    }

    /**
     * Flies everything on by {@code dt} seconds and draws it. {@code left}, {@code right} and {@code top} are the
     * dock's top edge, px, lit by a burst; a {@code right} not beyond {@code left} means there is no dock to light.
     */
    void step(Canvas c, float dt, float left, float right, float top) {
        flying = 0;
        for (int i = 0; i < ROCKETS; i++) {
            if (!rOn[i]) continue;
            rvy[i] += ROCKET_GRAVITY * dt;
            rx[i] += rvx[i] * dt * density;
            ry[i] += rvy[i] * dt * density;
            rFuse[i] -= dt;
            if (rFuse[i] <= 0f) {
                rOn[i] = false;
                if (rWord[i]) burstWord(rx[i], ry[i]);
                else burst(rx[i], ry[i]);
                continue;
            }
            flying++;
            tail.setColor(0x96FFE2A0);
            tail.setStrokeWidth(1.4f * density);
            c.drawLine(rx[i], ry[i], rx[i] - rvx[i] * 0.05f * density, ry[i] - rvy[i] * 0.05f * density, tail);
            dot.setColor(0xFFFFF4D6);
            c.drawCircle(rx[i], ry[i], 1.7f * density, dot);
        }

        if (flash > 0.01f) {
            flash = Math.max(0f, flash - 4f * dt);
            dot.setColor(flashColour);
            // laid over each other the thin layers fade outwards, so neither light has an edge
            dot.setAlpha(Math.round(9 * flash));
            for (int k = 1; k <= 8; k++) c.drawCircle(flashX, flashY, 13f * k * density, dot);
            if (right > left) {
                dot.setAlpha(Math.round(11 * flash));
                for (int k = 1; k <= 6; k++) {
                    float in = 5f * k * density;
                    c.drawRect(left + in, top - 2.2f * k * density, right - in, top, dot);
                }
            }
        }

        float drag = (float) Math.exp(-SPARK_DRAG * dt);
        tail.setStrokeWidth(1.5f * density);
        for (int i = 0; i < SPARKS; i++) {
            if (sLife[i] < 0f) continue;
            sAge[i] += dt;
            float t = sAge[i] / sLife[i];
            if (t >= 1f) {
                sLife[i] = -1f;
                continue;
            }
            flying++;
            svx[i] *= drag;
            svy[i] = svy[i] * drag + sPull[i] * dt;
            sx[i] += svx[i] * dt * density;
            sy[i] += svy[i] * dt * density;
            boolean letter = sTail[i] == 0f;
            // a letter's sparks stay bright until they go, so that the word can be read
            float glow = letter ? Math.min(1f, (1f - t) * 4f) : 1f - t * t;
            if (t > 0.7f && !letter) glow *= 0.55f + 0.45f * (float) Math.sin(sAge[i] * 42f + i);
            int alpha = Math.round(255 * Math.max(0f, glow));
            tail.setColor(sColour[i]);
            tail.setAlpha(alpha * 2 / 3);
            if (!letter) c.drawLine(sx[i], sy[i], sx[i] - svx[i] * sTail[i] * density, sy[i] - svy[i] * sTail[i] * density, tail);
            dot.setColor(sColour[i]);
            dot.setAlpha(alpha);
            c.drawCircle(sx[i], sy[i], (letter ? 2.7f : 1.9f) * density, dot);
        }
    }
}
