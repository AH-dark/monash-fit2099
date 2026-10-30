package game.capabilities;

import edu.monash.fit2099.engine.positions.Location;

/**
 * A ingredient for item that can be used in cooking recipes
 *
 * @author Teresa Hung
 * @version 1.0
 * @since 2026-10-28
 */
public interface Ingredient {
    /**
     * Returns category this ingredient belongs to
     * @return ingredient category
     */
    IngredientCategory getCategory();

    /**
     * Apply ingredient's effect when used to cook
     *
     * @param location location of cooking station
     */
    void applyIngredientEffect(Location location);
}
