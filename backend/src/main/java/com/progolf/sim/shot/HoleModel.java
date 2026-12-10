package com.progolf.sim.shot;

import com.progolf.sim.spatial.ShotZoneProfile;
import com.progolf.sim.course.CourseGeometry;
import com.progolf.sim.course.ArchitectureStrategyPlan;
import com.progolf.sim.course.EffectiveArchitectureView;
import com.progolf.sim.course.HoleSpatialPlan;
import com.progolf.sim.course.Position2d;
import com.progolf.sim.course.GreenSurface;
import com.progolf.sim.putt.PuttingPolicy;

/**
 * The minimal hole geometry consumed by {@link RoundResolver}. Course generation (a separate change)
 * will produce concrete implementations; this core only depends on the contract.
 *
 * <p>A hole exposes its starting distance to the pin and, for any remaining distance, the reachable
 * {@link ShotZoneProfile} for the next shot.
 */
public interface HoleModel {

    /** Distance from the tee to the pin (yards). */
    double startDistance();

    /** The reachable zone profile for a shot played from {@code remainingDistance} to the pin. */
    ShotZoneProfile zoneProfileFor(double remainingDistance);

    /** The hole's par. Used by the decision policy (e.g. only a par 5 offers a lay-up); defaults to 4. */
    default int par() {
        return 4;
    }

    /**
     * The pin's lateral offset from the green's centre line (yards; signed). A tucked pin sits toward a
     * green edge, so attacking it risks the flanking hazard while aiming at centre plays safe. Defaults to
     * a centre pin (0) for holes that do not model pin placement.
     */
    default double pinLateral() {
        return 0.0;
    }

    /** Canonical terrain for generated production holes; null keeps legacy fixtures on the bounded adapter. */
    default CourseGeometry geometry() {
        return null;
    }

    /** Active cup for a spatial hole; null when this is a legacy one-dimensional fixture. */
    default Position2d cupPosition() {
        return null;
    }

    /**
     * Internal compatibility aim reference for a generated spatial hole. Legacy holes return {@code null},
     * which preserves the green-centre frame. This is not a player-facing free-aim control.
     */
    default Position2d progressionTarget(Position2d ball, Strategy strategy) {
        return null;
    }

    /**
     * V4-only semantic landing data for strategic target planning. A null value deliberately preserves the
     * existing V1/V2/V3 target policy and keeps the version boundary at the generated-course adapter.
     */
    default HoleSpatialPlan strategicLandingPlan() {
        return null;
    }

    /** Base-course strategy provenance; playing consumers use {@link #effectiveArchitectureView()}. */
    default ArchitectureStrategyPlan architectureStrategyPlan() {
        return null;
    }

    /** Setup-derived architecture coordinates for playing decisions; null on older or fixture holes. */
    default EffectiveArchitectureView effectiveArchitectureView() {
        return null;
    }

    /** Event-pinned putting policy; absent legacy hole implementations retain probability-based putting. */
    default PuttingPolicy puttingPolicy() {
        return PuttingPolicy.LEGACY;
    }

    /** Reconstructed authoritative field for an explicitly physical green; legacy holes return null. */
    default GreenSurface greenSurface() {
        return null;
    }
}
