package game.items.produce;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.statistics.StatisticOperations;

/**
 * A jam dish cooked by farmer
 *
 * @author Teresa Hung
 * @version 1.0
 * @since 2026-10-29
 */
public class Jam extends Dish {

    /**
     * Amount of fruit used in the Jam
     */
    private final int amountFruit;

    /***
     * Constructor.Jam
     *
     * @param amountFruit amount of fruit used to make the Jam, drives its stamina boost
     */
    public Jam(int amountFruit) {
        super("Jam", 'J');
        this.amountFruit = amountFruit;
    }

    /**
     * Increase actor stamina depends on amount of fruits used in making Jam
     *
     * @param actor the actor consuming the Jam
     * @return a String description of the consume action
     */
    @Override
    public String consume(Actor actor) {
        actor.modifyStatistic(ActorStatistics.STAMINA, StatisticOperations.INCREASE, amountFruit);
        return actor + " consumes " + this;
    }
}
