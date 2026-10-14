package game.actors.animals;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.actions.DoNothingAction;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.behaviours.Behaviour;
import edu.monash.fit2099.engine.displays.Display;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.behaviours.WanderBehaviour;
import game.capabilities.Feedable;

import java.util.Map;
import java.util.TreeMap;

/**
 * A base class for animals that act according to prioritised behaviours.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by:
 */
public abstract class Animal extends Actor implements Feedable {
    /**
     * Behaviours available to this animal, ordered by priority.
     */
    protected final Map<Integer, Behaviour<Actor, Action>> behaviours = new TreeMap<>();

    /**
     * Constructor.
     *
     * @param name the animal's name
     * @param displayChar the character representing the animal
     * @param hitPoints the animal's maximum health
     */
    protected Animal(String name, char displayChar, int hitPoints) {
        super(name, displayChar, hitPoints);
        this.behaviours.put(999, new WanderBehaviour());
    }

    /**
     * Selects the first action produced by the animal's behaviours.
     *
     * @param actions available actions for this turn
     * @param lastAction the action performed on the previous turn
     * @param map the map containing the animal
     * @param display the display used for game output
     * @return the selected action, or a do-nothing action when no behaviour acts
     */
    @Override
    public Action playTurn(ActionList actions, Action lastAction, GameMap map, Display display) {
        if (!this.isConscious()) {
            this.unconscious(map);
            return new DoNothingAction();
        }
        Location location = map.locationOf(this);
        for (Behaviour<Actor, Action> behaviour : this.behaviours.values()) {
            Action action = behaviour.operate(this, location);
            if (action != null) {
                return action;
            }
        }
        return new DoNothingAction();
    }

    /**
     * Returns the animal's display name without health information.
     *
     * @return the animal's name
     */
    @Override
    public String toString() {
        return this.name;
    }
}
