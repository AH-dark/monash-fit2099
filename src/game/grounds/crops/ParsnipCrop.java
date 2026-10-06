package game.grounds.crops;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.positions.Ground;
import edu.monash.fit2099.engine.positions.Location;
import edu.monash.fit2099.engine.statistics.StatisticOperations;
import game.capabilities.Buyable;
import game.grounds.Dirt;
import game.items.produce.RawParsnip;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * A parsnip crop that yields a parsnip and may scatter another nearby.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by:
 */
public class ParsnipCrop extends WaterableCrop implements Buyable{
    private final int cost = 250;
    /**
     * Constructor using a new random source.
     */
    public ParsnipCrop() {
        super('P', "Parsnip crop");
    }

    /**
     * Constructor using an injectable random source.
     *
     * @param random the random source
     */
    public ParsnipCrop(Random random) {
        super('P', "Parsnip crop", random);
    }
    private int wateredAmount;
    /**
     * Returns the stamina required to harvest a parsnip crop.
     *
     * @return one stamina point
     */
    @Override
    public int harvestStaminaCost() {
        return 1;
    }

    /**
     * Harvests one parsnip and may scatter another onto a nearby tile.
     *
     * @param actor the actor harvesting the crop
     * @param location the location containing this crop
     * @return the harvest success text
     */
    @Override
    public String harvest(Actor actor, Location location) {
        actor.getInventory().add(new RawParsnip());
        location.setGround(new Dirt());
        if (random.nextBoolean()) {
            List<Location> nearby = location.getNearbyLocations(1);
            if (!nearby.isEmpty()) {
                Location dropTile = nearby.get(random.nextInt(nearby.size()));
                dropTile.addItem(new RawParsnip());
            }
        }
        return actor + " harvests a Parsnip.";
    }

    @Override
    public Ground wateredResult() {
        wateredAmount++;
        int removeChance = Math.min(100, 10 + wateredAmount);
        if (random.nextInt(100) < removeChance) {
            return new Dirt();
        }
        return this;
    }

    @Override
    public int waterStaminaCost() {
        return 1;
    }

    @Override
    public int waterHealAmount() {
        return 20;
    }

    @Override
    public String wateredBy(Actor actor, Location location) {
        return "";
    }

    /**
     * Returns the item's cost.
     *
     * @return the cost of the item
     */
    @Override
    public int getCost() {
        return cost;
    }

    /**
     * Performs the item's behavior when bought.
     *
     * @param actor    the actor buying the item
     * @param location the merchant's location
     * @return a message describing the buying outcome
     */
    @Override
    public String buy(Actor actor, Location location) {
        Location cropLocation = plantNear(location, new ParsnipCrop(random));
        if (cropLocation == null) {
            actor.modifyStatistic(ActorStatistics.MANA, StatisticOperations.INCREASE, cost);
            return "The Merchant could not plant a Parsnip crop. The farmer's coins were refunded.";
        }
        List<Location> around = cropLocation.getNearbyLocations(1);
        for (int i = 0; i < 3 && !around.isEmpty(); i++) {
            around.get(random.nextInt(around.size())).addItem(new RawParsnip());
        }
        return "The farmer bought a Parsnip crop and 3 Parsnips were dropped around it.";
    }
}
