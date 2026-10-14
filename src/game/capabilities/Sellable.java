package game.capabilities;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.Location;

/**
 * Represents an item that can be sold to a merchant.
 */
public interface Sellable {
    /**
     * Returns the item's selling price.
     *
     * @return the selling price of an item
     */
    int getSellingPrice();

    /**
     * Performs the item's behaviour when sold.
     *
     * @param actor the actor selling the item
     * @param location the merchant's location
     * @return a message describing the selling outcome
     */
    TradeResult sell(Actor actor, Location location);
}
