package game.actions;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.capabilities.Teleportable;
import game.travel.Destination;
import game.travel.TravelEffect;

/**
 * Carries an actor to a destination, applying whatever the journey does to them.
 *
 * <p>This is the only action any of the travel mechanisms needs. A ladder, a
 * teleportation circle, and a carried device differ only in which destination they
 * offer and which effects come along for the ride, so a future mechanism can reuse
 * this action without changing it.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by:
 */
public class TeleportAction extends Action {

    private final Teleportable source;
    private final Destination destination;

    /**
     * Constructor.
     *
     * @param source the journey source offering this destination
     * @param destination where the actor is headed
     */
    public TeleportAction(Teleportable source, Destination destination) {
        this.source = source;
        this.destination = destination;
    }

    /**
     * Carries the actor to the destination and applies the effects of the journey.
     *
     * <p>The arrival tile is checked before the actor is moved, because the engine
     * rejects a move onto a tile that is already occupied. A journey that cannot
     * happen applies none of its effects, so a blocked ladder neither moves the
     * climber nor makes them fall.
     *
     * @param actor the travelling actor
     * @param map the map the actor is currently on
     * @return a description of the journey
     */
    @Override
    public String execute(Actor actor, GameMap map) {
        Location origin = map.locationOf(actor);
        Location arrival = destination.resolve(actor, origin);
        if (arrival == null || !arrival.canActorEnter(actor)) {
            return "The way to " + destination.describe() + " is blocked.";
        }

        map.moveActor(actor, arrival);

        StringBuilder result = new StringBuilder(actor + " " + source.verb() + " to " + arrival + ".");
        for (TravelEffect effect : source.effects()) {
            result.append(effect.apply(actor, origin, arrival));
        }
        return result.toString();
    }

    /**
     * Describes the journey in the menu.
     *
     * @param actor the actor selecting the action
     * @return the menu description
     */
    @Override
    public String menuDescription(Actor actor) {
        return actor + " " + source.verb() + " to " + destination.describe();
    }
}
