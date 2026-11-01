
package game.weather.effects;

import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.grounds.Puddle;
import game.items.Fire;
import game.statuses.Charged;
import game.support.TestFarmer;
import game.support.TestMaps;
import game.weather.WeatherReport;
import game.weather.WeatherSnapshot;
import game.weather.WeatherWorldContext;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the damage, charging, and fire effects of storm weather.
 */
public class StormWeatherEffectTest {

    private final StormWeatherEffect effect =
            new StormWeatherEffect();

    private static final WeatherSnapshot STORM =
            new WeatherSnapshot(95, 18.0, 5.0);

    /**
     * Creates a context with the station at (0, 0).
     *
     * @param farm the test farm
     * @return the weather context
     */
    private WeatherWorldContext context(GameMap farm) {
        return new WeatherWorldContext(
                farm,
                new Random(42),
                farm.at(0, 0)
        );
    }

    /**
     * Returns any Fire item on the given location.
     *
     * @param location location being inspected
     * @return the Fire item, or null if absent
     */
    private Fire fireAt(Location location) {
        return location.getItems().stream()
                .filter(Fire.class::isInstance)
                .map(Fire.class::cast)
                .findFirst()
                .orElse(null);
    }

    @Test
    void stormCreatesFireOnThreeNonChargeableTiles()
            throws Exception {

        GameMap farm = TestMaps.dirtMap(2, 2);

        WeatherReport report = effect.apply(
                context(farm), STORM);

        // The Weather Station is never struck.
        assertNull(fireAt(farm.at(0, 0)));

        // All three other tiles must receive Fire.
        List<Location> targets = List.of(
                farm.at(1, 0),
                farm.at(0, 1),
                farm.at(1, 1)
        );

        for (Location target : targets) {
            Fire fire = fireAt(target);

            assertNotNull(fire);
            assertEquals(2, fire.remainingLifespan());
        }

        long strikes = report.lines().stream()
                .filter(line ->
                        line.startsWith("Lightning strikes"))
                .count();

        assertEquals(3, strikes);
    }

    @Test
    void stormDamagesActorByTwentyHealth()
            throws Exception {

        GameMap farm = TestMaps.dirtMap(2, 2);

        TestFarmer farmer = new TestFarmer(100);

        // This tile is guaranteed to be struck.
        farm.addActor(farmer, farm.at(1, 0));

        assertEquals(
                100,
                farmer.getStatistic(ActorStatistics.HEALTH)
        );

        effect.apply(context(farm), STORM);

        assertEquals(
                80,
                farmer.getStatistic(ActorStatistics.HEALTH)
        );

        // The ground effect also occurs.
        assertNotNull(fireAt(farm.at(1, 0)));
    }

    @Test
    void stormChargesPuddleWithoutCreatingFire()
            throws Exception {

        GameMap farm = TestMaps.dirtMap(2, 2);

        Puddle puddle = new Puddle();
        farm.at(1, 0).setGround(puddle);

        assertFalse(puddle.hasStatus(Charged.class));

        effect.apply(context(farm), STORM);

        assertSame(
                puddle,
                farm.at(1, 0).getGround()
        );

        assertTrue(puddle.hasStatus(Charged.class));

        // Chargeable ground must not receive Fire.
        assertNull(fireAt(farm.at(1, 0)));
    }

    @Test
    void stormDamagesActorStandingOnPuddle()
            throws Exception {

        GameMap farm = TestMaps.dirtMap(2, 2);

        Puddle puddle = new Puddle();
        farm.at(1, 0).setGround(puddle);

        TestFarmer farmer = new TestFarmer(100);
        farm.addActor(farmer, farm.at(1, 0));

        effect.apply(context(farm), STORM);

        // Actor suffers the direct lightning strike.
        assertEquals(
                80,
                farmer.getStatistic(ActorStatistics.HEALTH)
        );

        // The Puddle becomes charged independently.
        assertTrue(puddle.hasStatus(Charged.class));

        // No Fire should be created on a Puddle.
        assertNull(fireAt(farm.at(1, 0)));
    }

    @Test
    void stormHandlesMapWithNoEligibleTargets()
            throws Exception {

        GameMap farm = TestMaps.dirtMap(1, 1);

        WeatherReport report = effect.apply(
                context(farm), STORM);

        assertTrue(report.lines().isEmpty());

        // The only tile is the Weather Station.
        assertNull(fireAt(farm.at(0, 0)));
    }
}
