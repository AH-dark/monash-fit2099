package game.grounds.crops;

import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.Ground;
import edu.monash.fit2099.engine.positions.Location;
import game.actions.HarvestAction;
import game.capabilities.FoodAbility;
import game.capabilities.Harvestable;
import game.statuses.Revived;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * A harvestable crop ground with an injectable random source.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by:
 */
public abstract class Crop extends Ground implements Harvestable {
    /**
     * Random source used by crop-specific harvest behavior.
     */
    protected final Random random;

    /**
     * Constructor using an injectable random source.
     *
     * @param displayChar the crop display character
     * @param name the crop name
     * @param random the random source
     */
    protected Crop(char displayChar, String name, Random random) {
        super(displayChar, name);
        this.random = random;
        this.enableAbility(FoodAbility.CANT_CONVERT);
    }

    /**
     * Returns a harvest action for a crop on or adjacent to the actor.
     *
     * @param actor the actor that may interact with this crop
     * @param location the location containing this crop
     * @param direction the direction from the actor, or empty when underfoot
     * @return the available crop actions
     */
    @Override
    public ActionList allowableActions(Actor actor, Location location, String direction) {
        ActionList actions = new ActionList();
        actions.add(new HarvestAction(location, this, direction));
        return actions;
    }

    /**
     * Plants a new crop on a random tile next to origin that does not already hold a crop.
     *
     * @param origin the location to plant around (the merchant's location)
     * @param newCrop the crop to plant
     * @return the location it was planted on, or null if every adjacent tile already holds a crop
     */
    protected Location plantNear(Location origin, Crop newCrop) {
        List<Location> free = new ArrayList<>(origin.getNearbyLocations(1));
        // instanceof is the only way to ask "is this ground a crop" here
        free.removeIf(tile -> tile.getGround() instanceof Crop);
        if (free.isEmpty()) {
            return null;
        }
        Location spot = free.get(random.nextInt(free.size()));
        spot.setGround(newCrop);
        return spot;
    }

    /**
     * Rolls whether a newly produced item is rotten. A crop that is Revived
     * never produces rotten produce while the status lasts.
     *
     * @param rottenChance the percentage chance (0-100) that the produce is rotten
     * @return true if the produce should be rotten
     */
    protected boolean rollRotten(int rottenChance) {
        return !hasStatus(Revived.class) && random.nextInt(100) < rottenChance;
    }
}
