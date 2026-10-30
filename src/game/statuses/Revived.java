package game.statuses;

import edu.monash.fit2099.engine.GameEntity;
import edu.monash.fit2099.engine.actors.Actor;

/**
 * A crop that is Revived produces only fresh (never rotten) produce for a few turns.
 *
 * The status is placed on a crop, which is ground rather than an actor, so it only
 * counts down; the crop checks for it when deciding whether its produce is rotten.
 */
public class Revived extends TimedStatus {

    /**
     * Constructor for Revived Status.
     *
     * @param duration how many turns the crop stays revived
     */
    public Revived(int duration) {
        super(duration);
    }

    /**
     * Revives a crop (or anything else), replacing any revival it already has so it
     * lasts the full duration again instead of stacking.
     *
     * @param entity   the crop to revive
     * @param duration how many turns the revival lasts
     */
    public static void applyTo(GameEntity entity, int duration) {
        for (Revived existing : entity.statusesOf(Revived.class)) {
            entity.removeStatus(existing);
        }
        entity.addStatus(new Revived(duration));
    }

    /**
     * Revival has no per-turn effect; its presence is what matters.
     *
     * @param victim the actor holding the status (never the case for a crop)
     */
    @Override
    protected void applyEffect(Actor victim) {
        // nothing happens each turn
    }

    /**
     * Returns the status name.
     * @return "Revived"
     */
    @Override
    public String toString() {
        return "Revived";
    }
}
