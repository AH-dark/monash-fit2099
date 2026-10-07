package game.items.produce;

import edu.monash.fit2099.engine.actors.Actor;

import java.util.Random;

/**
 * A harvested cauliflower that can be consumed.
 *
 * @author Teresa Hung
 * @version 1.0
 * @since 2026-10-03
 */
public class RawCauliflower extends Product {
    /**
     * Creates a raw cauliflower.
     */
    public RawCauliflower() {
        super("RawCauliflower", 'c');
    }

    /**
     * Heals the consumer by 25 points and removes this cauliflower from their inventory.
     * There is a 50% chance a new cauliflower is added to their inventory.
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
