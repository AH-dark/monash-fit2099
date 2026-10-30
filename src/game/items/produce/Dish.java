package game.items.produce;

import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.GameMap;
import game.actions.ConsumeAction;
import game.capabilities.Consumable;

public abstract class Dish extends Item implements Consumable {
    /***
     * Constructor.
     *  @param name the name of this Item
     * @param displayChar the character to use to represent this item if it is on the ground
     */
    public Dish(String name, char displayChar) {
        super(name, displayChar);
        makePortable();
    }

    @Override
    public ActionList allowableActions(Actor owner, GameMap map) {
        return new ActionList(new ConsumeAction(this, this));
    }
}

