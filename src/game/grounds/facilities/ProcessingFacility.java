package game.grounds.facilities;

import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.Ground;
import edu.monash.fit2099.engine.positions.Location;
import game.actions.ProcessAction;
import game.capabilities.FoodAbility;
import game.items.produce.Product;

/**
 * An abstract processing facility that transforms carried products.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by:
 */
public abstract class ProcessingFacility extends Ground {
    /**
     * Constructor.
     *
     * @param displayChar the facility's display character
     * @param name the facility's name
     */
    protected ProcessingFacility(char displayChar, String name) {
        super(displayChar, name);
        this.enableAbility(FoodAbility.CANT_CONVERT);
    }

    /**
     * Wraps a product with this facility's processing layer.
     *
     * @param product the product to wrap
     * @return the newly wrapped product
     */
    public abstract Product wrap(Product product);

    /**
     * Facilities cannot be entered; they are used from an adjacent tile.
     *
     * @param actor the actor attempting to enter
     * @return always false
     */
    @Override
    public boolean canActorEnter(Actor actor) {
        return false;
    }

    /**
     * Offers a process action for each carried product when approached from an adjacent tile.
     *
     * @param actor the actor querying actions
     * @param location the location of this facility
     * @param direction the direction from the actor, empty when underfoot
     * @return the available process actions
     */
    @Override
    public ActionList allowableActions(Actor actor, Location location, String direction) {
        ActionList actions = new ActionList();
        if (!direction.isEmpty()) {
            for (Item item : actor.getInventory().getItems()) {
                item.asCapability(Product.class).ifPresent(product ->
                        actions.add(new ProcessAction(this, item, product, direction)));
            }
        }
        return actions;
    }
}
