package game.recipes;

import edu.monash.fit2099.engine.positions.Location;
import game.capabilities.IngredientCategory;
import game.items.produce.CookableProduct;
import game.items.produce.Dish;
import game.items.produce.HarvestFeast;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Recipe for cooking harvest feast
 * Require 5 of each category, when cooked, drops one more harvest feast on a random nearby tiles
 *
 * @author Teresa Hung
 * @version 1.0
 * @since 2026-10-29
 */
public class HarvestFeastRecipe extends FixedRecipe{

    /**
     * Constructor.HarvestFeastRecipe
     * Creates a Harvest Feast recipe with its ingredient requirements
     */
    public HarvestFeastRecipe() {
        super("Harvest Feast", Map.of(
                IngredientCategory.FRUIT, 5,
                IngredientCategory.VEGETABLE, 5,
                IngredientCategory.ANIMAL_PRODUCT, 5
        ));
    }

    /**
     * Creates the Harvest Feast produced by this recipe
     *
     * @param ingredients the ingredients used in the recipe
     * @return a new Harvest Feast dish
     */
    @Override
    protected Dish cookDish(List<CookableProduct> ingredients) {
        return new HarvestFeast();
    }

    /**
     * Drops an additional Harvest Feast on a random adjacent location
     * that does not contain an actor
     *
     * @param location the location of the cooking station
     */
    @Override
    protected void applyCookEffect(Location location) {
        List<Location> emptyLocations = new ArrayList<>();
        for (Location nearby : location.getNearbyLocations(1)) {
            if (!nearby.containsAnActor()) {
                emptyLocations.add(nearby);
            }
        }
        if (!emptyLocations.isEmpty()) {
            Random random = new Random();
            Location spawnPoint = emptyLocations.get(random.nextInt(emptyLocations.size()));
            spawnPoint.addItem(new HarvestFeast());
        }
    }
}
