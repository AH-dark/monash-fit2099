package game.grounds.crops;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.Ground;
import edu.monash.fit2099.engine.positions.Location;
import game.capabilities.FoodAbility;
import game.grounds.Dirt;
import game.items.produce.RawStrawberry;
import game.behaviours.ProduceBehaviour;

import java.util.List;
import java.util.Random;

/**
 * A strawberry crop that can be watered and harvested at any time.
 *
 * <p>Every watering drops two strawberries on independently chosen adjacent tiles,
 * and every harvest adds two strawberries to the harvester's inventory. Each of these
 * strawberries has a 50% chance of being rotten.
 *
 * @author Teresa Hung
 * @version 1.1
 * @since 2026-10-03
 */
public class StrawberryCrop extends WaterableCrop {
    private static final int STAMINA_COST = 1;
    private static final int STRAWBERRIES_PER_YIELD = 2;
    private static final int ROTTEN_CHANCE = 50;
    private static final int BASE_REMOVAL_CHANCE = 50;

    /**
     * Number of times the crop has been watered.
     */
    private int wateredAmount;

    /**
     * Creates a strawberry crop.
     */
    public StrawberryCrop() {
        this(new Random());
    }

    /**
     * Creates a strawberry crop with an injectable source for its chance-based outcomes.
     *
     * @param random the source deciding rot, placement and removal
     */
    public StrawberryCrop(Random random) {
        super('S', "Strawberry crop", random);
        enableAbility(FoodAbility.CAN_ROT);

        addBehaviour(1, new ProduceBehaviour(
                5,
                rng -> new RawStrawberry(rollRotten(ROTTEN_CHANCE))
        ));
    }

    /**
     * Returns the stamina cost of harvesting this crop.
     *
     * @return the harvest stamina cost (1)
     */
    @Override
    public int harvestStaminaCost() {
        return STAMINA_COST;
    }

    /**
     * Adds two strawberries to the harvester's inventory, each with a 50% chance of
     * being rotten. The crop is then removed with a chance of 50% minus the number
     * of times it has been watered, never below zero.
     *
     * @param actor the actor harvesting the crop
     * @param location the location of this crop
     * @return a message describing the harvest result
     */
    @Override
    public String harvest(Actor actor, Location location) {
        for (int i = 0; i < STRAWBERRIES_PER_YIELD; i++) {
            actor.getInventory().add(newStrawberry());
        }
        int removalChance = Math.max(0, BASE_REMOVAL_CHANCE - wateredAmount);
        if (random.nextInt(100) < removalChance) {
            location.setGround(new Dirt());
            return actor + " harvests two strawberries and the " + this + " is destroyed.";
        }
        return actor + " harvests two strawberries from the " + this + ".";
    }

    /**
     * Records one more watering.
     *
     * @return this crop, which stays in place
     */
    @Override
    public Ground wateredResult() {
        wateredAmount++;
        return this;
    }

    /**
     * Returns the stamina cost of watering this crop.
     *
     * @return the watering stamina cost (1)
     */
    @Override
    public int waterStaminaCost() {
        return STAMINA_COST;
    }

    /**
     * Returns the amount the actor is healed by watering this crop.
     *
     * @return 0, as watering a strawberry crop does not heal
     */
    @Override
    public int waterHealAmount() {
        return 0;
    }

    /**
     * Drops two strawberries around the crop. Each lands on an adjacent tile chosen
     * independently, so both may share a tile.
     *
     * @param actor the actor watering the crop
     * @param location the location of this crop
     * @return a message describing the dropped strawberries
     */
    @Override
    public String wateredBy(Actor actor, Location location) {
        List<Location> nearby = location.getNearbyLocations(1);
        if (nearby.isEmpty()) {
            return "";
        }
        for (int i = 0; i < STRAWBERRIES_PER_YIELD; i++) {
            nearby.get(random.nextInt(nearby.size())).addItem(newStrawberry());
        }
        return "Two strawberries fall around the " + this + ".";
    }

    /**
     * Creates a strawberry with a 50% chance of being rotten.
     *
     * @return the new strawberry
     */
    private RawStrawberry newStrawberry() {
        return new RawStrawberry(rollRotten(ROTTEN_CHANCE));
    }
}
