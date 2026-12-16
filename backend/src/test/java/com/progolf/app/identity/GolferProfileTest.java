package com.progolf.app.identity;
import static org.assertj.core.api.Assertions.*;
import com.progolf.app.world.*;
import com.progolf.app.persistence.*;
import com.progolf.sim.world.*;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
class GolferProfileTest {
    @TempDir Path directory;
    @Test void ownerScopedProfilesNeverMutateAndRetireesRemainReadable() {
        var service=new WorldService(new FilesystemSaveGameStore(directory.toString()));
        var session=service.create("owner",42,IdentityMigrationTest.SMALL);var world=session.world();
        String id=world.activeGolferIds().getFirst();var before=world.snapshot();
        var profile=service.golferProfile("owner",session.id(),id);
        assertThat(profile.golferId()).isEqualTo(id);assertThat(profile.hometown()).isNotBlank();assertThat(profile.worldRanking()).isNull();assertThat(profile.recentResults()).isEmpty();
        assertThat(world.snapshot()).isEqualTo(before);
        assertThat(service.golferProfile("owner",session.id(),"missing")).isNull();
        String initialId=id;
        assertThatThrownBy(()->service.golferProfile("other",session.id(),initialId)).isInstanceOf(WorldSessionNotFoundException.class);
        world.advanceSeason();id=world.archives().getFirst().results().getFirst().finishingOrder().getFirst().golfer().player().id();before=world.snapshot();profile=service.golferProfile("owner",session.id(),id);
        assertThat(profile.recentResults()).isNotEmpty().hasSizeLessThanOrEqualTo(5);
        var historical=service.historicalResults("owner",session.id(),1);
        assertThat(historical).isNotEmpty();
        var finisher=historical.getFirst().result().topThree().getFirst();
        assertThat(finisher.golferId()).isNotBlank();assertThat(finisher.nationality()).isNotBlank();
        assertThat(finisher.name()).isEqualTo(world.careerOf(finisher.golferId()).player().identity().fullName());
        assertThat(service.historicalResults("owner",session.id(),2)).isEmpty();
        assertThatThrownBy(()->service.historicalResults("other",session.id(),1)).isInstanceOf(WorldSessionNotFoundException.class);
assertThat(profile.wins()).isEqualTo(world.careerOf(id).statistics().wins());assertThat(world.snapshot()).isEqualTo(before);
        world.careerOf(id).retireEarly(world.currentDate());assertThat(service.golferProfile("owner",session.id(),id).retired()).isTrue();
        service.save("owner",session.id(),"identity-save");var loaded=service.load("owner","identity-save");
        assertThat(loaded.world().snapshot()).isEqualTo(world.snapshot());
    }
}
