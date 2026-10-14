package game.items.tools;

import edu.monash.fit2099.engine.items.Item;
import game.capabilities.ToolAbility;

/**
 * A mining tool used to break rocks, copper nodes, and geodes.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by:
 */
public class Pickaxe extends Item {

    /**
     * Constructor.
     */
    public Pickaxe() {
        super("Pickaxe", 'x');
        this.makePortable();
        this.enableAbility(ToolAbility.CAN_BREAK);
    }
}
