package game.actors.creatures.mossback;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.actions.DoNothingAction;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.behaviours.CreatureSurroundings;
import game.behaviours.WanderBehaviour;
import game.statuses.Blinded;

/**
 * Executes a single state transition and the resulting state's ordinary behaviour.
 */
final class MossbackTurnAction extends Action {
    private final Mossback creature;

    /**
     * Binds the action to its stateful actor.
     *
     * @param creature the creature taking this turn
     */
    MossbackTurnAction(Mossback creature) {
        this.creature = creature;
    }

    /**
     * Wanders while blinded; otherwise observes transitions before ordinary behaviour.
     *
     * @param actor the acting mossback
     * @param map the map containing the creature
     * @return transition and ordinary action descriptions, including the current state
     */
    @Override
    public String execute(Actor actor, GameMap map) {
        if (!creature.isConscious()) {
            return creature.unconscious(map);
        }
        Location location = map.locationOf(creature);
        if (creature.hasStatus(Blinded.class)) {
            Action wander = new WanderBehaviour().operate(creature, location);
            if (wander == null) {
                wander = new DoNothingAction();
            }
            return "[" + creature.stateName() + "] " + wander.execute(creature, map);
        }
        MossbackState previous = creature.state();
        MossbackState next = previous.next(new CreatureSurroundings(creature, location));
        String transition = "";
        if (next != previous) {
            creature.changeState(next);
            transition = creature + ": " + previous.name() + " -> " + next.name() + ". "
                    + next.enter(creature, location) + " ";
        }
        Action ordinary = next.operate(creature, location);
        if (ordinary == null) {
            ordinary = new DoNothingAction();
        }
        return transition + "[" + next.name() + "] " + ordinary.execute(creature, map);
    }

    @Override
    public String menuDescription(Actor actor) {
        return creature + " observes its surroundings";
    }
}
