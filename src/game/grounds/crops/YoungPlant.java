package game.grounds.crops;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.Location;
import game.behaviours.GrowBehaviour;
import game.behaviours.PlantBehaviourResult;
import game.capabilities.Growable;

import java.util.Objects;
import java.util.Optional;
import java.util.Random;

/**
 * Base class for young plants that actors may walk onto.
 *
 * Young plants do not inherit harvesting or watering
 * functionality from Crop. Every young plant has exactly one
 * configured growth behaviour, registered at priority 1, and
 * advertises the {@link Growable} capability.
 */
public abstract class YoungPlant extends Plant implements Growable {

    private final GrowBehaviour growth;

    /**
     * Creates a young plant with a configured growth behaviour.
     *
     * @param displayChar character displayed on the map
     * @param name name of the plant
     * @param random source for random behaviour
     * @param growth the growth behaviour attempted each turn
     */
    protected YoungPlant(char displayChar, String name, Random random, GrowBehaviour growth) {
        super(displayChar, name, random);
        this.growth = Objects.requireNonNull(growth);
        addBehaviour(1, this.growth);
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

    /**
     * Advances this young plant into its next stage without checking
     * age or rolling for success.
     *
     * @param location the location that must still contain this plant
     * @return the transition, or empty if this plant has been replaced
     */
    @Override
    public final Optional<PlantBehaviourResult> advanceGrowth(Location location) {
        if (location.getGround() != this) {
            return Optional.empty();
        }
        return Optional.of(growth.grow(location));
    }
}
