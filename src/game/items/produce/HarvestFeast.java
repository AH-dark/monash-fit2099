package game.items.produce;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.statistics.StatisticOperations;

/**
 * A HarvestFeast dish cooked by farmer
 *
 * @author Teresa Hung
 * @version 1.0
 * @since 2026-10-29
 */
public class HarvestFeast extends Dish  {
    /***
     * Constructor.HarvestFeast
     */
    public HarvestFeast() {
        super("Harvest Feast", 'H');
    }

    /**
     * Increase actor max HP and SP by 1
     *
     * @param actor the actor consuming the harvest feast
     * @return a String description of the consume action
     */
    @Override
    public String consume(Actor actor) {
        actor.modifyStatisticMaximum(ActorStatistics.HEALTH, StatisticOperations.INCREASE, 1);
        actor.modifyStatisticMaximum(ActorStatistics.STAMINA, StatisticOperations.INCREASE, 1);
        return actor + " consumes "+ this;
    }
}
