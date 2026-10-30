package game.grounds.crops;

import game.behaviours.GrowBehaviour;

import java.util.Random;

/**
 * A young strawberry seedling that can grow into a sprout.
 *
 * Every five turns, it has a 50% chance of growing.
 */
public class StrawberrySeedling extends YoungPlant {

    /**
     * Creates a strawberry seedling with a random source.
     */
    public StrawberrySeedling() {
        this(new Random());
    }

    /**
     * Creates a strawberry seedling with an injectable random source.
     *
     * @param random source for growth probability
     */
    public StrawberrySeedling(Random random) {
        super('\'', "Strawberry seedling", random);

        addBehaviour(1, new GrowBehaviour(
                5,
                50,
                StrawberrySprout::new
        ));
    }
}
