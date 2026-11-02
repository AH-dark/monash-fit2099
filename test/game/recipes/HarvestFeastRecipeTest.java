package game.recipes;

import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import edu.monash.fit2099.engine.statistics.StatisticOperations;
import game.actions.CookingAction;
import game.items.produce.Egg;
import game.items.produce.HarvestFeast;
import game.items.produce.RawMelon;
import game.items.produce.RawParsnip;
import game.support.FixedRandom;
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

    /**
     * Verifies a successful Harvest Feast cook through CookingAction still
     * consumes the ingredients and produces both the carried dish and the
     * bonus dish when all adjacent tiles are occupied by actors
     *
     * @throws Exception if test setup fails
     */
    @Test
    void cookingSucceedsAndCreatesBothDishesWhenAllNeighboursOccupied() throws Exception {
        GameMap map = TestMaps.dirtMap(5, 5);
        Location station = map.at(2, 2);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(1, 1));
        for (Location nearby : station.getNearbyLocations(1)) {
            if (!nearby.containsAnActor()) {
                map.addActor(new TestFarmer(20), nearby);
            }
        }
        for (Location nearby : station.getNearbyLocations(1)) {
            assertTrue(nearby.containsAnActor(), "setup expects every neighbour occupied");
        }
        for (int i = 0; i < 5; i++) {
            farmer.getInventory().add(new RawMelon(new FixedRandom(99)));
            farmer.getInventory().add(new RawParsnip());
            farmer.getInventory().add(new Egg(new FixedRandom(99)));
        }
        HarvestFeastRecipe recipe = new HarvestFeastRecipe(new FixedRandom(0));
        CookingAction cookingAction = new CookingAction(recipe, station);

        cookingAction.execute(farmer, map);
        assertEquals(1, farmer.getInventory().getItems().size());
        assertInstanceOf(HarvestFeast.class, farmer.getInventory().getItems().get(0));
        int bonusFeasts = 0;
        for (Location nearby : station.getNearbyLocations(1)) {
            for (Item item : nearby.getItems()) {
                if (item instanceof HarvestFeast) {
                    bonusFeasts++;
                }
            }
        }
        assertEquals(1, bonusFeasts, "bonus feast should still drop despite occupied neighbours");
    }
}
