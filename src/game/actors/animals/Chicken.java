package game.actors.animals;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.Location;
import game.items.produce.Egg;

import java.util.List;
import java.util.Random;

/**
 * A chicken that wanders around the farm.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by:
 */
public class Chicken extends Animal {
    /**
     * Random number generator used for feed effects.
     */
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

    /**
     * Heals the chicken and drops one or two eggs on nearby tiles.
     *
     * @param farmer the actor feeding the chicken
     * @param animalLocation the location of the chicken
     * @return the chicken's feed effect message fragment
     */
    @Override
    public String applyFeedEffect(Actor farmer, Location animalLocation) {
        this.heal(3);
        boolean second = this.random.nextBoolean();
        List<Location> nearby = animalLocation.getNearbyLocations(1);
        nearby.get(this.random.nextInt(nearby.size())).addItem(new Egg());
        if (second) {
            nearby.get(this.random.nextInt(nearby.size())).addItem(new Egg());
        }
        return "The Chicken clucks and an Egg drops nearby.";
    }
}
