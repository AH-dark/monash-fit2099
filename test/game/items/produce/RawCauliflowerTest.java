package game.items.produce;

import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.GameMap;
import game.actions.ConsumeAction;
import game.support.FixedRandom;
import game.support.TestFarmer;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests eating a {@link RawCauliflower}, including its chance to leave another behind.
 */
class RawCauliflowerTest {

    private static String eat(TestFarmer farmer, GameMap map, RawCauliflower cauliflower) {
        farmer.getInventory().add(cauliflower);
        ActionList actions = cauliflower.allowableActions(farmer, map);
        assertEquals(1, actions.size());
        return assertInstanceOf(ConsumeAction.class, actions.get(0)).execute(farmer, map);
    }

    @Test
    void eatingHealsTwentyFiveAndCanLeaveAFreshCauliflower() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(1, 1));
        farmer.hurt(30);
        RawCauliflower cauliflower = new RawCauliflower(new FixedRandom(0));

        String result = eat(farmer, map, cauliflower);

        assertEquals(95, farmer.getStatistic(ActorStatistics.HEALTH));
        List<Item> items = farmer.getInventory().getItems();
        assertEquals(1, items.size());
        assertInstanceOf(RawCauliflower.class, items.get(0));
        assertNotSame(cauliflower, items.get(0));
        assertTrue(result.contains("Test Bob"));
    }

    @Test
    void eatingWithoutRegrowthLeavesInventoryEmpty() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(1, 1));
        farmer.hurt(30);

        eat(farmer, map, new RawCauliflower(new FixedRandom(1)));

        assertEquals(95, farmer.getStatistic(ActorStatistics.HEALTH));
        assertTrue(farmer.getInventory().getItems().isEmpty());
    }

    @Test
    void healingIsCappedAtMaximumHealth() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(1, 1));
        farmer.hurt(5);

        eat(farmer, map, new RawCauliflower(new FixedRandom(1)));

        assertEquals(100, farmer.getStatistic(ActorStatistics.HEALTH));
    }
}
