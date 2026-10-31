package game.items.produce;

import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.GameMap;
import game.actions.ConsumeAction;
import game.capabilities.Consumable;

/**
 * Abstract blueprint for dishes, dishes are portable and consumable
 *
 * @author Teresa Hung
 * @version 1.0
 * @since 2026-10-29
 */
public abstract class Dish extends Item implements Consumable {
    /***
     * Constructor.Dish
     *  @param name the name of this Item
     * @param displayChar the character to use to represent this item if it is on the ground
     */
    public Dish(String name, char displayChar) {
        super(name, displayChar);
        makePortable();
    }

    /**
     * Returns allowable actions for consuming dishes carried by the actor
     *
     * @param owner the actor carrying the dish
     * @param map the map containing the actor
     * @return the available consume action
     */
    @Override
    public ActionList allowableActions(Actor owner, GameMap map) {
        return new ActionList(new ConsumeAction(this, this));
    }
}

