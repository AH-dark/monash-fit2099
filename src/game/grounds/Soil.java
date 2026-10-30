package game.grounds;

import edu.monash.fit2099.engine.positions.Ground;
import game.capabilities.GroundAbility;

/**
 * A class that represents soil.
 * Created by:
 * @author Haoran Qin
 * Modified by:
 *
 */
public class Soil extends Ground {

    /**
     * Constructor.
     */
    public Soil() {
        super(',', "Soil");
        this.enableAbility(GroundAbility.PLANTABLE);

    }
}
