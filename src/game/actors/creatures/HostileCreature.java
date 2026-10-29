package game.actors.creatures;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.actions.DoNothingAction;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.behaviours.Behaviour;
import edu.monash.fit2099.engine.displays.Display;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.behaviours.AttackBehaviour;
import game.behaviours.WanderBehaviour;
import game.capabilities.ActorAbility;
import game.capabilities.AttackReactive;
import game.statuses.Blinded;

import java.util.Map;
import java.util.TreeMap;

/**
 * Base class for hostile creatures that act according to prioritised behaviours.
 *
 * <p>All hostile creatures can attack an adjacent farmer and otherwise wander.
 * Subclasses can add additional behaviours and override their reaction to being
 * attacked without changing the shared hostile-creature logic.
 */
public abstract class HostileCreature extends Actor implements AttackReactive {

    /**
     * Behaviours available to this hostile creature, ordered by priority.
     */
    private final Map<Integer, Behaviour<Actor, Action>> behaviours = new TreeMap<>();

    /**
     * Constructor.
     *
     * @param name the hostile creature's name
     * @param displayChar the character representing the hostile creature
     * @param hitPoints the hostile creature's maximum health
     */
    protected HostileCreature(String name, char displayChar, int hitPoints) {
        super(name, displayChar, hitPoints);
        this.enableAbility(ActorAbility.HOSTILE);
        this.addBehaviour(1, new AttackBehaviour());
        this.addBehaviour(999, new WanderBehaviour());
    }

    /**
     * Adds a behaviour with the given priority.
     * Lower priority numbers are considered first.
     *
     * @param priority the behaviour priority
     * @param behaviour the behaviour to add
     */
    protected void addBehaviour(int priority, Behaviour<Actor, Action> behaviour) {
        this.behaviours.put(priority, behaviour);
    }

    /**
     * Selects the first action produced by this creature's behaviours.
     *
     * @param actions available actions for this turn
     * @param lastAction the action performed on the previous turn
     * @param map the map containing the creature
     * @param display the display used for game output
     * @return the selected action, or a do-nothing action when no behaviour acts
     */
    @Override
    public Action playTurn(ActionList actions, Action lastAction, GameMap map, Display display) {
        if (!this.isConscious()) {
            this.unconscious(map);
            return new DoNothingAction();
        }

        // Blinded HostileCreature not allowed to move
        if (this.hasStatus(Blinded.class)) return new DoNothingAction();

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
     * Provides the default reaction for a hostile creature when attacked.
     * Subclasses can override this to provide creature-specific effects.
     *
     * @param attacker the actor performing the attack
     * @param map the map where the attack occurs
     * @param targetLocation the hostile creature's location
     * @return an empty description when there is no special reaction
     */
    @Override
    public String reactToAttack(Actor attacker, GameMap map, Location targetLocation) {
        return "";
    }
}
