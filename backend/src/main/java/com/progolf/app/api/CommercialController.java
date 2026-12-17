package com.progolf.app.api;

import com.progolf.app.api.dto.CommercialDto;
import com.progolf.app.auth.AuthenticatedUser;
import com.progolf.app.world.WorldService;
import org.springframework.graphql.data.method.annotation.*;
import org.springframework.stereotype.Controller;

@Controller
public class CommercialController {
    private final WorldService worlds;
    public CommercialController(WorldService worlds) { this.worlds=worlds; }
    @QueryMapping public CommercialDto.Checkpoint commercialCheckpoint(@Argument String id) {
        return worlds.commercialCheckpoint(AuthenticatedUser.requireId(),id);
    }
    @QueryMapping public CommercialDto commercialOverview(@Argument String id, @Argument String golferId) {
        return worlds.commercialOverview(AuthenticatedUser.requireId(),id,golferId);
    }
    @MutationMapping public CommercialDto.Outcome commercialDecision(@Argument String id, @Argument String requestId,
            @Argument String targetId, @Argument int revision, @Argument String action) {
        return worlds.commercialDecision(AuthenticatedUser.requireId(),id,requestId,targetId,revision,action);
    }
    @MutationMapping public CommercialDto.Outcome retryCommercialCheckpoint(@Argument String id) {
        return worlds.retryCommercialCheckpoint(AuthenticatedUser.requireId(),id);
    }
}
