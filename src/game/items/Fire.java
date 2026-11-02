package game.items;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.Ground;
import edu.monash.fit2099.engine.positions.Location;
import game.capabilities.CoatingSource;
import game.capabilities.FireHazard;
import game.capabilities.Flammable;
import game.capabilities.Splashable;
import game.coatings.Coating;
import game.coatings.FireCoating;
import game.grounds.Puddle;
import game.items.potions.Potion;
import game.statuses.Burning;

/**
 * A fire burning on a location, which cannot be picked up.
 *
 * <p>Fire also acts as a coating source, allowing an adjacent coatable object
 * to receive a fire coating.
 *
 * <p>Both the length of time the fire itself lasts and the burn it inflicts are
 * supplied by whatever lit it, so one class covers the brief fire left behind by a
 * teleportation circle and the fiercer fire left by an exploding geode.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by:
 */
public class Fire extends Item implements CoatingSource, Splashable, FireHazard {
    /**
     * How many turns a wildfire burns for.
     */
    public static final int WILDFIRE_LIFESPAN = 2;
    /**
     * The damage a wildfire's burn deals each turn.
     */
    public static final int WILDFIRE_BURN_DAMAGE = 5;
    /**
     * How many turns a wildfire's burn lasts on a victim.
     */
    public static final int WILDFIRE_BURN_DURATION = 3;

    private final int burnDamagePerTurn;
    private final int burnDuration;
    private int remainingLifespan;

    /**
     * Constructor.
     *
     * @param lifespan how many turns this fire burns for
     * @param burnDamagePerTurn damage inflicted per turn on anyone it burns
     * @param burnDuration how many turns its burn lasts on a victim
     */
    public Fire(int lifespan, int burnDamagePerTurn, int burnDuration) {
        super("Fire", 'f');
        this.remainingLifespan = lifespan;
        this.burnDamagePerTurn = burnDamagePerTurn;
        this.burnDuration = burnDuration;
    }

    /**
     * Creates a wildfire, the open fire that spreads across the farm: it burns for
     * 2 turns, and anyone who walks through it burns for 3 turns at 5 damage per turn.
     *
     * @return a new wildfire
     */
    public static Fire wildfire() {
        return new Fire(WILDFIRE_LIFESPAN, WILDFIRE_BURN_DAMAGE, WILDFIRE_BURN_DURATION);
    }

    /**
     * Returns how many turns this fire still has to burn.
     *
     * @return the remaining lifespan in turns
     */
    public int remainingLifespan() {
        return remainingLifespan;
    }

    @Override
    public boolean isActive() {
        return remainingLifespan > 0;
    }

    /**
     * Burns whoever is standing here, catches any flammable ground here or next to it
     * alight, and counts down towards going out.
     *
     * <p>The burn is renewed rather than piled up, so an actor who stays in the fire
     * keeps burning for the full duration from the most recent turn instead of
     * collecting one burn per turn spent standing still.
     *
     * @param currentLocation the location this fire is burning on
     */
    @Override
    public void tick(Location currentLocation) {
        Actor occupant = currentLocation.getActor();
        if (occupant != null) {
            for (Burning existing : occupant.statusesOf(Burning.class)) {
                occupant.removeStatus(existing);
            }
            occupant.addStatus(new Burning(burnDamagePerTurn, burnDuration));
        }

        igniteIfFlammable(currentLocation);
        for (Location nearby : currentLocation.getNearbyLocations(1)) {
            igniteIfFlammable(nearby);
        }

        remainingLifespan--;
        if (remainingLifespan <= 0) {
            currentLocation.removeItem(this);
        }
    }

    /**
     * Ignites a location's ground if it is flammable, leaving any ground that is not
     * flammable untouched.
     *
     * @param location the tile to check
     */
    private static void igniteIfFlammable(Location location) {
        Flammable flammable = location.getGroundAs(Flammable.class);
        if (flammable != null) {
            flammable.ignite(location);
        }
    }

    /**
     * Provides the fire coating available from this fire.
     *
     * @return a fire coating
     */
    @Override
    public Coating provideCoating() {
        return new FireCoating();
    }

    /**
     * The current fire is put out when a potion splashes nearby, and the ground
     * beneath always becomes a Puddle, regardless of what it was.
     *
     * @param potion   the potion that shattered
     * @param location where this Fire is burning
     * @return a description of the reaction
     */
    @Override
    public String onSplash(Potion potion, Location location) {
        location.removeItem(this);
        Ground before = location.getGround();
        location.setGround(new Puddle());
        return "The Fire at " + location + " is put out and the " + before + " becomes a Puddle.";
    }
}
