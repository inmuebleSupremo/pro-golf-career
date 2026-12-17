package com.progolf.app.commercial;

import static org.assertj.core.api.Assertions.*;
import com.progolf.sim.core.*;
import com.progolf.sim.equipment.*;
import com.progolf.sim.player.*;
import com.progolf.sim.world.*;
import org.junit.jupiter.api.Test;
import java.util.*;

class CommercialEquipmentComparisonTest {
    @Test void neutralFormerMomentumHasExplicitBoundedComparativeEffects() {
        for(double base:new double[]{0,.2,.4,.6,.8,1})for(double momentum:new double[]{-.2,0,.2}) {
            double money=0,tier=0,oldMoney=0,oldTier=0;int count=0,oldCount=0;
            for(int seed=1;seed<=64;seed++) {
                var now=EquipmentDealMarket.generateOffers(base,2,new SplitMix64Rng(seed));
                var old=EquipmentDealMarket.generateOffers(Math.max(0,Math.min(1,base+momentum)),2,new SplitMix64Rng(seed));
                count+=now.size();oldCount+=old.size();
                money+=now.stream().mapToDouble(EquipmentDeal::perSeasonRetainer).sum();tier+=now.stream().mapToDouble(EquipmentDeal::gearTier).sum();
                oldMoney+=old.stream().mapToDouble(EquipmentDeal::perSeasonRetainer).sum();oldTier+=old.stream().mapToDouble(EquipmentDeal::gearTier).sum();
                int common=Math.min(now.size(),old.size());
                assertThat(now.stream().limit(common).map(EquipmentDeal::brand).toList()).isEqualTo(old.stream().limit(common).map(EquipmentDeal::brand).toList());
                if(momentum==0)assertThat(now).isEqualTo(old);
                assertThat(now).allSatisfy(d->{assertThat(d.gearTier()).isBetween(.72,.96);assertThat(d.signingBonus()).isEqualTo(d.perSeasonRetainer()*.5);});
            }
            System.out.printf(Locale.ROOT,"EQUIPMENT base=%.1f formerMomentum=%+.1f oldOffers=%.1f neutralOffers=%.1f oldRetainer=%.2f neutralRetainer=%.2f oldTier=%.4f neutralTier=%.4f%n",base,momentum,oldCount/64.0,count/64.0,oldMoney/oldCount,money/count,oldTier/oldCount,tier/count);
        }
    }
    @Test void independentSponsorResolutionCoversAllFiveWithoutMutatingBagOrSportingState() {
        var w=World.create(32,new WorldConfig(16,3,1,8,2,0,0));String id=w.createPlayer("Identity","Check",Nationality.USA,20,Archetype.ALL_ROUNDER);
        var before=w.snapshot();var seen=new HashSet<String>();
        for(int season=1;season<=30;season++)for(var profile:EquipmentBrand.UPGRADE_BRANDS) {
            var deal=new EquipmentDeal(profile,100,200,season,2,.8);String sponsor=w.equipmentSponsor(deal);
            assertThat(CommercialResources.bundled().find(sponsor)).isPresent();seen.add(sponsor);
        }
        assertThat(seen).containsExactlyInAnyOrder("GE01","GE02","GE03","GE04","GE05");assertThat(w.snapshot()).isEqualTo(before);
        w.advanceSeason();var deal=w.pendingEquipmentDeals().getFirst();var inventory=w.equipmentInventoryOf(id).all();var money=w.financialAccountOf(id).availableFunds();
        w.acceptEquipmentDeal(0);
        assertThat(w.financialAccountOf(id).availableFunds()).isEqualTo(money+deal.signingBonus());
        assertThat(w.equipmentInventoryOf(id).all()).containsAll(inventory);
        assertThat(w.tournamentLoadoutOf(id).selection().values()).allSatisfy(item->assertThat(item.brand()).isEqualTo(deal.brand()));
    }
}
