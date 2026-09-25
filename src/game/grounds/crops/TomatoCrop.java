package game.grounds.crops;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.positions.Location;
import edu.monash.fit2099.engine.statistics.StatisticOperations;
import game.capabilities.Buyable;
import game.grounds.Dirt;
import game.items.produce.RawTomato;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * A tomato crop that yields tomatoes and increases maximum stamina.
 */
public class TomatoCrop extends Crop implements Buyable {
    private final int cost = 500;
    private int lastCost;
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
    public int staminaCost() {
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
        if (lastCost == 0) {
            return "The Merchant is generous and requires no payment to plant the " + this.getClass().getSimpleName();
        }
        List<Location> nearby = new ArrayList<>(location.getNearbyLocations(1));
        // instanceof is necessary to check whether an adjacent location is occupied by a Crop.
        nearby.removeIf(tile -> tile.getGround() instanceof Crop);
        // if nearby location all occupied
        if (nearby.isEmpty()) {
            actor.modifyStatistic(
                    ActorStatistics.MANA,
                    StatisticOperations.INCREASE,
                    lastCost
            );
            return "The Merchant could not plant a TomatoCrop nearby. "
                    + "The farmer's coins were refunded.";
        }
        Location cropLocation = nearby.get(random.nextInt(nearby.size()));
        cropLocation.setGround(new TomatoCrop(random));
        return "The farmer paid " + cost + " coins and bought a " + this.getClass().getSimpleName();
    }
}
