package game.items.produce;

import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.GameMap;
import game.actions.ConsumeAction;
import game.capabilities.Consumable;

/**
 * A portable product that can be consumed or processed.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by:
 */
public abstract class Product extends Item implements Consumable {
    /**
     * Constructor.
     *
     * @param name the product name
     * @param displayChar the product display character
     */
    protected Product(String name, char displayChar) {
        super(name, displayChar);
        makePortable();
    }

    /**
     * Returns the action for consuming this carried product.
     *
     * @param owner the actor carrying the product
     * @param map the map containing the actor
     * @return the available consume action
     */
    @Override
    public ActionList allowableActions(Actor owner, GameMap map) {
        return new ActionList(new ConsumeAction(this, this));
    }
}
