package com.progolf.app.persistence;

import static org.assertj.core.api.Assertions.*;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.progolf.app.world.*;
import com.progolf.sim.player.*;
import com.progolf.sim.world.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Historical class name retained; production baseline is now V10. */
class CommercialV9AdmissionTest {
    @TempDir Path dir;
    @Test void everyHistoricalEnvelopeIsRejectedAndCorruptMissingContinuationStateIsNotDefaulted() throws Exception {
        var store=new FilesystemSaveGameStore(dir.toString());var service=new WorldService(store);
        var w=service.create("owner",42,new WorldConfig(16,3,1,8,2,0,0));service.createPlayer("owner",w.id(),"Save","Admission",Nationality.USA,20,Archetype.ALL_ROUNDER);
        service.save("owner",w.id(),"original");var mapper=FilesystemSaveGameStore.persistenceMapper();
        var path=dir.resolve("owner/original.json");var envelope=mapper.readValue(Files.readAllBytes(path),SaveEnvelope.class);
        assertThat(envelope.formatVersion()).isEqualTo(10);
        for(int version=2;version<=9;version++) {
            byte[] old=mapper.writeValueAsBytes(new SaveEnvelope(version,envelope.checksum(),envelope.payload()));Files.write(dir.resolve("owner/old.json"),old);
            assertThatThrownBy(()->store.load("owner","old")).isInstanceOf(SaveVersionMismatchException.class);
            assertThat(Files.readAllBytes(dir.resolve("owner/old.json"))).isEqualTo(old);
        }
        var payload=(ObjectNode)mapper.readTree(envelope.payload());
        ((ObjectNode)payload.path("snapshot").path("accounts").elements().next()).remove("commercial");
        String text=mapper.writeValueAsString(payload);String checksum=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8)));
        Files.write(path,mapper.writeValueAsBytes(new SaveEnvelope(10,checksum,text)));
        byte[] corrupt=Files.readAllBytes(path);assertThatThrownBy(()->store.load("owner","original")).isInstanceOf(SaveCorruptedException.class);
        assertThat(Files.readAllBytes(path)).isEqualTo(corrupt);
    }
}
