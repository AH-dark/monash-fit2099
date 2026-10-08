package game.statuses;

import edu.monash.fit2099.engine.actors.Actor;

/**
 * A status that heals its holder by 1 HP every turn for a fixed number of turns,
 * representing the effect of eating a fresh strawberry.
 *
 * @author Teresa Hung
 * @version 1.1
 * @since 2026-10-03
 */
public class Healing extends TimedStatus {
    private static final int HEAL_PER_TURN = 1;

    /**
     * Creates a healing status that lasts for the given number of turns.
     *
     * @param duration the number of turns the status stays active
     */
    public Healing(int duration) {
        super(duration);
    }

    /**
     * Heals the holder by 1 HP.
     *
     * @param victim the actor holding this status
     */
    @Override
    protected void applyEffect(Actor victim) {
        victim.heal(HEAL_PER_TURN);
    }

    /**
     * Returns the name of this status.
     *
     * @return the string "Healing"
     */
    @Override
    public String toString() {
        return "Healing";
    }
}
