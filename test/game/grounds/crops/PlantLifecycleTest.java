package game.grounds.crops;

import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.behaviours.PlantBehaviour;
import game.behaviours.PlantBehaviourResult;
import game.capabilities.Growable;
import game.support.FixedRandom;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the shared plant ageing and behaviour-priority framework.
 */
class PlantLifecycleTest {

    /**
     * Minimal test plant that allows behaviours to be registered.
     */
    private static class TestPlant extends Plant {

        TestPlant() {
            super('p', "Test plant", new Random(0));
        }

        void register(int priority, PlantBehaviour behaviour) {
            addBehaviour(priority, behaviour);
        }
    }

    @Test
    void newPlantStartsAtZeroAndAgesOncePerTick() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Location location = map.at(1, 1);
        TestPlant plant = new TestPlant();
        location.setGround(plant);

        assertEquals(0, plant.getAge());

        location.tick();
        assertEquals(1, plant.getAge());

        location.tick();
        assertEquals(2, plant.getAge());
    }

    @Test
    void higherPriorityBehaviourRunsFirstAndStopsTheTurn() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Location location = map.at(1, 1);
        TestPlant plant = new TestPlant();
        location.setGround(plant);

        List<String> attempts = new ArrayList<>();

        plant.register(2, (loc, age, random) -> {
            attempts.add("spread");
            return Optional.of(PlantBehaviourResult.immediate("Spread succeeded"));
        });

        plant.register(1, (loc, age, random) -> {
            attempts.add("grow");
            return Optional.of(PlantBehaviourResult.immediate("Growth succeeded"));
        });

        location.tick();

        assertEquals(List.of("grow"), attempts);
    }

    @Test
    void lowerPriorityRunsWhenHigherPriorityFails() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Location location = map.at(1, 1);
        TestPlant plant = new TestPlant();
        location.setGround(plant);

        List<String> attempts = new ArrayList<>();

        plant.register(1, (loc, age, random) -> {
            attempts.add("grow");
            return Optional.empty();
        });

        plant.register(2, (loc, age, random) -> {
            attempts.add("spread");
            return Optional.of(PlantBehaviourResult.immediate("Spreading succeeded"));
        });

        plant.register(3, (loc, age, random) -> {
            attempts.add("produce");
            return Optional.of(PlantBehaviourResult.immediate("Produced an item"));
        });

        location.tick();

        assertEquals(List.of("grow", "spread"), attempts);
    }

    @Test
    void scheduledBehaviourOnlySucceedsAtMultiplesOfFive() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Location location = map.at(1, 1);
        TestPlant plant = new TestPlant();
        location.setGround(plant);

        List<Integer> successfulAges = new ArrayList<>();

        plant.register(1, (loc, age, random) -> {
            if (age % 5 != 0) {
                return Optional.empty();
            }

            successfulAges.add(age);
            return Optional.of(PlantBehaviourResult.immediate("Scheduled behaviour succeeded"));
        });

        for (int turn = 0; turn < 11; turn++) {
            location.tick();
        }

        assertEquals(List.of(5, 10), successfulAges);
        assertEquals(11, plant.getAge());
    }

    @Test
    void forcedGrowthSucceedsAfterAFailedNaturalGrowthRoll() throws Exception {
        GameMap map = TestMaps.dirtMap(1, 1);
        Location location = map.at(0, 0);
        StrawberrySeedling seedling = new StrawberrySeedling(new FixedRandom(99));
        location.setGround(seedling);
        for (int turn = 0; turn < 5; turn++) {
            location.tick();
        }
        assertSame(seedling, location.getGround());
        assertEquals(5, seedling.getAge());

        seedling.advanceGrowth(location);

        StrawberrySprout sprout = assertInstanceOf(StrawberrySprout.class, location.getGround());
        assertEquals(0, sprout.getAge());
        assertEquals(5, seedling.getAge());
    }

    @Test
    void forcedGrowthCannotOverwriteAReplacementOrRestartAMatureCrop() throws Exception {
        GameMap map = TestMaps.dirtMap(1, 1);
        Location location = map.at(0, 0);
        StrawberrySeedling seedling = new StrawberrySeedling(new FixedRandom());
        StrawberryCrop mature = new StrawberryCrop(new FixedRandom());
        location.setGround(mature);
        location.tick();

        assertTrue(seedling.advanceGrowth(location).isEmpty());
        assertNull(location.getGroundAs(Growable.class),
                "A mature crop must not advertise the Growable capability");
        assertSame(mature, location.getGround());
        assertEquals(1, mature.getAge());
        assertTrue(location.getItems().isEmpty());
    }
}

