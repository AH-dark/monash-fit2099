package game.items.produce;

import edu.monash.fit2099.engine.actors.Actor;

import java.util.Random;

public class RawCauliflower extends Product{
    /**
     * Constructor.RawCauliflower
     */
    protected RawCauliflower() {
        super("RawCauliflower", 'c');
    }

    @Override
    public String consume(Actor actor) {
        actor.heal(25);
        actor.getInventory().remove(this);
        if (new Random().nextInt(2) == 0) {
            actor.getInventory().add(new RawCauliflower());
        }
        return actor + " consumes " + this;
    }
}
