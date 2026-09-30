package game.actors;

import game.weapons.CreatureIntrinsicWeapon;

import java.util.Random;

/**
 * A hostile bat found in the mines.
 */
public class Bat extends HostileCreature {

    private static final int HIT_POINTS = 50;
    private static final int DAMAGE = 35;
    private static final int HIT_RATE = 90;

    /**
     * Creates a bat using normal game randomness.
     */
    public Bat() {
        this(new Random());
    }

    /**
     * Creates a bat using an injected random number generator.
     * Package-private to support deterministic testing.
     *
     * @param random the random number generator used by the bat's weapon
     */
    Bat(Random random) {
        super("Bat", 'b', HIT_POINTS);

        this.setIntrinsicWeapon(
                new CreatureIntrinsicWeapon(
                        DAMAGE,
                        "bites",
                        HIT_RATE,
                        "fangs",
                        random
                )
        );
    }
}