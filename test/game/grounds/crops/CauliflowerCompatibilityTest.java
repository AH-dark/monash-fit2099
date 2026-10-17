package game.grounds.crops;

import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.capabilities.Waterable;
import game.grounds.Puddle;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Regression tests for cauliflower watering compatibility
 * and young plant interaction capabilities.
 */
class CauliflowerCompatibilityTest {

    private static class FixedRandom extends Random {
        @Override
        public int nextInt(int bound) {
            return 0;
        }
    }

    @Test
    void wateringCauliflowerPreservesAdjacentMatureCrops()
            throws Exception {

        GameMap map = TestMaps.dirtMap(3, 3);

        Location origin = map.at(1, 1);
        Location cropLocation = map.at(2, 2);

        CauliflowerCrop cauliflower =
                new CauliflowerCrop(new FixedRandom());

        StrawberryCrop strawberry = new StrawberryCrop();

        origin.setGround(cauliflower);
        cropLocation.setGround(strawberry);

        cauliflower.wateredBy(null, origin);

        // Mature crops are not replaced by puddles.
        assertSame(strawberry, cropLocation.getGround());

        // Ordinary Dirt still becomes Puddle.
        assertInstanceOf(
                Puddle.class,
                map.at(0, 0).getGround()
        );
    }

    @Test
    void youngPlantsRemainNonWaterableAndWalkable() {
        YoungPlant[] youngPlants = {
                new StrawberrySeedling(),
                new StrawberrySprout(),
                new CauliflowerSprout(),
                new MelonSprout()
        };

        for (YoungPlant plant : youngPlants) {
            assertFalse(Waterable.class.isInstance(plant));
            assertFalse(Crop.class.isInstance(plant));
            assertTrue(plant.canActorEnter(null));
            assertEquals(0, plant.getAge());
        }
    }
}
