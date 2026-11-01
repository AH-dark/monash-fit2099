package game.weather.effects;

import edu.monash.fit2099.engine.positions.GameMap;
import game.grounds.Dirt;
import game.grounds.crops.CauliflowerCrop;
import game.grounds.crops.TomatoCrop;
import game.support.TestMaps;
import game.weather.WeatherReport;
import game.weather.WeatherSnapshot;
import game.weather.WeatherWorldContext;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests automatic rain watering without manual watering side effects.
 */
public class RainWeatherEffectTest {

    private final RainWeatherEffect effect = new RainWeatherEffect();

    private static final WeatherSnapshot RAIN =
            new WeatherSnapshot(61, 18.0, 4.0);

    /**
     * Creates a weather context for a test farm.
     *
     * @param farm the test farm map
     * @return the weather context
     */
    private WeatherWorldContext context(GameMap farm) {
        return new WeatherWorldContext(
                farm, new Random(0), farm.at(0, 0));
    }

    @Test
    void rainWatersAllEligibleCrops() throws Exception {
        GameMap farm = TestMaps.dirtMap(4, 3);

        CauliflowerCrop first = new CauliflowerCrop();
        CauliflowerCrop second = new CauliflowerCrop();

        farm.at(1, 1).setGround(first);
        farm.at(2, 1).setGround(second);

        // Both crops have received four waterings.
        for (int i = 0; i < 4; i++) {
            first.wateredResult();
            second.wateredResult();
        }

        assertFalse(first.canHarvest());
        assertFalse(second.canHarvest());

        WeatherReport report = effect.apply(context(farm), RAIN);

        // Rain provides the fifth watering.
        assertTrue(first.canHarvest());
        assertTrue(second.canHarvest());

        assertSame(first, farm.at(1, 1).getGround());
        assertSame(second, farm.at(2, 1).getGround());

        assertEquals(
                List.of("Rain watered 2 crops."),
                report.lines());
    }

    @Test
    void rainDoesNotWaterDirtOrNonWaterableCrops()
            throws Exception {
        GameMap farm = TestMaps.dirtMap(3, 2);

        Dirt dirt = new Dirt();
        TomatoCrop tomato = new TomatoCrop();

        farm.at(1, 0).setGround(dirt);
        farm.at(2, 0).setGround(tomato);

        WeatherReport report = effect.apply(context(farm), RAIN);

        // Waterable Dirt must not become a Puddle.
        assertSame(dirt, farm.at(1, 0).getGround());

        // TomatoCrop does not implement Waterable.
        assertSame(tomato, farm.at(2, 0).getGround());

        assertEquals(
                List.of("Rain watered 0 crops."),
                report.lines());
    }

    @Test
    void rainDoesNotTriggerManualWateringSideEffects()
            throws Exception {
        GameMap farm = TestMaps.dirtMap(4, 3);

        // This random would trigger cauliflower's
        // manual watering side effect if wateredBy were called.
        Random guaranteedEffect = new Random() {
            @Override
            public int nextInt(int bound) {
                return 0;
            }
        };

        CauliflowerCrop cauliflower =
                new CauliflowerCrop(guaranteedEffect);

        farm.at(1, 1).setGround(cauliflower);

        WeatherReport report = effect.apply(context(farm), RAIN);

        // The crop receives water.
        assertSame(cauliflower, farm.at(1, 1).getGround());

        // Adjacent Dirt remains unchanged.
        // No manual watering side effect should occur.
        assertInstanceOf(Dirt.class, farm.at(0, 1).getGround());
        assertInstanceOf(Dirt.class, farm.at(2, 1).getGround());
        assertInstanceOf(Dirt.class, farm.at(1, 0).getGround());

        assertEquals(
                List.of("Rain watered 1 crops."),
                report.lines());
    }

    @Test
    void rainHandlesFarmWithNoEligibleCrops()
            throws Exception {
        GameMap farm = TestMaps.dirtMap(2, 2);

        WeatherReport report = effect.apply(context(farm), RAIN);

        assertEquals(
                List.of("Rain watered 0 crops."),
                report.lines());

        for (int x : farm.getXRange()) {
            for (int y : farm.getYRange()) {
                assertInstanceOf(
                        Dirt.class, farm.at(x, y).getGround());
            }
        }
    }
}
