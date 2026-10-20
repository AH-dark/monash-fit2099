package game.capabilities;

import edu.monash.fit2099.engine.positions.Ground;

/**
 * An item that can be set down on bare ground to become a structure.
 */
public interface Placeable {

    /**
     * Builds the ground this item becomes once placed.
     *
     * @return a new ground to install on the chosen tile
     */
    Ground placedGround();
}
