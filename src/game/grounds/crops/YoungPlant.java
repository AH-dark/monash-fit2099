package game.grounds.crops;

import edu.monash.fit2099.engine.actors.Actor;

import java.util.Random;

/**
 * Base class for young plants that actors may walk onto.
 *
 * Young plants do not inherit harvesting or watering
 * functionality from Crop.
 */
public abstract class YoungPlant extends Plant {

    /**
     * Creates a young plant.
     *
     * @param displayChar character displayed on the map
     * @param name name of the plant
     * @param random source for random behaviour
     */
    protected YoungPlant(char displayChar, String name, Random random) {
        super(displayChar, name, random);
    }

    /**
     * Allows actors to enter a tile containing a young plant.
     *
     * @param actor actor attempting to enter
     * @return true
     */
    @Override
    public boolean canActorEnter(Actor actor) {
        return true;
    }
}

