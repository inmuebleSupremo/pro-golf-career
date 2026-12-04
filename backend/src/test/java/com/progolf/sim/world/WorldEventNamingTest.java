package com.progolf.sim.world;

import static org.assertj.core.api.Assertions.assertThat;

import com.progolf.sim.player.Archetype;
import com.progolf.sim.player.Nationality;
import com.progolf.sim.tour.TourTier;
import com.progolf.sim.tournament.EventPrestige;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

/** world-schedule (realistic naming): events carry deterministic, flavourful display names. */
class WorldEventNamingTest {

    @Test
    void everyEventHasARealisticName() {
        World world = World.create(1L, WorldConfig.defaults());
        world.createPlayer("Ana", "Rivera", Nationality.ESP, 20, Archetype.ALL_ROUNDER);

        var schedule = world.playerSchedule();
        assertThat(schedule).isNotEmpty();
        assertThat(schedule).allSatisfy(e -> assertThat(e.name()).isNotBlank());

        // Majors carry the fixed, evocative fictional names.
        assertThat(schedule).filteredOn(e -> e.prestige() == EventPrestige.MAJOR)
                .isNotEmpty()
                .allSatisfy(e -> assertThat(Arrays.asList(EventNaming.MAJOR_NAMES)).contains(e.name()));

        // New Development worlds use permanent catalogue titles; championships retain their tour title.
        assertThat(schedule).filteredOn(e -> e.prestige() == EventPrestige.REGULAR)
                .isNotEmpty()
                .anySatisfy(e -> assertThat(e.name()).isEqualTo("Carolina Gateway Open"));
        assertThat(schedule).filteredOn(e -> e.prestige() == EventPrestige.TOUR_CHAMPIONSHIP)
                .allSatisfy(e -> assertThat(e.name()).endsWith("Tour Championship"));
    }

    @Test
    void everyEventHasALocationAndMajorsCarryTheirHintingPlace() {
        World world = World.create(1L, WorldConfig.defaults());
        world.createPlayer("Ana", "Rivera", Nationality.ESP, 20, Archetype.ALL_ROUNDER);
        var schedule = world.playerSchedule();
        // Every event is placed somewhere.
        assertThat(schedule).allSatisfy(e -> assertThat(e.location()).isNotBlank());

        // A major's displayed geography comes from its permanent catalogue identity.
        assertThat(schedule).filteredOn(e -> e.prestige() == EventPrestige.MAJOR)
                .isNotEmpty()
                .allSatisfy(e -> assertThat(ProTourCatalogue.forId(e.catalogueId()).location())
                        .isEqualTo(e.location()));
    }

    @Test
    void theProTourIsAFixedCuratedCalendarIdenticalEverySeed() {
        // Read the whole schedule (not the player's tour-filtered view) so we see the Pro tour directly.
        var a = proNonAnchorLabels(3L);
        var b = proNonAnchorLabels(88L);

        // New careers use the approved permanent catalogue across seeds.
        var curated = ProTourCatalogue.events().stream()
                .filter(e -> e.prestige() != EventPrestige.MAJOR
                        && e.prestige() != EventPrestige.TOUR_CHAMPIONSHIP)
                .map(e -> e.week() + " " + e.name() + " | " + e.location()).toList();
        assertThat(a).containsExactlyElementsOf(curated);

        // ...and are identical across two different seeds (the point: a stable top-tour narrative).
        assertThat(a).isEqualTo(b);
    }

    @Test
    void theDevelopmentTourUsesPermanentCatalogueNames() {
        World world = World.create(1L, WorldConfig.defaults());
        world.createPlayer("Ana", "Rivera", Nationality.ESP, 20, Archetype.ALL_ROUNDER);
        assertThat(world.playerSchedule())
                .filteredOn(e -> e.tier() == TourTier.DEVELOPMENT && e.prestige() == EventPrestige.REGULAR)
                .isNotEmpty()
                .allSatisfy(e -> assertThat(DevelopmentTourCatalogue.forWeek(e.week()).name()).isEqualTo(e.name()));
    }

    /** Season 1's Pro non-major/non-championship events as "week name | location", by week — via the schedule. */
    private static List<String> proNonAnchorLabels(long seed) {
        World world = World.create(seed, WorldConfig.defaults());
        return world.currentSchedule().stream()
                    .filter(e -> e.tier() == TourTier.PRO && e.prestige() != EventPrestige.MAJOR
                            && e.prestige() != EventPrestige.TOUR_CHAMPIONSHIP)
                    .map(e -> e.week() + " " + world.nameFor(e) + " | " + world.locationFor(e))
                    .toList();
    }

    @Test
    void namesAreDeterministicForTheSameSeed() {
        World a = World.create(7L, WorldConfig.defaults());
        World b = World.create(7L, WorldConfig.defaults());
        a.createPlayer("Ana", "Rivera", Nationality.ESP, 20, Archetype.ALL_ROUNDER);
        b.createPlayer("Ana", "Rivera", Nationality.ESP, 20, Archetype.ALL_ROUNDER);
        assertThat(a.playerSchedule().stream().map(PlayerScheduleEntry::name).toList())
                .isEqualTo(b.playerSchedule().stream().map(PlayerScheduleEntry::name).toList());
    }
}
