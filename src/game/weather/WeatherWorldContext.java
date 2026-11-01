package game.weather;

import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;

import java.util.Objects;
import java.util.Random;

/**
 * Provides the game-world information required by weather effects.
 *
 * Weather effects use this context to access the farm map,
 * select random targets, and identify the Weather Station's
 * location without depending on the weather controller. It contains
 * nothing else, keeping effects independent of providers and reports.
 *
 * @param farm the farm map affected by weather
 * @param random the random number generator for weather effects
 * @param stationLocation the location of the Weather Station
 */
public record WeatherWorldContext(
        GameMap farm,
        Random random,
        Location stationLocation) {

    /**
     * Validates the context when it is created.
     *
     * @param farm the farm map
     * @param random the random number generator
     * @param stationLocation the Weather Station's location
     */
    public WeatherWorldContext {
        Objects.requireNonNull(farm, "farm");
        Objects.requireNonNull(random, "random");
        Objects.requireNonNull(stationLocation, "stationLocation");
    }
}
