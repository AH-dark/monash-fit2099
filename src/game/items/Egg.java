package game.items;

import edu.monash.fit2099.engine.GameEngineException;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.Location;
import game.actors.Chicken;
import game.capabilities.Sellable;

import java.util.List;
import java.util.Random;

/**
 * An egg that can be sold to a merchant.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by:
 */
public class Egg extends Item implements Sellable {

    private final Random random;
    private final int sellingPrice = 40;

    /**
     * Constructor for Egg.
     */
    public Egg() {
        this(new Random());
    }

    /**
     * Creates an egg with an injectable source for its sale outcome.
     *
     * @param random the source deciding whether and where a chicken appears
     */
    public Egg(Random random) {
        super("Egg", '0');
        makePortable();
        this.random = random;
    }

    /**
     * Returns the selling price of the egg.
     *
     * @return the selling price
     */
    @Override
    public int getSellingPrice() {
        return sellingPrice;
    }

    /**
     * Performs the egg's behaviour when sold.
     *
     * @param actor the actor selling the egg
     * @param location the merchant's location
     * @return a message describing the selling outcome
     */
    @Override
    public String sell(Actor actor, Location location) {
        if (random.nextBoolean()) {
            Chicken chicken = new Chicken();
            List<Location> nearby = location.getNearbyLocations(1).stream()
                    .filter(tile -> tile.canActorEnter(chicken))
                    .toList();
            if (!nearby.isEmpty()) {
                Location dropAt = nearby.get(random.nextInt(nearby.size()));

                try {
                    dropAt.addActor(chicken);
                    return "The farmer sold an Egg and the Merchant placed a Chicken.";
                } catch (GameEngineException e) {
                    return "The farmer sold an Egg, but the Merchant could not place a Chicken.";
                }
            }
        }

        return "The farmer sold an Egg for " + getSellingPrice() + " coins.";
    }
}
