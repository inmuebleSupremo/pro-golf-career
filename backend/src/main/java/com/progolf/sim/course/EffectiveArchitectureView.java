package com.progolf.sim.course;

import com.progolf.sim.shot.Strategy;
import java.util.List;
import java.util.Objects;

/** Playing-space route intent derived once from immutable base architecture and the active setup. */
public final class EffectiveArchitectureView {
    private final HoleArchitecturePlan basePlan;
    private final double widthScale;
    private final List<Position2d> routePoints;
    private final List<LandingOption> landingOptions;

    public EffectiveArchitectureView(HoleArchitecturePlan basePlan, ArchitectureStrategyPlan baseStrategy,
                                     double widthScale) {
        this.basePlan = Objects.requireNonNull(basePlan, "basePlan");
        if (!Double.isFinite(widthScale) || widthScale <= 0.0) {
            throw new IllegalArgumentException("widthScale must be finite and positive");
        }
        this.widthScale = widthScale;
        if (baseStrategy != null && !baseStrategy.route().equals(basePlan.route())) {
            throw new IllegalArgumentException("strategy route must match base architecture route");
        }
        routePoints = basePlan.route().points().stream().map(this::toEffective).toList();
        landingOptions = baseStrategy == null ? List.of() : baseStrategy.landingZones().stream()
                .map(zone -> new LandingOption(zone.role(),
                        toEffective(zone.center(baseStrategy.route())),
                        effectiveStationAt(zone.routeDistance())))
                .toList();
    }

    /** Literal effective route points, in the same yard coordinates as RoundHole.geometry(). */
    public List<Position2d> routePoints() { return routePoints; }

    /** Literal effective option centres and their effective route stations; base extents are not exposed. */
    public List<LandingOption> landingOptions() { return landingOptions; }

    public double projectDistance(Position2d effectivePoint) {
        double best = 0.0;
        double bestSquared = Double.POSITIVE_INFINITY;
        double accumulated = 0.0;
        for (int i = 1; i < routePoints.size(); i++) {
            Position2d start = routePoints.get(i - 1);
            Position2d end = routePoints.get(i);
            double dx = end.x() - start.x();
            double dy = end.y() - start.y();
            double squaredLength = dx * dx + dy * dy;
            double t = Math.clamp(((effectivePoint.x() - start.x()) * dx
                    + (effectivePoint.y() - start.y()) * dy) / squaredLength, 0.0, 1.0);
            double px = start.x() + dx * t;
            double py = start.y() + dy * t;
            double squared = (effectivePoint.x() - px) * (effectivePoint.x() - px)
                    + (effectivePoint.y() - py) * (effectivePoint.y() - py);
            if (squared < bestSquared) {
                bestSquared = squared;
                best = accumulated + StrictMath.sqrt(squaredLength) * t;
            }
            accumulated += StrictMath.sqrt(squaredLength);
        }
        return best;
    }

    private double effectiveStationAt(double baseStation) {
        if (widthScale == 1.0) return baseStation;
        List<Position2d> basePoints = basePlan.route().points();
        double remaining = baseStation;
        double effectiveDistance = 0.0;
        for (int i = 1; i < basePoints.size(); i++) {
            double baseSegment = basePoints.get(i - 1).distanceTo(basePoints.get(i));
            double effectiveSegment = routePoints.get(i - 1).distanceTo(routePoints.get(i));
            if (remaining <= baseSegment) {
                return effectiveDistance + effectiveSegment * remaining / baseSegment;
            }
            effectiveDistance += effectiveSegment;
            remaining -= baseSegment;
        }
        return effectiveDistance;
    }

    /** Preserve the established base-route progression policy, then return its target in playing space. */
    public Position2d progressionTarget(Position2d effectiveBall, Strategy strategy) {
        Position2d baseBall = widthScale == 1.0 ? effectiveBall
                : new Position2d(effectiveBall.x() / widthScale, effectiveBall.y());
        return toEffective(basePlan.progressionTarget(baseBall, strategy));
    }

    private Position2d toEffective(Position2d basePoint) {
        return widthScale == 1.0 ? basePoint : new Position2d(basePoint.x() * widthScale, basePoint.y());
    }

    public record LandingOption(LandingZoneRole role, Position2d center, double routeDistance) { }
}
