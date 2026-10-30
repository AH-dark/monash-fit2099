package game.grounds.wards;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.Ground;
import edu.monash.fit2099.engine.positions.Location;
import game.areas.AreaShape;
import game.areas.CrossArea;
import game.events.EventKind;
import game.events.HazardWard;
import game.statuses.Burning;

import java.util.List;

/**
 * A path paved with stone from the mines.
 *
 * <p>Weeds cannot take root along its row and column. Because stone does not burn,
 * the path also stops fire from spreading through weeds, and anyone who stands on
 * the cool stones stops burning.
 */
public class StonePath extends Ground implements HazardWard {
    /**
     * How far the path keeps weeds away along its row and column.
     */
    public static final int RADIUS = 2;

    private final AreaShape coverage = new CrossArea(RADIUS);

    /**
     * Creates a stone path.
     */
    public StonePath() {
        super('=', "Stone path");
    }

    /**
     * Puts out every burn on the actor standing on the path.
     *
     * @param location the tile the path is on
     */
    @Override
    public void tick(Location location) {
        Actor occupant = location.getActor();
        if (occupant == null) {
            return;
        }
        List<Burning> burns = occupant.statusesOf(Burning.class);
        for (Burning burn : burns) {
            occupant.removeStatus(burn);
        }
    }

    @Override
    public boolean counters(EventKind kind) {
        return kind == EventKind.WEEDS;
    }

    @Override
    public AreaShape coverage() {
        return coverage;
    }

    /**
     * Stops weeds from sprouting on a covered tile.
     *
     * @param kind the kind of event being intercepted
     * @param post the tile the path is on
     * @param target the tile the weeds were aimed at
     * @return a description of the blocked weeds
     */
    @Override
    public String intercept(EventKind kind, Location post, Location target) {
        return "Weeds cannot take root at " + target + " beside the Stone path at " + post + ".";
    }
}
