package game.grounds.crops;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.positions.Ground;
import edu.monash.fit2099.engine.positions.Location;
import edu.monash.fit2099.engine.statistics.StatisticOperations;
import game.grounds.Dirt;
import game.items.produce.RawTomato;

import java.util.Random;

/**
 * A tomato crop that yields tomatoes and increases maximum stamina.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by:
 */
public class TomatoCrop extends Crop {
    /**
     * Constructor using a new random source.
     */
    public TomatoCrop() {
        super('T', "Tomato crop");
    }

    /**
     * Constructor using an injectable random source.
     *
     * @param random the random source
     */
    public TomatoCrop(Random random) {
        super('T', "Tomato crop", random);
    }

    /**
     * Returns the stamina required to harvest a tomato crop.
     *
     * @return two stamina points
     */
    @Override
    public int harvestStaminaCost() {
        return 2;
    }

    /**
     * Harvests two tomatoes and increases the actor's maximum stamina.
     *
     * @param actor the actor harvesting the crop
     * @param location the location containing this crop
     * @return the harvest success text
     */
    @Override
    public String harvest(Actor actor, Location location) {
        actor.getInventory().add(new RawTomato());
        actor.getInventory().add(new RawTomato());
        location.setGround(new Dirt());
        actor.modifyStatisticMaximum(
                ActorStatistics.STAMINA,
                StatisticOperations.INCREASE,
                1
        );
        return actor + " harvests a Tomato.";
    }

    @Override
    public Ground wateredResult() {
        return null;
    }

    @Override
    public int waterStaminaCost() {
        return 0;
    }

    @Override
    public int waterHealAmount() {
        return 0;
    }

    @Override
    public String wateredBy(Actor actor, Location location) {
        return "";
    }
}
