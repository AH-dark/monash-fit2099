package game.items.potions;

import edu.monash.fit2099.engine.GameEntity;
import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.actions.SplashAction;
import game.capabilities.Splashable;

import java.util.ArrayList;
import java.util.List;

/**
 * A potion can be thrown at valid tiles within range. When it lands,
 * it applies its own effect and then allows nearby Splashable entities
 * to react.
 *
 * Subclasses define which tiles they can target and what happens
 * when they land.
 */
public abstract class Potion extends Item {

    /** Maximum distance a potion can be thrown. */
    public static final int THROW_RANGE = 2;

    /** Distance from the impact tile affected by the splash. */
    public static final int SPLASH_RADIUS = 1;

    /**
     * Constructor.
     *
     * @param name the name of this potion
     * @param displayChar the character used to display this potion
     */
    protected Potion(String name, char displayChar) {
        super(name, displayChar);
        this.makePortable();
    }

    /**
     * Offers a throw action for every valid target within range.
     *
     * @param actor the actor carrying the potion
     * @param map   the map the actor is on
     * @return actions for all valid target tiles
     */
    @Override
    public ActionList allowableActions(Actor actor, GameMap map) {
        ActionList actions = new ActionList();
        Location here = map.locationOf(actor);

        for (Location tile : here.getNearbyLocations(THROW_RANGE)) {
            if (isValidTarget(actor, tile)) {
                actions.add(new SplashAction(this, tile));
            }
        }

        return actions;
    }

    /**
     * Applies this potion's effect, then lets every Splashable ground, item or actor
     * in the splash area react. All reactors are found before any of them react, so
     * nothing reacts twice (e.g. a Chicken that flees onto another splashed tile).
     *
     * @param target  the tile where the potion lands
     * @param thrower the actor who threw the potion
     * @return a description of the resulting effects
     */
    public String splash(Location target, Actor thrower) {
        StringBuilder result = new StringBuilder(affect(target, thrower));

        // 1 find every splashable reactor in the splash area, before any of them react.
        List<SplashTarget> reactors = new ArrayList<>();
        for (Location tile : splashArea(target)) {
            collect(tile.getGround(), tile, reactors);
            for (Item item : tile.getItems()) {
                collect(item, tile, reactors);
            }
            if (tile.containsAnActor()) {
                collect(tile.getActor(), tile, reactors);
            }
        }

        // 2 let each reactor react.
        for (SplashTarget splashTarget : reactors) {
            String reaction = splashTarget.reactor().onSplash(this, splashTarget.location());
            if (reaction != null && !reaction.isBlank()) {
                result.append(System.lineSeparator()).append(reaction);
            }
        }

        return result.toString();
    }

    /**
     * Gets the impact tile and all tiles within the splash radius.
     *
     * @param target the impact tile
     * @return all tiles affected by the splash
     */
    protected List<Location> splashArea(Location target) {
        List<Location> area = new ArrayList<>();
        area.add(target);
        area.addAll(target.getNearbyLocations(SPLASH_RADIUS));
        return area;
    }

    /**
     * Determines whether this potion can be thrown at a tile.
     *
     * @param thrower the actor throwing the potion
     * @param tile    the candidate target
     * @return true if the tile is a valid target
     */
    protected abstract boolean isValidTarget(Actor thrower, Location tile);

    /**
     * Applies this potion's specific effect on impact.
     *
     * @param target  the impact tile
     * @param thrower the actor who threw the potion
     * @return a description of the effect
     */
    protected abstract String affect(Location target, Actor thrower);

    /**
     * Adds an entity to the reactor list if it can react to splashes.
     *
     * @param entity   the ground, item or actor to check
     * @param tile     where the entity is
     * @param reactors the reactors found so far
     */
    private void collect(GameEntity entity, Location tile, List<SplashTarget> reactors) {
        entity.asCapability(Splashable.class)
                .ifPresent(reactor -> reactors.add(new SplashTarget(reactor, tile)));
    }

    /**
     * Something that will react to this splash, paired with the tile it is on.
     *
     * @param reactor  the Splashable ground, item or actor
     * @param location the tile it was found on
     */
    private record SplashTarget(Splashable reactor, Location location) {
    }
}
