package com.progolf.app.world;

import com.progolf.app.api.dto.AttributeValueDto;
import com.progolf.app.api.dto.AttributePurchaseOptionDto;
import com.progolf.sim.achievement.Achievement;
import com.progolf.app.api.dto.CalendarEntryDto;
import com.progolf.app.api.dto.CareerInboxDto;
import com.progolf.app.api.dto.CareerInboxItemDto;
import com.progolf.app.api.dto.CareerInboxKind;
import com.progolf.app.api.dto.CareerPreparationDto;
import com.progolf.app.api.dto.CareerPreparationResultDto;
import com.progolf.app.api.dto.CareerRecordsDto;
import com.progolf.app.api.dto.CurrentEventDto;
import com.progolf.app.api.dto.DevelopmentDeltaDto;
import com.progolf.app.api.dto.PlayerDevelopmentDto;
import com.progolf.app.api.dto.EventResultDto;
import com.progolf.app.api.dto.FinisherDto;
import com.progolf.app.api.dto.HallOfFameDto;
import com.progolf.app.api.dto.InjuryDto;
import com.progolf.app.api.dto.PlayerFitnessDto;
import com.progolf.app.api.dto.PlayerProfileDto;
import com.progolf.app.api.dto.ActiveSponsorshipDto;
import com.progolf.app.api.dto.EquipmentDealDto;
import com.progolf.app.api.dto.EquipmentItemDto;
import com.progolf.app.api.dto.SponsorshipStatusDto;
import com.progolf.app.api.dto.NewsItemDto;
import com.progolf.app.api.dto.RankingRowDto;
import com.progolf.app.api.dto.RecordDto;
import com.progolf.app.api.dto.SeasonReviewDto;
import com.progolf.app.api.dto.SeasonStatDto;
import com.progolf.app.api.dto.WorldStatusDto;
import com.progolf.app.api.dto.RoundReviewDto;
import com.progolf.app.api.dto.FinishedEventDto;
import com.progolf.app.api.dto.PinPlacementStatusDto;
import com.progolf.app.persistence.SaveConflictException;
import com.progolf.app.persistence.SaveNotFoundException;
import com.progolf.app.persistence.SaveGame;
import com.progolf.app.persistence.SaveGameStore;
import com.progolf.app.persistence.SaveMetadata;
import com.progolf.app.persistence.SaveNotFoundException;
import com.progolf.app.persistence.VersionedSave;
import com.progolf.sim.course.CourseGenConstants;
import com.progolf.sim.career.Career;
import com.progolf.sim.career.CareerEventRecord;
import com.progolf.sim.career.CareerStatistics;
import com.progolf.sim.career.HallOfFameInduction;
import com.progolf.sim.control.CareerGoal;
import com.progolf.sim.core.Attribute;
import com.progolf.sim.core.Attributes;
import com.progolf.sim.core.SeasonProfile;
import com.progolf.sim.economy.FinancialAccount;
import com.progolf.sim.economy.SponsorshipOffer;
import com.progolf.sim.equipment.EquipmentCategory;
import com.progolf.sim.equipment.EquipmentCharacteristics;
import com.progolf.sim.equipment.EquipmentDeal;
import com.progolf.sim.equipment.EquipmentFit;
import com.progolf.sim.equipment.EquipmentItem;
import com.progolf.sim.media.NewsEvent;
import com.progolf.app.api.ApiMapper;
import com.progolf.app.api.dto.PlayingHoleDto;
import com.progolf.sim.course.GeneratedHole;
import com.progolf.sim.course.PinPosition;
import com.progolf.sim.play.PlayableEvent;
import com.progolf.sim.play.RoundScorecard;
import com.progolf.sim.play.ShotSituation;
import com.progolf.sim.player.Archetype;
import com.progolf.sim.player.Identity;
import com.progolf.sim.player.Nationality;
import com.progolf.sim.population.StartingBackground;
import com.progolf.sim.progression.ProgressionConstants;
import com.progolf.sim.progression.PreparationFocus;
import com.progolf.sim.progression.PlayableTrainingSession;
import com.progolf.sim.ranking.RankingSnapshot;
import com.progolf.sim.ranking.RankingStanding;
import com.progolf.sim.shot.ShotDecision;
import com.progolf.sim.shot.BallStrikeIntent;
import com.progolf.sim.shot.PuttIntent;
import com.progolf.sim.putt.PhysicalPuttIntent;
import com.progolf.sim.putt.PuttingPolicy;
import com.progolf.sim.play.ShotSubmission;
import com.progolf.sim.practice.PracticeRange;
import com.progolf.sim.practice.PracticePuttingGreen;
import com.progolf.sim.shot.ShotOutcome;
import com.progolf.sim.staff.StaffMember;
import com.progolf.sim.staff.StaffRole;
import com.progolf.sim.statistics.SeasonStatistics;
import com.progolf.sim.statistics.StatLine;
import com.progolf.sim.tournament.LeaderboardEntry;
import com.progolf.sim.tournament.TournamentResult;
import com.progolf.sim.world.CareerGoalProgress;
import com.progolf.sim.world.PlayerScheduleEntry;
import com.progolf.sim.world.World;
import com.progolf.sim.world.WorldConfig;
import com.progolf.sim.world.WorldConstants;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicBoolean;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * The single boundary between the application and the simulation engine (spec: world-session, design D2).
 * It creates, holds, advances, and reads {@link WorldSession}s; GraphQL resolvers, persistence, and player
 * actions all go through here and never touch {@link World} directly.
 *
 * <p>Every operation is scoped to an {@code ownerId} (spec: resource-ownership) â€” the authenticated user id,
 * passed in as a plain string by the resolvers. A session or save is reachable only by its owner; another
 * user's resource is reported as not-found, never revealing its existence. This class receives the owner as
 * a value and carries no security dependency, keeping the engine seam framework-free and reusable.
 */
@Service
public class WorldService {

    private static final Logger LOG = LoggerFactory.getLogger(WorldService.class);
    private static final String SEASON_PROFILE_PROPERTY = "progolf.profile.season";

    /** The reserved save id refreshed by autosave at each checkpoint (per owner). */
    public static final String AUTOSAVE_ID = "autosave";

    private final ConcurrentMap<String, WorldSession> sessions = new ConcurrentHashMap<>();
    private record ConfirmedReview(PlayableEvent.ReviewIdentity identity, boolean restored) {}
    /** Set only after a named-slot write succeeds, or when that exact checkpoint is loaded from disk. */
    private final ConcurrentMap<String, ConfirmedReview> confirmedReviews = new ConcurrentHashMap<>();
    /** Latest attempt per live session. A failed or running attempt blocks another season simulation. */
    private final ConcurrentMap<String, SeasonAdvanceOperation> seasonAdvanceOperations = new ConcurrentHashMap<>();
    /** Session-local range balls; deliberately excluded from save snapshots. */
    private final ConcurrentMap<String, PracticeRange> practiceRanges = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, PracticePuttingGreen> practicePuttingGreens = new ConcurrentHashMap<>();
    /** Application-only completion of the Schedule review, keyed by session and scoped to one season. */
    private final ConcurrentMap<String, Integer> scheduleReviewAcknowledgements = new ConcurrentHashMap<>();
    /** Application-only completion of the optional Staff review, keyed by session and scoped to one season. */
    private final ConcurrentMap<String, Integer> staffReviewAcknowledgements = new ConcurrentHashMap<>();
    private final SaveGameStore saveStore;
    private final boolean refinedV5NewWorlds;
    private final com.progolf.app.identity.IdentityResources identityResources = com.progolf.app.identity.IdentityResources.bundled();

    public WorldService(SaveGameStore saveStore) {
        this(saveStore, false);
    }

    /** Compatibility constructor used by the retained Generator 7 opt-in tests. */
    @Autowired
    public WorldService(SaveGameStore saveStore,
                        @Value("${PROGOLF_REFINED_V5_NEW_WORLDS:false}") boolean refinedV5NewWorlds) {
        this.saveStore = saveStore;
        this.refinedV5NewWorlds = refinedV5NewWorlds;
    }

    /** Creates a new, independent world session owned by {@code ownerId} from a master seed and returns it. */
    public WorldSession create(String ownerId, long seed) {
        return create(ownerId, seed, WorldConfig.defaults());
    }

    /** Creates a new owned session from a seed and an explicit world configuration. */
    public WorldSession create(String ownerId, long seed, WorldConfig config) {
        int version = refinedV5NewWorlds ? CourseGenConstants.V5_REFINED_GENERATOR_VERSION
                : CourseGenConstants.CURRENT_GENERATOR_VERSION;
        if (saveStore.exists(ownerId, AUTOSAVE_ID)) saveStore.loadVersioned(ownerId, AUTOSAVE_ID);
        World world = World.create(seed, config, version, identityResources);
        world.tournamentCommercialAssignments(com.progolf.app.commercial.TournamentCommercialResources.bundled().assignments(), true);
        world.commercialCatalogue(new ArrayList<>(com.progolf.app.commercial.CommercialResources.bundled().brands().values()), true);
        return register(ownerId, seed, world);
    }

    private WorldSession register(String ownerId, long seed, World world) {
        String id = UUID.randomUUID().toString();
        WorldSession session = new WorldSession(id, ownerId, seed, world);
        sessions.put(id, session);
        return session;
    }

    // --- Persistence (spec: save-persistence): durable saves attach at this seam, scoped to the owner ---

    /** Saves under an explicit slot; writing the session's original named slot requires its current revision. */
    public void save(String ownerId, String sessionId, String saveId) {
        synchronized(required(ownerId,sessionId).world()) {
            guardCommercialCheckpoint(ownerId,sessionId);
        WorldSession session = required(ownerId, sessionId);
        synchronized (session.world()) {
            session = required(ownerId, sessionId);
            if (session.world().hasPendingPlayerEvent()) {
                throw new IllegalStateException("Use Save & Return only at a completed-round review");
            }
            if (AUTOSAVE_ID.equals(saveId)) {
                saveAutosave(ownerId, session);
                return;
            }
            SaveGame game = capture(session, saveId);
            String revision;
            if (saveId.equals(session.originSaveId())) {
                if (session.originRevision() == null) {
                    throw new IllegalStateException("This session has no revision for its original save");
                }
                revision = saveStore.saveIfUnchanged(ownerId, saveId, session.originRevision(), game);
            } else {
                revision = saveStore.save(ownerId, saveId, game);
            }
            // The original explicit-save API remains available for creation and existing callers. A write to
            // another slot never changes provenance; a successful write to the source advances its revision.
            WorldSession current = session;
            sessions.computeIfPresent(sessionId, (id, stored) -> stored.originSaveId() == null
                    || saveId.equals(stored.originSaveId())
                    ? new WorldSession(id, current.ownerId(), current.seed(), current.world(), saveId, revision,
                            current.careerLineageId(), current.autosaveGeneration())
                    : stored);
            confirmedReviews.remove(sessionId); // a new clean-boundary named save supersedes a prior review
        }
        }
    }

    private void saveAutosave(String ownerId, WorldSession session) {
        SaveGame snapshot = capture(session, AUTOSAVE_ID);
        for (int attempt = 0; attempt < 5; attempt++) {
            VersionedSave current;
            try {
                current = saveStore.loadVersioned(ownerId, AUTOSAVE_ID);
            } catch (SaveNotFoundException absent) {
                current = null;
            }
            Map<String, Long> heads = new LinkedHashMap<>();
            if (current != null) {
                SaveGame stored = current.game();
                if (stored.autosaveHeads() != null) heads.putAll(stored.autosaveHeads());
                String storedLineage = stored.careerLineageId();
                if (storedLineage == null) {
                    // A legacy autosave has no provable relationship to any named career. Only a session
                    // descended from this exact recovery file may replace it without an owner decision.
                    storedLineage = legacyLineageId(ownerId, AUTOSAVE_ID, current.revision());
                }
                heads.putIfAbsent(storedLineage, stored.autosaveGeneration());
                if ((stored.careerLineageId() == null || storedLineage.startsWith("legacy-autosave-"))
                        && !session.careerLineageId().equals(storedLineage)) {
                    throw new SaveConflictException(AUTOSAVE_ID);
                }
            }
            Long head = heads.get(session.careerLineageId());
            if (head != null && head != session.autosaveGeneration()) {
                throw new SaveConflictException(AUTOSAVE_ID);
            }
            long nextGeneration = Math.addExact(session.autosaveGeneration(), 1);
            heads.put(session.careerLineageId(), nextGeneration);
            SaveGame checkpoint = new SaveGame(snapshot.seed(), snapshot.config(), snapshot.snapshot(),
                    snapshot.metadata(), snapshot.scheduleReviewAcknowledgedSeason(),
                    snapshot.staffReviewAcknowledgedSeason(), snapshot.careerLineageId(), nextGeneration, heads);
            try {
                saveStore.saveIfUnchanged(ownerId, AUTOSAVE_ID, current == null ? null : current.revision(),
                        checkpoint);
                sessions.put(session.id(), new WorldSession(session.id(), ownerId, session.seed(), session.world(),
                        session.originSaveId(), session.originRevision(), session.careerLineageId(), nextGeneration));
                return;
            } catch (SaveConflictException changedDuringWrite) {
                if (attempt == 4) throw changedDuringWrite;
            }
        }
    }

    /** Explicitly saves to a session's original named career, or adopts an autosave as a new named career. */
    public SaveMetadata saveCareer(String ownerId, String sessionId) {
        synchronized(required(ownerId,sessionId).world()) {
            guardCommercialCheckpoint(ownerId,sessionId);
        WorldSession session = required(ownerId, sessionId);
        synchronized (session.world()) {
            session = required(ownerId, sessionId);
            String origin = session.originSaveId();
            if (origin == null || session.originRevision() == null) {
                throw new IllegalStateException("This session has no saved career to update");
            }
            if (AUTOSAVE_ID.equals(origin)) {
                for (int attempt = 0; attempt < 3; attempt++) {
                    String namedId = "career-" + UUID.randomUUID();
                    SaveGame game = capture(session, namedId);
                    try {
                        String revision = saveStore.saveIfUnchanged(ownerId, namedId, null, game);
                        sessions.put(sessionId, new WorldSession(session.id(), ownerId, session.seed(),
                                session.world(), namedId, revision, session.careerLineageId(),
                                session.autosaveGeneration()));
                        recordConfirmedReview(sessionId, game.snapshot());
                        return game.metadata();
                    } catch (SaveConflictException collision) {
                        // A generated id collided with an existing slot. Try a different id; never overwrite it.
                    }
                }
                throw new IllegalStateException("Could not allocate a new career save id");
            }
            SaveGame game = capture(session, origin);
            String revision = saveStore.saveIfUnchanged(ownerId, origin, session.originRevision(), game);
            sessions.put(sessionId, new WorldSession(session.id(), ownerId, session.seed(), session.world(),
                    origin, revision, session.careerLineageId(), session.autosaveGeneration()));
            recordConfirmedReview(sessionId, game.snapshot());
            return game.metadata();
        }
        }
    }

    private SaveGame capture(WorldSession session, String saveId) {
        World world = session.world();
        var snapshot = SeasonProfile.time(SeasonProfile.Metric.SNAPSHOT, world::snapshot);
        // World permits only a quiescent review checkpoint while an event is pending.
        String playerId = world.playerGolferId().orElse(null);
        String playerName = playerId == null ? null : snapshot.golfers().stream()
                .filter(golfer -> playerId.equals(golfer.player().id()))
                .map(golfer -> golfer.player().identity().fullName())
                .findFirst().orElse(null);
        var tour = playerId == null ? null : snapshot.tours().membership().get(playerId);
        String currentTour = tour == null ? null : tour.name();
        SaveMetadata metadata = new SaveMetadata(saveId, Instant.now(), world.currentSeason(), world.currentWeek(),
                playerId, playerName, currentTour, session.careerLineageId());
        return new SaveGame(session.seed(), world.config(), snapshot, metadata,
                scheduleReviewAcknowledgements.get(session.id()), staffReviewAcknowledgements.get(session.id()),
                session.careerLineageId(), session.autosaveGeneration(), null);
    }

    /** Loads one of the owner's saves into a new session they own and returns it (the world continues identically). */
    public WorldSession load(String ownerId, String saveId) {
        VersionedSave loaded = saveStore.loadVersioned(ownerId, saveId);
        SaveGame game = loaded.game();
        World world = World.restore(game.seed(), game.config(), game.snapshot(), identityResources);
        world.tournamentCommercialAssignments(com.progolf.app.commercial.TournamentCommercialResources.bundled().assignments(), false);
        world.commercialCatalogue(new ArrayList<>(com.progolf.app.commercial.CommercialResources.bundled().brands().values()), false);
        String sessionId = UUID.randomUUID().toString();
        String lineageId = game.careerLineageId();
        if (lineageId == null) {
            lineageId = legacyLineageId(ownerId, saveId, loaded.revision());
        }
        WorldSession session = new WorldSession(sessionId, ownerId, game.seed(), world, saveId,
                loaded.revision(), lineageId, game.autosaveGeneration());
        sessions.put(sessionId, session);
        if (game.snapshot().reviewCheckpoint() != null) {
            confirmedReviews.put(sessionId,
                    new ConfirmedReview(game.snapshot().reviewCheckpoint().playerEvent().identity(), true));
        }
        if (game.scheduleReviewAcknowledgedSeason() != null) {
            scheduleReviewAcknowledgements.put(sessionId, game.scheduleReviewAcknowledgedSeason());
        }
        if (game.staffReviewAcknowledgedSeason() != null) {
            staffReviewAcknowledgements.put(sessionId, game.staffReviewAcknowledgedSeason());
        }
        return session;
    }

    private void recordConfirmedReview(String sessionId, com.progolf.sim.world.WorldSnapshot snapshot) {
        if (snapshot.reviewCheckpoint() != null) {
            confirmedReviews.put(sessionId,
                    new ConfirmedReview(snapshot.reviewCheckpoint().playerEvent().identity(), false));
        } else {
            confirmedReviews.remove(sessionId);
        }
    }

    private static String legacyLineageId(String ownerId, String saveId, String revision) {
        // The saved file revision is stable across independent loads. Separate namespaces prevent an old
        // autosave from being mistaken for a named career whose ancestry was never recorded.
        String source = "pro-golf-career/legacy-lineage/v1\0" + ownerId + "\0" + saveId + "\0" + revision;
        String kind = AUTOSAVE_ID.equals(saveId) ? "legacy-autosave-" : "legacy-named-";
        return kind + UUID.nameUUIDFromBytes(source.getBytes(StandardCharsets.UTF_8));
    }

    /** The metadata of every save owned by {@code ownerId}, newest first. */
    public List<SaveMetadata> listSaves(String ownerId) {
        return saveStore.list(ownerId);
    }

    /** Deletes one of the owner's saves. */
    public void deleteSave(String ownerId, String saveId) {
        saveStore.delete(ownerId, saveId);
    }

    /** Autosaves a session to the owner's reserved slot at a clean boundary (skipped while an event is pending). */
    private void autosave(String ownerId, String sessionId) {
        if (!required(ownerId, sessionId).world().hasPendingPlayerEvent()) {
            save(ownerId, sessionId, AUTOSAVE_ID);
        }
    }

    /** The owner's session with the given id, or a 404-mapped exception if unknown or not theirs. */
    public WorldSession get(String ownerId, String id) {
        return required(ownerId, id);
    }

    /**
     * Resolves a live session's original named career only while that owner's slot still holds the same golfer.
     * An unsaved session, a session loaded from the shared autosave, or a missing/replaced slot has no safe
     * original-career target. This is a read-only guard for a future explicit Save & Exit action.
     */
    public Optional<String> originalCareerSaveId(String ownerId, String sessionId) {
        WorldSession session = required(ownerId, sessionId);
        String saveId = session.originSaveId();
        if (saveId == null || AUTOSAVE_ID.equals(saveId)) {
            return Optional.empty();
        }
        try {
            SaveGame source = saveStore.load(ownerId, saveId);
            String golferId = session.world().playerGolferId().orElse(null);
            if (golferId == null || !saveId.equals(source.metadata().saveId())
                    || source.seed() != session.seed()
                    || !Objects.equals(source.metadata().playerGolferId(), golferId)) {
                return Optional.empty();
            }
            return Optional.of(saveId);
        } catch (SaveNotFoundException missing) {
            return Optional.empty();
        }
    }

    public PracticeRange practiceRange(String ownerId, String sessionId) {
        WorldSession session = required(ownerId, sessionId);
        return practiceRanges.computeIfAbsent(sessionId, ignored -> {
            World world = session.world();
            var golfer = world.careerOf(requirePlayerId(world)).player();
            return new PracticeRange(golfer.attributes(), golfer.toGolferState(0), golfer.handedness(), session.seed());
        });
    }

    public PracticeRange.Result practiceShot(String ownerId, String sessionId, BallStrikeIntent intent,
                                             String expectedRevision) {
        synchronized(required(ownerId,sessionId).world()) {
            guardCommercialCheckpoint(ownerId,sessionId);
        return practiceShot(ownerId, sessionId, intent, 4, expectedRevision);
        }
    }

    public PracticeRange.Result practiceShot(String ownerId, String sessionId, BallStrikeIntent intent,
                                             int bayNumber, String expectedRevision) {
        synchronized(required(ownerId,sessionId).world()) {
            guardCommercialCheckpoint(ownerId,sessionId);
        return practiceRange(ownerId, sessionId).hit(intent, bayNumber, expectedRevision);
        }
    }

    public PracticePuttingGreen practicePuttingGreen(String ownerId, String sessionId) {
        WorldSession session = required(ownerId, sessionId);
        return practicePuttingGreens.computeIfAbsent(sessionId, ignored -> {
            var golfer = session.world().careerOf(requirePlayerId(session.world())).player();
            return new PracticePuttingGreen(golfer.attributes(), golfer.toGolferState(0), session.seed());
        });
    }

    public PracticePuttingGreen.State placePracticeBall(String ownerId, String sessionId,
                                                        com.progolf.sim.course.Position2d position, String revision) {
        synchronized(required(ownerId,sessionId).world()) {
            guardCommercialCheckpoint(ownerId,sessionId);
        return practicePuttingGreen(ownerId, sessionId).placeBall(position, revision);
        }
    }

    public PracticePuttingGreen.State collectPracticeBalls(String ownerId, String sessionId, String revision) {
        synchronized(required(ownerId,sessionId).world()) {
            guardCommercialCheckpoint(ownerId,sessionId);
        return practicePuttingGreen(ownerId, sessionId).collectBalls(revision);
        }
    }

    public PracticePuttingGreen.Result practicePhysicalPutt(String ownerId, String sessionId, int targetCup,
                                                            PhysicalPuttIntent intent, String revision) {
        synchronized(required(ownerId,sessionId).world()) {
            guardCommercialCheckpoint(ownerId,sessionId);
        return practicePuttingGreen(ownerId, sessionId).putt(targetCup, intent, revision);
        }
    }

    /** Advances one of the owner's sessions by one full season, then autosaves the checkpoint. */
    public void advanceSeason(String ownerId, String id) {
        advanceSeason(ownerId, id, UUID.randomUUID().toString(), required(ownerId, id).world().currentSeason());
    }

    /** Idempotent, session-scoped season advance. The first call runs synchronously; replays only read its state. */
    public SeasonAdvanceOperation advanceSeason(String ownerId, String id, String requestId, int expectedSeason) {
        guardCommercialCheckpoint(ownerId,id);
        WorldSession session = required(ownerId, id);
        if (requestId == null || requestId.isBlank() || requestId.length() > 100 || expectedSeason < 1) {
            throw new IllegalArgumentException("A valid season request id and starting season are required");
        }
        SeasonAdvanceOperation running = SeasonAdvanceOperation.running(requestId, expectedSeason);
        AtomicBoolean started = new AtomicBoolean();
        SeasonAdvanceOperation selected = seasonAdvanceOperations.compute(id, (key, previous) -> {
            if (previous != null && previous.requestId().equals(requestId)) {
                if (previous.startingSeason() != expectedSeason) {
                    throw new IllegalArgumentException("Season request id was used for another starting season");
                }
                return previous;
            }
            if (previous != null && previous.state() != SeasonAdvanceOperation.State.COMPLETED) {
                throw new IllegalStateException("A season simulation is running or failed; a new attempt is unsafe");
            }
            if (session.world().currentSeason() != expectedSeason) {
                throw new IllegalStateException("The career has advanced beyond the requested starting season");
            }
            started.set(true);
            return running;
        });
        if (!started.get()) return selected;
        SeasonProfile profile = null;
        long operationStart = 0;
        String outcome = "FAILED";
        boolean worldStarted=false;
        try {
            if (Boolean.getBoolean(SEASON_PROFILE_PROPERTY)) {
                profile = SeasonProfile.start();
                operationStart = System.nanoTime();
            }
            synchronized (session.world()) {
                guardCommercialCheckpoint(ownerId,id);
                if (session.world().currentSeason() != expectedSeason) {
                    throw new IllegalStateException("The career advanced before this simulation started");
                }
                worldStarted=true;
                try { SeasonProfile.time(SeasonProfile.Metric.WORLD, session.world()::advanceSeason); }
                catch(RuntimeException | Error partial) {commercialCheckpoints.put(id,"partial/lifecycle");throw partial;}
                try {
                    SeasonProfile.time(SeasonProfile.Metric.AUTOSAVE, () -> checkpointLifecycle(ownerId, id));
                } catch (RuntimeException | Error checkpointFailure) {
                    SeasonAdvanceOperation unsaved = running.completedUnsaved(session.world().currentSeason());
                    seasonAdvanceOperations.put(id, unsaved);
                    outcome = "COMPLETED_UNSAVED";
                    LOG.warn("Season completed for session {} but its autosave was not written: {}", id,
                            checkpointFailure.toString());
                    return unsaved;
                }
                SeasonAdvanceOperation completed = running.completed(session.world().currentSeason());
                seasonAdvanceOperations.put(id, completed);
                outcome = "COMPLETED";
                return completed;
            }
        } catch (RuntimeException | Error failure) {
            if(worldStarted)seasonAdvanceOperations.put(id, running.failed());
            else seasonAdvanceOperations.remove(id,running);
            throw failure;
        } finally {
            if (profile != null) {
                try {
                    LOG.info("{}", profile.summary(outcome,
                            System.nanoTime() - operationStart));
                } finally {
                    profile.close();
                }
            }
        }
    }

    /** Returns the latest attempt without waiting for the world's long-running simulation lock. */
    public SeasonAdvanceOperation seasonAdvanceOperation(String ownerId, String id) {
        required(ownerId, id);
        return seasonAdvanceOperations.get(id);
    }

    /** Advances one of the owner's sessions by one week. */
    public void advanceWeek(String ownerId, String id) {
        WorldSession session = required(ownerId, id);
        // Check before taking the world lock: a request made during Sim Season must not queue behind it
        // and then advance the newly opened season after the operation becomes COMPLETED.
        SeasonAdvanceOperation observed = seasonAdvanceOperations.get(id);
        if (observed != null && observed.state() == SeasonAdvanceOperation.State.RUNNING) {
            throw new IllegalStateException("Advance Week is unavailable while a season simulation is running");
        }
        guardCommercialCheckpoint(ownerId,id);
        synchronized (session.world()) {
            guardCommercialCheckpoint(ownerId,id);
            // A simulation may have registered or completed while this request waited for the world lock.
            // Reject that overlap even if its latest state is already COMPLETED.
            if (seasonAdvanceOperations.get(id) != observed) {
                throw new IllegalStateException("Advance Week overlapped a season simulation");
            }
            if(session.world().hasPendingPlayerEvent())throw new IllegalStateException("Complete the pending player event first");
            try { session.world().advanceWeek(); }
            catch(RuntimeException failure) { commercialCheckpoints.put(id,"partial/lifecycle"); throw failure; }
            if(session.world().playerGolferId().isPresent())checkpointLifecycle(ownerId,id);
        }
    }

    /** A read-only status view of one of the owner's sessions. */
    public WorldStatusDto status(String ownerId, String id) {
        WorldSession session = required(ownerId, id);
        World world = session.world();
        ConfirmedReview confirmed = confirmedReviews.get(id);
        PlayableEvent.ProgressStatus play = world.hasPendingPlayerEvent()
                ? world.playerEvent().progressStatus() : null;
        return new WorldStatusDto(session.id(), world.currentSeason(), world.currentWeek(),
                world.activePopulationSize(), play != null,
                play != null && play.phase() == PlayableEvent.Phase.DONE,
                world.courseGeneratorVersion(), play == null ? null : play.phase().name(),
                confirmed == null ? null : confirmed.identity().tournamentId(),
                 confirmed == null ? null : confirmed.identity().completedRound(), world.currentDate().toString());
    }

    /** Owner-authorized status for the one-way future-event pin-policy adoption. */
    public PinPlacementStatusDto pinPlacementStatus(String ownerId, String id) {
        var status = required(ownerId, id).world().pinPlacementMigrationStatus();
        return new PinPlacementStatusDto(status.defaultVersion().name(), status.legacyScheduledEvents(),
                status.canAdoptV5());
    }

    /** Explicitly adopts V5 for eligible future scheduled events, then persists the clean-boundary change. */
    public PinPlacementStatusDto adoptV5PinPlacement(String ownerId, String id) {
        synchronized(required(ownerId,id).world()) {
            guardCommercialCheckpoint(ownerId,id);
        required(ownerId, id).world().adoptV5PinPlacementForFutureEvents();
        autosave(ownerId, id);
        return pinPlacementStatus(ownerId, id);
        }
    }

    // --- Player control (spec: player-control): the human guides one designated golfer ---

    /** Whether a session has a designated (human-controlled) player golfer. */
    public boolean hasPlayer(String ownerId, String sessionId) {
        return required(ownerId, sessionId).world().playerGolferId().isPresent();
    }

    /** Designates a golfer in a session as human-controlled. */
    public void assignPlayer(String ownerId, String sessionId, String golferId) {
        synchronized(required(ownerId,sessionId).world()) {
            guardCommercialCheckpoint(ownerId,sessionId);
        required(ownerId, sessionId).world().assignPlayer(golferId);
        }
    }

    /** Creates a custom golfer (identity + archetype build) as the session's player; returns its id. */
    public String createPlayer(String ownerId, String sessionId, String firstName, String lastName,
                               Nationality nationality, int startAge, Archetype archetype) {
        synchronized(required(ownerId,sessionId).world()) {
            guardCommercialCheckpoint(ownerId,sessionId);
        return createPlayer(ownerId, sessionId, firstName, lastName, nationality, startAge, archetype,
                com.progolf.sim.core.Handedness.RIGHT);
        }
    }
    public String createPlayer(String ownerId, String sessionId, String firstName, String lastName,
                               Nationality nationality, int startAge, Archetype archetype,
                               com.progolf.sim.core.Handedness handedness) {
        synchronized(required(ownerId,sessionId).world()) {
            guardCommercialCheckpoint(ownerId,sessionId);
        return createPlayer(ownerId, sessionId, firstName, lastName, nationality, startAge, archetype,
                handedness, StartingBackground.ELITE_AMATEUR);
        }
    }

    public String createPlayer(String ownerId, String sessionId, String firstName, String lastName,
                               Nationality nationality, int startAge, Archetype archetype,
                               com.progolf.sim.core.Handedness handedness, StartingBackground background) {
        synchronized(required(ownerId,sessionId).world()) {
            guardCommercialCheckpoint(ownerId,sessionId);
        return required(ownerId, sessionId).world().createPlayer(firstName, lastName, nationality, startAge,
                archetype, handedness, background);
        }
    }

    /** Sets the player's development focus (attribute priority) in a session. */
    public void setDevelopmentFocus(String ownerId, String sessionId, List<Attribute> focus) {
        synchronized(required(ownerId,sessionId).world()) {
            guardCommercialCheckpoint(ownerId,sessionId);
        required(ownerId, sessionId).world().setDevelopmentFocus(focus);
        }
    }

    public CareerPreparationDto careerPreparation(String ownerId, String sessionId) {
        World world = required(ownerId, sessionId).world();
        var state = world.playerPreparation();
        var progress = java.util.Arrays.stream(PreparationFocus.values())
                .filter(PreparationFocus::technical)
                .map(f -> new CareerPreparationDto.TrainingProgressDto(
                        f.name(), state.progressFor(f))).toList();
        var preview = world.playerTrainingPreview();
        var rules = new CareerPreparationDto.Rules(preview.baseProgress(), preview.simulatedBonusProgress(),
                preview.totalProgress(), com.progolf.sim.health.HealthSystem.TRAINING_FATIGUE,
                com.progolf.sim.health.HealthSystem.PREPARATION_RECOVERY, World.TOURNAMENT_READINESS);
        return new CareerPreparationDto(state.standingFocus().name(),
                world.playerPreparationAvailable(), state.consumedSeason(), state.consumedWeek(),
                state.committedFocus() == null ? null : state.committedFocus().name(), state.ready(), progress, rules);
    }

    public void setStandingPreparationFocus(String ownerId, String sessionId,
                                            PreparationFocus focus) {
        synchronized(required(ownerId,sessionId).world()) {
            guardCommercialCheckpoint(ownerId,sessionId);
        required(ownerId, sessionId).world().setStandingPreparationFocus(focus);
        }
    }

    public boolean commitCareerPreparation(String ownerId, String sessionId,
                                           PreparationFocus focus) {
        synchronized(required(ownerId,sessionId).world()) {
            guardCommercialCheckpoint(ownerId,sessionId);
        return required(ownerId, sessionId).world().commitPlayerPreparation(focus);
        }
    }

    public CareerPreparationResultDto commitCareerPreparationWithResult(String ownerId, String sessionId,
                                                                         PreparationFocus focus) {
        synchronized(required(ownerId,sessionId).world()) {
            guardCommercialCheckpoint(ownerId,sessionId);
        var outcome = required(ownerId, sessionId).world().commitPlayerPreparationWithOutcome(focus);
        var improvements = outcome.attributeImprovements().stream()
                .map(change -> new DevelopmentDeltaDto(change.attribute().name(), change.delta(), change.season()))
                .toList();
        return new CareerPreparationResultDto(outcome.committed(), outcome.focus().name(), outcome.season(),
                outcome.week(), outcome.baseProgress(), outcome.simulatedBonusProgress(), outcome.progressAwarded(),
                improvements, outcome.fatigueBefore(), outcome.fatigueAfter(),
                outcome.fatigueAfter() - outcome.fatigueBefore(), outcome.readinessPending());
        }
    }

    public PlayableTrainingSession playerTrainingSession(String ownerId, String worldId) {
        return required(ownerId, worldId).world().playerTrainingSession();
    }

    public boolean playerTrainingChallengePlayable(String ownerId, String worldId) {
        return required(ownerId, worldId).world().playerTrainingChallengePlayable();
    }

    public PlayingHoleDto playerTrainingGreensideHole(String ownerId, String worldId) {
        World world = required(ownerId, worldId).world();
        var scene = world.playerTrainingGreensideScene();
        if (scene == null) return null;
        var classification = scene.course().identity().classification();
        return ApiMapper.playingHole(scene.hole(), scene.model().pin(), classification.name(),
                classification.name(), world.courseGeneratorVersion(), scene.ball(), scene.model().geometry(),
                scene.model().cupPosition(), new com.progolf.sim.shot.WindVector(0, 0), PuttingPolicy.PHYSICAL_V1,
                scene.model().greenSurface(), world.courseFamilyFor(classification));
    }

    public List<com.progolf.sim.shot.ShotGuidance.ClubReach> playerTrainingGreensideClubs(String ownerId, String worldId) {
        return required(ownerId, worldId).world().playerTrainingGreensideClubs();
    }

    public PlayableTrainingSession startPlayerTraining(String ownerId, String worldId, PreparationFocus focus) {
        synchronized(required(ownerId,worldId).world()) {
            guardCommercialCheckpoint(ownerId,worldId);
        PlayableTrainingSession session = required(ownerId, worldId).world().startPlayerTraining(focus);
        autosave(ownerId, worldId);
        return session;
        }
    }

    public PlayableTrainingSession abandonPlayerTraining(String ownerId, String worldId, String trainingId) {
        synchronized(required(ownerId,worldId).world()) {
            guardCommercialCheckpoint(ownerId,worldId);
        PlayableTrainingSession session = required(ownerId, worldId).world().abandonPlayerTraining(trainingId);
        autosave(ownerId, worldId);
        return session;
        }
    }

    public World.TrainingShotResult playerTrainingRangeShot(String ownerId, String worldId, String trainingId,
                                                             int number, BallStrikeIntent intent) {
        synchronized(required(ownerId,worldId).world()) {
            guardCommercialCheckpoint(ownerId,worldId);
        var result = required(ownerId, worldId).world().playerTrainingRangeShot(trainingId, number, intent);
        autosave(ownerId, worldId);
        return result;
        }
    }

    public World.TrainingShotResult playerTrainingPutt(String ownerId, String worldId, String trainingId,
                                                        int number, PhysicalPuttIntent intent) {
        synchronized(required(ownerId,worldId).world()) {
            guardCommercialCheckpoint(ownerId,worldId);
        var result = required(ownerId, worldId).world().playerTrainingPutt(trainingId, number, intent);
        autosave(ownerId, worldId);
        return result;
        }
    }

    /** Sets whether the player's golfer is resting (a blanket sit-out) in a session. */
    public void setResting(String ownerId, String sessionId, boolean resting) {
        synchronized(required(ownerId,sessionId).world()) {
            guardCommercialCheckpoint(ownerId,sessionId);
        required(ownerId, sessionId).world().setResting(resting);
        }
    }

    /** Reads the player's standing blanket sit-out decision from the world. */
    public boolean playerResting(String ownerId, String sessionId) {
        return required(ownerId, sessionId).world().isPlayerResting();
    }

    /** The player's reviewable eligible schedule (each event's prestige and entry status). */
    public List<PlayerScheduleEntry> playerSchedule(String ownerId, String sessionId) {
        return required(ownerId, sessionId).world().playerSchedule();
    }

    /**
     * Records only that the player has completed the current season's Schedule review. This application-owned
     * acknowledgement never changes schedule choices or simulation state and is intentionally not a general
     * Inbox lifecycle model.
     */
    public boolean acknowledgeScheduleReview(String ownerId, String sessionId) {
        synchronized(required(ownerId,sessionId).world()) {
            guardCommercialCheckpoint(ownerId,sessionId);
        World world = required(ownerId, sessionId).world();
        if (world.playerGolferId().isEmpty() || world.currentWeek() != 1 || world.playerSchedule().isEmpty()) {
            return false;
        }
        scheduleReviewAcknowledgements.put(sessionId, world.currentSeason());
        return true;
        }
    }

    /**
     * Records only that the player has reviewed the current season's optional Staff candidates. This
     * application-owned acknowledgement never changes candidates, staffing, funds, or simulation state.
     */
    public boolean acknowledgeStaffReview(String ownerId, String sessionId) {
        synchronized(required(ownerId,sessionId).world()) {
            guardCommercialCheckpoint(ownerId,sessionId);
        World world = required(ownerId, sessionId).world();
        if (world.playerGolferId().isEmpty()) {
            return false;
        }
        String playerId = world.playerGolferId().orElseThrow();
        double funds = world.financialAccountOf(playerId).availableFunds();
        boolean hasAffordableCandidate = world.pendingStaffOffers().stream()
                .anyMatch(candidate -> candidate.hiringCost() <= funds);
        if (!hasAffordableCandidate) {
            return false;
        }
        staffReviewAcknowledgements.put(sessionId, world.currentSeason());
        return true;
        }
    }

    /**
     * The player's compact, current-state attention index (spec: career-inbox). This is deliberately an
     * application projection rather than a simulation subsystem: it aggregates only decisions the owning
     * career screens already govern and stores no Inbox/read state.
     */
    public CareerInboxDto careerInbox(String ownerId, String sessionId) {
        World world = required(ownerId, sessionId).world();
        if (world.playerGolferId().isEmpty()) {
            return new CareerInboxDto(List.of());
        }

        String playerId = world.playerGolferId().orElseThrow();
        double funds = world.financialAccountOf(playerId).availableFunds();
        List<CareerInboxItemDto> items = new ArrayList<>();

        int upcoming = (int) world.playerSchedule().stream()
                .filter(entry -> entry.week() >= world.currentWeek())
                .count();
        boolean scheduleAcknowledged = Integer.valueOf(world.currentSeason())
                .equals(scheduleReviewAcknowledgements.get(sessionId));
        if (world.currentWeek() == 1 && upcoming > 0 && !scheduleAcknowledged) {
            items.add(new CareerInboxItemDto(CareerInboxKind.SCHEDULE, upcoming));
        }

        int developmentPoints = world.playerDevelopmentPoints();
        if (world.playerDevelopmentOptions().stream().anyMatch(option -> option.purchasable())) {
            items.add(new CareerInboxItemDto(CareerInboxKind.DEVELOPMENT, developmentPoints));
        }

        int sponsorships = (int) world.playerCommercial().notices().stream().filter(n -> !n.read()).count();
        if (sponsorships > 0) {
            items.add(new CareerInboxItemDto(CareerInboxKind.SPONSORSHIP, sponsorships));
        }

        int equipment = (int) world.pendingEquipmentOffers().stream()
                .filter(item -> item.cost() <= funds)
                .count() + world.pendingEquipmentDeals().size();
        if (equipment > 0) {
            items.add(new CareerInboxItemDto(CareerInboxKind.EQUIPMENT, equipment));
        }

        int staff = (int) world.pendingStaffOffers().stream()
                .filter(candidate -> candidate.hiringCost() <= funds)
                .count();
        boolean staffAcknowledged = Integer.valueOf(world.currentSeason())
                .equals(staffReviewAcknowledgements.get(sessionId));
        if (staff > 0 && !staffAcknowledged) {
            items.add(new CareerInboxItemDto(CareerInboxKind.STAFF, staff));
        }

        return new CareerInboxDto(items);
    }

    /**
     * The player's season calendar: every eligible event with its name and entry status, marked played once
     * resolved, and â€” for played events â€” the result (winner, top finishers, and the player's own finish).
     * Requires a player (callers guard with {@link #hasPlayer}).
     */
    public List<CalendarEntryDto> playerCalendar(String ownerId, String sessionId) {
        World world = required(ownerId, sessionId).world();
        String playerId = requirePlayerId(world);
        List<CalendarEntryDto> calendar = new ArrayList<>();
        for (PlayerScheduleEntry entry : world.playerSchedule()) {
            Optional<TournamentResult> result = world.resultOf(entry.tournamentId());
            EventResultDto resultDto = result.map(r -> eventResult(r, playerId)).orElse(null);
            calendar.add(new CalendarEntryDto(entry.tournamentId(), entry.week(), entry.tier().name(),
                    entry.prestige().name(), entry.entered(), entry.name(), entry.location(), entry.puttingPolicy().name(),
                    result.isPresent(), resultDto, entry.hostName(), entry.hostRegion(), entry.date(),
                    entry.catalogueId(), entry.venueId(), com.progolf.app.api.dto.TournamentCommercialDto.of(world.tournamentCommercialIdentity(entry.tournamentId()))));
        }
        return calendar;
    }

    /** Bounded by one retained season; no live competition or membership mutation. */
    public List<com.progolf.app.api.dto.HistoricalResultDto> historicalResults(String ownerId, String sessionId, int season) {
        World world = required(ownerId, sessionId).world();
        synchronized (world) {
            if (season < 1 || season >= world.currentSeason()) return List.of();
            String playerId = world.playerGolferId().orElse(null);
            for (var archive : world.archives()) if (archive.season() == season) {
                Map<Long, Integer> weeks = new LinkedHashMap<>();
                archive.schedule().forEach(e -> weeks.put(e.tournamentId(), e.week()));
                return archive.results().stream().map(result -> new com.progolf.app.api.dto.HistoricalResultDto(
                        result.tournamentId(), result.tournamentName(), season, weeks.get(result.tournamentId()), eventResult(result, playerId), com.progolf.app.api.dto.TournamentCommercialDto.of(world.tournamentCommercialIdentity(result.tournamentId()))))
                        .sorted(Comparator.comparing(com.progolf.app.api.dto.HistoricalResultDto::week, Comparator.nullsLast(Comparator.naturalOrder())))
                        .toList();
            }
            return List.of();
        }
    }

    private static EventResultDto eventResult(TournamentResult result, String playerId) {
        List<TournamentResult.Finish> byPosition = result.finishingOrder().stream()
                .sorted(Comparator.comparingInt(TournamentResult.Finish::position))
                .toList();
        List<FinisherDto> topThree = byPosition.stream().limit(3).map(WorldService::finisher).toList();
        FinisherDto winner = topThree.isEmpty() ? null : topThree.get(0);
        FinisherDto playerFinish = byPosition.stream()
                .filter(f -> f.golfer().player().id().equals(playerId))
                .findFirst().map(WorldService::finisher).orElse(null);
        return new EventResultDto(winner, topThree, playerFinish);
    }

    private static FinisherDto finisher(TournamentResult.Finish f) {
        return new FinisherDto(f.position(), f.golfer().player().identity().fullName(), f.score(),
                f.madeCut(), f.prize(), f.golfer().player().id(), f.golfer().player().identity().nationality().name());
    }

    /** Skips a specific upcoming event by tournament id for the player. */
    public void skipEvent(String ownerId, String sessionId, long tournamentId) {
        synchronized(required(ownerId,sessionId).world()) {
            guardCommercialCheckpoint(ownerId,sessionId);
        required(ownerId, sessionId).world().skipEvent(tournamentId);
        }
    }

    /** Re-enters a previously skipped event for the player. */
    public void enterEvent(String ownerId, String sessionId, long tournamentId) {
        synchronized(required(ownerId,sessionId).world()) {
            guardCommercialCheckpoint(ownerId,sessionId);
        required(ownerId, sessionId).world().enterEvent(tournamentId);
        }
    }

    /** Explicit schedule-level opt-in/out for an upcoming event; stored by the normal world snapshot. */
    public void setEventPuttingPolicy(String ownerId, String sessionId, long tournamentId, PuttingPolicy policy) {
        synchronized(required(ownerId,sessionId).world()) {
            guardCommercialCheckpoint(ownerId,sessionId);
        required(ownerId, sessionId).world().setPuttingPolicyForUnstartedEvent(tournamentId, policy);
        }
    }

    /** Sets the player's self-chosen career goals. */
    public void setCareerGoals(String ownerId, String sessionId, List<CareerGoal> goals) {
        synchronized(required(ownerId,sessionId).world()) {
            guardCommercialCheckpoint(ownerId,sessionId);
        required(ownerId, sessionId).world().setCareerGoals(goals);
        }
    }

    /** The player's career goals with live progress toward each. */
    public List<CareerGoalProgress> careerGoals(String ownerId, String sessionId) {
        return required(ownerId, sessionId).world().careerGoals();
    }

    /**
     * The player's achievements: the full catalogue in display order, each mapped to the season it was
     * unlocked ({@code null} when still locked). Requires a player (callers guard with {@link #hasPlayer}).
     */
    public Map<Achievement, Integer> playerAchievements(String ownerId, String sessionId) {
        return required(ownerId, sessionId).world().playerAchievements();
    }

    /**
     * The player's golfer profile (spec: player-profile-api): identity, attributes, world ranking, earnings,
     * tour, and career stats â€” aggregated read-only over existing engine reads. Assumes a player is assigned
     * (callers guard with {@link #hasPlayer}). Attributes are returned in {@link Attribute} enum order.
     */
    public com.progolf.app.api.dto.GolferProfileDto golferProfile(String ownerId, String sessionId, String golferId) {
        World world = required(ownerId, sessionId).world();
        synchronized (world) { return com.progolf.app.identity.GolferProfiles.read(world, golferId); }
    }

    public PlayerProfileDto playerProfile(String ownerId, String sessionId) {
        World world = required(ownerId, sessionId).world();
        String id = requirePlayerId(world);
        Career career = world.careerOf(id);
        Identity identity = career.player().identity();
        Attributes attrs = career.player().attributes();
        Attributes potential = career.player().potential();
        StatLine stats = world.careerStatisticsOf(id);
        FinancialAccount.Snapshot finances = world.financialAccountOf(id).snapshot();
        Integer worldRanking = world.currentRanking().positionOf(id).orElse(null);
        String tour = world.tourOf(id).map(Enum::name).orElse(null);

        List<AttributeValueDto> attributes = new java.util.ArrayList<>();
        for (Attribute a : Attribute.values()) {
            attributes.add(new AttributeValueDto(a.name(), attrs.get(a), potential.get(a)));
        }

        return new PlayerProfileDto(id, identity.firstName(), identity.lastName(),
                identity.nationality().name(), career.age(), identity.archetype().name(), career.player().handedness().name(),
                worldRanking, finances.tournamentEarnings(), finances.availableFunds(), tour,
                stats.events(), stats.wins(), stats.topTens(), career.isRetired(), attributes);
    }

    /** The Hall-of-Fame inductions so far (spec: career-legacy). */
    public List<HallOfFameDto> hallOfFame(String ownerId, String sessionId) {
        World world = required(ownerId, sessionId).world();
        List<HallOfFameDto> inductions = new ArrayList<>();
        for (HallOfFameInduction i : world.hallOfFameInductions()) {
            // Inductees keep their career permanently; fall back to the id if one is somehow absent.
            Career career = world.careerOf(i.golferId());
            String name = career != null ? career.player().identity().fullName() : i.golferId();
            int careerWins = world.careerStatisticsOf(i.golferId()).wins();
            inductions.add(new HallOfFameDto(i.golferId(), name, i.season(), i.score(), careerWins, career == null ? null : career.player().identity().nationality().name()));
        }
        return inductions;
    }

    /**
     * The current World Ranking, top {@code limit} golfers by ranking value, name-enriched. Not player-scoped
     * â€” the ranking exists regardless of whether a player is assigned. Rows are already ordered by position.
     */
    public List<RankingRowDto> worldRankings(String ownerId, String sessionId, int limit) {
        World world = required(ownerId, sessionId).world();
        int cap = Math.max(0, limit);
        List<RankingRowDto> rows = new ArrayList<>();
        for (RankingStanding s : world.currentRanking().standings()) {
            if (rows.size() >= cap) {
                break;
            }
            // A ranked golfer keeps their career; fall back to the id if one is somehow absent.
            Career career = world.careerOf(s.golferId());
            String name = career != null ? career.player().identity().fullName() : s.golferId();
            rows.add(new RankingRowDto(s.position(), s.golferId(), name, s.rankingValue(), career == null ? null : career.player().identity().nationality().name()));
        }
        return rows;
    }

    /**
     * The player's fitness (spec: physical-state): condition, fatigue, derived availability, and any active
     * injury. Requires a player (callers guard with {@link #hasPlayer}); returns null if the golfer has no
     * tracked physical state (e.g. once retired and removed from the active pool).
     */
    public PlayerFitnessDto playerFitness(String ownerId, String sessionId) {
        World world = required(ownerId, sessionId).world();
        String id = requirePlayerId(world);
        var state = world.physicalStateOf(id);
        if (state == null) {
            return null;
        }
        InjuryDto injury = state.injury()
                .map(i -> new InjuryDto(i.type().name(), i.severity().name(), i.rehabWeeksRemaining()))
                .orElse(null);
        return new PlayerFitnessDto(state.availability().name(), state.fitness(), state.fatigue(),
                state.canCompete(), state.canPlayThroughInjury(), injury);
    }

    /**
     * The world Record Book (spec: records-archive): the current holder of each record, name-enriched. Not
     * player-scoped â€” records exist regardless of whether a player is assigned. Iterated in RecordType enum
     * order (the underlying map is an EnumMap); only records that have been set are included.
     */
    public List<RecordDto> records(String ownerId, String sessionId) {
        World world = required(ownerId, sessionId).world();
        List<RecordDto> rows = new ArrayList<>();
        for (var entry : world.records().entrySet()) {
            var holder = entry.getValue();
            // A record holder keeps their career; fall back to the id if one is somehow absent.
            Career career = world.careerOf(holder.golferId());
            String name = career != null ? career.player().identity().fullName() : holder.golferId();
            rows.add(new RecordDto(entry.getKey().name(), holder.golferId(), name,
                    holder.value(), holder.season()));
        }
        return rows;
    }

    /**
     * The player's career records (spec: career-records): headline totals + scoring bests, and their full
     * per-event history grouped by event so recurring wins accumulate. Requires a player (callers guard with
     * {@link #hasPlayer}). Counts come from the career statistics; scoring bests come from the rich ledger.
     */
    public CareerRecordsDto careerRecords(String ownerId, String sessionId) {
        World world = required(ownerId, sessionId).world();
        String id = requirePlayerId(world);
        CareerStatistics cs = world.careerOf(id).statistics();
        List<CareerEventRecord> ledger = world.playerCareerRecords();
        var commercialHistory = tournamentCommercialHistory(world);

        Integer bestFinish = null;
        CareerEventRecord lowestRoundEvent = null; // the event holding the single best round
        int lowestRoundToPar = Integer.MAX_VALUE;
        int lowestRoundNo = 0;
        CareerEventRecord lowestTournamentEvent = null; // best full (made-cut) tournament total
        int lowestTournamentToPar = Integer.MAX_VALUE;
        for (CareerEventRecord r : ledger) {
            bestFinish = bestFinish == null ? r.position() : Math.min(bestFinish, r.position());
            if (r.madeCut() && r.scoreToPar() < lowestTournamentToPar) {
                lowestTournamentToPar = r.scoreToPar();
                lowestTournamentEvent = r;
            }
            List<Integer> rounds = r.roundScores();
            for (int i = 0; i < rounds.size(); i++) {
                if (rounds.get(i) < lowestRoundToPar) {
                    lowestRoundToPar = rounds.get(i);
                    lowestRoundEvent = r;
                    lowestRoundNo = i + 1;
                }
            }
        }
        CareerRecordsDto.Summary summary = new CareerRecordsDto.Summary(
                cs.eventsPlayed(), cs.wins(), cs.majorsWon(), cs.runnerUps(), cs.topTens(), cs.cutsMade(),
                bestFinish,
                lowestRoundEvent == null ? null : highlight(lowestRoundEvent, lowestRoundToPar, lowestRoundNo, commercialHistory),
                lowestTournamentEvent == null ? null : highlight(lowestTournamentEvent, lowestTournamentToPar, null, commercialHistory),
                cs.totalEarnings());

        // Catalogue editions group by permanent identity; legacy records retain their original name grouping.
        Map<String, List<CareerEventRecord>> byEvent = groupCareerRecords(ledger);
        List<CareerRecordsDto.EventHistory> events = new ArrayList<>();
        byEvent.forEach((key, group) -> events.add(toEventHistory(group.getLast().eventName(), group, commercialHistory)));
        // Prestige first (majors â†’ championships â†’ signatures â†’ regular), then most-decorated within a band:
        // wins, then best finish, then name (stable). The UI splits by tour, preserving this order per section.
        events.sort(Comparator.comparingInt((CareerRecordsDto.EventHistory e) -> prestigeRank(e.prestige()))
                .thenComparing(Comparator.comparingInt(CareerRecordsDto.EventHistory::wins).reversed())
                .thenComparingInt(CareerRecordsDto.EventHistory::bestPosition)
                .thenComparing(CareerRecordsDto.EventHistory::eventName));
        return new CareerRecordsDto(summary, events);
    }

    private static String commercialHistoryKey(CareerEventRecord r) {
        return r.season() + "/" + r.catalogueId() + "/" + r.week();
    }
    private static Map<String, com.progolf.app.api.dto.TournamentCommercialDto> tournamentCommercialHistory(World world) {
        var out = new java.util.HashMap<String, com.progolf.app.api.dto.TournamentCommercialDto>();
        java.util.function.BiConsumer<Integer, List<com.progolf.sim.world.ScheduledTournament>> add = (season, events) -> {
            for (var e : events) if (e.commercialIdentity() != null)
                out.put(season + "/" + e.catalogueId() + "/" + e.week(), com.progolf.app.api.dto.TournamentCommercialDto.of(e.commercialIdentity()));
        };
        world.archives().forEach(a -> add.accept(a.season(), a.schedule()));
        add.accept(world.currentSeason(), world.currentSchedule());
        return out;
    }

    static Map<String, List<CareerEventRecord>> groupCareerRecords(List<CareerEventRecord> ledger) {
        Map<String, List<CareerEventRecord>> byEvent = new LinkedHashMap<>();
        for (CareerEventRecord record : ledger) {
            String key = record.catalogueId() == null ? "legacy:" + record.eventName()
                    : "catalogue:" + record.catalogueId();
            byEvent.computeIfAbsent(key, ignored -> new ArrayList<>()).add(record);
        }
        return byEvent;
    }

    /** Sort rank for an event prestige â€” majors first, regular last (spec: event-prestige). */
    private static int prestigeRank(String prestige) {
        return switch (prestige) {
            case "MAJOR" -> 0;
            case "TOUR_CHAMPIONSHIP" -> 1;
            case "SIGNATURE" -> 2;
            default -> 3; // REGULAR (and anything unmapped)
        };
    }

    /** Builds a scoring highlight from the event it was set in, with a realistic calendar date. */
    private static CareerRecordsDto.ScoringHighlight highlight(CareerEventRecord r, int scoreToPar, Integer round, Map<String, com.progolf.app.api.dto.TournamentCommercialDto> commercialHistory) {
        return new CareerRecordsDto.ScoringHighlight(scoreToPar, r.eventName(), r.location(), r.season(),
                displayDate(r.season(), r.week()), round, commercialHistory.get(commercialHistoryKey(r)));
    }

    /** Folds one event's grouped records into an {@link CareerRecordsDto.EventHistory} (results best-first). */
    private static CareerRecordsDto.EventHistory toEventHistory(String name, List<CareerEventRecord> group, Map<String, com.progolf.app.api.dto.TournamentCommercialDto> commercialHistory) {
        int wins = 0;
        int bestPosition = Integer.MAX_VALUE;
        for (CareerEventRecord r : group) {
            if (r.won()) {
                wins++;
            }
            bestPosition = Math.min(bestPosition, r.position());
        }
        // The most recent appearance supplies the display location/prestige/tier (group is chronological).
        CareerEventRecord latest = group.get(group.size() - 1);
        List<CareerRecordsDto.Result> results = new ArrayList<>(group.stream().map(r -> toResult(r, commercialHistory)).toList());
        results.sort(Comparator.comparingInt(CareerRecordsDto.Result::position)
                .thenComparingInt(CareerRecordsDto.Result::scoreToPar));
        return new CareerRecordsDto.EventHistory(name, latest.catalogueId(), latest.location(), latest.prestige(), latest.tier(),
                latest.tourTier(), group.size(), wins, bestPosition, results);
    }

    /** Projects one ledger record into its GraphQL result view (with a realistic calendar date). */
    private static CareerRecordsDto.Result toResult(CareerEventRecord r, Map<String, com.progolf.app.api.dto.TournamentCommercialDto> commercialHistory) {
        return new CareerRecordsDto.Result(r.season(), displayDate(r.season(), r.week()), r.position(),
                r.scoreToPar(), r.won(), r.madeCut(), r.location(), r.prize(), r.fairwaysHit(),
                r.fairwaysPossible(), r.greensInRegulation(), r.holesPlayed(), r.putts(), r.roundScores(),
                r.hostName(), r.hostRegion(), commercialHistory.get(commercialHistoryKey(r)));
    }

    /**
     * A realistic golf-calendar date for a (season, week) turn (spec: career-records realism): each season is
     * a calendar year from {@link WorldConstants#BASE_YEAR}, and week 1 is the first Thursday of April â€” the
     * same nominal Aprâ€“Oct window the season calendar renders â€” so records read like real tour dates rather
     * than the engine's continuous week clock. Returned as an ISO date string.
     */
    private static String displayDate(int season, int week) {
        int year = WorldConstants.BASE_YEAR + Math.max(0, season - 1);
        java.time.LocalDate seasonStart = java.time.LocalDate.of(year, 4, 1)
                .with(java.time.temporal.TemporalAdjusters.firstInMonth(java.time.DayOfWeek.THURSDAY));
        return seasonStart.plusWeeks(Math.max(0, week - 1)).toString();
    }

    /** The most recent {@code limit} world news items, most recent first (the between-events feedback feed). */
    public List<NewsEvent> recentNews(String ownerId, String sessionId, int limit) {
        List<NewsEvent> feed = required(ownerId, sessionId).world().newsFeed();
        int from = Math.max(0, feed.size() - Math.max(0, limit));
        List<NewsEvent> recent = new ArrayList<>(feed.subList(from, feed.size()));
        Collections.reverse(recent);
        return recent;
    }

    /**
     * The player's per-season statistics, one entry per season they actually competed in (season 1 through
     * the current season, skipping any with no counted events). Requires a player (callers guard with
     * {@link #hasPlayer}); the current, in-progress season is included as it accumulates.
     */
    public List<SeasonStatistics> playerSeasonStats(String ownerId, String sessionId) {
        World world = required(ownerId, sessionId).world();
        String id = requirePlayerId(world);
        List<SeasonStatistics> stats = new ArrayList<>();
        for (int season = 1; season <= world.currentSeason(); season++) {
            StatLine line = world.seasonStatisticsOf(id, season);
            if (line.events() > 0) {
                stats.add(new SeasonStatistics(id, season, line));
            }
        }
        return stats;
    }

    /**
     * The off-season review of a completed season (spec: player-experience â€” the end-of-season moment): the
     * player's season stat line, their world-ranking movement across it ({@code rankStart} â†’ {@code rankEnd}),
     * that season's development gains, and the season's news (prominence-sorted, the player's own milestones
     * included so the client can split them from the wider tour's). A null {@code season} defaults to the most
     * recently completed one (current season âˆ’ 1); returns null when no season has completed yet. Requires a
     * player (callers guard with {@link #hasPlayer}).
     */
    public SeasonReviewDto seasonReview(String ownerId, String sessionId, Integer season) {
        World world = required(ownerId, sessionId).world();
        String id = requirePlayerId(world);
        int reviewed = season != null ? season : world.currentSeason() - 1;
        if (reviewed < 1) {
            return null; // no completed season to review yet
        }

        List<RankingSnapshot> snapshots = world.rankingSnapshots();
        Integer rankEnd = snapshotPosition(snapshots, reviewed, id);
        Integer rankStart = snapshotPosition(snapshots, reviewed - 1, id);

        StatLine line = world.seasonStatisticsOf(id, reviewed);
        SeasonStatDto stats = new SeasonStatDto(reviewed, line.events(), line.wins(), line.topTens(),
                line.cuts(), line.bestFinish(), line.earnings());

        List<DevelopmentDeltaDto> development = world.playerDevelopmentReport().stream()
                .filter(c -> c.season() == reviewed)
                .map(c -> new DevelopmentDeltaDto(c.attribute().name(), c.delta(), c.season()))
                .toList();

        List<NewsItemDto> headlines = world.newsFeed().stream()
                .filter(n -> n.season() == reviewed)
                .sorted(Comparator.comparingInt(NewsEvent::prominence).reversed())
                .map(n -> new NewsItemDto(n.season(), n.type().name(), n.headline(), n.prominence(),
                        n.subjectGolferId().orElse(null)))
                .toList();

        return new SeasonReviewDto(reviewed, rankStart, rankEnd, stats, development, headlines, id);
    }

    /** The golfer's world-ranking position from a season's end-of-season snapshot (null if none/unranked). */
    private static Integer snapshotPosition(List<RankingSnapshot> snapshots, int season, String golferId) {
        if (season < 1 || season > snapshots.size()) {
            return null;
        }
        return snapshots.get(season - 1).positionOf(golferId).orElse(null);
    }

    /** The player's pending sponsorship offers awaiting a decision. */
    public List<SponsorshipOffer> pendingSponsorships(String ownerId, String sessionId) {
        return required(ownerId, sessionId).world().pendingSponsorships();
    }

    /** Accepts a pending sponsorship offer by index; returns false when the concurrent-agreement cap blocks it. */
    public boolean acceptSponsorship(String ownerId, String sessionId, int index) {
        synchronized(required(ownerId,sessionId).world()) {
            guardCommercialCheckpoint(ownerId,sessionId);
        return required(ownerId, sessionId).world().acceptSponsorship(index);
        }
    }

    /** The player's sponsorship book: the concurrency cap and the currently-active (signed) agreements. */
    public SponsorshipStatusDto sponsorshipStatus(String ownerId, String sessionId) {
        World world = required(ownerId, sessionId).world();
        int season = world.currentSeason();
        List<ActiveSponsorshipDto> active = world.activeSponsorships().stream()
                .map(a -> new ActiveSponsorshipDto(a.sponsor(), a.industry(), a.perSeasonPayment(),
                        a.lastActiveSeason() - season + 1))
                .toList();
        return new SponsorshipStatusDto(world.maxConcurrentSponsorships(), active);
    }

    // --- Player staff & equipment (spec: player-control) ---

    /** The player's staff candidates awaiting a hire decision. */
    public List<StaffMember> pendingStaffOffers(String ownerId, String sessionId) {
        return required(ownerId, sessionId).world().pendingStaffOffers();
    }

    /** The player's current support-team roster (spec: support-team). Requires a player (callers guard). */
    public List<StaffMember> playerStaff(String ownerId, String sessionId) {
        World world = required(ownerId, sessionId).world();
        return world.supportTeamOf(requirePlayerId(world)).members();
    }

    /** The player's current development focus as attribute enum names (empty when unset). */
    public List<String> playerDevelopmentFocus(String ownerId, String sessionId) {
        return required(ownerId, sessionId).world().playerDevelopmentFocus().stream()
                .map(Attribute::name).toList();
    }

    /** The player's golfer's development gains from its most recently developed season (for the report). */
    public List<DevelopmentDeltaDto> developmentReport(String ownerId, String sessionId) {
        return required(ownerId, sessionId).world().playerDevelopmentReport().stream()
                .map(c -> new DevelopmentDeltaDto(c.attribute().name(), c.delta(), c.season()))
                .toList();
    }

    /** The player's banked Development Points plus the cost-curve constants for client-side previews. */
    public PlayerDevelopmentDto playerDevelopment(String ownerId, String sessionId) {
        World world = required(ownerId, sessionId).world();
        int points = world.playerDevelopmentPoints();
        var options = world.playerDevelopmentOptions().stream()
                .map(option -> new AttributePurchaseOptionDto(option.attribute().name(), option.rating(),
                        option.potentialHeadroom(), option.nextCost(), option.remainingSeasonal(),
                        option.purchasable(), option.blockingReason().name()))
                .toList();
        return new PlayerDevelopmentDto(points, ProgressionConstants.POINTS_PER_RATING,
                ProgressionConstants.COST_GROWTH, ProgressionConstants.COST_REFERENCE, options);
    }

    /** Spends banked Development Points to raise the player's attributes; returns the new balance. */
    public int spendDevelopmentPoints(String ownerId, String sessionId, Map<Attribute, Integer> raises) {
        synchronized(required(ownerId,sessionId).world()) {
            guardCommercialCheckpoint(ownerId,sessionId);
        World world = required(ownerId, sessionId).world();
        world.spendDevelopmentPoints(raises);
        return world.playerDevelopmentPoints();
        }
    }

    /** Hires a pending staff candidate by index (if affordable). */
    public void hireStaff(String ownerId, String sessionId, int index) {
        synchronized(required(ownerId,sessionId).world()) {
            guardCommercialCheckpoint(ownerId,sessionId);
        required(ownerId, sessionId).world().hireStaff(index);
        }
    }

    /** Releases a current staff member of the player's team by role. */
    public void releaseStaff(String ownerId, String sessionId, StaffRole role) {
        synchronized(required(ownerId,sessionId).world()) {
            guardCommercialCheckpoint(ownerId,sessionId);
        required(ownerId, sessionId).world().releaseStaff(role);
        }
    }

    /** The player's equipment upgrade offers awaiting a purchase decision, fit-scored to their build. */
    public List<EquipmentItemDto> pendingEquipmentOffers(String ownerId, String sessionId) {
        World world = required(ownerId, sessionId).world();
        Attributes build = world.careerOf(requirePlayerId(world)).player().attributes();
        return world.pendingEquipmentOffers().stream().map(i -> equipmentDto(i, build)).toList();
    }

    /** Buys a pending equipment upgrade by index (if affordable). */
    public void buyEquipment(String ownerId, String sessionId, int index) {
        synchronized(required(ownerId,sessionId).world()) {
            guardCommercialCheckpoint(ownerId,sessionId);
        required(ownerId, sessionId).world().buyEquipment(index);
        }
    }

    /** The player's brand-deal offers awaiting a decision, each fit-scored to their build. */
    public List<EquipmentDealDto> pendingEquipmentDeals(String ownerId, String sessionId) {
        World world = required(ownerId, sessionId).world();
        Attributes build = world.careerOf(requirePlayerId(world)).player().attributes();
        return world.pendingEquipmentDeals().stream()
                .map(d -> dealDto(world,d, build, d.durationSeasons())).toList();
    }

    /** The player's active brand deal (with seasons remaining), or null when they are a free agent. */
    public EquipmentDealDto activeEquipmentDeal(String ownerId, String sessionId) {
        World world = required(ownerId, sessionId).world();
        EquipmentDeal deal = world.activeEquipmentDeal();
        if (deal == null) {
            return null;
        }
        Attributes build = world.careerOf(requirePlayerId(world)).player().attributes();
        return dealDto(world,deal, build, deal.seasonsRemaining(world.currentSeason()));
    }

    /** Signs a pending brand deal by index (pays the signing bonus, kits + equips the brand's bag, locks in). */
    public void acceptEquipmentDeal(String ownerId, String sessionId, int index) {
        synchronized(required(ownerId,sessionId).world()) {
            guardCommercialCheckpoint(ownerId,sessionId);
        throw new IllegalStateException("Use the stable equipment commercial decision");
        }
    }

    /** Projects a brand deal to its GraphQL view, scoring the brand's bias against the player's build. */
    private static EquipmentDealDto dealDto(World world, EquipmentDeal deal, Attributes build, int seasonsRemaining) {
        double gearFit = EquipmentFit.fit(deal.brand().characteristics(deal.gearTier()), build);
        return new EquipmentDealDto(deal.brand().displayName(), deal.signingBonus(), deal.perSeasonRetainer(),
                deal.durationSeasons(), deal.gearTier(), gearFit, seasonsRemaining,world.equipmentOfferId(deal),world.activeEquipmentDeal()!=null&&world.activeEquipmentDeal().equals(deal)
                        &&world.playerCommercial().equipmentBrandId()!=null?world.playerCommercial().equipmentBrandId():world.equipmentSponsor(deal));
    }

    /** Sets the player's loadout for a category to one of their owned items. */
    public void selectLoadoutItem(String ownerId, String sessionId, EquipmentItem item) {
        synchronized(required(ownerId,sessionId).world()) {
            guardCommercialCheckpoint(ownerId,sessionId);
        required(ownerId, sessionId).world().selectLoadoutItem(item);
        }
    }

    /** Every item the player currently owns, across all equipment categories, fit-scored to their build. */
    public List<EquipmentItemDto> playerEquipment(String ownerId, String sessionId) {
        World world = required(ownerId, sessionId).world();
        String id = requirePlayerId(world);
        Attributes build = world.careerOf(id).player().attributes();
        return world.equipmentInventoryOf(id).all().stream().map(i -> equipmentDto(i, build)).toList();
    }

    /** The item the player currently has selected in each equipment category, fit-scored to their build. */
    public List<EquipmentItemDto> playerLoadout(String ownerId, String sessionId) {
        World world = required(ownerId, sessionId).world();
        String id = requirePlayerId(world);
        Attributes build = world.careerOf(id).player().attributes();
        return world.tournamentLoadoutOf(id).selection().values().stream()
                .map(i -> equipmentDto(i, build)).toList();
    }

    /** Projects an equipment item to its GraphQL view, scoring its shape-fit against the player's build. */
    private static EquipmentItemDto equipmentDto(EquipmentItem i, Attributes build) {
        EquipmentCharacteristics c = i.characteristics();
        return new EquipmentItemDto(i.name(), i.category().name(), i.brand().displayName(), i.quality(), i.cost(),
                c.forgiveness(), c.power(), c.workability(), c.feel(), EquipmentFit.fit(c, build));
    }

    /**
     * Sets the player's loadout for a category to one of their owned items, addressed by category and name
     * (the handle the read model exposes). Throws if the player owns no such item in that category.
     */
    public void selectLoadoutItem(String ownerId, String sessionId, EquipmentCategory category, String name) {
        synchronized(required(ownerId,sessionId).world()) {
            guardCommercialCheckpoint(ownerId,sessionId);
        World world = required(ownerId, sessionId).world();
        EquipmentItem item = world.equipmentInventoryOf(requirePlayerId(world)).itemsIn(category).stream()
                .filter(i -> i.name().equals(name))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "The player owns no " + category + " item named '" + name + "'"));
        world.selectLoadoutItem(item);
        }
    }

    private String requirePlayerId(World world) {
        return world.playerGolferId()
                .orElseThrow(() -> new IllegalStateException("No player has been assigned to this world"));
    }

    // --- Playable event (spec: playable-event): the player plays their own tournament ---

    /** Whether the session is paused awaiting the player to play (or sim) their scheduled event. */
    public boolean hasPendingEvent(String ownerId, String sessionId) {
        return required(ownerId, sessionId).world().hasPendingPlayerEvent();
    }

    /**
     * The current shot situation in the player's event (the round or playoff hole they are playing), or
     * {@code null} when the event has been played to the end but not yet completed. A pending event can be
     * finished-but-awaiting-completion (all rounds/playoff played, {@link #completeEvent} not yet called);
     * the play surface reads this to decide whether to show the "finish event" step, so report no situation
     * rather than throwing "the event is complete".
     */
    public ShotSituation currentSituation(String ownerId, String sessionId) {
        PlayableEvent event = playerEvent(ownerId, sessionId);
        return event.isComplete() || event.phase() == PlayableEvent.Phase.REVIEW ? null : event.situation();
    }

    public RoundReviewDto roundReview(String ownerId, String sessionId) {
        World world = required(ownerId, sessionId).world();
        if (!world.hasPendingPlayerEvent()) return null;
        PlayableEvent event = world.playerEvent();
        synchronized (event) {
            PlayableEvent.ReviewView review = event.reviewView();
            if (review == null) return null;
            ConfirmedReview confirmed = confirmedReviews.get(sessionId);
            String checkpointState = confirmed == null || !confirmed.identity().equals(review.identity())
                    ? "LIVE_UNSAVED" : confirmed.restored() ? "RESTORED" : "SAVED";
            return ApiMapper.roundReview(review, world.currentEventScene().orElseThrow(),
                    world.currentScheduledTournament().orElseThrow(), checkpointState);
        }
    }

    /** Settled tournament facts while Finish Event is still pending; no career consumer runs on this read. */
    public FinishedEventDto finishedEvent(String ownerId, String sessionId) {
        World world = required(ownerId, sessionId).world();
        synchronized (world) {
            if (!world.playerEventAwaitingCompletion()) return null;
            PlayableEvent event = world.playerEvent();
            synchronized (event) {
                TournamentResult result = event.result();
                String playerId = requirePlayerId(world);
                TournamentResult.Finish finish = result.finishingOrder().stream()
                        .filter(f -> f.golfer().player().id().equals(playerId)).findFirst().orElseThrow();
                String milestone = finishedEventMilestone(world, event, finish, playerId);
                return ApiMapper.finishedEvent(event, result, world.currentEventScene().orElseThrow(),
                        world.currentScheduledTournament().orElseThrow(), world.currentSeason(), playerId, milestone);
            }
        }
    }

    private static String finishedEventMilestone(World world, PlayableEvent event,
                                                 TournamentResult.Finish finish, String playerId) {
        boolean won = event.result().winner().player().id().equals(playerId);
        CareerStatistics previous = world.careerOf(playerId).statistics();
        if (won && event.definition().prestige().isMajor() && previous.majorsWon() == 0) return "FIRST_MAJOR";
        if (won && previous.wins() == 0) return "FIRST_VICTORY";
        int previousBest = world.playerCareerRecords().stream().mapToInt(CareerEventRecord::position)
                .min().orElse(Integer.MAX_VALUE);
        if (finish.madeCut() && previousBest != Integer.MAX_VALUE && finish.position() < previousBest)
            return "CAREER_BEST";
        return null;
    }

    /** Session-owned progression status used by the guarded review mutation and focused service checks. */
    public PlayableEvent.ProgressStatus eventProgressStatus(String ownerId, String sessionId) {
        return playerEvent(ownerId, sessionId).progressStatus();
    }

    public PlayableEvent.BeginResult beginNextRound(String ownerId, String sessionId,
                                                    PlayableEvent.ReviewIdentity expected) {
        synchronized(required(ownerId,sessionId).world()) {
            guardCommercialCheckpoint(ownerId,sessionId);
        return playerEvent(ownerId, sessionId).beginNextRound(expected);
        }
    }

    /**
     * Presentation context for the player's pending event â€” its display name, place, and host course type â€”
     * or {@code null} when no event is pending. The play surface reads it to title the screen and choose a
     * scene backdrop.
     */
    public CurrentEventDto currentEvent(String ownerId, String sessionId) {
        return required(ownerId, sessionId).world().currentEventScene()
                .map(s -> new CurrentEventDto(s.name(), s.location(), s.courseType(), s.hostName(), s.hostRegion(),
                        s.date(), s.catalogueId(), s.venueId(), com.progolf.app.api.dto.TournamentCommercialDto.of(s.commercialIdentity())))
                .orElse(null);
    }

    /**
     * The geometry of a hole in the player's pending event for rendering (spec: web-hole-visualization) â€” the
     * current hole by default, or an explicit {@code holeNumber} (1..18) for pre-fetch, with the pin reflecting
     * the round in progress. {@code null} when the event has been played to the end (no live hole to render).
     */
    public PlayingHoleDto currentPlayingHole(String ownerId, String sessionId, Integer holeNumber) {
        PlayableEvent event = playerEvent(ownerId, sessionId);
        if (event.isComplete() || event.phase() == PlayableEvent.Phase.REVIEW) {
            return null;
        }
        GeneratedHole hole = holeNumber == null ? event.currentHole() : event.holeGeometry(holeNumber);
        PinPosition pin = holeNumber == null ? event.currentPin() : event.pinAt(holeNumber);
        // The hole's biome keys on the event's canonical scene token â€” the same token the scene backdrop uses â€”
        // so the illustration agrees with the event's name/place/photo (a links major renders as links, whatever
        // its randomly-assigned host course). Falls back to the raw host classification only if no event is pending.
        World world = required(ownerId, sessionId).world();
        String courseType = world.currentEventScene()
                .map(World.PendingEventScene::courseType)
                .orElseGet(() -> event.classification().name());
        String canonicalBiome = event.classification().name();
        var geometry = event.effectiveGeometry(hole.number());
        var ball = holeNumber == null ? event.currentBallState()
                : new com.progolf.sim.shot.BallState(geometry.tee(), com.progolf.sim.spatial.Surface.TEE_BOX);
        return ApiMapper.playingHole(hole, pin, courseType, canonicalBiome, world.courseGeneratorVersion(), ball, geometry,
                event.cupAt(hole.number()), event.effectiveWindForHole(hole.number()), event.puttingPolicy(),
                event.greenSurfaceAt(hole.number()), world.courseFamilyFor(event.classification()));
    }

    /** The live field leaderboard for the player's event. */
    public List<LeaderboardEntry> eventLeaderboard(String ownerId, String sessionId) {
        return playerEvent(ownerId, sessionId).leaderboard();
    }

    /** The player's current-round scorecard, or null when no round is in progress (playoff or event done). */
    public RoundScorecard currentScorecard(String ownerId, String sessionId) {
        return playerEvent(ownerId, sessionId).currentScorecard();
    }

    /** Plays the current shot in the player's event with the human's decision (club / target / risk). */
    public ShotOutcome playShot(String ownerId, String sessionId, ShotDecision decision) {
        synchronized(required(ownerId,sessionId).world()) {
            guardCommercialCheckpoint(ownerId,sessionId);
        return playerEvent(ownerId, sessionId).playShot(decision);
        }
    }

    /** Spatial human-shot entry point; stale revisions return without mutating event state. */
    public ShotSubmission playShot(String ownerId, String sessionId, BallStrikeIntent intent, String expectedRevision) {
        synchronized(required(ownerId,sessionId).world()) {
            guardCommercialCheckpoint(ownerId,sessionId);
        return playerEvent(ownerId, sessionId).playShot(intent, expectedRevision);
        }
    }

    /** Dedicated non-spatial putting route; stale revisions return without mutating event state. */
    public ShotSubmission playPutt(String ownerId, String sessionId, PuttIntent intent, String expectedRevision) {
        synchronized(required(ownerId,sessionId).world()) {
            guardCommercialCheckpoint(ownerId,sessionId);
        return playerEvent(ownerId, sessionId).playPutt(intent, expectedRevision);
        }
    }

    /** Backend integration seam for an explicitly physical-policy event; no GraphQL/frontend control is exposed yet. */
    public ShotSubmission playPhysicalPutt(String ownerId, String sessionId, PhysicalPuttIntent intent,
                                           String expectedRevision) {
        synchronized(required(ownerId,sessionId).world()) {
            guardCommercialCheckpoint(ownerId,sessionId);
        return playerEvent(ownerId, sessionId).playPhysicalPutt(intent, expectedRevision);
        }
    }

    /** Sims the current shot in the player's event. */
    public ShotOutcome simShot(String ownerId, String sessionId) {
        synchronized(required(ownerId,sessionId).world()) {
            guardCommercialCheckpoint(ownerId,sessionId);
        return playerEvent(ownerId, sessionId).simShot();
        }
    }

    /** Sims the rest of the current hole in the player's event. */
    public void simHole(String ownerId, String sessionId) {
        synchronized(required(ownerId,sessionId).world()) {
            guardCommercialCheckpoint(ownerId,sessionId);
        playerEvent(ownerId, sessionId).simHole();
        }
    }

    /** Sims the rest of the current round in the player's event. */
    public void simRound(String ownerId, String sessionId) {
        synchronized(required(ownerId,sessionId).world()) {
            guardCommercialCheckpoint(ownerId,sessionId);
        playerEvent(ownerId, sessionId).simRound();
        }
    }

    /** Sims the remainder of the player's event (all remaining rounds and any playoff). */
    public void simEvent(String ownerId, String sessionId) {
        synchronized(required(ownerId,sessionId).world()) {
            guardCommercialCheckpoint(ownerId,sessionId);
        playerEvent(ownerId, sessionId).simEvent();
        }
    }

    /** Whether the player made the cut in their event (valid once the second round and cut are played). */
    public Boolean playerMadeCut(String ownerId, String sessionId) {
        PlayableEvent event = playerEvent(ownerId, sessionId);
        return switch (event.cutStatus()) {
            case PENDING, NOT_APPLICABLE -> null;
            case MADE -> true;
            case MISSED -> false;
        };
    }

    /**
     * The situational pressure [0,1] the player currently feels in their event (spec: shot-resolution
     * pressure) â€” non-zero only on the closing rounds when in contention, peak in a playoff. Null when no
     * event is pending. The play surface reads it to explain why the final rounds are harder.
     */
    public Double playerPressure(String ownerId, String sessionId) {
        if (!hasPendingEvent(ownerId, sessionId)) {
            return null;
        }
        return playerEvent(ownerId, sessionId).currentPressure();
    }

    /** Completes the player's finished event so its result counts and the paused week resumes, then autosaves. */
    public void completeEvent(String ownerId, String sessionId) {
        synchronized(required(ownerId,sessionId).world()) {
            guardCommercialCheckpoint(ownerId,sessionId);
        WorldSession session = required(ownerId, sessionId);
        synchronized (session.world()) {
            if(!session.world().hasPendingPlayerEvent()||!session.world().playerEvent().isComplete())
                throw new IllegalStateException("The player event must be complete before recording its result");
            try { session.world().completePlayerEvent(); }
            catch(RuntimeException | Error partial) {commercialCheckpoints.put(sessionId,"partial/lifecycle");throw partial;}
            try {
                checkpointLifecycle(ownerId, sessionId);
            } catch (RuntimeException | Error checkpointFailure) {
                throw new CompletedWithoutAutosaveException("Player event", checkpointFailure);
            }
        }
        }
    }

    private PlayableEvent playerEvent(String ownerId, String sessionId) {
        return required(ownerId, sessionId).world().playerEvent();
    }

    /**
     * The session with the given id, but only if it belongs to {@code ownerId}. An unknown session and one
     * owned by a different user are indistinguishable â€” both are not-found â€” so a session's existence is
     * never revealed to a non-owner (spec: resource-ownership).
     */
    private WorldSession required(String ownerId, String id) {
        WorldSession session = sessions.get(id);
        if (session == null || !session.ownerId().equals(ownerId)) {
            throw new WorldSessionNotFoundException(id);
        }
        return session;
    }

    private final ConcurrentMap<String,String> commercialCheckpoints = new ConcurrentHashMap<>();
    public com.progolf.app.api.dto.CommercialDto.Checkpoint commercialCheckpoint(String owner,String id) {
        required(owner,id);
        return new com.progolf.app.api.dto.CommercialDto.Checkpoint(commercialCheckpoints.containsKey(id));
    }
    public void guardCommercialCheckpoint(String owner, String id) {
        required(owner,id);
        if(commercialCheckpoints.containsKey(id))
            throw new IllegalStateException("Commercial decision applied but checkpoint pending. Retry in Sponsorships or reload the last saved career.");
    }
    public com.progolf.app.api.dto.CommercialDto commercialOverview(String owner, String id, String golferId) {
        var session=required(owner,id); var w=session.world();
        synchronized(w) {
            String g=golferId==null?requirePlayerId(w):golferId;
            if(w.careerOf(g)==null)throw new IllegalArgumentException("Golfer unavailable");
            var a=w.financialAccountOf(g); var b=a.commercial(); boolean player=w.playerGolferId().filter(g::equals).isPresent();
            double recovery=-a.ledger().stream().filter(e->e.type()==com.progolf.sim.economy.TransactionType.COMMERCIAL_RECOVERY).mapToDouble(e->e.amount()).sum();
            var finance=new com.progolf.app.api.dto.CommercialDto.Finance(a.tournamentEarnings(),a.sponsorshipIncome(),a.sponsorshipIncome()-recovery,recovery,
                    a.careerEarnings(),a.careerExpenses(),a.availableFunds(),player?a.ledger().stream().skip(Math.max(0,a.ledger().size()-100)).map(e->new com.progolf.app.api.dto.CommercialDto.Entry(e.sequence(),e.date().toString(),e.type().name(),e.amount(),e.resultingBalance(),e.description())).toList():List.of());
            return new com.progolf.app.api.dto.CommercialDto(w.commercialTurn(),w.commercialWeeks(),w.commercialStanding(g),commercialCheckpoints.containsKey(id),
                player&&!commercialCheckpoints.containsKey(id)&&!w.hasPendingPlayerEvent(),
                player?b.offers().stream().map(o->new com.progolf.app.api.dto.CommercialDto.Offer(com.progolf.app.api.dto.CommercialDto.Terms.of(o.terms()),o.revision(),o.deadline(),o.status(),o.negotiated(),o.predecessor())).toList():List.of(),
                b.agreements().stream().map(c->new com.progolf.app.api.dto.CommercialDto.Agreement(com.progolf.app.api.dto.CommercialDto.Terms.of(c.terms()),c.revision(),c.status(),c.satisfaction(),c.warningTurn(),c.progress().events(),c.progress().cuts(),c.progress().wins(),c.renewals(),c.reason(),b.recovery(c.terms().id(),w.commercialTurn())/100.0,b.earnedRetainer(c.terms().id(),w.commercialTurn())/100.0,b.earnedBonus(c.terms().id(),w.commercialTurn())/100.0)).toList(),
                player?b.notices().stream().map(n->new com.progolf.app.api.dto.CommercialDto.Notice(n.id(),n.text(),n.turn(),n.read())).toList():List.of(),finance,
                player&&w.activeEquipmentDeal()!=null?b.equipmentBrandId():null,
                player?b.equipmentHistory().stream().map(e->new com.progolf.app.api.dto.CommercialDto.Endorsement(e.id(),e.brandId(),e.mechanicalProfile(),e.startSeason(),e.endSeason(),e.annual(),e.signing(),e.status(),e.reason())).toList():List.of());
        }
    }
    public com.progolf.app.api.dto.CommercialDto.Outcome commercialDecision(String owner, String id,
            String request, String target, int revision, String action) {
        var s=required(owner,id); var w=s.world();
        var observed=seasonAdvanceOperations.get(id);
        if(observed!=null&&observed.state()==SeasonAdvanceOperation.State.RUNNING)
            throw new IllegalStateException("Commercial decisions are unavailable while a season simulation is running");
        synchronized(w) {
            var op=seasonAdvanceOperations.get(id);
            if(op!=null&&op.state()!=SeasonAdvanceOperation.State.COMPLETED)
                throw new IllegalStateException("Season simulation must complete and be saved before commercial decisions");
            if(w.hasPendingPlayerEvent())throw new IllegalStateException("Complete the current event before commercial decisions");
            var book=w.playerCommercial();
            String payload=target+"/"+revision+"/"+action;
            var old=book.receipt(request);
            if(old!=null&&!old.payload().equals(payload))throw new IllegalArgumentException("Request ID payload conflict");
            if(commercialCheckpoints.containsKey(id)) {
                if(!commercialCheckpoints.get(id).equals(request))guardCommercialCheckpoint(owner,id);
                return retryCommercialCheckpoint(owner,id);
            }
            if(old!=null)return new com.progolf.app.api.dto.CommercialDto.Outcome(request,"DURABLE",old.outcome()+" — saved");
            if(request==null||request.isBlank()||request.length()>120)throw new IllegalArgumentException("Request ID required");
            if(action.equals("ACCEPT_EQUIPMENT")) {
                if(revision!=1)throw new IllegalArgumentException("Stale equipment offer revision");
                var offers=w.pendingEquipmentDeals();int index=-1;
                for(int i=0;i<offers.size();i++)if(w.equipmentOfferId(offers.get(i)).equals(target))index=i;
                if(index<0)throw new IllegalArgumentException("Equipment offer unavailable");
                var deal=offers.get(index);
                if(!book.compatible(com.progolf.sim.economy.CommercialSector.GOLF_EQUIPMENT.id(),w.commercialTurn(),deal.lastActiveSeason()*w.commercialWeeks()))
                    throw new IllegalArgumentException("Equipment sector reserved");
                commercialCheckpoints.put(id,request);
                w.acceptEquipmentDeal(index);
                book.receipt(new com.progolf.sim.economy.SponsorshipBook.Decision(request,payload,"APPLIED",target));
            } else {
                // Domain validation happens before money/state writes. Block on unexpected partial failure too.
                try {
                    var decision=book.command(request,target,revision,action,w.commercialTurn(),w.financialAccountOf(requirePlayerId(w)),w.currentDate());
                    if(action.equals("ACCEPT"))w.announceCommercial(requirePlayerId(w),decision.agreementId());
                }
                catch(IllegalArgumentException rejected) { throw rejected; }
                catch(RuntimeException failure) { commercialCheckpoints.put(id,request); throw failure; }
                commercialCheckpoints.put(id,request);
            }
            return retryCommercialCheckpoint(owner,id);
        }
    }
    public com.progolf.app.api.dto.CommercialDto.Outcome retryCommercialCheckpoint(String owner, String id) {
        var s=required(owner,id);var w=s.world();
        synchronized(w) {
            String request=commercialCheckpoints.get(id);
            if(request==null)return new com.progolf.app.api.dto.CommercialDto.Outcome("","DURABLE","No checkpoint outstanding");
            if(w.playerCommercial().receipt(request)==null)
                return new com.progolf.app.api.dto.CommercialDto.Outcome(request,"RELOAD_REQUIRED","Unexpected partial processing: reload the last saved career");
            try {
                // A failed call can have committed its atomic move before returning an error.
                try {
                    var stored=saveStore.loadVersioned(owner,AUTOSAVE_ID).game();
                    String player=requirePlayerId(w);
                    var account=stored.snapshot().accounts().get(player);
                    if(s.careerLineageId().equals(stored.careerLineageId())&&stored.autosaveGeneration()==s.autosaveGeneration()+1
                            &&account!=null&&account.commercial()!=null
                            &&w.playerCommercial().receipt(request).equals(account.commercial().decisions().get(request))) {
                        sessions.put(id,new WorldSession(id,owner,s.seed(),w,s.originSaveId(),s.originRevision(),s.careerLineageId(),stored.autosaveGeneration()));
                        commercialCheckpoints.remove(id);
                        seasonAdvanceOperations.computeIfPresent(id,(key,op)->op.state()==SeasonAdvanceOperation.State.COMPLETED_UNSAVED?op.completed(w.currentSeason()):op);
                        return new com.progolf.app.api.dto.CommercialDto.Outcome(request,"DURABLE","Checkpoint reconciled");
                    }
                } catch(SaveNotFoundException absent) { /* first checkpoint */ }
                saveAutosave(owner,s);
                commercialCheckpoints.remove(id);
                        seasonAdvanceOperations.computeIfPresent(id,(key,op)->op.state()==SeasonAdvanceOperation.State.COMPLETED_UNSAVED?op.completed(w.currentSeason()):op);
                return new com.progolf.app.api.dto.CommercialDto.Outcome(request,"DURABLE",w.playerCommercial().receipt(request).outcome()+" — saved");
            } catch(RuntimeException failure) {
                LOG.warn("Commercial checkpoint pending for {}: {}",id,failure.toString());
                return new com.progolf.app.api.dto.CommercialDto.Outcome(request,"APPLIED_CHECKPOINT_PENDING",
                        "Applied in memory, not confirmed saved. Retry checkpoint or reload; further career changes are blocked. "+failure.getMessage());
            }
        }
    }

    private void checkpointLifecycle(String owner,String id) {
        var w=required(owner,id).world();
        if(w.hasPendingPlayerEvent())return;
        if(w.playerGolferId().isEmpty()){saveAutosave(owner,required(owner,id));return;}
        String request="lifecycle/"+UUID.randomUUID();
        w.playerCommercial().receipt(new com.progolf.sim.economy.SponsorshipBook.Decision(request,"lifecycle","APPLIED",null));
        commercialCheckpoints.put(id,request);
        var result=retryCommercialCheckpoint(owner,id);
        if(!result.status().equals("DURABLE"))throw new IllegalStateException(result.message());
    }
}
