package game.statuses;

import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.positions.GameMap;
import game.actions.ConsumeAction;
import game.items.produce.RawStrawberry;
import game.support.TestFarmer;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProduceStatusTest {
    @Test
    void freshStrawberryHealsForExactlyTwoTurns() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(1, 1));
        farmer.hurt(10);
        RawStrawberry strawberry = new RawStrawberry(false);
        farmer.getInventory().add(strawberry);

        new ConsumeAction(strawberry, strawberry).execute(farmer, map);
        farmer.tickStatuses(map.locationOf(farmer));
        assertEquals(91, farmer.getStatistic(ActorStatistics.HEALTH));
        assertTrue(farmer.hasStatus(Healing.class));
        farmer.tickStatuses(map.locationOf(farmer));
        assertEquals(92, farmer.getStatistic(ActorStatistics.HEALTH));
        assertFalse(farmer.hasStatus(Healing.class));
        farmer.tickStatuses(map.locationOf(farmer));
        assertEquals(92, farmer.getStatistic(ActorStatistics.HEALTH));
        assertFalse(farmer.getInventory().getItems().contains(strawberry));
    }

    @Test
    void rottenStrawberryPoisonsForExactlyThreeTurns() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(1, 1));
        RawStrawberry strawberry = new RawStrawberry(true);
        farmer.getInventory().add(strawberry);

        new ConsumeAction(strawberry, strawberry).execute(farmer, map);
        for (int turn = 1; turn <= 3; turn++) {
            farmer.tickStatuses(map.locationOf(farmer));
            assertEquals(100 - turn, farmer.getStatistic(ActorStatistics.HEALTH));
            assertEquals(turn < 3, farmer.hasStatus(Rotting.class));
        }
        farmer.tickStatuses(map.locationOf(farmer));
        assertEquals(97, farmer.getStatistic(ActorStatistics.HEALTH));
    }
}
