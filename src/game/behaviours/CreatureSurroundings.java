package game.behaviours;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.items.ItemAbility;
import edu.monash.fit2099.engine.positions.Location;
import game.capabilities.FireHazard;
import game.capabilities.FoodAbility;
import game.items.processing.ProcessedProduct;
import game.items.produce.Product;
import game.statuses.Charged;

import java.util.List;

/**
 * Observes nearby creatures, usable food and safe routes without changing the map.
 *
 * <p>Actors are sensed within two tiles using the engine's square neighbourhood.
 * Food is restricted to fresh, unprocessed produce: processing layers may require
 * farmer statistics and do not propagate the wrapped product's rotten flag.
 */
public class CreatureSurroundings {
    private final Actor creature;
    private final Location origin;
    private final List<Location> neighbours;

    /**
     * Takes a snapshot of the living actors within two tiles.
     *
     * @param creature the observing creature
     * @param origin the creature's current location
     */
    public CreatureSurroundings(Actor creature, Location origin) {
        this.creature = creature;
        this.origin = origin;
        this.neighbours = origin.getNearbyLocations(2).stream()
                .filter(tile -> tile.containsAnActor() && tile.getActor().isConscious())
                .toList();
    }

    /**
     * Checks whether a product is suitable for a creature without farmer statistics.
     *
     * @param item the item to inspect
     * @return true for portable, fresh, unprocessed produce
     */
    public static boolean isEdible(Item item) {
        return item.asCapability(Product.class).isPresent()
                && item.asCapability(ProcessedProduct.class).isEmpty()
                && item.hasAbility(ItemAbility.PORTABLE)
                && !item.hasAbility(FoodAbility.IS_ROTTEN);
    }

    /**
     * Checks occupancy, terrain and the current game's environmental hazards.
     *
     * @param actor the actor that would enter
     * @param tile the candidate destination
     * @return whether a safe move is currently possible
     */
    public static boolean canEnter(Actor actor, Location tile) {
        return tile.canActorEnter(actor) && isSafe(tile);
    }

    /**
     * Checks environmental safety independently of occupancy.
     *
     * @param tile the tile to inspect
     * @return false on fire or charged ground
     */
    public static boolean isSafe(Location tile) {
        return !hasFire(tile) && !tile.getGround().hasStatus(Charged.class);
    }

    /**
     * Detects active fire hazards through their shared capability.
     *
     * @param tile the tile to inspect
     * @return whether at least one fire remains
     */
    private static boolean hasFire(Location tile) {
        return tile.getItems().stream()
                .anyMatch(item -> item.asCapability(FireHazard.class)
                        .map(FireHazard::isActive).orElse(false));
    }

    /**
     * Measures distance on a map with eight-direction movement.
     *
     * @param first the first tile
     * @param second the second tile on the same map
     * @return the Chebyshev distance
     */
    public static int distance(Location first, Location second) {
        return Math.max(Math.abs(first.x() - second.x()), Math.abs(first.y() - second.y()));
    }

    /**
     * Returns the living actors sensed within two tiles, excluding the observer.
     *
     * @return the locations of the nearby living actors, excluding the observer
     */
    public List<Location> neighbours() {
        return neighbours;
    }

    /**
     * Narrows the sensed actors down to those exactly one tile away.
     *
     * @return the locations of living actors at most one tile away
     */
    public List<Location> adjacentActors() {
        return neighbours.stream().filter(tile -> distance(origin, tile) == 1).toList();
    }

    /**
     * Counts the safe, unoccupied tiles the observer could step onto right now.
     *
     * @return the number of safe, unoccupied exits beside the observer
     */
    public long safeExitCount() {
        return origin.getExits().stream()
                .filter(exit -> canEnter(creature, exit.getDestination())).count();
    }

    /**
     * Checks whether enough nearby edible produce is reachable to be worth foraging.
     *
     * @return whether at least two different safe adjacent tiles hold edible produce
     */
    public boolean hasFoodPatches() {
        return origin.getNearbyLocations(1).stream()
                .filter(tile -> canEnter(creature, tile))
                .filter(tile -> tile.getItems().stream().anyMatch(CreatureSurroundings::isEdible))
                .count() >= 2;
    }

    /**
     * Checks whether the observer's health has fallen to a dangerously low fraction.
     *
     * @return whether the observer has at most one third of its maximum health
     */
    public boolean isWounded() {
        return creature.getStatistic(ActorStatistics.HEALTH)
                <= creature.getMaximumStatistic(ActorStatistics.HEALTH) / 3;
    }

    /**
     * Tests whether a threatened creature can both disarm a neighbour and escape.
     *
     * @return true when crowded or wounded, with an exit and a droppable nearby item
     */
    public boolean canDisarmAndRetreat() {
        return (isWounded() || neighbours.size() >= 3) && safeExitCount() > 0
                && adjacentActors().stream().anyMatch(tile -> {
            Actor holder = tile.getActor();
            return holder.getInventory().getItems().stream()
                    .anyMatch(item -> item.getDropAction(holder) != null);
        });
    }

    /**
     * Finds occupied neighbouring tiles where a warning fire could be placed.
     *
     * @return adjacent occupied tiles on which a warning fire can be placed
     */
    public List<Location> ignitionTargets() {
        return adjacentActors().stream()
                .filter(tile -> tile.getGround().canActorEnter(creature))
                .filter(tile -> !hasFire(tile)).toList();
    }
}
