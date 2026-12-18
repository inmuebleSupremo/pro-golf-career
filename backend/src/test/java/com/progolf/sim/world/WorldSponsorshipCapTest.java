package com.progolf.sim.world;

import static org.assertj.core.api.Assertions.*;
import com.progolf.app.commercial.CommercialResources;
import com.progolf.sim.player.*;
import java.util.ArrayList;
import org.junit.jupiter.api.Test;

/** B supersedes the former total cap and mutable-index signing endpoint. */
class WorldSponsorshipCapTest {
    @Test void newWorldOffersUseApprovedIdentitiesAndStableDecisions() {
        var w=World.create(42,new WorldConfig(16,3,1,8,2,0,0));
        w.commercialCatalogue(new ArrayList<>(CommercialResources.bundled().brands().values()),true);
        String id=w.createPlayer("New","Commercial",Nationality.USA,20,Archetype.ALL_ROUNDER);
        var o=w.playerCommercial().offers().getFirst();
        assertThat(CommercialResources.bundled().find(o.terms().brandId())).isPresent();
        w.playerCommercial().command("accept",o.terms().id(),o.revision(),"ACCEPT",w.commercialTurn(),w.financialAccountOf(id),w.currentDate());
        assertThat(w.playerCommercial().agreements()).anySatisfy(a->assertThat(a.terms().id()).isEqualTo(o.terms().id()));
    }
    @Test void oldMutableIndexAcceptanceCannotBypassTheNewPolicy() {
        var w=World.create(42,new WorldConfig(16,3,1,8,2,0,0));
        w.createPlayer("Stable","Identity",Nationality.USA,20,Archetype.ALL_ROUNDER);
        assertThatThrownBy(()->w.acceptSponsorship(0)).isInstanceOf(IllegalStateException.class).hasMessageContaining("stable");
        assertThat(w.financialAccountOf(w.playerGolferId().orElseThrow()).sponsorshipIncome()).isZero();
    }
}
