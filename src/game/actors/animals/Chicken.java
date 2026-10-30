package game.actors.animals;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.Location;
import game.capabilities.Splashable;
import game.items.potions.Potion;
import game.items.produce.Egg;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * A chicken that wanders around the farm.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by: Yenn Hui Yan
 */
public class Chicken extends Animal implements Splashable {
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

    /**
     * Panics when a potion splashes nearby (1 tile): lays one or two Eggs on random adjacent
     * tiles it could walk on (or under itself if there are none), then flees to a
     * random free adjacent tile if there is one.
     *
     * @param potion   the potion that splashed
     * @param location where this Chicken is
     * @return a description of the reaction
     */
    @Override
    public String onSplash(Potion potion, Location location) {
        List<Location> walkable = new ArrayList<>();
        List<Location> free = new ArrayList<>();
        for (Location tile : location.getNearbyLocations(1)) {
            if (tile.getGround().canActorEnter(this)) {
                walkable.add(tile);
            }
            if (tile.canActorEnter(this)) {
                free.add(tile);
            }
        }

        int eggs = 1 + this.random.nextInt(2);
        for (int i = 0; i < eggs; i++) {
            Location spot = walkable.isEmpty() ? location : walkable.get(this.random.nextInt(walkable.size()));
            spot.addItem(new Egg());
        }

        String result = this + " at " + location + " panics and lays " + eggs + " egg(s)";
        if (free.isEmpty()) {
            return result + ", but has nowhere to run.";
        }
        Location escape = free.get(this.random.nextInt(free.size()));
        location.map().moveActor(this, escape);
        return result + " and flees to " + escape + ".";
    }
}
