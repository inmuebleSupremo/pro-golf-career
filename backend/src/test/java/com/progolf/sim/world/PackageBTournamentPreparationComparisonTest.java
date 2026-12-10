package com.progolf.sim.world;

import static org.assertj.core.api.Assertions.assertThat;

import com.progolf.sim.core.Attribute;
import com.progolf.sim.core.Attributes;
import com.progolf.sim.core.SeedCoordinate;
import com.progolf.sim.course.Course;
import com.progolf.sim.course.CourseGeometry;
import com.progolf.sim.course.CourseSetup;
import com.progolf.sim.course.GeneratedHole;
import com.progolf.sim.course.LandingZoneRole;
import com.progolf.sim.course.Position2d;
import com.progolf.sim.player.ProfessionalGolfer;
import com.progolf.sim.shot.BallState;
import com.progolf.sim.shot.BallStrikeIntent;
import com.progolf.sim.shot.Environment;
import com.progolf.sim.shot.GolferState;
import com.progolf.sim.shot.HoleModel;
import com.progolf.sim.shot.RoundResolver;
import com.progolf.sim.shot.Strategy;
import com.progolf.sim.shot.StrategyPolicy;
import com.progolf.sim.shot.StrategicTargetPlanner;
import com.progolf.sim.spatial.Surface;
import com.progolf.sim.tour.TourTier;
import com.progolf.sim.tournament.EventPrestige;
import com.progolf.sim.tournament.SetupDifficulty;
import com.progolf.sim.tournament.Tier;
import com.progolf.sim.weather.PlayingConditions;
import com.progolf.sim.weather.WeatherSystem;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import org.junit.jupiter.api.Test;

/** Small named-venue comparison. Synthetic rounds use actual generated Pro attributes, not event fields. */
class PackageBTournamentPreparationComparisonTest {
    private static final long SEED = 103L;
    private static final WorldConfig CONFIG = new WorldConfig(60, 30, 4, 24, 6, 4, 1);

    @Test
    void namedMajorsPreserveBaseArchitectureAndAllowOrdinarySportingConsequences() {
        World world = World.create(SEED, CONFIG);
        List<ProfessionalGolfer.Snapshot> pros = world.snapshot().golfers().stream()
                .filter(g -> world.activeGolferIds().contains(g.id())
                        && world.tourOf(g.id()).orElse(null) == TourTier.PRO)
                .sorted(Comparator.comparingInt(PackageBTournamentPreparationComparisonTest::meanRating)).toList();
        assertThat(pros.size()).isGreaterThanOrEqualTo(3);
        List<ProfessionalGolfer.Snapshot> sample = List.of(pros.getFirst(), pros.get(pros.size() / 2), pros.getLast());
        System.out.println("Package B actual generated Pro profiles: "
                + sample.stream().map(g -> g.id() + "/" + meanRating(g)).toList());

        CourseSetup current = SetupDifficulty.forEvent(Tier.ELITE, EventPrestige.MAJOR);
        CourseSetup legacy = SetupDifficulty.legacyForEvent(Tier.ELITE, EventPrestige.MAJOR);
        for (String id : List.of("pro-grandmaster", "pro-seaside-open")) {
            ScheduledTournament event = world.currentSchedule().stream()
                    .filter(item -> id.equals(item.catalogueId())).findFirst().orElseThrow();
            Course course = world.courseFor(event.courseIndex());
            double phase = (event.week() - 1.0) / (CONFIG.weeksPerSeason() - 1.0);
            PlayingConditions weather = new WeatherSystem(SEED).generate(1, event.tournamentId(), phase,
                    course.identity().classification(), 4).conditionsForRound(1);
            for (CourseSetup setup : List.of(legacy, current)) {
                boolean newPreparation = setup == current;
                List<Double> fairwayWidths = new ArrayList<>();
                List<Double> greenAreas = new ArrayList<>();
                int options = 0;
                int[] toPar = new int[sample.size()];
                int firstAimOob = 0, oob = 0, water = 0, bunker = 0, fairway = 0, green = 0, rough = 0, caps = 0;
                int par = course.holes().stream().mapToInt(GeneratedHole::par).sum();

                for (GeneratedHole hole : course.holes()) {
                    HoleModel model = hole.forRound(1, setup, event.pinPlacementVersion(), event.puttingPolicy());
                    if (newPreparation) assertThat(model.geometry()).isSameAs(hole.geometry());
                    else assertThat(model.geometry()).isNotEqualTo(hole.geometry());
                    greenAreas.add(greenArea(model.geometry()));
                    if (hole.par() > 3) {
                        var primary = model.effectiveArchitectureView().landingOptions().stream()
                                .filter(option -> option.role() == LandingZoneRole.PRIMARY).findFirst().orElseThrow();
                        fairwayWidths.add(fairwaySpan(model.geometry(), primary.center().y()));
                        options += StrategicTargetPlanner.options(model,
                                new BallState(model.geometry().tee(), Surface.TEE_BOX), model.startDistance(),
                                Surface.TEE_BOX, Attributes.uniform(75), Environment.calm()).size();
                    }
                    for (int p = 0; p < sample.size(); p++) {
                        var golfer = sample.get(p);
                        Strategy strategy = golfer.strategy() == null ? Strategy.BALANCED : golfer.strategy();
                        Attributes attributes = golfer.player().attributes();
                        Environment environment = weather.environmentForHole(hole.number(),
                                course.identity().classification().exposure() * setup.windScale());
                        if (hole.par() > 3) {
                            var intent = (BallStrikeIntent) new StrategyPolicy(strategy).decideShotIntent(model,
                                    new BallState(model.geometry().tee(), Surface.TEE_BOX), model.startDistance(),
                                    Surface.TEE_BOX, attributes, hole.par(), environment);
                            if (model.geometry().surfaceAt(new Position2d(intent.aimPoint().x(),
                                    intent.aimPoint().y())) == Surface.OUT_OF_BOUNDS) firstAimOob++;
                        }
                        var outcome = RoundResolver.resolveHole(model, attributes, GolferState.fresh(), environment,
                                strategy, new SeedCoordinate(SEED, 1, event.courseIndex(), 1, p, hole.number(), 0));
                        toPar[p] += outcome.totalStrokes();
                        if (outcome.shots().size() == 12) caps++;
                        for (var shot : outcome.shots()) {
                            switch (shot.contactSurface()) {
                                case OUT_OF_BOUNDS -> oob++;
                                case WATER -> water++;
                                case BUNKER -> bunker++;
                                case FAIRWAY -> fairway++;
                                case GREEN -> green++;
                                case FIRST_CUT, PRIMARY_ROUGH, DEEP_ROUGH -> rough++;
                                default -> { }
                            }
                        }
                    }
                }
                for (int p = 0; p < toPar.length; p++) toPar[p] -= par;
                fairwayWidths.sort(Double::compareTo);
                greenAreas.sort(Double::compareTo);
                System.out.printf(Locale.ROOT,
                        "Package B %s %s: fairway median/range %.0f/%.0f-%.0f yd, green area median %.0f yd2, "
                                + "options %d, scores %s, OOB aims %d, contacts OOB %d water %d bunker %d "
                                + "fairway %d green %d cut/rough %d caps %d%n",
                        id, newPreparation ? "new" : "legacy", fairwayWidths.get(fairwayWidths.size() / 2),
                        fairwayWidths.getFirst(), fairwayWidths.getLast(), greenAreas.get(greenAreas.size() / 2),
                        options, Arrays.toString(toPar), firstAimOob, oob, water, bunker, fairway, green, rough, caps);
                assertThat(firstAimOob).isZero();
                assertThat(options).isPositive();
            }
        }
    }

    private static int meanRating(ProfessionalGolfer.Snapshot golfer) {
        int total = 0;
        for (Attribute attribute : Attribute.values()) total += golfer.player().attributes().get(attribute);
        return total / Attribute.values().length;
    }

    private static double fairwaySpan(CourseGeometry geometry, double y) {
        double width = 0;
        for (double x = -200; x <= 200; x++) {
            if (geometry.surfaceAt(new Position2d(x, y)) == Surface.FAIRWAY) width++;
        }
        return width;
    }

    private static double greenArea(CourseGeometry geometry) {
        var polygon = geometry.regions().stream().filter(region -> region.surface() == Surface.GREEN)
                .findFirst().orElseThrow().boundary();
        double twiceArea = 0;
        for (int i = 0; i < polygon.size(); i++) {
            Position2d a = polygon.get(i);
            Position2d b = polygon.get((i + 1) % polygon.size());
            twiceArea += a.x() * b.y() - b.x() * a.y();
        }
        return Math.abs(twiceArea) / 2.0;
    }
}
