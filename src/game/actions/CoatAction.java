package game.actions;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.GameMap;
import game.capabilities.Coatable;
import game.capabilities.CoatingSource;
import game.coatings.Coating;

import java.util.Objects;

/**
 * An action that applies a coating from a source to a coatable object.
 */
public class CoatAction extends Action {

    private final Coatable coatable;
    private final CoatingSource source;

    /**
     * Constructor.
     *
     * @param coatable the object being coated
     * @param source the source providing the coating
     */
    public CoatAction(Coatable coatable, CoatingSource source) {
        this.coatable = Objects.requireNonNull(coatable);
        this.source = Objects.requireNonNull(source);
    }

    /**
     * Applies the source's coating and then allows the source to perform
     * any required post-application behaviour.
     *
     * @param actor the actor applying the coating
     * @param map the current game map
     * @return a description of the action
     */
    @Override
    public String execute(Actor actor, GameMap map) {
        Coating coating = Objects.requireNonNull(
                this.source.provideCoating(),
                "A coating source must provide a coating."
        );

        this.coatable.applyCoating(coating);
        this.source.onCoatingApplied(actor, map);

        return actor + " coats " + this.coatable
                + " using " + this.source + ".";
    }

    /**
     * Describes the coating action.
     *
     * @param actor the actor performing the action
     * @return the menu description
     */
    @Override
    public String menuDescription(Actor actor) {
        return actor + " coats " + this.coatable
                + " using " + this.source;
    }
}
