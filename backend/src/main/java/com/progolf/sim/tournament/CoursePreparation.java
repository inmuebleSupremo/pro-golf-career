package com.progolf.sim.tournament;

import com.progolf.sim.course.CourseSetup;
import java.util.Objects;

/** Immutable interpretation and exact factors selected when a tournament begins. */
public record CoursePreparation(Mode mode, CourseSetup setup) {
    public enum Mode { LEGACY_LATERAL, PERMANENT_UNCOMPRESSED }

    public CoursePreparation {
        Objects.requireNonNull(mode, "mode");
        Objects.requireNonNull(setup, "setup");
        if (mode == Mode.PERMANENT_UNCOMPRESSED
                && (setup.widthScale() != 1.0 || setup.windScale() != 1.0)) {
            throw new IllegalArgumentException("uncompressed preparation requires identity width and wind");
        }
    }

    public static CoursePreparation forNewEvent(Tier tier, EventPrestige prestige) {
        return new CoursePreparation(Mode.PERMANENT_UNCOMPRESSED, SetupDifficulty.forEvent(tier, prestige));
    }

    public static CoursePreparation forLegacyReview(Tier tier, EventPrestige prestige) {
        return new CoursePreparation(Mode.LEGACY_LATERAL, SetupDifficulty.legacyForEvent(tier, prestige));
    }
}
