package game.items.tools;

import edu.monash.fit2099.engine.items.Item;
import game.capabilities.ToolAbility;

/**
 * A farming tool used to water soil into a puddle.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by:
 */
public class WateringCan extends Item {

    /**
     * Constructor.
     */
    public WateringCan() {
        super("Watering Can", 'w');
        this.makePortable();
        this.enableAbility(ToolAbility.CAN_WATER);
    }
}
