
package game.weather.effects;

import edu.monash.fit2099.engine.positions.GameMap;
import game.grounds.Dirt;
import game.grounds.Puddle;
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
 * Tests puddle evaporation and crop withering during dry weather.
 */
public class DryWeatherEffectTest {

    private final DryWeatherEffect effect =
            new DryWeatherEffect();

    private static final WeatherSnapshot DRY =
            new WeatherSnapshot(0, 35.0, 0.0);

    /**
     * Creates a weather context with a controllable random source.
     */
    private WeatherWorldContext context(
            GameMap farm, Random random) {

        return new WeatherWorldContext(
                farm,
                random,
                farm.at(0, 0)
        );
    }

    /**
     * Returns a random generator that always produces the given roll.
     */
    private Random fixedRoll(int roll) {
        return new Random(0) {
            @Override
            public int nextInt(int bound) {
                assertEquals(100, bound);
                return roll;
            }
        };
    }

    /**
     * Supplies a predefined sequence of random rolls.
     */
    private static class SequenceRandom extends Random {

        private final int[] rolls;
        private int index;

        SequenceRandom(int... rolls) {
            this.rolls = rolls;
        }

        @Override
        public int nextInt(int bound) {
            assertEquals(100, bound);

            if (index >= rolls.length) {
                throw new AssertionError(
                        "More random rolls requested than expected");
            }

            return rolls[index++];
        }
    }

    @Test
    void dryWeatherEvaporatesAllPuddles()
            throws Exception {

        GameMap farm = TestMaps.dirtMap(3, 2);

        Puddle first = new Puddle();
        Puddle second = new Puddle();

        farm.at(1, 0).setGround(first);
        farm.at(2, 1).setGround(second);

        WeatherReport report = effect.apply(
                context(farm, fixedRoll(50)), DRY);

        assertInstanceOf(Dirt.class,
                farm.at(1, 0).getGround());

        assertInstanceOf(Dirt.class,
                farm.at(2, 1).getGround());

        assertEquals(
                List.of("Dry weather evaporated 2 puddles."),
                report.lines());
    }

    @Test
    void cropsWitherWhenRollIsBelowTwentyFive()
            throws Exception {

        GameMap farm = TestMaps.dirtMap(3, 2);

        farm.at(1, 0).setGround(new CauliflowerCrop());
        farm.at(2, 0).setGround(new TomatoCrop());

        // 24 is below the 25% threshold.
        WeatherReport report = effect.apply(
                context(farm, fixedRoll(24)), DRY);

        assertInstanceOf(Dirt.class,
                farm.at(1, 0).getGround());

        assertInstanceOf(Dirt.class,
                farm.at(2, 0).getGround());

        assertEquals(
                List.of("Dry weather withered 2 crops."),
                report.lines());
    }

    @Test
    void cropsSurviveWhenRollIsTwentyFive()
            throws Exception {

        GameMap farm = TestMaps.dirtMap(3, 2);

        CauliflowerCrop cauliflower = new CauliflowerCrop();
        TomatoCrop tomato = new TomatoCrop();

        farm.at(1, 0).setGround(cauliflower);
        farm.at(2, 0).setGround(tomato);

        // 25 is outside the withering range (0-24).
        WeatherReport report = effect.apply(
                context(farm, fixedRoll(25)), DRY);

        assertSame(cauliflower,
                farm.at(1, 0).getGround());

        assertSame(tomato,
                farm.at(2, 0).getGround());

        assertTrue(report.lines().isEmpty());
    }

    @Test
    void eachCropGetsIndependentRandomRoll()
            throws Exception {

        GameMap farm = TestMaps.dirtMap(4, 2);

        CauliflowerCrop first = new CauliflowerCrop();
        CauliflowerCrop second = new CauliflowerCrop();
        CauliflowerCrop third = new CauliflowerCrop();
        CauliflowerCrop fourth = new CauliflowerCrop();

        farm.at(0, 1).setGround(first);
        farm.at(1, 0).setGround(second);
        farm.at(2, 0).setGround(third);
        farm.at(3, 1).setGround(fourth);

        // The effect scans x first, then y.
        // 0 and 24 wither; 25 and 99 survive.
        Random random = new SequenceRandom(
                0, 24, 25, 99);

        WeatherReport report = effect.apply(
                context(farm, random), DRY);

        assertInstanceOf(Dirt.class,
                farm.at(0, 1).getGround());

        assertInstanceOf(Dirt.class,
                farm.at(1, 0).getGround());

        assertSame(third,
                farm.at(2, 0).getGround());

        assertSame(fourth,
                farm.at(3, 1).getGround());

        assertEquals(
                List.of("Dry weather withered 2 crops."),
                report.lines());
    }

    @Test
    void dryWeatherReportsBothEvaporationAndWithering()
            throws Exception {

        GameMap farm = TestMaps.dirtMap(3, 2);

        farm.at(1, 0).setGround(new Puddle());
        farm.at(2, 0).setGround(new CauliflowerCrop());

        WeatherReport report = effect.apply(
                context(farm, fixedRoll(0)), DRY);

        assertInstanceOf(Dirt.class,
                farm.at(1, 0).getGround());

        assertInstanceOf(Dirt.class,
                farm.at(2, 0).getGround());

        assertEquals(
                List.of(
                        "Dry weather evaporated 1 puddles.",
                        "Dry weather withered 1 crops."
                ),
                report.lines());

        // Ordinary Dirt remains unchanged.
        assertInstanceOf(Dirt.class,
                farm.at(0, 1).getGround());
    }
}
