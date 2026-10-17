
package game.world;

import edu.monash.fit2099.engine.displays.Display;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.grounds.Dirt;
import game.grounds.Soil;
import game.grounds.crops.*;
import game.items.produce.RawStrawberry;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for autonomous plants in the playable farm.
 */
class FarmPlantIntegrationTest {

    /**
     * Exposes the maps created by the real game world.
     */
    private static class InspectableWorld extends StackQueueValleyWorld {

        InspectableWorld() {
            super(new Display());
        }

        List<GameMap> maps() {
            return gameMaps;
        }
    }

    /**
     * Provides predictable random rolls and location choices.
     */
    private static class FixedRandom extends Random {

        @Override
        public int nextInt(int bound) {
            return 0;
        }
    }

    /**
     * Creates the actual farm used during gameplay.
     */
    private PlantingGameMap createFarm() throws Exception {
        InspectableWorld world = new InspectableWorld();
        world.initialise();

        return assertInstanceOf(
                PlantingGameMap.class,
                world.maps().get(0)
        );
    }

    /**
     * Advances the farm by a specified number of turns.
     */
    private void advanceTurns(PlantingGameMap farm, int turns) {
        for (int i = 0; i < turns; i++) {
            farm.tick();
        }
    }

    @Test
    void farmInitiallyContainsEveryRequiredPlantStage()
            throws Exception {

        PlantingGameMap farm = createFarm();

        // Existing mature crops remain in their original positions.
        assertInstanceOf(
                StrawberryCrop.class, farm.at(4, 1).getGround());
        assertInstanceOf(
                CauliflowerCrop.class, farm.at(2, 1).getGround());
        assertInstanceOf(
                MelonCrop.class, farm.at(1, 2).getGround());
        assertInstanceOf(
                TomatoCrop.class, farm.at(7, 0).getGround());
        assertInstanceOf(
                ParsnipCrop.class, farm.at(2, 0).getGround());

        // New young stages are present from the beginning.
        assertInstanceOf(
                StrawberrySeedling.class, farm.at(6, 1).getGround());
        assertInstanceOf(
                StrawberrySprout.class, farm.at(5, 2).getGround());
        assertInstanceOf(
                CauliflowerSprout.class, farm.at(2, 2).getGround());
        assertInstanceOf(
                MelonSprout.class, farm.at(4, 3).getGround());

        // Every plant begins at age zero.
        for (int x : farm.getXRange()) {
            for (int y : farm.getYRange()) {
                if (farm.at(x, y).getGround() instanceof Plant plant) {
                    assertEquals(0, plant.getAge());
                }
            }
        }
    }

    @Test
    void onlySoilIsAvailableForNewPlantPlacement()
            throws Exception {

        PlantingGameMap farm = createFarm();

        // A free Soil tile can receive a new plant.
        Location soil = farm.at(5, 1);

        assertInstanceOf(Soil.class, soil.getGround());
        assertTrue(farm.canPlantAt(soil));

        // Dirt cannot receive a spreading plant.
        Location dirt = farm.at(4, 4);

        assertInstanceOf(Dirt.class, dirt.getGround());
        assertFalse(farm.canPlantAt(dirt));

        // Existing plants cannot be overwritten by spreading.
        Location occupied = farm.at(5, 2);

        assertInstanceOf(StrawberrySprout.class,
                occupied.getGround());

        assertFalse(farm.canPlantAt(occupied));
    }

    @Test
    void strawberrySproutSpreadsOnTheActualFarm()
            throws Exception {

        PlantingGameMap farm = createFarm();
        Location origin = farm.at(5, 2);

        // Select the first currently available Soil neighbour.
        Location destination = origin.getNearbyLocations(1)
                .stream()
                .filter(farm::canPlantAt)
                .findFirst()
                .orElseThrow();

        // Inject predictable randomness into the starting sprout.
        StrawberrySprout sprout =
                new StrawberrySprout(new FixedRandom());

        origin.setGround(sprout);

        advanceTurns(farm, 4);

        assertInstanceOf(Soil.class, destination.getGround());
        assertEquals(4, sprout.getAge());

        advanceTurns(farm, 1);

        StrawberrySeedling offspring = assertInstanceOf(
                StrawberrySeedling.class,
                destination.getGround());

        assertEquals(0, offspring.getAge());
        assertEquals(5, sprout.getAge());

        // The offspring begins ageing on the following turn.
        advanceTurns(farm, 1);

        assertEquals(1, offspring.getAge());
    }

    @Test
    void strawberryCropProducesOnTheActualFarm()
            throws Exception {

        PlantingGameMap farm = createFarm();
        Location origin = farm.at(4, 1);

        StrawberryCrop crop = assertInstanceOf(
                StrawberryCrop.class,
                origin.getGround());

        List<Location> nearby = origin.getNearbyLocations(1);

        long before = countStrawberries(nearby);

        advanceTurns(farm, 4);

        assertEquals(before, countStrawberries(nearby));

        advanceTurns(farm, 1);

        // A mature Strawberry Crop creates one raw strawberry.
        assertEquals(before + 1, countStrawberries(nearby));
        assertEquals(5, crop.getAge());
    }

    /**
     * Counts raw strawberries on a collection of locations.
     */
    private long countStrawberries(List<Location> locations) {
        return locations.stream()
                .flatMap(location -> location.getItems().stream())
                .filter(RawStrawberry.class::isInstance)
                .count();
    }

    @Test
    void farmCannotSchedulePlantingInTheMines() throws Exception {
        InspectableWorld world = new InspectableWorld();
        world.initialise();

        PlantingGameMap farm = assertInstanceOf(
                PlantingGameMap.class, world.maps().get(0));

        GameMap mines = world.maps().get(1);

        assertFalse(mines instanceof PlantingGameMap);

        Location mineDestination = mines.at(4, 0);
        mineDestination.setGround(new Soil());

        // Soil alone is insufficient: it must belong to the farm map.
        assertFalse(farm.canPlantAt(mineDestination));

        assertFalse(farm.schedulePlant(
                mineDestination, new StrawberrySeedling()));

        assertInstanceOf(Soil.class, mineDestination.getGround());
    }

    @Test
    void everyInitialPlantAgesExactlyOnceOnFirstFarmTurn()
            throws Exception {

        PlantingGameMap farm = createFarm();
        List<Plant> initialPlants = new ArrayList<>();

        for (int x : farm.getXRange()) {
            for (int y : farm.getYRange()) {
                if (farm.at(x, y).getGround() instanceof Plant plant) {
                    initialPlants.add(plant);
                    assertEquals(0, plant.getAge());
                }
            }
        }

        assertTrue(initialPlants.size() >= 9);

        farm.tick();

        // No original plant should skip a turn or age twice.
        for (Plant plant : initialPlants) {
            assertEquals(1, plant.getAge());
        }
    }

    @Test
    void everyInitiallySpreadingPlantHasAdjacentSoil()
            throws Exception {

        PlantingGameMap farm = createFarm();
        int spreadingPlants = 0;

        for (int x : farm.getXRange()) {
            for (int y : farm.getYRange()) {
                Location origin = farm.at(x, y);
                Object ground = origin.getGround();

                boolean canSpread =
                        ground instanceof StrawberrySprout
                                || ground instanceof MelonSprout
                                || ground instanceof MelonCrop
                                || ground instanceof TomatoCrop;

                if (!canSpread) {
                    continue;
                }

                spreadingPlants++;

                boolean hasAvailableSoil = origin
                        .getNearbyLocations(1)
                        .stream()
                        .anyMatch(farm::canPlantAt);

                assertTrue(hasAvailableSoil,
                        "No available Soil beside " + origin);
            }
        }

        // Three Tomato Crops, one Strawberry Sprout,
        // one Melon Sprout and one mature Melon Crop.
        assertEquals(6, spreadingPlants);
    }
}
