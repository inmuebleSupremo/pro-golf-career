package com.progolf.app.identity;

import static org.assertj.core.api.Assertions.*;
import com.progolf.sim.player.*;
import com.progolf.sim.world.World;
import java.time.LocalDate;
import java.util.*;
import org.junit.jupiter.api.Test;

class IdentityEditorialTest {
    private final IdentityResources resources = IdentityResources.bundled();
    private static Identity legacy(String nationality) {
        return new Identity("Legacy", "Golfer", Nationality.valueOf(nationality),
                LocalDate.of(1995, 1, 1), Archetype.ALL_ROUNDER);
    }

    @Test void nationalOptionsStayCoherentAndCanadianLocalityAssociationIsNotExclusive() {
        var profiles = new HashMap<String, IdentityResources.Profile>();
        resources.data().profiles().forEach(p -> profiles.put(p.id(), p));
        var seen = new HashSet<String>();
        boolean frenchOutsideQuebec = false, englishInQuebec = false, frenchInQuebec = false;
        var quebec = Set.of("Québec", "Sherbrooke", "Trois-Rivières");
        for (String country : List.of("ZAF", "CAN")) for (int i = 0; i < 400; i++) {
            String id = "editorial-coherence-" + country + "-" + i;
            var nation = resources.nation(country);
            var option = resources.namingOption(id, nation);
            var profile = profiles.get(option.profile());
            var identity = resources.assign(legacy(country), id, Set.of(), true);
            assertThat(profile.given()).extracting(IdentityResources.WeightedName::text).contains(identity.firstName());
            assertThat(profile.family()).extracting(IdentityResources.WeightedName::text).contains(identity.lastName());
            assertThat(identity.nameOrder()).isEqualTo(profile.order());
            assertThat(identity.nationality().name()).isEqualTo(country);
            assertThat(resources.assign(legacy(country), id, Set.of(), true)).isEqualTo(identity);
            seen.add(option.id());
            if (option.id().equals("canadian-french")) {
                frenchOutsideQuebec |= !quebec.contains(identity.hometown());
                frenchInQuebec |= quebec.contains(identity.hometown());
            }
            if (option.id().equals("canadian-english")) englishInQuebec |= quebec.contains(identity.hometown());
        }
        assertThat(seen).containsExactlyInAnyOrder("south-african-afrikaans", "south-african-english", "canadian-english", "canadian-french");
        assertThat(frenchOutsideQuebec && frenchInQuebec && englishInQuebec).isTrue();
        var canadian = resources.data().namingOptions().get("CAN");
        assertThat(canadian).extracting(IdentityResources.NamingOption::weight).containsExactly(85, 15);
        assertThat(resources.data().namingOptions().get("ZAF")).extracting(IdentityResources.NamingOption::weight).containsExactly(70, 30);
        assertThat(canadian.get(1).townWeights()).containsEntry("Québec", 4);
    }

    @Test void catalogueEligibilityAndNationalWeightsRemainExactlyTheAcceptedCandidate() {
        Map<String, Integer> expected = Map.ofEntries(
                Map.entry("USA", 3050), Map.entry("ENG", 1000), Map.entry("JPN", 800), Map.entry("AUS", 700),
                Map.entry("ZAF", 600), Map.entry("KOR", 600), Map.entry("SWE", 350), Map.entry("ESP", 350),
                Map.entry("FRA", 300), Map.entry("CAN", 300), Map.entry("DNK", 250), Map.entry("SCO", 200),
                Map.entry("IRL", 200), Map.entry("NZL", 150), Map.entry("GER", 150), Map.entry("ITA", 150),
                Map.entry("THA", 150), Map.entry("IND", 120), Map.entry("CHN", 120), Map.entry("ARG", 100),
                Map.entry("MEX", 100), Map.entry("NOR", 100), Map.entry("NLD", 80), Map.entry("NIR", 50),
                Map.entry("WAL", 30), Map.entry("GBR", 0));
        var actual = new HashMap<String, Integer>();
        resources.data().nationalities().forEach(n -> actual.put(n.id(), n.weight()));
        assertThat(actual).isEqualTo(expected);
        for (String country : List.of("ESP", "ARG", "MEX"))
            assertThat(resources.data().namingOptions().get(country).getFirst().profile()).isEqualTo("spanish");
        assertThat(resources.data().namingOptions().get("ESP").getFirst().secondFamilyPercent()).isEqualTo(40);
        assertThat(resources.data().namingOptions().get("ARG").getFirst().secondFamilyPercent()).isEqualTo(15);
        assertThat(resources.data().namingOptions().get("MEX").getFirst().secondFamilyPercent()).isEqualTo(30);
        assertThat(resources.data().profiles()).hasSize(18);
        assertThat(resources.data().namingOptions()).doesNotContainKeys("SCO", "IRL", "NIR", "WAL");
    }

    @Test void exclusionsRejectKnownGenerationAndNormalizeAccentsCaseSpacesAndApostrophes() {
        assertThat(resources.isBlocked("  JÉSPER   SVÉNSSON ")).isTrue();
        assertThat(resources.isBlocked("Sergio Garci\u0301a")).isTrue();
        // This permanent ID produced Jesper Svensson in the pre-refinement seed-7 review.
        var next = resources.assign(legacy("SWE"), "golfer-b3a224bdec90c906", Set.of(), true);
        assertThat(next.fullName()).isNotEqualTo("Jesper Svensson");
        assertThat(resources.isBlocked(next.fullName())).isFalse();
        var d = resources.data();
        var synthetic = new IdentityResources(new IdentityResources.Data(d.revision(), d.nationalities(), d.profiles(),
                List.of("Émile O'Connor"), d.namingOptions()));
        assertThat(synthetic.isBlocked(" e\u0301MILE  O’CONNOR ")).isTrue();
    }

    @Test void alreadyAssignedIdentityRemainsStableEvenIfNewlyExcludedOrItsPoolChanges() {
        var assigned = new Identity("Jesper", "Svensson", Nationality.SWE, LocalDate.of(1995, 1, 1),
                Archetype.ALL_ROUNDER, NameOrder.GIVEN_FIRST, "Malmö", 1);
        assertThat(resources.assign(assigned, "existing-golfer", Set.of(assigned.fullName()), false)).isSameAs(assigned);
        var world = World.create(42, IdentityMigrationTest.SMALL, 1, resources);
        var snapshot = world.snapshot();
        assertThat(IdentityMigration.migrate(snapshot, resources)).isSameAs(snapshot);
    }

    @Test void invalidEditorialReferencesAndWeightsFailDuringResourceLoading() {
        var valid = resources.data().namingOptions().get("CAN").getFirst();
        for (var invalid : List.of(
                new IdentityResources.NamingOption(valid.id(), "missing", 1, Map.of(), Map.of(), 0, Map.of()),
                new IdentityResources.NamingOption(valid.id(), valid.profile(), 0, Map.of(), Map.of(), 0, Map.of()),
                new IdentityResources.NamingOption(valid.id(), valid.profile(), 1, Map.of("Invented missing key", 2), Map.of(), 0, Map.of()),
                new IdentityResources.NamingOption(valid.id(), valid.profile(), 1, Map.of(), Map.of("Smith", -1), 0, Map.of()),
                new IdentityResources.NamingOption(valid.id(), valid.profile(), 1, Map.of(), Map.of(), 101, Map.of()),
                new IdentityResources.NamingOption(valid.id(), valid.profile(), 1, Map.of(), Map.of(), 0, Map.of("Unavailable town", 2)))) {
            var d = resources.data();
            assertThatThrownBy(() -> new IdentityResources(new IdentityResources.Data(d.revision(), d.nationalities(),
                    d.profiles(), d.blockedFullNames(), Map.of("CAN", List.of(invalid)))))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }
}
