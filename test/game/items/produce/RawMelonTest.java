package game.items.produce;

import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.positions.GameMap;
import game.actions.ConsumeAction;
import game.support.TestFarmer;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests eating a {@link RawMelon} and removing it once its coating is used.
 */
class RawMelonTest {

    @Test
    void eatingRaisesMaximumHealthByTenAndRemovesTheMelon() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(1, 1));
        RawMelon melon = new RawMelon();
        farmer.getInventory().add(melon);

        new ConsumeAction(melon, melon).execute(farmer, map);

        assertEquals(110, farmer.getMaximumStatistic(ActorStatistics.HEALTH));
        assertFalse(farmer.getInventory().getItems().contains(melon));
    }

    @Test
    void coatingFromAMelonOnANeighbouringTileRemovesThatMelon() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(1, 1));
        RawMelon other = new RawMelon();
        RawMelon melon = new RawMelon();
        map.at(2, 2).addItem(other);
        map.at(2, 2).addItem(melon);

        melon.onCoatingApplied(farmer, map);

        assertFalse(map.at(2, 2).getItems().contains(melon));
        assertTrue(map.at(2, 2).getItems().contains(other));
    }

    @Test
    void coatingFromAMelonOutOfReachLeavesItInPlace() throws Exception {
        GameMap map = TestMaps.dirtMap(4, 4);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(0, 0));
        RawMelon melon = new RawMelon();
        map.at(3, 3).addItem(melon);

        melon.onCoatingApplied(farmer, map);

        assertTrue(map.at(3, 3).getItems().contains(melon));
    }

    @Test
    void coatingForAnActorNotOnTheMapRemovesNothing() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        RawMelon melon = new RawMelon();
        map.at(1, 1).addItem(melon);

        melon.onCoatingApplied(farmer, map);

        assertTrue(map.at(1, 1).getItems().contains(melon));
    }
}
