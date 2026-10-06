package game.items.produce;

import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.Location;
import edu.monash.fit2099.engine.statistics.StatisticOperations;
import game.capabilities.FarmerFood;

/**
 * A raw tomato product.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by:
 */
public class RawTomato extends Product implements FarmerFood {
    /**
     * Constructor.RawTomato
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
        return actor + " eats a Tomato.";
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
        return farmer + "'s max health rises.";
    }

    /**
     * Returns the carried item backing this food, which is this tomato itself.
     *
     * @return this tomato as an item
     */
    @Override
    public Item asItem() {
        return this;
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
        return feedActionsFor(otherActor, location);
    }
}
