package game.items.produce;

import edu.monash.fit2099.engine.actors.Actor;

/**
 * A raw parsnip product.
 * Created by:
 *
 * @author AH-dark
 * Modified by:
 */
public class RawParsnip extends Product {
    /**
     * Constructor.
     */
    public RawParsnip() {
        super("Parsnip", 'p');
    }

    /**
     * Heals the actor by one health point.
     *
     * @param actor the actor consuming the parsnip
     * @return the consumption success text
     */
    @Override
    public String consume(Actor actor) {
        actor.heal(1);
        return "Farmer Bob eats a Parsnip.";
    }
}
