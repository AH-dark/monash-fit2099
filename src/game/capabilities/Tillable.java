package game.capabilities;

import edu.monash.fit2099.engine.positions.Ground;

/**
 * A capability for ground that can be tilled.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by:
 */
public interface Tillable {
    /**
     * Creates the ground produced by tilling.
     *
     * @return the tilled ground
     */
    Ground tilledResult();
}
