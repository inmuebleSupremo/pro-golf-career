package com.progolf.sim.tournament;

import com.progolf.sim.course.CourseSetup;

/** Selects new-event preparation while retaining the former lateral policy for started tournaments. */
public final class SetupDifficulty {

    private SetupDifficulty() {
    }

    // Retained tier and prestige inputs keep the deterministic pin formula and legacy setup identical.
    private static final double TIER_DEVELOPMENT = 0.50;
    private static final double TIER_STANDARD = 0.58;
    private static final double TIER_PREMIER = 0.66;
    private static final double TIER_ELITE = 0.74;

    private static final double PRESTIGE_REGULAR = 0.00;
    private static final double PRESTIGE_SIGNATURE = 0.09;
    private static final double PRESTIGE_TOUR_CHAMPIONSHIP = 0.16;
    private static final double PRESTIGE_MAJOR = 0.24;

    // Width and wind coefficients are retained solely to continue tournaments begun under the old policy.
    private static final double WIDTH_EASY = 1.50, WIDTH_HARD = 0.45;   // effective green/fairway width
    private static final double PIN_EASY = 0.45, PIN_HARD = 2.60;       // pin tuck/depth aggression
    private static final double WIND_EASY = 0.70, WIND_HARD = 1.50;     // wind/exposure scale

    /** New tournaments keep their permanent terrain and natural weather while retaining exact pin aggression. */
    public static CourseSetup forEvent(Tier tier, EventPrestige prestige) {
        double difficulty = clamp01(tierBase(tier) + prestigeBump(prestige));
        return new CourseSetup(lerp(PIN_EASY, PIN_HARD, difficulty), 1.0, 1.0);
    }

    /** Frozen policy for a descriptor-free V2–V6 review that began before the preparation change. */
    public static CourseSetup legacyForEvent(Tier tier, EventPrestige prestige) {
        double difficulty = clamp01(tierBase(tier) + prestigeBump(prestige));
        double widthScale = lerp(WIDTH_EASY, WIDTH_HARD, difficulty);
        double pinAggression = lerp(PIN_EASY, PIN_HARD, difficulty);
        double windScale = lerp(WIND_EASY, WIND_HARD, difficulty);
        return new CourseSetup(pinAggression, windScale, widthScale);
    }

    private static double tierBase(Tier tier) {
        return switch (tier) {
            case DEVELOPMENT -> TIER_DEVELOPMENT;
            case STANDARD -> TIER_STANDARD;
            case PREMIER -> TIER_PREMIER;
            case ELITE -> TIER_ELITE;
        };
    }

    private static double prestigeBump(EventPrestige prestige) {
        return switch (prestige) {
            case REGULAR -> PRESTIGE_REGULAR;
            case SIGNATURE -> PRESTIGE_SIGNATURE;
            case TOUR_CHAMPIONSHIP -> PRESTIGE_TOUR_CHAMPIONSHIP;
            case MAJOR -> PRESTIGE_MAJOR;
        };
    }

    private static double lerp(double easy, double hard, double difficulty) {
        return easy + (hard - easy) * difficulty;
    }

    private static double clamp01(double v) {
        return v < 0.0 ? 0.0 : Math.min(v, 1.0);
    }
}
