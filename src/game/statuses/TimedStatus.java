package game.statuses;

import edu.monash.fit2099.engine.GameEntity;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.capabilities.Status;
import edu.monash.fit2099.engine.positions.Location;

/**
 * A status that affects an actor for a fixed number of turns and then wears off.
 *
 * <p>Counting the turns down and retiring the status once the time is up is the same
 * for every such effect, so it is written once here. Subclasses only supply what
 * happens to the victim on each of those turns.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by:
 */
public abstract class TimedStatus implements Status {

    private final int duration;
    private int remainingTurns;

    /**
     * Constructor.
     *
     * @param duration how many turns this status lasts for
     */
    protected TimedStatus(int duration) {
        this.duration = duration;
        this.remainingTurns = duration;
    }

    /**
     * Applies this status' effect to its victim for one turn.
     *
     * @param victim the actor carrying this status
     */
    protected abstract void applyEffect(Actor victim);

    /**
     * Applies the effect for this turn and counts one turn off the clock.
     *
     * <p>Time passes whether or not there is anyone to affect, so the countdown runs
     * even when the status is attached to something that is not an actor.
     *
     * @param currEntity the entity carrying this status
     * @param location the location of that entity
     */
    @Override
    public void tickStatus(GameEntity currEntity, Location location) {
        if (remainingTurns <= 0) {
            return;
        }
        Actor victim = currEntity.asCapability(Actor.class).orElse(null);
        if (victim != null) {
            applyEffect(victim);
        }
        remainingTurns--;
    }

    /**
     * Reports whether this status still has turns left to run.
     *
     * @return true while turns remain
     */
    @Override
    public boolean isStatusActive() {
        return remainingTurns > 0;
    }

    /**
     * Restarts the countdown, as happens when the source of the effect is reapplied.
     */
    public void refresh() {
        this.remainingTurns = duration;
    }

    /**
     * Returns how many turns this status still has to run.
     *
     * @return the remaining turns
     */
    public int remainingTurns() {
        return remainingTurns;
    }

    /**
     * Returns the full length of this status.
     *
     * @return the duration in turns
     */
    protected int duration() {
        return duration;
    }

    /**
     * Sets the remaining turns, for use by subclasses and this base class only.
     *
     * @param remainingTurns the new remaining turn count
     */
    protected void setRemainingTurns(int remainingTurns) {
        this.remainingTurns = remainingTurns;
    }
}
