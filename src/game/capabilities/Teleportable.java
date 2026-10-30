package game.capabilities;

import edu.monash.fit2099.engine.actions.ActionList;
import game.actions.TeleportAction;
import game.travel.Destination;
import game.travel.TravelEffect;

import java.util.List;

/**
 * A source of journeys an actor may take, whether a fixed ground or a carried device.
 */
public interface Teleportable {

    /**
     * Returns the journeys this source offers.
     *
     * @return an unmodifiable list of destinations
     */
    List<Destination> destinations();

    /**
     * Returns what happens to an actor travelling from here.
     *
     * @return an unmodifiable list of travel effects
     */
    List<TravelEffect> effects();

    /**
     * Returns the verb phrase describing the journey.
     *
     * @return the third person verb phrase
     */
    String verb();

    /**
     * Builds one journey action per destination this source offers.
     *
     * @return the journeys available from this source
     */
    default ActionList travelActions() {
        ActionList actions = new ActionList();
        for (Destination destination : destinations()) {
            actions.add(new TeleportAction(this, destination));
        }
        return actions;
    }
}
