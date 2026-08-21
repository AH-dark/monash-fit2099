package game.items.produce;

import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.positions.Location;
import edu.monash.fit2099.engine.statistics.StatisticOperations;
import game.actions.FeedAction;
import game.capabilities.FarmerFood;
import game.capabilities.Feedable;

/**
 * A raw parsnip product.
 * Created by:
 *
 * @author AH-dark
 * Modified by:
 */
public class RawParsnip extends Product implements FarmerFood {
    /**
     * Constructor.
     */
    public RawParsnip() {
        super("Parsnip", 'p');
    }

    /**
     * Heals the actor by one health point.
     *
     * @param actor the actor consuming the parsnip
     * @return the consumption success text
     */
    @Override
    public String consume(Actor actor) {
        actor.heal(1);
        return "Farmer Bob eats a Parsnip.";
    }

    /**
     * Raises the farmer's maximum stamina by one point.
     *
     * @param farmer the actor eating the parsnip
     * @return the parsnip's farmer effect message fragment
     */
    @Override
    public String applyFoodEffectOnFarmer(Actor farmer) {
        farmer.modifyStatisticMaximum(
                ActorStatistics.STAMINA,
                StatisticOperations.INCREASE,
                1
        );
        return "Bob's max stamina rises.";
    }

    /**
     * Provides a feed action when this item targets a feedable animal.
     *
     * @param otherActor the animal actor being targeted
     * @param location the location of the targeted actor
     * @return the available feed action, or an empty list for other actors
     */
    @Override
    public ActionList allowableActions(Actor otherActor, Location location) {
        ActionList actions = new ActionList();
        Feedable f = location.getActorAs(Feedable.class);
        if (f != null) {
            actions.add(new FeedAction(otherActor, f, this, this, location));
        }
        return actions;
    }
}
