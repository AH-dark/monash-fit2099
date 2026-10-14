package game.coatings;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.GameMap;

/**
 * Represents an effect applied by a coated weapon on every attack attempt.
 */
public interface Coating {

    /**
     * Applies this coating's effect.
     * This method is called for every attack attempt, including attacks that miss.
     *
     * @param attacker the actor performing the attack
     * @param target the actor targeted by the attack
     * @param map the map where the attack occurs
     * @return a description of the coating effect
     */
    String applyOnAttack(Actor attacker, Actor target, GameMap map);
}
