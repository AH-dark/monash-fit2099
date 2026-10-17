package game.grounds.crops;

import edu.monash.fit2099.engine.displays.Display;
import edu.monash.fit2099.engine.positions.DefaultGroundCreator;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import edu.monash.fit2099.engine.positions.World;
import game.grounds.Dirt;
import game.grounds.Soil;
import game.support.TestMaps;
import game.world.PlantingGameMap;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for strawberry seedlings and sprouts.
 */
class StrawberryLifecycleTest {

    /**
     * Provides a predictable probability roll.
     * Location selection always chooses the first candidate.
     */
    private static class FixedRandom extends Random {

        private final int probabilityRoll;

        FixedRandom(int probabilityRoll) {
            this.probabilityRoll = probabilityRoll;
        }

        @Override
        public int nextInt(int bound) {
            if (bound == 100) {
                return probabilityRoll;
            }
            return 0;
        }
    }

    /**
     * Creates a map supporting deferred spreading.
     */
    private PlantingGameMap createMap() throws Exception {
        DefaultGroundCreator creator = new DefaultGroundCreator();
        creator.registerGround('.', Dirt::new);
        creator.registerGround(',', Soil::new);

        PlantingGameMap map = new PlantingGameMap(
                "Strawberry Test Farm",
                creator,
                List.of("...", "...", "..."));

        World world = new World(new Display()) {};
        world.addGameMap(map);

        return map;
    }

    private void advanceTurns(Location location, int turns) {
        for (int i = 0; i < turns; i++) {
            location.tick();
        }
    }

    private void advanceMapTurns(PlantingGameMap map, int turns) {
        for (int i = 0; i < turns; i++) {
            map.tick();
        }
    }

    @Test
    void seedlingGrowsIntoSproutOnTurnFive() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Location origin = map.at(1, 1);

        StrawberrySeedling seedling =
                new StrawberrySeedling(new FixedRandom(49));

        origin.setGround(seedling);

        assertEquals(0, seedling.getAge());

        advanceTurns(origin, 4);

        assertSame(seedling, origin.getGround());
        assertEquals(4, seedling.getAge());

        advanceTurns(origin, 1);

        StrawberrySprout sprout = assertInstanceOf(
                StrawberrySprout.class, origin.getGround());

        assertEquals(0, sprout.getAge());
    }

    @Test
    void seedlingDoesNotGrowWhenProbabilityFails()
            throws Exception {

        GameMap map = TestMaps.dirtMap(3, 3);
        Location origin = map.at(1, 1);

        // A roll of 50 fails a 50% chance.
        StrawberrySeedling seedling =
                new StrawberrySeedling(new FixedRandom(50));

        origin.setGround(seedling);

        advanceTurns(origin, 10);

        assertSame(seedling, origin.getGround());
        assertEquals(10, seedling.getAge());
    }

    @Test
    void sproutSpreadsSeedlingEveryFiveTurns()
            throws Exception {

        PlantingGameMap map = createMap();
        Location origin = map.at(1, 1);
        Location destination = map.at(2, 2);

        destination.setGround(new Soil());

        StrawberrySprout sprout =
                new StrawberrySprout(new FixedRandom(0));

        origin.setGround(sprout);

        advanceMapTurns(map, 4);

        assertInstanceOf(Soil.class, destination.getGround());

        advanceMapTurns(map, 1);

        StrawberrySeedling offspring = assertInstanceOf(
                StrawberrySeedling.class,
                destination.getGround());

        assertEquals(0, offspring.getAge());
        assertEquals(5, sprout.getAge());

        advanceMapTurns(map, 1);

        assertEquals(1, offspring.getAge());
    }

    @Test
    void sproutGrowthHasPriorityOverSpreadingAtTurnTen()
            throws Exception {

        PlantingGameMap map = createMap();
        Location origin = map.at(1, 1);
        Location firstDestination = map.at(2, 2);
        Location secondDestination = map.at(0, 2);

        firstDestination.setGround(new Soil());

        StrawberrySprout sprout =
                new StrawberrySprout(new FixedRandom(0));

        origin.setGround(sprout);

        // At turn 5, the sprout spreads a seedling.
        advanceMapTurns(map, 9);

        assertInstanceOf(
                StrawberrySeedling.class,
                firstDestination.getGround());

        // Make another Soil tile available before turn 10.
        secondDestination.setGround(new Soil());

        // Growth and spreading are both due at turn 10.
        advanceMapTurns(map, 1);

        // Successful growth has priority.
        StrawberryCrop crop = assertInstanceOf(
                StrawberryCrop.class,
                origin.getGround());

        assertEquals(0, crop.getAge());

        // The lower-priority spreading behaviour was skipped.
        assertInstanceOf(
                Soil.class,
                secondDestination.getGround());
    }

    @Test
    void failedGrowthAllowsSpreadingAtTurnTen()
            throws Exception {

        PlantingGameMap map = createMap();
        Location origin = map.at(1, 1);
        Location destination = map.at(2, 2);

        // Growth fails because 99 is outside 0-49.
        StrawberrySprout sprout =
                new StrawberrySprout(new FixedRandom(99));

        origin.setGround(sprout);

        // No plantable ground is initially available.
        advanceTurns(origin, 9);

        destination.setGround(new Soil());

        // At turn 10, growth fails, so spreading is attempted.
        advanceMapTurns(map, 1);

        assertSame(sprout, origin.getGround());
        assertEquals(10, sprout.getAge());

        StrawberrySeedling offspring = assertInstanceOf(
                StrawberrySeedling.class,
                destination.getGround());

        assertEquals(0, offspring.getAge());
    }

    @Test
    void youngStrawberryPlantsAreWalkable() {
        StrawberrySeedling seedling = new StrawberrySeedling();
        StrawberrySprout sprout = new StrawberrySprout();

        // The young-plant rule permits entry regardless of actor.
        assertTrue(seedling.canActorEnter(null));
        assertTrue(sprout.canActorEnter(null));
    }
}
