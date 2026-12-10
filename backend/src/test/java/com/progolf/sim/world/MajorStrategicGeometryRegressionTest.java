package com.progolf.sim.world;

import static org.assertj.core.api.Assertions.assertThat;

import com.progolf.sim.core.Attributes;
import com.progolf.sim.core.SeedCoordinate;
import com.progolf.sim.course.Course;
import com.progolf.sim.course.CourseSetup;
import com.progolf.sim.course.LandingZoneRole;
import com.progolf.sim.course.GeneratedHole;
import com.progolf.sim.course.Position2d;
import com.progolf.sim.shot.BallState;
import com.progolf.sim.shot.BallStrikeIntent;
import com.progolf.sim.shot.Environment;
import com.progolf.sim.shot.GolferState;
import com.progolf.sim.shot.HoleModel;
import com.progolf.sim.shot.RoundOutcome;
import com.progolf.sim.shot.RoundResolver;
import com.progolf.sim.shot.Strategy;
import com.progolf.sim.shot.StrategyPolicy;
import com.progolf.sim.shot.StrategicTargetPlanner;
import com.progolf.sim.spatial.Surface;
import com.progolf.sim.tournament.EventPrestige;
import com.progolf.sim.tournament.SetupDifficulty;
import com.progolf.sim.tournament.Tier;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Bounded retained-legacy and new-preparation checks of the named Parkland and Links major venues. */
class MajorStrategicGeometryRegressionTest {
    private static final long WORLD_SEED = 103L;
    private static final WorldConfig CONFIG = new WorldConfig(60, 30, 4, 24, 6, 4, 1);

    @Test
    void retainedLegacyMajorFirstAimsUseEffectiveTerrainAndFourIllustrativeRoundsRemainPlayable() {
        World world = World.create(WORLD_SEED, CONFIG);
        World restored = World.restore(WORLD_SEED, CONFIG, world.snapshot());
        CourseSetup major = SetupDifficulty.legacyForEvent(Tier.ELITE, EventPrestige.MAJOR);
        assertThat(major.widthScale()).isBetween(0.470, 0.472);
        for (String id : List.of("pro-grandmaster", "pro-seaside-open")) {
            ScheduledTournament event = world.currentSchedule().stream()
                    .filter(item -> id.equals(item.catalogueId())).findFirst().orElseThrow();
            ScheduledTournament replay = restored.currentSchedule().stream()
                    .filter(item -> id.equals(item.catalogueId())).findFirst().orElseThrow();
            assertThat(replay.venueId()).isEqualTo(event.venueId());
            Course course = world.courseFor(event.courseIndex());
            assertThat(restored.courseFor(replay.courseIndex())).isEqualTo(course);
            int longHoles = 0;
            int outOfBoundsFirstAims = 0;
            int basePrimaryNonordinary = 0, correctedPrimaryOrdinary = 0, publishedPrimary = 0;
            for (int rating : List.of(75, 90)) {
                int strokes = 0, outOfBoundsContacts = 0, penaltyShots = 0, repeatedOob = 0, holeCaps = 0;
                for (GeneratedHole hole : course.holes()) {
                    HoleModel model = hole.forRound(1, major, event.pinPlacementVersion(), event.puttingPolicy());
                    if (hole.par() > 3) {
                        BallState ball = new BallState(model.geometry().tee(), Surface.TEE_BOX);
                        if (rating == 75) {
                            var basePrimary = hole.architectureStrategyPlan().landingZones().stream()
                                    .filter(zone -> zone.role() == LandingZoneRole.PRIMARY).findFirst().orElseThrow();
                            Position2d basePoint = basePrimary.center(hole.architectureStrategyPlan().route());
                            if (!ordinary(model.geometry().surfaceAt(basePoint))) basePrimaryNonordinary++;
                            Position2d effectivePoint = model.effectiveArchitectureView().landingOptions().stream()
                                    .filter(option -> option.role() == LandingZoneRole.PRIMARY).findFirst().orElseThrow().center();
                            if (ordinary(model.geometry().surfaceAt(effectivePoint))) correctedPrimaryOrdinary++;
                            if (StrategicTargetPlanner.options(model, ball, model.startDistance(), Surface.TEE_BOX,
                                    Attributes.uniform(rating), Environment.calm()).stream()
                                    .anyMatch(option -> option.role() == LandingZoneRole.PRIMARY)) publishedPrimary++;
                        }
                        BallStrikeIntent intent = (BallStrikeIntent) new StrategyPolicy(Strategy.BALANCED)
                                .decideShotIntent(model, ball, model.startDistance(), Surface.TEE_BOX,
                                        Attributes.uniform(rating), hole.par(), Environment.calm());
                        Position2d aim = new Position2d(intent.aimPoint().x(), intent.aimPoint().y());
                        if (model.geometry().surfaceAt(aim) == Surface.OUT_OF_BOUNDS) outOfBoundsFirstAims++;
                        longHoles++;
                    }
                    RoundOutcome outcome = RoundResolver.resolveHole(model, Attributes.uniform(rating), GolferState.fresh(),
                            Environment.calm(), Strategy.BALANCED,
                            new SeedCoordinate(WORLD_SEED, 1, event.courseIndex(), 1, rating, hole.number(), 0));
                    strokes += outcome.totalStrokes();
                    outOfBoundsContacts += outcome.shots().stream()
                            .filter(shot -> shot.contactSurface() == Surface.OUT_OF_BOUNDS).count();
                    penaltyShots += outcome.shots().stream().filter(shot -> shot.penaltyStrokes() > 0).count();
                    for (int i = 1; i < outcome.shots().size(); i++) {
                        if (outcome.shots().get(i - 1).contactSurface() == Surface.OUT_OF_BOUNDS
                                && outcome.shots().get(i).contactSurface() == Surface.OUT_OF_BOUNDS) repeatedOob++;
                    }
                    if (outcome.shots().size() == 12) holeCaps++;
                }
                System.out.printf("%s rating %d: strokes=%d OOB contacts=%d penalty shots=%d consecutive OOB=%d caps=%d%n",
                        id, rating, strokes, outOfBoundsContacts, penaltyShots, repeatedOob, holeCaps);
                assertThat(strokes).isPositive();
            }
            System.out.printf("%s: long first aims=%d OOB first aims=%d base primary nonordinary=%d effective primary ordinary=%d published primary=%d%n",
                    id, longHoles, outOfBoundsFirstAims, basePrimaryNonordinary, correctedPrimaryOrdinary, publishedPrimary);
            assertThat(longHoles).isEqualTo(28);
            assertThat(outOfBoundsFirstAims).isZero();
            assertThat(basePrimaryNonordinary).isPositive();
            assertThat(correctedPrimaryOrdinary).isPositive();
            assertThat(publishedPrimary).isPositive();
        }
    }

    @Test
    void newMajorUsesBaseTerrainAndIdentityStrategicCoordinatesAtBothNamedVenues() {
        World world = World.create(WORLD_SEED, CONFIG);
        CourseSetup major = SetupDifficulty.forEvent(Tier.ELITE, EventPrestige.MAJOR);
        assertThat(major.widthScale()).isEqualTo(1.0);
        assertThat(major.windScale()).isEqualTo(1.0);
        for (String id : List.of("pro-grandmaster", "pro-seaside-open")) {
            ScheduledTournament event = world.currentSchedule().stream()
                    .filter(item -> id.equals(item.catalogueId())).findFirst().orElseThrow();
            Course course = world.courseFor(event.courseIndex());
            for (GeneratedHole hole : course.holes()) {
                HoleModel model = hole.forRound(1, major, event.pinPlacementVersion(), event.puttingPolicy());
                assertThat(model.geometry()).isSameAs(hole.geometry());
                if (hole.par() <= 3) continue;
                assertThat(model.effectiveArchitectureView().routePoints())
                        .containsExactlyElementsOf(hole.architecturePlan().route().points());
                BallState ball = new BallState(model.geometry().tee(), Surface.TEE_BOX);
                BallStrikeIntent intent = (BallStrikeIntent) new StrategyPolicy(Strategy.BALANCED)
                        .decideShotIntent(model, ball, model.startDistance(), Surface.TEE_BOX,
                                Attributes.uniform(75), hole.par(), Environment.calm());
                assertThat(model.geometry().surfaceAt(new Position2d(intent.aimPoint().x(), intent.aimPoint().y())))
                        .isNotEqualTo(Surface.OUT_OF_BOUNDS);
            }
        }
    }

    private static boolean ordinary(Surface surface) {
        return surface == Surface.FAIRWAY || surface == Surface.FIRST_CUT || surface == Surface.PRIMARY_ROUGH;
    }
}
