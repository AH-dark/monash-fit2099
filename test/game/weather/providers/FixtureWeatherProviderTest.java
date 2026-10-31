package game.weather.providers;

import game.weather.WeatherRequest;
import game.weather.WeatherSnapshot;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests for {@link FixtureWeatherProvider}, covering the repeating four-day
 * cycle and its dependence on the request's day rather than call order.
 */
class FixtureWeatherProviderTest {
    private final FixtureWeatherProvider provider = new FixtureWeatherProvider();

    @ParameterizedTest
    @CsvSource({
            "1, 61, 18.0, 4.0",
            "2, 95, 22.0, 10.0",
            "3, 0, 34.0, 0.0",
            "4, 2, 20.0, 0.0",
            "5, 61, 18.0, 4.0",
            "6, 95, 22.0, 10.0",
            "7, 0, 34.0, 0.0",
            "8, 2, 20.0, 0.0",
    })
    void fetchReturnsTheFourObservationCycleIndexedByRequestDay(
            int day, int expectedCode, double expectedTemperature, double expectedPrecipitation) {
        WeatherSnapshot snapshot = provider.fetch(new WeatherRequest(0, 0, day));

        assertEquals(expectedCode, snapshot.weatherCode());
        assertEquals(expectedTemperature, snapshot.temperature());
        assertEquals(expectedPrecipitation, snapshot.precipitation());
    }

    @Test
    void requestingDaysOutOfOrderSelectsByDayNotByCallHistory() {
        WeatherSnapshot day8 = provider.fetch(new WeatherRequest(0, 0, 8));
        WeatherSnapshot day1 = provider.fetch(new WeatherRequest(0, 0, 1));
        WeatherSnapshot day3 = provider.fetch(new WeatherRequest(0, 0, 3));
        WeatherSnapshot day5 = provider.fetch(new WeatherRequest(0, 0, 5));

        assertEquals(new WeatherSnapshot(2, 20.0, 0.0), day8);
        assertEquals(new WeatherSnapshot(61, 18.0, 4.0), day1);
        assertEquals(new WeatherSnapshot(0, 34.0, 0.0), day3);
        assertEquals(new WeatherSnapshot(61, 18.0, 4.0), day5);
    }
}
