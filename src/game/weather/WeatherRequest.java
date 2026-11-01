package game.weather;

/**
 * A farm position and its one-based weather day.
 *
 * <p>Immutably carries the complete dynamic API request payload from the
 * weather station to the provider. The world supplies tiles and update numbers;
 * the record converts the selected tile to geographical coordinates.
 *
 * @param x the farm tile's column, increasing eastward
 * @param y the farm tile's row, increasing southward
 * @param day the weather update number, starting at one
 */
public record WeatherRequest(int x, int y, int day) {
    /**
     * Converts the farm row to a latitude, increasing southward by 0.05 degrees.
     *
     * @return the latitude anchored at Monash Clayton
     */
    public double latitude() {
        return -37.91 - y * 0.05;
    }

    /**
     * Converts the farm column to a longitude, increasing eastward by 0.05 degrees.
     *
     * @return the longitude anchored at Monash Clayton
     */
    public double longitude() {
        return 145.13 + x * 0.05;
    }
}
