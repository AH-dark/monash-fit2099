package game.capabilities;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.GameMap;
import game.coatings.Coating;

/**
 * A contract for something that can provide a weapon coating.
 */
public interface CoatingSource {

    /**
     * Provides the coating associated with this source.
     *
     * @return the coating provided by this source
     */
    Coating provideCoating();

    /**
     * Performs any source-specific behaviour after its coating is applied.
     *
     * @param actor the actor applying the coating
     * @param map the current game map
     */
    default void onCoatingApplied(Actor actor, GameMap map) {
    }
}
