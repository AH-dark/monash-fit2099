package game.actions;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Ground;
import edu.monash.fit2099.engine.positions.Location;
import edu.monash.fit2099.engine.statistics.StatisticOperations;
import game.capabilities.ToolAbility;
import game.capabilities.Waterable;

/**
 * Waters ground beneath the farmer when the required tool and stamina are available.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by: Teresa Hung
 */
public class WaterAction extends Action {
    private final Location target;
    private final Waterable waterable;

    /**
     * Constructor.
     *
     * @param target the location containing the ground to water
     * @param waterable the ground capability that provides the watered result
     */
    public WaterAction(Location target, Waterable waterable) {
        this.target = target;
        this.waterable = waterable;
    }

    /**
     * Waters the target ground when the actor has a watering can and enough stamina.
     *
     * @param actor the actor performing the action
     * @param map the map containing the actor
     * @return the result of attempting to water the ground
     */
    @Override
    public String execute(Actor actor, GameMap map) {
        Ground originalGround = target.getGround();
        if (actor.hasAbility(ToolAbility.CAN_WATER)
                && actor.getStatistic(ActorStatistics.STAMINA) >= waterable.waterStaminaCost()) {
            actor.modifyStatistic(ActorStatistics.STAMINA, StatisticOperations.DECREASE, waterable.waterStaminaCost());
            actor.heal(waterable.waterHealAmount());
            String sideEffect = waterable.wateredBy(actor, target);
            Ground wateredGround = waterable.wateredResult();
            target.setGround(wateredGround);
            String result = actor + " waters " + originalGround + " into " + wateredGround + ".";
            return sideEffect.isEmpty() ? result : result + " " + sideEffect;
        }
        return "You are either too tired to water " + originalGround
                + " or don't have a Watering Can to water " + originalGround + ".";
    }

    /**
     * Describes the water action in the menu.
     *
     * @param actor the actor selecting the action
     * @return the menu description
     */
    @Override
    public String menuDescription(Actor actor) {
        return actor + " waters " + target.getGround();
    }
}
