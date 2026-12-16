package com.progolf.app.persistence;
import static org.assertj.core.api.Assertions.*;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.progolf.app.world.WorldService;
import com.progolf.sim.world.*;
import com.progolf.sim.player.*;
import java.nio.file.*;
import java.time.Instant;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
class IdentityEnvelopeTest {
    @TempDir Path directory;
    @Test void v2ThroughV7MissingMetadataMigrateAndV8PreservesAssignedUnicodeIdentities() throws Exception {
        var mapper=FilesystemSaveGameStore.persistenceMapper();var store=new FilesystemSaveGameStore(directory.toString());
        var config=new WorldConfig(12,2,1,6,1,0,0);var world=World.create(42,config,1);
        String human=world.createPlayer("Émile","O’Connor",Nationality.GBR,19,Archetype.ALL_ROUNDER);
        var game=new SaveGame(42,config,world.snapshot(),new SaveMetadata("legacy",Instant.now(),1,1,human),null,null);
        var tree=(ObjectNode)mapper.valueToTree(game);
        for(var g:tree.path("snapshot").path("golfers"))((ObjectNode)g.path("player").path("identity")).remove(java.util.List.of("namingRevision","hometown","nameOrder"));
        String payload=mapper.writeValueAsString(tree);String checksum=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(payload.getBytes(StandardCharsets.UTF_8)));
        Files.createDirectories(directory.resolve("owner"));
        for(int version=2;version<=7;version++){
            String slot="legacy-"+version;
            Files.writeString(directory.resolve("owner").resolve(slot+".json"),mapper.writeValueAsString(new SaveEnvelope(version,checksum,payload)));
            var service=new WorldService(store);var session=service.load("owner",slot);
            var migrated=session.world().snapshot();
            assertThat(migrated.golfers().stream().filter(g->!g.player().id().equals(human))).allMatch(g->g.player().identity().namingRevision()==1);
            assertThat(session.world().careerOf(human).player().identity().fullName()).isEqualTo("Émile O’Connor");
            assertThat(session.world().careerOf(human).player().identity().nationality()).isEqualTo(Nationality.GBR);
            assertThat(migrated).usingRecursiveComparison().ignoringFields("golfers").isEqualTo(world.snapshot());
            service.save("owner",session.id(),"migrated-"+version);
            var envelope=mapper.readValue(Files.readString(directory.resolve("owner").resolve("migrated-"+version+".json")),SaveEnvelope.class);
            assertThat(envelope.formatVersion()).isEqualTo(8); // old max-version-7 readers reject before discarding provenance
            assertThat(service.load("owner","migrated-"+version).world().snapshot()).isEqualTo(migrated);
        }
    }
}
