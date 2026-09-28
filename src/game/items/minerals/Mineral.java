package game.items.minerals;

import edu.monash.fit2099.engine.items.Item;

/**
 * Abstract class representing a mineral item in the game.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by:
 */
public abstract class Mineral extends Item {
    /***
     * Constructor.
     *  @param name the name of this Item
     * @param displayChar the character to use to represent this item if it is on the ground
     */
    public Mineral(String name, char displayChar) {
        super(name, displayChar);
    }
}
