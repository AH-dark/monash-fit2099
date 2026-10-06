package game.support;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.Location;
import game.travel.TravelEffect;

/**
 * A travel effect that records whether it ran, and with which locations.
 *
 * <p>It exists so tests can prove not only that effects run after a successful
 * journey, but also that they are skipped entirely when the journey fails.
 */
public class RecordingTravelEffect implements TravelEffect {

    private boolean applied;
    private Location recordedOrigin;
    private Location recordedDestination;

    /**
     * Records the journey.
     *
     * @param actor the travelling actor
     * @param origin where the actor set off from
     * @param destination where the actor arrived
     * @return a fixed marker so callers can spot it in a result message
     */
    @Override
    public String apply(Actor actor, Location origin, Location destination) {
        this.applied = true;
        this.recordedOrigin = origin;
        this.recordedDestination = destination;
        return " [effect ran]";
    }

    /**
     * Reports whether this effect ran.
     *
     * @return true if it ran at least once
     */
    public boolean wasApplied() {
        return applied;
    }

    /**
     * Returns the origin this effect was given.
     *
     * @return the recorded origin, or null if it never ran
     */
    public Location recordedOrigin() {
        return recordedOrigin;
    }

    /**
     * Returns the destination this effect was given.
     *
     * @return the recorded destination, or null if it never ran
     */
    public Location recordedDestination() {
        return recordedDestination;
    }
}
