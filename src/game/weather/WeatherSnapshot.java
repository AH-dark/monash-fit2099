package game.weather;

/**
 * The three current-weather fields consumed from Open-Meteo.
 *
 * <p>Immutably carries the external observation from the transport provider
 * to classification and weather effects, and owns the single classification
 * table so live and offline weather never disagree.
 *
 * @param weatherCode the WMO weather code
 * @param temperature the temperature in degrees Celsius
 * @param precipitation the precipitation in millimetres
 */
public record WeatherSnapshot(int weatherCode, double temperature, double precipitation) {
    /**
     * Classifies the observation in storm, rain, dry, then neutral priority order.
     *
     * @return the first matching weather condition
     */
    public WeatherCondition condition() {
        if (weatherCode == 95 || weatherCode == 96 || weatherCode == 99) {
            return WeatherCondition.STORM;
        }
        if ((weatherCode >= 51 && weatherCode <= 67)
                || (weatherCode >= 80 && weatherCode <= 82) || precipitation > 0) {
            return WeatherCondition.RAIN;
        }
        if (temperature >= 30) {
            return WeatherCondition.DRY;
        }
        return WeatherCondition.NEUTRAL;
    }
}
