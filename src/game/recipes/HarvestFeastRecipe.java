package game.recipes;

import edu.monash.fit2099.engine.positions.Location;
import game.capabilities.Ingredient;
import game.capabilities.IngredientCategory;
import game.items.produce.Dish;
import game.items.produce.HarvestFeast;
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
     * Random number source used to pick the bonus feast's drop location
     */
    private final Random random;

    /**
     * Constructor.HarvestFeastRecipe
     * Creates a Harvest Feast recipe with its ingredient requirements
     */
    public HarvestFeastRecipe() {
        this(new Random());
    }

    /**
     * Creates a Harvest Feast recipe with an injectable source for its bonus drop location
     *
     * @param random the source deciding where the bonus feast drops
     */
    public HarvestFeastRecipe(Random random) {
        super("Harvest Feast", Map.of(
                IngredientCategory.FRUIT, 5,
                IngredientCategory.VEGETABLE, 5,
                IngredientCategory.ANIMAL_PRODUCT, 5
        ));
        this.random = random;
    }

    /**
     * Creates the Harvest Feast produced by this recipe
     *
     * @param ingredients the ingredients used in the recipe
     * @return a new Harvest Feast dish
     */
    @Override
    protected Dish cookDish(List<Ingredient> ingredients) {
        return new HarvestFeast();
    }

    /**
     * Drops an additional Harvest Feast on a random adjacent location
     *
     * @param location the location of the cooking station
     */
    @Override
    protected void applyCookEffect(Location location) {
        List<Location> nearby = location.getNearbyLocations(1);
        if (!nearby.isEmpty()) {
            Location spawnPoint = nearby.get(random.nextInt(nearby.size()));
            spawnPoint.addItem(new HarvestFeast());
        }
    }
}
