package game.weather;

import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the validation and dependencies of WeatherWorldContext.
 */
public class WeatherWorldContextTest {

    @Test
    void contextStoresSuppliedDependencies() throws Exception {
        GameMap farm = TestMaps.dirtMap(3, 3);
        Random random = new Random(42);
        Location station = farm.at(1, 1);

        WeatherWorldContext context =
                new WeatherWorldContext(farm, random, station);

        assertSame(farm, context.farm());
        assertSame(random, context.random());
        assertSame(station, context.stationLocation());
    }

    @Test
    void contextRejectsNullFarm() throws Exception {
        GameMap farm = TestMaps.dirtMap(2, 2);

        assertThrows(NullPointerException.class,
                () -> new WeatherWorldContext(
                        null,
                        new Random(42),
                        farm.at(0, 0)
                ));
    }

    @Test
    void contextRejectsNullRandomGenerator() throws Exception {
        GameMap farm = TestMaps.dirtMap(2, 2);

        assertThrows(NullPointerException.class,
                () -> new WeatherWorldContext(
                        farm,
                        null,
                        farm.at(0, 0)
                ));
    }

    @Test
    void contextRejectsNullStationLocation() throws Exception {
        GameMap farm = TestMaps.dirtMap(2, 2);

        assertThrows(NullPointerException.class,
                () -> new WeatherWorldContext(
                        farm,
                        new Random(42),
                        null
                ));
    }
}
