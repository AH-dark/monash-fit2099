package game.weather;

/**
 * A farm position and its one-based weather day.
 *
 * @param x the farm tile's column, increasing eastward
 * @param y the farm tile's row, increasing southward
 * @param day the weather update number, starting at one
 */
public record WeatherRequest(int x, int y, int day) {
    /** @return the latitude anchored at Monash Clayton */
    public double latitude() {
        return -37.91 - y * 0.05;
    }

    /** @return the longitude anchored at Monash Clayton */
    public double longitude() {
        return 145.13 + x * 0.05;
    }
}
