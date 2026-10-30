package game.actions;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.Exit;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Ground;
import edu.monash.fit2099.engine.positions.Location;
import game.areas.MapCells;
import game.capabilities.Placeable;

import java.util.Objects;

/**
 * Sets a carried item down on a neighbouring patch of bare ground, where it
 * becomes a structure.
 *
 * <p>Structures only go on bare ground (see {@link MapCells#isBare(Location)}), so they
 * are never built over crops, facilities, ladders or other structures.
 */
public class PlaceAction extends Action {
    private final Item item;
    private final Placeable placeable;
    private final Location target;
    private final String direction;

    /**
     * Creates an action to place an item on a tile.
     *
     * @param item the carried item to place
     * @param target the tile to build on
     * @param direction the direction of the tile from the actor
     * @param <T> an item that can be placed
     */
    public <T extends Item & Placeable> PlaceAction(T item, Location target, String direction) {
        this.item = Objects.requireNonNull(item);
        this.placeable = item;
        this.target = Objects.requireNonNull(target);
        this.direction = Objects.requireNonNull(direction);
    }

    /**
     * Lists a place action for every neighbouring tile the item can currently be placed on.
     *
     * @param item the carried item to place
     * @param owner the actor carrying the item
     * @param map the map the actor is on
     * @param <T> an item that can be placed
     * @return the available place actions, possibly empty
     */
    public static <T extends Item & Placeable> ActionList around(T item, Actor owner, GameMap map) {
        ActionList actions = new ActionList();
        Location here = map.locationOf(owner);
        if (here == null) {
            return actions;
        }
        for (Exit exit : here.getExits()) {
            if (MapCells.isBare(exit.getDestination())) {
                actions.add(new PlaceAction(item, exit.getDestination(), exit.getName()));
            }
        }
        return actions;
    }

    /**
     * Builds the item's structure on the target tile and removes the item from the
     * actor's inventory, unless the tile has stopped being bare.
     *
     * @param actor the actor placing the item
     * @param map the map the actor is on
     * @return a description of the outcome
     */
    @Override
    public String execute(Actor actor, GameMap map) {
        if (!MapCells.isBare(target)) {
            return actor + " cannot place the " + item + " on the " + target.getGround()
                    + " at " + target + ".";
        }
        Ground structure = placeable.placedGround();
        target.setGround(structure);
        actor.getInventory().remove(item);
        return actor + " sets up a " + structure + " at " + target + ".";
    }

    @Override
    public String menuDescription(Actor actor) {
        return actor + " places the " + item + " to the " + direction;
    }
}
