package game.items.minerals;

import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.actions.BreakAction;
import game.capabilities.Breakable;
import game.items.Fire;

import java.util.LinkedHashSet;
import java.util.Random;
import java.util.Set;

/**
 * A geode that can be carried and broken open, either from the ground or from an
 * actor's inventory.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by:
 */
public class Geode extends Item implements Breakable {

    /**
     * Damage dealt to every actor caught in the blast of a failed geode.
     */
    public static final int EXPLOSION_DAMAGE = 25;

    /**
     * How many turns the fire left by an exploding geode burns for.
     */
    public static final int FIRE_LIFESPAN = 5;

    /**
     * Damage per turn inflicted by the burn that fire leaves behind.
     */
    public static final int FIRE_BURN_DAMAGE = 10;

    /**
     * How many turns that burn lasts on its victim.
     */
    public static final int FIRE_BURN_DURATION = 4;

    private final Random random;

    /**
     * Constructor using a new random source.
     */
    public Geode() {
        this(new Random());
    }

    /**
     * Constructor using an injectable random source.
     *
     * @param random the random source deciding how the geode breaks
     */
    public Geode(Random random) {
        super("Geode", 'g');
        this.makePortable();
        this.random = random;
    }

    /**
     * Offers a break action while this geode is lying on the ground.
     *
     * @param location the location this geode is lying on
     * @return the available break action, centred on this location
     */
    @Override
    public ActionList allowableActions(Location location) {
        ActionList actions = new ActionList();
        actions.add(new BreakAction(this, location));
        return actions;
    }

    /**
     * Offers a break action while this geode is being carried.
     *
     * <p>No location is supplied here, so the blast is centred on wherever the owner
     * happens to be standing when they break it.
     *
     * @param owner the actor carrying this geode
     * @param map the map the owner is on
     * @return the available break action
     */
    @Override
    public ActionList allowableActions(Actor owner, GameMap map) {
        ActionList actions = new ActionList();
        actions.add(new BreakAction(this));
        return actions;
    }

    /**
     * Breaks the geode open, either revealing a diamond or exploding.
     *
     * <p>The geode is removed from wherever it was first, so a diamond replaces it in
     * the same place and an explosion cannot destroy a geode that is already gone.
     *
     * @param actor the actor doing the breaking
     * @param epicentre the location the outcome is centred on
     * @return a description of what happened
     */
    @Override
    public String breakApart(Actor actor, Location epicentre) {
        boolean carried = actor.getInventory().getItems().contains(this);
        if (carried) {
            actor.getInventory().remove(this);
        } else {
            epicentre.removeItem(this);
        }

        if (random.nextInt(2) == 0) {
            Diamond diamond = new Diamond();
            if (carried) {
                actor.getInventory().add(diamond);
            } else {
                epicentre.addItem(diamond);
            }
            return actor + " cracks the Geode open and a Diamond glitters inside.";
        }

        // A set keeps the breaker from being hit twice when they are also standing
        // on one of the surrounding tiles.
        Set<Actor> victims = new LinkedHashSet<>();
        for (Location nearby : epicentre.getNearbyLocations(1)) {
            Actor bystander = nearby.getActor();
            if (bystander != null) {
                victims.add(bystander);
            }
            nearby.addItem(new Fire(FIRE_LIFESPAN, FIRE_BURN_DAMAGE, FIRE_BURN_DURATION));
        }
        victims.add(actor);
        for (Actor victim : victims) {
            victim.hurt(EXPLOSION_DAMAGE);
        }

        return actor + " cracks the Geode open and it bursts, throwing fire across the surrounding ground.";
    }
}
