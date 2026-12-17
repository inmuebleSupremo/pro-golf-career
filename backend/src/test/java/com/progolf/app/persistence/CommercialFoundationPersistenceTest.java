package com.progolf.app.persistence;

import static org.assertj.core.api.Assertions.*;
import com.progolf.app.commercial.CommercialResources;
import com.progolf.sim.world.*;
import com.progolf.sim.player.*;
import java.nio.file.*;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** New A careers remain ordinary V8 careers. No commercial world fields or owner storage. */
class CommercialFoundationPersistenceTest {
    @TempDir Path directory;
    @Test void newHumanCareerRoundTripsAndUnsafeInputDoesNotChangeStoredBytes() throws Exception {
        var config = new WorldConfig(40, 6, 3, 20, 4);
        var original = World.create(2026L, config);
        String player = original.createPlayer("Ana", "Rivera", Nationality.ESP, 20, Archetype.SHORT_GAME_ARTIST);
        var before = original.snapshot();
        CommercialResources.bundled().brands().values().forEach(b -> CommercialResources.bundled().find(b.id()));
        assertThat(original.snapshot()).isEqualTo(before);
        var store = new FilesystemSaveGameStore(directory.toString());
        var game = new SaveGame(2026L, config, before,
                new SaveMetadata("foundation", Instant.now(), 1, 1, player), null, null);
        store.save("fixture", "foundation", game);
        var saved = directory.resolve("fixture/foundation.json");
        var mapper = FilesystemSaveGameStore.persistenceMapper();
        var envelope = mapper.readValue(Files.readAllBytes(saved), SaveEnvelope.class);
        assertThat(envelope.formatVersion()).isEqualTo(8);
        var loaded = store.load("fixture", "foundation");
        var restored = World.restore(loaded.seed(), loaded.config(), loaded.snapshot());
        assertThat(restored.snapshot()).isEqualTo(before);
        assertThat(restored.tournamentLoadoutOf(player)).isEqualTo(original.tournamentLoadoutOf(player));
        assertThat(restored.financialAccountOf(player).snapshot()).isEqualTo(original.financialAccountOf(player).snapshot());
        // A complete player season uses existing simulated event settlement on both paths.
        original.advanceSeason(); restored.advanceSeason();
        assertThat(restored.snapshot()).isEqualTo(original.snapshot());
        for (var bad : new SaveEnvelope[]{new SaveEnvelope(9, envelope.checksum(), envelope.payload()),
                new SaveEnvelope(8, "broken", envelope.payload())}) {
            Files.writeString(saved, mapper.writeValueAsString(bad));
            byte[] bytes = Files.readAllBytes(saved);
            assertThatThrownBy(() -> store.load("fixture", "foundation"))
                    .isInstanceOf(bad.formatVersion() == 9 ? SaveVersionMismatchException.class : SaveCorruptedException.class);
            assertThat(Files.readAllBytes(saved)).isEqualTo(bytes);
        }
    }
}
