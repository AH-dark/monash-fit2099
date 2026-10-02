package game.items.produce;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.statistics.StatisticOperations;

import java.util.Random;

import static edu.monash.fit2099.engine.statistics.StatisticOperations.INCREASE;

public class RawMelon extends Product{
    /**
     * Constructor.RawMelon
     */
    protected RawMelon() {
        super("RawMelon", 'm');
    }

    @Override
    public String consume(Actor actor) {
        actor.modifyStatisticMaximum(ActorStatistics.HEALTH, INCREASE, 10);
        actor.getInventory().remove(this);
        return actor + " consumes " + this;
    }
}
