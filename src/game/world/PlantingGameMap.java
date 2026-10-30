package game.world;

import edu.monash.fit2099.engine.GameEngineException;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.GroundCreator;
import edu.monash.fit2099.engine.positions.Location;
import game.capabilities.PlantableGround;
import game.grounds.crops.Plant;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * A game map that supports deferred plant placement.
 *
 * New plants are placed after the map finishes its turn,
 * ensuring that they remain at age zero during their birth turn.
 */
public class PlantingGameMap extends GameMap
        implements PlantPlacementScheduler {

    /**
     * Stores a pending plant and the action to perform
     * after successful placement.
     *
     * @param plant the plant waiting to be placed
     * @param onPlaced callback executed after successful placement
     */
    private record PendingPlacement(Plant plant, Runnable onPlaced) {
    }

    private final Map<Location, PendingPlacement> pendingPlants =
            new LinkedHashMap<>();

    /**
     * Creates a game map that supports scheduled planting.
     *
     * @param name the map name
     * @param groundCreator the ground factory
     * @param lines the map layout
     * @throws GameEngineException if map creation fails
     */
    public PlantingGameMap(String name,
            GroundCreator groundCreator,
            List<String> lines)
            throws GameEngineException {
        super(name, groundCreator, lines);
    }

    /**
     * Checks whether a location is suitable and not reserved.
     *
     * @param location the destination
     * @return true if a plant can be placed there
     */
    @Override
    public boolean canPlantAt(Location location) {
        return hasPlantableGround(location)
                && !pendingPlants.containsKey(location);
    }

    /**
     * Checks whether a location currently contains plantable ground.
     *
     * @param location the location to check
     * @return true if planting is supported at this location
     */
    private boolean hasPlantableGround(Location location) {
        return location != null
                && location.map() == this
                && location.getGroundAs(PlantableGround.class) != null;
    }

    /**
     * Reserves a planting location until the end of the turn.
     *
     * The completion callback is only executed if the plant
     * is successfully placed on suitable ground.
     *
     * @param location the destination
     * @param plant the plant to place
     * @param onPlaced action to run after successful placement
     * @return true if the reservation succeeds
     */
    @Override
    public boolean schedulePlant(Location location,
            Plant plant,
            Runnable onPlaced) {
        Objects.requireNonNull(plant);
        Objects.requireNonNull(onPlaced);

        if (!canPlantAt(location)) {
            return false;
        }

        pendingPlants.put(
                location,
                new PendingPlacement(plant, onPlaced)
        );

        return true;
    }

    /**
     * Advances the map and then places all reserved plants
     * whose destinations remain plantable.
     *
     * Completion callbacks run only after successful placement.
     * Cancelled placements do not trigger their callbacks.
     */
    @Override
    public void tick() {
        super.tick();

        List<Runnable> completedPlacements = new ArrayList<>();

        for (Map.Entry<Location, PendingPlacement> entry
                : pendingPlants.entrySet()) {

            Location destination = entry.getKey();
            PendingPlacement placement = entry.getValue();

            if (hasPlantableGround(destination)) {
                destination.setGround(placement.plant());
                completedPlacements.add(placement.onPlaced());
            }
        }

        pendingPlants.clear();

        for (Runnable onPlaced : completedPlacements) {
            onPlaced.run();
        }
    }
}

