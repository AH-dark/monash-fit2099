package game.items.produce;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.statistics.StatisticOperations;
import game.capabilities.FoodAbility;
import game.capabilities.Rottenable;

public class RawStrawberry extends Product implements Rottenable {
    /**
     * Constructor.RawStrawberry
     */
    public RawStrawberry() {
        super("Strawberry", 's');
    }

    @Override
    public String consume(Actor actor) {
        if (hasAbility(FoodAbility.IS_ROTTEN)) {
            rottenEffect(actor);
        } else {
            actor.modifyStatistic(ActorStatistics.HEALTH, StatisticOperations.INCREASE, 1);
        }
        return "";
    }

    @Override
    public void rottenEffect(Actor actor) {

    }
}
