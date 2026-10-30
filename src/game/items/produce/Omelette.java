package game.items.produce;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.capabilities.Status;

public class Omelette extends Dish {
    /***
     * Constructor.Omelette
     */
    public Omelette() {
        super("Omelette", 'e');
    }

    @Override
    public String consume(Actor actor) {
        for (Status status : actor.statuses()){
            actor.removeStatus(status);
        }
        return actor + " consumes " + this;
    }
}
