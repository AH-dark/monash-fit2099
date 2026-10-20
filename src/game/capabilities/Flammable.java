package game.capabilities;

import edu.monash.fit2099.engine.positions.Location;

/**
 * A ground that catches fire and burns away when flames reach it.
 */
public interface Flammable {

    /**
     * Sets this ground alight.
     *
     * @param location the tile this ground is on
     * @return a description of the fire
     */
    String ignite(Location location);
}
