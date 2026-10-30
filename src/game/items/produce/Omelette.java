package game.items.produce;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.capabilities.Status;
import game.capabilities.Consumable;

public class Omelette extends Dish implements Consumable {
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
