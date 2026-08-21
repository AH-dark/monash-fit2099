package game.actors;

import java.util.Random;

/**
 * A cow that wanders around the farm.
 * Created by:
 *
 * @author AH-dark
 * Modified by:
 */
public class Cow extends Animal {
    protected final Random random;

    /**
     * Constructor using a new random number generator.
     */
    public Cow() {
        this(new Random());
    }

    /**
     * Constructor using an injectable random number generator.
     *
     * @param random the random number generator reserved for feed effects
     */
    public Cow(Random random) {
        super("Cow", 'C', 20);
        this.random = random;
    }
}
