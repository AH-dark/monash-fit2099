package game.behaviours;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertThrows;

/** Rejects unusable success messages at the plant-behaviour contract boundary. */
class PlantBehaviourResultTest {
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void immediateSuccessRequiresAnActualMessage(String message) {
        assertThrows(IllegalArgumentException.class, () -> PlantBehaviourResult.immediate(message));
    }
}
