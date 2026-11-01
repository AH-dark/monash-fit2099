package game.recipes;

import edu.monash.fit2099.engine.positions.Location;
import game.capabilities.Ingredient;
import game.capabilities.IngredientCategory;
import game.items.Fire;
import game.items.produce.Dish;
import game.items.produce.Omelette;

import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Recipe for cooking Omelette
 * Require 1 Vegetable and 1 animal product, when cooked,
 * 30%chance of starting a fire on a random tile
 *
 * @author Teresa Hung
 * @version 1.0
 * @since 2026-10-29
 */
public class OmeletteRecipe extends FixedRecipe{
    /**
     * Random number to determine the chances
     */
    private final Random random;

    /**
     * Constructor.Omelette
     * Creates a omelette recipe with its requirements
     */
    public OmeletteRecipe() {
        this(new Random());
    }

    /**
     * Creates an omelette recipe with an injectable source for its chance events
     *
     * @param random the source deciding whether a fire starts and where
     */
    public OmeletteRecipe(Random random) {
        super("Omelette", Map.of(
                IngredientCategory.VEGETABLE, 1,
                IngredientCategory.ANIMAL_PRODUCT, 1
        ));
        this.random = random;
    }

    /**
     * Creates the Omelette dish produced by this recipe
     *
     * @param ingredients the ingredients used to make the omelette
     * @return a new Omelette dish
     */
    @Override
    protected Dish cookDish(List<Ingredient> ingredients) {
        return new Omelette();
    }

    /**
     * 30% chance to start a fire at a adjacent tile
     * The fire lasts for 2 turns, 5 damage for 3 turn
     *
     * @param location location of the cookingStation
     */
    @Override
    protected void applyCookEffect(Location location) {
        if (random.nextInt(100) < 30) {
            List<Location> nearby = location.getNearbyLocations(1);
            if (!nearby.isEmpty()) {
                Location firelocation = nearby.get(random.nextInt(nearby.size()));
                firelocation.addItem(new Fire(2, 5, 3));
            }
        }
    }
}
