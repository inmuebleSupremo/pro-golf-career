package com.progolf.sim.shot;

import static org.assertj.core.api.Assertions.assertThat;

import com.progolf.sim.core.Attributes;
import com.progolf.sim.core.SeedCoordinate;
import com.progolf.sim.course.CourseGeometry;
import com.progolf.sim.course.Position2d;
import com.progolf.sim.course.TerrainRegion;
import com.progolf.sim.spatial.LateralRegion;
import com.progolf.sim.spatial.ShotZoneProfile;
import com.progolf.sim.spatial.Surface;
import com.progolf.sim.spatial.ZoneBand;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Paired source-built wind checks, including legacy longer-shot envelopes. */
class ShotWindExposureTest {
    private static final int SAMPLES = 300;
    private static final List<Position2d> FIELD = List.of(new Position2d(-500, -30),
            new Position2d(500, -30), new Position2d(500, 450), new Position2d(-500, 450));
    private static final ShotZoneProfile ZONES = new ShotZoneProfile(List.of(
            new ZoneBand(0, 500, List.of(new LateralRegion(1000, Surface.FAIRWAY)))));
    private static final WindVector CALM = new WindVector(0, 0);
    private static final WindVector HEAD = new WindVector(0, -5);
    private static final WindVector TAIL = new WindVector(0, 5);
    private static final WindVector CROSS = new WindVector(5, 0);
    private static final WindVector OPPOSITE_CROSS = new WindVector(-5, 0);

    @Test
    void allGreensideFamiliesReceiveContinuousSignedShortWindEffects() {
        for (ShotFamily family : List.of(ShotFamily.FULL, ShotFamily.CONTROLLED,
                ShotFamily.PITCH, ShotFamily.CHIP, ShotFamily.BUNKER)) {
            ClubId club = family == ShotFamily.BUNKER ? ClubId.SAND_WEDGE : ClubId.GAP_WEDGE;
            double previousHead = 0, previousCross = 0;
            for (double yards : List.of(5.0, 15.0, 30.0)) {
                Mean calm = sample(club, family, yards, CALM);
                Mean head = sample(club, family, yards, HEAD);
                Mean tail = sample(club, family, yards, TAIL);
                Mean cross = sample(club, family, yards, CROSS);
                Mean opposite = sample(club, family, yards, OPPOSITE_CROSS);
                double headLoss = calm.carry - head.carry;
                double crossDrift = cross.lateral - calm.lateral;
                assertThat(headLoss).isGreaterThan(previousHead);
                assertThat(crossDrift).isGreaterThan(previousCross);
                assertThat(tail.carry).isGreaterThan(calm.carry);
                assertThat(opposite.lateral).isLessThan(calm.lateral);
                assertThat(headLoss).isLessThan(1.15); // Prior fixed five-mph loss was 1.14 yd at every length.
                previousHead = headLoss;
                previousCross = crossDrift;
            }
        }
    }

    @Test
    void longerWedgeIronAndDriverRetainLegacyWindCalibration() {
        assertLegacyEnvelope(ClubId.GAP_WEDGE, 90, 1.1375, 2.5, 0.6563);
        assertLegacyEnvelope(ClubId.SEVEN_IRON, 160, 1.1375, 2.5, 0.7313);
        assertLegacyEnvelope(ClubId.DRIVER, 260, 1.1375, 2.5, 0.7723);
    }

    private static void assertLegacyEnvelope(ClubId club, double yards,
                                             double oldHeadLoss, double oldTailGain, double oldCrossDrift) {
        Mean calm = sample(club, ShotFamily.FULL, yards, CALM);
        Mean head = sample(club, ShotFamily.FULL, yards, HEAD);
        Mean tail = sample(club, ShotFamily.FULL, yards, TAIL);
        Mean cross = sample(club, ShotFamily.FULL, yards, CROSS);
        assertThat(calm.carry - head.carry).isCloseTo(oldHeadLoss, org.assertj.core.data.Offset.offset(0.01));
        assertThat(tail.carry - calm.carry).isCloseTo(oldTailGain, org.assertj.core.data.Offset.offset(0.01));
        assertThat(cross.lateral - calm.lateral).isCloseTo(oldCrossDrift,
                org.assertj.core.data.Offset.offset(0.01));
        assertThat(head.finalLong).isLessThan(tail.finalLong);
    }

    private static Mean sample(ClubId clubId, ShotFamily family, double yards, WindVector wind) {
        ClubSpec club = ClubSpec.of(clubId);
        Position2d ball = new Position2d(0, 0), aim = new Position2d(0, yards);
        Surface lie = family == ShotFamily.BUNKER ? Surface.BUNKER : Surface.FAIRWAY;
        List<TerrainRegion> terrain = family == ShotFamily.BUNKER
                ? List.of(new TerrainRegion(Surface.FAIRWAY, FIELD),
                        new TerrainRegion(Surface.BUNKER, List.of(new Position2d(-2, -2),
                                new Position2d(2, -2), new Position2d(2, 1), new Position2d(-2, 1))))
                : List.of(new TerrainRegion(Surface.FAIRWAY, FIELD));
        CourseGeometry geometry = new CourseGeometry(ball, aim, FIELD, terrain);
        double carry = 0, lateral = 0, finalLong = 0;
        for (int index = 0; index < SAMPLES; index++) {
            ShotDecision decision = new ShotDecision(club.family(), yards, 0, Strategy.BALANCED, club, family);
            ShotContext context = new ShotContext(Attributes.uniform(75), GolferState.fresh(),
                    new Environment(wind, 1, 0.65), yards, ZONES, decision,
                    new SeedCoordinate(0x57812L, 1, 1, 1, index + 1, 1, 1), lie, 0,
                    new BallState(ball, lie), geometry, aim, aim);
            ShotOutcome shot = ShotResolver.resolveShot(context);
            carry += shot.carry();
            lateral += shot.lateral();
            finalLong += shot.settlement().ball().position().y();
        }
        return new Mean(carry / SAMPLES, lateral / SAMPLES, finalLong / SAMPLES);
    }

    private record Mean(double carry, double lateral, double finalLong) {
    }
}
