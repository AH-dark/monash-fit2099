package game.weather;

import java.util.ArrayList;
import java.util.List;

/**
 * Controller retrieves weather data from WeatherProvider
 * finds the corresponding WeatherEffect in the registry
 * applies the effect and returns the generated report
 *
 * @author Teresa Hung
 * @version 1.0
 * @since 2026-11-01
 */
public class WeatherController {
    /**
     * Weather data provider
     */
    private final WeatherProvider provider;
    /**
     * Stores weather effects by weather condition
     */
    private final WeatherEffectRegistry registry;

    /**
     * Constructor.WeatherController
     *
     * @param provider the weather provider used to obtain weather data
     * @param registry the registry used to retrieve weather effects
     */
    public WeatherController(WeatherProvider provider, WeatherEffectRegistry registry) {
        this.provider = provider;
        this.registry = registry;
    }

    /**
     * Refreshes the weather and applies any matching weather effect
     *
     * @param request the weather request
     * @param context the world context used by weather effects
     * @return the weather report lines to display
     */
    public List<String> refresh(WeatherRequest request, WeatherWorldContext context) {
        WeatherSnapshot snapshot = provider.fetch(request);
        List<String> output = new ArrayList<>();
        output.add("Day " + request.day() + " weather at ("
                + String.format("%.2f", request.latitude()) + ", "
                + String.format("%.2f", request.longitude()) + "): "
                + snapshot.condition() + ", "
                + String.format("%.1f", snapshot.temperature()) + "C, "
                + String.format("%.1f", snapshot.precipitation()) + "mm");
        WeatherEffect effect = registry.get(snapshot.condition());
        if (effect != null) {
            WeatherReport report = effect.apply(context, snapshot);
            output.addAll(report.lines());
        }
        return output;
    }
}
