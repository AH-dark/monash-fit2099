package game.actors.creatures;

import edu.monash.fit2099.engine.GameEngineException;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.Exit;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.weapons.CreatureIntrinsicWeapon;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/**
 * A hostile slime found in the mines.
 *
 * <p>The slime has 150 hit points and attacks for 15 damage with a 50% hit rate.
 * Whenever it is attacked, it has a 50% chance to spawn another slime on an
 * available adjacent tile.
 */
public class Slime extends HostileCreature {

    private static final int HIT_POINTS = 150;
    private static final int DAMAGE = 15;
    private static final int HIT_RATE = 50;
    private static final int SPAWN_CHANCE = 50;

    private final Random reactionRandom;

    /**
     * Creates a slime using normal game randomness.
     */
    public Slime() {
        this(new Random(), new Random());
    }

    /**
     * Creates a slime with injected random number generators.
     * Package-private to support deterministic testing.
     *
     * @param weaponRandom random generator used by the slime's weapon
     * @param reactionRandom random generator used by the slime's spawn reaction
     */
    Slime(Random weaponRandom, Random reactionRandom) {
        super("Slime", 's', HIT_POINTS);

        this.reactionRandom = Objects.requireNonNull(reactionRandom);

        this.setIntrinsicWeapon(
                new CreatureIntrinsicWeapon(
                        DAMAGE,
                        "strikes",
                        HIT_RATE,
                        "slime body",
                        Objects.requireNonNull(weaponRandom)
                )
        );
    }

    /**
     * Gives the slime a chance to spawn another slime when attacked.
     *
     * @param attacker the actor performing the attack
     * @param map the map where the attack occurs
     * @param targetLocation the slime's current location
     * @return a description of the reaction
     */
    @Override
    public String reactToAttack(Actor attacker, GameMap map, Location targetLocation) {
        if (this.reactionRandom.nextInt(100) >= SPAWN_CHANCE) {
            return "";
        }

        Slime spawnedSlime = new Slime();
        List<Location> validLocations = new ArrayList<>();

        for (Exit exit : targetLocation.getExits()) {
            Location destination = exit.getDestination();

            if (destination.canActorEnter(spawnedSlime)) {
                validLocations.add(destination);
            }
        }

        if (validLocations.isEmpty()) {
            return "";
        }

        Location spawnLocation = validLocations.get(
                this.reactionRandom.nextInt(validLocations.size())
        );

        try {
            map.addActor(spawnedSlime, spawnLocation);
        } catch (GameEngineException exception) {
            return "";
        }

        return this + " splits and another Slime appears.";
    }
}
