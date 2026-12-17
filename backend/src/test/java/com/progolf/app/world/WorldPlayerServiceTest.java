package com.progolf.app.world;

import static org.assertj.core.api.Assertions.assertThat;

import com.progolf.sim.core.Attribute;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/** player-control spec: a human plays a turn through the application's service boundary. */
@SpringBootTest
class WorldPlayerServiceTest {

    private static final String OWNER = "owner-player-test";

    @Autowired
    private WorldService worldService;

    @Test
    void aPlayerTakesATurnThroughTheService() {
        WorldSession session = worldService.create(OWNER,42L,new com.progolf.sim.world.WorldConfig(40,6,3,20,4));
        String golferId=worldService.createPlayer(OWNER,session.id(),"Turn","Player",com.progolf.sim.player.Nationality.USA,20,com.progolf.sim.player.Archetype.ALL_ROUNDER);

        // Configure the player's golfer, then advance.
        worldService.setDevelopmentFocus(OWNER, session.id(), List.of(Attribute.PUTTING_ACCURACY));
        worldService.setResting(OWNER, session.id(), false);
        worldService.advanceSeason(OWNER, session.id());

        // Offers await the player's decision; accepting one signs it.
        var offer=session.world().playerCommercial().offers().stream().filter(o->o.status().equals("OPEN")).findFirst().orElseThrow();
        assertThat(worldService.commercialDecision(OWNER,session.id(),"turn-accept",offer.terms().id(),offer.revision(),"ACCEPT").status()).isEqualTo("DURABLE");
        assertThat(session.world().playerCommercial().agreements()).anyMatch(a->a.terms().id().equals(offer.terms().id()));

        // The turn advanced the world.
        assertThat(worldService.status(OWNER, session.id()).season()).isEqualTo(2);
    }
}
