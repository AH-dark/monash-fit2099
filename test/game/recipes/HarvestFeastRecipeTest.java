package game.recipes;

import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.statistics.StatisticOperations;
import game.items.produce.Egg;
import game.items.produce.HarvestFeast;
import game.items.produce.RawMelon;
import game.items.produce.RawParsnip;
import game.support.TestFarmer;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for HarvestFeastRecipe
 * Verifies HarvestFeast can only be cooked when it meets requirement
 *
 * @author Teresa Hung
 * @version 1.0
 * @since 2026-10-31
 */
class HarvestFeastRecipeTest{
    /**
     * Verifies that Harvest Feast cannot be cooked without enough ingredients
     *
     * @throws Exception if test setup fails
     */
    @Test
    void harvestFeastWithoutEnoughIngredients() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(1, 1));
        HarvestFeastRecipe recipe = new HarvestFeastRecipe();
        farmer.getInventory().add(new RawMelon());
        farmer.getInventory().add(new RawParsnip());
        farmer.getInventory().add(new Egg());
        assertFalse(recipe.canCook(farmer));
    }

    /**
     * Verifies that Harvest Feast can be cooked with exactly the required ingredients
     *
     * @throws Exception if test setup fails
     */
    @Test
    void harvestFeastWithEnoughIngredients() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(1, 1));
        HarvestFeastRecipe recipe = new HarvestFeastRecipe();
        farmer.getInventory().add(new RawMelon());
        farmer.getInventory().add(new RawMelon());
        farmer.getInventory().add(new RawMelon());
        farmer.getInventory().add(new RawMelon());
        farmer.getInventory().add(new RawMelon());
        farmer.getInventory().add(new RawParsnip());
        farmer.getInventory().add(new RawParsnip());
        farmer.getInventory().add(new RawParsnip());
        farmer.getInventory().add(new RawParsnip());
        farmer.getInventory().add(new RawParsnip());
        farmer.getInventory().add(new Egg());
        farmer.getInventory().add(new Egg());
        farmer.getInventory().add(new Egg());
        farmer.getInventory().add(new Egg());
        farmer.getInventory().add(new Egg());
        assertTrue(recipe.canCook(farmer));
    }

    /**
     * Verifies that Harvest Feast selects exactly fifteen ingredients when cooked
     *
     * @throws Exception if test setup fails
     */
    @Test
    void harvestFeastChoosesCorrectAmount() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(1, 1));
        HarvestFeastRecipe recipe = new HarvestFeastRecipe();
        farmer.getInventory().add(new RawMelon());
        farmer.getInventory().add(new RawMelon());
        farmer.getInventory().add(new RawMelon());
        farmer.getInventory().add(new RawMelon());
        farmer.getInventory().add(new RawMelon());
        farmer.getInventory().add(new RawMelon());
        farmer.getInventory().add(new RawMelon());
        farmer.getInventory().add(new RawMelon());
        farmer.getInventory().add(new RawParsnip());
        farmer.getInventory().add(new RawParsnip());
        farmer.getInventory().add(new RawParsnip());
        farmer.getInventory().add(new RawParsnip());
        farmer.getInventory().add(new RawParsnip());
        farmer.getInventory().add(new RawParsnip());
        farmer.getInventory().add(new RawParsnip());
        farmer.getInventory().add(new RawParsnip());
        farmer.getInventory().add(new Egg());
        farmer.getInventory().add(new Egg());
        farmer.getInventory().add(new Egg());
        farmer.getInventory().add(new Egg());
        farmer.getInventory().add(new Egg());
        assertEquals( 15, recipe.chooseIngredients(farmer).size());
    }
}
