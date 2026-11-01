package game.actions;

import edu.monash.fit2099.engine.positions.GameMap;
import game.items.produce.RawMelon;
import game.recipes.JamRecipe;
import game.support.TestFarmer;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * Unit tests for CookingAction
 * Verifies CookingAction succeeds and fails correctly
 *
 * @author Teresa Hung
 * @version 1.0
 * @since 2026-10-31
 */
class CookingActionTest {
    /**
     * Verifies cooking fails when actor don't have required ingredients
     *
     * @throws Exception if test fails
     */
    @Test
    void cookingFailsWithoutIngredients() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(1, 1));
        CookingAction cookingAction = new CookingAction(new JamRecipe(), map.at(2,2));
        assertEquals("Cooking FAILED, missing ingredients", cookingAction.execute(farmer, map));
    }

    /**
     * Verifies cooking success when actor have required ingredients
     *
     * @throws Exception if test fails
     */
    @Test
    void cookingSuccessWithIngredients() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(1, 1));
        farmer.getInventory().add(new RawMelon());
        CookingAction cookingAction = new CookingAction(new JamRecipe(), map.at(2,2));
        assertEquals("Test Bob cooks Jam", cookingAction.execute(farmer, map));
    }
    /**
     * Verifies cooking success puts dish into inventory
     *
     * @throws Exception if test fails
     */
    @Test
    void cookingSuccessAddDishToInventory() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(1, 1));
        farmer.getInventory().add(new RawMelon());
        CookingAction cookingAction = new CookingAction(new JamRecipe(), map.at(2,2));
        cookingAction.execute(farmer, map);
        assertEquals(1, farmer.getInventory().getItems().size());
    }

    /**
     * Verifies cooking a Jam consumes fruit ingredient
     *
     * @throws Exception if test fails
     */
    @Test
    void cookingJamConsumesFruitIngredient() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(1, 1));
        RawMelon melon = new RawMelon();
        farmer.getInventory().add(melon);
        CookingAction cookingAction = new CookingAction(new JamRecipe(), map.at(2, 2));
        cookingAction.execute(farmer, map);
        assertFalse(farmer.getInventory().getItems().contains(melon), "RawMelon should be consumed during cooking");
    }

}
