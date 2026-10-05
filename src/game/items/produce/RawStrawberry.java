package game.items.produce;

import edu.monash.fit2099.engine.actors.Actor;
import game.capabilities.FoodAbility;
import game.statuses.Healing;
import game.statuses.Rotting;

public class RawStrawberry extends Product {
    /**
     * Constructor.RawStrawberry
     */
    public RawStrawberry(boolean rotten) {
        super(rotten ? "Rotten Strawberry" : "Strawberry", 's');
        if (rotten) {
            enableAbility(FoodAbility.IS_ROTTEN);
        }
    }

    @Override
    public String consume(Actor actor) {
        if (hasAbility(FoodAbility.IS_ROTTEN)) {
            actor.addStatus(new Rotting(3));
        } else {
            actor.addStatus(new Healing(2));
        }
        return actor + "consumed" + this;
    }


}
