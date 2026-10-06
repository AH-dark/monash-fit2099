package game.actions;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import edu.monash.fit2099.engine.statistics.StatisticOperations;
import game.capabilities.Harvestable;

/**
 * Harvests a crop on or adjacent to the farmer when enough stamina is available.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by:
 */
public class HarvestAction extends Action {
    private final Location target;
    private final Harvestable crop;
    private final String direction;

    /**
     * Constructor.
     *
     * @param target the location containing the crop
     * @param crop the crop capability that provides the harvest behavior
     * @param direction the direction from the farmer to the crop, or empty when underfoot
     */
    public HarvestAction(Location target, Harvestable crop, String direction) {
        this.target = target;
        this.crop = crop;
        this.direction = direction;
    }

    /**
     * Harvests the target crop when the actor has enough stamina.
     *
     * @param actor the actor performing the action
     * @param map the map containing the actor
     * @return the result of attempting to harvest the crop
     */
    @Override
    public String execute(Actor actor, GameMap map) {
        if (!crop.canHarvest()) {
            return crop.harvest(actor, target);
        }
        if (actor.getStatistic(ActorStatistics.STAMINA) >= crop.harvestStaminaCost()) {
            actor.modifyStatistic(
                    ActorStatistics.STAMINA,
                    StatisticOperations.DECREASE,
                    crop.harvestStaminaCost()
            );
            return crop.harvest(actor, target);
        }
        return "You are too tired to harvest this crop.";
    }

    /**
     * Describes the harvest action in the menu.
     *
     * @param actor the actor selecting the action
     * @return the menu description
     */
    @Override
    public String menuDescription(Actor actor) {
        return actor + " harvests the crop"
                + (direction.isEmpty() ? "" : " to the " + direction);
    }
}
