package com.progolf.app.identity;
import static org.assertj.core.api.Assertions.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.progolf.sim.core.SeedCoordinate;
import com.progolf.sim.population.PopulationGenerator;
import com.progolf.sim.player.*;
import java.nio.file.*;
import java.util.*;
import org.junit.jupiter.api.Test;
class IdentityContentReviewTest {
    @Test void actualGeneratedPopulationsAndEveryNationalityAreReviewable() throws Exception {
        var resources=IdentityResources.bundled();var populations=new ArrayList<Map<String,Object>>();
        for(long seed:new long[]{7,42,2026}){
            var population=PopulationGenerator.generate(new SeedCoordinate(seed,1,0,0,0,0,0),640,resources);
            var rows=population.stream().map(g->Map.of("id",g.player().id(),"name",g.player().identity().fullName(),"given",g.player().identity().firstName(),"family",g.player().identity().lastName(),"nationality",g.player().identity().nationality().name(),"hometown",g.player().identity().hometown(),"age",2026-g.player().identity().dateOfBirth().getYear(),"namingOption",resources.namingOption(g.player().id(), resources.nation(g.player().identity().nationality().name())).id())).toList();
            long unique=rows.stream().map(x->x.get("name")).distinct().count();assertThat(unique).isEqualTo(640);
            populations.add(Map.of("seed",seed,"unique",unique,"golfers",rows));
        }
        var examples=new LinkedHashMap<String,Object>();
        for(var nation:resources.data().nationalities())if(nation.weight()>0){
            var rows=new ArrayList<String>();
            for(int i=0;i<12;i++){
                var legacy=new Identity("Legacy","Golfer",Nationality.valueOf(nation.id()),java.time.LocalDate.of(1982+i*2,1,1),Archetype.FUTURE_PRODIGY);
                rows.add(resources.assign(legacy,"catalogue-"+nation.id()+"-"+i,Set.of(),true).fullName());
            }
            examples.put(nation.id(),rows);
        }
        // Force nationality, then retain actual policy-selected variants; never bypass construction policy.
        var editorialExamples = new LinkedHashMap<String,Object>();
        for (var entry : resources.data().namingOptions().entrySet()) for (var option : entry.getValue()) {
            var rows = new ArrayList<Map<String,String>>();
            for (int i=0; i<2000 && rows.size()<8; i++) {
                String id="editorial-sample-"+entry.getKey()+"-"+i;
                if (!resources.namingOption(id, resources.nation(entry.getKey())).id().equals(option.id())) continue;
                var legacy=new Identity("Legacy","Golfer",Nationality.valueOf(entry.getKey()),java.time.LocalDate.of(1995,1,1),Archetype.ALL_ROUNDER);
                var assigned=resources.assign(legacy,id,Set.of(),true);
                rows.add(Map.of("id",id,"name",assigned.fullName(),"hometown",assigned.hometown(),"nationality",entry.getKey(),"profile",option.profile()));
            }
            assertThat(rows).hasSize(8);
            editorialExamples.put(option.id(), rows);
        }
        String output=System.getProperty("identity.review.dir");
        if(output!=null){Path dir=Path.of(output);Files.createDirectories(dir);new ObjectMapper().writerWithDefaultPrettyPrinter().writeValue(dir.resolve("generated-populations.json").toFile(),Map.of("populations",populations,"examples",examples,"editorialExamples",editorialExamples,"catalogueSha256", java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(IdentityResources.class.getResourceAsStream("/identities/catalogue.json").readAllBytes()))));}
    }
}
