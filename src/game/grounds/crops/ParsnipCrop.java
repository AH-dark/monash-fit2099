package game.grounds.crops;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.Ground;
import edu.monash.fit2099.engine.positions.Location;
import game.capabilities.Buyable;
import game.capabilities.TradeResult;
import game.grounds.Dirt;
import game.items.produce.RawParsnip;
import game.behaviours.ProduceBehaviour;

import java.util.List;
import java.util.Random;

/**
 * A parsnip crop that yields a parsnip and may scatter another nearby.
 */
public class ParsnipCrop extends WaterableCrop implements Buyable {
    private static final int COST = 250;
    private static final int HARVEST_STAMINA_COST = 1;
    private static final int WATER_STAMINA_COST = 1;
    private static final int WATER_HEAL_AMOUNT = 20;
    private int wateredAmount;

    /**
     * Constructor using an injectable random source.
     *
     */
    public ParsnipCrop() {
        this(new Random());
    }

    /**
     * Creates a parsnip crop with an injectable source for watering, harvesting and buying.
     *
     * @param random the source deciding its chance-based outcomes
     */
    ParsnipCrop(Random random) {
        super('P', "Parsnip crop", random);

        addBehaviour(1, new ProduceBehaviour(
                15,
                rng -> new RawParsnip()
        ));
    }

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

    /**
     * Records one more watering, after which the crop is ruined and replaced by dirt
     * with a chance of 10% plus the number of times it has been watered.
     *
     * @return dirt if the crop is ruined, otherwise this crop
     */
    @Override
    public Ground wateredResult() {
        wateredAmount++;
        int removeChance = Math.min(100, 10 + wateredAmount);
        if (random.nextInt(100) < removeChance) {
            return new Dirt();
        }
        return this;
    }

    /**
     * Returns the stamina cost of watering this crop.
     *
     * @return the watering stamina cost (1)
     */
    @Override
    public int waterStaminaCost() {
        return WATER_STAMINA_COST;
    }

    /**
     * Returns the amount the actor is healed by watering this crop.
     *
     * @return the healing amount (20)
     */
    @Override
    public int waterHealAmount() {
        return WATER_HEAL_AMOUNT;
    }

    /**
     * Parsnip crops have no extra watering side effect.
     *
     * @param actor the actor watering the crop
     * @param location the location of this crop
     * @return an empty string
     */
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
     * @param actor the actor buying the item
     * @param location the merchant's location
     * @return a message describing the buying outcome
     */
    @Override
    public TradeResult buy(Actor actor, Location location) {
        Location cropLocation = plantNear(location, new ParsnipCrop());
        if (cropLocation == null) {
            return new TradeResult(0, "The Merchant could not plant a Parsnip crop.");
        }
        scatterParsnips(cropLocation, 3);
        return new TradeResult(COST, "The farmer bought a Parsnip crop and 3 Parsnips were dropped around it.");
    }

    private void scatterParsnips(Location around, int count) {
        List<Location> nearby = around.getNearbyLocations(1);
        for (int i = 0; i < count && !nearby.isEmpty(); i++) {
            nearby.get(random.nextInt(nearby.size())).addItem(new RawParsnip());
        }
    }

}
