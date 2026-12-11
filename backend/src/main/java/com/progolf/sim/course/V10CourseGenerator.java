package com.progolf.sim.course;

import com.progolf.sim.core.Rng;
import com.progolf.sim.core.SeedCoordinate;
import com.progolf.sim.core.Seeds;
import com.progolf.sim.core.SplitMix64Rng;
import com.progolf.sim.core.Attributes;
import com.progolf.sim.shot.BallState;
import com.progolf.sim.shot.Environment;
import com.progolf.sim.shot.StrategicTargetPlanner;
import com.progolf.sim.spatial.Surface;
import java.util.ArrayList;
import java.util.List;

/** Permanent, version-isolated architecture. Every selected hole is judged after canonical compilation. */
final class V10CourseGenerator {
    private static final long INTENT_SALT = 0x563130494e54454eL;
    private static final long DIMENSION_SALT = 0x56313044494d454eL;
    private static final long STRATEGY_SALT = 0x5631305354524154L;

    private V10CourseGenerator() { }

    static Course generate(SeedCoordinate coordinate, EnvironmentClassification family, String venueKey) {
        long seed = Seeds.forCoordinate(coordinate);
        CourseDesignProfile design = CoursePlanGenerator.profileFor(seed);
        CoursePlan coursePlan = CoursePlanGenerator.generate(seed, design);
        CourseArchitectureProfile profile = venueProfile(seed, family, venueKey);
        List<EnvironmentHoleCharacter> characters = V5EnvironmentPlanner.plan(coursePlan, family, profile, seed,
                family == EnvironmentClassification.LINKS);
        List<GeneratedHole> holes = new ArrayList<>(18);
        List<HoleArchitecturePlan> plans = new ArrayList<>(18);
        double previousDrive = -1.0;
        double previousApproach = -1.0;
        for (int i = 0; i < 18; i++) {
            HoleBrief brief = coursePlan.briefs().get(i);
            long holeSeed = Seeds.deriveSeed(seed, brief.number());
            Rng dimensions = new SplitMix64Rng(Seeds.deriveSeed(holeSeed, DIMENSION_SALT));
            Intent intent = intent(holeSeed, brief, profile);
            double length = length(brief, dimensions);
            double fairwayHalf = 16.0 + dimensions.nextDouble() * 7.0;
            double elevation = (dimensions.nextDouble() * 2.0 - 1.0) * CourseGenConstants.ELEVATION_RANGE;
            List<HoleArchitecturePlan> finalists = V5HolePlanner.v10Finalists(brief, profile, length, fairwayHalf, holeSeed);
            Candidate best = null;
            RuntimeException lastFailure = null;
            for (int ordinal = 0; ordinal < finalists.size(); ordinal++) {
                try {
                    HoleArchitecturePlan plan = refine(finalists.get(ordinal), intent, family, venueKey, holeSeed);
                    double greenHalf = greenHalfWidth(plan);
                    double greenDepth = greenDepth(plan);
                    HoleSpatialPlan legacyGuidance = V3HolePlanner.plan(brief, length, fairwayHalf,
                            greenHalf, greenDepth, holeSeed);
                    HazardPlan hazards = V4HazardPlanner.plan(brief, design, family, legacyGuidance, holeSeed);
                    ArchitectureStrategyPlan strategy = strategy(brief, plan, intent, holeSeed);
                    EnvironmentHoleCharacter character = family == EnvironmentClassification.HEATHLAND
                            ? heathlandCharacter(holeSeed) : characters.get(i);
                    CourseGeometry geometry = V5GeometryGenerator.generate(plan, brief, design, profile, family,
                            character, holeSeed, hazards, true, strategy);
                    if (family == EnvironmentClassification.LINKS && character.coastalExposure()) {
                        geometry = V5CoastalLinks.addOcean(geometry, plan, seed, brief.number());
                    }
                    ArchitectureStrategyPlan playableStrategy = playableStrategy(strategy, geometry);
                    // Report the longest contiguous played fairway interval across the primary station.
                    // A route centre may lie in a permanent bunker even though its landing corridor is fairway.
                    double reportedFairwayHalf = measuredPrimaryFairwaySpan(geometry, plan,
                            playableStrategy.landingZones().getFirst().routeDistance()) / 2.0;
                    if (reportedFairwayHalf <= 0.0) {
                        throw new IllegalStateException("V10 primary station has no compiled fairway corridor");
                    }
                    boolean bunker = has(geometry, Surface.BUNKER);
                    boolean water = has(geometry, Surface.WATER);
                    boolean trees = has(geometry, Surface.TREES);
                    GeneratedHole hole = new GeneratedHole(brief.number(), brief.par(), length,
                            reportedFairwayHalf, greenHalf, greenDepth, bunker, water, trees, elevation,
                            holeSeed, geometry, legacyGuidance, hazards, plan, playableStrategy);
                    // The unchanged V5 pin policy must remain legal on the actual V10 green for four rounds.
                    for (int round = 1; round <= 4; round++) {
                        hole.pinPlacementFor(round, CourseSetup.standard(), PinPlacementVersion.V5_EFFECTIVE_GREEN);
                    }
                    double score = sportingScore(brief, intent, geometry, plan, playableStrategy)
                            + publishedChoiceScore(hole, intent)
                            - similarity(plan, previousDrive, previousApproach);
                    if (best == null || score > best.score()) best = new Candidate(hole, plan, score);
                } catch (IllegalArgumentException | IllegalStateException failure) {
                    lastFailure = failure;
                }
            }
            if (best == null) {
                throw new IllegalStateException("No valid V10 candidate for hole " + brief.number()
                        + " par " + brief.par() + " seed " + seed + " family " + family, lastFailure);
            }
            holes.add(best.hole());
            plans.add(best.plan());
            previousDrive = averageSpan(best.plan());
            previousApproach = StrictMath.abs(TerrainRegion.signedArea(best.plan().greenFootprint()));
        }
        return new Course(CourseGenerator.identityFor(coordinate, family), holes,
                CourseGenConstants.V10_STRATEGIC_ARCHITECTURE_GENERATOR_VERSION, design, coursePlan,
                new CourseArchitecturePlan(profile, plans));
    }

    private static CourseArchitectureProfile venueProfile(long seed, EnvironmentClassification family, String venueKey) {
        CourseArchitectureProfile base = V5HolePlanner.profileFor(seed);
        double routing = base.routingMovement();
        double asymmetry = base.lateralAsymmetry();
        double rhythm = base.widthRhythm();
        double openness = base.approachOpenness();
        double defence = base.greenDefence();
        if (family == EnvironmentClassification.HEATHLAND) {
            routing = blend(routing, .42, .35);
            rhythm = blend(rhythm, .72, .40);
            openness = blend(openness, .67, .35);
            defence = blend(defence, .72, .40);
        } else if (family == EnvironmentClassification.LINKS) {
            asymmetry = blend(asymmetry, .68, .30);
            openness = blend(openness, .72, .30);
        } else if (family == EnvironmentClassification.DESERT) {
            rhythm = blend(rhythm, .62, .25);
            openness = blend(openness, .58, .25);
        } else {
            routing = blend(routing, .65, .25);
        }
        if (venueKey != null && venueKey.startsWith("pro-grandmaster-")) {
            routing = blend(routing, .78, .55);
            asymmetry = blend(asymmetry, .72, .48);
            rhythm = blend(rhythm, .75, .48);
        } else if (venueKey != null && venueKey.startsWith("pro-seaside-open-")) {
            asymmetry = blend(asymmetry, .76, .52);
            rhythm = blend(rhythm, .70, .44);
            openness = blend(openness, .75, .48);
        }
        return new CourseArchitectureProfile(routing, asymmetry, rhythm, openness, defence);
    }

    private static double blend(double value, double tendency, double weight) {
        return value * (1.0 - weight) + tendency * weight;
    }

    private static Intent intent(long holeSeed, HoleBrief brief, CourseArchitectureProfile profile) {
        Rng rng = new SplitMix64Rng(Seeds.deriveSeed(holeSeed, INTENT_SALT));
        double drive = rng.nextDouble();
        double position = Math.clamp(.65 * rng.nextDouble() + .35 * profile.routingMovement()
                + (brief.archetype() == StrategicArchetype.POSITIONAL ? .18 : 0.0), 0.0, 1.0);
        double approach = rng.nextDouble();
        double recovery = rng.nextDouble();
        double scoring = Math.clamp(.65 * rng.nextDouble()
                + (brief.lengthBand() == LengthBand.SHORT ? .28 : 0.0), 0.0, 1.0);
        return new Intent(drive, position, approach, recovery, scoring);
    }

    private static double length(HoleBrief brief, Rng rng) {
        double min = switch (brief.par()) {
            case 3 -> CourseGenConstants.PAR3_MIN;
            case 4 -> CourseGenConstants.PAR4_MIN;
            default -> CourseGenConstants.PAR5_MIN;
        };
        double max = switch (brief.par()) {
            case 3 -> CourseGenConstants.PAR3_MAX;
            case 4 -> CourseGenConstants.PAR4_MAX;
            default -> CourseGenConstants.PAR5_MAX;
        };
        double fraction = switch (brief.lengthBand()) {
            case SHORT -> rng.nextDouble() * .32;
            case STANDARD -> .28 + rng.nextDouble() * .37;
            case LONG -> .58 + rng.nextDouble() * .38;
        };
        return min + (max - min) * fraction;
    }

    private static HoleArchitecturePlan refine(HoleArchitecturePlan source, Intent intent,
                                               EnvironmentClassification family, String venueKey, long holeSeed) {
        Rng rng = new SplitMix64Rng(Seeds.deriveSeed(holeSeed,
                DIMENSION_SALT + Double.doubleToLongBits(source.structuralSignature())));
        double generosity = .88 + intent.scoring() * .32;
        if (family == EnvironmentClassification.LINKS) generosity += .14;
        if (family == EnvironmentClassification.HEATHLAND) generosity += .06;
        if (venueKey != null && (venueKey.startsWith("pro-grandmaster-")
                || venueKey.startsWith("pro-seaside-open-"))) generosity += .08;
        double focus = source.route().length() * (.62 + intent.drive() * .12);
        List<FairwayWidthStation> widths = new ArrayList<>();
        for (FairwayWidthStation station : source.widthStations()) {
            double proximity = StrictMath.exp(-StrictMath.pow((station.routeDistance() - focus) / 75.0, 2.0));
            double local = generosity - proximity * (.08 + intent.drive() * .28);
            widths.add(new FairwayWidthStation(station.routeDistance(),
                    Math.clamp(station.leftHalfWidth() * local, 9.0, 40.0),
                    Math.clamp(station.rightHalfWidth() * local, 9.0, 40.0)));
        }
        double targetArea = 430.0 + 780.0 * StrictMath.pow(rng.nextDouble(), 1.45);
        if (rng.nextDouble() < .08) targetArea = 1350.0 + rng.nextDouble() * 450.0;
        if (intent.approach() > .70) targetArea *= .85;
        if (intent.scoring() > .75) targetArea *= 1.10;
        double factor = StrictMath.sqrt(targetArea / StrictMath.abs(TerrainRegion.signedArea(source.greenFootprint())));
        double aspect = .82 + rng.nextDouble() * .36;
        Position2d direction = source.approachDirection();
        Position2d right = new Position2d(direction.y(), -direction.x());
        Position2d center = source.route().greenCenter();
        List<Position2d> green = new ArrayList<>();
        for (Position2d point : source.greenFootprint()) {
            double dx = point.x() - center.x();
            double dy = point.y() - center.y();
            double along = dx * direction.x() + dy * direction.y();
            double across = dx * right.x() + dy * right.y();
            green.add(center.plus(direction.x() * along * factor * aspect + right.x() * across * factor / aspect,
                    direction.y() * along * factor * aspect + right.y() * across * factor / aspect));
        }
        return new HoleArchitecturePlan(source.routingForm(), source.route(), widths, green, direction,
                source.structuralSignature());
    }

    private static ArchitectureStrategyPlan strategy(HoleBrief brief, HoleArchitecturePlan plan,
                                                      Intent intent, long holeSeed) {
        Rng rng = new SplitMix64Rng(Seeds.deriveSeed(holeSeed, STRATEGY_SALT));
        double routeLength = plan.route().length();
        double primary = brief.par() == 3 ? routeLength * .72
                : brief.par() == 4 ? 235.0 + rng.nextDouble() * 37.0 : 255.0 + rng.nextDouble() * 50.0;
        primary = Math.min(primary, routeLength - 82.0);
        primary = Math.max(50.0, primary);
        double side = intent.position() > .48 ? (rng.nextDouble() < .5 ? -1.0 : 1.0) : 0.0;
        List<ArchitectureLandingZone> zones = new ArrayList<>();
        zones.add(new ArchitectureLandingZone(LandingZoneRole.PRIMARY, primary, side * 11.0, 42.0,
                14.0, side < 0.0 ? PreferredApproachSide.LEFT
                        : side > 0.0 ? PreferredApproachSide.RIGHT : PreferredApproachSide.NEUTRAL));
        if (brief.par() >= 4 && intent.drive() > .22) {
            zones.add(new ArchitectureLandingZone(LandingZoneRole.SAFE, Math.max(80.0, primary - 42.0),
                    -side * 9.0, 48.0, 18.0, PreferredApproachSide.NEUTRAL));
        }
        if (brief.par() >= 4 && intent.drive() > .27 && routeLength - primary > 85.0) {
            double advanced = Math.min(routeLength - 45.0, primary + 25.0 + rng.nextDouble() * 35.0);
            advanced = Math.min(advanced, 320.0 + rng.nextDouble() * 12.0);
            zones.add(new ArchitectureLandingZone(LandingZoneRole.AGGRESSIVE, advanced,
                    side * 12.0, 36.0, 10.0,
                    side < 0.0 ? PreferredApproachSide.LEFT
                            : side > 0.0 ? PreferredApproachSide.RIGHT : PreferredApproachSide.NEUTRAL));
        }
        return new ArchitectureStrategyPlan(plan.route(), zones);
    }

    private static ArchitectureStrategyPlan playableStrategy(ArchitectureStrategyPlan plan, CourseGeometry geometry) {
        List<ArchitectureLandingZone> playable = new ArrayList<>();
        for (ArchitectureLandingZone zone : plan.landingZones()) {
            ArchitectureLandingZone adjusted = ordinaryZone(plan.route(), geometry, zone);
            if (adjusted == null && zone.role() == LandingZoneRole.PRIMARY) {
                throw new IllegalStateException("V10 primary landing centre is not ordinary terrain");
            }
            if (adjusted != null && zone.role() != LandingZoneRole.PRIMARY) {
                double primary = playable.getFirst().routeDistance();
                if (zone.role() == LandingZoneRole.SAFE && adjusted.routeDistance() >= primary - 12.0
                        || zone.role() == LandingZoneRole.AGGRESSIVE && adjusted.routeDistance() <= primary + 12.0) {
                    adjusted = null;
                }
            }
            if (adjusted != null) playable.add(adjusted);
        }
        return new ArchitectureStrategyPlan(plan.route(), playable);
    }

    /** A bounded local correction keeps semantic targets on the emitted playing surface. */
    private static ArchitectureLandingZone ordinaryZone(ArchitectureRoute route, CourseGeometry geometry,
                                                         ArchitectureLandingZone zone) {
        for (double delta : new double[] {0.0, -8.0, 8.0, -16.0, 16.0, -24.0, 24.0}) {
            double distance = zone.routeDistance() + delta;
            if (distance <= 30.0 || distance >= route.length() - 34.0) continue;
            for (double shift : new double[] {0.0, -5.0, 5.0, -10.0, 10.0, -15.0, 15.0}) {
                ArchitectureLandingZone candidate = new ArchitectureLandingZone(zone.role(), distance,
                        zone.centreOffset() + shift, zone.depth(), zone.halfWidth(), zone.preferredApproachSide());
                Surface surface = geometry.surfaceAt(candidate.center(route));
                if (surface == Surface.FAIRWAY || surface == Surface.FIRST_CUT
                        || surface == Surface.PRIMARY_ROUGH) return candidate;
            }
        }
        return null;
    }

    private static EnvironmentHoleCharacter heathlandCharacter(long holeSeed) {
        Rng rng = new SplitMix64Rng(Seeds.deriveSeed(holeSeed, 0x5631304845415448L));
        return new EnvironmentHoleCharacter(rng.nextDouble() < .72 ? TreeEnclosure.OPEN : TreeEnclosure.SCATTERED,
                false, false);
    }

    private static double sportingScore(HoleBrief brief, Intent intent, CourseGeometry geometry,
                                        HoleArchitecturePlan plan, ArchitectureStrategyPlan strategy) {
        double score = 0.0;
        double area = StrictMath.abs(TerrainRegion.signedArea(plan.greenFootprint()));
        score -= StrictMath.abs(area - (650.0 + intent.scoring() * 260.0)) / 250.0;
        score += intent.position() * PreviewCourseMetrics.meaningfulTurns(plan.route(), brief.par()) * 1.8;
        double primaryDistance = strategy.landingZones().getFirst().routeDistance();
        score += Math.min(3.0, fairwaySpan(geometry, plan, primaryDistance) / 15.0);
        score += greenRelationshipScore(geometry, plan, intent);
        for (ArchitectureLandingZone zone : strategy.landingZones()) {
            Position2d point = zone.center(plan.route());
            Surface surface = geometry.surfaceAt(point);
            if (surface != Surface.FAIRWAY && surface != Surface.FIRST_CUT) score -= 15.0;
            if (zone.role() == LandingZoneRole.AGGRESSIVE) {
                score += nearTrouble(geometry, point) * 2.0;
            }
        }
        return score;
    }

    /** Samples actual missed-green surfaces: protection, an open approach and recovery must be terrain facts. */
    private static double greenRelationshipScore(CourseGeometry geometry, HoleArchitecturePlan plan, Intent intent) {
        Position2d center = plan.route().greenCenter();
        Position2d forward = plan.approachDirection();
        Position2d right = new Position2d(forward.y(), -forward.x());
        double lateral = greenHalfWidth(plan) + 8.0;
        double front = greenDepth(plan) / 2.0 + 13.0;
        double leftExposure = 0.0;
        double rightExposure = 0.0;
        double recovery = 0.0;
        for (double along : new double[] {-12.0, 0.0, 12.0}) {
            for (double side : new double[] {-1.0, 1.0}) {
                Position2d miss = center.plus(forward.x() * along + right.x() * side * lateral,
                        forward.y() * along + right.y() * side * lateral);
                Surface surface = geometry.surfaceAt(miss);
                double exposure = surface == Surface.WATER || surface == Surface.OUT_OF_BOUNDS ? 3.0
                        : surface == Surface.BUNKER || surface == Surface.DEEP_ROUGH ? 1.5
                        : surface == Surface.PRIMARY_ROUGH ? .5 : 0.0;
                if (side < 0.0) leftExposure += exposure;
                else rightExposure += exposure;
                if (surface == Surface.FIRST_CUT || surface == Surface.FRINGE) recovery += 1.0;
            }
        }
        Position2d entrance = center.plus(-forward.x() * front, -forward.y() * front);
        Surface entry = geometry.surfaceAt(entrance);
        double playableEntry = entry == Surface.FAIRWAY || entry == Surface.FIRST_CUT
                || entry == Surface.FRINGE ? 1.0 : 0.0;
        return intent.position() * Math.min(3.0, StrictMath.abs(leftExposure - rightExposure))
                + intent.recovery() * recovery * .35 + intent.scoring() * playableEntry;
    }

    /** Real shared-planner publication is checked only for the three compiled finalists. */
    private static double publishedChoiceScore(GeneratedHole hole, Intent intent) {
        if (hole.par() < 4 || intent.drive() <= .22) return 0.0;
        var model = hole.forRound(1, CourseSetup.standard(), PinPlacementVersion.V5_EFFECTIVE_GREEN);
        BallState tee = new BallState(model.geometry().tee(), Surface.TEE_BOX);
        double score = 0.0;
        for (int rating : new int[] {75, 90}) {
            var options = StrategicTargetPlanner.options(model, tee, model.startDistance(), Surface.TEE_BOX,
                    Attributes.uniform(rating), Environment.calm());
            if (options.size() > 1) score += 1.5;
            if (options.stream().anyMatch(option -> option.role() == LandingZoneRole.AGGRESSIVE)) score += 2.0;
        }
        return score;
    }

    private static double similarity(HoleArchitecturePlan plan, double previousSpan, double previousArea) {
        if (previousSpan < 0.0) return 0.0;
        double span = averageSpan(plan);
        double area = StrictMath.abs(TerrainRegion.signedArea(plan.greenFootprint()));
        return (StrictMath.abs(span - previousSpan) < 6.0 ? 1.5 : 0.0)
                + (StrictMath.abs(area - previousArea) < 130.0 ? 1.0 : 0.0);
    }

    private static double nearTrouble(CourseGeometry geometry, Position2d center) {
        double score = 0.0;
        for (int i = 0; i < 8; i++) {
            double angle = 2.0 * StrictMath.PI * i / 8.0;
            Surface surface = geometry.surfaceAt(center.plus(18.0 * StrictMath.cos(angle),
                    18.0 * StrictMath.sin(angle)));
            if (surface == Surface.BUNKER || surface == Surface.WATER) score += 1.0;
            else if (surface == Surface.PRIMARY_ROUGH || surface == Surface.DEEP_ROUGH) score += .3;
        }
        return score;
    }

    private static double averageSpan(HoleArchitecturePlan plan) {
        return plan.widthStations().stream().mapToDouble(s -> s.leftHalfWidth() + s.rightHalfWidth())
                .average().orElse(40.0);
    }

    private static double fairwaySpan(CourseGeometry geometry, HoleArchitecturePlan plan, double distance) {
        Position2d center = plan.route().pointAt(distance);
        Position2d before = plan.route().pointAt(Math.max(0.0, distance - 1.0));
        Position2d after = plan.route().pointAt(Math.min(plan.route().length(), distance + 1.0));
        double dx = after.x() - before.x();
        double dy = after.y() - before.y();
        double magnitude = StrictMath.hypot(dx, dy);
        double rightX = dy / magnitude;
        double rightY = -dx / magnitude;
        double left = 0.0;
        double right = 0.0;
        for (double offset = .5; offset <= 70.0; offset += .5) {
            if (geometry.surfaceAt(center.plus(-rightX * offset, -rightY * offset)) != Surface.FAIRWAY) break;
            left = offset;
        }
        for (double offset = .5; offset <= 70.0; offset += .5) {
            if (geometry.surfaceAt(center.plus(rightX * offset, rightY * offset)) != Surface.FAIRWAY) break;
            right = offset;
        }
        return left + right;
    }

    /** Half-width metadata uses the longest contiguous FAIRWAY interval on a route-normal primary cross-section. */
    private static double measuredPrimaryFairwaySpan(CourseGeometry geometry, HoleArchitecturePlan plan,
                                                      double distance) {
        Position2d center = plan.route().pointAt(distance);
        Position2d before = plan.route().pointAt(Math.max(0.0, distance - 1.0));
        Position2d after = plan.route().pointAt(Math.min(plan.route().length(), distance + 1.0));
        double dx = after.x() - before.x();
        double dy = after.y() - before.y();
        double magnitude = StrictMath.hypot(dx, dy);
        double rightX = dy / magnitude;
        double rightY = -dx / magnitude;
        double longest = 0.0;
        double current = 0.0;
        for (double offset = -70.0; offset <= 70.0; offset += .5) {
            Surface surface = geometry.surfaceAt(center.plus(rightX * offset, rightY * offset));
            current = surface == Surface.FAIRWAY ? current + .5 : 0.0;
            longest = Math.max(longest, current);
        }
        return longest;
    }

    /** Half of the compiled vertex span perpendicular to the final approach direction, not an inscribed radius. */
    private static double greenHalfWidth(HoleArchitecturePlan plan) {
        Position2d center = plan.route().greenCenter();
        Position2d direction = plan.approachDirection();
        double min = Double.POSITIVE_INFINITY;
        double max = Double.NEGATIVE_INFINITY;
        for (Position2d point : plan.greenFootprint()) {
            double coordinate = (point.x() - center.x()) * direction.y()
                    - (point.y() - center.y()) * direction.x();
            min = Math.min(min, coordinate);
            max = Math.max(max, coordinate);
        }
        return (max - min) / 2.0;
    }

    /** Full compiled vertex span parallel to the final approach direction. */
    private static double greenDepth(HoleArchitecturePlan plan) {
        Position2d center = plan.route().greenCenter();
        Position2d direction = plan.approachDirection();
        double min = Double.POSITIVE_INFINITY;
        double max = Double.NEGATIVE_INFINITY;
        for (Position2d point : plan.greenFootprint()) {
            double coordinate = (point.x() - center.x()) * direction.x()
                    + (point.y() - center.y()) * direction.y();
            min = Math.min(min, coordinate);
            max = Math.max(max, coordinate);
        }
        return max - min;
    }

    private static boolean has(CourseGeometry geometry, Surface surface) {
        return geometry.regions().stream().anyMatch(region -> region.surface() == surface);
    }

    private record Intent(double drive, double position, double approach, double recovery, double scoring) { }
    private record Candidate(GeneratedHole hole, HoleArchitecturePlan plan, double score) { }
}
