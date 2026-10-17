package game.grounds.crops;

import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.capabilities.FoodAbility;
import game.items.produce.RawParsnip;
import game.items.produce.RawStrawberry;
import game.items.produce.RawTomato;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for automatic production by mature crops.
 */
class CropProductionTest {

    /**
     * Always selects the first available random outcome.
     * This makes production placement and rot tests predictable.
     */
    private static class FixedRandom extends Random {
        @Override
        public int nextInt(int bound) {
            return 0;
        }
    }

    /**
     * Advances a plant's location by the requested number of turns.
     */
    private void advanceTurns(Location location, int turns) {
        for (int i = 0; i < turns; i++) {
            location.tick();
        }
    }

    @Test
    void strawberryProducesEveryFiveTurns() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Location origin = map.at(1, 1);
        Location destination = origin.getNearbyLocations(1).get(0);

        StrawberryCrop crop = new StrawberryCrop(new FixedRandom());
        origin.setGround(crop);

        advanceTurns(origin, 4);

        assertTrue(destination.getItems().isEmpty());
        assertEquals(4, crop.getAge());

        advanceTurns(origin, 1);

        assertEquals(1, destination.getItems().size());
        RawStrawberry strawberry = assertInstanceOf(
                RawStrawberry.class, destination.getItems().get(0));

        assertTrue(strawberry.hasAbility(FoodAbility.IS_ROTTEN));
        assertEquals(5, crop.getAge());

        advanceTurns(origin, 5);

        assertEquals(2, destination.getItems().size());
        assertEquals(10, crop.getAge());
    }

    @Test
    void tomatoProducesEverySevenTurns() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Location origin = map.at(1, 1);
        Location destination = origin.getNearbyLocations(1).get(0);

        TomatoCrop crop = new TomatoCrop(new FixedRandom());
        origin.setGround(crop);

        advanceTurns(origin, 6);

        assertTrue(destination.getItems().isEmpty());
        assertEquals(6, crop.getAge());

        advanceTurns(origin, 1);

        assertEquals(1, destination.getItems().size());
        assertInstanceOf(
                RawTomato.class, destination.getItems().get(0));

        advanceTurns(origin, 7);

        assertEquals(2, destination.getItems().size());
        assertEquals(14, crop.getAge());
    }

    @Test
    void parsnipProducesEveryFifteenTurns() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Location origin = map.at(1, 1);
        Location destination = origin.getNearbyLocations(1).get(0);

        ParsnipCrop crop = new ParsnipCrop(new FixedRandom());
        origin.setGround(crop);

        advanceTurns(origin, 14);

        assertTrue(destination.getItems().isEmpty());
        assertEquals(14, crop.getAge());

        advanceTurns(origin, 1);

        assertEquals(1, destination.getItems().size());
        assertInstanceOf(
                RawParsnip.class, destination.getItems().get(0));

        advanceTurns(origin, 15);

        assertEquals(2, destination.getItems().size());
        assertEquals(30, crop.getAge());
    }
}
