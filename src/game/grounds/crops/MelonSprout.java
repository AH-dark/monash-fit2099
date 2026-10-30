package game.grounds.crops;

import game.behaviours.GrowBehaviour;
import game.behaviours.SpreadBehaviour;

import java.util.Random;

/**
 * A young melon sprout that can grow into a mature melon crop
 * or spread new melon sprouts onto adjacent plantable ground.
 *
 * Growth has higher priority than spreading.
 */
public class MelonSprout extends YoungPlant {

    /**
     * Creates a melon sprout with a new random source.
     */
    public MelonSprout() {
        this(new Random());
    }

    /**
     * Creates a melon sprout with an injectable random source.
     *
     * @param random source for growth and spreading outcomes
     */
    public MelonSprout(Random random) {
        super('t', "Melon sprout", random);

        // Priority 1: 25% chance to grow every 15 turns.
        addBehaviour(1, new GrowBehaviour(
                15,
                25,
                MelonCrop::new
        ));

        // Priority 2: Spread a new sprout every 10 turns.
        addBehaviour(2, new SpreadBehaviour(
                10,
                100,
                MelonSprout::new
        ));
    }
}

