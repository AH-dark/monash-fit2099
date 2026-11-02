package game.weather.effects;

import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.capabilities.Waterable;
import game.grounds.crops.Crop;
import game.weather.WeatherEffect;
import game.weather.WeatherReport;
import game.weather.WeatherSnapshot;
import game.weather.WeatherWorldContext;

import java.util.List;
import java.util.Objects;

/**
 * Applies rain to eligible crops across the farm.
 *
 * <p>Rain uses the normal watered result of each crop but does
 * not perform a Farmer watering action. It therefore consumes
 * no stamina and does not trigger actor-specific watering effects.
 */
public class RainWeatherEffect implements WeatherEffect {

    /** Creates an effect that waters crops without actor-specific side effects. */
    public RainWeatherEffect() {
    }

    /**
     * Waters every farm ground that is both a Crop and Waterable.
     *
     * <p>Non-crop grounds, including waterable Dirt, are unchanged.
     *
     * @param context the farm affected by the weather
     * @param snapshot the weather observation
     * @return a report stating how many crops were watered
     */
    @Override
    public WeatherReport apply(WeatherWorldContext context, WeatherSnapshot snapshot) {
        Objects.requireNonNull(context, "context");
        Objects.requireNonNull(snapshot, "snapshot");

        GameMap farm = context.farm();
        int wateredCount = 0;

        for (int x : farm.getXRange()) {
            for (int y : farm.getYRange()) {
                Location location = farm.at(x, y);
                Waterable waterable = location.getGroundAs(Waterable.class);

                // Only crops are watered: Dirt is also Waterable, but rain must not make puddles.
                if (location.getGroundAs(Crop.class) != null && waterable != null) {
                    location.setGround(waterable.wateredResult());
                    wateredCount++;
                }
            }
        }

        return new WeatherReport(
                List.of("Rain watered " + wateredCount + " crops.")
        );
    }
}
