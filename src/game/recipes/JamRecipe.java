package game.recipes;

import edu.monash.fit2099.engine.positions.Location;
import game.capabilities.GroundAbility;
import game.capabilities.Ingredient;
import game.capabilities.IngredientCategory;
import game.grounds.Soil;
import game.items.produce.Dish;
import game.items.produce.Jam;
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
        super("Jam", IngredientCategory.FRUIT);
    }

    /**
     * Creates the Jam dish produced by this recipe
     *
     * @param ingredients the fruits used to make the Jam
     * @return a new Jam dish
     */
    @Override
    protected Dish cookDish(List<Ingredient> ingredients) {
        return new Jam(ingredients.size());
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
