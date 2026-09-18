package game.actions;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.GameMap;
import game.grounds.facilities.ProcessingFacility;
import game.items.produce.Product;

/**
 * An action that processes a carried product at an adjacent facility.
 * Created by:
 *
 * @author AH-dark
 * Modified by:
 */
public class ProcessAction extends Action {
    private final ProcessingFacility facility;
    private final Item item;
    private final Product product;
    private final String direction;

    /**
     * Constructor.
     *
     * @param facility the processing facility being used
     * @param item the carried item being processed
     * @param product the item's product capability
     * @param direction the direction from the actor to the facility
     */
    public ProcessAction(
            ProcessingFacility facility,
            Item item,
            Product product,
            String direction) {
        this.facility = facility;
        this.item = item;
        this.product = product;
        this.direction = direction;
    }

    /**
     * Replaces the selected product with a wrapped product from the facility.
     *
     * @param actor the actor processing the product
     * @param map the map containing the actor and facility
     * @return a description of the processed product
     */
    @Override
    public String execute(Actor actor, GameMap map) {
        Product wrapped = facility.wrap(product);
        actor.getInventory().remove(item);
        actor.getInventory().add(wrapped);
        return "Farmer Bob processes " + item + " into " + wrapped;
    }

    /**
     * Describes the processing action in the menu.
     *
     * @param actor the actor selecting the action
     * @return the menu description
     */
    @Override
    public String menuDescription(Actor actor) {
        return "Farmer Bob processes " + item + " at the " + facility
                + (direction.isEmpty() ? "" : " to the " + direction);
    }
}
