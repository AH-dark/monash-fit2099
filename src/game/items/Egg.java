package game.items;

import edu.monash.fit2099.engine.items.Item;

/**
 * An egg with no actions of its own.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by:
 */
public class Egg extends Item {
    /**
     * Constructor.
     */
    public Egg() {
        super("Egg", '0');
        makePortable();
    }
}
