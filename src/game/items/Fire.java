package game.items;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.Location;
import game.statuses.Burning;
import game.capabilities.CoatingSource;
import game.coatings.Coating;
import game.coatings.FireCoating;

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
public class Fire extends Item implements CoatingSource {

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
     * Returns how many turns this fire still has to burn.
     *
     * @return the remaining lifespan in turns
     */
    public int remainingLifespan() {
        return remainingLifespan;
    }

    /**
     * Burns whoever is standing here and counts down towards going out.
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

        remainingLifespan--;
        if (remainingLifespan <= 0) {
            currentLocation.removeItem(this);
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
}
