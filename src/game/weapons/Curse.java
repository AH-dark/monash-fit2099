package game.weapons;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.positions.GameMap;
import game.statuses.Rotting;

/**
 * The Witch's curse. It is cast from a distance, and on a hit it also inflicts
 * Rotting on the target, refreshing any Rotting they already have instead of stacking.
 */
public class Curse extends CreatureIntrinsicWeapon {
    public static final int DAMAGE = 5;
    public static final int HIT_RATE = 80; // Percentage chance (0-100) that the curse hits.
    public static final int ROTTING_TURNS = 3;

    /**
     * Constructor for the Witch's Curse.
     */
    public Curse() {
        super(DAMAGE, "curses", HIT_RATE, "Curse");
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
            for (Rotting existing : target.statusesOf(Rotting.class)) {
                target.removeStatus(existing);
            }
            target.addStatus(new Rotting(ROTTING_TURNS));
            result += ", and " + target + " starts to rot";
        }
        return result;
    }
}
