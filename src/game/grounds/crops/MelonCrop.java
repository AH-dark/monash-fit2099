package game.grounds.crops;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.positions.Ground;
import edu.monash.fit2099.engine.positions.Location;
import edu.monash.fit2099.engine.statistics.StatisticOperations;
import game.grounds.Dirt;
import game.items.produce.RawMelon;
import game.behaviours.SpreadBehaviour;

import java.util.Random;

/**
 * A melon crop that can be watered and harvested at any time.
 *
 * @author Teresa Hung
 * @version 1.0
 * @since 2026-10-06
 */
public class MelonCrop extends WaterableCrop {
    /**
     * Number of times the crop has been watered.
     */
    private int wateredAmount;

    /**
     * Creates a melon crop.
     */
    public MelonCrop() {
        this(new Random());
    }

    /**
     * Creates a melon crop with an injectable source for watering and harvesting.
     *
     * @param random the source deciding its chance-based outcomes
     */
    MelonCrop(Random random) {
        super('M', "Melon", random);

        // Mature melon crops spread a new sprout every 20 turns.
        addBehaviour(1, new SpreadBehaviour(
                20,
                100,
                MelonSprout::new
        ));
    }

    /**
     * Returns the stamina cost of harvesting this crop.
     *
     * @return the harvest stamina cost (5)
     */
    @Override
    public int harvestStaminaCost() {
        return 5;
    }

    /**
     * Removes the crop; there is a 50% chance it explodes, dealing 20 minus the
     * watering count (never negative) to every actor on and around the crop.
     * Otherwise one melon is added to the harvester's inventory.
     *
     * @param actor the actor harvesting the crop
     * @param location the location of this crop
     * @return a string message of the harvest result
     */
    @Override
    public String harvest(Actor actor, Location location) {
        location.setGround(new Dirt());

        if (random.nextInt(100) < 50) {
            int damage = Math.max(0, 20 - wateredAmount);
            explode(location, damage);
            return actor + " harvests " + this + " and it exploded";
        }

        actor.getInventory().add(new RawMelon());
        return actor + " harvests " + this;
    }

    /**
     * Damages every actor on and around the crop location.
     *
     * @param crop the location of the exploding crop
     * @param damage the damage amount it deals
     */
    private void explode(Location crop, int damage) {
        if (crop.containsAnActor()) {
            crop.getActor().hurt(damage);
        }
        for (Location adjacent : crop.getNearbyLocations(1)) {
            if (adjacent.containsAnActor()) {
                adjacent.getActor().hurt(damage);
            }
        }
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
     * Called when an actor waters this crop.
     * There is a 50% chance the actor's maximum stamina increases by 1.
     *
     * @param actor the actor watering the crop
     * @param location the location of this crop
     * @return an empty string
     */
    @Override
    public String wateredBy(Actor actor, Location location) {
        if (random.nextInt(100) < 50) {
            actor.modifyStatisticMaximum(ActorStatistics.STAMINA, StatisticOperations.INCREASE, 1);
        }
        return "";
    }

    /**
     * Returns the stamina cost of watering this crop.
     *
     * @return the watering stamina cost (1)
     */
    @Override
    public int waterStaminaCost() {
        return 1;
    }

    /**
     * Returns the amount the actor is healed by watering this crop.
     *
     * @return 0, as watering a melon does not heal
     */
    @Override
    public int waterHealAmount() {
        return 0;
    }
}
