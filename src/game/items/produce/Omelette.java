package game.items.produce;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.capabilities.Status;

import java.util.ArrayList;

/**
 * A omelette dish cooked by farmer
 *
 * @author Teresa Hung
 * @version 1.0
 * @since 2026-10-29
 */
public class Omelette extends Dish {
    /***
     * Constructor.Omelette
     */
    public Omelette() {
        super("Omelette", 'e');
    }

    /**
     * Remove all effects from farmer
     *
     * @param actor the actor consuming the omelette
     * @return a String description of the consume action
     */
    @Override
    public String consume(Actor actor) {
        for (Status status : new ArrayList<>(actor.statuses())){
            actor.removeStatus(status);
        }
        return actor + " consumes " + this;
    }
}
