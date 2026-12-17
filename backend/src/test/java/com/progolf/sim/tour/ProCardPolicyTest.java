package com.progolf.sim.tour;

import static org.assertj.core.api.Assertions.*;
import java.util.*;
import org.junit.jupiter.api.Test;

class ProCardPolicyTest {
    private TourSystem populated(Integer target, int pro, int development) {
        var tours = new TourSystem(target);
        for (int i = 0; i < pro + development; i++)
            tours.register(String.format("g-%04d", i), i < pro ? TourTier.PRO : TourTier.DEVELOPMENT);
        return tours;
    }

    @Test void fixedTotalCardsIncludeHumanAndDoNotDriftAcrossReviews() {
        for (boolean humanPro : new boolean[]{false, true}) {
            var tours = populated(102, 102, 378);
            tours.register("human", humanPro ? TourTier.PRO : TourTier.DEVELOPMENT);
            for (int year = 0; year < 5; year++) {
                var before = tours.snapshot();
                var review = tours.reviewSeasonEnd();
                assertThat(tours.targetSize(TourTier.PRO, 481)).isEqualTo(102);
                assertThat(tours.standings(TourTier.PRO)).hasSize(102);
                assertThat(review.relegations()).hasSize(10);
                assertThat(review.promotions()).hasSize(year == 0 && humanPro ? 9 : 10);
                var relegated = review.relegations().stream().map(TourMovement::golferId).toList();
                assertThat(review.promotions()).noneMatch(m -> relegated.contains(m.golferId()));
                assertThat(tours.snapshot().membership()).hasSameSizeAs(before.membership());
                assertThat(tours.standings(TourTier.DEVELOPMENT)).hasSize(379);
                for (var promotion : review.promotions()) assertThat(tours.isExempt(promotion.golferId())).isTrue();
                tours = TourSystem.restore(tours.snapshot(), 102);
            }
        }
    }

    @Test void legacyRoundingStillIncludesHumanAndCustomSizes() {
        var legacy = populated(null, 102, 538);
        legacy.register("human", TourTier.DEVELOPMENT);
        legacy.reviewSeasonEnd();
        assertThat(legacy.standings(TourTier.PRO)).hasSize(103);
        assertThat(TourConstants.PRO_FRACTION).isEqualTo(.16);
        for (int size : new int[]{40, 400, 480, 640}) {
            var tours = populated(null, TourConstants.targetSize(TourTier.PRO, size),
                    size - TourConstants.targetSize(TourTier.PRO, size));
            var restored = TourSystem.restore(tours.snapshot());
            restored.reviewSeasonEnd();
            assertThat(restored.standings(TourTier.PRO)).hasSize(TourConstants.targetSize(TourTier.PRO, size));
        }
    }

    @Test void fixedPolicyKeepsSportingStandingsPrioritiesAndMoveLimits() {
        var tours = new TourSystem(10);
        var golfers = TourFixtures.golfers(40);
        var pro = golfers.subList(0, 10); var dev = golfers.subList(10, 40);
        pro.forEach(g -> tours.register(g.id(), TourTier.PRO));
        dev.forEach(g -> tours.register(g.id(), TourTier.DEVELOPMENT));
        tours.recordResult(TourFixtures.resultInOrder("Pro", pro), TourTier.PRO);
        tours.recordResult(TourFixtures.resultInOrder("Dev", dev), TourTier.DEVELOPMENT);
        var review = tours.reviewSeasonEnd();
        assertThat(review.relegations().stream().map(TourMovement::golferId))
                .containsExactly(pro.get(9).id(), pro.get(8).id(), pro.get(7).id());
        assertThat(review.promotions().stream().map(TourMovement::golferId))
                .containsExactly(dev.get(0).id(), dev.get(1).id(), dev.get(2).id());
        assertThat(tours.standings(TourTier.PRO)).hasSize(10);
        assertThat(tours.seasonPointsOf(dev.get(0).id())).isZero();
    }

    @Test void shortageAndRetirementNeverBypassMovementLimitsOrChangeTarget() {
        var tours = populated(102, 102, 378);
        tours.reviewSeasonEnd();
        var removed = tours.standings(TourTier.PRO).getFirst();
        var history = tours.movementHistory();
        tours.deregister(removed); // retirement after review
        tours.register("replacement", TourTier.DEVELOPMENT);
        assertThat(tours.standings(TourTier.PRO)).hasSize(101);
        assertThat(tours.movementHistory()).isEqualTo(history);
        assertThat(tours.targetSize(TourTier.PRO, 480)).isEqualTo(102);
        var review = tours.reviewSeasonEnd();
        assertThat(review.promotions()).hasSize(11);
        assertThat(tours.standings(TourTier.PRO)).hasSize(102);
        var scarce = populated(102, 102, 2);
        assertThat(scarce.reviewSeasonEnd().promotions()).isEmpty(); // floor(2*.34) = 0
        assertThat(scarce.standings(TourTier.PRO)).hasSize(92);
        assertThat(scarce.targetSize(TourTier.PRO, 104)).isEqualTo(102);
    }
}
