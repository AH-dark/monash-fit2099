package game.recipes;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.Location;
import game.capabilities.GroundAbility;
import game.capabilities.IngredientCategory;
import game.grounds.Soil;
import game.items.produce.CookableProduct;
import game.items.produce.Dish;
import game.items.produce.Jam;
import java.util.ArrayList;
import java.util.List;

/**
 * Recipe for cooking Jam
 * Use all amount of fruits in inventory, when cooked, make nearby tiles Soil
 *
 * @author Teresa Hung
 * @version 1.0
 * @since 2026-10-29
 */
public class JamRecipe extends UseAllRecipe{

    /**
     * Constructor.Jam
     * Creates a Jam recipe
     */
    public JamRecipe(){
        super("Jam");
    }

    /**
     * Checks whether actor has at lease one fruit category item
     *
     * @param actor the actor attempting to cook
     * @return true if at least one fruit is available, otherwise false
     */
    @Override
    public boolean canCook(Actor actor) {
        for (CookableProduct ingredient : getIngredients(actor)) {
            if (ingredient.getCategory() == IngredientCategory.FRUIT) {
                return true;
            }
        }
        return false;
    }

    /**
     * Creates the Jam dish produced by this recipe
     *
     * @param ingredients the fruits used to make the Jam
     * @return a new Jam dish
     */
    @Override
    protected Dish cookDish(List<CookableProduct> ingredients) {
        return new Jam(ingredients.size());

    }

    /**
     * Choose all fruit ingredients from actor's inventory
     *
     * @param actor the actor cooking the recipe
     * @return list containing every fruit ingredient available for jam
     */
    @Override
    public List<CookableProduct> chooseIngredients(Actor actor) {
        List<CookableProduct> jamFruits = new ArrayList<>();

        for (CookableProduct ingredient : getIngredients(actor)) {
            if (ingredient.getCategory() == IngredientCategory.FRUIT) {
                jamFruits.add(ingredient);
            }
        }
        return jamFruits;
    }

    /**
     * Enriches adjacent tiles, convert dirt to Soil
     *
     * @param location location of the cookingStation
     */
    @Override
    protected void applyCookEffect(Location location) {
        for (Location l : location.getNearbyLocations(1)){
            if (l.getGround().hasAbility(GroundAbility.ENRICHABLE)){
                l.setGround(new Soil());
            }
        }
    }
}
