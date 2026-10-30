package game.behaviours;

import edu.monash.fit2099.engine.positions.Ground;
import edu.monash.fit2099.engine.positions.Location;
import game.grounds.crops.Plant;

import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import java.util.function.Supplier;

/**
 * A reusable behaviour that grows a plant into its next stage.
 *
 * Growth is attempted only at the configured age interval
 * and succeeds according to the configured probability.
 */
public class GrowBehaviour implements PlantBehaviour {

    private final int interval;
    private final int successChance;
    private final Supplier<? extends Plant> nextStageFactory;

    /**
     * Constructs a growth behaviour.
     *
     * @param interval number of turns between growth attempts
     * @param successChance percentage chance of successful growth
     * @param nextStageFactory creates the next stage of the plant
     */
    public GrowBehaviour(int interval, int successChance,
            Supplier<? extends Plant> nextStageFactory) {
        if (interval <= 0) {
            throw new IllegalArgumentException("Interval must be positive");
        }
        if (successChance < 0 || successChance > 100) {
            throw new IllegalArgumentException(
                    "Success chance must be between 0 and 100");
        }

        this.interval = interval;
        this.successChance = successChance;
        this.nextStageFactory = Objects.requireNonNull(nextStageFactory);
    }

    /**
     * Attempts to grow the plant into its next stage.
     *
     * @param location the current plant location
     * @param age the current plant age
     * @param random source for the probability check
     * @return a success message, or empty if growth does not occur
     */
    @Override
    public Optional<PlantBehaviourResult> attempt(
            Location location, int age, Random random) {
        if (age <= 0 || age % interval != 0) {
            return Optional.empty();
        }

        if (random.nextInt(100) >= successChance) {
            return Optional.empty();
        }
        return Optional.of(grow(location));
    }

    /**
     * Advances exactly one stage without checking age or rolling for success.
     *
     * @param location the plant's current location
     * @return the stage transition and its message
     */
    public PlantBehaviourResult grow(Location location) {

        Ground previousStage = location.getGround();
        Plant nextStage = Objects.requireNonNull(nextStageFactory.get());

        location.setGround(nextStage);

        return PlantBehaviourResult.immediate(
                previousStage + " at " + location
                        + " grows into " + nextStage + "."
        );
    }
}

