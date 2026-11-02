package game.actors.creatures.mossback;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.displays.Display;
import edu.monash.fit2099.engine.positions.GameMap;
import game.capabilities.ActorAbility;
import game.weapons.CreatureIntrinsicWeapon;

/**
 * A territorial farm creature with four environment-driven states and 60 starting HP.
 *
 * <p>Camouflaged is its initial state. Each executed turn selects at most one
 * transition, applies its entry effect, then performs the new state's ordinary
 * behaviour. State objects are owned by each creature, never shared globally.
 */
public class Mossback extends Actor {
    private MossbackState state = new CamouflagedState();

    /**
     * Creates a mossback with a ten-damage vine attack and the hostile targeting role.
     */
    public Mossback() {
        super("Mossback", 'B', 60);
        enableAbility(ActorAbility.HOSTILE);
        setIntrinsicWeapon(new CreatureIntrinsicWeapon(10, "whips", 100, "Vines"));
    }

    /**
     * Reports the name of the state this creature is currently in.
     *
     * @return the name of the currently active state
     */
    public String stateName() {
        return state.name();
    }

    /**
     * @return the state used by this creature's turn action
     */
    MossbackState state() {
        return state;
    }

    /**
     * Records the state selected by this creature's turn action.
     *
     * @param next the state selected from the current state's outgoing rules
     */
    void changeState(MossbackState next) {
        state = next;
    }

    /**
     * Defers all observations and effects until the engine executes the turn action.
     *
     * @param actions engine-provided actions
     * @param lastAction the previous action
     * @param map the current map
     * @param display the game display
     * @return the action that advances this creature's state and behaviour
     */
    @Override
    public Action playTurn(ActionList actions, Action lastAction, GameMap map, Display display) {
        return new MossbackTurnAction(this);
    }
}
