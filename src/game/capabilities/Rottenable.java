package game.capabilities;

import edu.monash.fit2099.engine.actors.Actor;

/**
 * A capability for item that can be rotten.
 *
 * @author Teresa Hung
 * @version 1.0
 * @since 2026-10-03
 */
public interface Rottenable {
    /**
     * Applies the effect of the item being rotten to an actor,
     * Adding a Rotting status when the actor consumes it
     *
     * @param actor the actor affected by the rotten item
     */
    void rottenEffect(Actor actor);
}
