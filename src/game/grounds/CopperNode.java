package game.grounds;

import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.Ground;
import edu.monash.fit2099.engine.positions.Location;
import game.actions.BreakAction;
import game.capabilities.Breakable;
import game.capabilities.Chargeable;
import game.items.minerals.CopperOre;

/**
 * A copper node embedded in the mines, which can be broken with a pickaxe.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by:
 */
public class CopperNode extends Ground implements Breakable {

    /**
     * Constructor.
     */
    public CopperNode() {
        super('n', "Copper node");
    }

    /**
     * Copper nodes cannot be entered; they have to be broken open first.
     *
     * @param actor the actor attempting to enter
     * @return always false
     */
    @Override
    public boolean canActorEnter(Actor actor) {
        return false;
    }

    /**
     * Offers a break action to an actor who can reach this copper node.
     *
     * @param actor the actor querying actions
     * @param location the location of this copper node
     * @param direction the direction of this node from the actor
     * @return the available break action
     */
    @Override
    public ActionList allowableActions(Actor actor, Location location, String direction) {
        ActionList actions = new ActionList();
        actions.add(new BreakAction(this, location));
        return actions;
    }

    /**
     * Breaks the node, dropping copper ore and electrifying the surrounding ground.
     *
     * <p>The charge is offered to every neighbouring ground through the
     * {@link Chargeable} contract, so grounds unable to hold a charge are simply
     * skipped and a future ground that can hold one joins in without any change here.
     *
     * @param actor the actor doing the breaking
     * @param epicentre the location of this copper node
     * @return a description of what happened
     */
    @Override
    public String breakApart(Actor actor, Location epicentre) {
        epicentre.setGround(new Dirt());
        epicentre.addItem(new CopperOre());

        int charged = 0;
        for (Location nearby : epicentre.getNearbyLocations(1)) {
            Chargeable chargeable = nearby.getGroundAs(Chargeable.class);
            if (chargeable != null) {
                chargeable.applyCharge();
                charged++;
            }
        }

        String result = actor + " breaks the Copper node and a Copper ore comes loose.";
        if (charged > 0) {
            result += " Electricity crackles across the surrounding ground.";
        }
        return result;
    }
}
