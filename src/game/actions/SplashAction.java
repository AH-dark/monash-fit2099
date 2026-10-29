package game.actions;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.items.potions.Potion;

/**
 * Represents an action in which an actor throws a potion at a target tile.
 * The potion is removed from the actor's inventory and shatters on impact,
 * applying its effect and triggering nearby splash reactions.
 */
public class SplashAction extends Action {
    private final Potion potion;
    private final Location targetLocation;

    /**
     * Constructor for SplashAction.
     *
     * @param potion the potion to throw
     * @param targetLocation the tile to throw it at
     */
    public SplashAction(Potion potion, Location targetLocation) {
        this.potion = potion;
        this.targetLocation = targetLocation;
    }

    /**
     * Removes the potion from the thrower's inventory and applies splash effect at target location
     *
     * @param actor the actor throwing the potion
     * @param map   the map the actor is on
     * @return a description of everything the splash did
     */
    @Override
    public String execute(Actor actor, GameMap map) {
        actor.getInventory().remove(potion);
        return actor + " throws a " + potion + ". " + potion.splash(targetLocation, actor);
    }

    /**
     * Return a string that describes this throw in the menu.
     *
     * @param actor the actor who would throw the potion
     * @return the menu description for this splash action
     */
    @Override
    public String menuDescription(Actor actor) {
        return actor + " throws " + potion + " at " + targetLocation;
    }
}
