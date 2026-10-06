package game.capabilities;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.Location;

/**
 * A capability for animals that can be fed by an actor.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by:
 */
public interface Feedable {
    /**
     * Applies this animal's feed effect and returns its message fragment.
     *
     * @param farmer the actor feeding the animal
     * @param animalLocation the location of the animal
     * @return the feed effect's message fragment
     */
    String applyFeedEffect(Actor farmer, Location animalLocation);
}
