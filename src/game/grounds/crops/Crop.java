package game.grounds.crops;

import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.Ground;
import edu.monash.fit2099.engine.positions.Location;
import game.actions.HarvestAction;
import game.actions.WaterAction;
import game.capabilities.FoodAbility;
import game.capabilities.Harvestable;
import game.capabilities.Waterable;

import java.util.Random;

/**
 * A harvestable crop ground with an injectable random source.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by:
 */
public abstract class Crop extends Ground implements Harvestable, Waterable {
    /** Random source used by crop-specific harvest behavior. */
    protected final Random random;

    /**
     * Constructor using a new random source.
     *
     * @param displayChar the crop display character
     * @param name the crop name
     */
    protected Crop(char displayChar, String name) {
        this(displayChar, name, new Random());
    }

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
        actions.add(new WaterAction(location, this));
        return actions;
    }
}
