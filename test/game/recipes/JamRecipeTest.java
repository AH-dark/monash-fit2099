package game.recipes;

import edu.monash.fit2099.engine.positions.GameMap;
import game.items.produce.RawMelon;
import game.support.TestFarmer;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for JamRecipe
 * Verifies Jam can only be cooked when it meets requirement
 *
 * @author Teresa Hung
 * @version 1.0
 * @since 2026-10-31
 */
class JamRecipeTest {
    /**
     * Verifies that Jam can't be cooked with no fruit
     * @throws Exception if test fails
     */
    @Test
    void jamWithoutFruit() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(1, 1));
        JamRecipe recipe = new JamRecipe();
        assertFalse(recipe.canCook(farmer));
    }

    /**
     * Verifies that Jam can be cooked with only one fruit
     * @throws Exception if test fails
     */
    @Test
    void jamWithOnlyOneFruit() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(1, 1));
        farmer.getInventory().add(new RawMelon());
        JamRecipe recipe = new JamRecipe();
        assertTrue(recipe.canCook(farmer));
    }

    /**
     * Verifies that Jam can be cooked with more than one fruit
     * @throws Exception if test fails
     */
    @Test
    void jamWithMoreThanOneFruit() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(1, 1));
        farmer.getInventory().add(new RawMelon());
        farmer.getInventory().add(new RawMelon());
        farmer.getInventory().add(new RawMelon());
        farmer.getInventory().add(new RawMelon());
        JamRecipe recipe = new JamRecipe();
        assertTrue(recipe.canCook(farmer));
    }

    /**
     * Verifies that JamRecipe takes all fruit ingredients in inventory
     * @throws Exception if test fails
     */
    @Test
    void jamSelectAllFruitInInventory() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(1, 1));
        farmer.getInventory().add(new RawMelon());
        farmer.getInventory().add(new RawMelon());
        farmer.getInventory().add(new RawMelon());
        farmer.getInventory().add(new RawMelon());
        farmer.getInventory().add(new RawMelon());
        JamRecipe recipe = new JamRecipe();
        assertEquals(5, recipe.chooseIngredients(farmer).size());
    }
}
