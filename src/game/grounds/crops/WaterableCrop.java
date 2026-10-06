package game.grounds.crops;

import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.Location;
import game.actions.WaterAction;
import game.capabilities.Waterable;
import java.util.Random;

/**
 * Represents a crop that can be watered.
 */
public abstract class WaterableCrop extends Crop implements Waterable {

    /**
     * Constructs a waterable crop with the given display character and name.
     * @param displayChar character used to display the crop on the map
     * @param name name of the waterable crop
     */
    protected WaterableCrop(char displayChar, String name) {
        super(displayChar, name);
    }

    /**
     * Constructs a waterable crop with the given display character, name, and random generator.
     * @param displayChar character used to display the crop on the map
     * @param name name of the crop
     * @param random random generator used by the crop
     */
    protected WaterableCrop(char displayChar, String name, Random random) {
        super(displayChar, name, random);
    }
    /**
     * Returns the actions that an actor can perform on this crop.
     * @param actor the actor interacting with the crop
     * @param location the location of this crop
     * @param direction direction from the actor to the crop
     * @return a list of allowable actions
     */
    @Override
    public ActionList allowableActions(Actor actor, Location location, String direction) {
        ActionList actions = super.allowableActions(actor, location, direction);
        actions.add(new WaterAction(location, this));
        return actions;
    }
}