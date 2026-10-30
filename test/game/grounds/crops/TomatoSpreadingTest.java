package game.grounds.crops;

import edu.monash.fit2099.engine.displays.Display;
import edu.monash.fit2099.engine.positions.DefaultGroundCreator;
import edu.monash.fit2099.engine.positions.Location;
import edu.monash.fit2099.engine.positions.World;
import game.grounds.Dirt;
import game.grounds.Soil;
import game.world.PlantingGameMap;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for Tomato Crop spreading and behaviour priority.
 */
class TomatoSpreadingTest {

    /**
     * Uses a predictable probability roll.
     * All location selections use the first available location.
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
     * Creates a map that supports deferred plant spreading.
     */
    private PlantingGameMap createMap() throws Exception {
        DefaultGroundCreator creator = new DefaultGroundCreator();
        creator.registerGround('.', Dirt::new);
        creator.registerGround(',', Soil::new);

        PlantingGameMap map = new PlantingGameMap(
                "Tomato Test Farm",
                creator,
                List.of("...", "...", "..."));

        World world = new World(new Display()) {};
        world.addGameMap(map);

        return map;
    }

    /**
     * Advances the entire game map by the given number of turns.
     */
    private void advanceTurns(PlantingGameMap map, int turns) {
        for (int i = 0; i < turns; i++) {
            map.tick();
        }
    }

    @Test
    void tomatoSpreadsAtTurnTwentyWhenChanceSucceeds()
            throws Exception {

        PlantingGameMap map = createMap();
        Location origin = map.at(1, 1);
        Location destination = origin.getNearbyLocations(1).get(0);

        destination.setGround(new Soil());

        TomatoCrop parent = new TomatoCrop(new FixedRandom(0));
        origin.setGround(parent);

        advanceTurns(map, 19);

        assertInstanceOf(Soil.class, destination.getGround());
        assertEquals(19, parent.getAge());

        advanceTurns(map, 1);

        TomatoCrop offspring = assertInstanceOf(
                TomatoCrop.class, destination.getGround());

        assertNotSame(parent, offspring);
        assertEquals(0, offspring.getAge());
        assertEquals(20, parent.getAge());

        advanceTurns(map, 1);

        assertEquals(1, offspring.getAge());
    }

    @Test
    void tomatoDoesNotSpreadWhenProbabilityFails()
            throws Exception {

        PlantingGameMap map = createMap();
        Location origin = map.at(1, 1);
        Location destination = origin.getNearbyLocations(1).get(0);

        destination.setGround(new Soil());

        // A roll of 10 fails a 10% chance (only 0-9 succeed).
        TomatoCrop parent = new TomatoCrop(new FixedRandom(10));
        origin.setGround(parent);

        advanceTurns(map, 20);

        assertEquals(20, parent.getAge());
        assertInstanceOf(Soil.class, destination.getGround());
        assertTrue(map.canPlantAt(destination));
    }

    @Test
    void productionHasPriorityOverSpreadingAtTurn140()
            throws Exception {

        PlantingGameMap map = createMap();
        Location origin = map.at(1, 1);
        Location destination = origin.getNearbyLocations(1).get(0);

        TomatoCrop parent = new TomatoCrop(new FixedRandom(0));
        origin.setGround(parent);

        // No Soil is available for spreading during the first 139 turns.
        advanceTurns(map, 139);

        assertEquals(139, parent.getAge());

        // Introduce Soil before turn 140, when both behaviours are due.
        destination.setGround(new Soil());
        int itemCountBefore = destination.getItems().size();

        advanceTurns(map, 1);

        // Priority 1: production succeeds.
        assertEquals(itemCountBefore + 1,
                destination.getItems().size());

        // Priority 2: spreading must not execute.
        assertInstanceOf(Soil.class, destination.getGround());
        assertTrue(map.canPlantAt(destination));

        assertEquals(140, parent.getAge());
    }
}
