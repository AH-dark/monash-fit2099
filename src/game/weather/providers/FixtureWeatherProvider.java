package game.weather.providers;

import game.weather.WeatherProvider;
import game.weather.WeatherRequest;
import game.weather.WeatherSnapshot;

/** Supplies the repeating four-day offline observations without network access. */
public class FixtureWeatherProvider implements WeatherProvider {
    private static final WeatherSnapshot[] CYCLE = {
            new WeatherSnapshot(61, 18.0, 4.0),
            new WeatherSnapshot(95, 22.0, 10.0),
            new WeatherSnapshot(0, 34.0, 0.0),
            new WeatherSnapshot(2, 20.0, 0.0)
    };

    /** Creates an offline provider whose cycle is indexed by the requested weather day. */
    public FixtureWeatherProvider() {
    }

    @Override
    public WeatherSnapshot fetch(WeatherRequest request) {
        return CYCLE[Math.floorMod(request.day() - 1, CYCLE.length)];
    }
}
