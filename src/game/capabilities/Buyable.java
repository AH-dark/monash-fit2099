package game.capabilities;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.Location;

/**
 * Represents an item that can be bought by a farmer from a merchant.
 */
public interface Buyable {

    /**
     * Returns the item's cost.
     *
     * @return the cost of the item
     */
    int getCost();

    /**
     * Performs the item's behavior when bought.
     *
     * @param actor the actor buying the item
     * @param location the merchant's location
     * @return a message describing the buying outcome
     */
    String buy(Actor actor, Location location);
}
