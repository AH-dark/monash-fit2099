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

public class JamRecipe extends UseAllRecipe{
    public JamRecipe(){
        super("Jam");
    }

    @Override
    public boolean canCook(Actor actor) {
        for (CookableProduct ingredient : getIngredients(actor)) {
            if (ingredient.getCategory() == IngredientCategory.FRUIT) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected Dish cookDish(List<CookableProduct> ingredients) {
        return new Jam(ingredients.size());

    }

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

    @Override
    protected void applyCookEffect(Location location) {
        for (Location l : location.getNearbyLocations(1)){
            if (l.getGround().hasAbility(GroundAbility.ENRICHABLE)){
                l.setGround(new Soil());
            }
        }
    }
}
