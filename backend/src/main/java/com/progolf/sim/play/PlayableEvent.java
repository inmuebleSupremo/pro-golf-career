package com.progolf.sim.play;

import com.progolf.sim.core.SeedCoordinate;
import com.progolf.sim.core.SeasonProfile;
import com.progolf.sim.course.Course;
import com.progolf.sim.course.CourseGeometry;
import com.progolf.sim.course.CourseSetup;
import com.progolf.sim.course.EnvironmentClassification;
import com.progolf.sim.course.GeneratedHole;
import com.progolf.sim.course.PinPosition;
import com.progolf.sim.course.PinPlacementVersion;
import com.progolf.sim.putt.PhysicalPuttIntent;
import com.progolf.sim.putt.PuttingPolicy;
import com.progolf.sim.course.GreenSurface;
import com.progolf.sim.putt.PuttingPolicy;
import com.progolf.sim.player.DecisionPolicy;
import com.progolf.sim.player.ProfessionalGolfer;
import com.progolf.sim.shot.Environment;
import com.progolf.sim.shot.WindVector;
import com.progolf.sim.shot.BallState;
import com.progolf.sim.shot.HoleModel;
import com.progolf.sim.shot.ShotDecision;
import com.progolf.sim.shot.BallStrikeIntent;
import com.progolf.sim.shot.PuttIntent;
import com.progolf.sim.shot.ShotOutcome;
import com.progolf.sim.shot.Strategy;
import com.progolf.sim.tournament.LeaderboardEntry;
import com.progolf.sim.tournament.Tournament;
import com.progolf.sim.tournament.TournamentDefinition;
import com.progolf.sim.tournament.TournamentResult;
import com.progolf.sim.weather.PlayingConditions;
import com.progolf.sim.weather.TournamentWeather;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * The player's live tournament played interactively (spec: playable-event). It drives a real
 * {@link Tournament} for the whole field with the player designated as its one interactive competitor:
 * round by round the player plays (or sims) their golfer's round through a {@link PlayableRound} while
 * every other competitor is resolved automatically by the shared engine, and any sudden-death playoff is
 * played interactively through a {@link PlayableHole}. The cut, leaderboard, playoff, and completion are
 * all owned by the Tournament, so nothing about the competition rules is re-implemented here.
 *
 * <p>Fidelity: the player's per-round base seed and the playoff-hole seed match the automatic path exactly,
 * so a fully-simmed event ({@link #simEvent}) reproduces the automatic tournament result bit-for-bit.
 * Always skippable at shot / hole / round / event granularity.
 */
public final class PlayableEvent {

    public enum Phase { ROUND, REVIEW, PLAYOFF, DONE }

    /** Identifies one completed regulation round of one scheduled event occurrence. */
    public record ReviewIdentity(long tournamentId, int completedRound) {}

    /** One coherent read for response reconciliation across a concurrent Begin request. */
    public record ProgressStatus(Phase phase, int roundNumber, ReviewIdentity reviewIdentity) {}

    /** Completed player evidence only; an active shot or next-round object is never saved. */
    public record ReviewSnapshot(ReviewIdentity identity, List<PlayerRoundRecord> playerRounds) {
        public ReviewSnapshot {
            playerRounds = List.copyOf(playerRounds);
        }
    }

    public record ReviewView(ReviewIdentity identity, TournamentDefinition definition,
                             List<PlayerRoundRecord> playerRounds, List<LeaderboardEntry> leaderboard,
                             Tournament.CutStatus cutStatus, String playerGolferId) {
        public ReviewView {
            playerRounds = List.copyOf(playerRounds);
            leaderboard = List.copyOf(leaderboard);
        }
    }

    public enum BeginResult { BEGUN, ALREADY_BEGUN, STALE }

    private final Tournament tournament;
    private final ProfessionalGolfer player;
    private final int playerFieldIndex;
    private final Course course;
    private final TournamentWeather weather;
    private final long worldSeed;
    private final int season;
    private final long tournamentId;
    private final Strategy simStrategy;
    private final double exposure;
    private final CourseSetup setup;
    private final PinPlacementVersion pinPlacementVersion;
    private final PuttingPolicy puttingPolicy;
    // Transitional integration gate: World keeps its existing route until review saving and UI are ready.
    private final boolean roundReviewEnabled;

    private volatile Phase phase;
    private int currentRoundNo;
    private PlayableRound currentRound;
    private PlayableHole currentPlayoffHole;
    private final List<PlayerRoundRecord> playerRounds = new ArrayList<>();
    private boolean hadPlayoff;
    private volatile ReviewIdentity pendingReview;
    private volatile ReviewIdentity lastConsumedReview;

    /**
     * Creates an interactive event over a confirmed Tournament in which the player has been designated the
     * interactive competitor at {@code playerFieldIndex}. The seed context and sim strategy must match the
     * automatic path so a simmed event is byte-identical to automatic resolution; the caller (World)
     * supplies the same values it would use to auto-resolve the event.
     */
    public PlayableEvent(Tournament tournament, ProfessionalGolfer player, int playerFieldIndex,
                         Course course, TournamentWeather weather, long worldSeed, int season, long tournamentId) {
        this(tournament, player, playerFieldIndex, course, weather, worldSeed, season, tournamentId, false);
    }

    /** Enables the review milestone for a caller prepared to present and persist it safely. */
    public PlayableEvent(Tournament tournament, ProfessionalGolfer player, int playerFieldIndex,
                         Course course, TournamentWeather weather, long worldSeed, int season, long tournamentId,
                         boolean roundReviewEnabled) {
        this(tournament, player, playerFieldIndex, course, weather, worldSeed, season, tournamentId,
                roundReviewEnabled, true);
    }

    private PlayableEvent(Tournament tournament, ProfessionalGolfer player, int playerFieldIndex,
                          Course course, TournamentWeather weather, long worldSeed, int season, long tournamentId,
                          boolean roundReviewEnabled, boolean startFirstRound) {
        this.tournament = Objects.requireNonNull(tournament, "tournament");
        this.player = Objects.requireNonNull(player, "player");
        this.playerFieldIndex = playerFieldIndex;
        this.course = Objects.requireNonNull(course, "course");
        this.weather = Objects.requireNonNull(weather, "weather");
        this.worldSeed = worldSeed;
        this.season = season;
        this.tournamentId = tournamentId;
        this.roundReviewEnabled = roundReviewEnabled;
        // The exact strategy the automatic path would use for this golfer, so a simmed round matches it.
        this.simStrategy = player.policy().map(DecisionPolicy::defaultStrategy).orElse(Strategy.BALANCED);
        // The event's course setup (from the tournament) scales pins/width via holeModel and wind via exposure,
        // identically to the automatic path, so a simmed event matches the auto result (spec: course-setup).
        this.setup = tournament.setup();
        this.pinPlacementVersion = tournament.definition().pinPlacementVersion();
        this.puttingPolicy = tournament.definition().puttingPolicy();
        this.exposure = course.identity().classification().exposure() * setup.windScale();
        if (startFirstRound) beginRound(1);
    }

    public static PlayableEvent restoreReview(Tournament tournament, ProfessionalGolfer player, int playerFieldIndex,
                                              Course course, TournamentWeather weather, long worldSeed, int season,
                                              long tournamentId, ReviewSnapshot snapshot) {
        Objects.requireNonNull(snapshot, "snapshot");
        if (snapshot.identity() == null || snapshot.identity().tournamentId() != tournamentId
                || snapshot.playerRounds().size() != snapshot.identity().completedRound()) {
            throw new IllegalArgumentException("invalid player review identity or history");
        }
        tournament.reviewSnapshot(snapshot.identity().completedRound()); // validates restored lifecycle
        var field = tournament.field();
        if (playerFieldIndex < 0 || playerFieldIndex >= field.size()
                || !field.get(playerFieldIndex).playerId().equals(player.player().id())) {
            throw new IllegalArgumentException("review player field index mismatch");
        }
        var savedStanding = tournament.reviewSnapshot(snapshot.identity().completedRound())
                .standings().get(playerFieldIndex);
        for (int i = 0; i < snapshot.playerRounds().size(); i++) {
            PlayerRoundRecord round = snapshot.playerRounds().get(i);
            if (round == null || round.roundNumber() != i + 1 || round.holes().size() != 18
                    || round.scoreVsPar() != savedStanding.roundScores().get(i)
                    || !round.conditions().equals(weather.conditionsForRound(i + 1))) {
                throw new IllegalArgumentException("completed player round mismatch");
            }
            for (int hole = 0; hole < 18; hole++) {
                if (round.holes().get(hole).holeNumber() != hole + 1
                        || round.holes().get(hole).par() != course.holes().get(hole).par()) {
                    throw new IllegalArgumentException("completed player hole mismatch");
                }
            }
        }
        PlayerRoundRecord latest = snapshot.playerRounds().getLast();
        List<LeaderboardEntry> board = tournament.leaderboard();
        LeaderboardEntry playerRow = board.stream().filter(row -> row.golfer().player().id()
                .equals(player.player().id())).findFirst().orElseThrow();
        int capturedLeaderScore = board.stream().mapToInt(LeaderboardEntry::score).min().orElseThrow();
        if (latest.positionAfter() != playerRow.position()
                || latest.strokesBehindAfter() != playerRow.score() - capturedLeaderScore) {
            throw new IllegalArgumentException("review standing evidence mismatch");
        }
        PlayableEvent event = new PlayableEvent(tournament, player, playerFieldIndex, course, weather,
                worldSeed, season, tournamentId, true, false);
        event.playerRounds.addAll(snapshot.playerRounds());
        event.currentRoundNo = snapshot.identity().completedRound();
        event.pendingReview = snapshot.identity();
        event.phase = Phase.REVIEW;
        return event;
    }

    public synchronized ReviewSnapshot reviewSnapshot() {
        if (phase != Phase.REVIEW) throw new IllegalStateException("no review checkpoint is pending");
        return new ReviewSnapshot(pendingReview, playerRounds);
    }

    public synchronized ReviewView reviewView() {
        if (phase != Phase.REVIEW) return null;
        return new ReviewView(pendingReview, tournament.definition(), playerRounds,
                tournament.leaderboard(), tournament.interactiveCutStatus(), player.player().id());
    }

    public TournamentDefinition definition() {
        return tournament.definition();
    }

    public Tournament.CutStatus cutStatus() {
        return tournament.interactiveCutStatus();
    }

    // --- Player interaction (delegates to the current interactive unit) ---

    /** The situation for the current shot (round or playoff hole). */
    public ShotSituation situation() {
        requireActive();
        return phase == Phase.PLAYOFF ? currentPlayoffHole.situation() : currentRound.situation();
    }

    // --- Presentation geometry (spec: web-hole-visualization): the hole being played, for rendering ---

    /** The generated geometry of the hole the player is currently on. */
    public GeneratedHole currentHole() {
        return holeGeometry(situation().holeNumber());
    }

    /**
     * The canonical terrain currently used by the resolver. Unlike {@link #currentHole()}, this includes
     * the active event setup's width variant and is the geometry presentation must project.
     */
    public CourseGeometry currentEffectiveGeometry() {
        requireActive();
        return switch (phase) {
            case ROUND -> currentRound.currentHoleModel().geometry();
            case PLAYOFF -> currentPlayoffHole.model().geometry();
            case REVIEW -> throw new IllegalStateException("a completed round is awaiting review");
            case DONE -> throw new IllegalStateException("the event is complete");
        };
    }

    /**
     * The active pin for the hole the player is currently on, under this event's setup — the exact pin the
     * played {@link com.progolf.sim.shot.HoleModel} carries, so a rendered flag matches the resolved shot.
     */
    public PinPosition currentPin() {
        return pinAt(situation().holeNumber());
    }

    /** The legal current ball state for presentation/API projection. */
    public BallState currentBallState() {
        requireActive();
        if (phase == Phase.PLAYOFF) {
            return currentPlayoffHole.ballState();
        }
        return currentRound.ballState();
    }

    /** The generated geometry of hole {@code holeNumber} (1..18) on this event's course. */
    public GeneratedHole holeGeometry(int holeNumber) {
        return course.holes().get(holeNumber - 1);
    }

    /**
     * The setup-specific canonical terrain for a hole in the active round/playoff, suitable for current-hole
     * projection or prefetch. The active hole returns the exact model instance used by resolution; another
     * hole uses the same tournament-owned round-hole model as the field.
     */
    public CourseGeometry effectiveGeometry(int holeNumber) {
        requireActive();
        if (holeNumber < 1 || holeNumber > 18) {
            throw new IllegalArgumentException("hole number must be 1..18: " + holeNumber);
        }
        if (phase == Phase.ROUND && holeNumber == currentRound.currentHole()) {
            return currentEffectiveGeometry();
        }
        if (phase == Phase.PLAYOFF && holeNumber == currentPlayoffHole.situation().holeNumber()) {
            return currentEffectiveGeometry();
        }
        return tournament.holeModel(holeNumber, currentPinRound()).geometry();
    }

    /** The active pin for hole {@code holeNumber} in the round currently in progress, under this event's setup. */
    public PinPosition pinAt(int holeNumber) {
        return holeGeometry(holeNumber).pinPlacementFor(currentPinRound(), setup, pinPlacementVersion).pin();
    }

    /** The authoritative V5/legacy cup coordinate used by resolution and presentation for a hole. */
    public com.progolf.sim.course.Position2d cupAt(int holeNumber) {
        return tournament.holeModel(holeNumber, currentPinRound()).cupPosition();
    }

    /** The policy pinned to this event; it never changes once interactive play begins. */
    public PuttingPolicy puttingPolicy() {
        return puttingPolicy;
    }

    /** The same reconstructed height field used by physical resolution, exposed only for a physical event. */
    public GreenSurface greenSurfaceAt(int holeNumber) {
        return tournament.holeModel(holeNumber, currentPinRound()).greenSurface();
    }

    /** The host course's environment classification (biome), for presentation styling. */
    public EnvironmentClassification classification() {
        return course.identity().classification();
    }

    /**
     * The resolver-effective signed wind flow for a hole in the active round. This retains the established
     * synthetic per-hole orientation mapping; it is a canonical local flow, not a geographic bearing.
     */
    public WindVector effectiveWindForHole(int holeNumber) {
        if (holeNumber < 1 || holeNumber > 18) {
            throw new IllegalArgumentException("hole number must be 1..18: " + holeNumber);
        }
        return weather.conditionsForRound(currentPinRound()).environmentForHole(holeNumber, exposure).wind();
    }

    /** The round whose pin is live — the playoff round during a playoff, otherwise the round in play. */
    private int currentPinRound() {
        return phase == Phase.PLAYOFF ? (int) tournament.playoffRound() : currentRoundNo;
    }

    /** Plays the current shot with the human's decision. */
    public synchronized ShotOutcome playShot(ShotDecision decision) {
        requireActive();
        ShotOutcome outcome = phase == Phase.PLAYOFF
                ? currentPlayoffHole.playShot(decision)
                : currentRound.playShot(decision);
        syncProgress();
        return outcome;
    }

    /** Public human-play seam: both round and playoff consume the same spatial intent. */
    public synchronized ShotOutcome playShot(BallStrikeIntent intent) {
        requireActive();
        ShotOutcome outcome = phase == Phase.PLAYOFF ? currentPlayoffHole.playShot(intent) : currentRound.playShot(intent);
        syncProgress();
        return outcome;
    }

    /** Checks the snapshot revision while holding the event lock, preventing stale browser actions. */
    public synchronized ShotSubmission playShot(BallStrikeIntent intent, String expectedRevision) {
        requireActive();
        if (!situation().shotRevision().equals(expectedRevision)) return ShotSubmission.staleResult();
        return ShotSubmission.resolved(playShot(intent));
    }

    /** Checks revision and resolves the existing dedicated putting route. */
    public synchronized ShotSubmission playPutt(PuttIntent intent, String expectedRevision) {
        requireActive();
        if (puttingPolicy.usesPhysicalPutting()) {
            throw new IllegalStateException("legacy putting is unavailable in physical events");
        }
        if (!situation().shotRevision().equals(expectedRevision)) return ShotSubmission.staleResult();
        ShotOutcome outcome = phase == Phase.PLAYOFF ? currentPlayoffHole.playPutt(intent) : currentRound.playPutt(intent);
        syncProgress();
        return ShotSubmission.resolved(outcome);
    }

    /** Physical line-and-pace putting seam for an active event. */
    public synchronized ShotSubmission playPhysicalPutt(PhysicalPuttIntent intent, String expectedRevision) {
        requireActive();
        if (!situation().shotRevision().equals(expectedRevision)) return ShotSubmission.staleResult();
        ShotOutcome outcome = phase == Phase.PLAYOFF ? currentPlayoffHole.playPhysicalPutt(intent)
                : currentRound.playPhysicalPutt(intent);
        syncProgress();
        return ShotSubmission.resolved(outcome);
    }

    /** Sims the current shot with the automatic policy. */
    public synchronized ShotOutcome simShot() {
        requireActive();
        ShotOutcome outcome = phase == Phase.PLAYOFF ? currentPlayoffHole.simShot() : currentRound.simShot();
        syncProgress();
        return outcome;
    }

    /** Sims the rest of the current hole. */
    public synchronized void simHole() {
        requireActive();
        if (phase == Phase.PLAYOFF) {
            currentPlayoffHole.simHole();
        } else {
            currentRound.simHole();
        }
        syncProgress();
    }

    /** Sims the rest of the current round (or, in a playoff, the current playoff hole). */
    public synchronized void simRound() {
        requireActive();
        if (phase == Phase.PLAYOFF) {
            currentPlayoffHole.simHole();
        } else {
            currentRound.simRound();
        }
        syncProgress();
    }

    /** Sims the remainder of the event — all remaining rounds and any playoff — to completion. */
    public synchronized void simEvent() {
        SeasonProfile.time(SeasonProfile.Metric.EVENT_PLAY, () -> {
            while (phase != Phase.DONE) {
                if (phase == Phase.REVIEW) {
                    beginReviewedRound();
                    continue;
                }
                if (phase == Phase.PLAYOFF) {
                    currentPlayoffHole.simHole();
                } else {
                    currentRound.simRound();
                }
                syncProgress();
            }
        });
    }

    // --- Status ---

    /** Whether the whole event (including any playoff) has finished. */
    public boolean isComplete() {
        return phase == Phase.DONE;
    }

    public synchronized Phase phase() {
        return phase;
    }

    /** Null unless the completed-round review is the authoritative current phase. */
    public synchronized ReviewIdentity reviewIdentity() {
        return pendingReview;
    }

    public synchronized ProgressStatus progressStatus() {
        return new ProgressStatus(phase, currentRoundNo, pendingReview);
    }

    /** An exact repeat is harmless; a different or obsolete identity cannot advance play. */
    public synchronized BeginResult beginNextRound(ReviewIdentity expected) {
        Objects.requireNonNull(expected, "expected");
        if (phase == Phase.REVIEW && expected.equals(pendingReview)) {
            beginReviewedRound();
            return BeginResult.BEGUN;
        }
        if (phase != Phase.REVIEW && expected.equals(lastConsumedReview)) {
            return BeginResult.ALREADY_BEGUN;
        }
        return BeginResult.STALE;
    }

    private void beginReviewedRound() {
        ReviewIdentity identity = pendingReview;
        if (phase != Phase.REVIEW || identity == null) {
            throw new IllegalStateException("no completed round is awaiting review");
        }
        beginRound(identity.completedRound() + 1);
        pendingReview = null;
        lastConsumedReview = identity;
    }

    /** The round the player is currently playing (1-4); meaningful only during round play. */
    public int currentRoundNumber() {
        return currentRoundNo;
    }

    /** Whether the player is currently in a sudden-death playoff. */
    public boolean inPlayoff() {
        return phase == Phase.PLAYOFF;
    }

    /**
     * The situational pressure in [0,1] the player currently feels — the identical value the shot model
     * consumes this round (specs: shot-resolution pressure): computed from the pre-round standings for the
     * round in progress, peak during a sudden-death playoff, and zero once the event is done. Exposed so the
     * play surface can show the player WHY the closing rounds bite and that COMPOSURE resists it.
     */
    public double currentPressure() {
        return switch (phase) {
            case ROUND -> tournament.pressureFor(playerFieldIndex, currentRoundNo);
            case PLAYOFF -> tournament.playoffPressure();
            case REVIEW -> 0.0;
            case DONE -> 0.0;
        };
    }

    /** Whether the player made the cut (valid once the second round and cut have been played). */
    public boolean playerMadeCut() {
        return tournament.interactiveCompetitorMadeCut();
    }

    /** The live field leaderboard (the player's standing among the whole field). */
    public List<LeaderboardEntry> leaderboard() {
        return tournament.leaderboard();
    }

    /**
     * The player's current-round scorecard, or {@code null} when no round is in progress (during a playoff
     * or once the event is done — the round-by-round detail only exists while a round is being played).
     */
    public RoundScorecard currentScorecard() {
        if (phase != Phase.ROUND) {
            return null;
        }
        return new RoundScorecard(currentRoundNo, currentRound.currentHole(),
                currentRound.scoreVsPar(), currentRound.totalStrokes(), currentRound.completedHoles());
    }

    /** The completed tournament result (available once the event is complete). */
    public TournamentResult result() {
        if (phase != Phase.DONE) {
            throw new IllegalStateException("the event is not complete");
        }
        return tournament.result();
    }

    // --- Orchestration ---

    /** Called after every resolved shot: when the current interactive unit finishes, advances the event. */
    private void syncProgress() {
        if (phase == Phase.ROUND && currentRound.isComplete()) {
            finishRound();
        } else if (phase == Phase.PLAYOFF && currentPlayoffHole.isComplete()) {
            finishPlayoffHole();
        }
    }

    private void beginRound(int roundNo) {
        this.currentRoundNo = roundNo;
        PlayingConditions conditions = weather.conditionsForRound(roundNo);
        List<HoleToPlay> holes = new ArrayList<>(18);
        for (int hole = 1; hole <= 18; hole++) {
            HoleModel model = tournament.holeModel(hole, roundNo);
            int par = course.holes().get(hole - 1).par();
            Environment env = conditions.environmentForHole(hole, exposure);
            holes.add(new HoleToPlay(model, par, env));
        }
        SeedCoordinate base = new SeedCoordinate(worldSeed, season, tournamentId, roundNo, playerFieldIndex, 0, 0);
        // The player feels the same situational pressure and scoreboard-bent strategy the auto path would
        // compute for them this round (specs: shot-resolution pressure, tournament-play), read from the
        // pre-round standings — preserving simmed==auto fidelity.
        var playerState = player.player().toTournamentGolferState(tournament.pressureFor(playerFieldIndex, roundNo));
        Strategy roundStrategy = tournament.roundStrategyFor(playerFieldIndex, roundNo);
        this.currentRound = new PlayableRound(player.player().attributes(), playerState, holes, base, roundStrategy,
                player.player().handedness());
        this.phase = Phase.ROUND;
    }

    /** The player's round is complete: lock its score into the Tournament and advance the field. */
    private void finishRound() {
        int roundNo = currentRoundNo;
        tournament.submitInteractiveRoundScore(roundNo, currentRound.scoreVsPar());
        tournament.addInteractiveRoundStats(currentRound.shotStats()); // capture the player's shot stats too
        tournament.advance(); // plays this round for the AI field, using the submitted player score
        capturePlayerRound(roundNo); // retain the player's round + standings for achievement detection
        switch (roundNo) {
            case 1 -> reviewOrBeginRound(1);
            case 2 -> {
                tournament.advance(); // evaluate the cut over the combined field
                if (tournament.interactiveCompetitorMadeCut()) {
                    reviewOrBeginRound(2);
                } else {
                    // Player missed the cut: they do not play the final rounds; the field finishes normally.
                    tournament.advance(); // round 3 (player's standing skipped)
                    tournament.advance(); // round 4
                    finishFieldPlayOrPlayoff();
                }
            }
            case 3 -> reviewOrBeginRound(3);
            case 4 -> finishFieldPlayOrPlayoff();
            default -> throw new IllegalStateException("unexpected round " + roundNo);
        }
    }

    private void reviewOrBeginRound(int completedRound) {
        if (roundReviewEnabled) {
            pendingReview = new ReviewIdentity(tournamentId, completedRound);
            phase = Phase.REVIEW;
        } else {
            beginRound(completedRound + 1);
        }
    }

    /**
     * Records the just-finished round for achievement detection (spec: career-achievements): its shot detail,
     * its conditions, and the player's standing once the whole field has played the round. Called after the
     * field advance for the round, while {@link #currentRound} still holds the finished round.
     */
    private void capturePlayerRound(int roundNo) {
        String playerId = player.player().id();
        int position = 0;
        int playerScore = 0;
        int leaderScore = Integer.MAX_VALUE;
        for (LeaderboardEntry e : tournament.leaderboard()) {
            leaderScore = Math.min(leaderScore, e.score());
            if (e.golfer().player().id().equals(playerId)) {
                position = e.position();
                playerScore = e.score();
            }
        }
        int behind = position == 0 ? 0 : playerScore - leaderScore;
        playerRounds.add(new PlayerRoundRecord(roundNo, currentRound.playedHoles(),
                weather.conditionsForRound(roundNo), position, behind));
    }

    // --- Achievement inputs (spec: career-achievements): the player's captured play, read once complete ---

    /** The player's completed rounds with shot detail, conditions, and standings (in round order). */
    public List<PlayerRoundRecord> playerRounds() {
        return List.copyOf(playerRounds);
    }

    /** Whether the player won this event in a sudden-death playoff (a playoff occurred and the player won it). */
    public boolean wonViaPlayoff() {
        return hadPlayoff && phase == Phase.DONE
                && result().winner().player().id().equals(player.player().id());
    }

    /** The player's settled playoff outcome, inferred from their recorded final-round lead and actual winner. */
    public synchronized String playerPlayoffOutcome() {
        if (phase != Phase.DONE || !hadPlayoff || playerRounds.isEmpty()) return "NONE";
        PlayerRoundRecord finalRound = playerRounds.getLast();
        if (finalRound.roundNumber() != definition().format().rounds() || !finalRound.led()) return "NONE";
        return wonViaPlayoff() ? "WON" : "LOST";
    }

    /** After the final round: either the event is done, or the player is drawn into an interactive playoff. */
    private void finishFieldPlayOrPlayoff() {
        tournament.advance(); // ROUND_4 -> PLAYOFF or COMPLETED
        if (tournament.isPlayoff()) {
            hadPlayoff = true; // the event was decided in sudden death (spec: career-achievements)
            tournament.beginInteractivePlayoff();
            setupPlayoffHoleOrFinish();
        } else {
            phase = Phase.DONE;
        }
    }

    /** Sets up the next interactive playoff hole for the player, or finishes if the playoff is resolved. */
    private void setupPlayoffHoleOrFinish() {
        if (!tournament.isPlayoff()) {
            phase = Phase.DONE;
            currentPlayoffHole = null;
            return;
        }
        if (playerInPlayoff()) {
            int holeNumber = tournament.playoffHoleNumber();
            long playoffRound = tournament.playoffRound();
            HoleModel model = tournament.holeModel(holeNumber, (int) playoffRound);
            int par = course.holes().get(holeNumber - 1).par();
            Environment env = weather.conditionsForRound((int) playoffRound).environmentForHole(holeNumber, exposure);
            SeedCoordinate coord =
                    new SeedCoordinate(worldSeed, season, tournamentId, playoffRound, playerFieldIndex, holeNumber, 0);
            // A sudden-death playoff is peak pressure, identical to the auto path's playoff resolution.
            var playoffState = player.player().toTournamentGolferState(tournament.playoffPressure());
            currentPlayoffHole = new PlayableHole(holeNumber, par, player.player().attributes(), playoffState,
                    model, env, coord, simStrategy);
            phase = Phase.PLAYOFF;
        } else {
            // Player is not (or no longer) tied for the lead: auto-resolve the rest of the playoff.
            while (tournament.isPlayoff()) {
                tournament.advancePlayoffHole(null);
            }
            phase = Phase.DONE;
            currentPlayoffHole = null;
        }
    }

    /** The player's interactive playoff hole is complete: feed its strokes and advance the playoff. */
    private void finishPlayoffHole() {
        tournament.advancePlayoffHole(currentPlayoffHole.strokes());
        setupPlayoffHoleOrFinish();
    }

    private boolean playerInPlayoff() {
        String playerId = player.player().id();
        return tournament.playoffContenders().stream()
                .anyMatch(g -> g.player().id().equals(playerId));
    }

    private void requireActive() {
        if (phase == Phase.REVIEW) {
            throw new IllegalStateException("a completed round is awaiting review");
        }
        if (phase == Phase.DONE) {
            throw new IllegalStateException("the event is complete");
        }
    }
}
