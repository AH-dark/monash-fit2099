package game.grounds.crops;

import game.behaviours.GrowBehaviour;

import java.util.Random;

/**
 * A young cauliflower sprout that may grow into a mature crop.
 *
 * Every fifteen turns, it has a 25% chance of growing.
 * The sprout can be walked on but cannot be harvested or watered.
 */
public class CauliflowerSprout extends YoungPlant {

    /**
     * Creates a cauliflower sprout with a new random source.
     */
    public CauliflowerSprout() {
        this(new Random());
    }

    /**
     * Creates a cauliflower sprout with an injectable random source.
     *
     * @param random source for growth probability
     */
    public CauliflowerSprout(Random random) {
        super('y', "Cauliflower sprout", random);

        // 25% chance to grow every 15 turns.
        addBehaviour(1, new GrowBehaviour(
                15,
                25,
                CauliflowerCrop::new
        ));
    }
}
