package game.capabilities;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Ground;
import edu.monash.fit2099.engine.positions.Location;

/**
 * A capability for ground that can be watered.
 * Created by:
 *
 * @author AH-dark
 * Modified by:
 */
public interface Waterable {
    /**
     * Creates the ground produced by watering.
     *
     * @return the watered ground
     */
    Ground wateredResult();

    int waterStaminaCost();

    int waterHealAmount();

    String wateredBy(Actor actor, Location location);

}
