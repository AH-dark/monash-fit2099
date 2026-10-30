package game.items;

import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Ground;
import edu.monash.fit2099.engine.positions.Location;
import game.actions.PlaceAction;
import game.capabilities.Buyable;
import game.capabilities.Placeable;
import game.capabilities.TradeResult;
import game.grounds.wards.LightningRod;
import game.grounds.wards.Scarecrow;

import java.util.Objects;
import java.util.function.Supplier;

/**
 * A flat-packed ward sold by the merchant, which the farmer assembles by placing
 * it on bare ground next to them.
 *
 * <p>One class serves every kit; each kit only differs in its name, price and the
 * structure it builds.
 */
public class WardKit extends Item implements Placeable, Buyable {
    /**
     * The price of a scarecrow kit in coins.
     */
    public static final int SCARECROW_COST = 500;
    /**
     * The price of a lightning rod kit in coins.
     */
    public static final int LIGHTNING_ROD_COST = 1500;

    private final int cost;
    private final Supplier<Ground> blueprint;

    /**
     * Creates a kit.
     *
     * @param name the kit's name
     * @param displayChar the character shown when the kit lies on the ground
     * @param cost the price of the kit in coins
     * @param blueprint builds the structure the kit becomes
     */
    public WardKit(String name, char displayChar, int cost, Supplier<Ground> blueprint) {
        super(name, displayChar);
        this.cost = cost;
        this.blueprint = Objects.requireNonNull(blueprint);
        this.makePortable();
    }

    /**
     * Creates a kit that becomes a {@link Scarecrow}.
     *
     * @return a scarecrow kit
     */
    public static WardKit scarecrow() {
        return new WardKit("Scarecrow kit", '&', SCARECROW_COST, Scarecrow::new);
    }

    /**
     * Creates a kit that becomes a {@link LightningRod}.
     *
     * @return a lightning rod kit
     */
    public static WardKit lightningRod() {
        return new WardKit("Lightning rod kit", '|', LIGHTNING_ROD_COST, LightningRod::new);
    }

    @Override
    public Ground placedGround() {
        return blueprint.get();
    }

    @Override
    public int getCost() {
        return cost;
    }

    /**
     * Hands the kit to the buyer.
     *
     * @param actor the actor buying the kit
     * @param location the merchant's location
     * @return the coins charged and a description of the sale
     */
    @Override
    public TradeResult buy(Actor actor, Location location) {
        actor.getInventory().add(this);
        return new TradeResult(cost, "The farmer bought a " + this + ".");
    }

    /**
     * Offers to place the kit on each neighbouring patch of bare ground.
     *
     * @param owner the actor carrying the kit
     * @param map the map the actor is on
     * @return the available place actions
     */
    @Override
    public ActionList allowableActions(Actor owner, GameMap map) {
        return PlaceAction.around(this, owner, map);
    }
}
