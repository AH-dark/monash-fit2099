package game.actions;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.capabilities.Breakable;
import game.capabilities.ToolAbility;

/**
 * Breaks a breakable ground or item, provided the actor carries a breaking tool.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by:
 */
public class BreakAction extends Action {
    private final Breakable target;
    private final Location epicentre;

    /**
     * Constructor for a target whose location is already known.
     *
     * @param target the thing to break
     * @param epicentre the location the consequences are centred on
     */
    public BreakAction(Breakable target, Location epicentre) {
        this.target = target;
        this.epicentre = epicentre;
    }

    /**
     * Constructor for a carried target, whose epicentre is the actor's own location.
     *
     * @param target the thing to break
     */
    public BreakAction(Breakable target) {
        this(target, null);
    }

    /**
     * Breaks the target when the actor carries a breaking tool.
     *
     * <p>This action knows nothing about rocks, copper nodes, or geodes; it only knows
     * that something breakable is in reach. A new breakable thing, or a new tool that
     * grants the breaking ability, therefore needs no change here.
     *
     * @param actor the actor performing the action
     * @param map the map containing the actor
     * @return the result of attempting to break the target
     */
    @Override
    public String execute(Actor actor, GameMap map) {
        if (!actor.hasAbility(ToolAbility.CAN_BREAK)) {
            return actor + " needs a Pickaxe to break the " + target + ".";
        }
        Location centre = epicentre != null ? epicentre : map.locationOf(actor);
        return target.breakApart(actor, centre);
    }

    /**
     * Describes the break action in the menu.
     *
     * @param actor the actor selecting the action
     * @return the menu description
     */
    @Override
    public String menuDescription(Actor actor) {
        return actor + " breaks the " + target;
    }
}
