package com.gathin.tvhome;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;

import java.time.LocalDate;

/**
 * What the Christmas skin adds on 25 December only: a string of fairy lights (along the dock on Home, across the
 * top of the clock screensaver), a cottage and a snowman in the screensaver's snow, and Santa's sleigh, which crosses the sky behind four reindeer soon after the
 * screen comes up and then every three minutes. Drawn with paths; nothing is allocated per frame.
 */
final class ChristmasDay {

    /** Seconds before the first crossing, between crossings, and that one crossing takes. */
    static final float FIRST = 7f, EVERY = 180f, CROSSING = 14f;

    private static final int[] BULB = {0xFFFFC94D, 0xFFFF5A4A, 0xFF5BD67A, 0xFF5AA9FF, 0xFFFF9A3C};
    private static final int SPARKLES = 44;
    /** The sleigh's back and the lead reindeer's nose, dp from the middle of the sleigh. */
    private static final float BACK = -24f, NOSE = 132f;

    private final Paint ink = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path sleigh = new Path(), runner = new Path(), hat = new Path(), wire = new Path(),
            roof = new Path();

    ChristmasDay() {
        line.setStyle(Paint.Style.STROKE);
        line.setStrokeCap(Paint.Cap.ROUND);
        line.setStrokeJoin(Paint.Join.ROUND);
        // the sleigh in dp, facing +x, its runners' foot at y = 0
        sleigh.moveTo(-20f, -5f);
        sleigh.quadTo(-25f, -13f, -23f, -22f);
        sleigh.quadTo(-17f, -21f, -15f, -14f);
        sleigh.lineTo(5f, -13f);
        sleigh.quadTo(11f, -13f, 13f, -20f);
        sleigh.quadTo(19f, -19f, 17f, -12f);
        sleigh.quadTo(15f, -5f, 7f, -5f);
        sleigh.close();
        runner.moveTo(-23f, 0f);
        runner.lineTo(15f, 0f);
        runner.quadTo(24f, -1f, 21f, -8f);
        runner.moveTo(-14f, -5f);
        runner.lineTo(-14f, 0f);
        runner.moveTo(7f, -5f);
        runner.lineTo(7f, 0f);
        roof.moveTo(-36f, -26.5f);
        roof.quadTo(-19f, -39f, -3f, -53f);
        roof.quadTo(0f, -55.5f, 3f, -53f);
        roof.quadTo(19f, -39f, 36f, -26.5f);
        roof.quadTo(33f, -23.5f, 28f, -28f);
        roof.lineTo(-28f, -28f);
        roof.quadTo(-33f, -23.5f, -36f, -26.5f);
        roof.close();
        hat.moveTo(-1.6f, -31.6f);
        hat.quadTo(-1f, -37f, -8f, -36.5f);
        hat.quadTo(-5.6f, -34.6f, -6f, -31f);
        hat.close();
    }

    static boolean is(LocalDate day) {
        return day.getMonthValue() == 12 && day.getDayOfMonth() == 25;
    }

    /** When the sleigh flies, and how far across it is. */
    static final class Flight {
        /** 0 to 1 across the screen, negative while there is no sleigh. */
        float at = -1f;
        /** 1 from the left, -1 from the right. */
        int dir = -1;
        private float wait = FIRST;

        /** Moves on by {@code dt} seconds; true while the sleigh is up. After the day it only finishes a crossing. */
        boolean step(float dt, boolean today) {
            if (at < 0f) {
                if (!today) return false;
                wait -= dt;
                if (wait > 0f) return false;
                at = 0f;
                dir = -dir;
                return true;
            }
            at += dt / CROSSING;
            if (at < 1f) return true;
            at = -1f;
            wait = EVERY;
            return false;
        }
    }

    /**
     * The sleigh's height at {@code p} of its way across, as a fraction of the screen from the top: under Home's
     * clock and picture caption, or on the screensaver ({@code ground}) between the clock and the tree's star.
     */
    static float height(float p, boolean ground) {
        float rise = (float) Math.sin(Math.PI * p);
        return ground ? 0.61f - 0.02f * rise : 0.43f - 0.06f * rise;
    }

    /** How far the wire hangs at {@code f} of the way between two hooks: 0 at the hooks, 1 in the middle. */
    static float sag(float f) {
        return 4f * f * (1f - f);
    }

    /**
     * Fairy lights on a wire from {@code l} to {@code r}, hung from {@code y}, all px. {@code span} is the distance
     * between hooks and {@code drop} how far the wire hangs, in units of {@code u} px. {@code secs} runs the slow
     * twinkle; a constant keeps the lights still.
     */
    void lights(Canvas c, float l, float r, float y, float u, float span, float drop, float secs) {
        if (r - l < span * u) return;
        int spans = Math.max(1, Math.round((r - l) / (span * u)));
        float each = (r - l) / spans;
        wire.rewind();
        wire.moveTo(l, y);
        for (int i = 0; i < spans; i++) {
            wire.quadTo(l + (i + 0.5f) * each, y + 2f * drop * u, l + (i + 1) * each, y);
        }
        line.setColor(0xB01E3A24);
        line.setStrokeWidth(0.9f * u);
        c.drawPath(wire, line);
        int per = 4;
        for (int i = 0; i < spans * per; i++) {
            float f = (i % per + 0.5f) / per;
            float x = l + (i / per + f) * each, top = y + drop * u * sag(f) + 1.6f * u;
            float glow = 0.68f + 0.32f * (float) Math.sin(secs * (0.7f + 0.5f * hash(i)) + i * 2.1f);
            ink.setColor(BULB[i % BULB.length]);
            ink.setAlpha(Math.round(34 * glow));
            c.drawCircle(x, top, 6.4f * u, ink);
            ink.setAlpha(Math.round(72 * glow));
            c.drawCircle(x, top, 3.8f * u, ink);
            ink.setAlpha(Math.round(110 + 145 * glow));
            c.drawCircle(x, top, 1.9f * u, ink);
        }
    }

    /** The sleigh, its reindeer and the sparkles behind them, on a screen {@code w} by {@code h} px. */
    void fly(Canvas c, Flight f, float w, float h, float u, float secs, boolean ground) {
        float ahead = NOSE * u, trail = 190f * u;
        // from wholly off one side until the last sparkle has left the other
        float way = w + ahead + trail;
        float gone = f.at * way - ahead;
        float x = f.dir > 0 ? gone : w - gone;
        float y = h * height(f.at, ground);

        // each sparkle keeps the place where it was shed, sinks a little and goes out
        float step = trail / SPARKLES;
        int newest = (int) Math.floor((gone + BACK * u) / step);
        for (int k = 0; k < SPARKLES; k++) {
            int n = newest - k;
            float at = n * step, age = (gone + BACK * u - at) / trail;
            if (age < 0f || age > 1f) continue;
            float sx = f.dir > 0 ? at : w - at;
            float sy = h * height(Math.max(0f, Math.min(1f, (at + ahead) / way)), ground)
                    + (-14f + 20f * hash(n) + 26f * age * age) * u;
            float twinkle = 0.55f + 0.45f * (float) Math.sin(secs * 9f + n * 1.9f);
            int alpha = Math.round(235 * (1f - age) * twinkle);
            ink.setColor(n % 3 == 0 ? 0xFFFFFFFF : 0xFFFFD75E);
            ink.setAlpha(alpha / 4);
            c.drawCircle(sx, sy, 3.2f * u, ink);
            ink.setAlpha(alpha);
            c.drawCircle(sx, sy, (0.7f + 0.8f * hash(n + 77)) * u, ink);
        }

        c.save();
        c.translate(x, y + 2.5f * u * (float) Math.sin(secs * 2.2f));
        c.scale(f.dir * u, u);
        // nose up on the way in, down on the way out
        c.rotate((ground ? -2f : -5f) * (float) Math.cos(Math.PI * f.at));
        line.setColor(0xFFC79A4B);
        line.setStrokeWidth(0.8f);
        c.drawLine(3f, -21f, 40f, -16f, line);
        c.drawLine(40f, -16f, 118f, -16f, line);
        for (int i = 0; i < 4; i++) reindeer(c, 40f + i * 25f, secs * 8f + i * 1.3f, i == 3);
        santa(c);
        c.restore();
    }

    /** A snowed-in cottage, its windows lit and its chimney smoking; its doorstep at ({@code x}, {@code ground}) px. */
    void cottage(Canvas c, float x, float ground, float u, float secs) {
        c.save();
        c.translate(x, ground);
        c.scale(u, u);
        for (int i = 0; i < 6; i++) {
            float age = (secs * 0.11f + i / 6f) % 1f;
            ink.setColor(0xFFDDE3EE);
            ink.setAlpha(Math.round(92 * (1f - age) * Math.min(1f, age * 6f)));
            c.drawCircle(19f + 13f * age + 2.5f * (float) Math.sin(secs * 0.6f + i * 2f), -61f - 36f * age,
                    2.4f + 6.5f * age, ink);
        }
        ink.setColor(0xFF7B3F30);
        c.drawRect(15f, -58f, 23f, -36f, ink);
        ink.setColor(0xFFF4F7FC);
        c.drawRoundRect(13.8f, -60.5f, 24.2f, -57f, 1.6f, 1.6f, ink);
        ink.setColor(0xFF6A4128);
        c.drawRect(-30f, -30f, 30f, 2f, ink);
        line.setColor(0xFF53301C);
        line.setStrokeWidth(0.7f);
        for (int i = 1; i < 6; i++) c.drawLine(-30f, -30f + i * 5.4f, 30f, -30f + i * 5.4f, line);
        ink.setColor(0xFFF4F7FC);
        c.drawPath(roof, ink);
        // the door, with a wreath on it
        ink.setColor(0xFF9E2B25);
        c.drawRoundRect(-6f, -20f, 6f, 2f, 1.5f, 1.5f, ink);
        line.setColor(0xFF2E8B4E);
        line.setStrokeWidth(1.7f);
        c.drawCircle(0f, -13.5f, 3f, line);
        ink.setColor(0xFFFFD75E);
        c.drawCircle(0f, -10.5f, 0.9f, ink);
        float fire = 0.86f + 0.09f * (float) Math.sin(secs * 2.3f) + 0.05f * (float) Math.sin(secs * 5.9f);
        window(c, -18.5f, fire);
        window(c, 18.5f, fire);
        // lights under the eaves
        for (int i = 0; i < 9; i++) {
            float glow = 0.65f + 0.35f * (float) Math.sin(secs * 1.1f + i * 1.9f);
            float bx = -30f + i * 7.5f;
            ink.setColor(BULB[i % BULB.length]);
            ink.setAlpha(Math.round(70 * glow));
            c.drawCircle(bx, -27.5f, 2.7f, ink);
            ink.setAlpha(Math.round(120 + 135 * glow));
            c.drawCircle(bx, -27.5f, 1.2f, ink);
        }
        c.restore();
    }

    private void window(Canvas c, float x, float fire) {
        ink.setColor(0xFFFFC46B);
        ink.setAlpha(Math.round(34 * fire));
        c.drawCircle(x, -14.5f, 13f, ink);
        ink.setAlpha(Math.round(255 * fire));
        c.drawRect(x - 6f, -20f, x + 6f, -9f, ink);
        line.setColor(0xFF3E2415);
        line.setStrokeWidth(1.1f);
        c.drawRect(x - 6f, -20f, x + 6f, -9f, line);
        c.drawLine(x, -20f, x, -9f, line);
        c.drawLine(x - 6f, -14.5f, x + 6f, -14.5f, line);
        ink.setColor(0xFFF4F7FC);
        c.drawRoundRect(x - 7.2f, -9.6f, x + 7.2f, -7.4f, 1f, 1f, ink);
    }

    /** A snowman in a top hat and a red scarf whose end stirs in the wind; it stands at ({@code x}, {@code ground}). */
    void snowman(Canvas c, float x, float ground, float u, float secs) {
        c.save();
        c.translate(x, ground);
        c.scale(u, u);
        line.setColor(0xFF6E4520);
        line.setStrokeWidth(1.1f);
        c.drawLine(-7f, -20f, -17f, -27f, line);
        c.drawLine(-14f, -25f, -17.5f, -23f, line);
        c.drawLine(7f, -20f, 17f, -25f, line);
        c.drawLine(14f, -23.6f, 16f, -28f, line);
        snowball(c, -8f, 11f);
        snowball(c, -21f, 8f);
        snowball(c, -32f, 6f);
        ink.setColor(0xFF20222A);
        c.drawCircle(-2.2f, -33.4f, 0.8f, ink);
        c.drawCircle(2.4f, -33.4f, 0.8f, ink);
        c.drawCircle(0.4f, -22.5f, 0.8f, ink);
        c.drawCircle(0.4f, -18.5f, 0.8f, ink);
        c.drawRect(-7f, -37.8f, 7f, -36.4f, ink);
        c.drawRect(-4.4f, -45.5f, 4.4f, -37f, ink);
        ink.setColor(0xFFC8322B);
        c.drawRect(-4.4f, -39.8f, 4.4f, -37.8f, ink);
        line.setColor(0xFFF08A2C);
        line.setStrokeWidth(1.6f);
        c.drawLine(0.6f, -31.6f, 5.4f, -30.8f, line);
        line.setColor(0xFFC8322B);
        line.setStrokeWidth(2.8f);
        c.drawLine(-5f, -27.4f, 5f, -27.4f, line);
        c.drawLine(4.4f, -27f, 8f + 1.4f * (float) Math.sin(secs * 1.7f), -19.5f, line);
        c.restore();
    }

    private void snowball(Canvas c, float y, float r) {
        // a cool rim, so that he stands out from the snow behind him
        ink.setColor(0xFFC3D0E4);
        c.drawCircle(0f, y, r, ink);
        ink.setColor(0xFFF6F9FF);
        c.drawCircle(-0.09f * r, -0.09f * r + y, 0.89f * r, ink);
    }

    private void santa(Canvas c) {
        // the sack behind him, with presents out of the top
        ink.setColor(0xFF2E8B57);
        c.drawRect(-19f, -32f, -13.5f, -25f, ink);
        ink.setColor(0xFF3F7FD0);
        c.drawRect(-12.5f, -30.5f, -8.5f, -25f, ink);
        ink.setColor(0xFF9A6533);
        c.drawRoundRect(-21f, -28f, -7f, -11f, 6f, 6f, ink);
        // Santa, one arm out to the reins
        ink.setColor(0xFFC8322B);
        c.drawRoundRect(-7.5f, -26f, 3f, -10f, 4.5f, 4.5f, ink);
        line.setColor(0xFFC8322B);
        line.setStrokeWidth(3f);
        c.drawLine(-1f, -22.5f, 4f, -20.5f, line);
        ink.setColor(0xFFF2C6A0);
        c.drawCircle(-2.6f, -29.4f, 3.2f, ink);
        ink.setColor(0xFFFFFFFF);
        c.drawCircle(-1.6f, -26.6f, 3.1f, ink);
        ink.setColor(0xFFC8322B);
        c.drawPath(hat, ink);
        ink.setColor(0xFFFFFFFF);
        c.drawRoundRect(-6.6f, -32.6f, -0.4f, -30.8f, 0.9f, 0.9f, ink);
        c.drawCircle(-8.2f, -36.2f, 1.4f, ink);
        ink.setColor(0xFFB3211D);
        c.drawPath(sleigh, ink);
        line.setColor(0xFFF2C14E);
        line.setStrokeWidth(1.3f);
        c.drawPath(sleigh, line);
        line.setStrokeWidth(1.7f);
        c.drawPath(runner, line);
    }

    /** One reindeer in a gallop, the middle of its body at {@code x}. */
    private void reindeer(Canvas c, float x, float gait, boolean lead) {
        c.save();
        c.translate(x, -14f + 1.2f * (float) Math.sin(gait));
        float swing = 4.5f * (float) Math.sin(gait);
        line.setColor(0xFF7A4E2B);
        line.setStrokeWidth(1.5f);
        c.drawLine(-6f, 2f, -8f - swing, 10f, line);
        c.drawLine(-4.5f, 2f, -5f + swing, 10f, line);
        c.drawLine(4.5f, 2f, 5f - swing, 10f, line);
        c.drawLine(6f, 2f, 9f + swing, 9f, line);
        ink.setColor(0xFFA06A3C);
        c.drawOval(-8.5f, -4f, 8f, 4f, ink);
        line.setColor(0xFFA06A3C);
        line.setStrokeWidth(3.4f);
        c.drawLine(6f, -1.5f, 10f, -8.5f, line);
        c.drawLine(10.4f, -9.5f, 14f, -8f, line);
        ink.setColor(0xFFF5E9D8);
        c.drawCircle(-8.8f, -1.8f, 1.5f, ink);
        line.setColor(0xFFD9B98A);
        line.setStrokeWidth(0.9f);
        c.drawLine(9.5f, -11f, 7f, -17f, line);
        c.drawLine(8.4f, -13.6f, 11f, -16.6f, line);
        c.drawLine(7.7f, -15.2f, 4.8f, -16f, line);
        line.setColor(0xFFC8322B);
        line.setStrokeWidth(1.2f);
        c.drawLine(6.4f, -5.4f, 9.6f, -3.8f, line);
        ink.setColor(0xFF1B1410);
        c.drawCircle(11.6f, -9.8f, 0.6f, ink);
        if (lead) {
            ink.setColor(0x60FF3B30);
            c.drawCircle(15.6f, -7.8f, 4.6f, ink);
            ink.setColor(0xFFFF3B30);
        }
        c.drawCircle(15.6f, -7.8f, lead ? 1.8f : 0.9f, ink);
        c.restore();
    }

    /** A fixed pseudo-random value in 0..1 for the n-th light or sparkle. */
    private static float hash(int n) {
        int v = n * 0x9E3779B1 + 0x51ED270B;
        v ^= v >>> 15;
        v *= 0x2C1B3C6D;
        v ^= v >>> 12;
        return (v & 0xFFFF) / 65535f;
    }
}
