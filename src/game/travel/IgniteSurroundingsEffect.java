package game.travel;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.Location;
import game.items.Fire;

/**
 * Sets the ground alight around a traveller as they arrive.
 *
 * <p>The tile the traveller lands on is spared, so arriving does not immediately set
 * the traveller themselves on fire. How fiercely and how long the fires burn is
 * supplied by whoever configures the effect.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by:
 */
public class IgniteSurroundingsEffect implements TravelEffect {

    private final int fireLifespan;
    private final int burnDamagePerTurn;
    private final int burnDuration;

    /**
     * Constructor.
     *
     * @param fireLifespan how many turns each fire burns for
     * @param burnDamagePerTurn damage per turn suffered by anyone the fire burns
     * @param burnDuration how many turns that burn lasts on its victim
     */
    public IgniteSurroundingsEffect(int fireLifespan, int burnDamagePerTurn, int burnDuration) {
        this.fireLifespan = fireLifespan;
        this.burnDamagePerTurn = burnDamagePerTurn;
        this.burnDuration = burnDuration;
    }

    /**
     * Sets every tile surrounding the arrival alight.
     *
     * <p>The surrounding tiles are those the engine reports as nearby, which excludes
     * the arrival tile itself, so the traveller is not set alight by their own arrival.
     *
     * @param actor the travelling actor
     * @param origin where the actor set off from
     * @param destination where the actor arrived
     * @return a description of the flames
     */
    @Override
    public String apply(Actor actor, Location origin, Location destination) {
        for (Location nearby : destination.getNearbyLocations(1)) {
            nearby.addItem(new Fire(fireLifespan, burnDamagePerTurn, burnDuration));
        }
        return " Flames spring up around the arrival.";
    }
}
