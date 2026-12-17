package com.progolf.sim.world;

/**
 * World sizing and Pro-card allocation configuration. Defaults come from {@link WorldConstants}; tests can supply a smaller
 * config to build a fast world.
 */
public record WorldConfig(int populationSize, int weeksPerSeason, int eventsPerTierPerSeason, int fieldSize,
                          int coursePoolSize, int majorsPerSeason, int signatureEventsPerTier,
                          Integer proCardTarget) {

    /**
     * proCardTarget is a fixed TOTAL Pro membership target (human included), or null for the historical
     * rounded 16% of current membership. Missing saved values must stay null, regardless of population.
     * populationSize counts generated AI; a newly created human is additional.
     */
    public WorldConfig {
        if (populationSize < 4 || weeksPerSeason < 1 || eventsPerTierPerSeason < 1 || fieldSize < 1 || coursePoolSize < 1) {
            throw new IllegalArgumentException("World config values must be positive and populationSize >= 4");
        }
        if (proCardTarget != null && (proCardTarget < 1 || proCardTarget >= populationSize)) {
            throw new IllegalArgumentException("proCardTarget must be in 1..populationSize-1, or null for legacy allocation");
        }
        if (majorsPerSeason < 0 || signatureEventsPerTier < 0 || signatureEventsPerTier > eventsPerTierPerSeason) {
            throw new IllegalArgumentException("majors must be >= 0 and signature events in 0..eventsPerTierPerSeason");
        }
    }

    /** Existing custom configurations retain their proportional allocation, including explicit 480 worlds. */
    public WorldConfig(int populationSize, int weeksPerSeason, int eventsPerTierPerSeason, int fieldSize,
                       int coursePoolSize, int majorsPerSeason, int signatureEventsPerTier) {
        this(populationSize, weeksPerSeason, eventsPerTierPerSeason, fieldSize, coursePoolSize,
                majorsPerSeason, signatureEventsPerTier, null);
    }

    /** Backward-compatible config that applies the default prestige counts (spec: event-prestige). */
    public WorldConfig(int populationSize, int weeksPerSeason, int eventsPerTierPerSeason, int fieldSize,
                       int coursePoolSize) {
        this(populationSize, weeksPerSeason, eventsPerTierPerSeason, fieldSize, coursePoolSize,
                WorldConstants.MAJORS_PER_SEASON, WorldConstants.SIGNATURE_EVENTS_PER_TIER);
    }

    /** The default (full-size) world configuration. */
    public static WorldConfig defaults() {
        return new WorldConfig(WorldConstants.INITIAL_POPULATION, WorldConstants.WEEKS_PER_SEASON,
                WorldConstants.EVENTS_PER_TIER_PER_SEASON, WorldConstants.FIELD_SIZE, WorldConstants.COURSE_POOL_SIZE,
                WorldConstants.MAJORS_PER_SEASON, WorldConstants.SIGNATURE_EVENTS_PER_TIER, WorldConstants.PRO_CARD_TARGET);
    }
}
