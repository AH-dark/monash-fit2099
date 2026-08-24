package game.actions;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Ground;
import edu.monash.fit2099.engine.positions.Location;
import edu.monash.fit2099.engine.statistics.StatisticOperations;
import game.capabilities.Tillable;
import game.capabilities.ToolAbility;

/**
 * Tills ground beneath the farmer when the required tool and stamina are available.
 * Created by:
 *
 * @author AH-dark
 * Modified by:
 */
public class TillAction extends Action {
    private final Location target;
    private final Tillable tillable;

    /**
     * Constructor.
     *
     * @param target the location containing the ground to till
     * @param tillable the ground capability that provides the tilled result
     */
    public TillAction(Location target, Tillable tillable) {
        this.target = target;
        this.tillable = tillable;
    }

    /**
     * Tills the target ground when the actor has a hoe and enough stamina.
     *
     * @param actor the actor performing the action
     * @param map the map containing the actor
     * @return the result of attempting to till the ground
     */
    @Override
    public String execute(Actor actor, GameMap map) {
        Ground originalGround = target.getGround();
        if (actor.hasAbility(ToolAbility.CAN_TILL)
                && actor.getStatistic(ActorStatistics.STAMINA) >= 2) {
            actor.modifyStatistic(ActorStatistics.STAMINA, StatisticOperations.DECREASE, 2);
            Ground tilledGround = tillable.tilledResult();
            target.setGround(tilledGround);
            return "Farmer Bob tills " + originalGround + " into " + tilledGround + ".";
        }
        return "You are either too tired to till " + originalGround
                + " or don't have a Hoe to till " + originalGround + ".";
    }

    /**
     * Describes the till action in the menu.
     *
     * @param actor the actor selecting the action
     * @return the menu description
     */
    @Override
    public String menuDescription(Actor actor) {
        return "Farmer Bob tills " + target.getGround();
    }
}
