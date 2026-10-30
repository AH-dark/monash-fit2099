package game.actions;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.GameMap;

import java.util.Objects;

/**
 * Sends a bird away from the map, either because someone shooed it or because it
 * decided to leave on its own.
 */
public class FlyAwayAction extends Action {
    private final Actor bird;

    /**
     * Creates an action that sends a bird away.
     *
     * @param bird the bird that leaves
     */
    public FlyAwayAction(Actor bird) {
        this.bird = Objects.requireNonNull(bird);
    }

    @Override
    public String execute(Actor actor, GameMap map) {
        map.removeActor(bird);
        if (actor == bird) {
            return bird + " flies away from the farm.";
        }
        return actor + " shoos " + bird + " away from the farm.";
    }

    @Override
    public String menuDescription(Actor actor) {
        return actor + " shoos " + bird + " away";
    }
}
