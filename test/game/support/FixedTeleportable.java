package game.support;

import game.capabilities.Teleportable;
import game.travel.Destination;
import game.travel.TravelEffect;

import java.util.List;

/**
 * A minimal journey source for tests that construct {@link game.actions.TeleportAction}
 * directly, without a ground or carried item behind it.
 */
public class FixedTeleportable implements Teleportable {

    private final String verb;
    private final List<TravelEffect> effects;

    /**
     * Constructor for a journey with no side effects.
     *
     * @param verb the third person verb phrase describing the journey
     */
    public FixedTeleportable(String verb) {
        this(verb, List.of());
    }

    /**
     * Constructor for a journey with side effects.
     *
     * @param verb the third person verb phrase describing the journey
     * @param effects what happens to the actor along the way
     */
    public FixedTeleportable(String verb, List<TravelEffect> effects) {
        this.verb = verb;
        this.effects = effects;
    }

    @Override
    public List<Destination> destinations() {
        return List.of();
    }

    @Override
    public List<TravelEffect> effects() {
        return effects;
    }

    @Override
    public String verb() {
        return verb;
    }
}
