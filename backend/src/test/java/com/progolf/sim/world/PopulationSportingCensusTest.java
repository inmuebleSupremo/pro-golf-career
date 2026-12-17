package com.progolf.sim.world;

import static org.assertj.core.api.Assertions.*;
import com.progolf.app.identity.IdentityResources;
import com.progolf.sim.core.*;
import com.progolf.sim.player.*;
import com.progolf.sim.tour.*;
import java.lang.reflect.*;
import java.util.*;
import org.junit.jupiter.api.Test;

/** Actual field construction over the calendar with frozen opening-state priorities/health.
 * No scores, results, injuries, progression, points or full-season participation are simulated. */
class PopulationSportingCensusTest {
    private static double ability(ProfessionalGolfer g) { return mean(g.player().attributes()); }
    private static double mean(Attributes attributes) {
        return Arrays.stream(Attribute.values()).mapToInt(attributes::get).average().orElseThrow();
    }
    private static String distribution(List<Double> values) {
        var sorted = values.stream().sorted().toList();
        return String.format(Locale.ROOT, "%.3f/%.3f/%.3f/%.3f", sorted.getFirst(),
                sorted.get((int) Math.floor((sorted.size() - 1) * .1)),
                sorted.stream().mapToDouble(Double::doubleValue).average().orElseThrow(),
                sorted.get((int) Math.floor((sorted.size() - 1) * .9)));
    }
    private static Object build(World world, ScheduledTournament event) throws Exception {
        var method = World.class.getDeclaredMethod("buildEvent", ScheduledTournament.class);
        method.setAccessible(true); return method.invoke(world, event);
    }
    @SuppressWarnings("unchecked")
    private static List<ProfessionalGolfer> field(Object built) throws Exception {
        if (built == null) return List.of();
        var method = built.getClass().getDeclaredMethod("field"); method.setAccessible(true);
        return (List<ProfessionalGolfer>) method.invoke(built);
    }
    @SuppressWarnings("unchecked")
    private static void clearCommitments(World world) throws Exception {
        var declared = World.class.getDeclaredField("committedThisWeek"); declared.setAccessible(true);
        ((Set<String>) declared.get(world)).clear();
    }

    @Test void representativeFrozenOpeningCensus() throws Exception {
        System.out.println("POPULATION CENSUS: distributions=min/p10/mean/p90; frozen opening-state actual field builds, no season outcomes");
        for (long seed : new long[]{11, 42, 2026}) {
            var defaults = WorldConfig.defaults();
            var legacyConfig = new WorldConfig(640, defaults.weeksPerSeason(), defaults.eventsPerTierPerSeason(),
                    defaults.fieldSize(), defaults.coursePoolSize(), defaults.majorsPerSeason(), defaults.signatureEventsPerTier());
            var baseline = World.create(seed, legacyConfig, 1, IdentityResources.bundled());
            var candidate = World.create(seed, defaults, 1, IdentityResources.bundled());
            // Fixed sporting coordinates and identity integration are unchanged for the retained generation indices.
            assertThat(baseline.snapshot().golfers()).containsAll(candidate.snapshot().golfers());
            assertThat(candidate.currentSchedule()).isEqualTo(baseline.currentSchedule());
            for (var world : List.of(baseline, candidate)) census(seed, world);
        }
    }

    private static void census(long seed, World world) throws Exception {
        var initial = world.snapshot();
        var pro = world.activeGolferIds().stream().filter(id -> world.tourOf(id).orElseThrow() == TourTier.PRO).toList();
        var dev = world.activeGolferIds().stream().filter(id -> world.tourOf(id).orElseThrow() == TourTier.DEVELOPMENT).toList();
        assertThat(pro).hasSize(102);
        var starts = new HashMap<String, Integer>();
        var proFields = new ArrayList<Integer>(); var devFields = new ArrayList<Integer>();
        var majorPro = new ArrayList<Integer>(); var majorDev = new ArrayList<Integer>();
        var proFieldAbilities = new ArrayList<Double>();
        var events = world.currentSchedule().stream().sorted(Comparator.comparingInt(ScheduledTournament::week)
                .thenComparingInt(e -> e.prestige().isMajor() ? 0 : 1)).toList();
        int week = -1;
        for (var event : events) {
            if (week != event.week()) { clearCommitments(world); week = event.week(); }
            var field = field(build(world, event));
            assertThat(field).hasSizeLessThanOrEqualTo(120);
            assertThat(field.stream().map(ProfessionalGolfer::id)).doesNotHaveDuplicates();
            field.forEach(g -> starts.merge(g.id(), 1, Integer::sum));
            if (event.prestige().isMajor()) {
                majorPro.add((int) field.stream().filter(g -> pro.contains(g.id())).count());
                majorDev.add((int) field.stream().filter(g -> dev.contains(g.id())).count());
                assertThat(field).hasSize(120);
            } else if (event.tier() == TourTier.PRO) {
                proFields.add(field.size());
                proFieldAbilities.add(field.stream().mapToDouble(PopulationSportingCensusTest::ability).average().orElse(0));
                assertThat(field).allMatch(g -> pro.contains(g.id()));
            } else {
                devFields.add(field.size());
                assertThat(field).hasSize(120);
                assertThat(field).allMatch(g -> dev.contains(g.id()));
            }
        }
        assertThat(proFields).hasSize(16); assertThat(devFields).hasSize(20); assertThat(majorPro).hasSize(4);
        assertThat(proFields).allMatch(n -> n == 102);
        var counts = dev.stream().map(id -> starts.getOrDefault(id, 0)).sorted().toList();
        int zero = (int) counts.stream().filter(n -> n == 0).count();
        int few = (int) counts.stream().filter(n -> n > 0 && n <= 2).count();
        int top120Starts = counts.stream().sorted(Comparator.reverseOrder()).limit(120).mapToInt(Integer::intValue).sum();
        int devStarts = counts.stream().mapToInt(Integer::intValue).sum();
        System.out.printf(Locale.ROOT,
                "POPULATION seed=%d AI=%d attrs=%s potential=%s Pro-attrs=%s Pro-potential=%s Pro-field-mean=%.3f Pro-fields=%s Dev-fields=%s Major-Pro=%s Major-Dev=%s Dev-zero=%d Dev-1to2=%d Dev-median=%d Dev-max=%d Dev-starts=%d top120-share=%.4f%n",
                seed, world.config().populationSize(),
                distribution(world.activeGolferIds().stream().map(id -> ability(world.golferOf(id))).toList()),
                distribution(world.activeGolferIds().stream().map(id -> mean(world.golferOf(id).player().potential())).toList()),
                distribution(pro.stream().map(id -> ability(world.golferOf(id))).toList()),
                distribution(pro.stream().map(id -> mean(world.golferOf(id).player().potential())).toList()),
                proFieldAbilities.stream().mapToDouble(Double::doubleValue).average().orElseThrow(),
                new TreeSet<>(proFields), new TreeSet<>(devFields), majorPro, majorDev, zero, few,
                counts.get(counts.size() / 2), counts.getLast(), devStarts, (double) top120Starts / devStarts);
        assertThat(world.snapshot().ranking()).isEqualTo(initial.ranking());
        assertThat(world.snapshot().tours()).isEqualTo(initial.tours());
        assertThat(world.snapshot().seasonResults()).isEmpty();
        assertThat(world.snapshot().statistics()).isEqualTo(initial.statistics());
    }

    @Test void humanDisplacesLastDevelopmentEntrantButHasNoGuaranteedMajorPlace() throws Exception {
        var world = World.create(42, WorldConfig.defaults(), 1, IdentityResources.bundled());
        var ordinary = world.currentSchedule().stream().filter(e -> e.tier() == TourTier.DEVELOPMENT && !e.prestige().isMajor()).findFirst().orElseThrow();
        var before = field(build(world, ordinary)).stream().map(ProfessionalGolfer::id).toList();
        clearCommitments(world);
        String human = world.createPlayer("Alex", "Example", Nationality.ENG, 19, Archetype.ALL_ROUNDER);
        var after = field(build(world, ordinary)).stream().map(ProfessionalGolfer::id).toList();
        assertThat(before).hasSize(120); assertThat(after).hasSize(120).contains(human);
        assertThat(after).containsAll(before.subList(0, 119)).doesNotContain(before.getLast());
        clearCommitments(world);
        var major = world.currentSchedule().stream().filter(e -> e.prestige().isMajor()).findFirst().orElseThrow();
        var majorField = field(build(world, major));
        assertThat(majorField).hasSize(120).noneMatch(g -> g.id().equals(human));
        assertThat(world.snapshot().seasonResults()).isEmpty();
    }
}
