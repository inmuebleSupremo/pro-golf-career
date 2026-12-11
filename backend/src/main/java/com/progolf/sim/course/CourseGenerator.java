package com.progolf.sim.course;

import com.progolf.sim.core.Rng;
import com.progolf.sim.core.SeedCoordinate;
import com.progolf.sim.core.Seeds;
import com.progolf.sim.core.SplitMix64Rng;
import java.util.ArrayList;
import java.util.List;

/** Pure, explicit-version registry for deterministic course generation. */
public final class CourseGenerator {
    private CourseGenerator() {
    }

    /** Resolves the seed-derived name without constructing eighteen holes. */
    public static CourseIdentity identityFor(SeedCoordinate coordinate, EnvironmentClassification classification) {
        return CourseNames.generate(Seeds.forCoordinate(coordinate), classification);
    }

    /** Compatibility entry point retained for existing fixtures; new worlds pass an explicit version. */
    public static Course generate(SeedCoordinate coordinate, EnvironmentClassification classification) {
        return generate(coordinate, classification, CourseGenConstants.V1_GENERATOR_VERSION);
    }

    /** Generates a course through one retained, explicitly selected implementation. */
    public static Course generate(SeedCoordinate coordinate, EnvironmentClassification classification, int version) {
        return generate(coordinate, classification, version, null);
    }

    /** A stable catalogue venue key may influence only the permanent V10 architecture. */
    public static Course generate(SeedCoordinate coordinate, EnvironmentClassification classification, int version,
                                  String venueKey) {
        if (version == CourseGenConstants.V10_STRATEGIC_ARCHITECTURE_GENERATOR_VERSION) {
            return V10CourseGenerator.generate(coordinate, classification, venueKey);
        }
        if (classification == EnvironmentClassification.HEATHLAND) {
            // Reuse the established Woodland architecture, retaining every old generator's exact output.
            // Only the new course identity is different; no second generator or geometry migration is needed.
            Course architecture = generate(coordinate, EnvironmentClassification.WOODLAND, version);
            return new Course(CourseNames.generate(Seeds.forCoordinate(coordinate), classification),
                    architecture.holes(), architecture.generatorVersion(), architecture.designProfile(),
                    architecture.coursePlan(), architecture.architecturePlan());
        }
        return switch (version) {
            case CourseGenConstants.V1_GENERATOR_VERSION -> generateV1(coordinate, classification);
            case CourseGenConstants.V2_GENERATOR_VERSION -> generateV2(coordinate, classification);
            case CourseGenConstants.V3_GENERATOR_VERSION -> generateV3(coordinate, classification);
            case CourseGenConstants.V4_GENERATOR_VERSION -> generateV4(coordinate, classification);
            case CourseGenConstants.V5_GENERATOR_VERSION -> generateV5(coordinate, classification);
            case CourseGenConstants.V5_REFINED_GENERATOR_VERSION -> generateRefinedV5(coordinate, classification);
            case CourseGenConstants.V8_PRINCIPLED_ARCHITECTURE_GENERATOR_VERSION -> generatePrincipledArchitecture(coordinate, classification);
            case CourseGenConstants.V9_COASTAL_LINKS_GENERATOR_VERSION -> generateCoastalLinksArchitecture(coordinate, classification);
            default -> throw new IllegalArgumentException("Unsupported course generator version: " + version);
        };
    }

    public static boolean supports(int version) {
        return version == CourseGenConstants.V1_GENERATOR_VERSION || version == CourseGenConstants.V2_GENERATOR_VERSION
                || version == CourseGenConstants.V3_GENERATOR_VERSION || version == CourseGenConstants.V4_GENERATOR_VERSION
                || version == CourseGenConstants.V5_GENERATOR_VERSION
                || version == CourseGenConstants.V5_REFINED_GENERATOR_VERSION
                || version == CourseGenConstants.V8_PRINCIPLED_ARCHITECTURE_GENERATOR_VERSION
                || version == CourseGenConstants.V9_COASTAL_LINKS_GENERATOR_VERSION
                || version == CourseGenConstants.V10_STRATEGIC_ARCHITECTURE_GENERATOR_VERSION;
    }

    /** Historical V1 implementation retained unchanged in behavior. */
    private static Course generateV1(SeedCoordinate coordinate, EnvironmentClassification classification) {
        long courseSeed = Seeds.forCoordinate(coordinate);
        Rng rng = new SplitMix64Rng(courseSeed);
        CourseIdentity identity = CourseNames.generate(courseSeed, classification);
        List<Integer> pars = parTemplate();
        shuffle(pars, rng);
        List<GeneratedHole> holes = new ArrayList<>(18);
        for (int number = 1; number <= 18; number++) {
            int par = pars.get(number - 1);
            long holeSeed = Seeds.deriveSeed(courseSeed, number);
            holes.add(generateV1Hole(number, par, holeSeed, classification));
        }
        return new Course(identity, holes, CourseGenConstants.V1_GENERATOR_VERSION);
    }

    private static GeneratedHole generateV1Hole(int number, int par, long holeSeed,
                                                EnvironmentClassification classification) {
        Rng rng = new SplitMix64Rng(holeSeed);
        double length = switch (par) {
            case 3 -> range(rng, CourseGenConstants.PAR3_MIN, CourseGenConstants.PAR3_MAX);
            case 4 -> range(rng, CourseGenConstants.PAR4_MIN, CourseGenConstants.PAR4_MAX);
            default -> range(rng, CourseGenConstants.PAR5_MIN, CourseGenConstants.PAR5_MAX);
        };
        double fairwayHalf = range(rng, CourseGenConstants.FAIRWAY_HALF_MIN, CourseGenConstants.FAIRWAY_HALF_MAX);
        double greenHalf = range(rng, CourseGenConstants.GREEN_HALF_MIN, CourseGenConstants.GREEN_HALF_MAX);
        double greenDepth = range(rng, CourseGenConstants.GREEN_DEPTH_MIN, CourseGenConstants.GREEN_DEPTH_MAX);
        boolean bunker = rng.nextDouble() < CourseGenConstants.GREENSIDE_BUNKER_PROB;
        boolean water = rng.nextDouble() < classification.waterBias();
        boolean trees = rng.nextDouble() < classification.treeBias();
        double elevation = (rng.nextDouble() * 2.0 - 1.0) * CourseGenConstants.ELEVATION_RANGE;
        return new GeneratedHole(number, par, length, fairwayHalf, greenHalf, greenDepth,
                bunker, water, trees, elevation, holeSeed);
    }

    private static Course generateV2(SeedCoordinate coordinate, EnvironmentClassification classification) {
        long courseSeed = Seeds.forCoordinate(coordinate);
        CoursePlan plan = CoursePlanGenerator.generate(courseSeed);
        return generateV2(coordinate, classification, plan);
    }

    /** Package-private calibration seam for exercising every legal design profile without API exposure. */
    static Course generateV2(SeedCoordinate coordinate, EnvironmentClassification classification,
                             CourseDesignProfile profile) {
        return generateV2(coordinate, classification, CoursePlanGenerator.generate(Seeds.forCoordinate(coordinate), profile));
    }

    private static Course generateV2(SeedCoordinate coordinate, EnvironmentClassification classification, CoursePlan plan) {
        long courseSeed = Seeds.forCoordinate(coordinate);
        CourseIdentity identity = CourseNames.generate(courseSeed, classification);
        List<GeneratedHole> holes = new ArrayList<>(18);
        for (HoleBrief brief : plan.briefs()) {
            holes.add(generateV2Hole(brief, Seeds.deriveSeed(courseSeed, brief.number()), classification, plan.profile()));
        }
        return new Course(identity, holes, CourseGenConstants.V2_GENERATOR_VERSION, plan.profile(), plan);
    }

    private static GeneratedHole generateV2Hole(HoleBrief brief, long holeSeed,
                                                EnvironmentClassification classification, CourseDesignProfile profile) {
        Rng rng = new SplitMix64Rng(holeSeed);
        double[] range = parRange(brief.par());
        double length = lengthForBand(rng, range[0], range[1], brief.lengthBand());
        double widthMultiplier = switch (profile.widthTendency()) {
            case GENEROUS -> 1.18;
            case BALANCED -> 1.0;
            case EXACTING -> 0.84;
        };
        widthMultiplier *= switch (brief.archetype()) {
            case POSITIONAL -> 0.92;
            case BALANCED -> 1.0;
            case RISK_REWARD -> 0.97;
        };
        double fairwayHalf = Math.clamp(range(rng, CourseGenConstants.FAIRWAY_HALF_MIN,
                CourseGenConstants.FAIRWAY_HALF_MAX) * widthMultiplier, 12.0, 28.0);
        double greenHalf = range(rng, CourseGenConstants.GREEN_HALF_MIN, CourseGenConstants.GREEN_HALF_MAX);
        double greenDepth = range(rng, CourseGenConstants.GREEN_DEPTH_MIN, CourseGenConstants.GREEN_DEPTH_MAX);
        double bunkerProbability = switch (brief.recoverySeverity()) {
            case FORGIVING -> 0.45;
            case BALANCED -> CourseGenConstants.GREENSIDE_BUNKER_PROB;
            case PENAL -> 0.85;
        };
        double waterProbability = recoveryProbability(classification.waterBias(), brief.recoverySeverity());
        double treeProbability = recoveryProbability(classification.treeBias(), brief.recoverySeverity());
        boolean bunker = rng.nextDouble() < bunkerProbability;
        boolean water = rng.nextDouble() < waterProbability;
        boolean trees = rng.nextDouble() < treeProbability;
        double elevation = (rng.nextDouble() * 2.0 - 1.0) * CourseGenConstants.ELEVATION_RANGE;
        return new GeneratedHole(brief.number(), brief.par(), length, fairwayHalf, greenHalf, greenDepth,
                bunker, water, trees, elevation, holeSeed);
    }

    private static Course generateV3(SeedCoordinate coordinate, EnvironmentClassification classification) {
        long courseSeed = Seeds.forCoordinate(coordinate);
        CoursePlan plan = CoursePlanGenerator.generate(courseSeed);
        return generateV3(coordinate, classification, plan);
    }

    /** Package-private calibration seam for the locked V3 profile corpus. */
    static Course generateV3(SeedCoordinate coordinate, EnvironmentClassification classification,
                             CourseDesignProfile profile) {
        return generateV3(coordinate, classification, CoursePlanGenerator.generate(Seeds.forCoordinate(coordinate), profile));
    }

    private static Course generateV3(SeedCoordinate coordinate, EnvironmentClassification classification, CoursePlan plan) {
        long courseSeed = Seeds.forCoordinate(coordinate);
        CourseIdentity identity = CourseNames.generate(courseSeed, classification);
        List<GeneratedHole> holes = new ArrayList<>(18);
        for (HoleBrief brief : plan.briefs()) {
            holes.add(generateV3Hole(brief, Seeds.deriveSeed(courseSeed, brief.number()), classification, plan.profile()));
        }
        return new Course(identity, holes, CourseGenConstants.V3_GENERATOR_VERSION, plan.profile(), plan);
    }

    private static Course generateV4(SeedCoordinate coordinate, EnvironmentClassification classification) {
        long courseSeed = Seeds.forCoordinate(coordinate);
        CoursePlan plan = CoursePlanGenerator.generate(courseSeed);
        return generateV4(coordinate, classification, plan);
    }

    /** Package-private calibration seam for exercising V4 role/profile combinations. */
    static Course generateV4(SeedCoordinate coordinate, EnvironmentClassification classification,
                             CourseDesignProfile profile) {
        return generateV4(coordinate, classification, CoursePlanGenerator.generate(Seeds.forCoordinate(coordinate), profile));
    }

    private static Course generateV4(SeedCoordinate coordinate, EnvironmentClassification classification, CoursePlan plan) {
        long courseSeed = Seeds.forCoordinate(coordinate);
        CourseIdentity identity = CourseNames.generate(courseSeed, classification);
        List<GeneratedHole> holes = new ArrayList<>(18);
        for (HoleBrief brief : plan.briefs()) {
            holes.add(generateV4Hole(brief, Seeds.deriveSeed(courseSeed, brief.number()), classification, plan.profile()));
        }
        return new Course(identity, holes, CourseGenConstants.V4_GENERATOR_VERSION, plan.profile(), plan);
    }

    private static GeneratedHole generateV4Hole(HoleBrief brief, long holeSeed,
                                                EnvironmentClassification classification, CourseDesignProfile profile) {
        Rng rng = new SplitMix64Rng(holeSeed);
        double[] range = parRange(brief.par());
        double length = lengthForBand(rng, range[0], range[1], brief.lengthBand());
        double widthMultiplier = switch (profile.widthTendency()) {
            case GENEROUS -> 1.18;
            case BALANCED -> 1.0;
            case EXACTING -> 0.84;
        };
        widthMultiplier *= switch (brief.archetype()) {
            case POSITIONAL -> 0.92;
            case BALANCED -> 1.0;
            case RISK_REWARD -> 0.97;
        };
        double fairwayHalf = Math.clamp(range(rng, CourseGenConstants.FAIRWAY_HALF_MIN,
                CourseGenConstants.FAIRWAY_HALF_MAX) * widthMultiplier, 12.0, 28.0);
        double greenHalf = range(rng, CourseGenConstants.GREEN_HALF_MIN, CourseGenConstants.GREEN_HALF_MAX);
        double greenDepth = range(rng, CourseGenConstants.GREEN_DEPTH_MIN, CourseGenConstants.GREEN_DEPTH_MAX);
        double elevation = (rng.nextDouble() * 2.0 - 1.0) * CourseGenConstants.ELEVATION_RANGE;
        HoleSpatialPlan spatialPlan = V3HolePlanner.plan(brief, length, fairwayHalf, greenHalf, greenDepth, holeSeed);
        HazardPlan hazardPlan = V4HazardPlanner.plan(brief, profile, classification, spatialPlan, holeSeed);
        CourseGeometry geometry = CanonicalGeometryGenerator.generateV4(fairwayHalf, holeSeed, spatialPlan, hazardPlan);
        boolean bunker = hazardPlan.features().stream().anyMatch(feature -> feature.surface() == com.progolf.sim.spatial.Surface.BUNKER);
        boolean water = hazardPlan.features().stream().anyMatch(feature -> feature.surface() == com.progolf.sim.spatial.Surface.WATER);
        boolean trees = hazardPlan.features().stream().anyMatch(feature -> feature.surface() == com.progolf.sim.spatial.Surface.TREES);
        return new GeneratedHole(brief.number(), brief.par(), length, fairwayHalf, greenHalf, greenDepth,
                bunker, water, trees, elevation, holeSeed, geometry, spatialPlan, hazardPlan);
    }

    private static Course generateV5(SeedCoordinate coordinate, EnvironmentClassification classification) {
        long courseSeed = Seeds.forCoordinate(coordinate);
        CoursePlan plan = CoursePlanGenerator.generate(courseSeed);
        CourseArchitectureProfile architectureProfile = V5HolePlanner.profileFor(courseSeed);
        return generateV5(coordinate, classification, plan, architectureProfile);
    }

    private static Course generateRefinedV5(SeedCoordinate coordinate, EnvironmentClassification classification) {
        long courseSeed = Seeds.forCoordinate(coordinate);
        CoursePlan plan = CoursePlanGenerator.generate(courseSeed);
        CourseArchitectureProfile architectureProfile = V5HolePlanner.profileFor(courseSeed);
        return generateV5(coordinate, classification, plan, architectureProfile, true);
    }

    /** Retained Generator 8 implementation for the principles-driven architecture. */
    private static Course generatePrincipledArchitecture(SeedCoordinate coordinate,
                                                          EnvironmentClassification classification) {
        long courseSeed = Seeds.forCoordinate(coordinate);
        CoursePlan plan = CoursePlanGenerator.generate(courseSeed);
        return generateV5(coordinate, classification, plan, V5HolePlanner.profileFor(courseSeed), true, true,
                CourseGenConstants.V8_PRINCIPLED_ARCHITECTURE_GENERATOR_VERSION);
    }

    private static Course generateCoastalLinksArchitecture(SeedCoordinate coordinate,
                                                           EnvironmentClassification classification) {
        long courseSeed = Seeds.forCoordinate(coordinate);
        CoursePlan plan = CoursePlanGenerator.generate(courseSeed);
        return generateV5(coordinate, classification, plan, V5HolePlanner.profileFor(courseSeed), true, true,
                CourseGenConstants.V9_COASTAL_LINKS_GENERATOR_VERSION);
    }

    /** Package-private preview seam; it deliberately calls the exact retained Generator 8 implementation. */
    static Course generatePrincipledArchitecturePreview(SeedCoordinate coordinate,
                                                        EnvironmentClassification classification) {
        return generatePrincipledArchitecture(coordinate, classification);
    }

    /** Package-private calibration seam for explicit V5 design and architectural profile combinations. */
    static Course generateV5(SeedCoordinate coordinate, EnvironmentClassification classification,
                             CourseDesignProfile profile, CourseArchitectureProfile architectureProfile) {
        return generateV5(coordinate, classification, CoursePlanGenerator.generate(Seeds.forCoordinate(coordinate), profile),
                architectureProfile);
    }

    private static Course generateV5(SeedCoordinate coordinate, EnvironmentClassification classification, CoursePlan plan,
                                     CourseArchitectureProfile architectureProfile) {
        return generateV5(coordinate, classification, plan, architectureProfile, false);
    }

    private static Course generateV5(SeedCoordinate coordinate, EnvironmentClassification classification, CoursePlan plan,
                                     CourseArchitectureProfile architectureProfile, boolean refined) {
        return generateV5(coordinate, classification, plan, architectureProfile, refined, false);
    }

    private static Course generateV5(SeedCoordinate coordinate, EnvironmentClassification classification, CoursePlan plan,
                                     CourseArchitectureProfile architectureProfile, boolean refined,
                                     boolean principlesDriven) {
        return generateV5(coordinate, classification, plan, architectureProfile, refined, principlesDriven,
                refined ? CourseGenConstants.V5_REFINED_GENERATOR_VERSION : CourseGenConstants.V5_GENERATOR_VERSION);
    }

    private static Course generateV5(SeedCoordinate coordinate, EnvironmentClassification classification, CoursePlan plan,
                                      CourseArchitectureProfile architectureProfile, boolean refined,
                                      boolean principlesDriven, int generatorVersion) {
        long courseSeed = Seeds.forCoordinate(coordinate);
        List<Double> lengths = new ArrayList<>(18);
        List<Double> fairwayHalves = new ArrayList<>(18);
        List<Double> greenHalves = new ArrayList<>(18);
        List<Double> greenDepths = new ArrayList<>(18);
        List<Double> elevations = new ArrayList<>(18);
        for (HoleBrief brief : plan.briefs()) {
            Rng rng = new SplitMix64Rng(Seeds.deriveSeed(courseSeed, brief.number()));
            double[] range = parRange(brief.par());
            lengths.add(lengthForBand(rng, range[0], range[1], brief.lengthBand()));
            double multiplier = switch (plan.profile().widthTendency()) {
                case GENEROUS -> 1.18;
                case BALANCED -> 1.0;
                case EXACTING -> 0.84;
            };
            multiplier *= switch (brief.archetype()) {
                case POSITIONAL -> 0.92;
                case BALANCED -> 1.0;
                case RISK_REWARD -> 0.97;
            };
            fairwayHalves.add(Math.clamp(range(rng, CourseGenConstants.FAIRWAY_HALF_MIN,
                    CourseGenConstants.FAIRWAY_HALF_MAX) * multiplier, 12.0, 28.0));
            greenHalves.add(range(rng, CourseGenConstants.GREEN_HALF_MIN, CourseGenConstants.GREEN_HALF_MAX));
            greenDepths.add(range(rng, CourseGenConstants.GREEN_DEPTH_MIN, CourseGenConstants.GREEN_DEPTH_MAX));
            elevations.add((rng.nextDouble() * 2.0 - 1.0) * CourseGenConstants.ELEVATION_RANGE);
        }
        List<V5HolePlanner.SelectedCandidate> selected = V5HolePlanner.select(plan, architectureProfile, courseSeed,
                lengths, fairwayHalves, refined, principlesDriven,
                generatorVersion == CourseGenConstants.V9_COASTAL_LINKS_GENERATOR_VERSION
                        && classification == EnvironmentClassification.LINKS);
        List<EnvironmentHoleCharacter> environmentCharacters = V5EnvironmentPlanner.plan(plan, classification,
                architectureProfile, courseSeed, generatorVersion == CourseGenConstants.V9_COASTAL_LINKS_GENERATOR_VERSION);
        List<GeneratedHole> holes = new ArrayList<>(18);
        for (int i = 0; i < plan.briefs().size(); i++) {
            HoleBrief brief = plan.briefs().get(i);
            long holeSeed = Seeds.deriveSeed(courseSeed, brief.number());
            HoleSpatialPlan guidancePlan = V3HolePlanner.plan(brief, lengths.get(i), fairwayHalves.get(i),
                    greenHalves.get(i), greenDepths.get(i), holeSeed);
            ArchitectureStrategyPlan architectureStrategy = principlesDriven
                    ? V5StrategicPreviewPlanner.plan(brief, selected.get(i).plan(), holeSeed) : null;
            HazardPlan hazards = V4HazardPlanner.plan(brief, plan.profile(), classification, guidancePlan, holeSeed);
            CourseGeometry geometry = V5GeometryGenerator.generate(selected.get(i).plan(), brief, plan.profile(),
                    architectureProfile, classification, environmentCharacters.get(i), holeSeed, hazards, refined,
                    architectureStrategy);
            if (generatorVersion == CourseGenConstants.V9_COASTAL_LINKS_GENERATOR_VERSION
                    && classification == EnvironmentClassification.LINKS && environmentCharacters.get(i).coastalExposure()) {
                geometry = V5CoastalLinks.addOcean(geometry, selected.get(i).plan(), courseSeed, brief.number());
            }
            boolean bunker = geometry.regions().stream().anyMatch(region -> region.surface() == com.progolf.sim.spatial.Surface.BUNKER);
            boolean water = geometry.regions().stream().anyMatch(region -> region.surface() == com.progolf.sim.spatial.Surface.WATER);
            boolean trees = geometry.regions().stream().anyMatch(region -> region.surface() == com.progolf.sim.spatial.Surface.TREES);
            holes.add(new GeneratedHole(brief.number(), brief.par(), lengths.get(i), fairwayHalves.get(i), greenHalves.get(i),
                    greenDepths.get(i), bunker, water, trees, elevations.get(i), holeSeed, geometry, guidancePlan, hazards,
                    selected.get(i).plan(), architectureStrategy));
        }
        return new Course(CourseNames.generate(courseSeed, classification), holes,
                generatorVersion,
                plan.profile(), plan, new CourseArchitecturePlan(architectureProfile,
                selected.stream().map(V5HolePlanner.SelectedCandidate::plan).toList()));
    }

    private static GeneratedHole generateV3Hole(HoleBrief brief, long holeSeed,
                                                EnvironmentClassification classification, CourseDesignProfile profile) {
        Rng rng = new SplitMix64Rng(holeSeed);
        double[] range = parRange(brief.par());
        double length = lengthForBand(rng, range[0], range[1], brief.lengthBand());
        double widthMultiplier = switch (profile.widthTendency()) {
            case GENEROUS -> 1.18;
            case BALANCED -> 1.0;
            case EXACTING -> 0.84;
        };
        widthMultiplier *= switch (brief.archetype()) {
            case POSITIONAL -> 0.92;
            case BALANCED -> 1.0;
            case RISK_REWARD -> 0.97;
        };
        double fairwayHalf = Math.clamp(range(rng, CourseGenConstants.FAIRWAY_HALF_MIN,
                CourseGenConstants.FAIRWAY_HALF_MAX) * widthMultiplier, 12.0, 28.0);
        double greenHalf = range(rng, CourseGenConstants.GREEN_HALF_MIN, CourseGenConstants.GREEN_HALF_MAX);
        double greenDepth = range(rng, CourseGenConstants.GREEN_DEPTH_MIN, CourseGenConstants.GREEN_DEPTH_MAX);
        double bunkerProbability = switch (brief.recoverySeverity()) {
            case FORGIVING -> 0.45;
            case BALANCED -> CourseGenConstants.GREENSIDE_BUNKER_PROB;
            case PENAL -> 0.85;
        };
        boolean bunker = rng.nextDouble() < bunkerProbability;
        boolean water = rng.nextDouble() < recoveryProbability(classification.waterBias(), brief.recoverySeverity());
        boolean trees = rng.nextDouble() < recoveryProbability(classification.treeBias(), brief.recoverySeverity());
        double elevation = (rng.nextDouble() * 2.0 - 1.0) * CourseGenConstants.ELEVATION_RANGE;
        HoleSpatialPlan spatialPlan = V3HolePlanner.plan(brief, length, fairwayHalf, greenHalf, greenDepth, holeSeed);
        CourseGeometry geometry = CanonicalGeometryGenerator.generateV3(fairwayHalf, bunker, water, trees, holeSeed,
                spatialPlan);
        return new GeneratedHole(brief.number(), brief.par(), length, fairwayHalf, greenHalf, greenDepth,
                bunker, water, trees, elevation, holeSeed, geometry, spatialPlan);
    }

    private static double recoveryProbability(double biomeProbability, RecoverySeverity recovery) {
        return switch (recovery) {
            case FORGIVING -> biomeProbability * 0.65;
            case BALANCED -> biomeProbability;
            case PENAL -> Math.min(0.85, biomeProbability + 0.16);
        };
    }

    private static double[] parRange(int par) {
        return switch (par) {
            case 3 -> new double[] {CourseGenConstants.PAR3_MIN, CourseGenConstants.PAR3_MAX};
            case 4 -> new double[] {CourseGenConstants.PAR4_MIN, CourseGenConstants.PAR4_MAX};
            case 5 -> new double[] {CourseGenConstants.PAR5_MIN, CourseGenConstants.PAR5_MAX};
            default -> throw new IllegalArgumentException("Par must be 3..5");
        };
    }

    private static double lengthForBand(Rng rng, double min, double max, LengthBand band) {
        double span = max - min;
        return switch (band) {
            case SHORT -> range(rng, min, min + span * 0.32);
            case STANDARD -> range(rng, min + span * 0.28, min + span * 0.65);
            case LONG -> range(rng, min + span * 0.58, min + span * 0.96);
        };
    }

    private static List<Integer> parTemplate() {
        List<Integer> pars = new ArrayList<>(18);
        for (int i = 0; i < CourseGenConstants.PAR3_COUNT; i++) pars.add(3);
        for (int i = 0; i < CourseGenConstants.PAR4_COUNT; i++) pars.add(4);
        for (int i = 0; i < CourseGenConstants.PAR5_COUNT; i++) pars.add(5);
        return pars;
    }

    private static void shuffle(List<Integer> list, Rng rng) {
        for (int i = list.size() - 1; i > 0; i--) {
            int j = (int) Math.floorMod(rng.nextLong(), i + 1);
            Integer tmp = list.get(i);
            list.set(i, list.get(j));
            list.set(j, tmp);
        }
    }

    private static double range(Rng rng, double min, double max) {
        return min + rng.nextDouble() * (max - min);
    }
}
