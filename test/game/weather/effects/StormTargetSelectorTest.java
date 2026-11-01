package game.weather.effects;

import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.support.TestMaps;
import game.weather.WeatherWorldContext;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the selection of lightning targets during storms.
 */
public class StormTargetSelectorTest {

    private final StormTargetSelector selector =
            new StormTargetSelector();

    /**
     * Creates a weather context with a predictable random source.
     *
     * @param farm the test farm
     * @param station the Weather Station location
     * @param seed random seed
     * @return weather context
     */
    private WeatherWorldContext context(
            GameMap farm, Location station, long seed) {
        return new WeatherWorldContext(
                farm, new Random(seed), station);
    }

    @Test
    void stormSelectsThreeDistinctTargets() throws Exception {
        GameMap farm = TestMaps.dirtMap(5, 5);

        WeatherWorldContext context =
                context(farm, farm.at(2, 2), 42);

        List<Location> targets = selector.selectTargets(context);

        assertEquals(3, targets.size());

        // No location should be selected more than once.
        assertEquals(3, new HashSet<>(targets).size());
    }

    @Test
    void stormNeverTargetsWeatherStation() throws Exception {
        GameMap farm = TestMaps.dirtMap(4, 4);
        Location station = farm.at(1, 1);

        WeatherWorldContext context =
                context(farm, station, 123);

        List<Location> targets = selector.selectTargets(context);

        assertEquals(3, targets.size());
        assertFalse(targets.contains(station));
    }

    @Test
    void stormHandlesSmallMaps() throws Exception {
        // One tile is occupied by the station.
        GameMap oneTileFarm = TestMaps.dirtMap(1, 1);

        List<Location> noTargets = selector.selectTargets(
                context(oneTileFarm, oneTileFarm.at(0, 0), 1));

        assertTrue(noTargets.isEmpty());

        // Two tiles, one of which is the station.
        GameMap twoTileFarm = TestMaps.dirtMap(2, 1);
        Location station = twoTileFarm.at(0, 0);

        List<Location> oneTarget = selector.selectTargets(
                context(twoTileFarm, station, 1));

        assertEquals(1, oneTarget.size());
        assertSame(twoTileFarm.at(1, 0), oneTarget.get(0));
    }

    @Test
    void sameRandomSeedProducesSameTargets() throws Exception {
        GameMap farm = TestMaps.dirtMap(5, 5);
        Location station = farm.at(2, 2);

        List<Location> first = selector.selectTargets(
                context(farm, station, 99));

        List<Location> second = selector.selectTargets(
                context(farm, station, 99));

        assertEquals(first, second);
    }
}
