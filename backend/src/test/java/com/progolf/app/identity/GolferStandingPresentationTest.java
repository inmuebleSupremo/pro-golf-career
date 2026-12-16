package com.progolf.app.identity;

import static org.assertj.core.api.Assertions.*;
import com.progolf.sim.ranking.*;
import com.progolf.sim.tour.*;
import com.progolf.sim.world.*;
import java.util.*;
import org.junit.jupiter.api.Test;

class GolferStandingPresentationTest {
    private World initial() { return World.create(42, IdentityMigrationTest.SMALL, 1); }
    private List<String> pro(World world) {
        return world.activeGolferIds().stream().filter(id -> world.tourOf(id).orElseThrow() == TourTier.PRO).toList();
    }
    private World withPoints(World world, String worldLeader, Map<String, Integer> points) {
        var s = world.snapshot();
        var tours = new TourSystem.Snapshot(s.tours().membership(), points, s.tours().movementHistory(), 2);
        s = IdentityMigrationTest.copy(s, Map.of("season", 2, "week", 1, "tours", tours));
        var restored = World.restore(42, IdentityMigrationTest.SMALL, s);
        // Prior-season awards remain in the rolling world ranking when the season ledger resets.
        var awards = List.of(new RankingAward(worldLeader, restored.currentRanking().asOf().minusDays(60), 25, 1));
        s = IdentityMigrationTest.copy(s, Map.of("ranking", new WorldRanking.Snapshot(awards, Set.of())));
        return World.restore(42, IdentityMigrationTest.SMALL, s);
    }

    @Test void seasonTwoResetDoesNotTurnTheWorldLeaderIntoAnArbitrarySeasonPlace() {
        var initial = initial(); var id = pro(initial).getFirst();
        var world = withPoints(initial, id, Map.of()); var before = world.snapshot();
        assertThat(world.tourStandingOf(id)).isPositive(); // The sporting ledger still has its total ordering.
        var profile = GolferProfiles.read(world, id);
        assertThat(profile.worldRanking()).isEqualTo(1);
        assertThat(profile.tour()).isEqualTo("PRO");
        assertThat(profile.tourSeasonPoints()).isZero();
        assertThat(profile.tourStanding()).isNull();
        assertThat(profile.tourStandingTied()).isFalse();
        assertThat(world.snapshot()).isEqualTo(before);
    }

    @Test void golferWithoutPointsHasNoProfileSeasonPositionEvenAfterOthersScore() {
        var initial = initial(); var members = pro(initial);
        var world = withPoints(initial, members.getFirst(), Map.of(members.getLast(), 100));
        var profile = GolferProfiles.read(world, members.getFirst());
        assertThat(profile.worldRanking()).isEqualTo(1);
        assertThat(profile.tourSeasonPoints()).isZero();
        assertThat(profile.tourStanding()).isNull();
        // A completed low finish can award zero too; an explicit zero remains undisplayed.
        world = withPoints(initial, members.getFirst(), Map.of(members.getFirst(), 0, members.getLast(), 100));
        assertThat(GolferProfiles.read(world, members.getFirst()).tourStanding()).isNull();
    }

    @Test void positivePointsHaveATourSpecificSeasonPlaceIndependentOfWorldRanking() {
        var initial = initial(); var members = pro(initial); var id = members.getFirst();
        var world = withPoints(initial, id, Map.of(id, 150, members.getLast(), 200));
        var before = world.snapshot(); var profile = GolferProfiles.read(world, id);
        assertThat(profile.worldRanking()).isEqualTo(1);
        assertThat(profile.tourStanding()).isEqualTo(2);
        assertThat(profile.tourSeasonPoints()).isEqualTo(150);
        assertThat(profile.tourStandingTied()).isFalse();
        assertThat(world.snapshot()).isEqualTo(before);
    }

    @Test void equalPositivePointsShareProfilePlaceWithoutChangingSportingIdTieBreak() {
        var initial = initial(); var members = pro(initial);
        var world = withPoints(initial, members.getFirst(), Map.of(members.getFirst(), 100, members.getLast(), 100));
        var before = world.snapshot();
        assertThat(List.of(world.tourStandingOf(members.getFirst()), world.tourStandingOf(members.getLast())))
                .containsExactlyInAnyOrder(1, 2);
        for (String id : members) {
            var profile = GolferProfiles.read(world, id);
            assertThat(profile.tourStanding()).isEqualTo(1);
            assertThat(profile.tourStandingTied()).isTrue();
        }
        assertThat(world.snapshot()).isEqualTo(before);
    }

    @Test void developmentUnrankedRetiredAndNonmemberStatesRemainHonest() {
        var initial = initial(); var id = initial.activeGolferIds().stream()
                .filter(g -> initial.tourOf(g).orElseThrow() == TourTier.DEVELOPMENT).findFirst().orElseThrow();
        var world = withPoints(initial, pro(initial).getFirst(), Map.of(id, 80));
        var profile = GolferProfiles.read(world, id);
        assertThat(profile.worldRanking()).isNull();
        assertThat(profile.tour()).isEqualTo("DEVELOPMENT");
        assertThat(profile.tourStanding()).isEqualTo(1);
        var snapshot = world.snapshot();
        world.careerOf(id).retireEarly(world.currentDate());
        profile = GolferProfiles.read(world, id);
        assertThat(profile.retired()).isTrue();
        assertThat(profile.tour()).isNull();
        assertThat(profile.worldRanking()).isNull();
        assertThat(profile.tourStanding()).isNull();
        assertThat(profile.tourSeasonPoints()).isNull();
        String rankedRetiree = pro(initial).getFirst();
        world.careerOf(rankedRetiree).retireEarly(world.currentDate());
        assertThat(world.currentRanking().positionOf(rankedRetiree)).contains(1);
        assertThat(GolferProfiles.read(world, rankedRetiree).worldRanking()).isNull();
        var membership = new LinkedHashMap<>(snapshot.tours().membership()); membership.remove(id);
        var noTour = new TourSystem.Snapshot(membership, snapshot.tours().standings(), snapshot.tours().movementHistory(), 2);
        world = World.restore(42, IdentityMigrationTest.SMALL, IdentityMigrationTest.copy(snapshot, Map.of("tours", noTour)));
        profile = GolferProfiles.read(world, id);
        assertThat(profile.tour()).isNull();
        assertThat(profile.tourStanding()).isNull();
        assertThat(profile.tourSeasonPoints()).isNull();
    }
}
