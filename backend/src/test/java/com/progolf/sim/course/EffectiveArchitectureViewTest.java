package com.progolf.sim.course;

import static org.assertj.core.api.Assertions.assertThat;

import com.progolf.sim.core.Attributes;
import com.progolf.sim.core.SeedCoordinate;
import com.progolf.sim.play.HoleToPlay;
import com.progolf.sim.play.PlayableRound;
import com.progolf.sim.shot.BallState;
import com.progolf.sim.shot.Environment;
import com.progolf.sim.shot.GolferState;
import com.progolf.sim.shot.HoleModel;
import com.progolf.sim.shot.ShotAim;
import com.progolf.sim.shot.AimPoint;
import com.progolf.sim.shot.ShotGuidance;
import com.progolf.sim.shot.StrategicTargetPlanner;
import com.progolf.sim.shot.Strategy;
import com.progolf.sim.spatial.Surface;
import java.util.List;
import org.junit.jupiter.api.Test;

class EffectiveArchitectureViewTest {
    private static final SeedCoordinate SEED = new SeedCoordinate(103L, 0, 0, 0, 0, 0, 0);

    @Test
    void routeCentresStationsAndFallbackUseOneExactPlayingSpaceTransform() {
        for (EnvironmentClassification family : List.of(EnvironmentClassification.PARKLAND,
                EnvironmentClassification.LINKS)) {
            Course course = CourseGenerator.generate(SEED, family, CourseGenConstants.V9_COASTAL_LINKS_GENERATOR_VERSION);
            GeneratedHole hole = course.holes().stream().filter(h -> h.par() == 5
                    && !h.architecturePlan().route().intermediateAnchors().isEmpty()).findFirst().orElseThrow();
            CourseGeometry baseGeometry = hole.geometry();
            ArchitectureStrategyPlan baseStrategy = hole.architectureStrategyPlan();
            for (double width : List.of(1.0, 0.723, 0.471)) {
                HoleModel model = hole.forRound(1, new CourseSetup(1.0, 1.0, width));
                PinPlacement expectedPin = hole.pinPlacementFor(1, new CourseSetup(1.0, 1.0, width),
                        PinPlacementVersion.LEGACY_V1);
                assertThat(model.cupPosition()).isEqualTo(expectedPin.cup());
                assertThat(((RoundHole) model).pin()).isEqualTo(expectedPin.pin());
                EffectiveArchitectureView view = model.effectiveArchitectureView();
                assertThat(view).isNotNull();
                assertThat(view.routePoints()).hasSize(hole.architecturePlan().route().points().size());
                for (int i = 0; i < view.routePoints().size(); i++) {
                    assertThat(view.routePoints().get(i)).isEqualTo(scale(hole.architecturePlan().route().points().get(i), width));
                }
                for (int i = 0; i < view.landingOptions().size(); i++) {
                    ArchitectureLandingZone zone = baseStrategy.landingZones().get(i);
                    assertThat(view.landingOptions().get(i).center()).isEqualTo(scale(zone.center(baseStrategy.route()), width));
                    if (width == 1.0) assertThat(view.landingOptions().get(i).routeDistance()).isEqualTo(zone.routeDistance());
                }
                for (int i = 0; i < baseStrategy.landingZones().size(); i++) {
                    for (int j = i + 1; j < baseStrategy.landingZones().size(); j++) {
                        if (baseStrategy.landingZones().get(i).routeDistance() < baseStrategy.landingZones().get(j).routeDistance()) {
                            assertThat(view.landingOptions().get(i).routeDistance())
                                    .isLessThan(view.landingOptions().get(j).routeDistance());
                        }
                    }
                }
                Position2d tee = model.geometry().tee();
                Position2d later = scale(hole.architecturePlan().route().pointAt(90.0), width);
                for (Position2d ball : List.of(tee, later)) {
                    Position2d baseBall = new Position2d(ball.x() / width, ball.y());
                    assertThat(model.progressionTarget(ball, Strategy.BALANCED)).isEqualTo(scale(
                            hole.architecturePlan().progressionTarget(baseBall, Strategy.BALANCED), width));
                }
                assertThat(model.geometry()).isEqualTo(width == 1.0 ? baseGeometry : baseGeometry.withLateralScale(width));
                assertThat(hole.geometry()).isSameAs(baseGeometry);
                assertThat(hole.architectureStrategyPlan()).isSameAs(baseStrategy);
                if (width == 1.0) {
                    assertThat(view.routePoints()).isEqualTo(hole.architecturePlan().route().points());
                    assertThat(model.progressionTarget(tee, Strategy.BALANCED))
                            .isEqualTo(hole.architecturePlan().progressionTarget(tee, Strategy.BALANCED));
                }
            }
        }
    }

    @Test
    void evaluatorScreensLiteralEffectiveCentresAndRetainedVersionsDoNotDoubleScale() {
        for (int version : List.of(1, 2, 3, 4, 5, 7, 8, 9, 10)) {
            Course course = CourseGenerator.generate(SEED, EnvironmentClassification.PARKLAND, version);
            GeneratedHole hole = course.holes().stream().filter(h -> h.par() == 5).findFirst().orElseThrow();
            double width = 0.471;
            HoleModel model = hole.forRound(1, new CourseSetup(1.0, 1.0, width));
            if (version <= 4) {
                assertThat(model.effectiveArchitectureView()).isNull();
                assertThat(model.progressionTarget(model.geometry().tee(), Strategy.BALANCED))
                        .isEqualTo(hole.spatialPlan() == null ? null : hole.spatialPlan().withLateralScale(width)
                                .progressionTarget(model.geometry().tee(), Strategy.BALANCED));
            } else {
                assertThat(model.effectiveArchitectureView()).isNotNull();
                assertThat(ShotAim.forBall(model, new BallState(model.geometry().tee(), Surface.TEE_BOX),
                        Strategy.BALANCED).target())
                        .isEqualTo(model.progressionTarget(model.geometry().tee(), Strategy.BALANCED));
                if (version == 5 || version == 7) {
                    Position2d later = new Position2d(25.0 * width, 105.0);
                    assertThat(model.progressionTarget(later, Strategy.CONSERVATIVE)).isEqualTo(scale(
                            hole.architecturePlan().progressionTarget(new Position2d(25.0, 105.0), Strategy.CONSERVATIVE), width));
                    assertThat(model.effectiveArchitectureView().landingOptions()).isEmpty();
                }
            }
            if (version >= 8) {
                List<ShotGuidance.StrategicOption> options = StrategicTargetPlanner.options(model,
                        new BallState(model.geometry().tee(), Surface.TEE_BOX), model.startDistance(), Surface.TEE_BOX,
                        Attributes.uniform(90), Environment.calm());
                for (ShotGuidance.StrategicOption option : options) {
                    Position2d point = new Position2d(option.aimPoint().x(), option.aimPoint().y());
                    assertThat(model.effectiveArchitectureView().landingOptions()).anyMatch(landing -> landing.center().equals(point));
                    assertThat(model.geometry().surfaceAt(point)).isIn(Surface.FAIRWAY, Surface.FIRST_CUT, Surface.PRIMARY_ROUGH);
                }
            }
        }
    }

    @Test
    void humanGuidanceAndSimulatedDecisionReadTheSameActiveRoundHole() {
        for (int version : List.of(9, 10)) {
            Course course = CourseGenerator.generate(SEED, EnvironmentClassification.LINKS, version);
            CourseSetup setup = version == 9 ? new CourseSetup(2.5, 1.4, 0.471) : CourseSetup.standard();
            List<HoleToPlay> holes = course.holes().stream().map(hole ->
                    new HoleToPlay(hole.forRound(1, setup), hole.par(), Environment.calm())).toList();
            PlayableRound round = new PlayableRound(Attributes.uniform(75), GolferState.fresh(), holes,
                    SEED, Strategy.BALANCED);
            HoleModel model = round.currentHoleModel();
            BallState ball = new BallState(model.geometry().tee(), Surface.TEE_BOX);
            for (Strategy strategy : Strategy.values()) {
                Position2d expected = ShotAim.forBall(model, ball, strategy).target();
                AimPoint published = switch (strategy) {
                    case CONSERVATIVE -> round.situation().guidance().safe();
                    case BALANCED -> round.situation().guidance().primary();
                    case AGGRESSIVE -> round.situation().guidance().aggressive();
                };
                assertThat(published).isEqualTo(new AimPoint(expected.x(), expected.y()));
            }
            assertThat(round.situation().guidance().strategicOptions()).isEqualTo(
                    StrategicTargetPlanner.options(model, ball, model.startDistance(), Surface.TEE_BOX,
                            Attributes.uniform(75), Environment.calm()));
        }
    }

    private static Position2d scale(Position2d point, double width) {
        return width == 1.0 ? point : new Position2d(point.x() * width, point.y());
    }
}
