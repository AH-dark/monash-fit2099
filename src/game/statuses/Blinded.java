package game.statuses;

import edu.monash.fit2099.engine.actors.Actor;

/**
 * A status that stops a hostile creature from attacking for a few turns.
 *
 * <p>A Blinded creature cannot attack even when a Farmer is adjacent, but it is
 * not otherwise incapacitated: it still wanders like any other hostile creature
 * while the blindness lasts (see {@link game.behaviours.AttackBehaviour}).
 */
public class Blinded extends TimedStatus {

    /**
     * Constructor for Blinded Status.
     *
     * @param duration how many turns this status lasts for
     */
    protected Blinded(int duration) {
        super(duration);
    }

    /**
     * Blinds an actor, replacing any blindness it already has so it lasts the full
     * duration again instead of stacking.
     *
     * @param actor the actor to blind
     * @param duration how many turns the blindness lasts
     */
    public static void applyTo(Actor actor, int duration) {
        for (Blinded existing : actor.statusesOf(Blinded.class)) {
            actor.removeStatus(existing);
        }
        actor.addStatus(new Blinded(duration));
    }

    /**
     * Blindness has no per-turn effect; its presence is what matters.
     *
     * @param victim the blinded actor
     */
    @Override
    protected void applyEffect(Actor victim) {
        // Blindness is enforced by checking this status in actor behaviors.
    }

    /**
     * Returns the status name.
     *
     * @return "Blinded"
     */
    @Override
    public String toString() {
        return "Blinded";
    }
}
