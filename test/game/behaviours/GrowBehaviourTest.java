package game.behaviours;

import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.grounds.crops.Plant;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the timing, probability and replacement behaviour
 * of GrowBehaviour.
 */
class GrowBehaviourTest {

    /**
     * Simple plant used to test growth independently
     * of specific crop implementations.
     */
    private static class TestPlant extends Plant {

        TestPlant(String name) {
            super('p', name, new Random(0));
        }

        void registerGrowth(PlantBehaviour behaviour) {
            addBehaviour(1, behaviour);
        }
    }

    /**
     * Supplies a predictable random roll for testing.
     */
    private static class FixedRollRandom extends Random {

        private final int roll;

        FixedRollRandom(int roll) {
            this.roll = roll;
        }

        @Override
        public int nextInt(int bound) {
            return roll;
        }
    }

    @Test
    void growsAtScheduledAgeAndCreatesFreshStage() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Location location = map.at(1, 1);

        TestPlant seedling = new TestPlant("Seedling");
        location.setGround(seedling);

        GrowBehaviour growth = new GrowBehaviour(
                5, 50, () -> new TestPlant("Sprout"));

        Optional<PlantBehaviourResult> result =
                growth.attempt(location, 5, new FixedRollRandom(49));

        assertTrue(result.isPresent());
        assertNotSame(seedling, location.getGround());

        Plant sprout = assertInstanceOf(
                Plant.class, location.getGround());

        assertEquals(0, sprout.getAge());
    }

    @Test
    void doesNotGrowOutsideScheduledAges() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Location location = map.at(1, 1);

        TestPlant seedling = new TestPlant("Seedling");
        location.setGround(seedling);

        AtomicInteger creations = new AtomicInteger();

        GrowBehaviour growth = new GrowBehaviour(5, 100, () -> {
            creations.incrementAndGet();
            return new TestPlant("Sprout");
        });

        for (int age : new int[]{0, 1, 4, 6, 9}) {
            assertTrue(growth.attempt(
                    location, age, new FixedRollRandom(0)).isEmpty());
        }

        assertSame(seedling, location.getGround());
        assertEquals(0, creations.get());
    }

    @Test
    void probabilityBoundaryIsCorrect() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Location location = map.at(1, 1);

        TestPlant seedling = new TestPlant("Seedling");
        location.setGround(seedling);

        GrowBehaviour growth = new GrowBehaviour(
                5, 50, () -> new TestPlant("Sprout"));

        // 50 is outside the successful 0-49 range.
        assertTrue(growth.attempt(
                location, 5, new FixedRollRandom(50)).isEmpty());

        assertSame(seedling, location.getGround());

        // 49 is inside the successful range.
        assertTrue(growth.attempt(
                location, 10, new FixedRollRandom(49)).isPresent());

        assertNotSame(seedling, location.getGround());
    }

    @Test
    void growthDuringTickResetsNewStageAge() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Location location = map.at(1, 1);

        TestPlant seedling = new TestPlant("Seedling");
        location.setGround(seedling);

        seedling.registerGrowth(new GrowBehaviour(
                5, 100, () -> new TestPlant("Sprout")));

        for (int turn = 0; turn < 4; turn++) {
            location.tick();
        }

        assertSame(seedling, location.getGround());
        assertEquals(4, seedling.getAge());

        location.tick();

        Plant sprout = assertInstanceOf(
                Plant.class, location.getGround());

        assertNotSame(seedling, sprout);
        assertEquals(0, sprout.getAge());

        location.tick();
        assertEquals(1, sprout.getAge());
    }

    @Test
    void rejectsInvalidConfiguration() {
        assertThrows(IllegalArgumentException.class,
                () -> new GrowBehaviour(
                        0, 50, () -> new TestPlant("Sprout")));

        assertThrows(IllegalArgumentException.class,
                () -> new GrowBehaviour(
                        5, -1, () -> new TestPlant("Sprout")));

        assertThrows(IllegalArgumentException.class,
                () -> new GrowBehaviour(
                        5, 101, () -> new TestPlant("Sprout")));

        assertThrows(NullPointerException.class,
                () -> new GrowBehaviour(5, 50, null));
    }
}
