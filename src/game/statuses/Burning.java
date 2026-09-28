package game.statuses;

import edu.monash.fit2099.engine.actors.Actor;

/**
 * A burn that damages its victim every turn for a fixed number of turns.
 *
 * <p>The strength and the length of the burn are both supplied by whatever started
 * the fire, so the weak burn left by a teleportation circle and the fierce burn left
 * by an exploding geode are the same class with different numbers.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by:
 */
public class Burning extends TimedStatus {

    private final int damagePerTurn;

    /**
     * Constructor.
     *
     * @param damagePerTurn damage dealt to the victim each turn
     * @param duration how many turns the burn lasts
     */
    public Burning(int damagePerTurn, int duration) {
        super(duration);
        this.damagePerTurn = damagePerTurn;
    }

    /**
     * Burns the victim for this turn.
     *
     * @param victim the actor carrying this burn
     */
    @Override
    protected void applyEffect(Actor victim) {
        victim.hurt(damagePerTurn);
    }

    /**
     * Describes the burn.
     *
     * @return the name of this status
     */
    @Override
    public String toString() {
        return "Burning";
    }
}
