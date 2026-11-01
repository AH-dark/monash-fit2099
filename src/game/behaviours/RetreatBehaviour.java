package game.behaviours;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.behaviours.Behaviour;
import edu.monash.fit2099.engine.positions.Exit;
import edu.monash.fit2099.engine.positions.Location;

import java.util.Comparator;
import java.util.List;

/**
 * Escapes nearby actors by maximising distance, then the number of onward safe exits.
 *
 * <p>A move must improve the current position's score. Coordinate ordering resolves
 * equal candidates deterministically, and the vacated origin counts as an exit.
 */
public class RetreatBehaviour implements Behaviour<Actor, Action> {
    /** Creates a behaviour that chooses safer exits without changing the world. */
    public RetreatBehaviour() {
    }

    /**
     * Chooses a strictly safer neighbouring tile, accounting for terrain and hazards.
     *
     * @param entity the retreating actor
     * @param location its current tile
     * @return an escape move, or null if no move improves safety
     */
    @Override
    public Action operate(Actor entity, Location location) {
        List<Location> threats = new CreatureSurroundings(entity, location).neighbours();
        if (threats.isEmpty()) {
            return null;
        }
        int bestDistance = nearestThreat(location, threats);
        long bestExits = onwardExits(entity, location, location);
        Exit best = null;
        List<Exit> exits = location.getExits().stream()
                .sorted(Comparator.comparingInt((Exit exit) -> exit.getDestination().x())
                        .thenComparingInt(exit -> exit.getDestination().y()))
                .toList();
        for (Exit exit : exits) {
            Location next = exit.getDestination();
            if (next.map() != location.map() || !CreatureSurroundings.canEnter(entity, next)) {
                continue;
            }
            int distance = nearestThreat(next, threats);
            long openings = onwardExits(entity, next, location);
            if (distance > bestDistance || (distance == bestDistance && openings > bestExits)) {
                best = exit;
                bestDistance = distance;
                bestExits = openings;
            }
        }
        return best == null ? null : best.getDestination()
                .getMoveAction(entity, best.getName(), best.getHotKey());
    }

    /**
     * Finds the closest member of the non-empty threat set.
     *
     * @param tile the candidate position
     * @param threats the visible threat locations
     * @return the minimum distance to a threat
     */
    private int nearestThreat(Location tile, List<Location> threats) {
        return threats.stream().mapToInt(threat -> CreatureSurroundings.distance(tile, threat))
                .min().orElseThrow();
    }

    /**
     * Counts escape routes after a hypothetical move without moving the actor.
     *
     * @param actor the moving actor
     * @param tile the position being scored
     * @param origin the position that would be vacated
     * @return the number of safe onward exits
     */
    private long onwardExits(Actor actor, Location tile, Location origin) {
        return tile.getExits().stream().map(Exit::getDestination)
                .filter(next -> next.map() == origin.map())
                .filter(next -> CreatureSurroundings.canEnter(actor, next)
                        || (next == origin && next.getGround().canActorEnter(actor)
                        && CreatureSurroundings.isSafe(next)))
                .count();
    }
}
