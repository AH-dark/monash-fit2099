package game.coatings;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.GameMap;
import game.statuses.Burning;

/**
 * A coating that causes the target to burn for three turns.
 */
public class FireCoating implements Coating {

    private static final int DAMAGE_PER_TURN = 5;
    private static final int DURATION = 3;

    /** Creates a coating that refreshes, rather than stacks, the target's burning. */
    public FireCoating() {
    }

    /**
     * Applies a burning effect to the attacked target.
     * Existing burning effects are refreshed rather than stacked.
     *
     * @param attacker the actor performing the attack
     * @param target the actor targeted by the attack
     * @param map the current game map
     * @return a description of the coating effect
     */
    @Override
    public String applyOnAttack(
            Actor attacker,
            Actor target,
            GameMap map
    ) {
        for (Burning existing : target.statusesOf(Burning.class)) {
            target.removeStatus(existing);
        }

        target.addStatus(
                new Burning(DAMAGE_PER_TURN, DURATION)
        );

        return target + " is set on fire.";
    }
}
