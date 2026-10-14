package game.grounds.crops;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.Ground;
import edu.monash.fit2099.engine.positions.Location;
import game.grounds.Dirt;
import game.grounds.Puddle;
import game.items.produce.RawCauliflower;

import java.util.Random;

/**
 * A cauliflower crop that can only be harvested after five waterings.
 *
 * @author Teresa Hung
 * @version 1.0
 * @since 2026-10-06
 */
public class CauliflowerCrop extends WaterableCrop {
    /**
     * Number of times the crop has been watered.
     */
    private int wateredAmount;

    /**
     * Creates a cauliflower crop.
     */
    public CauliflowerCrop() {
        this(new Random());
    }

    /**
     * Creates a cauliflower with an injectable source for watering and harvesting.
     *
     * @param random the source deciding its chance-based outcomes
     */
    public CauliflowerCrop(Random random) {
        super('C', "Cauliflower", random);
    }

    /**
     * Returns the stamina cost of harvesting this crop.
     *
     * @return the harvest stamina cost (3)
     */
    @Override
    public int harvestStaminaCost() {
        return 3;
    }

    /**
     * Reports whether the crop has received its five required waterings.
     *
     * @return true after at least five waterings
     */
    @Override
    public boolean canHarvest() {
        return wateredAmount >= 5;
    }

    /**
     * Fails with a message until the crop has been watered five times. Once ready,
     * the crop is removed and there is a 50% chance a cauliflower is added to the
     * harvester's inventory; otherwise the harvest yields nothing.
     *
     * @param actor the actor harvesting the crop
     * @param location the location of this crop
     * @return a string message of the harvest result
     */
    @Override
    public String harvest(Actor actor, Location location) {
        if (!canHarvest()) {
            return actor + " can't harvest " + this + " yet";
        }
        location.setGround(new Dirt());

        if (random.nextInt(100) < 50) {
            actor.getInventory().add(new RawCauliflower());
            return actor + " harvests " + this;
        }
        return actor + " failed to harvest " + this;
    }

    /**
     * Records one more watering.
     *
     * @return this crop
     */
    @Override
    public Ground wateredResult() {
        wateredAmount++;
        return this;
    }

    /**
     * 50% chance every adjacent non-crop ground becomes a puddle.
     *
     * @param actor the actor watering the crop
     * @param location the location of this crop
     * @return a string message of the water result
     */
    @Override
    public String wateredBy(Actor actor, Location location) {
        if (random.nextInt(100) < 50) {
            for (Location adjacent : location.getNearbyLocations(1)) {
                if (adjacent.getGroundAs(Crop.class) == null) {
                    adjacent.setGround(new Puddle());
                }
            }
            return "Nearby ground is watered";
        }
        return "";
    }

    /**
     * Returns the stamina cost of watering this crop.
     *
     * @return the watering stamina cost (2)
     */
    @Override
    public int waterStaminaCost() {
        return 2;
    }

    /**
     * Returns the amount the actor is healed by watering this crop.
     *
     * @return 0, as watering a cauliflower does not heal
     */
    @Override
    public int waterHealAmount() {
        return 0;
    }
}
