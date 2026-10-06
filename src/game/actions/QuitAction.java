package game.actions;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.GameMap;

/**
 * Removes the farmer from the valley and ends the game.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by:
 */
public class QuitAction extends Action {
    /**
     * Constructor.
     */
    public QuitAction() {
    }

    /**
     * Removes the farmer from the map.
     *
     * @param actor the actor leaving the valley
     * @param map the map containing the actor
     * @return the result of leaving the valley
     */
    @Override
    public String execute(Actor actor, GameMap map) {
        String farewell = actor + " leaves the valley.";
        map.removeActor(actor);
        return farewell;
    }

    /**
     * Describes the quit action in the menu.
     *
     * @param actor the actor selecting the action
     * @return the menu description
     */
    @Override
    public String menuDescription(Actor actor) {
        return actor + " leaves the valley";
    }
}
