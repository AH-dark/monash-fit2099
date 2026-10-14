package game.actors.creatures;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.Exit;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.weapons.CreatureIntrinsicWeapon;

import java.util.Objects;
import java.util.Random;

/**
 * A hostile cave ghost found in the mines.
 *
 * <p>The cave ghost has 250 hit points and attacks for 25 damage with a 75% hit rate.
 * If an attack kills it, the cave ghost explodes and deals 50 damage to every actor
 * standing on an adjacent tile.
 */
public class CaveGhost extends HostileCreature {

    private static final int HIT_POINTS = 250;
    private static final int DAMAGE = 25;
    private static final int HIT_RATE = 75;
    private static final int EXPLOSION_DAMAGE = 50;

    /**
     * Creates a cave ghost using normal game randomness.
     */
    public CaveGhost() {
        this(new Random());
    }

    /**
     * Creates a cave ghost using an injected random number generator.
     * Package-private to support deterministic testing.
     *
     * @param weaponRandom random generator used by the ghost's weapon
     */
    CaveGhost(Random weaponRandom) {
        super("Cave Ghost", 'G', HIT_POINTS);

        this.setIntrinsicWeapon(
                new CreatureIntrinsicWeapon(
                        DAMAGE,
                        "haunts",
                        HIT_RATE,
                        "spectral attack",
                        Objects.requireNonNull(weaponRandom)
                )
        );
    }

    /**
     * Explodes when an attack causes this cave ghost to become unconscious.
     *
     * @param attacker the actor performing the attack
     * @param map the map where the attack occurs
     * @param targetLocation the cave ghost's location
     * @return a description of the explosion, or an empty string if still conscious
     */
    @Override
    public String reactToAttack(Actor attacker, GameMap map, Location targetLocation) {
        if (this.isConscious()) {
            return "";
        }

        StringBuilder result = new StringBuilder(
                this + " explodes, dealing "
                        + EXPLOSION_DAMAGE
                        + " damage to adjacent actors."
        );

        for (Exit exit : targetLocation.getExits()) {
            Actor adjacentActor = exit.getDestination().getActor();

            if (adjacentActor != null) {
                adjacentActor.hurt(EXPLOSION_DAMAGE);

                if (!adjacentActor.isConscious()) {
                    result.append(System.lineSeparator())
                            .append(adjacentActor.unconscious(map));
                }
            }
        }

        return result.toString();
    }
}
