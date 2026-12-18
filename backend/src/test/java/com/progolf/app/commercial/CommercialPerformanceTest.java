package com.progolf.app.commercial;

import static org.assertj.core.api.Assertions.*;
import com.progolf.app.persistence.*;
import com.progolf.sim.core.*;
import com.progolf.sim.economy.*;
import com.progolf.sim.world.*;
import java.lang.management.ManagementFactory;
import java.nio.file.*;
import java.time.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CommercialPerformanceTest {
    @TempDir Path temp;
    @Test void defaultPopulationCommercialProcessingAllocationAndSaveSizeAreMeasured() throws Exception {
        var brands=new ArrayList<>(CommercialResources.bundled().brands().values());
        var world=World.create(1204,WorldConfig.defaults());var store=new FilesystemSaveGameStore(temp.toString());
        var bare=world.snapshot();var metadata=new SaveMetadata("control",Instant.now(),1,1,null);
        store.save("fixture","control",new SaveGame(1204,world.config(),bare,metadata,null,null));
        world.commercialCatalogue(brands,true);
        store.save("fixture","active",new SaveGame(1204,world.config(),world.snapshot(),metadata,null,null));
        assertThat(world.snapshot().golfers()).isEqualTo(bare.golfers());
        assertThat(world.snapshot().equipment()).isEqualTo(bare.equipment());assertThat(world.snapshot().loadouts()).isEqualTo(bare.loadouts());
        assertThat(world.activeGolferIds()).allSatisfy(id->assertThat(world.financialAccountOf(id).commercial().notices()).isEmpty());
        var bean=(com.sun.management.ThreadMXBean)ManagementFactory.getThreadMXBean();long thread=Thread.currentThread().threadId();
        long allocated=bean.isThreadAllocatedMemorySupported()?bean.getThreadAllocatedBytes(thread):0;
        long start=System.nanoTime();
        // 480 independent accounts over five complete 30-turn equivalents. No shots or I/O in this timing.
        var accounts=new ArrayList<FinancialAccount>();for(int i=0;i<480;i++)accounts.add(new FinancialAccount("p-"+i,LocalDate.of(2026,1,1)));
        for(int turn=0;turn<150;turn++)for(int i=0;i<accounts.size();i++) {
            var a=accounts.get(i);var b=a.commercial();b.notifications(false);
            if(turn%30==0)b.generate(brands,a.golferId(),turn,30,i/480.0,new SplitMix64Rng(1204L+i*1000L+turn),false);
            for(var o:b.offers())if(o.status().equals("OPEN")&&turn<o.deadline()&&b.compatible(o.terms().sector(),Math.max(turn,o.terms().start()),Math.max(turn,o.terms().start())+o.terms().end()-o.terms().start()))
                b.command("ai/"+o.terms().id(),o.terms().id(),o.revision(),"ACCEPT",turn,a,LocalDate.of(2026,1,1));
            if(turn%2==0)b.result(turn,turn%4==0,20,100);
            b.boundary(turn+1,30,a,LocalDate.of(2026,1,1));
            b.activate(turn+1,a,LocalDate.of(2026,1,1));
            if(b.transitionDue(turn+1))b.transitions(brands,a.golferId(),turn+1,30,i/480.0,new SplitMix64Rng(1204L+i*1000L+turn));
        }
        long elapsed=System.nanoTime()-start;
        long bytes=bean.isThreadAllocatedMemorySupported()?bean.getThreadAllocatedBytes(thread)-allocated:0;
        System.out.printf(Locale.ROOT,"PERFORMANCE seed=1204 accounts=480 seasons=5 turns=72000 commercialOnlyMs=%.2f allocatedBytes=%d controlSaveBytes=%d activatedSaveBytes=%d%n",elapsed/1e6,bytes,Files.size(temp.resolve("fixture/control.json")),Files.size(temp.resolve("fixture/active.json")));
        assertThat(store.load("fixture","active").snapshot()).isEqualTo(world.snapshot());
    }
    @Test void existingNegativeBalanceRulesDoNotBlockSportingParticipation() {
        var w=World.create(1210,new WorldConfig(16,3,1,8,2,0,0));
        String p=w.createPlayer("Debt","Fixture",com.progolf.sim.player.Nationality.USA,20,com.progolf.sim.player.Archetype.ALL_ROUNDER);
        var a=w.financialAccountOf(p);a.charge(TransactionType.TRAVEL,a.availableFunds()+100000,w.currentDate(),"Controlled QA negative balance, not a production charge");
        int before=w.careerOf(p).statistics().eventsPlayed();w.advanceSeason();
        assertThat(w.careerOf(p).statistics().eventsPlayed()).isGreaterThan(before);
        assertThat(a.ledger()).anyMatch(e->e.type()==TransactionType.ENTRY_FEE&&e.resultingBalance()<0);
        System.out.printf(Locale.ROOT,"DEBT seed=1210 forcedInitialFunds=-100000 eventsPlayed=%d prize=%.2f expenses=%.2f finalFunds=%.2f%n",w.careerOf(p).statistics().eventsPlayed(),a.tournamentEarnings(),a.careerExpenses(),a.availableFunds());
    }
}
