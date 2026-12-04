package com.progolf.sim.world;

import java.time.LocalDate;
import java.time.DayOfWeek;
import java.time.MonthDay;

/**
 * The shared world calendar (REQ-105): the current season and week, advancing in discrete weekly turns.
 * Owns both the policy-resolved public dates and the playable-turn ranking clock.
 */
public final class WorldCalendar {

    private final int weeksPerSeason;
    private final LocalDate baseDate;
    private final CalendarPolicy policy;
    private static final MonthDay[] ANNUAL_ANCHORS = {
            MonthDay.of(1, 15), MonthDay.of(2, 12), MonthDay.of(2, 26), MonthDay.of(3, 5),
            MonthDay.of(3, 19), MonthDay.of(4, 2), MonthDay.of(4, 9), MonthDay.of(4, 23),
            MonthDay.of(5, 7), MonthDay.of(5, 14), MonthDay.of(5, 21), MonthDay.of(5, 28),
            MonthDay.of(6, 4), MonthDay.of(6, 11), MonthDay.of(6, 18), MonthDay.of(6, 25),
            MonthDay.of(7, 2), MonthDay.of(7, 9), MonthDay.of(7, 16), MonthDay.of(7, 23),
            MonthDay.of(7, 30), MonthDay.of(8, 13), MonthDay.of(8, 20), MonthDay.of(8, 27),
            MonthDay.of(9, 17), MonthDay.of(10, 1), MonthDay.of(10, 8), MonthDay.of(10, 15),
            MonthDay.of(10, 22), MonthDay.of(10, 29)
    };
    private int season = 1;
    private int week = 1;

    public WorldCalendar(int weeksPerSeason, int baseYear) {
        this(weeksPerSeason, baseYear, CalendarPolicy.LEGACY_CONSECUTIVE_WEEKS);
    }

    public WorldCalendar(int weeksPerSeason, int baseYear, CalendarPolicy policy) {
        this.weeksPerSeason = weeksPerSeason;
        this.baseDate = LocalDate.of(baseYear, 1, 1);
        this.policy = policy;
        if (policy == CalendarPolicy.ANNUAL_2026 && (weeksPerSeason != 30 || baseYear != 2026)) {
            throw new IllegalArgumentException("Annual calendar requires the standard 2026 30-week profile");
        }
    }

    public int currentSeason() {
        return season;
    }

    public int currentWeek() {
        return week;
    }

    public int weeksPerSeason() {
        return weeksPerSeason;
    }

    public CalendarPolicy policy() { return policy; }

    /** True when the current week is the last of the season. */
    public boolean isSeasonEnd() {
        return week >= weeksPerSeason;
    }

    /** The calendar date for a given season and week. */
    public LocalDate dateFor(int season, int week) {
        if (policy == CalendarPolicy.ANNUAL_2026) {
            if (week < 1 || week > ANNUAL_ANCHORS.length) throw new IllegalArgumentException("Invalid annual week: " + week);
            LocalDate anchor = ANNUAL_ANCHORS[week - 1].atYear(baseDate.getYear() + season - 1);
            int forward = Math.floorMod(DayOfWeek.THURSDAY.getValue() - anchor.getDayOfWeek().getValue(), 7);
            return anchor.plusDays(forward <= 3 ? forward : forward - 7);
        }
        return rankingDateFor(season, week);
    }

    /** Legacy-equivalent ranking clock: one seven-day interval per playable turn. */
    public LocalDate rankingDateFor(int season, int week) {
        long offsetWeeks = (long) (season - 1) * weeksPerSeason + (week - 1);
        return baseDate.plusWeeks(offsetWeeks);
    }

    public LocalDate rankingDate() { return rankingDateFor(season, week); }

    /** The current calendar date. */
    public LocalDate currentDate() {
        return dateFor(season, week);
    }

    /** Restores the calendar to a captured (season, week) position (spec: world-snapshot). */
    void restoreTo(int season, int week) {
        this.season = season;
        this.week = week;
    }

    /** Advances one week, rolling into the next season after the final week. */
    public void advance() {
        if (week >= weeksPerSeason) {
            season++;
            week = 1;
        } else {
            week++;
        }
    }
}
