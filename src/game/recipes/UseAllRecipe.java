package game.recipes;

import edu.monash.fit2099.engine.actors.Actor;
import game.capabilities.Ingredient;
import game.capabilities.IngredientCategory;
import java.util.ArrayList;
import java.util.List;

/**
 * Recipes that requires all ingredients of a single specified category
 * UseAllRecipes can be cooked whenever at least one matching ingredient is
 * available, and consume every matching ingredient in the actor's inventory
 * Example: Jam recipe
 *
 * @author Teresa Hung
 * @version 1.0
 * @since 2026-10-29
 */
public abstract class UseAllRecipe extends Recipe {
    /**
     * Ingredient category this recipe consumes every instance of
     */
    private final IngredientCategory category;

    /**
     * Constructor.UseAllRecipe
     * @param name the name of recipe
     * @param category the ingredient category this recipe consumes every instance of
     */
    protected UseAllRecipe(String name, IngredientCategory category){
        super(name);
        this.category = category;
    }

    /**
     * Checks whether actor has at least one ingredient of this recipe's category
     *
     * @param actor the actor attempting to cook
     * @return true if at least one matching ingredient is available, otherwise false
     */
    @Override
    public boolean canCook(Actor actor) {
        return !chooseIngredients(actor).isEmpty();
    }

    /**
     * Chooses every ingredient of this recipe's category from actor's inventory
     *
     * @param actor the actor cooking the recipe
     * @return list containing every matching ingredient available
     */
    @Override
    public List<Ingredient> chooseIngredients(Actor actor) {
        List<Ingredient> chosen = new ArrayList<>();
        for (Ingredient ingredient : getIngredients(actor)) {
            if (ingredient.getCategory() == category) {
                chosen.add(ingredient);
            }
        }
        return chosen;
    }
}
