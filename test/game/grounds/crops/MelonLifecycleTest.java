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
 * Integration tests for melon growth and spreading.
 */
class MelonLifecycleTest {

    /**
     * Supplies predictable percentage rolls.
     * Other random selections always choose the first location.
     */
    private static class FixedRandom extends Random {

        private final int[] percentageRolls;
        private int index;

        FixedRandom(int... percentageRolls) {
            this.percentageRolls = percentageRolls;
        }

        @Override
        public int nextInt(int bound) {
            if (bound == 100) {
                assertTrue(index < percentageRolls.length,
                        "Unexpected extra probability check");
                return percentageRolls[index++];
            }
            return 0;
        }
    }

    /**
     * Creates a map supporting deferred planting.
     */
    private PlantingGameMap createMap() throws Exception {
        DefaultGroundCreator creator = new DefaultGroundCreator();
        creator.registerGround('.', Dirt::new);
        creator.registerGround(',', Soil::new);

        PlantingGameMap map = new PlantingGameMap(
                "Melon Test Farm",
                creator,
                List.of("...", "...", "..."));

        World world = new World(new Display()) {};
        world.addGameMap(map);

        return map;
    }

    /**
     * Advances the entire map by the specified turns.
     */
    private void advanceTurns(PlantingGameMap map, int turns) {
        for (int i = 0; i < turns; i++) {
            map.tick();
        }
    }

    @Test
    void melonSproutStartsAtZeroAndIsWalkable() {
        MelonSprout sprout = new MelonSprout();

        assertEquals(0, sprout.getAge());
        assertTrue(sprout.canActorEnter(null));

        // A young sprout must not inherit mature crop actions.
        assertFalse(Crop.class.isInstance(sprout));
        assertFalse(WaterableCrop.class.isInstance(sprout));
    }

    @Test
    void sproutGrowsAtTurnFifteenWithSuccessfulProbability()
            throws Exception {

        PlantingGameMap map = createMap();
        Location origin = map.at(1, 1);

        // A roll of 24 succeeds at a 25% chance.
        MelonSprout sprout = new MelonSprout(
                new FixedRandom(24));

        origin.setGround(sprout);

        advanceTurns(map, 14);

        assertSame(sprout, origin.getGround());
        assertEquals(14, sprout.getAge());

        advanceTurns(map, 1);

        MelonCrop crop = assertInstanceOf(
                MelonCrop.class, origin.getGround());

        assertNotSame(sprout, crop);
        assertEquals(0, crop.getAge());
    }

    @Test
    void failedGrowthAtFifteenCanSucceedAtThirty()
            throws Exception {

        PlantingGameMap map = createMap();
        Location origin = map.at(1, 1);

        // 25 fails at turn 15; 24 succeeds at turn 30.
        MelonSprout sprout = new MelonSprout(
                new FixedRandom(25, 24));

        origin.setGround(sprout);

        // No Soil is available for spreading.
        advanceTurns(map, 15);

        assertSame(sprout, origin.getGround());
        assertEquals(15, sprout.getAge());

        advanceTurns(map, 15);

        MelonCrop crop = assertInstanceOf(
                MelonCrop.class, origin.getGround());

        assertEquals(0, crop.getAge());
    }

    @Test
    void melonSproutSpreadsAtTurnTen()
            throws Exception {

        PlantingGameMap map = createMap();
        Location origin = map.at(1, 1);
        Location destination = map.at(2, 2);

        destination.setGround(new Soil());

        MelonSprout sprout = new MelonSprout(
                new FixedRandom(0));

        origin.setGround(sprout);

        advanceTurns(map, 9);

        assertInstanceOf(Soil.class, destination.getGround());

        advanceTurns(map, 1);

        MelonSprout offspring = assertInstanceOf(
                MelonSprout.class, destination.getGround());

        assertNotSame(sprout, offspring);
        assertEquals(0, offspring.getAge());
        assertEquals(10, sprout.getAge());

        advanceTurns(map, 1);

        assertEquals(1, offspring.getAge());
    }

    @Test
    void matureMelonCropSpreadsAtTurnTwenty()
            throws Exception {

        PlantingGameMap map = createMap();
        Location origin = map.at(1, 1);
        Location destination = map.at(2, 2);

        destination.setGround(new Soil());

        MelonCrop crop = new MelonCrop(
                new FixedRandom(0));

        origin.setGround(crop);

        advanceTurns(map, 19);

        assertInstanceOf(Soil.class, destination.getGround());
        assertEquals(19, crop.getAge());

        advanceTurns(map, 1);

        MelonSprout offspring = assertInstanceOf(
                MelonSprout.class, destination.getGround());

        assertEquals(0, offspring.getAge());
        assertEquals(20, crop.getAge());
    }

    @Test
    void successfulGrowthTakesPriorityOverSpreadingAtThirty()
            throws Exception {

        PlantingGameMap map = createMap();
        Location origin = map.at(1, 1);
        Location destination = map.at(2, 2);

        // Growth fails at 15, but succeeds at 30.
        MelonSprout sprout = new MelonSprout(
                new FixedRandom(25, 24));

        origin.setGround(sprout);

        // Prevent earlier spreading by leaving every neighbour Dirt.
        advanceTurns(map, 29);

        assertSame(sprout, origin.getGround());

        // Soil becomes available immediately before turn 30.
        destination.setGround(new Soil());

        advanceTurns(map, 1);

        // Priority 1 succeeds: sprout grows into a crop.
        MelonCrop crop = assertInstanceOf(
                MelonCrop.class, origin.getGround());

        assertEquals(0, crop.getAge());

        // Priority 2 was skipped: no new sprout appears.
        assertInstanceOf(Soil.class, destination.getGround());
    }

    @Test
    void failedGrowthAllowsSpreadingAtThirty()
            throws Exception {

        PlantingGameMap map = createMap();
        Location origin = map.at(1, 1);
        Location destination = map.at(2, 2);

        // Growth fails at turns 15 and 30.
        // Spreading then succeeds on turn 30.
        MelonSprout sprout = new MelonSprout(
                new FixedRandom(25, 25, 0));

        origin.setGround(sprout);

        advanceTurns(map, 29);

        destination.setGround(new Soil());

        advanceTurns(map, 1);

        assertSame(sprout, origin.getGround());
        assertEquals(30, sprout.getAge());

        MelonSprout offspring = assertInstanceOf(
                MelonSprout.class, destination.getGround());

        assertEquals(0, offspring.getAge());
    }

    @Test
    void melonCannotSpreadOntoDirt()
            throws Exception {

        PlantingGameMap map = createMap();
        Location origin = map.at(1, 1);

        MelonCrop crop = new MelonCrop(
                new FixedRandom());

        origin.setGround(crop);

        // Every surrounding tile is Dirt.
        advanceTurns(map, 20);

        assertSame(crop, origin.getGround());
        assertEquals(20, crop.getAge());

        for (Location adjacent : origin.getNearbyLocations(1)) {
            assertInstanceOf(Dirt.class, adjacent.getGround());
        }
    }

    @Test
    void matureMelonRetainsWateringAndHarvestProperties() {
        MelonCrop crop = new MelonCrop(new FixedRandom());

        // Existing Assignment 2 functionality remains intact.
        assertEquals(5, crop.harvestStaminaCost());
        assertEquals(1, crop.waterStaminaCost());
        assertEquals(0, crop.waterHealAmount());

        assertSame(crop, crop.wateredResult());
    }
}
