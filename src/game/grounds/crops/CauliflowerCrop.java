package game.grounds.crops;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.Ground;
import edu.monash.fit2099.engine.positions.Location;
import game.grounds.Dirt;
import game.grounds.Puddle;
import game.items.produce.RawCauliflower;
import java.util.Random;

/**
 * crops.CauliflowerCrop
 * A class represents Cauliflower crops in ground that is harvestable and waterable
 *
 * @author Teresa Hung
 * @version 1.0
 * @since 2026-10-06
 */
public class CauliflowerCrop extends WaterableCrop {
    //private attribute
    /**
     * Amount the crop is watered
     */
    private int wateredAmount;

    /**
     * Constructor.CauliflowerCrop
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
     * Stamina cost for harvest actions
     *  @return cost 3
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
     * Checks if cauliflower has been watered at least 5 times
     * If yes, 50% chance of successful harvesting, adds one cauliflower to inventory
     * If failed, actor gets nothing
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
     *  Increase amount watered by 1 everytime watered
     *  @return this crop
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
     * Stamina cost for water actions
     *  @return cost 2
     */
    @Override
    public int waterStaminaCost() {
        return 2;
    }
    /**
     * healing amount for water actions
     *  @return cost 0
     */
    @Override
    public int waterHealAmount() {
        return 0;
    }
}
