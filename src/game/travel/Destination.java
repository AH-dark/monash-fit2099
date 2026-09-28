package game.travel;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.Location;

/**
 * A strategy that decides where a travelling actor ends up.
 *
 * <p>The destination is resolved at the moment of travel rather than when it is
 * configured, so that a destination may depend on the actor, on where they set off
 * from, or on chance.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by:
 */
public interface Destination {
    /**
     * Works out where the actor should arrive.
     *
     * @param actor the travelling actor
     * @param origin the location the actor is setting off from
     * @return the arrival location, or null when no suitable location exists
     */
    Location resolve(Actor actor, Location origin);

    /**
     * Describes this destination for the game menu.
     *
     * @return a short human-readable description
     */
    String describe();
}
