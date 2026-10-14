package game.actors.creatures.mossback;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.behaviours.Behaviour;
import edu.monash.fit2099.engine.positions.Location;
import game.behaviours.CreatureSurroundings;

/**
 * Defines a deterministic transition, a one-off entry effect and an ordinary turn.
 */
interface MossbackState extends Behaviour<Actor, Action> {
    /**
     * @return the state name used in the turn log
     */
    String name();

    /**
     * Selects one outgoing transition without changing the world.
     *
     * @param surroundings the environment observed at the start of the action
     * @return this instance to stay, or the next state to enter
     */
    MossbackState next(CreatureSurroundings surroundings);

    /**
     * Applies an entry effect exactly once, before selecting the ordinary action.
     *
     * @param creature the creature entering this state
     * @param location its location
     * @return a description of the immediate effect
     */
    String enter(Actor creature, Location location);
}
