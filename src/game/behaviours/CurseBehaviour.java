package game.behaviours;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.behaviours.Behaviour;
import edu.monash.fit2099.engine.positions.Location;
import edu.monash.fit2099.engine.weapons.Weapon;
import game.actions.AttackAction;
import game.capabilities.ActorAbility;
import game.statuses.Blinded;

/**
 * Curses the Farmer from a distance: if a Farmer is within range, attack them
 * with the creature's intrinsic weapon without needing to be next to them.
 */
public class CurseBehaviour implements Behaviour<Actor, Action> {

    /** How far (in tiles) the curse reaches. */
    public static final int RANGE = 2;

    /**
     * Constructor for a CurseBehaviour.
     */
    public CurseBehaviour() {
    }

    /**
     * Returns an attack on the first Farmer found within range, or null if there is none.
     *
     * @param entity   the creature doing the cursing
     * @param location where the creature is
     * @return an attack action, or null if no Farmer is in range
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
        for (Location tile : location.getNearbyLocations(RANGE)) {
            Actor target = tile.getActor();
            if (target != null && target.hasAbility(ActorAbility.FARMER)) {
                return new AttackAction(target, weapon, "from afar");
            }
        }
        return null;
    }
}
