package game.weapons;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.positions.GameMap;
import game.statuses.Rotting;

import java.util.Random;

/**
 * The Witch's curse. It is cast from a distance, and on a hit it also inflicts
 * Rotting on the target, refreshing any Rotting they already have instead of stacking.
 */
public class Curse extends CreatureIntrinsicWeapon {
    /** The damage dealt by a successful curse. */
    public static final int DAMAGE = 5;
    /** The percentage chance (0-100) that the curse hits. */
    public static final int HIT_RATE = 80;
    /** How many turns the Rotting inflicted by a hit lasts. */
    public static final int ROTTING_TURNS = 3;

    /**
     * Constructor for the Witch's Curse.
     */
    public Curse() {
        this(new Random());
    }

    /**
     * Constructor with an injectable random source, so tests can force a hit or a miss.
     *
     * @param random the source deciding whether the curse hits
     */
    public Curse(Random random) {
        super(DAMAGE, "curses", HIT_RATE, "Curse", random);
    }

    /**
     * Attacks the target as a normal intrinsic weapon, then inflicts Rotting if the
     * curse actually hit.
     *
     * @param attacker the actor casting the curse
     * @param target   the actor being cursed
     * @param map      the map the attack happens on
     * @return a description of the attack
     */
    @Override
    public String attack(Actor attacker, Actor target, GameMap map) {
        int healthBefore = target.getStatistic(ActorStatistics.HEALTH);
        String result = super.attack(attacker, target, map);

        if (target.getStatistic(ActorStatistics.HEALTH) < healthBefore) {
            Rotting.applyTo(target, ROTTING_TURNS);
            result += ", and " + target + " starts to rot";
        }
        return result;
    }
}
