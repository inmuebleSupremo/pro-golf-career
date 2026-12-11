package com.progolf.sim.course;

import static org.assertj.core.api.Assertions.assertThat;

import com.progolf.sim.core.Attributes;
import com.progolf.sim.core.SeedCoordinate;
import com.progolf.sim.population.PopulationGenerator;
import com.progolf.sim.shot.BallState;
import com.progolf.sim.shot.BallStrikeIntent;
import com.progolf.sim.shot.AimPoint;
import com.progolf.sim.shot.ClubId;
import com.progolf.sim.shot.Environment;
import com.progolf.sim.shot.GolferState;
import com.progolf.sim.shot.ShotContext;
import com.progolf.sim.shot.ShotDecision;
import com.progolf.sim.shot.ShotFamily;
import com.progolf.sim.shot.ShotGuidance;
import com.progolf.sim.shot.ShotResolver;
import com.progolf.sim.shot.StrategicTargetPlanner;
import com.progolf.sim.shot.Strategy;
import com.progolf.sim.spatial.Surface;
import com.progolf.sim.world.World;
import com.progolf.sim.world.WorldConfig;
import java.util.List;
import java.util.Arrays;
import java.util.Comparator;
import org.junit.jupiter.api.Test;

class V10ArchitectureTest {
    @Test
    void namedVenuePreferenceNeverChangesRetainedGeneratorOutput() {
        SeedCoordinate coordinate = new SeedCoordinate(103L, 0, 0, 0, 0, 0, 0);
        for (int version : List.of(1, 2, 3, 4, 5, 7, 8, 9)) {
            Course retained = CourseGenerator.generate(coordinate, EnvironmentClassification.PARKLAND, version);
            assertThat(CourseGenerator.generate(coordinate, EnvironmentClassification.PARKLAND, version,
                    "pro-grandmaster-0")).isEqualTo(retained);
        }
        assertThat(CourseGenerator.supports(6)).isFalse();
        assertThat(CourseGenerator.supports(10)).isTrue();
    }

    @Test
    void generatorTenCompilesPlayableDeterministicParklandArchitecture() {
        SeedCoordinate coordinate = new SeedCoordinate(103L, 0, 0, 0, 0, 0, 0);
        Course course = CourseGenerator.generate(coordinate, EnvironmentClassification.PARKLAND,
                CourseGenConstants.V10_STRATEGIC_ARCHITECTURE_GENERATOR_VERSION, "pro-grandmaster-0");
        assertThat(course.generatorVersion()).isEqualTo(10);
        assertThat(course.holes()).hasSize(18);
        assertThat(course).isEqualTo(CourseGenerator.generate(coordinate, EnvironmentClassification.PARKLAND,
                CourseGenConstants.V10_STRATEGIC_ARCHITECTURE_GENERATOR_VERSION, "pro-grandmaster-0"));
        int decisions = 0;
        for (GeneratedHole hole : course.holes()) {
            assertThat(hole.geometry().surfaceAt(hole.geometry().greenCenter())).isEqualTo(Surface.GREEN);
            Position2d direction = hole.architecturePlan().approachDirection();
            assertThat(hole.greenHalfWidth() * 2.0).isCloseTo(axisSpan(hole, direction.y(), -direction.x()),
                    org.assertj.core.data.Offset.offset(1e-9));
            assertThat(hole.greenDepth()).isCloseTo(axisSpan(hole, direction.x(), direction.y()),
                    org.assertj.core.data.Offset.offset(1e-9));
            double compiledGreenArea = hole.geometry().regions().stream()
                    .filter(region -> region.surface() == Surface.GREEN)
                    .mapToDouble(region -> Math.abs(TerrainRegion.signedArea(region.boundary()))).sum();
            assertThat(compiledGreenArea).isCloseTo(Math.abs(TerrainRegion.signedArea(
                    hole.architecturePlan().greenFootprint())), org.assertj.core.data.Offset.offset(1e-7));
            var neutralModel = hole.forRound(1, CourseSetup.standard(), PinPlacementVersion.V5_EFFECTIVE_GREEN);
            assertThat(neutralModel.geometry()).isSameAs(hole.geometry());
            assertThat(neutralModel.effectiveArchitectureView().routePoints())
                    .isEqualTo(hole.architecturePlan().route().points());
            for (ArchitectureLandingZone zone : hole.architectureStrategyPlan().landingZones()) {
                assertThat(neutralModel.effectiveArchitectureView().landingOptions()).anyMatch(option ->
                        option.role() == zone.role()
                                && option.center().equals(zone.center(hole.architectureStrategyPlan().route())));
            }
            for (int round = 1; round <= 4; round++) {
                PinPlacement pin = hole.pinPlacementFor(round, CourseSetup.standard(),
                        PinPlacementVersion.V5_EFFECTIVE_GREEN);
                assertThat(hole.geometry().surfaceAt(pin.cup())).isEqualTo(Surface.GREEN);
                assertThat(GreenPinGeometry.clearanceToGreenBoundary(hole.geometry(), pin.cup())).isGreaterThanOrEqualTo(2.0);
            }
            if (hole.par() < 4) continue;
            var model = hole.forRound(1, CourseSetup.standard(), PinPlacementVersion.V5_EFFECTIVE_GREEN);
            List<ShotGuidance.StrategicOption> options = StrategicTargetPlanner.options(model,
                    new BallState(model.geometry().tee(), Surface.TEE_BOX), model.startDistance(), Surface.TEE_BOX,
                    Attributes.uniform(90), Environment.calm());
            if (options.size() > 1) decisions++;
        }
        System.out.println("V10 Parkland decisions=" + decisions + " green areas=" + course.holes().stream()
                .mapToLong(h -> Math.round(Math.abs(TerrainRegion.signedArea(h.architecturePlan().greenFootprint())))).boxed().toList());
    }

    private static double axisSpan(GeneratedHole hole, double axisX, double axisY) {
        double minimum = hole.architecturePlan().greenFootprint().stream()
                .mapToDouble(point -> point.x() * axisX + point.y() * axisY).min().orElseThrow();
        double maximum = hole.architecturePlan().greenFootprint().stream()
                .mapToDouble(point -> point.x() * axisX + point.y() * axisY).max().orElseThrow();
        return maximum - minimum;
    }

    @Test
    void generatedProfessionalProfilesHaveUsableDifferentLandingChoices() {
        var distanceAttribute = com.progolf.sim.shot.ClubSpec.of(ClubId.DRIVER).distanceAttribute();
        var field = PopulationGenerator.generate(new SeedCoordinate(720L, 0, 0, 0, 0, 0, 0), 60).stream()
                .sorted(Comparator.comparingInt(g -> g.player().attributes().get(distanceAttribute))).toList();
        Course course = CourseGenerator.generate(new SeedCoordinate(271L, 0, 1, 0, 0, 0, 0),
                EnvironmentClassification.LINKS, 10, "pro-seaside-open-1");
        GeneratedHole hole = course.holes().get(10);
        var model = hole.forRound(1, CourseSetup.standard(), PinPlacementVersion.V5_EFFECTIVE_GREEN);
        BallState tee = new BallState(model.geometry().tee(), Surface.TEE_BOX);
        var referenceModel = course.holes().get(3).forRound(1, CourseSetup.standard(),
                PinPlacementVersion.V5_EFFECTIVE_GREEN);
        BallState referenceTee = new BallState(referenceModel.geometry().tee(), Surface.TEE_BOX);
        for (int index : new int[] {5, 30, 54}) {
            Attributes attributes = field.get(index).player().attributes();
            int playableLongHoles = 0;
            for (GeneratedHole candidate : course.holes()) {
                if (candidate.par() < 4) continue;
                var candidateModel = candidate.forRound(1, CourseSetup.standard(),
                        PinPlacementVersion.V5_EFFECTIVE_GREEN);
                if (!StrategicTargetPlanner.options(candidateModel,
                        new BallState(candidateModel.geometry().tee(), Surface.TEE_BOX),
                        candidateModel.startDistance(), Surface.TEE_BOX, attributes, Environment.calm()).isEmpty()) {
                    playableLongHoles++;
                }
            }
            var options = StrategicTargetPlanner.options(model, tee, model.startDistance(), Surface.TEE_BOX,
                    attributes, Environment.calm());
            System.out.println("FIELD PROFILE distance=" + attributes.get(distanceAttribute)
                    + " playableLongHoles=" + playableLongHoles + " hole11="
                    + options.stream().map(ShotGuidance.StrategicOption::role).toList());
            assertThat(playableLongHoles).isPositive();
            if (index == 54) {
                assertThat(options).extracting(ShotGuidance.StrategicOption::role)
                        .contains(LandingZoneRole.AGGRESSIVE);
            }
            var referenceOptions = StrategicTargetPlanner.options(referenceModel, referenceTee,
                    referenceModel.startDistance(), Surface.TEE_BOX, attributes, Environment.calm());
            assertThat(referenceOptions).isNotEmpty();
            var chosen = referenceOptions.getLast();
            Position2d target = new Position2d(chosen.aimPoint().x(), chosen.aimPoint().y());
            double firstContact = 0.0;
            double finalRest = 0.0;
            double lateralSpread = 0.0;
            for (int sample = 0; sample < 12; sample++) {
                var strike = new BallStrikeIntent(chosen.suggestedClub(), chosen.aimPoint(), ShotFamily.FULL);
                var decision = ShotDecision.fromIntent(strike, referenceTee.position().distanceTo(target), Strategy.BALANCED);
                var context = new ShotContext(attributes, GolferState.fresh(), Environment.calm(),
                        referenceModel.startDistance(), referenceModel.zoneProfileFor(referenceModel.startDistance()), decision,
                        new SeedCoordinate(735L, index, sample, 0, 0, 0, 0), Surface.TEE_BOX, 0.0,
                        referenceTee, referenceModel.geometry(), referenceModel.cupPosition(), target);
                var result = ShotResolver.resolveShotWithTrace(context);
                firstContact += referenceTee.position().distanceTo(result.trace().contact().position());
                finalRest += referenceTee.position().distanceTo(result.trace().finalPoint());
                lateralSpread += Math.abs(result.lateral());
            }
            System.out.println("FIELD PROFILE distance=" + attributes.get(distanceAttribute)
                    + " hole4Choices=" + referenceOptions.stream().map(ShotGuidance.StrategicOption::role).toList()
                    + " club=" + chosen.suggestedClub()
                    + " aim=" + Math.round(referenceTee.position().distanceTo(target))
                    + " contact=" + Math.round(firstContact / 12.0)
                    + " rest=" + Math.round(finalRest / 12.0)
                    + " meanAbsoluteLateral=" + Math.round(lateralSpread / 12.0));
        }
    }

    @Test
    void namedVenueAndHeathlandArchitectureRemainDeterministicAndDistinct() {
        SeedCoordinate coordinate = new SeedCoordinate(103L, 0, 0, 0, 0, 0, 0);
        Course named = CourseGenerator.generate(coordinate, EnvironmentClassification.PARKLAND, 10,
                "pro-grandmaster-0");
        Course ordinary = CourseGenerator.generate(coordinate, EnvironmentClassification.PARKLAND, 10);
        assertThat(named.identity()).isEqualTo(ordinary.identity());
        assertThat(named.holes()).isNotEqualTo(ordinary.holes());
        assertThat(named.holes()).extracting(GeneratedHole::length)
                .isEqualTo(ordinary.holes().stream().map(GeneratedHole::length).toList());
        assertThat(named).isEqualTo(CourseGenerator.generate(coordinate, EnvironmentClassification.PARKLAND, 10,
                "pro-grandmaster-0"));
        SeedCoordinate firstHost = new SeedCoordinate(271L, 0, 1, 0, 0, 0, 0);
        SeedCoordinate secondHost = new SeedCoordinate(271L, 0, 2, 0, 0, 0, 0);
        Course linksOne = CourseGenerator.generate(firstHost, EnvironmentClassification.LINKS, 10,
                "pro-seaside-open-1");
        Course linksTwo = CourseGenerator.generate(secondHost, EnvironmentClassification.LINKS, 10,
                "pro-seaside-open-2");
        assertThat(linksOne.holes()).isNotEqualTo(linksTwo.holes());
        assertThat(linksOne).isEqualTo(CourseGenerator.generate(firstHost, EnvironmentClassification.LINKS, 10,
                "pro-seaside-open-1"));
        Course woodland = CourseGenerator.generate(coordinate, EnvironmentClassification.WOODLAND, 10);
        Course heathland = CourseGenerator.generate(coordinate, EnvironmentClassification.HEATHLAND, 10);
        assertThat(heathland.holes()).isNotEqualTo(woodland.holes());
        assertThat(CourseGenerator.generate(coordinate, EnvironmentClassification.HEATHLAND, 9).holes())
                .isEqualTo(CourseGenerator.generate(coordinate, EnvironmentClassification.WOODLAND, 9).holes());
        long woodlandBunkers = countRegions(woodland, Surface.BUNKER);
        long heathlandBunkers = countRegions(heathland, Surface.BUNKER);
        long woodlandTrees = countRegions(woodland, Surface.TREES);
        long heathlandTrees = countRegions(heathland, Surface.TREES);
        assertThat(heathlandBunkers).isGreaterThan(woodlandBunkers);
        assertThat(heathlandTrees).isLessThan(woodlandTrees);
        for (Course course : List.of(woodland, heathland)) {
            System.out.println("FAMILY " + course.identity().classification() + " bunkers="
                    + countRegions(course, Surface.BUNKER) + " trees=" + countRegions(course, Surface.TREES));
        }
    }

    private static long countRegions(Course course, Surface surface) {
        return course.holes().stream().mapToLong(h -> h.geometry().regions().stream()
                .filter(region -> region.surface() == surface).count()).sum();
    }

    @Test
    void protectedReachableParFiveHasBothPublishedRoutes() {
        Course course = CourseGenerator.generate(new SeedCoordinate(103L, 0, 0, 0, 0, 0, 0),
                EnvironmentClassification.PARKLAND, 10, "pro-grandmaster-0");
        GeneratedHole hole = course.holes().get(17);
        assertThat(hole.par()).isEqualTo(5);
        var model = hole.forRound(1, CourseSetup.standard(), PinPlacementVersion.V5_EFFECTIVE_GREEN);
        var options = StrategicTargetPlanner.options(model,
                new BallState(model.geometry().tee(), Surface.TEE_BOX), model.startDistance(), Surface.TEE_BOX,
                Attributes.uniform(90), Environment.calm());
        assertThat(options).extracting(ShotGuidance.StrategicOption::role)
                .contains(LandingZoneRole.SAFE, LandingZoneRole.AGGRESSIVE);
        var safe = options.stream().filter(o -> o.role() == LandingZoneRole.SAFE).findFirst().orElseThrow();
        var aggressive = options.stream().filter(o -> o.role() == LandingZoneRole.AGGRESSIVE).findFirst().orElseThrow();
        double safeRemaining = new Position2d(safe.aimPoint().x(), safe.aimPoint().y())
                .distanceTo(model.cupPosition());
        double aggressiveRemaining = new Position2d(aggressive.aimPoint().x(), aggressive.aimPoint().y())
                .distanceTo(model.cupPosition());
        double eliteThreeWoodReach = com.progolf.sim.shot.ClubSpec.of(ClubId.THREE_WOOD).baseCarry()
                * (com.progolf.sim.shot.SimConstants.REACH_FLOOR
                + com.progolf.sim.shot.SimConstants.REACH_SPAN * .90);
        assertThat(safeRemaining).isGreaterThan(eliteThreeWoodReach);
        assertThat(aggressiveRemaining).isLessThan(eliteThreeWoodReach);
        assertThat(hole.geometry().regions().stream().filter(region -> region.surface() == Surface.BUNKER)
                .filter(region -> region.boundary().stream().anyMatch(point ->
                        point.distanceTo(model.geometry().greenCenter()) < 50.0)).count()).isPositive();
        System.out.println("PAR5 hole=18 length=" + Math.round(hole.length()) + " safeRemaining="
                + Math.round(safeRemaining) + " aggressiveRemaining=" + Math.round(aggressiveRemaining)
                + " eliteThreeWoodReach=" + Math.round(eliteThreeWoodReach));
    }

    @Test
    void boundedCorpusReportsCompiledChoicesAndDimensions() {
        EnvironmentClassification[] families = {EnvironmentClassification.PARKLAND,
                EnvironmentClassification.LINKS, EnvironmentClassification.HEATHLAND,
                EnvironmentClassification.DESERT};
        long[] seeds = {103L, 271L, 509L, 887L};
        String[] venues = {"pro-grandmaster-0", "pro-seaside-open-1", null, null};
        for (int index = 0; index < families.length; index++) {
            SeedCoordinate coordinate = new SeedCoordinate(seeds[index], 0, index, 0, 0, 0, 0);
            long retainedGreenMedian = 0;
            int[] retainedDecisions = null;
            for (int version : List.of(9, 10)) {
                Course course = CourseGenerator.generate(coordinate, families[index], version, venues[index]);
                for (GeneratedHole hole : course.holes()) {
                    double minimum = hole.par() == 3 ? CourseGenConstants.PAR3_MIN
                            : hole.par() == 4 ? CourseGenConstants.PAR4_MIN : CourseGenConstants.PAR5_MIN;
                    double maximum = hole.par() == 3 ? CourseGenConstants.PAR3_MAX
                            : hole.par() == 4 ? CourseGenConstants.PAR4_MAX : CourseGenConstants.PAR5_MAX;
                    assertThat(hole.length()).isBetween(minimum, maximum);
                }
                long[] areas = course.holes().stream().mapToLong(h -> Math.round(Math.abs(
                        TerrainRegion.signedArea(h.architecturePlan().greenFootprint())))).sorted().toArray();
                double[] greenWidths = course.holes().stream().mapToDouble(h -> axisSpan(h,
                        h.architecturePlan().approachDirection().y(), -h.architecturePlan().approachDirection().x()))
                        .sorted().toArray();
                double[] greenDepths = course.holes().stream().mapToDouble(h -> axisSpan(h,
                        h.architecturePlan().approachDirection().x(), h.architecturePlan().approachDirection().y()))
                        .sorted().toArray();
                double[] widths = course.holes().stream().filter(h -> h.par() > 3)
                        .mapToDouble(h -> measuredFairway(h)).sorted().toArray();
                double[] extendedWidths = course.holes().stream().filter(h -> h.par() > 3)
                        .mapToDouble(h -> measuredFairwayAt(h, 320.0)).sorted().toArray();
                int[] decisions = new int[2];
                int[] aggressive = new int[2];
                int[] safe = new int[2];
                for (GeneratedHole hole : course.holes()) {
                    if (hole.par() < 4) continue;
                    var model = hole.forRound(1, CourseSetup.standard(), PinPlacementVersion.V5_EFFECTIVE_GREEN);
                    for (int p = 0; p < 2; p++) {
                        List<ShotGuidance.StrategicOption> options = StrategicTargetPlanner.options(model,
                                new BallState(model.geometry().tee(), Surface.TEE_BOX), model.startDistance(),
                                Surface.TEE_BOX, Attributes.uniform(p == 0 ? 75 : 90), Environment.calm());
                        if (options.size() > 1) decisions[p]++;
                        if (options.stream().anyMatch(o -> o.role() == LandingZoneRole.AGGRESSIVE)) aggressive[p]++;
                        if (options.stream().anyMatch(o -> o.role() == LandingZoneRole.SAFE)) safe[p]++;
                    }
                }
                System.out.println("CORPUS " + families[index] + " v" + version + " yardage="
                        + Math.round(course.holes().stream().mapToDouble(GeneratedHole::length).sum())
                        + " greenMedian=" + areas[9] + " greenRange=" + areas[0] + "-" + areas[17]
                        + " greenWidthMedian=" + Math.round(greenWidths[9])
                        + " greenDepthMedian=" + Math.round(greenDepths[9])
                        + " fairwayMedian=" + Math.round(widths[widths.length / 2])
                        + " fairwayAt320Median=" + Math.round(extendedWidths[extendedWidths.length / 2])
                        + " decisions75/90=" + Arrays.toString(decisions)
                        + " safe=" + Arrays.toString(safe) + " aggressive=" + Arrays.toString(aggressive));
                if (version == 9) {
                    retainedGreenMedian = areas[9];
                    retainedDecisions = decisions.clone();
                } else {
                    assertThat(areas[9]).isLessThan(retainedGreenMedian);
                    assertThat(decisions[0]).isGreaterThan(retainedDecisions[0]);
                    assertThat(decisions[1]).isGreaterThan(retainedDecisions[1]);
                }
            }
        }
    }

    private static double measuredFairway(GeneratedHole hole) {
        ArchitectureStrategyPlan strategy = hole.architectureStrategyPlan();
        if (strategy == null) return 0.0;
        return measuredFairwayAt(hole, strategy.landingZones().getFirst().routeDistance());
    }

    private static double measuredFairwayAt(GeneratedHole hole, double distance) {
        var route = hole.architecturePlan().route();
        distance = Math.min(distance, route.length() - 40.0);
        Position2d point = route.pointAt(distance);
        Position2d before = route.pointAt(distance - 1.0);
        Position2d after = route.pointAt(distance + 1.0);
        double tangentX = after.x() - before.x();
        double tangentY = after.y() - before.y();
        double magnitude = Math.hypot(tangentX, tangentY);
        double rightX = tangentY / magnitude;
        double rightY = -tangentX / magnitude;
        double width = 0.0;
        for (double offset = -70.0; offset <= 70.0; offset += 1.0) {
            if (hole.geometry().surfaceAt(point.plus(rightX * offset, rightY * offset)) == Surface.FAIRWAY) width += 1.0;
        }
        return width;
    }

    @Test
    void namedLinksHoleShowsTwoRealDrivingOutcomesUnderUnchangedResolver() {
        SeedCoordinate coordinate = new SeedCoordinate(271L, 0, 1, 0, 0, 0, 0);
        Course course = CourseGenerator.generate(coordinate, EnvironmentClassification.LINKS, 10,
                "pro-seaside-open-1");
        var model = course.holes().get(10).forRound(1, CourseSetup.standard(),
                PinPlacementVersion.V5_EFFECTIVE_GREEN);
        BallState tee = new BallState(model.geometry().tee(), Surface.TEE_BOX);
        var options = StrategicTargetPlanner.options(model, tee, model.startDistance(), Surface.TEE_BOX,
                Attributes.uniform(90), Environment.calm());
        assertThat(options).extracting(ShotGuidance.StrategicOption::role)
                .contains(LandingZoneRole.SAFE, LandingZoneRole.AGGRESSIVE);
        int safeHazards = 0;
        int aggressiveHazards = 0;
        double safeRemaining = 0.0;
        double aggressiveRemaining = 0.0;
        for (LandingZoneRole role : List.of(LandingZoneRole.SAFE, LandingZoneRole.AGGRESSIVE)) {
            var option = options.stream().filter(o -> o.role() == role).findFirst().orElseThrow();
            int fairway = 0, hazards = 0, oob = 0;
            double remaining = 0.0;
            Position2d target = new Position2d(option.aimPoint().x(), option.aimPoint().y());
            for (int sample = 0; sample < 20; sample++) {
                var strike = new BallStrikeIntent(option.suggestedClub(), option.aimPoint(), ShotFamily.FULL);
                var decision = ShotDecision.fromIntent(strike, tee.position().distanceTo(target), Strategy.BALANCED);
                var context = new ShotContext(Attributes.uniform(75), GolferState.fresh(), Environment.calm(),
                        model.startDistance(), model.zoneProfileFor(model.startDistance()), decision,
                        new SeedCoordinate(732L, 11, sample, 0, 0, 0, 0), Surface.TEE_BOX, 0.0,
                        tee, model.geometry(), model.cupPosition(), target);
                var outcome = ShotResolver.resolveShot(context);
                if (outcome.contactSurface() == Surface.FAIRWAY) fairway++;
                if (outcome.contactSurface() == Surface.BUNKER || outcome.contactSurface() == Surface.WATER) hazards++;
                if (outcome.contactSurface() == Surface.OUT_OF_BOUNDS) oob++;
                remaining += outcome.distanceRemaining();
            }
            System.out.println("LINKS SHOTS " + role + " aim=" + Math.round(tee.position().distanceTo(target))
                    + " fairway=" + fairway + " hazards=" + hazards + " oob=" + oob
                    + " meanRemaining=" + Math.round(remaining / 20.0));
            if (role == LandingZoneRole.SAFE) {
                safeHazards = hazards;
                safeRemaining = remaining / 20.0;
            } else {
                aggressiveHazards = hazards;
                aggressiveRemaining = remaining / 20.0;
            }
        }
        assertThat(aggressiveRemaining).isLessThan(safeRemaining);
        assertThat(aggressiveHazards).isGreaterThan(safeHazards);
    }

    @Test
    void manualOutOfBoundsAimRetainsOrdinaryPenaltySettlement() {
        Course course = CourseGenerator.generate(new SeedCoordinate(271L, 0, 1, 0, 0, 0, 0),
                EnvironmentClassification.LINKS, 10, "pro-seaside-open-1");
        var model = course.holes().get(10).forRound(1, CourseSetup.standard(),
                PinPlacementVersion.V5_EFFECTIVE_GREEN);
        BallState tee = new BallState(model.geometry().tee(), Surface.TEE_BOX);
        AimPoint target = new AimPoint(1000.0, tee.position().y());
        var strike = new BallStrikeIntent(ClubId.DRIVER, target, ShotFamily.FULL);
        var decision = ShotDecision.fromIntent(strike, tee.position().distanceTo(new Position2d(
                target.x(), target.y())), Strategy.AGGRESSIVE);
        var context = new ShotContext(Attributes.uniform(75), GolferState.fresh(), Environment.calm(),
                model.startDistance(), model.zoneProfileFor(model.startDistance()), decision,
                new SeedCoordinate(736L, 11, 0, 0, 0, 0, 0), Surface.TEE_BOX, 0.0,
                tee, model.geometry(), model.cupPosition(), new Position2d(target.x(), target.y()));
        var outcome = ShotResolver.resolveShot(context);
        assertThat(outcome.contactSurface()).isEqualTo(Surface.OUT_OF_BOUNDS);
        assertThat(outcome.penaltyStrokes()).isPositive();
    }

    @Test
    void boundedGenerationAndRestorationTimings() {
        WorldConfig config = new WorldConfig(40, 6, 3, 20, 4);
        // Warm both paths before the same-seed comparison; timing is diagnostic, not a brittle gate.
        World.create(31L, config, 9);
        World.create(31L, config, 10);
        for (int version : List.of(9, 10)) {
            long start = System.nanoTime();
            World world = World.create(37L, config, version);
            long generation = System.nanoTime() - start;
            var snapshot = world.snapshot();
            start = System.nanoTime();
            World restored = World.restore(37L, config, snapshot);
            long restoration = System.nanoTime() - start;
            assertThat(restored.snapshot()).isEqualTo(snapshot);
            System.out.println("TIMING v" + version + " createMs=" + generation / 1_000_000
                    + " restoreMs=" + restoration / 1_000_000);
        }
    }
}
