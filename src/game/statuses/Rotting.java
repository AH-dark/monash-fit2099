package game.statuses;

import edu.monash.fit2099.engine.GameEntity;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.capabilities.Status;
import edu.monash.fit2099.engine.positions.Location;
import edu.monash.fit2099.engine.statistics.StatisticOperations;


/**
 * statuses.Rotting
 * A status that damages actors for a fixed number of turns
 * representing the effect of eating rotten items
 *
 * @author Teresa Hung
 * @version 1.0
 * @since 2026-10-03
 */
public class Rotting implements Status {

    //private attribute
    /**
     * Number of turns the status will stay
     */
    private int duration;
    // In the future healing might heal for x turns
    /**
     * Constructor.Rotting
     * Creates a rotting status that lasts for a duration
     *
     * @param duration the number of turns the status stays active
     */
    public Rotting(int duration) {
        this.duration = duration;
    }

    /**
     * Applies the rotting effect for one turn
     * Decreases the entity's health by 1 and deduct the duration by 1.
     *
     * @param gameEntity the actor affected by this status
     * @param location the location of the actor
     */
    @Override
    public void tickStatus(GameEntity gameEntity, Location location) {
        gameEntity.modifyStatistic(ActorStatistics.HEALTH, StatisticOperations.DECREASE, 1);
        duration--;
    }

    /**
     * Checks whether this status is still active
     *
     * @return true while the status should be, false if it has expired
     */
    @Override
    public boolean isStatusActive() {
        return duration == 0;
    }

    /**
     * Returns the name of this status
     *
     * @return the string "Rotting"
     */
    @Override
    public String toString() {
        return "Rotting";
    }

}
