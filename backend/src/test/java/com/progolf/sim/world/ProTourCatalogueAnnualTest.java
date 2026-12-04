package com.progolf.sim.world;

import static org.assertj.core.api.Assertions.assertThat;

import com.progolf.sim.course.EnvironmentClassification;
import com.progolf.sim.tour.TourTier;
import com.progolf.sim.tournament.EventPrestige;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class ProTourCatalogueAnnualTest {
    private static final WorldConfig STANDARD = new WorldConfig(8, 30, 1, 4, 12, 4, 1);

    @Test
    void approvedCatalogueAndCalendarAreExact() {
        assertThat(ProTourCatalogue.events()).extracting(e -> e.week() + "|" + e.name() + "|"
                + e.location() + "|" + e.classification() + "|" + e.prestige() + "|" + e.hostPolicy())
                .containsExactly(
                        "1|Baja Peninsula Open|Los Cabos, Baja California Sur, Mexico|DESERT|REGULAR|ROTATING",
                        "2|Lone Star Invitational|Texas, USA|PARKLAND|REGULAR|ROTATING",
                        "4|Sunshine State Showdown|Florida, USA|PARKLAND|SIGNATURE|ROTATING",
                        "5|Palmetto Classic|Aiken, South Carolina, USA|HEATHLAND|REGULAR|ROTATING",
                        "7|The Grandmaster Invitational|Georgia, USA|PARKLAND|MAJOR|FIXED",
                        "8|Queen City Championship|Charlotte, North Carolina, USA|WOODLAND|REGULAR|ROTATING",
                        "9|Great Lakes Classic|Michigan, USA|HEATHLAND|REGULAR|ROTATING",
                        "10|Prairie State Open|Illinois, USA|PARKLAND|REGULAR|ROTATING",
                        "11|Canadian National Open|Ontario, Canada|WOODLAND|REGULAR|ROTATING",
                        "12|New England Invitational|Cape Cod, Massachusetts, USA|LINKS|REGULAR|ROTATING",
                        "14|The National Open|USA|PARKLAND|MAJOR|ROTATING",
                        "15|Irish Links Open|Western coastal Ireland|LINKS|REGULAR|ROTATING",
                        "16|Berkshire Classic|Berkshire, England|HEATHLAND|REGULAR|ROTATING",
                        "17|Links of Britain Championship|Western Scotland / Ayrshire|LINKS|SIGNATURE|ROTATING",
                        "21|The Seaside Open|Great Britain and Ireland|LINKS|MAJOR|ROTATING",
                        "22|Low Countries Invitational|Netherlands|HEATHLAND|SIGNATURE|ROTATING",
                        "24|The Continental Championship|Continental Europe|HEATHLAND|MAJOR|ROTATING",
                        "27|Desert Mountain Challenge|Southern Utah, USA|DESERT|REGULAR|ROTATING",
                        "28|Blue Ridge Mountain Open|Western North Carolina, USA|WOODLAND|REGULAR|ROTATING",
                        "30|Pro Tour Championship|Georgia, USA|PARKLAND|TOUR_CHAMPIONSHIP|FIXED");
        assertThat(ProTourCatalogue.events()).extracting(ProTourCatalogue.Event::id).doesNotHaveDuplicates();
        assertThat(ProTourCatalogue.events()).filteredOn(e -> e.prestige() == EventPrestige.REGULAR).hasSize(12);
        assertThat(ProTourCatalogue.events()).filteredOn(e -> e.prestige() == EventPrestige.SIGNATURE).hasSize(3);
        assertThat(ProTourCatalogue.events()).filteredOn(e -> e.prestige() == EventPrestige.MAJOR).hasSize(4);
        assertThat(ProTourCatalogue.events()).filteredOn(e -> e.prestige() == EventPrestige.TOUR_CHAMPIONSHIP).hasSize(1);
        assertThat(ProTourCatalogue.events()).extracting(ProTourCatalogue.Event::classification)
                .containsExactlyInAnyOrderElementsOf(List.of(
                        EnvironmentClassification.DESERT, EnvironmentClassification.PARKLAND,
                        EnvironmentClassification.PARKLAND, EnvironmentClassification.HEATHLAND,
                        EnvironmentClassification.PARKLAND, EnvironmentClassification.WOODLAND,
                        EnvironmentClassification.HEATHLAND, EnvironmentClassification.PARKLAND,
                        EnvironmentClassification.WOODLAND, EnvironmentClassification.LINKS,
                        EnvironmentClassification.PARKLAND, EnvironmentClassification.LINKS,
                        EnvironmentClassification.HEATHLAND, EnvironmentClassification.LINKS,
                        EnvironmentClassification.LINKS, EnvironmentClassification.HEATHLAND,
                        EnvironmentClassification.HEATHLAND, EnvironmentClassification.DESERT,
                        EnvironmentClassification.WOODLAND, EnvironmentClassification.PARKLAND));
        int run = 0;
        String previous = null;
        for (var event : ProTourCatalogue.events()) {
            String family = event.classification() == EnvironmentClassification.WOODLAND
                    ? "PARKLAND" : event.classification().name();
            run = family.equals(previous) ? run + 1 : 1;
            assertThat(run).isLessThanOrEqualTo(2);
            previous = family;
        }

        World world = World.create(47L, STANDARD);
        assertThat(world.currentSchedule()).hasSize(40);
        String[] development = {
                "Carolina Gateway Open", "Sandhills Classic", "Lowcountry Coastal Open", "Piedmont Challenge",
                "Southeastern Invitational", null, null, "Ohio Valley Open", "Lake Michigan Dunes Classic",
                "Pine Barrens Open", null, "Hudson Valley Open", "Westchester Championship", null,
                "Ardennes Woodland Open", null, "Surrey Heath Invitational", "Northumbria Links Classic",
                "Irish Midlands Open", "Fife Coast Championship", null, null, "Pacific Coast Classic", null,
                null, "Coachella Valley Classic", "Sonoran Invitational", "Rio Grande Valley Open",
                "Development Tour Championship", null
        };
        String[] pro = {
                "Baja Peninsula Open", "Lone Star Invitational", null, "Sunshine State Showdown",
                "Palmetto Classic", null, "The Grandmaster Invitational", "Queen City Championship",
                "Great Lakes Classic", "Prairie State Open", "Canadian National Open", "New England Invitational",
                null, "The National Open", "Irish Links Open", "Berkshire Classic",
                "Links of Britain Championship", null, null, null, "The Seaside Open",
                "Low Countries Invitational", null, "The Continental Championship", null, null,
                "Desert Mountain Challenge", "Blue Ridge Mountain Open", null, "Pro Tour Championship"
        };
        for (int week = 1; week <= 30; week++) {
            int calendarWeek = week;
            assertThat(world.currentSchedule().stream().filter(e -> e.week() == calendarWeek && e.tier() == TourTier.DEVELOPMENT)
                    .map(world::nameFor).toList()).containsExactly(development[week - 1] == null ? new String[0]
                            : new String[] {development[week - 1]});
            assertThat(world.currentSchedule().stream().filter(e -> e.week() == calendarWeek && e.tier() == TourTier.PRO)
                    .map(world::nameFor).toList()).containsExactly(pro[week - 1] == null ? new String[0]
                            : new String[] {pro[week - 1]});
        }
        assertThat(world.currentSchedule()).extracting(ScheduledTournament::week).isSorted();
        assertThat(world.snapshot().proCatalogueVersion()).isEqualTo(ProTourCatalogue.VERSION);
        assertThat(world.snapshot().proVenueRegistryVersion()).isEqualTo(ProTourCatalogue.VENUE_VERSION);
        assertThat(world.snapshot().calendarPolicy()).isEqualTo(CalendarPolicy.ANNUAL_2026);
    }

    @Test
    void venueRecipesRotateDeterministicallyAndMaterializeLazily() {
        assertThat(ProTourCatalogue.venues()).hasSize(56).extracting(ProTourCatalogue.Venue::id).doesNotHaveDuplicates();
        for (var event : ProTourCatalogue.events()) {
            var indices = ProTourCatalogue.eligibleIndices(event.id());
            assertThat(indices).hasSize(event.hostPolicy() == ProTourCatalogue.HostPolicy.FIXED ? 1 : 3);
            for (int index : indices) {
                var venue = ProTourCatalogue.venue(index);
                assertThat(venue.eventId()).isEqualTo(event.id());
                assertThat(venue.classification()).isEqualTo(event.classification());
                assertThat(event.eligibleRegions()).contains(venue.region());
            }
            if (indices.size() == 3) {
                assertThat(List.of(ProTourCatalogue.selectedVenueIndex(event, 47L, 1),
                        ProTourCatalogue.selectedVenueIndex(event, 47L, 2),
                        ProTourCatalogue.selectedVenueIndex(event, 47L, 3)))
                        .containsExactlyInAnyOrderElementsOf(indices);
                assertThat(ProTourCatalogue.selectedVenueIndex(event, 47L, 4))
                        .isEqualTo(ProTourCatalogue.selectedVenueIndex(event, 47L, 1));
            } else {
                assertThat(ProTourCatalogue.selectedVenueIndex(event, 47L, 2)).isEqualTo(indices.getFirst());
            }
        }
        World world = World.create(47L, STANDARD);
        assertThat(world.generatedProCourseCount()).isZero();
        var pro = world.currentSchedule().stream().filter(e -> e.tier() == TourTier.PRO).toList();
        var grandmaster = pro.stream().filter(e -> e.catalogueId().equals("pro-grandmaster")).findFirst().orElseThrow();
        var finale = pro.stream().filter(e -> e.catalogueId().equals("pro-tour-championship")).findFirst().orElseThrow();
        assertThat(world.hostIdentityFor(grandmaster).id()).isNotEqualTo(world.hostIdentityFor(finale).id());
        assertThat(world.hostIdentityFor(grandmaster).name()).isNotEqualTo(world.hostIdentityFor(finale).name());
        assertThat(world.courseFor(grandmaster.courseIndex()).holes())
                .isNotEqualTo(world.courseFor(finale.courseIndex()).holes());
        assertThat(world.generatedProCourseCount()).isEqualTo(2);
        for (var event : pro) {
            var catalogue = ProTourCatalogue.forId(event.catalogueId());
            var host = world.hostIdentityFor(event);
            assertThat(event.venueId()).isEqualTo(ProTourCatalogue.venue(event.courseIndex() - 66).id());
            assertThat(host.region()).isIn(catalogue.eligibleRegions());
            assertThat(host.classification()).isEqualTo(catalogue.classification());
            assertThat(world.courseTypeFor(event)).isEqualTo(catalogue.classification().name());
            assertThat(world.courseFamilyFor(host.classification()))
                    .isEqualTo(catalogue.classification() == EnvironmentClassification.WOODLAND
                            ? "PARKLAND" : catalogue.classification().name());
        }
        var opening = pro.getFirst();
        var course = world.courseFor(opening.courseIndex());
        assertThat(world.generatedProCourseCount()).isEqualTo(3);
        assertThat(course.identity()).isEqualTo(world.hostIdentityFor(opening));
        World restored = World.restore(47L, STANDARD, world.snapshot());
        assertThat(restored.generatedProCourseCount()).isZero();
        assertThat(restored.currentSchedule()).isEqualTo(world.currentSchedule());
        assertThat(restored.courseFor(opening.courseIndex())).isEqualTo(course);
        world.advanceSeason();
        for (var first : pro) {
            var next = world.currentSchedule().stream().filter(e -> e.catalogueId().equals(first.catalogueId()))
                    .findFirst().orElseThrow();
            assertThat(next.tournamentId()).isNotEqualTo(first.tournamentId());
            if (ProTourCatalogue.forId(first.catalogueId()).hostPolicy() == ProTourCatalogue.HostPolicy.FIXED) {
                assertThat(next.venueId()).isEqualTo(first.venueId());
            } else {
                assertThat(next.venueId()).isNotEqualTo(first.venueId());
            }
        }
    }

    @Test
    void annualDatesAreStableAcrossLeapYearsAndRankingClockRetainsPlayableIntervals() {
        WorldCalendar calendar = new WorldCalendar(30, 2026, CalendarPolicy.ANNUAL_2026);
        String[] approved2026 = {"2026-01-15", "2026-02-12", "2026-02-26", "2026-03-05", "2026-03-19",
                "2026-04-02", "2026-04-09", "2026-04-23", "2026-05-07", "2026-05-14", "2026-05-21",
                "2026-05-28", "2026-06-04", "2026-06-11", "2026-06-18", "2026-06-25", "2026-07-02",
                "2026-07-09", "2026-07-16", "2026-07-23", "2026-07-30", "2026-08-13", "2026-08-20",
                "2026-08-27", "2026-09-17", "2026-10-01", "2026-10-08", "2026-10-15", "2026-10-22",
                "2026-10-29"};
        for (int season = 1; season <= 10; season++) {
            List<LocalDate> dates = new ArrayList<>();
            for (int week = 1; week <= 30; week++) {
                LocalDate date = calendar.dateFor(season, week);
                dates.add(date);
                assertThat(date.getDayOfWeek()).isEqualTo(DayOfWeek.THURSDAY);
                if (season == 1) assertThat(date.toString()).isEqualTo(approved2026[week - 1]);
                assertThat(calendar.rankingDateFor(season, week))
                        .isEqualTo(LocalDate.of(2026, 1, 1).plusWeeks((season - 1) * 30L + week - 1));
            }
            assertThat(dates).isSorted();
            if (season < 10) assertThat(dates.getLast()).isBefore(calendar.dateFor(season + 1, 1));
        }
        assertThat(calendar.dateFor(3, 3)).isEqualTo(LocalDate.of(2028, 2, 24));
        for (int i = 0; i < 30; i++) calendar.advance();
        assertThat(calendar.currentSeason()).isEqualTo(2);
        assertThat(calendar.currentWeek()).isEqualTo(1);
        assertThat(calendar.rankingDate()).isEqualTo(LocalDate.of(2026, 1, 1).plusWeeks(30));

        World world = World.create(47L, STANDARD);
        assertThat(world.currentDate()).isEqualTo(LocalDate.of(2026, 1, 15));
        world.advanceWeek();
        assertThat(world.snapshot().ranking().awards()).isNotEmpty()
                .allSatisfy(award -> assertThat(award.date()).isEqualTo(LocalDate.of(2026, 1, 1)));
        assertThat(world.snapshot().seasonResults()).isNotEmpty();
        for (int i = 1; i < 30; i++) world.advanceWeek();
        assertThat(world.currentSeason()).isEqualTo(2);
        assertThat(world.currentWeek()).isEqualTo(1);
        assertThat(world.currentDate().getYear()).isEqualTo(2027);
        assertThat(world.rankingSnapshots()).hasSize(1)
                .first().satisfies(snapshot -> assertThat(snapshot.asOf())
                        .isEqualTo(LocalDate.of(2026, 1, 1).plusWeeks(29)));
    }

    @Test
    void nonStandardWorldKeepsProportionalLegacyCalendarWithoutCatalogueProvenance() {
        WorldConfig custom = new WorldConfig(40, 6, 3, 20, 4);
        World world = World.create(47L, custom);
        assertThat(world.snapshot().proCatalogueVersion()).isNull();
        assertThat(world.snapshot().proVenueRegistryVersion()).isNull();
        assertThat(world.snapshot().calendarPolicy()).isEqualTo(CalendarPolicy.LEGACY_CONSECUTIVE_WEEKS);
        assertThat(world.currentDate()).isEqualTo(LocalDate.of(2026, 1, 1));
        assertThat(world.currentSchedule()).allSatisfy(e -> {
            assertThat(e.catalogueId()).isNull();
            assertThat(e.venueId()).isNull();
        });
        assertThat(World.restore(47L, custom, world.snapshot()).currentSchedule()).isEqualTo(world.currentSchedule());
    }
}
