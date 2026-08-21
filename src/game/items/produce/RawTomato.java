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
 * A raw tomato product.
 * Created by:
 *
 * @author AH-dark
 * Modified by:
 */
public class RawTomato extends Product implements FarmerFood {
    /**
     * Constructor.
     */
    public RawTomato() {
        super("Tomato", 'o');
    }

    /**
     * Raises the actor's maximum health and restores it to the new maximum.
     *
     * @param actor the actor consuming the tomato
     * @return the consumption success text
     */
    @Override
    public String consume(Actor actor) {
        actor.modifyStatisticMaximum(
                ActorStatistics.HEALTH,
                StatisticOperations.INCREASE,
                2
        );
        return "Farmer Bob eats a Tomato.";
    }

    /**
     * Raises the farmer's maximum health by two points.
     *
     * @param farmer the actor eating the tomato
     * @return the tomato's farmer effect message fragment
     */
    @Override
    public String applyFoodEffectOnFarmer(Actor farmer) {
        farmer.modifyStatisticMaximum(
                ActorStatistics.HEALTH,
                StatisticOperations.INCREASE,
                2
        );
        return "Bob's max health rises.";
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
