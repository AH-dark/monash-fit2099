package game.support;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.actions.DoNothingAction;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.displays.Display;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.statistics.BaseStatistic;

/**
 * A minimal actor used in tests, with directly controllable stamina.
 */
public class TestFarmer extends Actor {
    /**
     * Creates a test farmer with full health and the given stamina.
     *
     * @param stamina the starting and maximum stamina
     */
    public TestFarmer(int stamina) {
        super("Test Bob", '@', 100);
        this.addNewStatistic(ActorStatistics.STAMINA, new BaseStatistic(stamina));
    }

    /**
     * Never selects an action; tests drive actions directly.
     *
     * @param actions available actions
     * @param lastAction the previous action
     * @param map the current map
     * @param display the display
     * @return a do-nothing action
     */
    @Override
    public Action playTurn(ActionList actions, Action lastAction, GameMap map, Display display) {
        return new DoNothingAction();
    }

    /**
     * Returns the farmer's display name.
     *
     * @return the farmer's name
     */
    @Override
    public String toString() {
        return this.name;
    }
}
