package game.items.tools;

import edu.monash.fit2099.engine.items.Item;
import game.capabilities.ToolAbility;

/**
 * A farming tool used to till dirt into soil.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by:
 */
public class Hoe extends Item {

    /**
     * Constructor.
     */
    public Hoe() {
        super("Hoe", 'h');
        this.makePortable();
        this.enableAbility(ToolAbility.CAN_TILL);
    }
}
