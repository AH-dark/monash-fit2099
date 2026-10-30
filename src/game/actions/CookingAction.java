package game.actions;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.recipes.Recipe;

public class CookingAction extends Action {

    private final Recipe recipe;

    public CookingAction(Recipe recipe) {
        this.recipe = recipe;
    }


    @Override
    public String execute(Actor actor, GameMap map) {
        return recipe.cook(actor, map);
    }

    @Override
    public String menuDescription(Actor actor) {
        return actor + " cooks " + recipe.getName();
    }
}
