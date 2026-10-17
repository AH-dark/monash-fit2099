package game.grounds.crops;

import game.behaviours.GrowBehaviour;
import game.behaviours.SpreadBehaviour;

import java.util.Random;

/**
 * A strawberry sprout that can grow into a mature crop
 * or spread new strawberry seedlings.
 *
 * Growth has higher priority than spreading.
 */
public class StrawberrySprout extends YoungPlant {

    /**
     * Creates a strawberry sprout with a random source.
     */
    public StrawberrySprout() {
        this(new Random());
    }

    /**
     * Creates a strawberry sprout with an injectable random source.
     *
     * @param random source for growth and spreading
     */
    public StrawberrySprout(Random random) {
        super('v', "Strawberry sprout", random);

        // Priority 1: 50% chance to grow every 10 turns.
        addBehaviour(1, new GrowBehaviour(
                10,
                50,
                StrawberryCrop::new
        ));

        // Priority 2: Spread a seedling every 5 turns.
        addBehaviour(2, new SpreadBehaviour(
                5,
                100,
                StrawberrySeedling::new
        ));
    }
}
