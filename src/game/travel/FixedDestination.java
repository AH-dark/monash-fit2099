package game.travel;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.Location;

/**
 * A destination that always sends the traveller to one location chosen in advance.
 *
 * <p>The location may sit on a different map from the one the actor is leaving, which
 * is how ladders and teleportation circles carry the farmer between the farm and the
 * mines.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by:
 */
public class FixedDestination implements Destination {

    private final Location target;
    private final String description;

    /**
     * Constructor describing the destination by its coordinates and map.
     *
     * @param target where the traveller arrives
     */
    public FixedDestination(Location target) {
        this(target, null);
    }

    /**
     * Constructor with a description of the traveller's own choosing.
     *
     * @param target where the traveller arrives
     * @param description how the destination is named in the menu
     */
    public FixedDestination(Location target, String description) {
        this.target = target;
        this.description = description;
    }

    /**
     * Returns the fixed target, regardless of who is travelling or from where.
     *
     * @param actor the travelling actor
     * @param origin the location the actor is setting off from
     * @return the target location
     */
    @Override
    public Location resolve(Actor actor, Location origin) {
        return target;
    }

    /**
     * Describes this destination for the game menu.
     *
     * @return the chosen description, or the target's coordinates and map
     */
    @Override
    public String describe() {
        return description != null ? description : target.toString();
    }
}
