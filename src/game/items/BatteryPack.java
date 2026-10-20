package game.items;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.capabilities.CoatingSource;
import game.coatings.ChargedCoating;
import game.coatings.Coating;

/**
 * A battery pack formed when a lightning rod captures a strike.
 *
 * <p>Its stored charge can coat a weapon once, after which the pack is used up.
 */
public class BatteryPack extends Item implements CoatingSource {

    /**
     * Creates a battery pack.
     */
    public BatteryPack() {
        super("Battery pack", '+');
        this.makePortable();
    }

    /**
     * Provides the charged coating stored in this pack.
     *
     * @return a charged coating
     */
    @Override
    public Coating provideCoating() {
        return new ChargedCoating();
    }

    /**
     * Uses the pack up, whether it was carried or lying next to the actor.
     *
     * @param actor the actor applying the coating
     * @param map the current game map
     */
    @Override
    public void onCoatingApplied(Actor actor, GameMap map) {
        actor.getInventory().remove(this);
        Location here = map.locationOf(actor);
        if (here == null) {
            return;
        }
        for (Location nearby : here.getNearbyLocations(1)) {
            nearby.removeItem(this);
        }
    }
}
