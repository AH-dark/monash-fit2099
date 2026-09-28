package game.capabilities;

import edu.monash.fit2099.engine.actors.Actor;

/**
 * A capability for products that can be consumed by an actor.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by:
 */
public interface Consumable {
    /**
     * Applies this consumable's effect to an actor.
     *
     * @param actor the actor consuming the product
     * @return the consumption success text
     */
    String consume(Actor actor);
}
