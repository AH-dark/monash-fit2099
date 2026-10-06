package game.items.produce;

import edu.monash.fit2099.engine.actors.Actor;

import java.util.Random;

/**
 * produce.RawCauliflower
 * A class represents cauliflower items that actor harvested
 *
 * @author Teresa Hung
 * @version 1.0
 * @since 2026-10-03
 */
public class RawCauliflower extends Product{
    /**
     * Constructor.RawCauliflower
     */
    public RawCauliflower() {
        super("RawCauliflower", 'c');
    }

    /**
     * Consume cauliflower, heal actor by 20
     * Removes the cauliflower from the actor's inventory
     * 50% chance adding another cauliflower to inventory
     *
     * @param actor the actor consuming the cauliflower
     * @return a String description of the consume action
     */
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
