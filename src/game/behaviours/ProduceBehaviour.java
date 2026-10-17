package game.behaviours;

import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.Location;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import java.util.function.Function;

/**
 * A reusable behaviour that periodically produces an item
 * on a randomly selected adjacent location.
 *
 * The item factory receives the plant's random source so
 * produce-specific random outcomes can be tested consistently.
 */
public class ProduceBehaviour implements PlantBehaviour {

    private final int interval;
    private final Function<Random, ? extends Item> itemFactory;

    /**
     * Creates an automatic produce behaviour.
     *
     * @param interval number of turns between production attempts
     * @param itemFactory creates the item to be produced
     */
    public ProduceBehaviour(int interval,
            Function<Random, ? extends Item> itemFactory) {
        if (interval <= 0) {
            throw new IllegalArgumentException(
                    "Production interval must be positive");
        }

        this.interval = interval;
        this.itemFactory = Objects.requireNonNull(itemFactory);
    }

    /**
     * Attempts production at the specified plant age.
     *
     * Production fails if the age is not a scheduled interval
     * or the plant has no adjacent locations.
     *
     * @param location the producing plant's location
     * @param age the plant's current age
     * @param random the plant's random source
     * @return a successful result with an immediate message,
     *         or empty if production cannot occur
     */
    @Override
    public Optional<PlantBehaviourResult> attempt(
            Location location, int age, Random random) {

        if (age <= 0 || age % interval != 0) {
            return Optional.empty();
        }

        List<Location> nearby = location.getNearbyLocations(1);

        if (nearby.isEmpty()) {
            return Optional.empty();
        }

        Location destination =
                nearby.get(random.nextInt(nearby.size()));

        Item item = Objects.requireNonNull(
                itemFactory.apply(random));

        destination.addItem(item);

        String message = location.getGround() + " at " + location
                + " produces " + item + " at " + destination + ".";

        return Optional.of(
                PlantBehaviourResult.immediate(message));
    }
}
