package game.grounds.crops;

import edu.monash.fit2099.engine.positions.Ground;
import game.capabilities.Harvestable;

import java.util.Random;

/**
 * A harvestable crop ground with an injectable random source.
 * Created by:
 *
 * @author AH-dark
 * Modified by:
 */
public abstract class Crop extends Ground implements Harvestable {
    /** Random source used by crop-specific harvest behavior. */
    protected final Random random;

    /**
     * Constructor using a new random source.
     *
     * @param displayChar the crop display character
     * @param name the crop name
     */
    protected Crop(char displayChar, String name) {
        this(displayChar, name, new Random());
    }

    /**
     * Constructor using an injectable random source.
     *
     * @param displayChar the crop display character
     * @param name the crop name
     * @param random the random source
     */
    protected Crop(char displayChar, String name, Random random) {
        super(displayChar, name);
        this.random = random;
    }
}
