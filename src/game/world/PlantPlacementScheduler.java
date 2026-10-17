package game.world;

import edu.monash.fit2099.engine.positions.Location;
import game.grounds.crops.Plant;

/**
 * Defines a service for checking and scheduling plant placement.
 *
 * Plant behaviours can depend on this abstraction without
 * knowing how the map manages its turn updates.
 */
public interface PlantPlacementScheduler {

    /**
     * Checks whether a plant can be placed at a location.
     *
     * @param location the destination
     * @return true if the location is available for planting
     */
    boolean canPlantAt(Location location);

    /**
     * Schedules a plant and runs a callback only if placement succeeds.
     *
     * @param location the destination
     * @param plant the plant to place
     * @param onPlaced action to run after successful placement
     * @return true if the location was reserved
     */
    boolean schedulePlant(Location location, Plant plant, Runnable onPlaced);

    /**
     * Schedules a plant without a completion callback.
     *
     * @param location the destination
     * @param plant the plant to place
     * @return true if the location was reserved
     */
    default boolean schedulePlant(Location location, Plant plant) {
        return schedulePlant(location, plant, () -> {});
    }

}
