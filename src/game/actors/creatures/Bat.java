package game.actors.creatures;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.Exit;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.items.produce.RawStrawberry;
import game.weapons.CreatureIntrinsicWeapon;

import java.util.List;
import java.util.Random;

/**
 * A hostile bat found in the mines.
 *
 * <p>The bat has 50 hit points and attacks for 35 damage with a 90% hit rate.
 * Whenever it is attacked, it drops a fresh strawberry on an adjacent tile.
 */
public class Bat extends HostileCreature {

    private static final int HIT_POINTS = 50;
    private static final int DAMAGE = 35;
    private static final int HIT_RATE = 90;

    private final Random random;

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
     * @param random the random number generator used by the bat's weapon and drops
     */
    Bat(Random random) {
        super("Bat", 'b', HIT_POINTS);
        this.random = random;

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

    /**
     * Drops a fresh Strawberry on a randomly chosen adjacent tile whenever this Bat is attacked.
     *
     * @param attacker the actor attacking the Bat
     * @param map the current game map
     * @param targetLocation the Bat's location when attacked
     * @return a description of the drop
     */
    @Override
    public String reactToAttack(
            Actor attacker,
            GameMap map,
            Location targetLocation
    ) {
        if (targetLocation == null || targetLocation.getExits().isEmpty()) {
            return "";
        }

        List<Exit> exits = targetLocation.getExits();
        Location dropLocation = exits.get(random.nextInt(exits.size())).getDestination();

        dropLocation.addItem(new RawStrawberry(false));

        return this + " drops a fresh Strawberry.";
    }
}
