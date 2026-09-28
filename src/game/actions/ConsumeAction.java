package game.actions;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.GameMap;
import game.capabilities.Consumable;

/**
 * Consumes a carried product and removes its outer item from inventory.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by:
 */
public class ConsumeAction extends Action {
    private final Item item;
    private final Consumable product;

    /**
     * Constructor.
     *
     * @param item the outer item to remove after consumption
     * @param product the consumable capability that applies the effect
     */
    public ConsumeAction(Item item, Consumable product) {
        this.item = item;
        this.product = product;
    }

    /**
     * Applies the product effect and removes the outer item exactly once.
     *
     * @param actor the actor consuming the product
     * @param map the map containing the actor
     * @return the consumption success text
     */
    @Override
    public String execute(Actor actor, GameMap map) {
        String r = product.consume(actor);
        actor.getInventory().remove(item);
        return r;
    }

    /**
     * Describes the consume action in the menu.
     *
     * @param actor the actor selecting the action
     * @return the menu description
     */
    @Override
    public String menuDescription(Actor actor) {
        return actor + " eats " + item;
    }
}
