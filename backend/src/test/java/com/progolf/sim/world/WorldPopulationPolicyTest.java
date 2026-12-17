package com.progolf.sim.world;

import static org.assertj.core.api.Assertions.*;
import com.progolf.app.identity.IdentityResources;
import com.progolf.sim.core.*;
import com.progolf.sim.player.*;
import com.progolf.sim.population.PopulationGenerator;
import com.progolf.sim.tour.*;
import java.util.*;
import org.junit.jupiter.api.Test;

class WorldPopulationPolicyTest {
    @SuppressWarnings("unchecked")
    static <T> T copy(T record, Map<String, Object> changes) throws Exception {
        var components = record.getClass().getRecordComponents();
        var types = new Class<?>[components.length];
        var values = new Object[components.length];
        for (int i = 0; i < components.length; i++) {
            types[i] = components[i].getType();
            values[i] = changes.containsKey(components[i].getName()) ? changes.get(components[i].getName())
                    : components[i].getAccessor().invoke(record);
        }
        return (T) record.getClass().getDeclaredConstructor(types).newInstance(values);
    }

    @Test void standardGenerationAndAdditionalHumanUseTheSameTotalCardPolicy() {
        var config = WorldConfig.defaults();
        assertThat(config.populationSize()).isEqualTo(480);
        assertThat(config.proCardTarget()).isEqualTo(102);
        var world = World.create(42, config, 1, IdentityResources.bundled());
        assertThat(world.activePopulationSize()).isEqualTo(480);
        assertThat(world.snapshot().tours().membership().values()).filteredOn(t -> t == TourTier.PRO).hasSize(102);
        assertThat(world.snapshot().tours().membership().values()).filteredOn(t -> t == TourTier.DEVELOPMENT).hasSize(378);
        assertThat(world.snapshot().golfers()).allMatch(g -> g.player().identity().namingRevision() == 1);
        assertThat(world.snapshot().golfers()).noneMatch(g -> g.player().identity().nationality() == Nationality.GBR);
        var generated = PopulationGenerator.generate(new SeedCoordinate(42, 1, 0, 0, 0, 0, 0), 480, IdentityResources.bundled());
        assertThat(world.snapshot().golfers()).containsExactlyInAnyOrderElementsOf(generated.stream().map(ProfessionalGolfer::snapshot).toList());
        String human = world.createPlayer("Alex", "Example", Nationality.ENG, 19, Archetype.ALL_ROUNDER);
        assertThat(world.activePopulationSize()).isEqualTo(481);
        assertThat(world.tourOf(human)).contains(TourTier.DEVELOPMENT);
        assertThat(world.snapshot().tours().membership().values()).filteredOn(t -> t == TourTier.DEVELOPMENT).hasSize(379);
        var restored = World.restore(42, config, world.snapshot(), IdentityResources.bundled());
        assertThat(restored.snapshot()).isEqualTo(world.snapshot());
        var tours = TourSystem.restore(restored.snapshot().tours(), config.proCardTarget());
        tours.reviewSeasonEnd();
        assertThat(tours.standings(TourTier.PRO)).hasSize(102);
    }

    @Test void adoptedGolferAndExistingCustomConfigurationsRetainSemantics() {
        var world = World.create(7, WorldConfig.defaults(), 1);
        world.assignPlayer(world.activeGolferIds().getFirst());
        assertThat(world.activePopulationSize()).isEqualTo(480);
        for (int size : new int[]{12, 400, 480, 640}) {
            var config = new WorldConfig(size, 2, 1, 6, 1, 0, 0);
            assertThat(config.proCardTarget()).isNull();
            var custom = World.create(7, config, 1);
            assertThat(custom.activePopulationSize()).isEqualTo(size);
            assertThat(custom.snapshot().tours().membership().values()).filteredOn(t -> t == TourTier.PRO)
                    .hasSize(TourConstants.targetSize(TourTier.PRO, size));
            assertThat(World.restore(7, config, custom.snapshot()).snapshot()).isEqualTo(custom.snapshot());
        }
        assertThat(new WorldConfig(40, 6, 3, 20, 4).proCardTarget()).isNull();
        assertThatThrownBy(() -> new WorldConfig(12, 2, 1, 6, 1, 0, 0, 12)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new WorldConfig(12, 2, 1, 6, 1, 0, 0, 0)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test void fullPopulationSeasonalBoundaryRetainsTargetAndOneForOneReplacement() throws Exception {
        var config = WorldConfig.defaults();
        var world = World.create(42, config, 1, IdentityResources.bundled());
        String forced = world.snapshot().tours().membership().entrySet().stream()
                .filter(e -> e.getValue() == TourTier.PRO).map(Map.Entry::getKey).findFirst().orElseThrow();
        var before = world.snapshot();
        // Isolated fixture: no golf is claimed. Give this retiree a protected top standing before review,
        // then exercise the actual final-week/seasonal body with an empty finished calendar.
        var careers = new HashMap<>(before.careers());
        careers.put(forced, copy(careers.get(forced), Map.of("age", 64)));
        var points = new HashMap<>(before.tours().standings()); points.put(forced, 10000);
        var tours = copy(before.tours(), Map.of("standings", points));
        before = copy(before, Map.of("week", config.weeksPerSeason(), "schedule", List.of(), "tours", tours, "careers", careers));
        world = World.restore(42, config, before, IdentityResources.bundled());
        world.advanceWeek();
        var after = world.snapshot();
        assertThat(world.currentSeason()).isEqualTo(2);
        assertThat(world.activePopulationSize()).isEqualTo(480);
        assertThat(after.activeGolfers()).doesNotContain(forced);
        assertThat(world.careerOf(forced).isRetired()).isTrue();
        assertThat(after.golfers()).anyMatch(g -> g.id().equals(forced));
        var retired = new HashSet<>(before.activeGolfers()); retired.removeAll(after.activeGolfers());
        var added = new HashSet<>(after.activeGolfers()); added.removeAll(before.activeGolfers());
        assertThat(added).hasSameSizeAs(retired);
        assertThat(after.replenishCounter() - before.replenishCounter()).isEqualTo(retired.size());
        assertThat(added).allMatch(id -> worldTour(after, id) == TourTier.DEVELOPMENT);
        assertThat(after.golfers().stream().filter(g -> added.contains(g.id())))
                .allMatch(g -> g.player().identity().namingRevision() == 1 && g.player().identity().nationality() != Nationality.GBR);
        // Apply recorded review movements to the pre-retirement membership: exactly 102 before departures.
        var reviewed = new HashMap<>(before.tours().membership());
        after.tours().movementHistory().forEach(m -> reviewed.put(m.golferId(), m.toTier()));
        assertThat(reviewed.values()).filteredOn(t -> t == TourTier.PRO).hasSize(102);
        long retiredPro = retired.stream().filter(id -> reviewed.get(id) == TourTier.PRO).count();
        assertThat(retiredPro).isPositive();
        assertThat(after.tours().membership().values()).filteredOn(t -> t == TourTier.PRO).hasSize(102 - (int) retiredPro);
        assertThat(world.config().proCardTarget()).isEqualTo(102);
        var next = TourSystem.restore(after.tours(), config.proCardTarget()); next.reviewSeasonEnd();
        assertThat(next.standings(TourTier.PRO)).hasSize(102);
        // Unchanged replacement seed/index coordinates and persistent identities.
        for (int i = before.replenishCounter(); i < after.replenishCounter(); i++) {
            var replacement = PopulationGenerator.generateOne(new SeedCoordinate(42, 7, 0, 0, 0, 0, 0),
                    config.populationSize() + i, IdentityResources.bundled(), Set.of());
            assertThat(added).contains(replacement.id());
            assertThat(world.golferOf(replacement.id()).player().attributes()).isEqualTo(replacement.player().attributes());
            assertThat(world.golferOf(replacement.id()).player().potential()).isEqualTo(replacement.player().potential());
        }
        assertThat(World.restore(42, config, after, IdentityResources.bundled()).snapshot()).isEqualTo(after);
        System.out.printf("POPULATION boundary seed=42 retired=%d Pro-after=%d target=102 next-ledger-review=%d%n",
                retired.size(), 102 - retiredPro, next.standings(TourTier.PRO).size());
    }

    private static TourTier worldTour(WorldSnapshot snapshot, String id) { return snapshot.tours().membership().get(id); }

    @Test void boundedRealSportingSeasonAndReloadRetainFixedPolicy() {
        var config = new WorldConfig(12, 2, 1, 6, 1, 0, 0, 3);
        var original = World.create(9, config, 1, IdentityResources.bundled());
        var restored = World.restore(9, config, original.snapshot(), IdentityResources.bundled());
        original.advanceSeason(); restored.advanceSeason();
        assertThat(restored.snapshot()).isEqualTo(original.snapshot());
        assertThat(restored.currentSeason()).isEqualTo(2);
        assertThat(restored.archives().getFirst().results()).hasSize(2);
        assertThat(restored.archives().getFirst().results()).allMatch(r -> r.finishingOrder().size() <= 6);
        assertThat(restored.config().proCardTarget()).isEqualTo(3);
        var review = TourSystem.restore(restored.snapshot().tours(), config.proCardTarget()); review.reviewSeasonEnd();
        assertThat(review.standings(TourTier.PRO)).hasSize(3);
    }
}
