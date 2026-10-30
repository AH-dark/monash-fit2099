package game.items;

import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.GameMap;
import game.capabilities.Teleportable;
import game.travel.Destination;
import game.travel.RandomMapDestination;
import game.travel.TravelEffect;
import game.travel.UnreliableDestination;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * A carried device that offers a choice of destinations, but cannot be relied upon.
 *
 * <p>Because the device is carried rather than stood upon, it works wherever its
 * owner happens to be. Each destination it offers is wrapped so that the journey has
 * a chance of going wrong and leaving the owner somewhere else on the map they are
 * already on.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by:
 */
public class AlienDevice extends Item implements Teleportable {

    private final List<Destination> destinations;

    /**
     * Constructor using a new random source.
     *
     * @param destinations the destinations this device offers
     */
    public AlienDevice(List<Destination> destinations) {
        this(destinations, new Random());
    }

    /**
     * Constructor using an injectable random source.
     *
     * @param destinations the destinations this device offers
     * @param random the random source deciding whether the device malfunctions
     */
    public AlienDevice(List<Destination> destinations, Random random) {
        super("Alien device", 'a');
        this.makePortable();

        List<Destination> unreliable = new ArrayList<>();
        for (Destination destination : destinations) {
            unreliable.add(new UnreliableDestination(
                    destination, new RandomMapDestination(random), random));
        }
        this.destinations = List.copyOf(unreliable);
    }

    /**
     * Offers one journey per destination while this device is being carried.
     *
     * <p>Nothing is offered when the device is lying on the ground, because the engine
     * only asks a carried item for these actions. That is what makes the device work
     * wherever its owner stands, unlike a ladder or a circle which must be stood upon.
     *
     * @param owner the actor carrying this device
     * @param map the map the owner is on
     * @return the journeys this device offers
     */
    @Override
    public ActionList allowableActions(Actor owner, GameMap map) {
        return travelActions();
    }

    /**
     * Returns the destinations this device offers.
     *
     * @return an unmodifiable list of destinations
     */
    @Override
    public List<Destination> destinations() {
        return destinations;
    }

    /**
     * Returns what happens to the owner along the way, which is nothing for this device.
     *
     * @return an empty list of travel effects
     */
    @Override
    public List<TravelEffect> effects() {
        return List.of();
    }

    /**
     * Returns the verb phrase describing the journey.
     *
     * @return the third person verb phrase
     */
    @Override
    public String verb() {
        return "teleports";
    }
}
