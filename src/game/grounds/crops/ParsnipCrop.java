package game.grounds.crops;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.positions.Ground;
import edu.monash.fit2099.engine.positions.Location;
import edu.monash.fit2099.engine.statistics.StatisticOperations;
import game.capabilities.Buyable;
import game.grounds.Dirt;
import game.items.produce.RawParsnip;
import java.util.List;

/**
 * A parsnip crop that yields a parsnip and may scatter another nearby.
 */
public class ParsnipCrop extends WaterableCrop implements Buyable{
    private static final int COST = 250;
    private static final int HARVEST_STAMINA_COST = 1;
    private static final int WATER_STAMINA_COST = 1;
    private static final int WATER_HEAL_AMOUNT = 20;
    /**
     * Constructor using an injectable random source.
     *
     */
    public ParsnipCrop() {
        super('P', "Parsnip crop");
    }
    private int wateredAmount;
    /**
     * Returns the stamina required to harvest a parsnip crop.
     *
     * @return the stamina required to harvest a parsnipcrop
     */
    @Override
    public int harvestStaminaCost() {
        return HARVEST_STAMINA_COST;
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
            scatterParsnips(location, 1);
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
        return WATER_STAMINA_COST;
    }

    @Override
    public int waterHealAmount() {
        return WATER_HEAL_AMOUNT;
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
        return COST;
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
        Location cropLocation = plantNear(location, new ParsnipCrop());
        if (cropLocation == null) {
            actor.modifyStatistic(ActorStatistics.MANA, StatisticOperations.INCREASE, COST);
            return "The Merchant could not plant a Parsnip crop. The farmer's coins were refunded.";
        }
        scatterParsnips(cropLocation, 3);
        return "The farmer bought a Parsnip crop and 3 Parsnips were dropped around it.";
    }

    private void scatterParsnips(Location around, int count) {
        List<Location> nearby = around.getNearbyLocations(1);
        for (int i = 0; i < count && !nearby.isEmpty(); i++) {
            nearby.get(random.nextInt(nearby.size())).addItem(new RawParsnip());
        }
    }

}
