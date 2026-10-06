package game.capabilities;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Ground;
import edu.monash.fit2099.engine.positions.Location;

/**
 * A capability for ground that can be watered.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by: Teresa Hung
 */
public interface Waterable {
    /**
     * Creates the ground produced by watering.
     *
     * @return the watered ground
     */
    Ground wateredResult();

    /**
     * Gets the stamina cost of watering this ground.
     *
     * @return the stamina the actor must spend to water this ground
     */
    int waterStaminaCost();

    /**
     * Gets the amount of health restored to the actor when they water this ground.
     *
     * @return the health restored to the actor (0 if watering does not heal)
     */
    int waterHealAmount();

    /**
     * Applies extra effect caused by an actor watering this ground,
     * such as changing the actor's statistics or the surrounding ground.
     * This is called by the water action
     *
     * @param actor the actor watering the ground
     * @param location the location of the ground being watered
     * @return a message describing the extra effect, or an empty string if there is none
     */
    String wateredBy(Actor actor, Location location);

}
