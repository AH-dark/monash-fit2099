package game.behaviours;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.behaviours.Behaviour;
import edu.monash.fit2099.engine.positions.Exit;
import edu.monash.fit2099.engine.positions.Location;
import edu.monash.fit2099.engine.weapons.Weapon;
import game.actions.AttackAction;
import game.capabilities.ActorAbility;

/**
 * A behaviour that attacks an adjacent farmer using the actor's intrinsic weapon.
 *
 * <p>If no farmer is adjacent, or the actor has no intrinsic weapon,
 * this behaviour produces no action so that lower-priority behaviours can run.
 */
public class AttackBehaviour implements Behaviour<Actor, Action> {

    /**
     * Searches adjacent locations for the farmer and creates an attack action.
     *
     * @param entity the actor performing this behaviour
     * @param location the actor's current location
     * @return an attack action when the farmer is adjacent, otherwise null
     */
    @Override
    public Action operate(Actor entity, Location location) {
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
