package game.weather.effects;

import edu.monash.fit2099.engine.positions.Location;
import game.areas.MapCells;
import game.weather.WeatherWorldContext;

import java.util.ArrayList;
import java.util.List;

/**
 * Selects random farm locations for storm lightning strikes.
 *
 * <p>Each strike targets a distinct location. The Weather Station
 * is excluded because it must never be struck.
 */
final class StormTargetSelector {

    private static final int STRIKE_COUNT = 3;

    /**
     * Selects up to three distinct lightning targets.
     *
     * <p>The random generator comes from the weather context,
     * allowing tests to control which tiles are selected.
     *
     * @param context the weather world context
     * @return distinct farm locations excluding the Weather Station
     */
    List<Location> selectTargets(WeatherWorldContext context) {
        List<Location> available =
                new ArrayList<>(MapCells.of(context.farm()));

        Location station = context.stationLocation();

        // The Weather Station must never receive lightning.
        available.removeIf(location ->
                location == station || location.equals(station));

        List<Location> targets = new ArrayList<>();

        // Removing each selected tile prevents duplicate strikes.
        int strikes = Math.min(STRIKE_COUNT, available.size());

        for (int i = 0; i < strikes; i++) {
            int index = context.random().nextInt(available.size());
            targets.add(available.remove(index));
        }

        return List.copyOf(targets);
    }
}
