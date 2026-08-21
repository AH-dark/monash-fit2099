package game.items.produce;

import edu.monash.fit2099.engine.items.Item;

/**
 * A portable product that can be consumed or processed.
 * Created by:
 *
 * @author AH-dark
 * Modified by:
 */
public abstract class Product extends Item {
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
}
