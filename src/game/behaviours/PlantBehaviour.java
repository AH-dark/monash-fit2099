package game.behaviours;

import edu.monash.fit2099.engine.positions.Location;

import java.util.Optional;
import java.util.Random;

/**
 * Represents an autonomous behaviour a plant can attempt.
 *
 * Implementations decide whether their timing, chance and
 * other conditions allow the behaviour to succeed.
 */
public interface PlantBehaviour {

    /**
     * Attempts to perform a plant behaviour.
     *
     * @param location the plant's current location
     * @param age the plant's current age
     * @param random the source of random outcomes
     * @return a description if the behaviour succeeded,
     *         or empty if nothing happened
     */
    Optional<PlantBehaviourResult> attempt(
            Location location, int age, Random random);
}
