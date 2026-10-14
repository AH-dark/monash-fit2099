package game.statuses;

import edu.monash.fit2099.engine.GameEntity;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.capabilities.Status;
import edu.monash.fit2099.engine.positions.Location;

/**
 * An electrical charge held by a ground, shocking whoever stands on it.
 *
 * <p>Unlike a timed status this one never wears off, so an actor is shocked for as
 * long as they remain on the charged ground.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by:
 */
public class Charged implements Status {

    /**
     * Damage inflicted on an actor standing on charged ground each turn.
     */
    public static final int DEFAULT_SHOCK_DAMAGE = 20;

    private final int damagePerTurn;

    /**
     * Constructor using the default shock damage.
     */
    public Charged() {
        this(DEFAULT_SHOCK_DAMAGE);
    }

    /**
     * Constructor allowing the shock damage to be chosen.
     *
     * @param damagePerTurn damage dealt each turn to an actor standing here
     */
    public Charged(int damagePerTurn) {
        this.damagePerTurn = damagePerTurn;
    }

    /**
     * Shocks whoever is standing on the charged ground this turn.
     *
     * @param currEntity the ground holding this charge
     * @param location the location of that ground
     */
    @Override
    public void tickStatus(GameEntity currEntity, Location location) {
        Actor occupant = location.getActor();
        if (occupant != null) {
            occupant.hurt(damagePerTurn);
        }
    }

    /**
     * A charge stays on the ground indefinitely.
     *
     * @return always true
     */
    @Override
    public boolean isStatusActive() {
        return true;
    }

    /**
     * Describes the charge.
     *
     * @return the name of this status
     */
    @Override
    public String toString() {
        return "Charged";
    }
}
