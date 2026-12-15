package com.progolf.sim.course;

import com.progolf.sim.putt.PuttingPolicy;
import com.progolf.sim.spatial.Surface;
import java.util.Objects;

/** Fixed-pin adapter for explicitly authored geometry. No generator, I/O or persistence policy. */
public final class AuthoredHoleFactory {
    private AuthoredHoleFactory() { }

    public static RoundHole fixedPin(GeneratedHole dimensions, Position2d cup) {
        Objects.requireNonNull(dimensions, "dimensions");
        Objects.requireNonNull(cup, "cup");
        if (dimensions.geometry().surfaceAt(dimensions.geometry().tee()) != Surface.TEE_BOX
                || dimensions.geometry().surfaceAt(cup) != Surface.GREEN) {
            throw new IllegalArgumentException("Authored tee/cup must classify as TEE_BOX/GREEN");
        }
        // The metadata object is an existing compatibility carrier, not generator provenance.
        // Neutral setup preserves every supplied polygon and explicit cup without pin derivation.
        return new RoundHole(dimensions, new PinPosition(0, 0), CourseSetup.standard(), cup,
                PuttingPolicy.PHYSICAL_V1);
    }
}
