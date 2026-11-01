package game.weather;

/**
 * Defines an environmental effect caused by a weather observation.
 *
 * <p>Each implementation applies its own weather-specific changes
 * to the farm without handling external API requests.
 */
@FunctionalInterface
public interface WeatherEffect {

    /**
     * Applies the weather effect to the farm.
     *
     * @param context the farm map, randomness, and weather station location
     * @param snapshot the weather observation received from the provider
     * @return a report describing the changes made to the farm
     */
    WeatherReport apply(WeatherWorldContext context, WeatherSnapshot snapshot);
}
