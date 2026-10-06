package game.travel;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * A destination that drops the traveller anywhere on the map they are already on.
 *
 * <p>This is what a malfunctioning device falls back on. Every tile the actor could
 * legally occupy is gathered first and one of those is then chosen, rather than
 * guessing repeatedly until a free tile turns up, so a crowded map cannot send the
 * search into a long or endless loop.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by:
 */
public class RandomMapDestination implements Destination {

    private final Random random;

    /**
     * Constructor using a new random source.
     */
    public RandomMapDestination() {
        this(new Random());
    }

    /**
     * Constructor using an injectable random source.
     *
     * @param random the random source choosing the tile
     */
    public RandomMapDestination(Random random) {
        this.random = random;
    }

    /**
     * Chooses a free tile anywhere on the map the actor is currently standing on.
     *
     * @param actor the travelling actor
     * @param origin the location the actor is setting off from
     * @return a free location on the same map, or null when the map is full
     */
    @Override
    public Location resolve(Actor actor, Location origin) {
        GameMap map = origin.map();
        List<Location> candidates = new ArrayList<>();
        for (int x : map.getXRange()) {
            for (int y : map.getYRange()) {
                Location candidate = map.at(x, y);
                if (candidate.canActorEnter(actor)) {
                    candidates.add(candidate);
                }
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
        return "somewhere else on this map";
    }
}
