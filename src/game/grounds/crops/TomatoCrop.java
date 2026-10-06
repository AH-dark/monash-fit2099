package game.grounds.crops;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.positions.Ground;
import edu.monash.fit2099.engine.positions.Location;
import edu.monash.fit2099.engine.statistics.StatisticOperations;
import game.capabilities.Buyable;
import game.grounds.Dirt;
import game.items.produce.RawTomato;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class TomatoCrop extends Crop implements Buyable {
    private final int cost = 500;
    private int lastCost;

    /**
     * Constructor of a Tomato Crop
     *
     */
    public TomatoCrop() {
        super('T', "Tomato crop");
    }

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

    /**
     * Returns the cost of the tomato crop for the current purchase.
     * There is a 50% chance that the crop is free.
     *
     * @return 500 coins or 0 coins
     */
    @Override
    public int getCost() {
        lastCost = random.nextBoolean()? cost : 0;
        return lastCost;
    }

    /**
     * Plants the tomato crop at a random valid location adjacent to the Merchant.
     * If no valid location is available, the purchase cost is refunded.
     *
     * @param actor the actor buying the crop
     * @param location the Merchant's location
     * @return a message describing the buying outcome
     */
    @Override
    public String buy(Actor actor, Location location) {
        Location spot = plantNear(location, new TomatoCrop());
        if (spot == null) {
            // refunds lastCost, which is 0 for a free crop
            actor.modifyStatistic(ActorStatistics.MANA, StatisticOperations.INCREASE, lastCost);
            return "The Merchant could not plant a Tomato crop nearby. The farmer's coins were refunded.";
        }
        if (lastCost == 0) {
            return "The Merchant is generous and planted a Tomato crop without payment.";
        }
        return "The farmer paid " + lastCost + " coins and the Merchant planted a Tomato crop.";
    }
}

