package game.items;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.Location;
import game.capabilities.Sellable;
import game.grounds.Rock;

import java.util.List;
import java.util.Random;

/**
 * Represents a stone that can be sold to a merchant.
  */
public class Stone extends Item implements Sellable {
    private final Random random = new Random();
    private final int sellingPrice = 10;

    /**
     * Constructor for Stone.
     *
     */
    public Stone() {
        super("Stone", 's');
    }

    /**
     * Returns the selling price of the stone.
     *
     * @return the selling price
     */
    @Override
    public int getSellingPrice() {
        return sellingPrice;
    }

    /**
     * Builds a rock on a random adjacent tile to the merchant when the stone is sold.
     *
     * @param actor the actor selling the stone
     * @param location the merchant's location
     * @return a message describing the selling outcome
     */
    @Override
    public String sell(Actor actor, Location location) {
        List<Location> nearby = location.getNearbyLocations(1);
        if (!nearby.isEmpty()) {
            Location dropAt = nearby.get(random.nextInt(nearby.size()));
            dropAt.setGround(new Rock());

            return "The farmer sold a Stone and the Merchant built a Rock.";
        }
        return "The farmer sold a Stone.";
    }
}