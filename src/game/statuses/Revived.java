package game.statuses;

import edu.monash.fit2099.engine.actors.Actor;

public class Revived extends TimedStatus {
    /**
     * Constructor.
     *
     * @param duration how many turns this status lasts for
     */
    protected Revived(int duration) {
        super(duration);
    }

    /**
     * Applies this status' effect to its victim for one turn.
     *
     * @param victim the actor carrying this status
     */
    @Override
    protected void applyEffect(Actor victim) {

    }
}
