package game.weather;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests for {@link WeatherSnapshot#condition()}, covering the storm/rain/dry/neutral
 * priority table, its range boundaries, and the precipitation-only rain trigger.
 */
class WeatherSnapshotTest {

    @ParameterizedTest
    @CsvSource({
            // weatherCode, temperature, precipitation, expectedCondition
            "95, 20.0, 0.0, STORM",
            "96, 20.0, 0.0, STORM",
            "99, 20.0, 0.0, STORM",
            "94, 20.0, 0.0, NEUTRAL",
            "97, 20.0, 0.0, NEUTRAL",
            "98, 20.0, 0.0, NEUTRAL",
            "51, 20.0, 0.0, RAIN",
            "67, 20.0, 0.0, RAIN",
            "50, 20.0, 0.0, NEUTRAL",
            "68, 20.0, 0.0, NEUTRAL",
            "80, 20.0, 0.0, RAIN",
            "82, 20.0, 0.0, RAIN",
            "79, 20.0, 0.0, NEUTRAL",
            "83, 20.0, 0.0, NEUTRAL",
            "0, 29.99, 0.0, NEUTRAL",
            "0, 30.0, 0.0, DRY",
            "0, 35.0, 0.0, DRY",
            "0, 20.0, 0.0, NEUTRAL",
            "0, 20.0, 0.1, RAIN",
            "51, 35.0, 0.0, RAIN",
            "0, 35.0, 0.1, RAIN",
    })
    void classifiesAccordingToTheStormRainDryNeutralTable(
            int weatherCode, double temperature, double precipitation, WeatherCondition expected) {
        WeatherSnapshot snapshot = new WeatherSnapshot(weatherCode, temperature, precipitation);

        assertEquals(expected, snapshot.condition());
    }

    @ParameterizedTest
    @CsvSource({
            "95, 35.0, 10.0",
            "96, 35.0, 10.0",
            "99, 35.0, 10.0",
    })
    void stormOutranksBothRainAndHeatEvenWhenAllThresholdsAreMet(
            int weatherCode, double temperature, double precipitation) {
        WeatherSnapshot snapshot = new WeatherSnapshot(weatherCode, temperature, precipitation);

        assertEquals(WeatherCondition.STORM, snapshot.condition());
    }

    @Test
    void rainOutranksHeatWhenBothThresholdsAreMet() {
        WeatherSnapshot snapshot = new WeatherSnapshot(61, 35.0, 5.0);

        assertEquals(WeatherCondition.RAIN, snapshot.condition());
    }

    @Test
    void positivePrecipitationDrivesRainEvenWithAFogOrSnowCodeThatIsOtherwiseNeutral() {
        WeatherSnapshot fog = new WeatherSnapshot(45, 10.0, 0.5);
        WeatherSnapshot snow = new WeatherSnapshot(73, 10.0, 0.5);

        assertEquals(WeatherCondition.RAIN, fog.condition());
        assertEquals(WeatherCondition.RAIN, snow.condition());
    }

    @Test
    void fogAndSnowCodesWithoutPrecipitationOrHeatAreNeutral() {
        WeatherSnapshot fog = new WeatherSnapshot(45, 10.0, 0.0);
        WeatherSnapshot snow = new WeatherSnapshot(73, 10.0, 0.0);

        assertEquals(WeatherCondition.NEUTRAL, fog.condition());
        assertEquals(WeatherCondition.NEUTRAL, snow.condition());
    }
}
