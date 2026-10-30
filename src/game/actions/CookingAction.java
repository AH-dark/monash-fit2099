package game.actions;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.items.produce.Dish;
import game.recipes.Recipe;

/**
 * Action that allows actor to cook a recipe at the cooking station
 *
 * @author Teresa Hung
 * @version 1.0
 * @since 2026-10-29
 */
public class CookingAction extends Action {
    /**
     * Location of the cooking station
     */
    private final Location location;
    /**
     * Recipe associated with cooking station
     */
    private final Recipe recipe;

    /**
     * Constructor.CookingAction
     *
     * @param recipe the recipe to be used
     * @param location the location of the cooking station
     */
    public CookingAction(Recipe recipe, Location location) {
        this.recipe = recipe;
        this.location = location;
    }

    /**
     * Cooks the recipe when the farmer has enough ingredients
     * If not enough ingredients, cooking fails
     *
     * @param actor the farmer performing the action
     * @param map the map containing the actor
     * @return the result of cooking
     */
    @Override
    public String execute(Actor actor, GameMap map) {
        if (!recipe.canCook(actor)) {
            return "Cooking FAILED, missing ingredients";
        }
        Dish dish = recipe.cook(actor, map, location);
        actor.getInventory().add(dish);
        return actor + " cooks " + recipe.getName();
    }

    /**
     * Returns menu description for this cooking action
     *
     * @param actor The actor performing the action.
     * @return a menu description for cook action
     */
    @Override
    public String menuDescription(Actor actor) {
        return actor + " cooks " + recipe.getName();
    }
}
