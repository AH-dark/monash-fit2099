package game.items.produce;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import static edu.monash.fit2099.engine.statistics.StatisticOperations.INCREASE;

/**
 * produce.RawMelon
 * A class represents melon items that actor harvested
 *
 * @author Teresa Hung
 * @version 1.0
 * @since 2026-10-06
 */
public class RawMelon extends Product{
    /**
     * Constructor.RawMelon
     */
    public RawMelon() {
        super("RawMelon", 'm');
    }

    /**
     * Consume melon, increase actor max hp by 10
     * Removes the melon from the actor's inventory
     *
     * @param actor the actor consuming the cauliflower
     * @return a String description of the consume action
     */
    @Override
    public String consume(Actor actor) {
        actor.modifyStatisticMaximum(ActorStatistics.HEALTH, INCREASE, 10);
        actor.getInventory().remove(this);
        return actor + " consumes " + this;
    }
}
