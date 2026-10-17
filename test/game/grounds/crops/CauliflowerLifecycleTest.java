package game.grounds.crops;

import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for the cauliflower growth lifecycle.
 */
class CauliflowerLifecycleTest {

    /**
     * Supplies predictable probability rolls and tracks attempts.
     */
    private static class SequenceRandom extends Random {

        private final int[] rolls;
        private int calls;

        SequenceRandom(int... rolls) {
            this.rolls = rolls;
        }

        @Override
        public int nextInt(int bound) {
            assertEquals(100, bound);
            assertTrue(calls < rolls.length,
                    "Unexpected extra probability check");
            return rolls[calls++];
        }

        int getCalls() {
            return calls;
        }
    }

    /**
     * Advances the plant at a location by a given number of turns.
     */
    private void advanceTurns(Location location, int turns) {
        for (int i = 0; i < turns; i++) {
            location.tick();
        }
    }

    @Test
    void sproutStartsAtZeroAndAllowsActorEntry() {
        CauliflowerSprout sprout = new CauliflowerSprout();

        assertEquals(0, sprout.getAge());
        assertTrue(sprout.canActorEnter(null));

        // Young stages must not inherit crop interactions.
        assertFalse(Crop.class.isInstance(sprout));
        assertFalse(WaterableCrop.class.isInstance(sprout));
    }

    @Test
    void sproutGrowsAtTurnFifteenWhenChanceSucceeds()
            throws Exception {

        GameMap map = TestMaps.dirtMap(3, 3);
        Location origin = map.at(1, 1);

        // Roll 24 succeeds because the successful range is 0-24.
        CauliflowerSprout sprout =
                new CauliflowerSprout(new SequenceRandom(24));

        origin.setGround(sprout);

        advanceTurns(origin, 14);

        assertSame(sprout, origin.getGround());
        assertEquals(14, sprout.getAge());

        advanceTurns(origin, 1);

        CauliflowerCrop crop = assertInstanceOf(
                CauliflowerCrop.class, origin.getGround());

        assertNotSame(sprout, crop);
        assertEquals(0, crop.getAge());
    }

    @Test
    void failedGrowthAtFifteenCanSucceedAtThirty()
            throws Exception {

        GameMap map = TestMaps.dirtMap(3, 3);
        Location origin = map.at(1, 1);

        // 25 fails at turn 15, then 24 succeeds at turn 30.
        SequenceRandom random = new SequenceRandom(25, 24);
        CauliflowerSprout sprout =
                new CauliflowerSprout(random);

        origin.setGround(sprout);

        advanceTurns(origin, 15);

        assertSame(sprout, origin.getGround());
        assertEquals(15, sprout.getAge());
        assertEquals(1, random.getCalls());

        advanceTurns(origin, 15);

        CauliflowerCrop crop = assertInstanceOf(
                CauliflowerCrop.class, origin.getGround());

        assertEquals(0, crop.getAge());
        assertEquals(2, random.getCalls());
    }

    @Test
    void growthAttemptsOccurOnlyEveryFifteenTurns()
            throws Exception {

        GameMap map = TestMaps.dirtMap(3, 3);
        Location origin = map.at(1, 1);

        // Both growth attempts fail.
        SequenceRandom random = new SequenceRandom(99, 99);
        CauliflowerSprout sprout =
                new CauliflowerSprout(random);

        origin.setGround(sprout);

        advanceTurns(origin, 14);
        assertEquals(0, random.getCalls());

        advanceTurns(origin, 1);
        assertEquals(1, random.getCalls());

        advanceTurns(origin, 14);
        assertEquals(1, random.getCalls());

        advanceTurns(origin, 1);
        assertEquals(2, random.getCalls());

        assertSame(sprout, origin.getGround());
        assertEquals(30, sprout.getAge());
    }

    @Test
    void separateSproutsHaveIndependentAges()
            throws Exception {

        GameMap map = TestMaps.dirtMap(3, 3);
        Location firstLocation = map.at(0, 0);
        Location secondLocation = map.at(2, 2);

        CauliflowerSprout first = new CauliflowerSprout();
        CauliflowerSprout second = new CauliflowerSprout();

        firstLocation.setGround(first);
        secondLocation.setGround(second);

        advanceTurns(firstLocation, 6);
        advanceTurns(secondLocation, 3);

        assertEquals(6, first.getAge());
        assertEquals(3, second.getAge());
    }

    @Test
    void matureCropStillRequiresFiveWaterings()
            throws Exception {

        GameMap map = TestMaps.dirtMap(3, 3);
        Location origin = map.at(1, 1);

        CauliflowerSprout sprout =
                new CauliflowerSprout(new SequenceRandom(0));

        origin.setGround(sprout);

        advanceTurns(origin, 15);

        CauliflowerCrop crop = assertInstanceOf(
                CauliflowerCrop.class, origin.getGround());

        // Mature crop retains its Assignment 2 behaviour.
        assertFalse(crop.canHarvest());

        for (int i = 0; i < 4; i++) {
            assertSame(crop, crop.wateredResult());
        }

        assertFalse(crop.canHarvest());

        assertSame(crop, crop.wateredResult());
        assertTrue(crop.canHarvest());
    }
}
