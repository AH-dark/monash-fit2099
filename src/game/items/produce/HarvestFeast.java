package game.items.produce;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.statistics.StatisticOperations;
import game.capabilities.Consumable;

public class HarvestFeast extends Dish implements Consumable {
    /***
     * Constructor.HarvestFeast
     */
    public HarvestFeast() {
        super("Harvest Feast", 'H');
    }

    @Override
    public String consume(Actor actor) {
        actor.modifyStatisticMaximum(ActorStatistics.HEALTH, StatisticOperations.INCREASE, 1);
        actor.modifyStatisticMaximum(ActorStatistics.STAMINA, StatisticOperations.INCREASE, 1);
        return actor + " consumes "+ this;
    }
}
