package game.grounds.crops;

import game.statuses.Revived;
import game.support.LoopingRandom;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * REQ3: {@link Crop#rollRotten(int)} never rolls rotten produce while the crop is Revived.
 * Lives in the crops package because {@code rollRotten} is protected.
 */
class RevivedCropTest {

    @ParameterizedTest(name = "roll {0}, revived = {1} -> rotten = {2}")
    @DisplayName("Rot chance applies normally, but never while Revived")
    @CsvSource({
            "10, false, true",    // typical: roll under 50% -> rotten
            "60, false, false",   // roll over 50% -> fresh
            "10, true, false"     // same rotten roll, but Revived -> fresh
    })
    void revivedCropNeverRollsRotten(int roll, boolean revived, boolean expectedRotten) {
        StrawberryCrop crop = new StrawberryCrop(new LoopingRandom(roll));
        if (revived) {
            Revived.applyTo(crop, 10);
        }

        assertEquals(expectedRotten, crop.rollRotten(50));
    }
}
