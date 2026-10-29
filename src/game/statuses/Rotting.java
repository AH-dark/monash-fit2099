package game.statuses;

import edu.monash.fit2099.engine.actors.Actor;

/**
 * A poison status that deals 1 damage to its holder every turn for a fixed number
 * of turns, representing the effect of eating a rotten strawberry.
 *
 * @author Teresa Hung
 * @version 1.1
 * @since 2026-10-03
 */
public class Rotting extends TimedStatus {
    private static final int DAMAGE_PER_TURN = 1;

    /**
     * Creates a rotting status that lasts for the given number of turns.
     *
     * @param duration the number of turns the status stays active
     */
    public Rotting(int duration) {
        super(duration);
    }

    /**
     * Applies Rotting to an actor, replacing any Rotting it already has so it lasts
     * the full duration again instead of stacking.
     *
     * @param actor    the actor to infect
     * @param duration how many turns the Rotting lasts
     */
    public static void applyTo(Actor actor, int duration) {
        for (Rotting existing : actor.statusesOf(Rotting.class)) {
            actor.removeStatus(existing);
        }
        actor.addStatus(new Rotting(duration));
    }

    /**
     * Damages the holder by 1 HP.
     *
     * @param victim the actor holding this status
     */
    @Override
    protected void applyEffect(Actor victim) {
        victim.hurt(DAMAGE_PER_TURN);
    }

    /**
     * Returns the name of this status.
     *
     * @return the string "Rotting"
     */
    @Override
    public String toString() {
        return "Rotting";
    }
}
