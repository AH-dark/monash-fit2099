package game.items.produce;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import static edu.monash.fit2099.engine.statistics.StatisticOperations.INCREASE;
import edu.monash.fit2099.engine.positions.GameMap;
import game.capabilities.CoatingSource;
import game.coatings.Coating;
import game.coatings.MelonCoating;

/**
 * produce.RawMelon
 * A class represents melon items that actor harvested
 * A harvested raw melon that can be consumed or used as a coating source.
 *
 * <p>When used as a coating source, the melon provides a {@link MelonCoating}
 * and is removed from the actor's inventory after the coating is applied.
 *
 *
 * @author Teresa Hung
 * @version 1.0
 * @since 2026-10-06
 */
public class RawMelon extends Product implements CoatingSource {
    /**
     * Constructor.RawMelon
     */
    public RawMelon() {
        super("RawMelon", 'm');
    }

    /**
     * Consume melon, increase actor max hp by 10
     * Removes the melon from the actor's inventory
     *
     * @param actor the actor consuming the melon
     * @return a String description of the consume action
     */
    @Override
    public String consume(Actor actor) {
        actor.modifyStatisticMaximum(ActorStatistics.HEALTH, INCREASE, 10);
        actor.getInventory().remove(this);
        return actor + " consumes " + this;
    }

    /**
     * Provides the coating created from this melon.
     *
     * @return a melon coating
     */
    @Override
    public Coating provideCoating() {
        return new MelonCoating();
    }

    /**
     * Removes this melon after it has been used as a coating source.
     *
     * @param actor the actor applying the coating
     * @param map the current game map
     */
    @Override
    public void onCoatingApplied(Actor actor, GameMap map) {
        actor.getInventory().remove(this);
    }
}
