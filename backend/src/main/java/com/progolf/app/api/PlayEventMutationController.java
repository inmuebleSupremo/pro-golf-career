package com.progolf.app.api;

import com.progolf.app.api.dto.ShotDecisionInput;
import com.progolf.app.api.dto.BallStrikeIntentInput;
import com.progolf.app.api.dto.ShotSubmissionDto;
import com.progolf.app.api.dto.ShotOutcomeDto;
import com.progolf.app.api.dto.WorldStatusDto;
import com.progolf.app.api.dto.BeginNextRoundDto;
import com.progolf.app.api.dto.PhysicalPuttIntentInput;
import com.progolf.sim.shot.PuttIntent;
import com.progolf.app.auth.AuthenticatedUser;
import com.progolf.app.world.WorldService;
import com.progolf.sim.play.PlayableEvent;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.stereotype.Controller;

/**
 * The GraphQL playable-event mutations (capability graphql-api): play or sim the player's paused event.
 * Playing/simming a shot returns the resolved outcome; completing the event resumes the paused week and
 * returns the new world status. Acting off-event throws in the engine and surfaces as a BAD_REQUEST error.
 */
@Controller
public class PlayEventMutationController {

    private final WorldService worldService;

    public PlayEventMutationController(WorldService worldService) {
        this.worldService = worldService;
    }

    @MutationMapping
    public ShotSubmissionDto playShot(@Argument String id, @Argument BallStrikeIntentInput intent) {
        return ApiMapper.submission(worldService.playShot(AuthenticatedUser.requireId(), id,
                ApiMapper.ballStrikeIntent(intent), intent.expectedShotRevision()));
    }

    @MutationMapping
    public ShotSubmissionDto playPutt(@Argument String id, @Argument String expectedShotRevision) {
        return ApiMapper.submission(worldService.playPutt(AuthenticatedUser.requireId(), id, new PuttIntent(), expectedShotRevision));
    }

    @MutationMapping
    public ShotSubmissionDto playPhysicalPutt(@Argument String id, @Argument PhysicalPuttIntentInput intent) {
        return ApiMapper.submission(worldService.playPhysicalPutt(AuthenticatedUser.requireId(), id,
                ApiMapper.physicalPuttIntent(intent), intent.expectedShotRevision()));
    }

    @MutationMapping
    public ShotOutcomeDto simShot(@Argument String id) {
        return ApiMapper.shotOutcome(worldService.simShot(AuthenticatedUser.requireId(), id));
    }

    @MutationMapping
    public boolean simHole(@Argument String id) {
        worldService.simHole(AuthenticatedUser.requireId(), id);
        return true;
    }

    @MutationMapping
    public boolean simRound(@Argument String id) {
        worldService.simRound(AuthenticatedUser.requireId(), id);
        return true;
    }

    @MutationMapping
    public boolean simEvent(@Argument String id) {
        worldService.simEvent(AuthenticatedUser.requireId(), id);
        return true;
    }

    @MutationMapping
    public BeginNextRoundDto beginNextRound(@Argument String id, @Argument Long expectedTournamentId,
                                             @Argument Integer expectedCompletedRound) {
        String owner = AuthenticatedUser.requireId();
        var outcome = worldService.beginNextRound(owner, id,
                new PlayableEvent.ReviewIdentity(expectedTournamentId, expectedCompletedRound));
        return new BeginNextRoundDto(outcome.name(), worldService.status(owner, id));
    }

    @MutationMapping
    public WorldStatusDto completeEvent(@Argument String id) {
        String owner = AuthenticatedUser.requireId();
        worldService.completeEvent(owner, id);
        return worldService.status(owner, id);
    }
}
