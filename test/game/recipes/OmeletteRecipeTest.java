package game.recipes;

import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.items.Fire;
import game.items.produce.Egg;
import game.items.produce.RawParsnip;
import game.support.FixedRandom;
import game.support.TestFarmer;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for OmeletteRecipe
 * Verifies omelette can only be cooked when it meets requirement
 *
 * @author Teresa Hung
 * @version 1.0
 * @since 2026-10-31
 */
class OmeletteRecipeTest {
    /**
     * Verifies that Omelette can't be cooked with no fruit
     * @throws Exception if test fails
     */
    @Test
    void omeletteWithoutIngredients() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(1, 1));
        OmeletteRecipe recipe = new OmeletteRecipe();
        assertFalse(recipe.canCook(farmer));
    }

    /**
     * Verifies that Omelette can't be cooked with only vegetables
     * @throws Exception if test fails
     */
    @Test
    void omeletteWithoutAnimalProduct() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(1, 1));
        farmer.getInventory().add(new RawParsnip());
        OmeletteRecipe recipe = new OmeletteRecipe();
        assertFalse(recipe.canCook(farmer));
    }

    /**
     * Verifies that Omelette can be cooked with more than one vegetable and animal product
     * @throws Exception if test fails
     */
    @Test
    void omeletteWithMoreThanRequiredIngredients() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(1, 1));
        farmer.getInventory().add(new RawParsnip());
        farmer.getInventory().add(new RawParsnip());
        farmer.getInventory().add(new Egg());
        farmer.getInventory().add(new Egg());
        OmeletteRecipe recipe = new OmeletteRecipe();
        assertTrue(recipe.canCook(farmer));
    }

    /**
     * Verifies applyCookEffect starts a Fire on the chosen nearby tile when
     * the chance roll lands below 30
     *
     * @throws Exception if test fails
     */
    @Test
    void applyCookEffectStartsFireBelowThreshold() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Location station = map.at(2, 2);
        OmeletteRecipe recipe = new OmeletteRecipe(new FixedRandom(29, 0));
        recipe.applyCookEffect(station);
        int fires = 0;
        for (Location nearby : station.getNearbyLocations(1)) {
            for (var item : nearby.getItems()) {
                if (item instanceof Fire) {
                    fires++;
                }
            }
        }
        assertEquals(1, fires);
    }

    /**
     * Verifies applyCookEffect starts no Fire when the chance roll lands at
     * or above the 30 threshold
     *
     * @throws Exception if test fails
     */
    @Test
    void applyCookEffectNoFireAtThreshold() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Location station = map.at(2, 2);
        OmeletteRecipe recipe = new OmeletteRecipe(new FixedRandom(30));
        recipe.applyCookEffect(station);
        int fires = 0;
        for (Location nearby : station.getNearbyLocations(1)) {
            for (var item : nearby.getItems()) {
                if (item instanceof Fire) {
                    fires++;
                }
            }
        }
        assertEquals(0, fires);
    }

    /**
     * Verifies applyCookEffect starts no Fire when the cooking station has no
     * nearby tiles to place one on
     *
     * @throws Exception if test fails
     */
    @Test
    void applyCookEffectNoFireWithNoNearbyTiles() throws Exception {
        GameMap map = TestMaps.dirtMap(1, 1);
        Location station = map.at(0, 0);
        assertTrue(station.getNearbyLocations(1).isEmpty());
        OmeletteRecipe recipe = new OmeletteRecipe(new FixedRandom(0));
        recipe.applyCookEffect(station);
        assertTrue(station.getItems().isEmpty());
    }

    /**
     * Verifies chooseIngredients selects exactly the required amount of each
     * category and does not reuse an already-chosen ingredient, even when
     * more than enough ingredients are available
     *
     * @throws Exception if test fails
     */
    @Test
    void chooseIngredientsSelectsExactlyRequiredAmount() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(1, 1));
        farmer.getInventory().add(new RawParsnip());
        farmer.getInventory().add(new RawParsnip());
        farmer.getInventory().add(new RawParsnip());
        farmer.getInventory().add(new Egg());
        farmer.getInventory().add(new Egg());
        farmer.getInventory().add(new Egg());
        OmeletteRecipe recipe = new OmeletteRecipe();
        assertEquals(2, recipe.chooseIngredients(farmer).size());
    }
}
