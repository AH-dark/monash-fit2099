package game.actions;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.items.produce.Dish;
import game.recipes.Recipe;

public class CookingAction extends Action {
    private  Location location;
    private final Recipe recipe;

    public CookingAction(Recipe recipe, Location location) {
        this.recipe = recipe;
        this.location = location;
    }


    @Override
    public String execute(Actor actor, GameMap map) {
        if (!recipe.canCook(actor)) {
            return "Cooking FAILED, missing ingredients";
        }
        Dish dish = recipe.cook(actor, map, location);
        actor.getInventory().add(dish);
        return actor + " cooks " + recipe.getName();
    }

    @Override
    public String menuDescription(Actor actor) {
        return actor + " cooks " + recipe.getName();
    }
}
