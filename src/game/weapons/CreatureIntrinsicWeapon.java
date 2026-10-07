package game.weapons;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.weapons.IntrinsicWeapon;

import java.util.Objects;
import java.util.Random;

/**
 * An intrinsic weapon for hostile creatures with a configurable exact hit rate.
 */
public class CreatureIntrinsicWeapon extends IntrinsicWeapon {

    private final Random random;

    /**
     * Creates a creature weapon using normal game randomness.
     *
     * @param damage the damage dealt on a successful attack
     * @param verb the verb describing the attack
     * @param hitRate the percentage chance to hit, from 0 to 100
     * @param name the weapon's name
     */
    public CreatureIntrinsicWeapon(int damage, String verb, int hitRate, String name) {
        this(damage, verb, hitRate, name, new Random());
    }

    /**
     * Creates a creature weapon using an injected random number generator.
     *
     * @param damage the damage dealt on a successful attack
     * @param verb the verb describing the attack
     * @param hitRate the percentage chance to hit, from 0 to 100
     * @param name the weapon's name
     * @param random the random number generator used for hit checks
     */
    public CreatureIntrinsicWeapon(int damage, String verb, int hitRate,
                                   String name, Random random) {
        super(damage, verb, hitRate, name);

        if (hitRate < 0 || hitRate > 100) {
            throw new IllegalArgumentException(
                    "Hit rate must be between 0 and 100."
            );
        }

        this.random = Objects.requireNonNull(random);
    }

    /**
     * Attacks the target using the configured damage and hit rate.
     *
     * @param attacker the actor performing the attack
     * @param target the actor being attacked
     * @param map the map where the attack occurs
     * @return a description of the attack result
     */
    @Override
    public String attack(Actor attacker, Actor target, GameMap map) {
        if (this.random.nextInt(100) >= this.hitRate) {
            return attacker + " misses " + target + ".";
        }

        target.hurt(this.damage);

        return String.format(
                "%s %s %s for %d damage",
                attacker,
                this.verb,
                target,
                this.damage
        );
    }
}