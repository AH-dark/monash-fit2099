package game.coatings;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.GameMap;

/**
 * A coating that deals additional electrical damage to the target
 * on every attack attempt.
 */
public class ChargedCoating implements Coating {

    private static final int EXTRA_DAMAGE = 30;

    /** Creates a coating that adds electrical damage to each attack attempt. */
    public ChargedCoating() {
    }

    /**
     * Deals additional damage to the targeted actor.
     *
     * @param attacker the actor performing the attack
     * @param target the actor targeted by the attack
     * @param map the map where the attack occurs
     * @return a description of the coating effect
     */
    @Override
    public String applyOnAttack(Actor attacker, Actor target, GameMap map) {
        target.hurt(EXTRA_DAMAGE);

        return target + " is shocked by the charged coating for "
                + EXTRA_DAMAGE + " damage.";
    }
}
