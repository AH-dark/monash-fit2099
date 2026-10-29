package game.grounds.facilities;

import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.Ground;
import edu.monash.fit2099.engine.positions.Location;
import game.actions.CookingAction;
import game.recipes.HarvestFeastRecipe;
import game.recipes.JamRecipe;
import game.recipes.OmeletteRecipe;
import game.recipes.Recipe;

import java.util.List;

public class CookingStation extends Ground {
    private final List<Recipe> recipes;

    /**
     * Constructor.CookingStation
     */
    public CookingStation() {
        super('K', "Cooking Station");
        recipes = List.of( new JamRecipe(),
                new OmeletteRecipe(),
                new HarvestFeastRecipe()
        );
    }
    @Override
    public boolean canActorEnter(Actor actor) {
        return false;
    }

    @Override
    public ActionList allowableActions( Actor actor, Location location, String direction) {
        ActionList actions = new ActionList();
        if (!direction.isEmpty()) {
            for (Recipe recipe : recipes) {
                actions.add(new CookingAction(recipe, location, direction);
            }
        }
        return actions;
    }
}
