package game.items;

import edu.monash.fit2099.engine.items.Item;

/**
 * A bottle of milk with no actions of its own.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by:
 */
public class Milk extends Item {
    /**
     * Constructor.
     */
    public Milk() {
        super("Bottle of Milk", 'M');
        makePortable();
    }
}
