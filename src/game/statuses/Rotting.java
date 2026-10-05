package game.statuses;

import edu.monash.fit2099.engine.GameEntity;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.capabilities.Status;
import edu.monash.fit2099.engine.positions.Location;
import edu.monash.fit2099.engine.statistics.StatisticOperations;

public class Rotting implements Status {

    private int duration;
    // In the future healing might heal for x turns
    public Rotting(int duration) {
        this.duration = duration;
    }

    @Override
    public void tickStatus(GameEntity gameEntity, Location location) {
        gameEntity.modifyStatistic(ActorStatistics.HEALTH, StatisticOperations.DECREASE, 1);
        duration--;
    }

    @Override
    public boolean isStatusActive() {
        return duration == 0;
    }

    @Override
    public String toString() {
        return "Rotting";
    }

}
