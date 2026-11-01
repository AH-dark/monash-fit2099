package game.weather.effects;

import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.capabilities.GroundAbility;
import game.grounds.Dirt;
import game.grounds.crops.Crop;
import game.weather.WeatherEffect;
import game.weather.WeatherReport;
import game.weather.WeatherSnapshot;
import game.weather.WeatherWorldContext;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Applies dry weather to the farm.
 *
 * <p>Dry weather evaporates all puddles and gives each
 * crop an independent 25% chance of withering into Dirt.
 */
public class DryWeatherEffect implements WeatherEffect {

    private static final int WITHER_CHANCE = 25;

    /** Creates an effect that evaporates puddles and rolls for each crop independently. */
    public DryWeatherEffect() {
    }

    /**
     * Applies evaporation and crop withering across the farm.
     *
     * @param context the farm and injected random generator
     * @param snapshot the current weather observation
     * @return messages describing the changes caused by dry weather
     */
    @Override
    public WeatherReport apply(
            WeatherWorldContext context,
            WeatherSnapshot snapshot) {

        Objects.requireNonNull(context, "context");
        Objects.requireNonNull(snapshot, "snapshot");

        GameMap farm = context.farm();

        int evaporatedCount = 0;
        int witheredCount = 0;

        for (int x : farm.getXRange()) {
            for (int y : farm.getYRange()) {

                Location location = farm.at(x, y);

                // All puddles evaporate into Dirt.
                if (location.getGround().hasAbility(GroundAbility.EVAPORATES)) {
                    location.setGround(new Dirt());
                    evaporatedCount++;
                }

                // Every crop has an independent 25% chance to wither.
                else if (location.getGroundAs(Crop.class) != null
                        && context.random().nextInt(100) < WITHER_CHANCE) {

                    location.setGround(new Dirt());
                    witheredCount++;
                }
            }
        }

        List<String> messages = new ArrayList<>();

        if (evaporatedCount > 0) {
            messages.add(
                    "Dry weather evaporated "
                            + evaporatedCount + " puddles."
            );
        }

        if (witheredCount > 0) {
            messages.add(
                    "Dry weather withered "
                            + witheredCount + " crops."
            );
        }

        return new WeatherReport(messages);
    }
}
