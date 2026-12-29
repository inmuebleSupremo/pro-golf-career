package com.progolf.app.persistence;

import static org.assertj.core.api.Assertions.*;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.progolf.app.world.*;
import com.progolf.app.api.ApiMapper;
import com.progolf.app.commercial.TournamentCommercialResources;
import com.progolf.sim.world.*;
import com.progolf.sim.player.*;
import java.nio.file.*;
import java.time.Instant;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class TournamentCommercialPersistenceTest {
    @TempDir Path temp;
    static final WorldConfig CONFIG=new WorldConfig(16,30,6,4,2,4,1);
    private SaveGame game(World world, long seed) {
        return new SaveGame(seed,world.config(),world.snapshot(),new SaveMetadata("fixture",Instant.EPOCH,
                world.currentSeason(),world.currentWeek(),world.playerGolferId().orElse(null)),null,null);
    }
    @Test void v10RoundTripRetainsFrozenHistoryWithoutTheOldResource() {
        var world=World.create(1302,CONFIG);world.tournamentCommercialAssignments(TournamentCommercialResources.bundled().assignments(),true);
        world.advanceSeason();
        var store=new FilesystemSaveGameStore(temp.toString());store.save("qa","history",game(world,1302));
        var loaded=store.load("qa","history");assertThat(loaded.snapshot()).isEqualTo(world.snapshot());
        var restored=World.restore(1302,CONFIG,loaded.snapshot());restored.tournamentCommercialAssignments(Map.of(),false);
        assertThat(restored.archives().getFirst().schedule()).isEqualTo(world.archives().getFirst().schedule());
        assertThat(store.list("qa").getFirst().formatVersion()).isEqualTo(10);
    }
    @Test void v9ReservedAndNamedFilesRemainIntactAndCreationDoesNotAddAGolfer() throws Exception {
        var store=new FilesystemSaveGameStore(temp.toString());var service=new WorldService(store);
        var session=service.create("qa",1302,new WorldConfig(16,3,1,8,2,0,0));
        service.save("qa",session.id(),"initial");var mapper=FilesystemSaveGameStore.persistenceMapper();
        var original=mapper.readValue(Files.readAllBytes(temp.resolve("qa/initial.json")),SaveEnvelope.class);
        byte[] old=mapper.writeValueAsBytes(new SaveEnvelope(9,original.checksum(),original.payload()));
        Files.write(temp.resolve("qa/autosave.json"),old);Files.write(temp.resolve("qa/old.json"),old);
        assertThatThrownBy(()->service.create("qa",1303,new WorldConfig(16,3,1,8,2,0,0)))
                .isInstanceOf(SaveVersionMismatchException.class);
        assertThat(session.world().playerGolferId()).isEmpty();
        assertThatThrownBy(()->store.save("qa","old",game(session.world(),1302))).isInstanceOf(SaveVersionMismatchException.class);
        assertThatThrownBy(()->store.load("qa","old")).isInstanceOf(SaveVersionMismatchException.class);
        assertThat(Files.readAllBytes(temp.resolve("qa/autosave.json"))).isEqualTo(old);
        assertThat(Files.readAllBytes(temp.resolve("qa/old.json"))).isEqualTo(old);
        assertThat(store.list("qa").stream().filter(m->m.saveId().equals("old")).findFirst().orElseThrow().compatible()).isFalse();
    }
    @Test void missingFrozenIdentityAndUnknownSavedBrandAreRejectedWithoutRepair() throws Exception {
        var world=World.create(1302,CONFIG);world.tournamentCommercialAssignments(TournamentCommercialResources.bundled().assignments(),true);
        var store=new FilesystemSaveGameStore(temp.toString());store.save("qa","valid",game(world,1302));
        var mapper=FilesystemSaveGameStore.persistenceMapper();var path=temp.resolve("qa/valid.json");
        var envelope=mapper.readValue(Files.readAllBytes(path),SaveEnvelope.class);
        for(boolean missing:new boolean[]{true,false}) {
            var payload=(ObjectNode)mapper.readTree(envelope.payload());
            var first=(ObjectNode)payload.path("snapshot").path("schedule").get(0);
            if(missing)first.remove("commercialIdentity");else ((ObjectNode)first.path("commercialIdentity")).put("titleBrandId","ZZ99");
            String text=mapper.writeValueAsString(payload);
            String checksum=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8)));
            byte[] corrupt=mapper.writeValueAsBytes(new SaveEnvelope(10,checksum,text));Files.write(path,corrupt);
            assertThatThrownBy(()->store.load("qa","valid")).isInstanceOf(SaveCorruptedException.class);
            assertThat(Files.readAllBytes(path)).isEqualTo(corrupt);
        }
    }
    @Test void serviceProjectionsKeepOneIdentityThroughReviewCompletionAndHistory() throws Exception {
        var store=new FilesystemSaveGameStore(temp.toString());var service=new WorldService(store);
        var session=service.create("qa",1301,CONFIG);String id=session.id();
        service.createPlayer("qa",id,"Event","Review",Nationality.USA,20,Archetype.ALL_ROUNDER);
        var first=service.playerSchedule("qa",id).getFirst();var expected=ApiMapper.schedule(first).commercialIdentity();
        assertThat(expected.displayTitle()).isEqualTo("PaceHarbor Carolina Gateway Open");
        assertThat(first.name()).isEqualTo("Carolina Gateway Open");
        assertThat(service.playerCalendar("qa",id).getFirst().commercialIdentity()).isEqualTo(expected);
        assertThatThrownBy(()->service.playerCalendar("other",id)).isInstanceOf(RuntimeException.class);
        service.save("qa",id,"review");
        service.advanceWeek("qa",id);service.simRound("qa",id);
        assertThat(service.currentEvent("qa",id).commercialIdentity()).isEqualTo(expected);
        assertThat(service.roundReview("qa",id).commercialIdentity()).isEqualTo(expected);
        service.saveCareer("qa",id);var resumed=service.load("qa","review");
        assertThat(service.roundReview("qa",resumed.id()).commercialIdentity()).isEqualTo(expected);
        service.simEvent("qa",resumed.id());assertThat(service.finishedEvent("qa",resumed.id()).commercialIdentity()).isEqualTo(expected);
        service.completeEvent("qa",resumed.id());
        var records=service.careerRecords("qa",resumed.id());
        assertThat(records.events().getFirst().results().getFirst().commercialIdentity()).isEqualTo(expected);
        var mapper=FilesystemSaveGameStore.persistenceMapper();
        ObjectNode revised;
        try(var in=getClass().getResourceAsStream("/commercial/tournament-assignments.json")) {
            revised=(ObjectNode)mapper.readTree(in);
        }
        revised.put("revision",2);
        ((ObjectNode)revised.path("assignments").get(0)).put("displayTitle","TEST ONLY later source headline");
        resumed.world().tournamentCommercialAssignments(new TournamentCommercialResources(revised).assignments(),false);
        resumed.world().setResting(true);resumed.world().advanceSeason();
        store.save("qa","archived",game(resumed.world(),1301));
        var historical=service.load("qa","archived"); // current production source is revision 1 again
        assertThat(historical.world().currentSchedule().getFirst().commercialIdentity().displayTitle())
                .isEqualTo("TEST ONLY later source headline");
        historical.world().tournamentCommercialAssignments(Map.of(),false); // no historical assignment resource
        assertThat(service.historicalResults("qa",historical.id(),1).getFirst().commercialIdentity()).isEqualTo(expected);
        assertThat(service.careerRecords("qa",historical.id()).events().getFirst().results().getFirst().commercialIdentity())
                .isEqualTo(expected);
    }
}
