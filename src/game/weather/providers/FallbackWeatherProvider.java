package game.weather.providers;

import game.weather.WeatherProvider;
import game.weather.WeatherRequest;
import game.weather.WeatherSnapshot;

import java.util.Objects;

/** Keeps weather updates calm when the wrapped provider cannot supply weather. */
public class FallbackWeatherProvider implements WeatherProvider {
    private static final WeatherSnapshot CALM = new WeatherSnapshot(2, 20.0, 0.0);
    private final WeatherProvider provider;

    /**
     * Wraps a provider without choosing its implementation.
     *
     * @param provider the provider to use when weather is available
     */
    public FallbackWeatherProvider(WeatherProvider provider) {
        this.provider = Objects.requireNonNull(provider);
    }

    @Override
    public WeatherSnapshot fetch(WeatherRequest request) {
        try {
            return provider.fetch(request);
        } catch (RuntimeException failure) {
            System.out.println("Weather unavailable-calm skies today.");
            return CALM;
        }
    }
}
