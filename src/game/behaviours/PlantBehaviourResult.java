package game.behaviours;

import java.util.Objects;
import java.util.Optional;

/**
 * Represents the outcome of a successful plant behaviour.
 *
 * A behaviour may report its success immediately or defer
 * reporting until an asynchronous effect is completed.
 */
public record PlantBehaviourResult(Optional<String> immediateMessage) {

    /**
     * Validates the result's message container.
     *
     * @param immediateMessage an optional immediate message
     */
    public PlantBehaviourResult {
        Objects.requireNonNull(immediateMessage);
    }

    /**
     * Creates a successful result with an immediate message.
     *
     * @param message the success message
     * @return a result containing the message
     */
    public static PlantBehaviourResult immediate(String message) {
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("Message cannot be blank");
        }
        return new PlantBehaviourResult(Optional.of(message));
    }

    /**
     * Creates a successful result whose reporting is deferred.
     *
     * @return a successful result without an immediate message
     */
    public static PlantBehaviourResult deferred() {
        return new PlantBehaviourResult(Optional.empty());
    }
}
