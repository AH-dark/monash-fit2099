package game.items.produce;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.items.Item;
import game.capabilities.FoodAbility;
import game.capabilities.Revivable;
import game.statuses.Healing;
import game.statuses.Rotting;

/**
 * A strawberry that can be consumed. A rotten strawberry poisons the consumer for
 * 1 damage per turn over 3 turns; a fresh one heals 1 HP per turn over 2 turns.
 *
 * @author Teresa Hung
 * @version 1.0
 * @since 2026-10-03
 */
public class RawStrawberry extends Product implements Revivable {
    /**
     * Creates a strawberry.
     *
     * @param rotten true if the strawberry is rotten
     */
    public RawStrawberry(boolean rotten) {
        super(rotten ? "Rotten Strawberry" : "Strawberry", 's');
        if (rotten) {
            enableAbility(FoodAbility.IS_ROTTEN);
        }
    }

    /**
     * Creates a fresh strawberry to replace this one, e.g. when a Reviving Potion
     * splashes nearby.
     *
     * @return a new, non-rotten strawberry
     */
    @Override
    public Item revive() {
        return new RawStrawberry(false);
    }

    /**
     * Applies a rotting status if this strawberry is rotten, otherwise a healing status.
     *
     * @param actor the actor consuming the strawberry
     * @return a String description of the consume action
     */
    @Override
    public String consume(Actor actor) {
        if (hasAbility(FoodAbility.IS_ROTTEN)) {
            actor.addStatus(new Rotting(3));
        } else {
            actor.addStatus(new Healing(2));
        }
        return actor + " consumed " + this;
    }
}
