package game.items.produce;

import edu.monash.fit2099.engine.GameEntity;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.capabilities.Status;
import edu.monash.fit2099.engine.positions.Location;
import edu.monash.fit2099.engine.statistics.StatisticOperations;
import game.capabilities.FoodAbility;
import game.capabilities.Rottenable;
import game.statuses.Healing;
import game.statuses.Rotting;

public class RawStrawberry extends Product {
    /**
     * Constructor.RawStrawberry
     */
    public RawStrawberry() {
        super("Strawberry", 's');

    }

    @Override
    public String consume(Actor actor) {
        if (hasAbility(FoodAbility.IS_ROTTEN)) {
            actor.addStatus(new Rotting(3));
        } else {
            actor.addStatus(new Healing(2));
        }
        return actor + "Consumed" + this;
    }


}
