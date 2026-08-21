package game.actors;

import java.util.Random;

/**
 * A chicken that wanders around the farm.
 * Created by:
 *
 * @author AH-dark
 * Modified by:
 */
public class Chicken extends Animal {
    protected final Random random;

    /**
     * Constructor using a new random number generator.
     */
    public Chicken() {
        this(new Random());
    }

    /**
     * Constructor using an injectable random number generator.
     *
     * @param random the random number generator reserved for feed effects
     */
    public Chicken(Random random) {
        super("Chicken", 'c', 10);
        this.random = random;
    }
}
