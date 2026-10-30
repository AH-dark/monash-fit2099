package game.grounds;

import edu.monash.fit2099.engine.positions.Ground;
import edu.monash.fit2099.engine.positions.Location;
import game.capabilities.GroundAbility;
import game.capabilities.Plantable;

/**
 * A class that represents soil.
 * Created by:
 * @author Haoran Qin
 * Modified by:
 *
 */
public class Soil extends Ground implements Plantable {

    /**
     * Constructor.
     */
    public Soil() {
        super(',', "Soil");
        this.enableAbility(GroundAbility.PLANTABLE);

    }
}
