package com.progolf.app.identity;
import static org.assertj.core.api.Assertions.*;
import com.progolf.sim.world.*;
import com.progolf.sim.player.*;
import com.progolf.sim.media.*;
import java.util.*;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class IdentityMigrationTest {
    static final WorldConfig SMALL=new WorldConfig(12,2,1,6,1,0,0);
    @SuppressWarnings("unchecked") static <T> T copy(T record, Map<String,Object> changes) {
        try {
            var cs=record.getClass().getRecordComponents();var types=new Class<?>[cs.length];var values=new Object[cs.length];
            for(int i=0;i<cs.length;i++){types[i]=cs[i].getType();values[i]=changes.containsKey(cs[i].getName())?changes.get(cs[i].getName()):cs[i].getAccessor().invoke(record);}
            return (T)record.getClass().getDeclaredConstructor(types).newInstance(values);
        }catch(Exception e){throw new AssertionError(e);}
    }
    @Test void activeRetiredAdoptedHumansAndHistoryMigrateWithoutSportingChanges() {
        World world=World.create(42,SMALL,1);
        String adopted=world.activeGolferIds().getFirst();world.assignPlayer(adopted);
        String retired=world.activeGolferIds().getLast();world.careerOf(retired).retireEarly(LocalDate.of(2026,1,1));
        var s=world.snapshot();
        // Every legacy AI shares one name: subject IDs must disambiguate headline substitutions.
        var golfers=s.golfers().stream().map(g->{var p=g.player();var old=p.identity();return copy(g,Map.of("player",copy(p,Map.of("identity",new Identity("Sam","Frost",Nationality.GBR,old.dateOfBirth(),old.archetype())))));}).toList();
        String subject=golfers.get(1).player().id();
        var media=new MediaSystem.Snapshot(List.of(NewsFactory.tournamentVictory(1,subject,"Sam Frost","Regional Open"),NewsFactory.majorUpset(1,subject,"Sam Frost","Major",20),NewsFactory.risingProspect(1,subject,"Sam Frost",10),NewsFactory.retirement(1,retired,"Sam Frost",0),NewsFactory.tournamentVictory(1,adopted,"Sam Frost","Human Open")));
        s=copy(s,Map.of("golfers",golfers,"media",media));
        var migrated=IdentityMigration.migrate(s,IdentityResources.bundled());
        assertThat(migrated).usingRecursiveComparison().ignoringFields("golfers", "media").isEqualTo(s);
        assertThat(migrated.golfers().stream().map(g->g.player().id()).toList()).isEqualTo(s.golfers().stream().map(g->g.player().id()).toList());
        for(int i=0;i<golfers.size();i++){
            var old=golfers.get(i);var next=migrated.golfers().get(i);
            assertThat(next).usingRecursiveComparison().ignoringFields("player.identity").isEqualTo(old);
            assertThat(next.player().identity().dateOfBirth()).isEqualTo(old.player().identity().dateOfBirth());
            assertThat(next.player().identity().archetype()).isEqualTo(old.player().identity().archetype());
            if(old.player().id().equals(adopted)) assertThat(next).isEqualTo(old);
            else {assertThat(next.player().identity().nationality()).isIn(Nationality.ENG,Nationality.SCO,Nationality.WAL,Nationality.NIR);assertThat(next.player().identity().namingRevision()).isEqualTo(1);}
        }
        assertThat(migrated.media().feed().getLast()).isEqualTo(media.feed().getLast());
        for(int i=0;i<4;i++){var old=media.feed().get(i);var next=migrated.media().feed().get(i);assertThat(next.headline()).doesNotContain("Sam Frost");assertThat(next).usingRecursiveComparison().ignoringFields("headline").isEqualTo(old);}
        assertThat(IdentityMigration.migrate(migrated,IdentityResources.bundled())).isSameAs(migrated);
        var restored=World.restore(42,SMALL,migrated,IdentityResources.bundled());
        assertThat(restored.careerOf(retired).isRetired()).isTrue();
        assertThat(restored.careerOf(adopted).player().identity().fullName()).isEqualTo("Sam Frost");
    }
    @Test void nonBritishNationalityAndHumanCreatedIdentityAreProtected() {
        World world=World.create(7,SMALL,1);String human=world.createPlayer("Émile","O’Connor",Nationality.GBR,19,Archetype.ALL_ROUNDER);
        var s=world.snapshot();var migrated=IdentityMigration.migrate(s,IdentityResources.bundled());
        for(int i=0;i<s.golfers().size();i++){
            var a=s.golfers().get(i);var b=migrated.golfers().get(i);
            if(a.player().id().equals(human))assertThat(b).isEqualTo(a);
            else if(a.player().identity().nationality()!=Nationality.GBR)assertThat(b.player().identity().nationality()).isEqualTo(a.player().identity().nationality());
        }
    }
    @Test void unsupportedHistoricalHeadlineFailsWithoutMutatingInput() {
        var s=World.create(8,SMALL,1).snapshot();String subject=s.golfers().getFirst().player().id();
        var bad=copy(s,Map.of("media",new MediaSystem.Snapshot(List.of(new NewsEvent(1,NewsType.TOURNAMENT_VICTORY,Optional.of(subject),"Unrecognized historical format",50)))));
        assertThatThrownBy(()->IdentityMigration.migrate(bad,IdentityResources.bundled())).isInstanceOf(IllegalStateException.class).hasMessageContaining("Unsupported legacy subject headline");
        assertThat(bad.golfers()).isEqualTo(s.golfers());
    }
    @Test void renamedFixtureRetainsBoundedSportingOutcomesAcrossOneTransition() {
        var original=World.create(9,SMALL,1);var migrated=World.restore(9,SMALL,IdentityMigration.migrate(original.snapshot(),IdentityResources.bundled()));
        original.advanceSeason();migrated.advanceSeason();
        assertThat(migrated.snapshot()).usingRecursiveComparison().ignoringFields("golfers", "media").isEqualTo(original.snapshot());
        for(int i=0;i<original.snapshot().golfers().size();i++)assertThat(migrated.snapshot().golfers().get(i)).usingRecursiveComparison().ignoringFields("player.identity").isEqualTo(original.snapshot().golfers().get(i));
    }
}
