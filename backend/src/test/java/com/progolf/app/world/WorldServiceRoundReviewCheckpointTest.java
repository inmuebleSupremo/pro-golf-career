package com.progolf.app.world;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.progolf.app.api.dto.RoundReviewDto;
import com.progolf.app.api.ApiMapper;
import com.progolf.app.persistence.FilesystemSaveGameStore;
import com.progolf.app.persistence.SaveConflictException;
import com.progolf.app.persistence.SaveException;
import com.progolf.app.persistence.SaveGame;
import com.progolf.sim.play.PlayableEvent;
import com.progolf.sim.player.Archetype;
import com.progolf.sim.player.Nationality;
import com.progolf.sim.tournament.LeaderboardEntry;
import com.progolf.sim.world.World;
import com.progolf.sim.world.WorldConfig;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class WorldServiceRoundReviewCheckpointTest {

    private static final String OWNER = "review-owner";
    private static final String SAVE = "career-review";
    private static final WorldConfig SMALL = new WorldConfig(40, 6, 3, 20, 4);

    @TempDir Path directory;

    private WorldService service() {
        return new WorldService(new FilesystemSaveGameStore(directory.toString()));
    }

    private long savedBytes() throws IOException {
        try (var files = Files.walk(directory)) {
            return files.filter(path -> path.toString().endsWith(".json"))
                    .mapToLong(path -> {
                        try { return Files.size(path); } catch (IOException e) { throw new RuntimeException(e); }
                    }).sum();
        }
    }

    private String pendingReview(WorldService service) {
        // This deterministic player survives the cut under the corrected strategic coordinates.
        WorldSession session = service.create(OWNER, 12L, SMALL);
        service.createPlayer(OWNER, session.id(), "Review", "Golfer", Nationality.GBR, 19,
                Archetype.POWER_HITTER);
        service.save(OWNER, session.id(), SAVE);
        int weeks = 0;
        while (!service.hasPendingEvent(OWNER, session.id()) && weeks++ < 40) {
            service.advanceWeek(OWNER, session.id());
        }
        assertThat(service.hasPendingEvent(OWNER, session.id())).isTrue();
        service.simRound(OWNER, session.id());
        assertThat(service.status(OWNER, session.id()).pendingEventPhase()).isEqualTo("REVIEW");
        return session.id();
    }

    @Test
    void explicitReviewSaveRestoresRoundEvidenceAndContinuesIdentically() throws IOException {
        WorldService service = service();
        String id = pendingReview(service);
        RoundReviewDto review = service.roundReview(OWNER, id);
        assertThat(review).isNotNull();
        assertThat(review.completedRound()).isEqualTo(1);
        assertThat(review.nextRound()).isEqualTo(2);
        assertThat(review.remainingRounds()).isEqualTo(3);
        assertThat(review.holesInNextRound()).isEqualTo(18);
        assertThat(review.totalRemainingHoles()).isEqualTo(54);
        assertThat(review.cutStatus()).isEqualTo("PENDING");
        assertThat(review.checkpointState()).isEqualTo("LIVE_UNSAVED");
        assertThat(review.standingsLabel()).isEqualTo("After R1");
        assertThat(review.roundStrokes()).isEqualTo(review.completedRounds().getLast().strokes());
        assertThat(review.roundToPar()).isEqualTo(review.completedRounds().getLast().toPar());
        assertThat(review.completedRounds().getLast().holes()).hasSize(18);
        assertThat(review.leaderboard()).allMatch(row -> row.roundsPlayed() == 1);
        var playerRow = review.leaderboard().stream()
                .filter(row -> row.golfer().id().equals(review.playerGolferId())).findFirst().orElseThrow();
        assertThat(playerRow.score()).isEqualTo(review.cumulativeToPar());
        assertThat(playerRow.position()).isEqualTo(review.position());
        assertThat(service.currentSituation(OWNER, id)).isNull();
        assertThat(service.playerMadeCut(OWNER, id)).isNull();

        // Entering review did not rewrite the named slot or create a review autosave.
        assertThat(service.listSaves(OWNER)).hasSize(1);
        assertThat(new FilesystemSaveGameStore(directory.toString()).load(OWNER, SAVE)
                .snapshot().reviewCheckpoint()).isNull();
        long cleanBytes = savedBytes();
        assertThatThrownBy(() -> service.save(OWNER, id, WorldService.AUTOSAVE_ID))
                .isInstanceOf(IllegalStateException.class);

        service.saveCareer(OWNER, id);
        assertThat(service.roundReview(OWNER, id).checkpointState()).isEqualTo("SAVED");
        assertThat(service.status(OWNER, id).lastConfirmedReviewRound()).isEqualTo(1);
        var stored = new FilesystemSaveGameStore(directory.toString()).load(OWNER, SAVE);
        assertThat(stored.snapshot().reviewCheckpoint()).isNotNull();
        assertThat(stored.snapshot().reviewCheckpoint().playerEvent().playerRounds()).hasSize(1);
        long payloadBytes = savedBytes();
        assertThat(payloadBytes).isPositive().isLessThan(256L * 1024 * 1024);
        System.out.println("Review checkpoint fixture bytes: clean=" + cleanBytes + ", after R1=" + payloadBytes);

        WorldService restarted = service();
        WorldSession restored = restarted.load(OWNER, SAVE);
        assertThat(restarted.status(OWNER, restored.id()).pendingEventPhase()).isEqualTo("REVIEW");
        assertThat(restarted.roundReview(OWNER, restored.id()).checkpointState()).isEqualTo("RESTORED");
        assertThat(restarted.roundReview(OWNER, restored.id())).usingRecursiveComparison()
                .ignoringFields("checkpointState").isEqualTo(review);
        assertThat(restored.world().snapshot().reviewCheckpoint().playerEvent())
                .isEqualTo(stored.snapshot().reviewCheckpoint().playerEvent());
        assertThat(restored.world().snapshot().reviewCheckpoint().tournament())
                .isEqualTo(stored.snapshot().reviewCheckpoint().tournament());

        var identity = new PlayableEvent.ReviewIdentity(review.tournamentId(), review.completedRound());
        assertThat(restarted.beginNextRound(OWNER, restored.id(), identity))
                .isEqualTo(PlayableEvent.BeginResult.BEGUN);
        assertThat(restarted.beginNextRound(OWNER, restored.id(), identity))
                .isEqualTo(PlayableEvent.BeginResult.ALREADY_BEGUN);
        assertThat(restarted.status(OWNER, restored.id()).pendingEventPhase()).isEqualTo("ROUND");
        assertThat(restarted.status(OWNER, restored.id()).lastConfirmedReviewRound()).isEqualTo(1);
        assertThat(restarted.currentSituation(OWNER, restored.id()).holeNumber()).isEqualTo(1);
        assertThatThrownBy(() -> restarted.saveCareer(OWNER, restored.id()))
                .isInstanceOf(IllegalStateException.class);
        assertThat(service().load(OWNER, SAVE).world().playerEvent().phase())
                .isEqualTo(PlayableEvent.Phase.REVIEW);

        World live = service.get(OWNER, id).world();
        assertThat(live.playerEvent().beginNextRound(identity)).isEqualTo(PlayableEvent.BeginResult.BEGUN);
        live.playerEvent().simEvent();
        restored.world().playerEvent().simEvent();
        live.completePlayerEvent();
        restored.world().completePlayerEvent();
        assertThat(restored.world().snapshot()).isEqualTo(live.snapshot());
    }

    @Test
    void laterCutReviewRestoresAndStaleNamedSaveIsRejectedWithoutClosingLiveSession() throws IOException {
        WorldService service = service();
        String id = pendingReview(service);
        var first = service.roundReview(OWNER, id);
        service.beginNextRound(OWNER, id, new PlayableEvent.ReviewIdentity(first.tournamentId(), 1));
        service.simRound(OWNER, id);
        var second = service.roundReview(OWNER, id);
        assertThat(second.completedRound()).isEqualTo(2);
        assertThat(second.cutStatus()).isEqualTo("MADE");
        assertThat(second.completedRounds()).hasSize(2);
        assertThat(second.leaderboard()).allMatch(row -> row.roundsPlayed() == 2);
        service.saveCareer(OWNER, id);

        WorldService staleService = service();
        String staleId = staleService.load(OWNER, SAVE).id();
        assertThat(staleService.roundReview(OWNER, staleId)).usingRecursiveComparison()
                .ignoringFields("checkpointState").isEqualTo(second);
        var firstWrite = new FilesystemSaveGameStore(directory.toString()).load(OWNER, SAVE).snapshot();
        service.saveCareer(OWNER, id); // advances the named-slot revision
        assertThat(new FilesystemSaveGameStore(directory.toString()).load(OWNER, SAVE).snapshot())
                .isEqualTo(firstWrite); // explicit retry after a lost response writes the same review facts
        assertThatThrownBy(() -> staleService.saveCareer(OWNER, staleId))
                .isInstanceOf(SaveConflictException.class);
        assertThat(staleService.status(OWNER, staleId).pendingEventPhase()).isEqualTo("REVIEW");
        assertThat(staleService.roundReview(OWNER, staleId)).usingRecursiveComparison()
                .ignoringFields("checkpointState").isEqualTo(second);

        service.beginNextRound(OWNER, id, new PlayableEvent.ReviewIdentity(second.tournamentId(), 2));
        service.simRound(OWNER, id);
        assertThat(service.roundReview(OWNER, id).completedRound()).isEqualTo(3);
        service.saveCareer(OWNER, id);
        long roundThreeBytes = savedBytes();
        assertThat(roundThreeBytes).isLessThan(256L * 1024 * 1024);
        System.out.println("Review checkpoint fixture bytes: after R3=" + roundThreeBytes);
        WorldService roundThreeRestore = service();
        String roundThreeId = roundThreeRestore.load(OWNER, SAVE).id();
        assertThat(roundThreeRestore.roundReview(OWNER, roundThreeId)).usingRecursiveComparison()
                .ignoringFields("checkpointState").isEqualTo(service.roundReview(OWNER, id));
    }

    @Test
    void failedExplicitWriteRetainsLiveReviewAndDoesNotAdvanceSaveRevision() {
        class RejectingStore extends FilesystemSaveGameStore {
            boolean reject;
            RejectingStore(String path) { super(path); }
            @Override
            public String saveIfUnchanged(String owner, String saveId, String expectedRevision, SaveGame game) {
                if (reject) throw new SaveException("fixture write failure");
                return super.saveIfUnchanged(owner, saveId, expectedRevision, game);
            }
        }
        RejectingStore store = new RejectingStore(directory.toString());
        WorldService service = new WorldService(store);
        String id = pendingReview(service);
        String revision = service.get(OWNER, id).originRevision();
        store.reject = true;
        assertThatThrownBy(() -> service.saveCareer(OWNER, id))
                .isInstanceOf(SaveException.class).hasMessageContaining("fixture write failure");
        assertThat(service.get(OWNER, id).originRevision()).isEqualTo(revision);
        assertThat(service.status(OWNER, id).pendingEventPhase()).isEqualTo("REVIEW");
        assertThat(service.roundReview(OWNER, id).checkpointState()).isEqualTo("LIVE_UNSAVED");
        assertThat(store.load(OWNER, SAVE).snapshot().reviewCheckpoint()).isNull();
        store.reject = false;
        service.saveCareer(OWNER, id);
        assertThat(store.load(OWNER, SAVE).snapshot().reviewCheckpoint()).isNotNull();
    }

    @Test
    void laterCompletionAutosaveAndNamedSaveSupersedeTheOldReviewSafely() {
        WorldService service = service();
        String id = pendingReview(service);
        var review = service.roundReview(OWNER, id);
        service.saveCareer(OWNER, id);
        WorldService staleService = service();
        String staleId = staleService.load(OWNER, SAVE).id();

        service.beginNextRound(OWNER, id, new PlayableEvent.ReviewIdentity(review.tournamentId(), 1));
        service.simEvent(OWNER, id);
        service.completeEvent(OWNER, id);
        assertThat(service.hasPendingEvent(OWNER, id)).isFalse();
        FilesystemSaveGameStore store = new FilesystemSaveGameStore(directory.toString());
        assertThat(store.load(OWNER, WorldService.AUTOSAVE_ID).snapshot().reviewCheckpoint()).isNull();
        assertThat(store.load(OWNER, SAVE).snapshot().reviewCheckpoint()).isNotNull();
        assertThat(service.status(OWNER, id).lastConfirmedReviewRound()).isEqualTo(1);

        service.saveCareer(OWNER, id); // new clean-boundary named save replaces the old review checkpoint
        assertThat(store.load(OWNER, SAVE).snapshot().reviewCheckpoint()).isNull();
        assertThat(service.status(OWNER, id).lastConfirmedReviewRound()).isNull();
        assertThatThrownBy(() -> staleService.saveCareer(OWNER, staleId))
                .isInstanceOf(SaveConflictException.class);
        assertThat(staleService.status(OWNER, staleId).pendingEventPhase()).isEqualTo("REVIEW");
    }

    @Test
    void tiedLeadAndOutrightLeadUseCompetitionPositionsWithoutInventedMargins() {
        WorldService service = service();
        String id = pendingReview(service);
        World world = service.get(OWNER, id).world();
        var source = world.playerEvent().reviewView();
        var player = source.leaderboard().stream()
                .filter(row -> row.golfer().player().id().equals(source.playerGolferId()))
                .findFirst().orElseThrow();
        var other = source.leaderboard().stream()
                .filter(row -> !row.golfer().player().id().equals(source.playerGolferId()))
                .findFirst().orElseThrow();
        var scene = world.currentEventScene().orElseThrow();
        var occurrence = world.currentScheduledTournament().orElseThrow();
        int score = player.score();
        var tied = new PlayableEvent.ReviewView(source.identity(), source.definition(), source.playerRounds(),
                List.of(new LeaderboardEntry(1, other.golfer(), score, 1),
                        new LeaderboardEntry(1, player.golfer(), score, 1)),
                source.cutStatus(), source.playerGolferId());
        RoundReviewDto tiedDto = ApiMapper.roundReview(tied, scene, occurrence, "LIVE_UNSAVED");
        assertThat(tiedDto.tiedPosition()).isTrue();
        assertThat(tiedDto.strokesBehind()).isZero();
        assertThat(tiedDto.leadMargin()).isZero();

        var outright = new PlayableEvent.ReviewView(source.identity(), source.definition(), source.playerRounds(),
                List.of(new LeaderboardEntry(1, player.golfer(), score, 1),
                        new LeaderboardEntry(2, other.golfer(), score + 3, 1)),
                source.cutStatus(), source.playerGolferId());
        RoundReviewDto outrightDto = ApiMapper.roundReview(outright, scene, occurrence, "LIVE_UNSAVED");
        assertThat(outrightDto.tiedPosition()).isFalse();
        assertThat(outrightDto.leadMargin()).isEqualTo(3);
    }
}
