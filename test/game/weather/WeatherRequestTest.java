package game.weather;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests for {@link WeatherRequest}, covering the Monash Clayton anchored
 * latitude/longitude formula and the independence of its two axes.
 */
class WeatherRequestTest {
    private static final double TOLERANCE = 1e-9;

    @Test
    void anchorTileYieldsTheMonashClaytonCoordinates() {
        WeatherRequest request = new WeatherRequest(0, 0, 1);

        assertEquals(-37.91, request.latitude(), TOLERANCE);
        assertEquals(145.13, request.longitude(), TOLERANCE);
    }

    @ParameterizedTest
    @CsvSource({
            "8, -38.31",
            "4, -38.11",
            "-4, -37.71",
    })
    void latitudeMovesWithYOnlyAndIgnoresX(int y, double expectedLatitude) {
        WeatherRequest request = new WeatherRequest(99, y, 1);

        assertEquals(expectedLatitude, request.latitude(), TOLERANCE);
    }

    @ParameterizedTest
    @CsvSource({
            "8, 145.53",
            "4, 145.33",
            "-4, 144.93",
    })
    void longitudeMovesWithXOnlyAndIgnoresY(int x, double expectedLongitude) {
        WeatherRequest request = new WeatherRequest(x, 99, 1);

        assertEquals(expectedLongitude, request.longitude(), TOLERANCE);
    }
}
