package game.statuses;

import edu.monash.fit2099.engine.GameEntity;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.capabilities.Status;
import edu.monash.fit2099.engine.positions.Location;
import edu.monash.fit2099.engine.statistics.StatisticOperations;

/**
 * statuses.Healing
 * A status that heal actors for a fixed number of turns
 * representing the effect of eating heal items
 *
 * @author Teresa Hung
 * @version 1.0
 * @since 2026-10-03
 */
public class Healing implements Status {

    //private attribute
    /**
     * Number of turns the status will stay
     */
    private int duration;
// In the future healing might heal for x turns
    /**
     * Constructor.Healing
     * Creates a healing status that lasts for a duration
     *
     * @param duration the number of turns the status stays active
     */
    public Healing(int duration) {
        this.duration = duration;
    }

    /**
     * Applies the healing effect for one turn
     * Increase the entity's health by 1 and deduct the duration by 1.
     *
     * @param gameEntity the actor affected by this status
     * @param location the location of the actor
     */
    @Override
    public void tickStatus(GameEntity gameEntity, Location location) {
        gameEntity.modifyStatistic(ActorStatistics.HEALTH, StatisticOperations.INCREASE, 1);
        duration--;
    }

    /**
     * Checks whether this status is still active
     *
     * @return true while the status should be, false if it has expired
     */
    @Override
    public boolean isStatusActive() {
        return duration > 0;
    }

    /**
     * Returns the name of this status
     *
     * @return the string "Healing"
     */
    @Override
    public String toString() {
        return "Healing";
    }

}
