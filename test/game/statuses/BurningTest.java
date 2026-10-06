package game.statuses;

import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.support.TestFarmer;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link Burning} and the {@link TimedStatus} countdown it inherits,
 * covering the exact number of turns a burn runs for and how it is renewed.
 */
class BurningTest {

    @Test
    void burnDamagesItsVictimOncePerTurnForExactlyItsDuration() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        Location tile = map.at(1, 1);
        map.addActor(farmer, tile);
        farmer.addStatus(new Burning(5, 3));
        int before = farmer.getStatistic(ActorStatistics.HEALTH);

        // Tick more often than the burn lasts, to prove it stops on time.
        for (int turn = 0; turn < 6; turn++) {
            farmer.tickStatuses(tile);
        }

        assertEquals(before - 15, farmer.getStatistic(ActorStatistics.HEALTH),
                "A three turn burn at five damage costs exactly fifteen health");
    }

    @Test
    void burnIsRemovedOnceItsTimeIsUp() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        Location tile = map.at(1, 1);
        map.addActor(farmer, tile);
        farmer.addStatus(new Burning(5, 2));

        farmer.tickStatuses(tile);
        assertTrue(farmer.hasStatus(Burning.class), "The burn is still running after one turn");

        farmer.tickStatuses(tile);
        assertFalse(farmer.hasStatus(Burning.class), "The burn is gone once its turns are used up");
    }

    @Test
    void refreshingABurnRestartsItsCountdown() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        Location tile = map.at(1, 1);
        map.addActor(farmer, tile);
        Burning burn = new Burning(5, 3);
        farmer.addStatus(burn);

        farmer.tickStatuses(tile);
        burn.refresh();

        assertEquals(3, burn.remainingTurns(),
                "Refreshing a burn puts its countdown back to the full duration");
    }
}
