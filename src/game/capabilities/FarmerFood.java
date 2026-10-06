package game.capabilities;

import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.Location;
import game.actions.FeedAction;

/**
 * A capability for food items that affect the farmer directly.
 * Created by:
 *
 * @author Haoran Qin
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

    /**
     * Returns the carried item that backs this food.
     * Every implementer is an item, so it simply returns itself. Declaring the link here
     * lets {@link #feedActionsFor} reach the item through the interface instead of
     * inspecting the runtime type of {@code this}.
     *
     * @return the item carrying this food capability
     */
    Item asItem();

    /**
     * Provides a feed action when this food targets a feedable animal.
     *
     * @param otherActor the actor being targeted
     * @param location the location of the targeted actor
     * @return a list containing the feed action, or an empty list when the target is not feedable
     */
    default ActionList feedActionsFor(Actor otherActor, Location location) {
        ActionList actions = new ActionList();
        Feedable feedable = location.getActorAs(Feedable.class);
        if (feedable != null) {
            actions.add(new FeedAction(otherActor, feedable, this, asItem()));   // was: ..., asItem(), location)
        }
        return actions;
    }
}
