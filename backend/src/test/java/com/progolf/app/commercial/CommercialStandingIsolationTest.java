package com.progolf.app.commercial;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.progolf.sim.world.*;
import com.progolf.sim.ranking.*;
import com.progolf.sim.player.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class CommercialStandingIsolationTest {
    @Test void identicalAbsoluteRankDoesNotDependOnRankedPopulationSize() {
        var w=spy(World.create(42,new WorldConfig(16,3,1,8,2,0,0)));String id=w.activeGolferIds().getFirst();
        var one=List.of(new RankingStanding(5,id,50));
        doReturn(new RankingSnapshot(w.currentDate(),one)).when(w).currentRanking();double small=w.commercialStanding(id);
        var many=new ArrayList<>(one);for(int i=6;i<=500;i++)many.add(new RankingStanding(i,"other-"+i,1));
        doReturn(new RankingSnapshot(w.currentDate(),many)).when(w).currentRanking();assertThat(w.commercialStanding(id)).isEqualTo(small);
        doReturn(new RankingSnapshot(w.currentDate(),List.of(new RankingStanding(400,id,1)))).when(w).currentRanking();
        assertThat(w.commercialStanding(id)).isLessThan(small);
    }
    @Test void generalReliabilityDoesNotChangeEquipmentMoneyAvailabilityInventoryOrSportingResults() {
        var config=new WorldConfig(16,3,1,8,2,0,0);var a=World.create(142,config);var b=World.create(142,config);
        String id=a.createPlayer("Isolation","Test",Nationality.USA,20,Archetype.ALL_ROUNDER);b.createPlayer("Isolation","Test",Nationality.USA,20,Archetype.ALL_ROUNDER);
        ReflectionTestUtils.setField(a.playerCommercial(),"reliability",.2);ReflectionTestUtils.setField(b.playerCommercial(),"reliability",-.2);
        assertThat(a.commercialStanding(id)).isGreaterThan(b.commercialStanding(id));
        a.setResting(true);b.setResting(true);a.advanceSeason();b.advanceSeason();
        assertThat(a.pendingEquipmentDeals()).isEqualTo(b.pendingEquipmentDeals());
        assertThat(a.equipmentInventoryOf(id).snapshot()).isEqualTo(b.equipmentInventoryOf(id).snapshot());
        assertThat(a.tournamentLoadoutOf(id)).isEqualTo(b.tournamentLoadoutOf(id));
        assertThat(a.snapshot().archives()).isEqualTo(b.snapshot().archives());assertThat(a.snapshot().golfers()).isEqualTo(b.snapshot().golfers());
    }
}
