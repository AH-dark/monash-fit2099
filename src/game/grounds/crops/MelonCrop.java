package game.grounds.crops;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.positions.Ground;
import edu.monash.fit2099.engine.positions.Location;
import edu.monash.fit2099.engine.statistics.StatisticOperations;
import game.grounds.Dirt;
import game.items.produce.RawMelon;

/**
 * crops.MelonCrop
 * A class represents Melon crops in ground that is harvestable and waterable
 *
 * @author Teresa Hung
 * @version 1.0
 * @since 2026-10-06
 */
public class MelonCrop extends WaterableCrop{
    //private attribute
    /**
     * Location of the crop
     */
    private Location location;
    /**
     * Amount the crop is watered
     */
    private int wateredAmount;

    /**
     * Constructor.StrawberryCrop
     */
    public MelonCrop() {
        super('M', "Melon");
    }

    /**
     * Stamina cost for harvest actions
     * @return cost 5
     */
    @Override
    public int harvestStaminaCost() {
        return 5;
    }

    /**
     * 50% chance of the crop exploding when harvest
     * Base damage to nearby actors 20, decrease when watered more
     *
     * If didnt explode, add one melon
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
     * Explode if actor is on and acound the crop
     *
     * @param crop the crop exploding
     * @param damage the damage amount it deals
     */
    private void explode(Location crop, int damage) {
        if (crop.containsAnActor()) {
            crop.getActor().hurt(damage);
        }
        for (Location adjacent : crop.getNearbyLocations(1)) {
            if  (adjacent.containsAnActor()) {
                adjacent.getActor().hurt(damage);
            }
        }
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
     * Called when an actor waters this crop
     * 50% chance increase actor max stamina by 1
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
     * Stamina cost for water actions
     * @return cost 1
     */
    @Override
    public int waterStaminaCost() {
        return 1;
    }

    /**
     * healing amount for water actions
     * @return cost 0
     */
    @Override
    public int waterHealAmount() {
        return 0;
    }
}
