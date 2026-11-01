package game.events;

import edu.monash.fit2099.engine.positions.Location;
import game.areas.AreaShape;

/**
 * A structure that protects the tiles around it from certain kinds of farm event.
 *
 * <p>When an event aims at a tile this ward covers, the ward intercepts it and
 * applies its own effect instead of the event's.
 */
public interface HazardWard {

    /**
     * Checks whether this ward protects against an event of the given kind.
     *
     * @param kind the kind of event
     * @return true if this ward intercepts events of that kind
     */
    boolean counters(EventKind kind);

    /**
     * Returns the area this ward protects, centred on the ward's own tile.
     *
     * @return the coverage shape
     */
    AreaShape coverage();

    /**
     * Intercepts an event aimed at a covered tile.
     *
     * @param kind the kind of event being intercepted
     * @param post the tile the ward stands on
     * @param target the tile the event was aimed at
     * @return a description of what the ward did
     */
    String intercept(EventKind kind, Location post, Location target);

    /**
     * Marks that this ward turned at least one target away during a single event,
     * called once per event after every target it intercepted that event has been
     * resolved, regardless of how many targets that was.
     *
     * <p>Most wards do not wear out and simply keep their default of doing nothing.
     * A ward with limited durability uses this, rather than {@link #intercept}, to
     * spend it once per event instead of once per target.
     *
     * @param post the tile this ward stands on
     * @return a description of any extra effect from wearing, such as collapsing
     *         once worn out, or null if nothing further happened
     */
    default String wear(Location post) {
        return null;
    }
}
