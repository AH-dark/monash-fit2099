package game.capabilities;

import edu.monash.fit2099.engine.positions.Location;

public interface Ingredient {
    IngredientCategory getCategory();

    void applyIngredientEffect(Location location);
}
