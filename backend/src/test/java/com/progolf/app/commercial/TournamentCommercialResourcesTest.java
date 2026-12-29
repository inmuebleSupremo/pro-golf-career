package com.progolf.app.commercial;

import static org.assertj.core.api.Assertions.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.progolf.sim.world.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
import org.junit.jupiter.api.Test;

class TournamentCommercialResourcesTest {
    private ObjectNode source() throws Exception {
        try (var in = getClass().getResourceAsStream("/commercial/tournament-assignments.json")) {
            return (ObjectNode)new ObjectMapper().readTree(in);
        }
    }
    @Test void allFortyRowsMatchTheIndependentOwnerApprovedDocument() throws Exception {
        byte[] bytes;
        try(var in=getClass().getResourceAsStream("/commercial/tournament-assignments-approved.md")){bytes=in.readAllBytes();}
        assertThat(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes)))
                .isEqualTo("3f0649524f9253d695fd8d5b7a6da3dec5939a86fa4686ef9e8b8e12f967a1e0");
        var resources=TournamentCommercialResources.bundled().assignments();int rows=0,title=0,presenting=0;
        for(String line:new String(bytes,StandardCharsets.UTF_8).split("\\R")) {
            if(!line.matches("^\\|\\s*\\d+\\s*\\|.*"))continue;
            String[] c=Arrays.stream(line.substring(1,line.length()-1).split("\\|",-1)).map(String::strip).toArray(String[]::new);
            var value=resources.get(c[1]);assertThat(value).isNotNull();
            assertThat(value.displayTitle()).isEqualTo(c[3]);
            assertThat(value.titleBrandId()).isEqualTo(c[4].equals("—")?null:c[4]);
            assertThat(value.presentingBrandId()).isEqualTo(c[5].equals("—")?null:c[5]);
            assertThat(value.officialPartnerIds()).containsExactly(c[6].split(",\\s*"));
            if(value.titleBrandId()!=null)title++;if(value.presentingBrandId()!=null)presenting++;rows++;
            assertThat(value.brandIds()).allMatch(id->CommercialResources.bundled().find(id).isPresent());
        }
        assertThat(rows).isEqualTo(40);assertThat(title).isEqualTo(18);assertThat(presenting).isEqualTo(16);
        assertThat(DevelopmentTourCatalogue.forId("coachella-valley").week()).isEqualTo(26);
        assertThat(DevelopmentTourCatalogue.forId("sonoran-invitational").week()).isEqualTo(27);
        assertThat(DevelopmentTourCatalogue.forId("rio-grande-valley").week()).isEqualTo(28);
    }
    @Test void alteredSameRevisionInvalidBrandsMissingRowsAndProtectedNamesAreRejected() throws Exception {
        var changed=source();((ObjectNode)changed.path("assignments").get(0)).put("displayTitle","altered");
        assertThatThrownBy(()->new TournamentCommercialResources(changed)).isInstanceOf(IllegalArgumentException.class);
        var invalid=source();invalid.put("revision",2);((ObjectNode)invalid.path("assignments").get(0)).put("titleBrandId","ZZ99");
        assertThatThrownBy(()->new TournamentCommercialResources(invalid)).isInstanceOf(IllegalArgumentException.class);
        var missing=source();missing.put("revision",2);((com.fasterxml.jackson.databind.node.ArrayNode)missing.path("assignments")).remove(0);
        assertThatThrownBy(()->new TournamentCommercialResources(missing)).isInstanceOf(IllegalArgumentException.class);
        var protectedName=source();protectedName.put("revision",2);
        protectedName.path("assignments").forEach(n->{if(n.path("catalogueId").asText().equals("pro-grandmaster"))((ObjectNode)n).put("displayTitle","changed major");});
        assertThatThrownBy(()->new TournamentCommercialResources(protectedName)).isInstanceOf(IllegalArgumentException.class);
    }
    @Test void newRevisionOnlyDecoratesNewSchedulesAndDoesNotChangeSportingOrPersonalState() throws Exception {
        var config=new WorldConfig(16,30,6,4,2,4,1);
        var control=World.create(1301,config);var enabled=World.create(1301,config);
        var brands=new ArrayList<>(CommercialResources.bundled().brands().values());
        control.commercialCatalogue(brands,true);enabled.commercialCatalogue(brands,true);
        enabled.tournamentCommercialAssignments(TournamentCommercialResources.bundled().assignments(),true);
        var original=enabled.currentSchedule().getFirst().commercialIdentity();assertThat(original).isNotNull();
        assertThat(control.snapshot().accounts()).isEqualTo(enabled.snapshot().accounts());
        assertThat(control.snapshot().golfers()).isEqualTo(enabled.snapshot().golfers());
        for(int i=0;i<40;i++)assertThat(enabled.currentSchedule().get(i).withCommercialIdentity(null)).isEqualTo(control.currentSchedule().get(i));
        var revised=source();revised.put("revision",2);((ObjectNode)revised.path("assignments").get(0)).put("displayTitle","TEST ONLY revised future headline");
        var reordered=((ObjectNode)revised.path("assignments").get(2)).putArray("officialPartnerIds");
        reordered.add("TH04").add("TH03"); // synthetic revision, not a production assignment change
        enabled.tournamentCommercialAssignments(new TournamentCommercialResources(revised).assignments(),false);
        assertThat(enabled.currentSchedule().getFirst().commercialIdentity()).isEqualTo(original);
        control.advanceSeason();enabled.advanceSeason();
        assertThat(enabled.archives().getFirst().schedule().getFirst().commercialIdentity()).isEqualTo(original);
        assertThat(enabled.currentSchedule().getFirst().commercialIdentity().displayTitle()).isEqualTo("TEST ONLY revised future headline");
        var oldPartners=enabled.archives().getFirst().schedule().stream().filter(e->"lowcountry-coastal".equals(e.catalogueId())).findFirst().orElseThrow();
        var newPartners=enabled.currentSchedule().stream().filter(e->"lowcountry-coastal".equals(e.catalogueId())).findFirst().orElseThrow();
        assertThat(oldPartners.commercialIdentity().officialPartnerIds()).containsExactly("TH03","TH04");
        assertThat(newPartners.commercialIdentity().officialPartnerIds()).containsExactly("TH04","TH03");
        assertThat(enabled.snapshot().golfers()).isEqualTo(control.snapshot().golfers());
        assertThat(enabled.snapshot().accounts()).isEqualTo(control.snapshot().accounts());
        assertThat(enabled.snapshot().equipment()).isEqualTo(control.snapshot().equipment());
        assertThat(enabled.snapshot().loadouts()).isEqualTo(control.snapshot().loadouts());
        assertThat(enabled.archives().getFirst().results().stream().map(com.progolf.sim.tournament.TournamentResult.Snapshot::capture).toList())
                .isEqualTo(control.archives().getFirst().results().stream().map(com.progolf.sim.tournament.TournamentResult.Snapshot::capture).toList());
        var restored=World.restore(1301,config,enabled.snapshot());
        restored.tournamentCommercialAssignments(Map.of(),false); // old revision resource unavailable
        assertThat(restored.archives().getFirst().schedule()).isEqualTo(enabled.archives().getFirst().schedule());
        assertThat(restored.tournamentCommercialIdentity(enabled.archives().getFirst().schedule().getFirst().tournamentId())).isEqualTo(original);
    }
    @Test void compactUnassignedWorldsHaveNoInferredSponsors() {
        var world=World.create(1302,new WorldConfig(16,3,1,8,2,0,0));
        world.tournamentCommercialAssignments(TournamentCommercialResources.bundled().assignments(),true);
        assertThat(world.currentSchedule()).allMatch(e->e.catalogueId()==null&&e.commercialIdentity()==null);
    }
}
