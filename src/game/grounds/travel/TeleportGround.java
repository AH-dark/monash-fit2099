package game.grounds.travel;

import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.Ground;
import edu.monash.fit2099.engine.positions.Location;
import game.actions.TeleportAction;
import game.travel.Destination;
import game.travel.TravelEffect;

import java.util.List;

/**
 * A ground an actor can travel from while standing directly on top of it.
 *
 * <p>Holding a list of destinations rather than a single one means any such ground
 * can offer several journeys at once, which is what lets a new map be added later
 * without reworking the grounds that lead to it.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by:
 */
public abstract class TeleportGround extends Ground {

    private final List<Destination> destinations;
    private final List<TravelEffect> effects;
    private final String verb;

    /**
     * Constructor.
     *
     * @param displayChar the character representing this ground
     * @param name the name of this ground
     * @param destinations the journeys this ground offers
     * @param effects what happens to an actor travelling from here
     * @param verb the third person verb phrase describing the journey
     */
    protected TeleportGround(char displayChar, String name, List<Destination> destinations,
            List<TravelEffect> effects, String verb) {
        super(displayChar, name);
        this.destinations = List.copyOf(destinations);
        this.effects = List.copyOf(effects);
        this.verb = verb;
    }

    /**
     * Offers one journey per destination, but only to an actor standing on this ground.
     *
     * <p>The engine passes an empty direction for the ground underfoot and a compass
     * direction for a neighbouring one, which is how a ladder and a teleportation
     * circle refuse to work from a distance.
     *
     * @param actor the actor querying actions
     * @param location the location of this ground
     * @param direction the direction of this ground from the actor, empty when underfoot
     * @return the journeys available from here
     */
    @Override
    public ActionList allowableActions(Actor actor, Location location, String direction) {
        ActionList actions = new ActionList();
        if (direction == null || direction.isEmpty()) {
            for (Destination destination : destinations) {
                actions.add(new TeleportAction(destination, effects, verb));
            }
        }
        return actions;
    }

    /**
     * Returns the journeys this ground offers.
     *
     * @return an unmodifiable list of destinations
     */
    protected List<Destination> destinations() {
        return destinations;
    }

    /**
     * Returns what happens to an actor travelling from here.
     *
     * @return an unmodifiable list of travel effects
     */
    protected List<TravelEffect> effects() {
        return effects;
    }

    /**
     * Returns the verb phrase describing the journey.
     *
     * @return the third person verb phrase
     */
    protected String verb() {
        return verb;
    }
}
