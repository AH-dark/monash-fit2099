package game.items;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.Location;
import game.capabilities.Buyable;
import game.capabilities.TradeResult;

import java.util.Random;

/**
 * A sword that can be purchased from the Merchant.
 * There is a 50% chance that the Merchant gives the sword to the Farmer.
 */
public class Sword extends Item implements Buyable {
    private final Random random = new Random();
    private static final int COST = 3000;
    /***
     * Constructor for a Sword Item.
     */
    public Sword() {
        super("Sword", '/');
        this.makePortable();
    }

    /**
     * Returns the cost of a Sword.
     *
     * @return the cost of a Sword
     */
    @Override
    public int getCost() {
        return COST;
    }

    /**
     * Performs the sword's behavior when bought.
     * There is a 50% chance that the Farmer receives the sword;
     * otherwise, the Merchant keeps the payment and gives nothing.
     *
     * @param actor the actor buying the sword
     * @param location the Merchant's location
     * @return a message describing the buying outcome
     */
    @Override
    public TradeResult buy(Actor actor, Location location) {
        if (random.nextBoolean()) {
            actor.getInventory().add(this);
            return new TradeResult(COST, "The Merchant sold the Farmer a Sword.");
        }
        return new TradeResult(COST, "The Merchant took the Farmer's coins but gave nothing.");
    }
}
