package game.recipes;

import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.actions.CookingAction;
import game.capabilities.Ingredient;
import game.capabilities.IngredientCategory;
import game.items.minerals.Stone;
import game.items.produce.Jam;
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

    /**
     * Verifies cooking through CookingAction removes the independent
     * ingredient from inventory and applies its effect, proving type-safe
     * removal works through the Ingredient capability alone
     *
     * @throws Exception if test fails
     */
    @Test
    void jamCooksIndependentIngredientRemovingItAndApplyingItsEffect() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(1, 1));
        IndependentFruitItem fruit = new IndependentFruitItem();
        farmer.getInventory().add(fruit);
        CookingAction cookingAction = new CookingAction(new JamRecipe(), map.at(2, 2));

        cookingAction.execute(farmer, map);

        assertInstanceOf(Jam.class, farmer.getInventory().getItems().get(0));
        assertInstanceOf(Stone.class, map.at(2, 2).getItems().get(0));
        assertFalse(farmer.getInventory().getItems().contains(fruit));
    }

    /**
     * A minimal fruit ingredient that implements {@link Ingredient} directly,
     * without extending a CookableProduct, to prove recipes accept any
     * Ingredient-capable item rather than a concrete item hierarchy.
     */
    private static class IndependentFruitItem extends Item implements Ingredient {
        /**
         * Creates an independent fruit ingredient
         */
        IndependentFruitItem() {
            super("Independent Fruit", 'i');
        }

        /**
         * Returns the fruit category for this ingredient
         *
         * @return the fruit ingredient category
         */
        @Override
        public IngredientCategory getCategory() {
            return IngredientCategory.FRUIT;
        }

        /**
         * Leaves a stone on the station as this custom ingredient's cooking effect.
         *
         * @param location the location of the cooking station
         */
        @Override
        public void applyIngredientEffect(Location location) {
            location.addItem(new Stone());
        }

        /**
         * Returns this item itself as its carried item
         *
         * @return this item
         */
        @Override
        public Item asItem() {
            return this;
        }
    }
}
