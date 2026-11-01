package game.capabilities;

import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.Location;

/**
 * An item that exposes whether it currently presents a fire hazard.
 */
public interface FireHazard {
    /**
     * Checks whether the fire is still active.
     *
     * @return true while the item is dangerous to approach
     */
    boolean isActive();

    /**
     * Checks whether a location already carries an active fire hazard, so callers can
     * avoid stacking a second one on top of it.
     *
     * @param location the tile to check
     * @return true if an item there is a fire hazard and still active
     */
    static boolean isBurning(Location location) {
        for (Item item : location.getItems()) {
            FireHazard hazard = item.asCapability(FireHazard.class).orElse(null);
            if (hazard != null && hazard.isActive()) {
                return true;
            }
        }
        return false;
    }
}
