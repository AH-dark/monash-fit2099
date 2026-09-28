package game.travel;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.Location;

/**
 * Something that happens to a travelling actor on top of the journey itself.
 *
 * <p>Keeping the side effect separate from the choice of destination means the two
 * can be mixed freely: a ladder pairs a fixed destination with a risk of falling, a
 * teleportation circle pairs one with setting the ground alight, and a new mechanism
 * can reuse either piece without touching the other.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by:
 */
public interface TravelEffect {

    /**
     * Applies this effect once the actor has arrived.
     *
     * @param actor the travelling actor
     * @param origin where the actor set off from
     * @param destination where the actor arrived
     * @return a description of what happened, or an empty string when nothing did
     */
    String apply(Actor actor, Location origin, Location destination);
}
