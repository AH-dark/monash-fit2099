package game.travel;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.Location;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * A destination that throws the actor onto a random tile next to where they set off.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by:
 */
public class RandomAdjacentDestination implements Destination {
    /**
     * Random source used to choose among the free neighbouring tiles.
     */
    private final Random random;

    /**
     * Constructor using a new random source.
     */
    public RandomAdjacentDestination() {
        this(new Random());
    }

    /**
     * Constructor using an injectable random source.
     *
     * @param random the random source
     */
    public RandomAdjacentDestination(Random random) {
        this.random = random;
    }

    /**
     * Chooses a free tile next to the origin.
     *
     * <p>Tiles the actor could not legally occupy are filtered out first, because the
     * engine refuses to move an actor onto an occupied or impassable tile. When nothing
     * is free this returns null so the caller can report that the throw came to nothing.
     *
     * @param actor the travelling actor
     * @param origin the location the actor is setting off from
     * @return a free neighbouring location, or null when every neighbour is blocked
     */
    @Override
    public Location resolve(Actor actor, Location origin) {
        List<Location> candidates = new ArrayList<>();
        for (Location nearby : origin.getNearbyLocations(1)) {
            if (nearby.canActorEnter(actor)) {
                candidates.add(nearby);
            }
        }
        if (candidates.isEmpty()) {
            return null;
        }
        return candidates.get(random.nextInt(candidates.size()));
    }

    /**
     * Describes this destination for the game menu.
     *
     * @return a short human-readable description
     */
    @Override
    public String describe() {
        return "a random nearby tile";
    }
}
