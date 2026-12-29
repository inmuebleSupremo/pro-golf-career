package com.progolf.app.persistence;

import static org.assertj.core.api.Assertions.*;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.progolf.app.identity.IdentityResources;
import com.progolf.app.world.WorldService;
import com.progolf.sim.world.*;
import com.progolf.sim.tour.*;
import com.progolf.sim.player.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PopulationPolicyPersistenceTest {
    @TempDir Path directory;
    private SaveGame game(World world) {
        return new SaveGame(42, world.config(), world.snapshot(), new SaveMetadata("fixture", Instant.now(), 1, 1,
                world.playerGolferId().orElse(null)), null, null);
    }

    @Test void v10StandardPopulationIdentitiesAndPolicySurviveServiceReloadAndReview() throws Exception {
        var store = new FilesystemSaveGameStore(directory.toString());
        var world = World.create(42, WorldConfig.defaults(), 1, IdentityResources.bundled());
        world.tournamentCommercialAssignments(com.progolf.app.commercial.TournamentCommercialResources.bundled().assignments(), true);
        world.createPlayer("Alex", "Example", Nationality.ENG, 19, Archetype.ALL_ROUNDER);
        store.save("owner", "new", game(world));
        var loaded = new WorldService(store).load("owner", "new").world();
        assertThat(loaded.config()).isEqualTo(world.config());
        assertThat(loaded.snapshot()).isEqualTo(world.snapshot());
        assertThat(loaded.activePopulationSize()).isEqualTo(481);
        var tours = TourSystem.restore(loaded.snapshot().tours(), loaded.config().proCardTarget());
        for (int i = 0; i < 4; i++) {
            tours.reviewSeasonEnd(); assertThat(tours.standings(TourTier.PRO)).hasSize(102);
        }
        var mapper = FilesystemSaveGameStore.persistenceMapper();
        var envelope = mapper.readValue(Files.readString(directory.resolve("owner/new.json")), SaveEnvelope.class);
        assertThat(envelope.formatVersion()).isEqualTo(10);
        assertThat(mapper.readTree(envelope.payload()).path("config").path("proCardTarget").asInt()).isEqualTo(102);
    }

    @Test void missingFieldV2ThroughV8PreservesOld640PopulationAndHumanRounding() throws Exception {
        var store = new FilesystemSaveGameStore(directory.toString());
        var world = World.create(42, new WorldConfig(640, 2, 1, 6, 1, 0, 0), 1, IdentityResources.bundled());
        world.createPlayer("Alex", "Example", Nationality.GBR, 19, Archetype.ALL_ROUNDER);
        var mapper = FilesystemSaveGameStore.persistenceMapper();
        var tree = (ObjectNode) mapper.valueToTree(game(world));
        ((ObjectNode) tree.path("config")).remove("proCardTarget");
        var payload = mapper.writeValueAsString(tree);
        var checksum = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(payload.getBytes(StandardCharsets.UTF_8)));
        Files.createDirectories(directory.resolve("owner"));
        for (int version = 2; version <= 8; version++) {
            String slot = "legacy-" + version;
            Files.writeString(directory.resolve("owner/" + slot + ".json"), mapper.writeValueAsString(new SaveEnvelope(version, checksum, payload)));
            assertThatThrownBy(()->new WorldService(store).load("owner",slot)).isInstanceOf(SaveVersionMismatchException.class);
            // Retained unrelated decoder/default policy only; no old commercial career is admitted.
            var decoded=mapper.readValue(payload,SaveGame.class);
            var loaded=World.restore(decoded.seed(),decoded.config(),decoded.snapshot());
            assertThat(loaded.config().populationSize()).isEqualTo(640);
            assertThat(loaded.config().proCardTarget()).isNull();
            assertThat(loaded.snapshot()).isEqualTo(world.snapshot());
            assertThat(loaded.activePopulationSize()).isEqualTo(641);
            var tours = TourSystem.restore(loaded.snapshot().tours(), loaded.config().proCardTarget());
            tours.reviewSeasonEnd(); assertThat(tours.standings(TourTier.PRO)).hasSize(103);
            store.save("owner", "resave-" + version, game(loaded));
            assertThat(store.load("owner", "resave-" + version).config().proCardTarget()).isNull();
        }
    }

    @Test void absentFieldCustom480IsLegacyAndInvalidExplicitTargetIsRejected() throws Exception {
        var mapper = FilesystemSaveGameStore.persistenceMapper();
        var tree = (ObjectNode) mapper.valueToTree(new WorldConfig(480, 2, 1, 6, 1, 0, 0));
        tree.remove("proCardTarget");
        var restored = mapper.treeToValue(tree, WorldConfig.class);
        assertThat(restored.proCardTarget()).isNull();
        assertThat(new TourSystem(restored.proCardTarget()).targetSize(TourTier.PRO, 480)).isEqualTo(77);
        tree.put("proCardTarget", -1);
        assertThatThrownBy(() -> mapper.treeToValue(tree, WorldConfig.class)).hasRootCauseInstanceOf(IllegalArgumentException.class);
    }
}
