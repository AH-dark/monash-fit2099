package game.capabilities;

import edu.monash.fit2099.engine.positions.Location;
import game.items.potions.Potion;

/**
 * Represents an entity that can react when a potion splashes nearby.
 * Implementing classes define how they respond to different potions.
 */
public interface Splashable {

    /**
     * Applies this entity's reaction to a splashing potion.
     *
     * @param potion the potion that splashed
     * @param location the location of this entity when the splash occurs
     * @return a description of the reaction, or an empty string if nothing happened
     */
    String onSplash(Potion potion, Location location);
}
