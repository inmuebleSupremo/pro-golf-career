package com.progolf.app.api;

import static org.assertj.core.api.Assertions.*;
import com.progolf.app.world.*;
import com.progolf.sim.player.*;
import com.progolf.sim.world.*;
import java.nio.file.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.graphql.tester.AutoConfigureGraphQlTester;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.graphql.test.tester.GraphQlTester;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@SpringBootTest
@AutoConfigureGraphQlTester
@WithMockUser(username="commercial-api-owner")
class CommercialGraphQlTest {
    @Autowired WorldService worlds;
    @Autowired GraphQlTester api;
    static final Path SAVES;
    static {try{SAVES=Files.createTempDirectory("commercial-graphql-");}catch(Exception e){throw new ExceptionInInitializerError(e);}}
    @DynamicPropertySource static void storage(DynamicPropertyRegistry r){r.add("progolf.saves.dir",SAVES::toString);}
    @Test void ownedTypedOverviewCommandsAndFinanceAreConnectedAndLegacyAcceptanceIsRejected() {
        String owner="commercial-api-owner";var session=worlds.create(owner,42,new WorldConfig(16,3,1,8,2,0,0));
        worlds.createPlayer(owner,session.id(),"API","Commercial",Nationality.USA,20,Archetype.ALL_ROUNDER);
        var offer=session.world().playerCommercial().offers().getFirst();String id=session.id();
        api.document("query($id:ID!){commercialOverview(id:$id){turn weeks standing checkpointPending offers{revision terms{id brandId annual goals{kind role target}}} finance{sporting commercial income balance}}}")
                .variable("id",id).execute().path("commercialOverview.offers[0].terms.brandId").entity(String.class).isEqualTo(offer.terms().brandId());
        String mutation="mutation($id:ID!,$target:ID!){commercialDecision(id:$id,requestId:\"graphql-accept\",targetId:$target,revision:1,action:\"ACCEPT\"){status message}}";
        for(int i=0;i<2;i++)api.document(mutation).variable("id",id).variable("target",offer.terms().id()).execute()
                .path("commercialDecision.status").entity(String.class).isEqualTo("DURABLE");
        api.document("query($id:ID!){commercialOverview(id:$id){agreements{status releaseEarned releaseBonus releaseRecovery terms{name start end}} finance{commercial income expenditure}}}")
                .variable("id",id).execute().path("commercialOverview.agreements").entityList(Object.class).hasSize(1);
        assertThat(session.world().playerCommercial().snapshot().settlements()).hasSize(1);
        api.document("mutation($id:ID!){acceptSponsorship(id:$id,index:0)}").variable("id",id).execute().errors().satisfy(errors->assertThat(errors).isNotEmpty());
    }
    @Test @WithMockUser(username="incompatible-api-owner")
    void incompatibleAutosaveAdmissionHasAnActionableTypedErrorAndPreservesTheFile() throws Exception {
        var folder=SAVES.resolve("incompatible-api-owner");Files.createDirectories(folder);
        byte[] old="{\"formatVersion\":8,\"checksum\":\"unused\",\"payload\":\"{}\"}".getBytes(java.nio.charset.StandardCharsets.UTF_8);
        Files.write(folder.resolve("autosave.json"),old);
        api.document("mutation{createWorld(seed:42){id}} ").execute().errors().satisfy(errors->{
            assertThat(errors).hasSize(1);assertThat(errors.getFirst().getMessage()).contains("file is preserved");
            assertThat(errors.getFirst().getErrorType().toString()).isEqualTo("INCOMPATIBLE_SAVE");
        });
        assertThat(Files.readAllBytes(folder.resolve("autosave.json"))).isEqualTo(old);
    }
}
