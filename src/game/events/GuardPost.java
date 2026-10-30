package game.events;

import edu.monash.fit2099.engine.positions.Location;

/**
 * A ward together with the tile it stands on.
 *
 * @param ward the ward
 * @param post the tile the ward stands on
 */
public record GuardPost(HazardWard ward, Location post) {

    /**
     * Lets the ward intercept an event aimed at a tile it covers.
     *
     * @param kind the kind of event
     * @param target the tile the event was aimed at
     * @return a description of what the ward did
     */
    public String intercept(EventKind kind, Location target) {
        return ward.intercept(kind, post, target);
    }
}
