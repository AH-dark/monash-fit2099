package game.items.minerals;

import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Ground;
import edu.monash.fit2099.engine.positions.Location;
import game.actions.PlaceAction;
import game.capabilities.Placeable;
import game.capabilities.Sellable;
import game.capabilities.TradeResult;
import game.grounds.Rock;
import game.grounds.wards.StonePath;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Represents a stone that can be sold to a merchant, or laid on bare ground as a
 * stone path.
 */
public class Stone extends Mineral implements Sellable, Placeable {
    private final Random random = new Random();
    private final int sellingPrice = 10;

    /**
     * Constructor for Stone.
     *
     */
    public Stone() {
        super("Stone", 's');
        this.makePortable();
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
     * Tiles occupied by an actor are skipped.
     *
     * @param actor the actor selling the stone
     * @param location the merchant's location
     * @return a message describing the selling outcome
     */
    @Override
    public TradeResult sell(Actor actor, Location location) {
        List<Location> buildable = new ArrayList<>();
        for (Location tile : location.getNearbyLocations(1)) {
            if (!tile.containsAnActor()) {
                buildable.add(tile);
            }
        }
        if (!buildable.isEmpty()) {
            buildable.get(random.nextInt(buildable.size())).setGround(new Rock());
            return new TradeResult(sellingPrice, "The farmer sold a Stone and the Merchant built a Rock.");
        }
        return new TradeResult(sellingPrice, "The farmer sold a Stone.");
    }

    /**
     * Lays the stone as a stone path.
     *
     * @return a new stone path
     */
    @Override
    public Ground placedGround() {
        return new StonePath();
    }

    /**
     * Offers to lay the stone on each neighbouring patch of bare ground.
     *
     * @param owner the actor carrying the stone
     * @param map the map the actor is on
     * @return the available place actions
     */
    @Override
    public ActionList allowableActions(Actor owner, GameMap map) {
        return PlaceAction.around(this, owner, map);
    }

}
