package game.grounds;

import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.Ground;
import edu.monash.fit2099.engine.positions.Location;
import game.actions.TillAction;
import game.actions.WaterAction;
import game.capabilities.GroundAbility;
import game.capabilities.Tillable;
import game.capabilities.Waterable;

/**
 * A class that represents dirt.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by:
 *
 */
public class Dirt extends Ground implements Tillable, Waterable {

    /**
     * Constructor.Dirt
     */
    public Dirt() {
        super('.', "Dirt");
        this.enableAbility(GroundAbility.ENRICHABLE);
    }

    /**
     * Creates soil when this dirt is tilled.
     *
     * @return a new soil ground
     */
    @Override
    public Ground tilledResult() {
        return new Soil();
    }

    /**
     * Creates a puddle when this dirt is watered.
     *
     * @return a new puddle ground
     */
    @Override
    public Ground wateredResult() {
        return new Puddle();
    }

    /**
     * Returns the stamina cost of watering dirt.
     *
     * @return the watering stamina cost (2)
     */
    @Override
    public int waterStaminaCost() {
        return 2;
    }

    /**
     * Returns the amount the actor is healed by watering dirt.
     *
     * @return 0, as watering dirt does not heal
     */
    @Override
    public int waterHealAmount() {
        return 0;
    }

    /**
     * Dirt has no extra watering side effect.
     *
     * @param actor the actor watering the dirt
     * @param location the location of this dirt
     * @return an empty string
     */
    @Override
    public String wateredBy(Actor actor, Location location) {
        return "";
    }

    /**
     * Returns actions available for this dirt location.
     *
     * @param actor the actor considering the actions
     * @param location the dirt location
     * @param direction the direction of the dirt from the actor
     * @return till and water actions when the actor is standing on this dirt
     */
    @Override
    public ActionList allowableActions(Actor actor, Location location, String direction) {
        ActionList actions = new ActionList();
        if (direction.isEmpty()) {
            actions.add(new TillAction(location, this));
            actions.add(new WaterAction(location, this));
        }
        return actions;
    }
}
