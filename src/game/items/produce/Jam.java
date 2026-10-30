package game.items.produce;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.statistics.StatisticOperations;
import game.capabilities.Consumable;

public class Jam extends Dish implements Consumable {
    private final int amountFruit;

    /***
     * Constructor.Jam
     */
    public Jam(int amountFruit) {
        super("Jam", 'J');
        this.amountFruit = amountFruit;
    }

    @Override
    public String consume(Actor actor) {
        actor.modifyStatistic(ActorStatistics.STAMINA, StatisticOperations.INCREASE, amountFruit);
        return actor + " consumes " + this;
    }
}
