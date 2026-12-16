package com.progolf.app.identity;
import static org.assertj.core.api.Assertions.*;
import com.progolf.sim.core.*;
import com.progolf.sim.player.*;
import com.progolf.sim.population.*;
import java.util.*;
import org.junit.jupiter.api.Test;

class GolferIdentityTest {
    private final IdentityResources resources = IdentityResources.bundled();
    @Test void newIdentitiesPreserveEverySportingGenerationField() {
        for (long seed : new long[]{7, 42, 2026}) {
            var base = new SeedCoordinate(seed,1,0,0,0,0,0);
            var legacy = LegacyIdentityGeneration.generate(base,640);
            var improved = PopulationGenerator.generate(base,640,resources);
            assertThat(improved.stream().map(g -> IdentityResources.key(g.player().identity().fullName())).distinct().count()).isEqualTo(640);
            for (int i=0;i<640;i++) {
                var a=legacy.get(i);var b=improved.get(i);
                assertThat(b).usingRecursiveComparison().ignoringFields("player.identity", "decisionPolicy").isEqualTo(a);
                assertThat(b.policy().orElseThrow().defaultStrategy()).isEqualTo(a.policy().orElseThrow().defaultStrategy());
                assertThat(b.player().identity().dateOfBirth()).isEqualTo(a.player().identity().dateOfBirth());
                assertThat(b.player().identity().archetype()).isEqualTo(a.player().identity().archetype());
                assertThat(b.player().identity().nationality()).isNotEqualTo(Nationality.GBR);
                assertThat(b.player().identity().hometown()).isNotBlank();
                assertThat(b.player().identity().namingRevision()).isEqualTo(1);
            }
            assertThat(PopulationGenerator.generate(base,640,resources).stream().map(g->g.player().identity()).toList()).isEqualTo(improved.stream().map(g->g.player().identity()).toList());
            Set<String> used = new HashSet<>();improved.forEach(g->used.add(g.player().identity().fullName()));
            for (int i=640;i<660;i++) {
                var replacementBase = new SeedCoordinate(seed,7,0,0,0,0,0);
                var before=LegacyIdentityGeneration.generateOne(replacementBase,i);var after=PopulationGenerator.generateOne(replacementBase,i,resources,used);
                assertThat(after).usingRecursiveComparison().ignoringFields("player.identity", "decisionPolicy").isEqualTo(before);
                assertThat(after.player().identity().dateOfBirth()).isEqualTo(before.player().identity().dateOfBirth());
                assertThat(after.player().identity().archetype()).isEqualTo(before.player().identity().archetype());
                assertThat(after.player().identity().nationality()).isNotEqualTo(Nationality.GBR);
                assertThat(used.add(after.player().identity().fullName())).isTrue();
            }
        }
    }
    @Test void catalogueHasExactlyApprovedEligibilityAndSupportsUnicodeCompoundsAndFamilyOrder() {
        assertThat(resources.data().nationalities()).hasSize(26);
        assertThat(resources.data().nationalities().stream().mapToInt(IdentityResources.Nation::weight).sum()).isEqualTo(10000);
        assertThat(resources.nation("GBR").weight()).isZero();
        var date=java.time.LocalDate.of(2000,1,1);
        var compound=new Identity("José Luis","de la Vega",Nationality.ESP,date,Archetype.FUTURE_PRODIGY);
        assertThat(compound.fullName()).isEqualTo("José Luis de la Vega");
        assertThat(compound.compactName()).isEqualTo("J. de la Vega");
        var family=new Identity("Min-jun","Kim",Nationality.KOR,date,Archetype.FUTURE_PRODIGY,NameOrder.FAMILY_FIRST,"Busan",1);
        assertThat(family.fullName()).isEqualTo("Kim Min-jun");
        assertThat(family.compactName()).isEqualTo("Kim M.");
        assertThat(IdentityResources.key("  Émile  D’Angelo ")).isEqualTo(IdentityResources.key("Émile D'Angelo"));
    }
    @Test void identityCollisionsCannotConsumeSportingDraws() {
        var base=new SeedCoordinate(1,7,0,0,0,0,0); var first=PopulationGenerator.generateOne(base,900,resources,Set.of());
        var collision=PopulationGenerator.generateOne(base,900,resources,Set.of(first.player().identity().fullName()));
        assertThat(collision.player().identity().fullName()).isNotEqualTo(first.player().identity().fullName());
        assertThat(collision).usingRecursiveComparison().ignoringFields("player.identity", "decisionPolicy").isEqualTo(first);
        assertThat(collision.player().identity().hometown()).isEqualTo(first.player().identity().hometown());
        assertThat(collision.player().identity().nationality()).isEqualTo(first.player().identity().nationality());
    }
}
