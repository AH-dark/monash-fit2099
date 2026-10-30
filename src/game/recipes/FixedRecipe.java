package game.recipes;

import edu.monash.fit2099.engine.actors.Actor;
import game.capabilities.IngredientCategory;
import game.items.produce.CookableProduct;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Recipes that requires fixed amount of ingredients from specified categories
 * Fixed recipes define their ingredient requirements using a mapping from
 * category
 * Example: Omelette and Harvest Feast recipes
 *
 * @author Teresa Hung
 * @version 1.0
 * @since 2026-10-29
 */
public abstract class FixedRecipe extends Recipe {
    //Private attribute
    /**
     * Required ingredients categories and amount needed for the recipe
     */
    private final Map<IngredientCategory, Integer> requirements;

    /**
     * Constructor.FixedRecipe
     *
     * @param name the name of the recipe
     * @param requirements the ingredient category requirements for this recipe
     */
    protected FixedRecipe(String name, Map<IngredientCategory, Integer> requirements) {
        super(name);
        this.requirements = requirements;
    }

    /**
     * Returns the ingredient requirements of this recipe
     *
     * @return a map containing the required ingredient categories and amount needed
     */
    public Map<IngredientCategory, Integer> getRequirements() {
        return requirements;
    }

    /**
     * Checks whether the actor have enough ingredients to cook this recipe
     *
     * @param actor the actor attempting to cook the recipe
     * @return true if the actor has all required ingredients, otherwise false
     */
    public boolean canCook(Actor actor) {
        List<CookableProduct> ingredients = getIngredients(actor);
        for (Map.Entry<IngredientCategory, Integer> entry : requirements.entrySet()) {
            int count = 0;
            for (CookableProduct ingredient : ingredients) {
                if (ingredient.getCategory() == entry.getKey()) {
                    count++;
                }
            }
            if (count < entry.getValue()) {
                return false;
            }
        }
        return true;
    }

    /**
     * Chooses the ingredients that will be consumed to cook
     * The returned ingredients satisfy the recipe requirements and no
     * ingredient will be chosen more than once
     *
     * @param actor the actor cooking the recipe
     * @return a list of ingredients chosen for the recipe
     */
    @Override
    public List<CookableProduct> chooseIngredients(Actor actor) {
        List<CookableProduct> availableIngredients = getIngredients(actor);
        List<CookableProduct> chosenIngredients = new ArrayList<>();
        for (Map.Entry<IngredientCategory, Integer> entry : requirements.entrySet()) {
            int amount = entry.getValue();
            for (CookableProduct ingredient : availableIngredients) {
                if (amount == 0) {
                    break;
                }
                if (ingredient.getCategory() == entry.getKey() && !chosenIngredients.contains(ingredient)) {
                    chosenIngredients.add(ingredient);
                    amount--;
                }
            }
        }
        return chosenIngredients;
    }
}
