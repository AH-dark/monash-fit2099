package game.capabilities;

import edu.monash.fit2099.engine.actors.Actor;

/**
 * A capability for food items that affect the farmer directly.
 * Created by:
 *
 * @author AH-dark
 * Modified by:
 */
public interface FarmerFood {
    /**
     * Applies this food's effect on the farmer and returns its message fragment.
     *
     * @param farmer the actor eating the food
     * @return the food effect's message fragment
     */
    String applyFoodEffectOnFarmer(Actor farmer);
}
