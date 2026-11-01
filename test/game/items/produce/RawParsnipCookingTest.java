package game.items.produce;

import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Ground;
import edu.monash.fit2099.engine.positions.Location;
import game.capabilities.PlantableGround;
import game.grounds.Soil;
import game.grounds.crops.ParsnipCrop;
import game.grounds.facilities.CookingStation;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit tests for RawParsnip when used in cooking.
 * Verifies RawParsnip applies its ingredient effect correctly.
 *
 * @author Teresa Hung
 * @version 1.0
 * @since 2026-10-31
 */
class RawParsnipCookingTest {

    /**
     * Verifies that RawParsnip plants a ParsnipCrop when there is soil
     *
     * @throws Exception if test fails
     */
    @Test
    void rawParsnipPlantsCrop() throws Exception {
        GameMap map = TestMaps.dirtMap(5, 5);
        map.at(2, 2).setGround(new CookingStation());
        map.at(2, 3).setGround(new Soil());
        RawParsnip parsnip = new RawParsnip();
        parsnip.applyIngredientEffect(map.at(2, 2));
        assertEquals(ParsnipCrop.class, map.at(2, 3).getGround().getClass());
    }

    /**
     * Verifies that RawParsnip plants exactly one ParsnipCrop when multiple there's multiple soil
     *
     * @throws Exception if test fails
     */
    @Test
    void rawParsnipPlantsOneCropOnly() throws Exception {
        GameMap map = TestMaps.dirtMap(5, 5);
        map.at(2, 2).setGround(new CookingStation());
        map.at(2, 3).setGround(new Soil());
        map.at(3, 2).setGround(new Soil());
        map.at(1, 2).setGround(new Soil());
        RawParsnip parsnip = new RawParsnip();
        parsnip.applyIngredientEffect(map.at(2, 2));
        int parsnips = 0;
        for (Location plantLocation : map.at(2, 2).getNearbyLocations(1)) {
            if (plantLocation.getGround().getClass().equals(ParsnipCrop.class)) {
                parsnips++;
            }
        }
        assertEquals(1, parsnips);
    }

    /**
     * Verifies that RawParsnip does not plant
     * a ParsnipCrop when no plantable tile exists.
     *
     * @throws Exception if test fails
     */
    @Test
    void rawParsnipWithoutPlantableTile() throws Exception {
        GameMap map = TestMaps.dirtMap(5, 5);
        map.at(2, 2).setGround(new CookingStation());
        RawParsnip parsnip = new RawParsnip();
        parsnip.applyIngredientEffect(map.at(2, 2));
        int parsnips = 0;
        for (Location plantLocation : map.at(2, 2).getNearbyLocations(1)) {
            if (plantLocation.getGround().getClass().equals(ParsnipCrop.class)) {
                parsnips++;
            }
        }
        assertEquals(0, parsnips);
    }

    /**
     * Verifies RawParsnip plants on a custom ground type that implements
     * PlantableGround directly, proving planting is driven by the capability
     * interface rather than a hardcoded Soil check
     *
     * @throws Exception if test fails
     */
    @Test
    void rawParsnipPlantsOnCustomPlantableGround() throws Exception {
        GameMap map = TestMaps.dirtMap(5, 5);
        map.at(2, 2).setGround(new CookingStation());
        map.at(2, 3).setGround(new CustomPlantableGround());
        RawParsnip parsnip = new RawParsnip();
        parsnip.applyIngredientEffect(map.at(2, 2));
        assertEquals(ParsnipCrop.class, map.at(2, 3).getGround().getClass());
    }

    /**
     * A minimal ground type that implements {@link PlantableGround} directly,
     * without being Soil, to prove the planting path accepts any
     * PlantableGround-capable terrain.
     */
    private static class CustomPlantableGround extends Ground implements PlantableGround {
        /**
         * Creates a custom plantable ground
         */
        CustomPlantableGround() {
            super('+', "Custom Plantable Ground");
        }
    }
}