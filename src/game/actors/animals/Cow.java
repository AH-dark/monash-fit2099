package game.actors.animals;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.Location;
import game.items.produce.Milk;

import java.util.List;
import java.util.Random;

/**
 * A cow that wanders around the farm.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by:
 */
public class Cow extends Animal {
    /**
     * Random number generator used for feed effects.
     */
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

    /**
     * Heals the cow and drops a bottle of milk on a nearby tile.
     *
     * @param farmer the actor feeding the cow
     * @param animalLocation the location of the cow
     * @return the cow's feed effect message fragment
     */
    @Override
    public String applyFeedEffect(Actor farmer, Location animalLocation) {
        this.heal(5);
        List<Location> nearby = animalLocation.getNearbyLocations(1);
        Location dropAt = nearby.get(this.random.nextInt(nearby.size()));
        dropAt.addItem(new Milk());
        return "The Cow moos and a Bottle of Milk drops nearby.";
    }
}
