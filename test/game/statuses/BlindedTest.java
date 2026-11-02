package game.statuses;

import game.actors.Farmer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link Blinded}: reapplying blindness replaces the old status so the
 * full duration starts again instead of stacking.
 */
class BlindedTest {

    @Test
    void reapplyingBlindnessRefreshesTheDurationWithoutStacking() {
        Farmer farmer = new Farmer("Bob");
        Blinded.applyTo(farmer, 5);

        farmer.tickStatuses(null);
        farmer.tickStatuses(null);

        Blinded.applyTo(farmer, 4);

        assertEquals(1, farmer.statusesOf(Blinded.class).size());
        assertTrue(farmer.hasStatus(Blinded.class));
        assertEquals(4, farmer.statusesOf(Blinded.class).get(0).remainingTurns());

        farmer.tickStatuses(null);
        farmer.tickStatuses(null);
        assertTrue(farmer.hasStatus(Blinded.class));

        farmer.tickStatuses(null);
        assertTrue(farmer.hasStatus(Blinded.class));
        farmer.tickStatuses(null);
        assertFalse(farmer.hasStatus(Blinded.class));
    }

}
