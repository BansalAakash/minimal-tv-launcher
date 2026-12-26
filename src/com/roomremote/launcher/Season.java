package com.roomremote.launcher;

import java.util.Calendar;
import java.util.TimeZone;

/** What the calendar and the weather mean for the room: the season's look, and a few special days. India time. */
final class Season {
    static final int NONE = 0, CHRISTMAS = 1, FIREWORKS = 2, KITES = 3, TRICOLOUR = 4, HEARTS = 5, DIWALI = 6, HOLI = 7;

    // These two follow the moon, so each year has to be listed (yyyymmdd). A year that is missing just has no decoration.
    private static final int[] DIWALI_DAYS = {20271029, 20281017, 20291105};
    private static final int[] HOLI_DAYS = {20270322};

    static int test;   // yyyymmdd to pretend it is that day, 0 for the real one; set by `am start --ei day N`

    private Season() {}

    /** Today as yyyymmdd. */
    static int today() {
        if (test > 0) return test;
        Calendar c = Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata"));
        return c.get(Calendar.YEAR) * 10000 + (c.get(Calendar.MONTH) + 1) * 100 + c.get(Calendar.DAY_OF_MONTH);
    }

    /** The season by the date alone. */
    private static int byDate() {
        int md = today() % 10000;
        return md >= 1201 || md <= 215 ? Look.WINTER : md <= 315 ? Look.SPRING : md <= 531 ? Look.SUMMER : md <= 930 ? Look.MONSOON : Look.AUTUMN;
    }

    /** The look right now: rain or real heat outside wins over the date. */
    static int look() {
        int w = Weather.now(), d = byDate();
        if (w == Weather.RAIN) return Look.MONSOON;
        if (w == Weather.HOT && d != Look.WINTER) return Look.SUMMER;
        return d;
    }

    static boolean winter() { return look() == Look.WINTER; }

    /** Rain only falls if it is really raining, or if we cannot tell and it is the monsoon. */
    static boolean raining() { return Weather.now() == Weather.RAIN || Weather.now() == 0 && look() == Look.MONSOON; }

    static int special() {
        int d = today();
        for (int x : DIWALI_DAYS) if (x == d) return DIWALI;
        for (int x : HOLI_DAYS) if (x == d) return HOLI;
        switch (d % 10000) {
            case 1224: case 1225: return CHRISTMAS;
            case 1231: case 101: return FIREWORKS;
            case 114: case 115: return KITES;          // Makar Sankranti falls on one or the other
            case 126: case 815: return TRICOLOUR;      // Republic Day, Independence Day
            case 214: return HEARTS;
            default: return NONE;
        }
    }

    static final int CLEAR = 0, HAZY = 1, SNOW = 2, RAIN = 3;

    /** The sky that goes with what is falling: nobody sees the sun in the rain. */
    static int sky() {
        if (raining()) return RAIN;
        int l = look();
        return l == Look.WINTER ? SNOW : l == Look.MONSOON ? HAZY : CLEAR;
    }

    /** The day's own greeting, or null; `evening` is from sunset to midnight. */
    static String greeting(boolean evening) {
        switch (special()) {
            case CHRISTMAS: return "Merry Christmas";
            case FIREWORKS: return today() % 10000 == 101 ? "Happy New Year" : evening ? "Last night of the year" : "Last day of the year";
            case KITES: return "Happy Sankranti";
            case TRICOLOUR: return today() % 10000 == 126 ? "Happy Republic Day" : "Happy Independence Day";
            case HEARTS: return "Happy Valentine's Day";
            case DIWALI: return "Happy Diwali";
            case HOLI: return "Happy Holi";
            default: return null;
        }
    }
}
