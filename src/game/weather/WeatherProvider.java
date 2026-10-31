package game.weather;

/** Supplies current weather for a farm tile and weather day. */
@FunctionalInterface
public interface WeatherProvider {
    /**
     * Fetches a weather observation.
     *
     * @param request the farm position and weather day
     * @return the observed weather
     * @throws WeatherUnavailableException if no valid observation is available
     */
    WeatherSnapshot fetch(WeatherRequest request);
}
