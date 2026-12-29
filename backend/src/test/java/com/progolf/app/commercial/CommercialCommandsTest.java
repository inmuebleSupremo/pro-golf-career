package com.progolf.app.commercial;

import static org.assertj.core.api.Assertions.*;
import com.progolf.app.persistence.*;
import com.progolf.app.world.*;
import com.progolf.sim.player.*;
import com.progolf.sim.world.*;
import java.nio.file.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;

class CommercialCommandsTest {
    @TempDir Path dir;
    static final WorldConfig SMALL=new WorldConfig(40,6,3,20,4);
    static class FaultStore extends FilesystemSaveGameStore {
        boolean before,after;
        FaultStore(Path p){super(p.toString());}
        @Override public String saveIfUnchanged(String owner,String id,String revision,SaveGame game) {
            if(before)throw new SaveException("injected before write");
            String result=super.saveIfUnchanged(owner,id,revision,game);
            if(after){after=false;throw new SaveException("injected lost response after atomic move");}return result;
        }
    }
    WorldSession career(WorldService s) {
        var w=s.create("owner",42,SMALL);
        s.createPlayer("owner",w.id(),"Commercial","Test",Nationality.USA,22,Archetype.PRECISION_PLAYER);
        s.save("owner",w.id(),"career");return s.get("owner",w.id());
    }
    @Test void checkpointFailureBlocksMutationsThenRetryAndReloadPreserveOneDecision() {
        var store=new FaultStore(dir);var s=new WorldService(store);var w=career(s);
        var o=w.world().playerCommercial().offers().getFirst();store.before=true;
        var r=s.commercialDecision("owner",w.id(),"accept",o.terms().id(),1,"ACCEPT");
        assertThat(r.status()).isEqualTo("APPLIED_CHECKPOINT_PENDING");
        assertThatThrownBy(()->s.setResting("owner",w.id(),true)).hasMessageContaining("checkpoint pending");
        assertThatThrownBy(()->s.advanceWeek("owner",w.id())).hasMessageContaining("checkpoint pending");
        assertThatThrownBy(()->s.advanceSeason("owner",w.id(),"blocked-season",1)).hasMessageContaining("checkpoint pending");
        assertThat(s.seasonAdvanceOperation("owner",w.id())).isNull();
        assertThatThrownBy(()->s.commercialDecision("owner",w.id(),"other",o.terms().id(),1,"DECLINE")).hasMessageContaining("checkpoint pending");
        store.before=false;assertThat(s.retryCommercialCheckpoint("owner",w.id()).status()).isEqualTo("DURABLE");
        var loaded=s.load("owner","autosave");
        assertThat(loaded.world().playerCommercial().snapshot()).isEqualTo(w.world().playerCommercial().snapshot());
        var ledger=loaded.world().financialAccountOf(loaded.world().playerGolferId().orElseThrow()).ledger();
        assertThat(s.commercialDecision("owner",loaded.id(),"accept",o.terms().id(),1,"ACCEPT").status()).isEqualTo("DURABLE");
        assertThat(loaded.world().financialAccountOf(loaded.world().playerGolferId().orElseThrow()).ledger()).isEqualTo(ledger);
        assertThatThrownBy(()->s.commercialDecision("owner",loaded.id(),"accept",o.terms().id(),1,"DECLINE")).hasMessageContaining("payload conflict");
    }
    @Test void lostCheckpointResponseReconcilesCommittedReceiptWithoutSecondWrite() {
        var store=new FaultStore(dir);var s=new WorldService(store);var w=career(s);var o=w.world().playerCommercial().offers().getFirst();store.after=true;
        assertThat(s.commercialDecision("owner",w.id(),"accept",o.terms().id(),1,"ACCEPT").status()).isEqualTo("APPLIED_CHECKPOINT_PENDING");
        var before=store.loadVersioned("owner","autosave");
        assertThat(s.retryCommercialCheckpoint("owner",w.id()).status()).isEqualTo("DURABLE");
        assertThat(store.loadVersioned("owner","autosave").revision()).isEqualTo(before.revision());
    }
    @Test void concurrentDuplicateAcceptanceAndOwnershipAreSafe() throws Exception {
        var store=new FaultStore(dir);var s=new WorldService(store);var w=career(s);var o=w.world().playerCommercial().offers().getFirst();
        try(var pool=Executors.newFixedThreadPool(4)) {
            var tasks=java.util.stream.IntStream.range(0,12).<Callable<String>>mapToObj(i->()->s.commercialDecision("owner",w.id(),"same",o.terms().id(),1,"ACCEPT").status()).toList();
            for(var f:pool.invokeAll(tasks))assertThat(f.get()).isEqualTo("DURABLE");
        }
        assertThat(w.world().playerCommercial().agreements()).hasSize(1);
        assertThat(w.world().playerCommercial().snapshot().settlements()).hasSize(1);
        assertThatThrownBy(()->s.commercialOverview("stranger",w.id(),null)).isInstanceOf(WorldSessionNotFoundException.class);
    }
    @Test void incompatibleReservedAndNamedFilesRemainByteIdentical() throws Exception {
        var store=new FaultStore(dir);var s=new WorldService(store);var w=career(s);
        byte[] current=Files.readAllBytes(dir.resolve("owner/career.json"));
        byte[] old=new String(current,java.nio.charset.StandardCharsets.UTF_8).replace("\"formatVersion\":10","\"formatVersion\":9").getBytes(java.nio.charset.StandardCharsets.UTF_8);
        assertThat(old).isNotEqualTo(current);
        Files.write(dir.resolve("owner/old.json"),old);Files.write(dir.resolve("owner/autosave.json"),old);
        assertThatThrownBy(()->s.create("owner",1,SMALL)).isInstanceOf(SaveVersionMismatchException.class);
        assertThatThrownBy(()->s.load("owner","old")).isInstanceOf(SaveVersionMismatchException.class);
        assertThatThrownBy(()->s.save("owner",w.id(),"old")).isInstanceOf(SaveVersionMismatchException.class);
        assertThat(Files.readAllBytes(dir.resolve("owner/old.json"))).isEqualTo(old);
        assertThat(Files.readAllBytes(dir.resolve("owner/autosave.json"))).isEqualTo(old);
        assertThat(store.list("owner").stream().filter(m->m.saveId().equals("old")).findFirst().orElseThrow().compatible()).isFalse();
    }
    @Test void negotiationAndDeclineAreCheckpointedAndCannotRerollOnReload() {
        var store=new FaultStore(dir);var s=new WorldService(store);var w=career(s);var o=w.world().playerCommercial().offers().getFirst();
        s.commercialDecision("owner",w.id(),"counter",o.terms().id(),1,"COUNTER_FLEXIBILITY");
        var before=w.world().playerCommercial().snapshot();var loaded=s.load("owner","autosave");
        assertThat(loaded.world().playerCommercial().snapshot()).isEqualTo(before);
        assertThat(s.commercialDecision("owner",loaded.id(),"counter",o.terms().id(),1,"COUNTER_FLEXIBILITY").status()).isEqualTo("DURABLE");
        assertThat(loaded.world().playerCommercial().snapshot()).isEqualTo(before);
        var another=s.create("owner",43,SMALL);s.createPlayer("owner",another.id(),"Decline","Test",Nationality.USA,20,Archetype.ALL_ROUNDER);
        var offer=another.world().playerCommercial().offers().getFirst();
        s.commercialDecision("owner",another.id(),"decline",offer.terms().id(),offer.revision(),"DECLINE");
        assertThat(s.load("owner","autosave").world().playerCommercial().offers()).anyMatch(x->x.terms().id().equals(offer.terms().id())&&x.status().equals("DECLINED"));
    }
}
