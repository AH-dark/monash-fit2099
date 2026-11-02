package game.statuses;

import edu.monash.fit2099.engine.GameEntity;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.Location;
import game.capabilities.GroundAbility;

/**
 * A burn that damages its victim every turn for a fixed number of turns.
 *
 * <p>The strength and the length of the burn are both supplied by whatever started
 * the fire, so the weak burn left by a teleportation circle and the fierce burn left
 * by an exploding geode are the same class with different numbers.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by:
 */
public class Burning extends TimedStatus {

    private final int damagePerTurn;

    /**
     * Constructor.
     *
     * @param damagePerTurn damage dealt to the victim each turn
     * @param duration how many turns the burn lasts
     */
    public Burning(int damagePerTurn, int duration) {
        super(duration);
        this.damagePerTurn = damagePerTurn;
    }

    /**
     * Applies the burn for this turn, unless the victim's current ground extinguishes
     * burning (see {@link GroundAbility#EXTINGUISHING}), in which case the burn is put
     * out immediately instead of dealing its damage.
     *
     * <p>Checking the ground here, before any damage is dealt, is what lets a victim
     * who is already down to the burn's exact damage survive by stepping onto
     * extinguishing ground: the map ticks actor statuses before it ticks grounds, so a
     * ground-side cure applied after the fact would always be one turn too late.
     *
     * @param currEntity the entity carrying this burn
     * @param location the location of that entity
     */
    @Override
    public void tickStatus(GameEntity currEntity, Location location) {
        if (location.getGround().hasAbility(GroundAbility.EXTINGUISHING)) {
            setRemainingTurns(0);
            return;
        }
        super.tickStatus(currEntity, location);
    }

    /**
     * Burns the victim for this turn.
     *
     * @param victim the actor carrying this burn
     */
    @Override
    protected void applyEffect(Actor victim) {
        victim.hurt(damagePerTurn);
    }

    /**
     * Describes the burn.
     *
     * @return the name of this status
     */
    @Override
    public String toString() {
        return "Burning";
    }
}
