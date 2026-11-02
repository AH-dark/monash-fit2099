package game.behaviours;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.behaviours.Behaviour;
import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.Exit;
import edu.monash.fit2099.engine.positions.Location;
import game.actions.ConsumeAction;
import game.capabilities.Consumable;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import java.util.Queue;

/**
 * Eats carried produce, picks it up underfoot, or follows a shortest safe route to it.
 *
 * <p>Breadth-first search visits each reachable tile once. The engine's fixed exit
 * order breaks ties, so repeated observations of the same map produce the same move.
 */
public class ForagingBehaviour implements Behaviour<Actor, Action> {
    /** Creates a behaviour that follows safe shortest paths to edible produce. */
    public ForagingBehaviour() {
    }

    /**
     * Selects one consumption, pickup or movement action without changing the world.
     *
     * @param entity the foraging actor
     * @param location its current tile
     * @return a food-related action, or null when no suitable food can be reached
     */
    @Override
    public Action operate(Actor entity, Location location) {
        for (Item item : entity.getInventory().getItems()) {
            if (CreatureSurroundings.isEdible(item)) {
                return new ConsumeAction(item, item.asCapability(Consumable.class).orElseThrow());
            }
        }

        Queue<Location> frontier = new ArrayDeque<>();
        Map<Location, Exit> firstSteps = new HashMap<>();
        frontier.add(location);
        firstSteps.put(location, null);
        while (!frontier.isEmpty()) {
            Location current = frontier.remove();
            for (Item item : current.getItems()) {
                if (CreatureSurroundings.isEdible(item)) {
                    if (current == location) {
                        return item.getPickUpAction(entity);
                    }
                    Exit firstStep = firstSteps.get(current);
                    return firstStep.getDestination().getMoveAction(
                            entity, firstStep.getName(), firstStep.getHotKey());
                }
            }
            for (Exit exit : current.getExits()) {
                Location next = exit.getDestination();
                if (next.map() == location.map() && !firstSteps.containsKey(next)
                        && CreatureSurroundings.canEnter(entity, next)) {
                    firstSteps.put(next, current == location ? exit : firstSteps.get(current));
                    frontier.add(next);
                }
            }
        }
        return null;
    }
}
