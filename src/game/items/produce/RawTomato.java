package game.items.produce;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.statistics.StatisticOperations;

/**
 * A raw tomato product.
 * Created by:
 *
 * @author AH-dark
 * Modified by:
 */
public class RawTomato extends Product {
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
}
