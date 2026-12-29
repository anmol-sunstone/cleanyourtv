package com.gathin.tvhome;

import java.io.File;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * How the Christmas skin turns into the new year, by the TV's own date. Christmas stays whole until 29 December.
 * From the 30th until the skin ends it has its New Year look ({@link #look}): the theme's New Year pictures
 * ({@link #pictures}), a sparkler for the candle, two glasses for the bell, a champagne glow, a tree in gold and
 * silver with no presents under it, and a driver in a party hat where Santa sat. The snow stays. Fireworks go up
 * about once a minute, more often through the evening of the 31st, when the greeting counts the hours and
 * minutes left; the last minute of the year is counted down on screen and the first one of the new year is a
 * finale. The clock screensaver's snow scene goes by the same dates.
 */
final class NewYear {

    /**
     * Seconds added to the TV's clock for everything the skin does by date. 0 in a real build; a test build sets
     * it to look at New Year's Eve on a TV in November.
     */
    static final long SHIFT_SECONDS = 0L;

    static final int CHRISTMAS = 0, EVE = 1, NEW_YEAR = 2;

    /** How long the finale lasts after midnight, seconds. */
    static final int FINALE_SECONDS = 60;
    /** A theme's New Year pictures are the files in wallpapers/ whose names start with this. */
    static final String PICTURE_PREFIX = "ny-";

    private NewYear() {
    }

    /** The date and time the skin goes by. */
    static LocalDateTime now() {
        return LocalDateTime.now().plusSeconds(SHIFT_SECONDS);
    }

    static LocalDate today() {
        return now().toLocalDate();
    }

    /** {@link #EVE} on 30 and 31 December, {@link #NEW_YEAR} in January, {@link #CHRISTMAS} otherwise. */
    static int phase(LocalDate day) {
        if (day.getMonthValue() == 1) return NEW_YEAR;
        return day.getMonthValue() == 12 && day.getDayOfMonth() >= 30 ? EVE : CHRISTMAS;
    }

    /** Whether the skin has its New Year look on this day: from 30 December on. */
    static boolean look(LocalDate day) {
        return phase(day) != CHRISTMAS;
    }

    /** Days until 1 January on 30 December (2) and on New Year's Eve (1); 0 on any other day. */
    static int daysToNewYear(LocalDate day) {
        return phase(day) == EVE ? 32 - day.getDayOfMonth() : 0;
    }

    /** The year being counted down to or just begun. */
    static int year(LocalDate day) {
        return day.getMonthValue() == 12 ? day.getYear() + 1 : day.getYear();
    }

    /**
     * Minutes left of the year from six in the evening of New Year's Eve, 360 down to 1, for the greeting; 0 at
     * any other time. A minute that has begun counts whole, so it goes down as the clock beside it goes up.
     */
    static int minutesLeft(LocalDateTime t) {
        if (t.getMonthValue() != 12 || t.getDayOfMonth() != 31 || t.getHour() < 18) return 0;
        return 24 * 60 - t.getHour() * 60 - t.getMinute();
    }

    /** The number to show in the last minute of the year, 60 down to 1; 0 at any other time. */
    static int countdown(LocalDateTime t) {
        if (t.getMonthValue() != 12 || t.getDayOfMonth() != 31 || t.getHour() != 23 || t.getMinute() != 59) return 0;
        return 60 - t.getSecond();
    }

    /** Seconds into the finale during the first minute of the year; -1 at any other time. */
    static float finale(LocalDateTime t) {
        if (t.getMonthValue() != 1 || t.getDayOfMonth() != 1 || t.getHour() != 0 || t.getMinute() != 0) return -1f;
        return t.getSecond() + t.getNano() / 1e9f;
    }

    /**
     * The usual wait between volleys of fireworks, seconds; 0 while there are none. About a minute on 30 December
     * and until six in the evening of the 31st; then half a minute, steadily less, ten seconds at eleven and five
     * as the year ends; in the finale about three rockets a second; a minute again on 1 January and four after it.
     */
    static float gap(LocalDateTime t) {
        int phase = phase(t.toLocalDate());
        if (phase == CHRISTMAS) return 0f;
        if (phase == NEW_YEAR) return finale(t) >= 0f ? 0.35f : t.getDayOfMonth() == 1 ? 60f : 240f;
        if (t.getDayOfMonth() == 30) return 60f;
        float evening = t.getHour() + t.getMinute() / 60f - 18f;
        if (evening < 0f) return 60f;
        return evening < 5f ? 30f - 4f * evening : 10f - 5f * (evening - 5f);
    }

    /** How many rockets go up together at most: three, two in the evening of the 31st, one in the finale. */
    static int volley(LocalDateTime t) {
        if (finale(t) >= 0f) return 1;
        return minutesLeft(t) > 0 ? 2 : 3;
    }

    /** Presents lie under the tree from Christmas Day until the New Year look begins. */
    static boolean presents(LocalDate day) {
        return day.getMonthValue() == 12 && day.getDayOfMonth() >= 25 && !look(day);
    }

    /**
     * The pictures to rotate on this day. A theme's New Year pictures ({@link #PICTURE_PREFIX}) are shown, alone,
     * only while the Christmas skin has its New Year look; on every other day they are left out. A collection that
     * would end up empty is returned whole, so a theme with no New Year pictures keeps its own.
     */
    static List<File> pictures(List<File> all, boolean christmasSkinOn, LocalDate day) {
        boolean newYear = christmasSkinOn && look(day);
        List<File> kept = new ArrayList<>();
        for (File f : all) {
            if (f.getName().toLowerCase(Locale.ROOT).startsWith(PICTURE_PREFIX) == newYear) kept.add(f);
        }
        return kept.isEmpty() ? all : kept;
    }
}
