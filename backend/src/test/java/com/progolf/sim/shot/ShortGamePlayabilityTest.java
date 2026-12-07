package com.progolf.sim.shot;

import static org.assertj.core.api.Assertions.assertThat;

import com.progolf.sim.core.Attribute;
import com.progolf.sim.core.Attributes;
import com.progolf.sim.core.Handedness;
import com.progolf.sim.core.SeedCoordinate;
import com.progolf.sim.course.CourseGeometry;
import com.progolf.sim.course.GreenSurface;
import com.progolf.sim.course.GreenSurfaceGenerator;
import com.progolf.sim.course.GreenSurfaceVersion;
import com.progolf.sim.course.Position2d;
import com.progolf.sim.course.TerrainRegion;
import com.progolf.sim.spatial.LateralRegion;
import com.progolf.sim.spatial.ShotZoneProfile;
import com.progolf.sim.spatial.Surface;
import com.progolf.sim.spatial.ZoneBand;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Paired fixed-seed comparisons through the authoritative shot resolver. */
class ShortGamePlayabilityTest {
    private static final ClubSpec WEDGE = ClubSpec.of(ClubId.GAP_WEDGE);
    private static final int SAMPLES = 256;
    private static final ShotZoneProfile ZONES = new ShotZoneProfile(List.of(
            new ZoneBand(0, 100, List.of(new LateralRegion(100, Surface.FAIRWAY)))));
    private static final List<ShotFamily> FAMILIES =
            List.of(ShotFamily.CONTROLLED, ShotFamily.PITCH, ShotFamily.CHIP);

    @Test
    void openGreensKeepShortPitchPrecisionAndLongerChipUtility() {
        for (double yards : List.of(5.0, 15.0, 30.0)) {
            Scene scene = open(yards, 0.65, Environment.calm());
            for (ShotFamily family : FAMILIES) {
                Measures commonLanding = sample(scene, family, 75, yards, null);
                Measures plannedFinish = finish(scene, family, 75, null);
                assertThat(commonLanding.contactLong()).isLessThan(3);
                assertThat(commonLanding.contactLateral()).isLessThan(3);
                assertThat(plannedFinish.proximity()).isLessThan(3.5);
                assertThat(plannedFinish.greenFraction()).isGreaterThan(0.90);
            }
        }
        Scene fifteen = open(15, 0.65, Environment.calm());
        Measures controlled = finish(fifteen, ShotFamily.CONTROLLED, 75, null);
        Measures pitch = finish(fifteen, ShotFamily.PITCH, 75, null);
        Measures chip = finish(fifteen, ShotFamily.CHIP, 75, null);
        assertThat(pitch.proximity()).isLessThan(controlled.proximity() - 0.10);
        assertThat(pitch.roll()).isLessThan(controlled.roll());
        assertThat(chip.roll()).isGreaterThan(pitch.roll() + 3);
        assertThat(chip.finalLateral()).isGreaterThan(pitch.finalLateral());
        assertThat(chip.finalLateralSpread()).isGreaterThan(chip.contactLateralSpread());
        assertThat(pitch.finalLateralSpread()).isLessThan(controlled.finalLateralSpread());
        assertThat(chip.rollSpread()).isLessThan(2);
        assertThat(pitch.finalLongSpread()).isLessThan(controlled.finalLongSpread());
        Scene thirty = open(30, 0.65, Environment.calm());
        assertThat(finish(thirty, ShotFamily.CHIP, 75, null).proximity())
                .isLessThan(finish(thirty, ShotFamily.PITCH, 75, null).proximity());
    }

    @Test
    void carryRequiredLimitedGreenFavorsPitch() {
        Scene scene = new Scene(15, 12, 17, new Environment(new WindVector(0, 0), 1, 0.65), true);
        Measures controlled = finish(scene, ShotFamily.CONTROLLED, 75, null);
        Measures pitch = finish(scene, ShotFamily.PITCH, 75, null);
        Measures chip = finish(scene, ShotFamily.CHIP, 75, null);
        assertThat(pitch.proximity()).isLessThan(controlled.proximity() - 0.10);
        assertThat(pitch.greenFraction()).isGreaterThan(0.95);
        assertThat(chip.greenFraction()).isLessThan(pitch.greenFraction() - 0.20);
        assertThat(chip.proximity()).isGreaterThan(pitch.proximity() + 1);
    }

    @Test
    void firmnessChangesChipReleaseWithoutErasingRunningIdentity() {
        double previousChipRoll = 0;
        for (double firmness : List.of(0.20, 0.65, 0.95)) {
            Scene scene = open(15, firmness, Environment.calm());
            double chipRoll = finish(scene, ShotFamily.CHIP, 75, null).roll();
            assertThat(chipRoll).isGreaterThan(previousChipRoll);
            assertThat(chipRoll).isGreaterThan(finish(scene, ShotFamily.PITCH, 75, null).roll() + 2);
            previousChipRoll = chipRoll;
        }
    }

    @Test
    void wedgeDevelopmentImprovesContactAndFinalProximityForEachFamily() {
        Scene scene = open(15, 0.65, Environment.calm());
        for (ShotFamily family : FAMILIES) {
            Measures low = finish(scene, family, 55, null);
            Measures middle = finish(scene, family, 75, null);
            Measures high = finish(scene, family, 95, null);
            assertThat(high.contactLong()).isLessThan(low.contactLong());
            assertThat(high.contactLateral()).isLessThan(low.contactLateral());
            assertThat(high.proximity()).isLessThan(middle.proximity());
            assertThat(middle.proximity()).isLessThan(low.proximity());
        }
    }

    @Test
    void physicalGreenAndModestWindPreserveBoundedDeterministicSettlement() {
        Scene calm = open(15, 0.65, Environment.calm());
        Scene wind = open(15, 0.65, new Environment(new WindVector(2.64, -4.81), 1, 0.65));
        GreenSurface slope = GreenSurfaceGenerator.generate(calm.geometry(), 37L,
                new Position2d(0, 1), GreenSurfaceVersion.V1);
        for (ShotFamily family : FAMILIES) {
            Measures flat = finish(calm, family, 75, null);
            Measures sloped = finish(calm, family, 75, slope);
            Measures breezy = finish(wind, family, 75, null);
            assertThat(sloped.greenFraction()).isGreaterThan(0.90);
            assertThat(sloped.proximity()).isLessThan(3);
            assertThat(breezy.proximity()).isLessThan(flat.proximity() + 1);
            ShotContext context = context(calm, family, 75, plan(calm, family), slope, 0);
            assertThat(ShotResolver.resolveShot(context).settlement())
                    .isEqualTo(ShotResolver.resolveShotWithTrace(context).settlement());
        }
    }

    /** One nominal-release aim per scene and family, fixed before any sampled shot. */
    private static double plan(Scene scene, ShotFamily family) {
        if (scene.barrier && family == ShotFamily.CHIP) return 11.5;
        double low = 0.1, high = scene.hole;
        for (int step = 0; step < 40; step++) {
            double middle = (low + high) / 2;
            double release = ShotResolver.nominalGroundRelease(WEDGE, family, Surface.FIRST_CUT,
                    Surface.GREEN, scene.environment, middle);
            if (middle + release > scene.hole) high = middle;
            else low = middle;
        }
        return (low + high) / 2;
    }

    private static Measures finish(Scene scene, ShotFamily family, int wedges, GreenSurface surface) {
        return sample(scene, family, wedges, plan(scene, family), surface);
    }

    private static Measures sample(Scene scene, ShotFamily family, int wedges, double aim, GreenSurface surface) {
        Measures sum = new Measures();
        for (int index = 0; index < SAMPLES; index++) {
            ShotOutcome shot = ShotResolver.resolveShot(context(scene, family, wedges, aim, surface, index));
            Position2d contact = shot.settlement().contact().position();
            Position2d end = shot.settlement().ball().position();
            sum.proximity += end.distanceTo(scene.cup());
            sum.contactLong += Math.abs(contact.y() - aim);
            sum.contactLateral += Math.abs(contact.x());
            sum.finalLateral += Math.abs(end.x());
            sum.contactLateralSigned += contact.x();
            sum.contactLateralSquared += contact.x() * contact.x();
            sum.finalLateralSigned += end.x();
            sum.finalLateralSquared += end.x() * end.x();
            sum.finalLongSigned += end.y();
            sum.finalLongSquared += end.y() * end.y();
            double rollout = contact.distanceTo(end);
            sum.roll += rollout;
            sum.rollSquared += rollout * rollout;
            if (shot.finalSurface() == Surface.GREEN) sum.green++;
        }
        return sum;
    }

    private static ShotContext context(Scene scene, ShotFamily family, int wedges, double aim,
                                       GreenSurface surface, int index) {
        Attributes attributes = Attributes.uniform(75).with(Attribute.WEDGES, wedges);
        ShotDecision decision = new ShotDecision(WEDGE.family(), aim, 0, Strategy.BALANCED, WEDGE, family);
        return new ShotContext(attributes, GolferState.fresh(), scene.environment, scene.hole, ZONES,
                decision, new SeedCoordinate(0x0B507L, 1, 1, 1, index + 1, 1, 1), Surface.FIRST_CUT, 0,
                new BallState(new Position2d(0, 0), Surface.FIRST_CUT), scene.geometry(), scene.cup(),
                new Position2d(0, aim), Handedness.RIGHT, surface);
    }

    private static Scene open(double hole, double firmness, Environment base) {
        double start = hole == 5 ? 1.5 : hole == 15 ? 4 : 8;
        return new Scene(hole, start, hole == 30 ? 50 : hole == 15 ? 30 : 17,
                new Environment(base.wind(), 1, firmness), false);
    }

    private record Scene(double hole, double start, double end, Environment environment, boolean barrier) {
        Position2d cup() { return new Position2d(0, hole); }
        CourseGeometry geometry() {
            List<Position2d> outer = box(-30, -10, 30, 70);
            return new CourseGeometry(new Position2d(0, 0), cup(), outer, List.of(
                    new TerrainRegion(Surface.FIRST_CUT, outer),
                    new TerrainRegion(Surface.FRINGE, box(-22, start - 2, 22, end + 2)),
                    new TerrainRegion(Surface.GREEN, box(-20, start, 20, end)),
                    new TerrainRegion(barrier ? Surface.BUNKER : Surface.FIRST_CUT, box(-16, 2, 16, 11))));
        }
    }

    private static List<Position2d> box(double left, double bottom, double right, double top) {
        return List.of(new Position2d(left, bottom), new Position2d(right, bottom),
                new Position2d(right, top), new Position2d(left, top));
    }

    private static final class Measures {
        double proximity, contactLong, contactLateral, finalLateral, roll;
        double contactLateralSigned, contactLateralSquared, finalLateralSigned, finalLateralSquared;
        double finalLongSigned, finalLongSquared, rollSquared;
        int green;
        double proximity() { return proximity / SAMPLES; }
        double contactLong() { return contactLong / SAMPLES; }
        double contactLateral() { return contactLateral / SAMPLES; }
        double finalLateral() { return finalLateral / SAMPLES; }
        double roll() { return roll / SAMPLES; }
        double rollSpread() { return spread(roll, rollSquared); }
        double contactLateralSpread() { return spread(contactLateralSigned, contactLateralSquared); }
        double finalLateralSpread() { return spread(finalLateralSigned, finalLateralSquared); }
        double finalLongSpread() { return spread(finalLongSigned, finalLongSquared); }
        double greenFraction() { return (double) green / SAMPLES; }
        private double spread(double sum, double sumSquares) {
            return Math.sqrt(Math.max(0, sumSquares / SAMPLES - Math.pow(sum / SAMPLES, 2)));
        }
    }
}
