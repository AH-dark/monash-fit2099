package game.statuses;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.items.minerals.Stone;
import game.support.TestFarmer;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for the {@link TimedStatus} countdown at its boundaries.
 */
class TimedStatusTest {

    /**
     * A timed status that records how often its effect ran and can be cut short.
     */
    private static class CountingStatus extends TimedStatus {
        private int applications;

        CountingStatus(int duration) {
            super(duration);
        }

        @Override
        protected void applyEffect(Actor victim) {
            applications++;
        }

        void endNow() {
            setRemainingTurns(0);
        }

        int fullLength() {
            return duration();
        }
    }

    @Test
    void statusOnAnItemCountsDownWithoutHurtingTheActorBesideIt() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        Location tile = map.at(1, 1);
        map.addActor(farmer, tile);
        Stone stone = new Stone();
        tile.addItem(stone);
        stone.addStatus(new Burning(5, 2));

        stone.tickStatuses(tile);
        assertTrue(stone.hasStatus(Burning.class), "One turn of a two turn status remains");
        stone.tickStatuses(tile);

        assertFalse(stone.hasStatus(Burning.class), "Time runs out even with no actor to affect");
        assertEquals(100, farmer.getStatistic(ActorStatistics.HEALTH),
                "A status carried by an item never damages whoever shares its tile");
    }

    @Test
    void expiredStatusTickedAgainHasNoFurtherEffect() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        Location tile = map.at(1, 1);
        map.addActor(farmer, tile);
        Burning burn = new Burning(5, 1);

        burn.tickStatus(farmer, tile);
        burn.tickStatus(farmer, tile);

        assertEquals(95, farmer.getStatistic(ActorStatistics.HEALTH),
                "A one turn burn deals its damage once and never again");
        assertEquals(0, burn.remainingTurns(), "The countdown never goes negative");
        assertFalse(burn.isStatusActive());
    }

    @Test
    void zeroDurationStatusIsInactiveAndHarmless() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        Location tile = map.at(1, 1);
        map.addActor(farmer, tile);
        Burning burn = new Burning(5, 0);

        assertFalse(burn.isStatusActive(), "A status with no turns is over before it starts");
        burn.tickStatus(farmer, tile);

        assertEquals(100, farmer.getStatistic(ActorStatistics.HEALTH));
    }

    @Test
    void cuttingTheCountdownShortStopsTheEffectUntilRefreshed() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        Location tile = map.at(1, 1);
        map.addActor(farmer, tile);
        CountingStatus status = new CountingStatus(3);

        status.tickStatus(farmer, tile);
        status.endNow();
        status.tickStatus(farmer, tile);

        assertEquals(1, status.applications, "No effect runs once the countdown has been cut to zero");
        assertFalse(status.isStatusActive());

        status.refresh();
        assertEquals(3, status.fullLength());
        assertEquals(status.fullLength(), status.remainingTurns(),
                "Refreshing restores the full duration even after the status was cut short");
        assertTrue(status.isStatusActive());
    }

    @Test
    void healingNeverRaisesHealthAboveTheMaximum() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        Location tile = map.at(1, 1);
        map.addActor(farmer, tile);
        Healing healing = new Healing(2);

        healing.tickStatus(farmer, tile);
        healing.tickStatus(farmer, tile);

        assertEquals(farmer.getMaximumStatistic(ActorStatistics.HEALTH),
                farmer.getStatistic(ActorStatistics.HEALTH));
    }
}
