package com.progolf.sim.tournament;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.progolf.sim.course.CourseSetup;
import com.progolf.sim.course.EnvironmentClassification;
import com.progolf.sim.weather.PlayingConditions;
import org.assertj.core.data.Offset;
import org.junit.jupiter.api.Test;

/** New-event identity terrain and wind, with the exact retained pin and legacy formulas. */
class SetupDifficultyTest {

    @Test
    void everySupportedCategoryKeepsItsPinFormulaAndUsesPermanentGeometryAndNaturalWind() {
        for (Tier tier : Tier.values()) for (EventPrestige prestige : EventPrestige.values()) {
            CourseSetup selected = SetupDifficulty.forEvent(tier, prestige);
            CourseSetup legacy = SetupDifficulty.legacyForEvent(tier, prestige);
            assertThat(selected.pinAggression()).isEqualTo(legacy.pinAggression());
            assertThat(selected.widthScale()).isEqualTo(1.0);
            assertThat(selected.windScale()).isEqualTo(1.0);
        }
    }

    @Test
    void configuredDevelopmentAndProPinOutputsRemainExact() {
        assertPins(Tier.STANDARD, 1.697, 1.8905, 2.041, 2.213);
        assertPins(Tier.ELITE, 2.041, 2.2345, 2.385, 2.557);
    }

    private static void assertPins(Tier tier, double regular, double signature, double championship, double major) {
        assertThat(SetupDifficulty.forEvent(tier, EventPrestige.REGULAR).pinAggression())
                .isCloseTo(regular, Offset.offset(1.0e-12));
        assertThat(SetupDifficulty.forEvent(tier, EventPrestige.SIGNATURE).pinAggression())
                .isCloseTo(signature, Offset.offset(1.0e-12));
        assertThat(SetupDifficulty.forEvent(tier, EventPrestige.TOUR_CHAMPIONSHIP).pinAggression())
                .isCloseTo(championship, Offset.offset(1.0e-12));
        assertThat(SetupDifficulty.forEvent(tier, EventPrestige.MAJOR).pinAggression())
                .isCloseTo(major, Offset.offset(1.0e-12));
    }

    @Test
    void legacyMajorRetainsOriginalLateralAndWindFactors() {
        CourseSetup legacy = SetupDifficulty.legacyForEvent(Tier.ELITE, EventPrestige.MAJOR);
        assertThat(legacy.widthScale()).isCloseTo(0.471, Offset.offset(1.0e-12));
        assertThat(legacy.windScale()).isCloseTo(1.484, Offset.offset(1.0e-12));
        assertThat(legacy.pinAggression())
                .isEqualTo(SetupDifficulty.forEvent(Tier.ELITE, EventPrestige.MAJOR).pinAggression());
    }

    @Test
    void preparationModeCannotClaimUncompressedTerrainWithOtherFactors() {
        assertThatThrownBy(() -> new CoursePreparation(CoursePreparation.Mode.PERMANENT_UNCOMPRESSED,
                new CourseSetup(2.557, 1.484, 1.0))).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new CoursePreparation(CoursePreparation.Mode.PERMANENT_UNCOMPRESSED,
                new CourseSetup(2.557, 1.0, 0.471))).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void neutralEventWindStillRetainsWeatherAndVenueExposure() {
        var weather = PlayingConditions.of(14.0, 90.0, 0.2, 20.0, 0.5);
        var links = weather.environmentForHole(3, EnvironmentClassification.LINKS.exposure()
                * SetupDifficulty.forEvent(Tier.ELITE, EventPrestige.MAJOR).windScale());
        var parkland = weather.environmentForHole(3, EnvironmentClassification.PARKLAND.exposure()
                * SetupDifficulty.forEvent(Tier.ELITE, EventPrestige.MAJOR).windScale());
        assertThat(StrictMath.hypot(links.wind().x(), links.wind().y()))
                .isGreaterThan(StrictMath.hypot(parkland.wind().x(), parkland.wind().y()));
        assertThat(links.groundFirmness()).isEqualTo(weather.groundFirmness());
        assertThat(parkland.groundFirmness()).isEqualTo(weather.groundFirmness());
    }
}
