package com.progolf.app.commercial;

import static org.assertj.core.api.Assertions.*;
import com.progolf.sim.world.*;
import com.progolf.sim.player.*;
import org.junit.jupiter.api.Test;

/** Bounded real lifecycle evidence; leaves the existing default-scale regression untouched. */
class CommercialEquipmentLifecycleTest {
    @Test void existingSigningGearRetainersAndExpiryRemainOperational() {
        var world = World.create(32L, new WorldConfig(16, 3, 1, 8, 2, 0, 0));
        String id = world.createPlayer("Deal", "Maker", Nationality.USA, 20, Archetype.ALL_ROUNDER);
        var owned = world.equipmentInventoryOf(id).snapshot();
        world.advanceSeason();
        var beforeLookup = world.snapshot();
        for (int i = 1; i <= 5; i++) assertThat(CommercialResources.bundled().find("GE0" + i)).isPresent();
        assertThat(world.snapshot()).isEqualTo(beforeLookup);
        var offers = world.pendingEquipmentDeals();
        assertThat(offers).isNotEmpty();
        assertThat(offers.stream().map(d -> d.brand()).distinct().count()).isEqualTo(offers.size());
        var deal = offers.get(0);
        double funds = world.financialAccountOf(id).availableFunds();
        world.acceptEquipmentDeal(0);
        assertThat(world.financialAccountOf(id).availableFunds()).isEqualTo(funds + deal.signingBonus());
        assertThat(world.pendingEquipmentDeals()).isEmpty();
        assertThat(world.pendingEquipmentOffers()).isEmpty();
        var bag = world.tournamentLoadoutOf(id);
        assertThat(bag.selection().values()).hasSize(7).allSatisfy(item -> assertThat(item.brand()).isEqualTo(deal.brand()));
        assertThat(world.equipmentInventoryOf(id).all()).containsAll(owned.owned());
        for (int season = 0; season < deal.durationSeasons(); season++) {
            double income = world.financialAccountOf(id).sponsorshipIncome();
            world.advanceSeason();
            assertThat(world.financialAccountOf(id).sponsorshipIncome()).isEqualTo(income + deal.perSeasonRetainer());
            assertThat(world.tournamentLoadoutOf(id)).isEqualTo(bag);
            if (season + 1 < deal.durationSeasons()) assertThat(world.pendingEquipmentDeals()).isEmpty();
        }
        assertThat(world.activeEquipmentDeal()).isNull();
        assertThat(world.pendingEquipmentDeals()).isNotEmpty();
    }
}
