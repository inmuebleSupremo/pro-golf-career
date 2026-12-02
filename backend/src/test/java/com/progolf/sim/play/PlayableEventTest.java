package com.progolf.sim.play;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.progolf.sim.core.SeedCoordinate;
import com.progolf.sim.course.Course;
import com.progolf.sim.course.CourseGenerator;
import com.progolf.sim.course.CourseSetup;
import com.progolf.sim.course.EnvironmentClassification;
import com.progolf.sim.course.PinPlacementVersion;
import com.progolf.sim.player.ProfessionalGolfer;
import com.progolf.sim.population.PopulationGenerator;
import com.progolf.sim.putt.PuttingPolicy;
import com.progolf.sim.shot.PuttIntent;
import com.progolf.sim.shot.Club;
import com.progolf.sim.shot.ShotDecision;
import com.progolf.sim.shot.Strategy;
import com.progolf.sim.tournament.EntryRequirements;
import com.progolf.sim.tournament.EventPrestige;
import com.progolf.sim.tournament.PrizeStructure;
import com.progolf.sim.tournament.Tier;
import com.progolf.sim.tournament.Tournament;
import com.progolf.sim.tournament.TournamentDefinition;
import com.progolf.sim.tournament.TournamentFormat;
import com.progolf.sim.tournament.TournamentResult;
import com.progolf.sim.weather.TournamentWeather;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * playable-event spec: the player's tournament played interactively while the field auto-resolves around
 * them. The guardrail is fidelity — a fully-simmed player event equals automatic resolution competitor by
 * competitor.
 */
class PlayableEventTest {

    private static final long WORLD = 0x5EED1234L;
    private static final int SEASON = 1;
    private static final long TOURN = 7;
    private static final int FIELD_SIZE = 16;

    private static Course course() {
        return CourseGenerator.generate(new SeedCoordinate(WORLD, 1, 1, 0, 0, 0, 0), EnvironmentClassification.PARKLAND);
    }

    private static List<ProfessionalGolfer> field() {
        return PopulationGenerator.generate(new SeedCoordinate(WORLD, 1, 0, 0, 0, 0, 0), FIELD_SIZE);
    }

    private static TournamentDefinition def(Course course) {
        return new TournamentDefinition("Test Event", course, Tier.STANDARD,
                new EntryRequirements(FIELD_SIZE, true), PrizeStructure.standard(), TournamentFormat.standard(),
                LocalDate.of(2026, 6, 1), WORLD, SEASON, TOURN);
    }

    private static Tournament confirmed(TournamentDefinition def, TournamentWeather weather,
                                        List<ProfessionalGolfer> field) {
        return confirmed(def, weather, CourseSetup.standard(), field);
    }

    private static Tournament confirmed(TournamentDefinition def, TournamentWeather weather, CourseSetup setup,
                                        List<ProfessionalGolfer> field) {
        Tournament t = new Tournament(def, weather, setup);
        t.openRegistration();
        field.forEach(t::register);
        t.confirmField();
        return t;
    }

    private static void assertSameResult(TournamentResult expected, TournamentResult actual) {
        assertThat(actual.winner().player().id()).isEqualTo(expected.winner().player().id());
        assertThat(actual.finishingOrder()).hasSameSizeAs(expected.finishingOrder());
        for (int i = 0; i < expected.finishingOrder().size(); i++) {
            TournamentResult.Finish e = expected.finishingOrder().get(i);
            TournamentResult.Finish a = actual.finishingOrder().get(i);
            assertThat(a.golfer().player().id()).as("finisher %d id", i).isEqualTo(e.golfer().player().id());
            assertThat(a.position()).as("finisher %d position", i).isEqualTo(e.position());
            assertThat(a.score()).as("finisher %d score", i).isEqualTo(e.score());
            assertThat(a.madeCut()).as("finisher %d madeCut", i).isEqualTo(e.madeCut());
            assertThat(a.prize()).as("finisher %d prize", i).isEqualTo(e.prize());
            assertThat(a.shotStats()).as("finisher %d shot stats", i).isEqualTo(e.shotStats());
        }
    }

    private static PlayableEvent reviewEvent(int playerIndex, TournamentFormat format) {
        Course course = course();
        List<ProfessionalGolfer> field = field();
        TournamentDefinition definition = new TournamentDefinition("Review Event", course, Tier.STANDARD,
                new EntryRequirements(FIELD_SIZE, true), PrizeStructure.standard(), format,
                LocalDate.of(2026, 6, 1), WORLD, SEASON, TOURN);
        Tournament tournament = confirmed(definition, TournamentWeather.calm(), field);
        tournament.designateInteractiveCompetitor(playerIndex);
        return new PlayableEvent(tournament, field.get(playerIndex), playerIndex, course,
                TournamentWeather.calm(), WORLD, SEASON, TOURN, true);
    }

    @Test
    void manuallyStartedRoundAndSimHoleStopAtGuardedReview() {
        PlayableEvent event = reviewEvent(0, TournamentFormat.noCut());
        event.playShot(ShotDecision.straight(Club.DRIVER, 280, Strategy.BALANCED));
        while (event.phase() == PlayableEvent.Phase.ROUND && event.situation().holeNumber() < 18) {
            event.simHole();
        }
        while (event.phase() == PlayableEvent.Phase.ROUND) {
            double distance = event.situation().distanceToPin();
            Club club = distance > 260 ? Club.DRIVER : distance > 180 ? Club.FAIRWAY_WOOD
                    : distance > 110 ? Club.IRON : distance > 20 ? Club.WEDGE : Club.PUTTER;
            event.playShot(ShotDecision.straight(club, Math.min(distance, club.baseDistance()), Strategy.BALANCED));
        }

        var firstReview = new PlayableEvent.ReviewIdentity(TOURN, 1);
        assertThat(event.phase()).isEqualTo(PlayableEvent.Phase.REVIEW);
        assertThat(event.reviewIdentity()).isEqualTo(firstReview);
        assertThat(event.cutStatus()).isEqualTo(com.progolf.sim.tournament.Tournament.CutStatus.NOT_APPLICABLE);
        assertThat(event.progressStatus()).isEqualTo(
                new PlayableEvent.ProgressStatus(PlayableEvent.Phase.REVIEW, 1, firstReview));
        assertThat(event.currentRoundNumber()).isEqualTo(1);
        assertThat(event.playerRounds()).hasSize(1);
        assertThat(event.currentScorecard()).isNull();
        assertThat(event.leaderboard()).allMatch(entry -> entry.roundsPlayed() == 1);
        assertThatThrownBy(event::situation).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(event::simShot).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(event::simHole).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(event::simRound).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> event.playShot(ShotDecision.straight(Club.IRON, 180, Strategy.BALANCED)))
                .isInstanceOf(IllegalStateException.class);
        assertThat(event.playerRounds()).hasSize(1);
        assertThat(event.leaderboard()).allMatch(entry -> entry.roundsPlayed() == 1);

        assertThat(event.beginNextRound(new PlayableEvent.ReviewIdentity(TOURN + 1, 1)))
                .isEqualTo(PlayableEvent.BeginResult.STALE);
        assertThat(event.beginNextRound(firstReview)).isEqualTo(PlayableEvent.BeginResult.BEGUN);
        assertThat(event.phase()).isEqualTo(PlayableEvent.Phase.ROUND);
        assertThat(event.currentRoundNumber()).isEqualTo(2);
        assertThat(event.progressStatus()).isEqualTo(
                new PlayableEvent.ProgressStatus(PlayableEvent.Phase.ROUND, 2, null));
        assertThat(event.situation().holeNumber()).isEqualTo(1);
        assertThat(event.beginNextRound(firstReview)).isEqualTo(PlayableEvent.BeginResult.ALREADY_BEGUN);
        assertThat(event.playerRounds()).hasSize(1);
        assertThat(event.leaderboard()).allMatch(entry -> entry.roundsPlayed() == 1);

        event.simRound();
        assertThat(event.reviewIdentity()).isEqualTo(new PlayableEvent.ReviewIdentity(TOURN, 2));
        assertThat(event.beginNextRound(firstReview)).isEqualTo(PlayableEvent.BeginResult.STALE);
        assertThat(event.leaderboard()).allMatch(entry -> entry.roundsPlayed() == 2);
    }

    @Test
    void simHoleCanFinishTheRoundAtTheSameReviewBoundary() {
        PlayableEvent event = reviewEvent(0, TournamentFormat.noCut());
        while (event.phase() == PlayableEvent.Phase.ROUND) {
            event.simHole();
        }
        assertThat(event.phase()).isEqualTo(PlayableEvent.Phase.REVIEW);
        assertThat(event.reviewIdentity()).isEqualTo(new PlayableEvent.ReviewIdentity(TOURN, 1));
        assertThat(event.playerRounds()).hasSize(1);
    }

    @Test
    void simEventBypassesReviewAndPreservesAutomaticResult() {
        Course course = course();
        List<ProfessionalGolfer> field = field();
        TournamentWeather weather = TournamentWeather.calm();
        TournamentResult automatic = confirmed(def(course), weather, field).playToCompletion();
        Tournament interactive = confirmed(def(course), weather, field);
        interactive.designateInteractiveCompetitor(0);
        PlayableEvent event = new PlayableEvent(interactive, field.getFirst(), 0, course, weather,
                WORLD, SEASON, TOURN, true);
        event.simRound();
        assertThat(event.phase()).isEqualTo(PlayableEvent.Phase.REVIEW);
        event.simEvent();
        assertThat(event.isComplete()).isTrue();
        assertThat(event.playerRounds()).hasSize(4);
        assertSameResult(automatic, event.result());
    }

    @Test
    void madeCutReviewAndFinalRoundKeepTheirExistingTournamentRoutes() {
        PlayableEvent event = reviewEvent(0, TournamentFormat.standard());
        for (int round = 1; round <= 3; round++) {
            event.simRound();
            assertThat(event.phase()).isEqualTo(PlayableEvent.Phase.REVIEW);
            assertThat(event.reviewIdentity()).isEqualTo(new PlayableEvent.ReviewIdentity(TOURN, round));
            if (round == 2) assertThat(event.playerMadeCut()).isTrue();
            assertThat(event.beginNextRound(event.reviewIdentity())).isEqualTo(PlayableEvent.BeginResult.BEGUN);
        }
        event.simRound();
        assertThat(event.phase()).isIn(PlayableEvent.Phase.PLAYOFF, PlayableEvent.Phase.DONE);
        assertThat(event.reviewIdentity()).isNull();
        event.simEvent();
        assertThat(event.isComplete()).isTrue();
        assertThat(event.playerRounds()).hasSize(4);
    }

    @Test
    void missedCutConcludesWithoutAnotherReview() {
        Course course = course();
        List<ProfessionalGolfer> field = field();
        TournamentDefinition narrowCut = new TournamentDefinition("Narrow Cut", course, Tier.STANDARD,
                new EntryRequirements(FIELD_SIZE, true), PrizeStructure.standard(),
                new TournamentFormat(4, true, 1), LocalDate.of(2026, 6, 1), WORLD, SEASON, TOURN);
        Tournament tournament = confirmed(narrowCut, TournamentWeather.calm(), field);
        int playerIndex = FIELD_SIZE - 1;
        tournament.designateInteractiveCompetitor(playerIndex);
        PlayableEvent event = new PlayableEvent(tournament, field.get(playerIndex), playerIndex, course,
                TournamentWeather.calm(), WORLD, SEASON, TOURN, true);
        event.simRound();
        assertThat(event.beginNextRound(new PlayableEvent.ReviewIdentity(TOURN, 1)))
                .isEqualTo(PlayableEvent.BeginResult.BEGUN);
        event.simRound();
        assertThat(event.playerMadeCut()).isFalse();
        assertThat(event.phase()).isEqualTo(PlayableEvent.Phase.DONE);
        assertThat(event.reviewIdentity()).isNull();
        assertThat(event.playerRounds()).hasSize(2);
    }

    @Test
    void aFullySimmedPlayerEventMatchesAutomaticResolution() {
        Course course = course();
        List<ProfessionalGolfer> field = field();
        TournamentWeather weather = TournamentWeather.calm();
        TournamentDefinition def = def(course);

        // The player is exercised at several field indices so both made-cut and missed-cut paths are covered.
        for (int k : new int[] {0, 5, 11, 15}) {
            TournamentResult expected = confirmed(def, weather, field).playToCompletion();

            Tournament interactive = confirmed(def, weather, field);
            interactive.designateInteractiveCompetitor(k);
            PlayableEvent event =
                    new PlayableEvent(interactive, field.get(k), k, course, weather, WORLD, SEASON, TOURN);
            event.simEvent();

            assertThat(event.isComplete()).as("event complete for k=%d", k).isTrue();
            assertSameResult(expected, event.result());
        }
    }

    @Test
    void aFullySimmedPlayerEventMatchesAutomaticResolutionUnderANonNeutralSetup() {
        Course course = course();
        List<ProfessionalGolfer> field = field();
        TournamentWeather weather = TournamentWeather.calm();
        TournamentDefinition def = def(course);
        CourseSetup setup = new CourseSetup(1.4, 1.25, 0.72); // tucked pins, windier, tighter — clearly non-neutral

        int k = 5;
        TournamentResult expected = confirmed(def, weather, setup, field).playToCompletion();

        Tournament interactive = confirmed(def, weather, setup, field);
        interactive.designateInteractiveCompetitor(k);
        PlayableEvent event = new PlayableEvent(interactive, field.get(k), k, course, weather, WORLD, SEASON, TOURN);
        event.simEvent();

        assertThat(event.isComplete()).isTrue();
        assertSameResult(expected, event.result()); // the setup applies identically on both paths
    }

    @Test
    void theEventAdvancesRoundByRoundAndCountsTheCut() {
        Course course = course();
        List<ProfessionalGolfer> field = field();
        TournamentWeather weather = TournamentWeather.calm();
        int k = 2;

        Tournament interactive = confirmed(def(course), weather, field);
        interactive.designateInteractiveCompetitor(k);
        PlayableEvent event = new PlayableEvent(interactive, field.get(k), k, course, weather, WORLD, SEASON, TOURN);
        assertThat(event.puttingPolicy()).isEqualTo(PuttingPolicy.LEGACY);

        // Play the first two rounds hole-by-hole via sims, then let the cut apply.
        assertThat(event.currentRoundNumber()).isEqualTo(1);
        event.simRound();
        assertThat(event.currentRoundNumber()).isEqualTo(2);
        event.simRound();
        // After round two the cut has been evaluated; playerMadeCut is now meaningful and the event continues.
        boolean madeCut = event.playerMadeCut();
        event.simEvent();
        assertThat(event.isComplete()).isTrue();

        // If the player made the cut they appear as an active (non-cut) finisher; the result is well-formed.
        TournamentResult.Finish playerFinish = event.result().finishingOrder().stream()
                .filter(f -> f.golfer().player().id().equals(field.get(k).player().id()))
                .findFirst().orElseThrow();
        assertThat(playerFinish.madeCut()).isEqualTo(madeCut);
    }

    @Test
    void handPlayingAShotResolvesThroughTheEngineAndAdvancesTheSituation() {
        Course course = course();
        List<ProfessionalGolfer> field = field();
        TournamentWeather weather = TournamentWeather.calm();
        int k = 1;

        Tournament interactive = confirmed(def(course), weather, field);
        interactive.designateInteractiveCompetitor(k);
        PlayableEvent event = new PlayableEvent(interactive, field.get(k), k, course, weather, WORLD, SEASON, TOURN);

        ShotSituation first = event.situation();
        assertThat(first.holeNumber()).isEqualTo(1);
        assertThat(first.shotNumber()).isEqualTo(1);

        // Play one shot by hand (sim policy's own decision), then finish the event.
        event.simShot();
        event.simEvent();
        assertThat(event.isComplete()).isTrue();
        assertThat(event.result().finishingOrder()).hasSize(FIELD_SIZE);
    }

    @Test
    void physicalPolicyIsSharedByPlayerAndSimulatedFieldAndRejectsLegacyPutt() {
        Course course = course();
        List<ProfessionalGolfer> field = field();
        TournamentWeather weather = TournamentWeather.calm();
        TournamentDefinition physical = new TournamentDefinition("Physical Event", course, Tier.STANDARD,
                EventPrestige.REGULAR, new EntryRequirements(FIELD_SIZE, true), PrizeStructure.standard(),
                TournamentFormat.standard(), LocalDate.of(2026, 6, 1), WORLD, SEASON, TOURN,
                PinPlacementVersion.V5_EFFECTIVE_GREEN, PuttingPolicy.PHYSICAL_V1);
        Tournament tournament = confirmed(physical, weather, field);
        tournament.designateInteractiveCompetitor(0);
        PlayableEvent event = new PlayableEvent(tournament, field.getFirst(), 0, course, weather,
                WORLD, SEASON, TOURN);

        assertThat(event.puttingPolicy()).isEqualTo(PuttingPolicy.PHYSICAL_V1);
        assertThat(event.currentEffectiveGeometry()).isSameAs(tournament.holeModel(1, 1).geometry());
        assertThat(event.cupAt(1)).isEqualTo(tournament.holeModel(1, 1).cupPosition());
        assertThat(event.greenSurfaceAt(1)).isSameAs(tournament.holeModel(1, 1).greenSurface());
        assertThatThrownBy(() -> event.playPutt(new PuttIntent(), event.situation().shotRevision()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("legacy putting is unavailable");
        event.simEvent();
        assertThat(event.isComplete()).isTrue();
        assertSameResult(confirmed(physical, weather, field).playToCompletion(), event.result());
    }
}
