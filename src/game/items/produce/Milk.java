package game.items.produce;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.Location;
import game.capabilities.Sellable;
import game.capabilities.TradeResult;

import java.util.Random;

/**
 * A bottle of milk that can be sold to a merchant.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by:
 */
public class Milk extends Item implements Sellable {
    private final Random random;
    private final int sellingPrice = 60;

    /**
     * Constructor for Milk.
     */
    public Milk() {
        this(new Random());
    }

    /**
     * Creates a bottle of milk with an injectable source for its sale outcome.
     *
     * @param random the source deciding whether the merchant pays for the milk
     */
    Milk(Random random) {
        super("Bottle of Milk", 'M');
        makePortable();
        this.random = random;
    }

    /**
     * Returns the amount the farmer receives for the milk in this transaction.
     * The merchant has a 50% chance of paying 60 coins and a 50% chance of paying nothing.
     *
     * @return the selling price
     */
    @Override
    public int getSellingPrice() {
        return sellingPrice;
    }

    /**
     * Describes the outcome of selling the milk.
     *
     * @param actor the actor selling the milk
     * @param location the merchant's location
     * @return a message describing the selling outcome
     */
    @Override
    public TradeResult sell(Actor actor, Location location) {
        if (random.nextBoolean()) {
            return new TradeResult(sellingPrice, "The farmer sold a Bottle of Milk for " + sellingPrice + " coins.");
        }
        return new TradeResult(0, "The Merchant took the milk but paid nothing.");
    }
}
