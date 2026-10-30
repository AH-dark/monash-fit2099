package game.capabilities;

import edu.monash.fit2099.engine.positions.Location;
import game.behaviours.PlantBehaviourResult;

import java.util.Optional;

/**
 * A capability advertising that a ground can be advanced to its next
 * growth stage independently of its natural ageing schedule.
 */
public interface Growable {

    /**
     * Advances this ground by exactly one growth stage, bypassing the
     * usual age and probability checks.
     *
     * @param location the ground's current location
     * @return the stage transition and its message, or empty if the
     *         ground is no longer at the given location
     */
    Optional<PlantBehaviourResult> advanceGrowth(Location location);
}
