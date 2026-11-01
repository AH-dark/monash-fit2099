package game.events;

import edu.monash.fit2099.engine.positions.Location;
import game.areas.MapCells;

import java.util.Optional;

/**
 * Finds the ward, if any, that protects a tile from a kind of event.
 *
 * <p>Wards are read from the map every time, so a ward that is placed or destroyed
 * takes effect immediately and nothing has to keep a list of wards in sync.
 */
public class WardSurvey {

    /**
     * Creates a ward survey.
     */
    public WardSurvey() {
    }

    /**
     * Finds a ward on the target's map that counters the given kind of event and covers the target.
     *
     * @param kind the kind of event
     * @param target the tile the event is aimed at
     * @return the first such ward in row order, or empty if the tile is unprotected
     */
    public Optional<GuardPost> guardFor(EventKind kind, Location target) {
        for (Location post : MapCells.of(target.map())) {
            HazardWard ward = post.getGroundAs(HazardWard.class);
            if (ward != null && ward.counters(kind) && ward.coverage().covers(post, target)) {
                return Optional.of(new GuardPost(ward, post));
            }
        }
        return Optional.empty();
    }

    /**
     * Checks whether a tile is protected from a kind of event.
     *
     * @param kind the kind of event
     * @param target the tile to check
     * @return true if a ward counters that kind of event at the tile
     */
    public boolean isGuarded(EventKind kind, Location target) {
        return guardFor(kind, target).isPresent();
    }
}
