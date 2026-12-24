package com.gathin.tvhome;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.time.LocalDate;

public class ChristmasDayTest {

    @Test
    public void onlyThe25thOfDecember() {
        assertFalse(ChristmasDay.is(LocalDate.of(2026, 12, 24)));
        assertTrue(ChristmasDay.is(LocalDate.of(2026, 12, 25)));
        assertFalse(ChristmasDay.is(LocalDate.of(2026, 12, 26)));
        assertFalse(ChristmasDay.is(LocalDate.of(2026, 11, 25)));
        assertTrue(ChristmasDay.is(LocalDate.of(2027, 12, 25)));
    }

    @Test
    public void theSleighComesSoonThenEveryThreeMinutesFromTheOtherSide() {
        ChristmasDay.Flight f = new ChristmasDay.Flight();
        float t = until(f, true);
        assertEquals(ChristmasDay.FIRST, t, 0.2f);
        assertEquals(1, f.dir);
        float crossing = 0f;
        while (f.step(0.1f, true)) crossing += 0.1f;
        assertEquals(ChristmasDay.CROSSING, crossing, 0.3f);
        assertEquals(ChristmasDay.EVERY, until(f, true), 1f);
        assertEquals(-1, f.dir);
    }

    @Test
    public void afterMidnightACrossingEndsButNoneStarts() {
        ChristmasDay.Flight f = new ChristmasDay.Flight();
        until(f, true);
        int steps = 0;
        while (f.step(0.1f, false)) steps++;
        assertTrue(steps > 50);
        for (int i = 0; i < 20000; i++) assertFalse(f.step(0.1f, false));
    }

    @Test
    public void theSleighStaysInTheSky() {
        for (float p = 0f; p <= 1f; p += 0.01f) {
            float home = ChristmasDay.height(p, false), saver = ChristmasDay.height(p, true);
            assertTrue(home > 0.35f && home < 0.45f);
            assertTrue(saver > 0.58f && saver < 0.62f);
        }
    }

    @Test
    public void theWireHangsBetweenItsHooks() {
        assertEquals(0f, ChristmasDay.sag(0f), 1e-4f);
        assertEquals(1f, ChristmasDay.sag(0.5f), 1e-4f);
        assertEquals(0f, ChristmasDay.sag(1f), 1e-4f);
    }

    private static float until(ChristmasDay.Flight f, boolean today) {
        float t = 0f;
        while (!f.step(0.1f, today) && t < 2000f) t += 0.1f;
        return t;
    }
}
