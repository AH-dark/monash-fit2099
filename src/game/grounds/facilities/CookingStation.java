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

/**
 * Cooking Station that lets nearby actors to cook recipes
 * Actors standing near the station can choose which recipe to cook
 *
 * @author Teresa Hung
 * @version 1.0
 * @since 2026-10-29
 */
public class CookingStation extends Ground {
    /**
     * Recipes available for cooking at the station
     */
    private final List<Recipe> recipes;

    /**
     * Constructor.CookingStation
     *  With all available recipes
     */
    public CookingStation() {
        super('K', "Cooking Station");
        recipes = List.of( new JamRecipe(),
                new OmeletteRecipe(),
                new HarvestFeastRecipe()
        );
    }

    /**
     * Prevents actor from entering the cooking station
     *
     * @param actor the Actor trying to enter
     * @return false, as actors can't be on the same tile
     */
    @Override
    public boolean canActorEnter(Actor actor) {
        return false;
    }

    /**
     * Returns available cooking actions for actors in adjacent tiles
     *
     * @param actor the Actor choosing available recipes to cook
     * @param location the location of cooking station
     * @param direction the direction of the station from the Actor
     * @return cooking actions for all recipes
     */
    @Override
    public ActionList allowableActions( Actor actor, Location location, String direction) {
        ActionList actions = new ActionList();
        if (!direction.isEmpty()) {
            for (Recipe recipe : recipes) {
                actions.add(new CookingAction(recipe, location));
            }
        }
        return actions;
    }
}
