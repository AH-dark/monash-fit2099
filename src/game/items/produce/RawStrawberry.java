package game.items.produce;

import edu.monash.fit2099.engine.actors.Actor;
import game.capabilities.FoodAbility;
import game.statuses.Healing;
import game.statuses.Rotting;

/**
 * produce.RawStrawberry
 * A class represents strawberry items that actor harvested
 *
 * @author Teresa Hung
 * @version 1.0
 * @since 2026-10-03
 */
public class RawStrawberry extends Product {
    /**
     * Constructor.RawStrawberry
     * If rotten, applies is_rotten
     */
    public RawStrawberry(boolean rotten) {
        super(rotten ? "Rotten Strawberry" : "Strawberry", 's');
        if (rotten) {
            enableAbility(FoodAbility.IS_ROTTEN);
        }
    }

    /**
     * Consume strawberry
     * If is rotten, actor gets rotting status
     * If not, actor gets healing status
     *
     * @param actor the actor consuming the cauliflower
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
