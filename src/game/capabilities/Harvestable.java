package game.capabilities;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.Location;

/**
 * A contract for grounds that can be harvested by an actor.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by: Teresa Hung
 */
public interface Harvestable {
    /**
     * Reports whether this ground is ready for harvesting.
     *
     * @return true when its harvesting prerequisites are satisfied
     */
    default boolean canHarvest() {
        return true;
    }

    /**
     * Returns the stamina required to harvest this ground.
     *
     * @return the stamina cost
     */
    int harvestStaminaCost();

    /**
     * Harvests this ground and applies its yield and effects.
     *
     * @param actor the actor harvesting the ground
     * @param location the location containing this ground
     * @return the harvest result text
     */
    String harvest(Actor actor, Location location);
}
