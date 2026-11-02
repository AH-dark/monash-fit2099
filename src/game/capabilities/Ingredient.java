package game.capabilities;

import edu.monash.fit2099.engine.items.Item;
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

    /**
     * Returns the carried item that backs this ingredient.
     * Every implementer is an item, so it typically returns itself. Declaring the
     * link here lets recipes remove the consumed ingredient from an actor's
     * inventory in a type-safe way without inspecting its runtime type.
     *
     * @return the item carrying this ingredient capability
     */
    Item asItem();
}
