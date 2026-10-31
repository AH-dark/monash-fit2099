package game.recipes;

/**
 * Recipes that requires all of ingredients from specified categories
 * UseAllRecipes don't define their ingredient requirements
 * Example: Jam recipe
 *
 * @author Teresa Hung
 * @version 1.0
 * @since 2026-10-29
 */
public abstract class UseAllRecipe extends Recipe {
    /**
     * Constructor.UseAllRecipe
     * @param name the name of recipe
     */
    protected UseAllRecipe(String name){
        super(name);
    }
}
