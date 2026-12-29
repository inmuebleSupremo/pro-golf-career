package com.progolf.app.api;

import com.progolf.app.world.WorldService;
import com.progolf.sim.player.*;
import com.progolf.sim.world.WorldConfig;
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
@WithMockUser(username="tournament-api-owner")
class TournamentCommercialGraphQlTest {
    @Autowired WorldService worlds;
    @Autowired GraphQlTester api;
    static final Path SAVES;
    static {try{SAVES=Files.createTempDirectory("tournament-graphql-");}catch(Exception e){throw new ExceptionInInitializerError(e);}}
    @DynamicPropertySource static void storage(DynamicPropertyRegistry r){r.add("progolf.saves.dir",SAVES::toString);}

    @Test void ownedScheduleCalendarAndReviewExposeTheSameCapturedIdentity() {
        String owner="tournament-api-owner";
        var session=worlds.create(owner,1301,new WorldConfig(16,30,6,4,2,4,1));
        String id=session.id();
        worlds.createPlayer(owner,id,"Tournament","API",Nationality.USA,20,Archetype.ALL_ROUNDER);
        String fields="catalogueId revision fingerprint displayTitle titleBrandId presentingBrandId officialPartnerIds";
        api.document("query($id:ID!){playerSchedule(id:$id){name commercialIdentity{"+fields+"}} playerCalendar(id:$id){commercialIdentity{"+fields+"}}}")
                .variable("id",id).execute()
                .path("playerSchedule[0].name").entity(String.class).isEqualTo("Carolina Gateway Open")
                .path("playerSchedule[0].commercialIdentity.displayTitle").entity(String.class).isEqualTo("PaceHarbor Carolina Gateway Open")
                .path("playerCalendar[0].commercialIdentity.displayTitle").entity(String.class).isEqualTo("PaceHarbor Carolina Gateway Open");
        worlds.advanceWeek(owner,id);worlds.simRound(owner,id);
        api.document("query($id:ID!){currentEvent(id:$id){name commercialIdentity{"+fields+"}} roundReview(id:$id){commercialIdentity{"+fields+"}}}")
                .variable("id",id).execute()
                .path("currentEvent.name").entity(String.class).isEqualTo("Carolina Gateway Open")
                .path("currentEvent.commercialIdentity.catalogueId").entity(String.class).isEqualTo("carolina-gateway")
                .path("roundReview.commercialIdentity.displayTitle").entity(String.class).isEqualTo("PaceHarbor Carolina Gateway Open");
    }
}
