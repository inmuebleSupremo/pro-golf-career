package com.progolf.app.persistence;

import static org.assertj.core.api.Assertions.*;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.progolf.app.commercial.CommercialResources;
import com.progolf.app.identity.IdentityResources;
import com.progolf.sim.economy.*;
import com.progolf.sim.player.*;
import com.progolf.sim.world.*;
import java.nio.file.*;
import java.time.Instant;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Crafted QA careers. Export is opt-in and writes only build output, never application storage. */
class CommercialAcceptanceFixturesTest {
    @TempDir Path temp;
    static final List<CommercialBrand> BRANDS=new ArrayList<>(CommercialResources.bundled().brands().values());
    private SponsorshipBook.Terms terms(String id,CommercialSector sector,int start,int end,double target) {
        var b=BRANDS.stream().filter(x->x.sector()==sector).findFirst().orElseThrow();
        return new SponsorshipBook.Terms(id,b.id(),b.name(),sector.id(),start,end,6,12000000,3000000,
                List.of(new SponsorshipBook.Goal("CUT_RATIO","EXPECTATION",target,0),new SponsorshipBook.Goal("WINS","INCENTIVE",1,1000000)),true);
    }
    @Test void prepareReviewAndClosureCareers() throws Exception {
        Path output=Boolean.getBoolean("commercial.acceptance.export")?Path.of("target/commercial-acceptance"):temp;
        var store=new FilesystemSaveGameStore(output.toString());var mapper=FilesystemSaveGameStore.persistenceMapper();
        for(boolean closure:new boolean[]{false,true}) {
            long seed=closure?91643:91642;var config=new WorldConfig(16,6,3,8,2,0,0);
            var w=World.create(seed,config,10,IdentityResources.bundled());String player=w.createPlayer("Commercial QA",closure?"Closure":"Review",Nationality.USA,20,Archetype.ALL_ROUNDER);
            w.advanceSeason();int start=w.commercialTurn();
            var offers=List.of(terms("review-apparel",CommercialSector.APPAREL,start,start+6,.4),
                    terms("review-finance",CommercialSector.FINANCIAL_SERVICES,start,start+18,.9),
                    terms("review-future",CommercialSector.TRAVEL,start+6,start+12,.4),
                    terms("review-opportunity",CommercialSector.AUTOMOTIVE,start,start+12,.5));
            var book=SponsorshipBook.restore(new SponsorshipBook.Snapshot(1,4,offers.stream().map(t->new SponsorshipBook.Offer(t,1,start+10,"OPEN",false,null)).toList(),List.of(),Map.of(),Map.of(),Set.of(),List.of(),0,null,null,start));
            var snapshot=(ObjectNode)mapper.valueToTree(w.snapshot());
            ((ObjectNode)snapshot.path("accounts").path(player)).set("commercial",mapper.valueToTree(book.snapshot()));
            w=World.restore(seed,config,mapper.treeToValue(snapshot,WorldSnapshot.class),IdentityResources.bundled());w.commercialCatalogue(BRANDS,false);w.setResting(true);
            book=w.playerCommercial();var account=w.financialAccountOf(player);
            for(String target:List.of("review-apparel","review-finance","review-future"))book.command(target,target,1,"ACCEPT",start,account,w.currentDate());
            for(int step=0;step<(closure?9:4);step++) {
                // Explicit crafted sporting facts, not naturally achieved performance or ordinary career history.
                book.result(-100-step,w.commercialTurn(),!closure&&step<2,!closure&&step==0?1:70,100);
                w.advanceWeek();
            }
            assertThat(w.hasPendingPlayerEvent()).isFalse();
            if(closure)assertThat(book.agreements()).anyMatch(a->a.reason().equals("PERFORMANCE"));
            else {assertThat(book.agreements()).anyMatch(a->a.satisfaction().equals("Concerned"));assertThat(book.offers()).anyMatch(o->o.predecessor()!=null);}
            String slot=closure?"commercial-b-qa-closure":"commercial-b-qa-review";
            var game=new SaveGame(seed,config,w.snapshot(),new SaveMetadata(slot,Instant.now(),w.currentSeason(),w.currentWeek(),player,"Commercial QA "+(closure?"Closure":"Review"),"DEVELOPMENT","qa-"+seed),null,null,"qa-"+seed,0,null);
            store.save("review",slot,game);assertThat(store.load("review",slot).snapshot()).isEqualTo(w.snapshot());
            System.out.println("ACCEPTANCE_FIXTURE "+output.toAbsolutePath().resolve("review/"+slot+".json"));
        }
    }
}
