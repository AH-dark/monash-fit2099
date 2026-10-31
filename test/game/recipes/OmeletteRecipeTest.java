package game.recipes;

import edu.monash.fit2099.engine.positions.GameMap;
import game.items.produce.Egg;
import game.items.produce.RawParsnip;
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
}
