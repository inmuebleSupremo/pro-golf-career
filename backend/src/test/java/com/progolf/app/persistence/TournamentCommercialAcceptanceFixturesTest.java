package com.progolf.app.persistence;

import static org.assertj.core.api.Assertions.*;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.progolf.app.commercial.CommercialResources;
import com.progolf.app.commercial.TournamentCommercialResources;
import com.progolf.app.identity.IdentityResources;
import com.progolf.app.world.WorldService;
import com.progolf.sim.player.*;
import com.progolf.sim.world.*;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Small standard-catalogue QA careers; opt-in export never addresses application storage. */
class TournamentCommercialAcceptanceFixturesTest {
    @TempDir Path temp;

    @Test void prepareDevelopmentProReviewAndRecordedHistory() throws Exception {
        Path output=Boolean.getBoolean("tournament.acceptance.export")
                ? Path.of("target/tournament-commercial-acceptance") : temp;
        var store=new FilesystemSaveGameStore(output.toString());
        var service=new WorldService(store);
        long seed=1301;
        var config=new WorldConfig(16,30,6,4,2,4,1);
        var session=service.create("review",seed,config);
        String id=session.id();
        service.createPlayer("review",id,"TournamentCQA","Development",Nationality.USA,20,Archetype.ALL_ROUNDER);
        String player=session.world().playerGolferId().orElseThrow();
        service.save("review",id,"commercial-c-qa-development");

        // Crafted Pro membership makes the Pro calendar available without manually earning promotion.
        // It is not evidence of naturally achieved promotion or an economic calibration career.
        var mapper=FilesystemSaveGameStore.persistenceMapper();
        var snapshot=(ObjectNode)mapper.valueToTree(session.world().snapshot());
        ((ObjectNode)snapshot.path("tours").path("membership")).put(player,"PRO");
        var pro=World.restore(seed,config,mapper.treeToValue(snapshot,WorldSnapshot.class),IdentityResources.bundled());
        pro.tournamentCommercialAssignments(TournamentCommercialResources.bundled().assignments(),false);
        pro.commercialCatalogue(new ArrayList<>(CommercialResources.bundled().brands().values()),false);
        save(store,"commercial-c-qa-pro",pro,seed,"PRO");
        assertThat(pro.playerSchedule()).anyMatch(e->"pro-grandmaster".equals(e.catalogueId()));
        assertThat(pro.playerSchedule()).anyMatch(e->"pro-tour-championship".equals(e.catalogueId()));

        service.save("review",id,"commercial-c-qa-round-review");
        // Save-as intentionally does not rebind provenance. Reopen this named copy before updating it.
        String reviewId=service.load("review","commercial-c-qa-round-review").id();
        service.advanceWeek("review",reviewId);
        service.simRound("review",reviewId);
        service.saveCareer("review",reviewId);
        assertThat(service.roundReview("review",reviewId).commercialIdentity().displayTitle())
                .isEqualTo("PaceHarbor Carolina Gateway Open");

        var resumed=service.load("review","commercial-c-qa-round-review");
        service.simEvent("review",resumed.id());
        service.completeEvent("review",resumed.id());
        resumed.world().setResting(true);
        resumed.world().advanceSeason();
        save(store,"commercial-c-qa-history",resumed.world(),seed,"DEVELOPMENT");
        assertThat(service.historicalResults("review",resumed.id(),1).getFirst().commercialIdentity().displayTitle())
                .isEqualTo("PaceHarbor Carolina Gateway Open");
        for(String suffix:new String[]{"development","pro","round-review","history"}) {
            String slot="commercial-c-qa-"+suffix;
            assertThat(store.load("review",slot).snapshot()).isNotNull();
            System.out.println("TOURNAMENT_ACCEPTANCE_FIXTURE "+output.toAbsolutePath().resolve("review/"+slot+".json"));
        }
    }

    private static void save(FilesystemSaveGameStore store,String slot,World world,long seed,String tour) {
        var metadata=new SaveMetadata(slot,Instant.now(),world.currentSeason(),world.currentWeek(),
                world.playerGolferId().orElseThrow(),"TournamentCQA "+slot,tour,"c-qa-"+slot);
        store.save("review",slot,new SaveGame(seed,world.config(),world.snapshot(),metadata,null,null,
                "c-qa-"+slot,0,null));
    }
}
