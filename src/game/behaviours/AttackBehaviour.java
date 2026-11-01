package game.behaviours;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.behaviours.Behaviour;
import edu.monash.fit2099.engine.positions.Exit;
import edu.monash.fit2099.engine.positions.Location;
import edu.monash.fit2099.engine.weapons.Weapon;
import game.actions.AttackAction;
import game.capabilities.ActorAbility;
import game.statuses.Blinded;

/**
 * A behaviour that attacks an adjacent farmer using the actor's intrinsic weapon.
 *
 * <p>If no farmer is adjacent, the actor has no intrinsic weapon, or the actor is
 * Blinded, this behaviour produces no action so that lower-priority behaviours
 * (such as wandering) can run instead.
 */
public class AttackBehaviour implements Behaviour<Actor, Action> {

    /**
     * Creates an attack behaviour with no additional state.
     */
    public AttackBehaviour() {
    }

    /**
     * Searches adjacent locations for the farmer and creates an attack action.
     *
     * @param entity the actor performing this behaviour
     * @param location the actor's current location
     * @return an attack action when the farmer is adjacent and the actor is not
     *     Blinded, otherwise null
     */
    @Override
    public Action operate(Actor entity, Location location) {
        if (entity.hasStatus(Blinded.class)) {
            return null;
        }

        Weapon weapon = entity.getIntrinsicWeapon();

        if (weapon == null) {
            return null;
        }

        for (Exit exit : location.getExits()) {
            Actor target = exit.getDestination().getActor();

            if (target != null && target.hasAbility(ActorAbility.FARMER)) {
                return new AttackAction(target, weapon, exit.getName());
            }
        }

        return null;
    }
}
