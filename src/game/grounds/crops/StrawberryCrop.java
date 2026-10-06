package game.grounds.crops;

import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.Ground;
import edu.monash.fit2099.engine.positions.Location;
import game.grounds.Dirt;
import game.items.produce.RawStrawberry;

import java.util.List;

/**
 * crops.StrawberryCrop
 * A class represents Strawberry crops in ground that is harvestable and waterable
 *
 * @author Teresa Hung
 * @version 1.0
 * @since 2026-10-03
 */
public class StrawberryCrop extends WaterableCrop {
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
    public StrawberryCrop() {
        super('S', "StrawberryCrop");
    }

    /**
     * Stamina cost for harvest actions
     * @return cost 1
     */
    @Override
    public int harvestStaminaCost() {
        return 1;
    }

    /**
     * Adds two strawberry with 50% chances of being rotten to inventory
     * Base 50% chance of the crop being removed, chances decrease if watered more
     *
     * @param actor the actor harvesting the crop
     * @param location the location of this crop
     * @return a string message of the harvest result
     */
    @Override
    public String harvest(Actor actor, Location location) {
        actor.getInventory().add(new RawStrawberry(random.nextInt(100) < 50));
        actor.getInventory().add(new RawStrawberry(random.nextInt(100) < 50));

        int cropRemoveChance = Math.max(0, 50 - wateredAmount);
        if (random.nextInt(100) < cropRemoveChance) {
            location.setGround(new Dirt());
        }
        return actor + " harvests " + this;
    }

    /**
     *  Increase amount watered by 1 everytime watered
     *  Drop two strawberry on the ground
     *  @return this crop
     */
    @Override
    public Ground wateredResult() {
        wateredAmount++;
        dropStrawberry();
        dropStrawberry();
        return this;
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

    /**
    * Called when an actor waters this crop
    * Strawberry crops have no extra effect on the actor or surroundings.
    *
    * @param actor the actor watering the crop
    * @param location the location of this crop
    * @return an empty string, as there is no extra message
    */
    @Override
    public String wateredBy(Actor actor, Location location) {
        return "";
    }

    /**
     *  Drop strawberry at adjacent locations of the crop
     *  Chance of being rotten
     */
    private void dropStrawberry() {
        List<Location> nearby = location.getNearbyLocations(1);
        if (!nearby.isEmpty()) {
            RawStrawberry strawberry = new RawStrawberry(random.nextInt(100) < 50);
            nearby.get(random.nextInt(nearby.size())).addItem(strawberry);
        }
    }

    /**
     * Returns the actions available for this crop.
     * Also records the crop's location so that strawberries can be dropped
     * around it when it is watered.
     *
     * @param actor the actor doing the actions
     * @param location the location of this crop
     * @param direction the direction of the crop from the actor
     * @return the list of actions available
     */
    @Override
    public ActionList allowableActions(Actor actor, Location location, String direction) {
        this.location = location;
        return super.allowableActions(actor, location, direction);
    }
}
