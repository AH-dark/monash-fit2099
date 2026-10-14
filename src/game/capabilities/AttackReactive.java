package game.capabilities;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;

/**
 * A contract for actors that react whenever they are attacked.
 */
public interface AttackReactive {

    /**
     * Performs this actor's reaction to being attacked.
     *
     * @param attacker the actor performing the attack
     * @param map the map where the attack occurs
     * @param targetLocation the location of the attacked actor
     * @return a description of the reaction
     */
    String reactToAttack(Actor attacker, GameMap map, Location targetLocation);
}
