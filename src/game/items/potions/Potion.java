package game.items.potions;

import edu.monash.fit2099.engine.items.Item;

abstract public class Potion extends Item {
    /***
     * Constructor for an abstract Potion Class.
     *  @param name the name of this Item
     * @param displayChar the character to use to represent this item if it is on the ground
     */
    public Potion(String name, char displayChar) {
        super(name, displayChar);
    }
}
