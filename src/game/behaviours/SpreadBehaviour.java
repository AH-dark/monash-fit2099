package game.behaviours;

import edu.monash.fit2099.engine.positions.Location;
import game.grounds.crops.Plant;
import game.world.PlantPlacementScheduler;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import java.util.function.Supplier;

/**
 * A reusable behaviour that creates a new plant on a random
 * adjacent plantable location.
 *
 * Plant placement is scheduled through an abstraction so that
 * newborn plants do not age during their creation turn.
 */
public class SpreadBehaviour implements PlantBehaviour {

    private final int interval;
    private final int successChance;
    private final Supplier<? extends Plant> offspringFactory;

    /**
     * Creates a spreading behaviour.
     *
     * @param interval number of turns between spreading attempts
     * @param successChance percentage chance of spreading
     * @param offspringFactory factory for creating offspring
     */
    public SpreadBehaviour(int interval, int successChance,
            Supplier<? extends Plant> offspringFactory) {
        if (interval <= 0) {
            throw new IllegalArgumentException("Interval must be positive");
        }
        if (successChance < 0 || successChance > 100) {
            throw new IllegalArgumentException(
                    "Success chance must be between 0 and 100");
        }

        this.interval = interval;
        this.successChance = successChance;
        this.offspringFactory = Objects.requireNonNull(offspringFactory);
    }

    /**
     * Attempts to spread the plant at its scheduled age.
     *
     * @param location the parent plant's location
     * @param age the parent plant's current age
     * @param random source for probability and location selection
     * @return a description if spreading is scheduled successfully,
     * otherwise empty
     */
    @Override
    public Optional<PlantBehaviourResult> attempt(
            Location location, int age, Random random) {
        if (age <= 0 || age % interval != 0) {
            return Optional.empty();
        }

        if (!(location.map() instanceof PlantPlacementScheduler scheduler)) {
            return Optional.empty();
        }

        List<Location> available = location.getNearbyLocations(1).stream()
                .filter(scheduler::canPlantAt)
                .toList();

        if (available.isEmpty()) {
            return Optional.empty();
        }

        if (random.nextInt(100) >= successChance) {
            return Optional.empty();
        }

        Location destination = available.get(random.nextInt(available.size()));
        Plant offspring = Objects.requireNonNull(offspringFactory.get());

        String message = location.getGround() + " at " + location
                + " spreads, and a " + offspring
                + " takes root at " + destination + ".";

        if (!scheduler.schedulePlant(destination, offspring,
                () -> System.out.println(message))) {
            return Optional.empty();
        }

        return Optional.of(PlantBehaviourResult.deferred());
    }
}
