package game.items.minerals;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.Location;
import game.capabilities.Sellable;
import game.capabilities.TradeResult;

import java.util.List;
import java.util.Random;

/**
 * Represents a diamond that can be sold to a merchant.
 */
public class Diamond extends Mineral implements Sellable {
    private final Random random;
    private final int sellingPrice = 5000;

    /**
     * Constructor for Diamond.
     */
    public Diamond() {
        this(new Random());
    }

    /**
     * Creates a diamond with an injectable source for the merchant's theft.
     *
     * @param random the source deciding whether and which carried item is stolen
     */
    public Diamond(Random random) {
        super("Diamond", 'd');
        this.makePortable();
        this.random = random;
    }

    /**
     * Returns the selling price of the diamond.
     *
     * @return the selling price
     */
    @Override
    public int getSellingPrice() {
        return sellingPrice;
    }

    /**
     * Sells the diamond to a merchant and
     * Gives the merchant a 50% chance to take another random item from the farmer's inventory.
     *
     * @param actor the actor selling the diamond
     * @param location the merchant's location
     * @return a message describing the selling outcome
     */
    @Override
    public TradeResult sell(Actor actor, Location location) {
        if (random.nextBoolean()) {
            List<Item> inventory = actor.getInventory().getItems();
            if (!inventory.isEmpty()) {
                Item stolen = inventory.get(random.nextInt(inventory.size()));
                actor.getInventory().remove(stolen);
                return new TradeResult(sellingPrice,
                        "The farmer sold a Diamond and the Merchant took " + stolen + " as well.");
            }
        }
        return new TradeResult(sellingPrice, "The farmer sold a Diamond.");
    }
}
