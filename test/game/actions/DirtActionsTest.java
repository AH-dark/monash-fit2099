package game.actions;

import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.grounds.Dirt;
import game.grounds.Puddle;
import game.grounds.Soil;
import game.items.tools.Hoe;
import game.items.tools.WateringCan;
import game.support.TestFarmer;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests the till and water options offered by {@link Dirt}.
 */
class DirtActionsTest {

    @Test
    void dirtUnderfootOffersTillingThenWatering() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        Location here = map.at(1, 1);
        map.addActor(farmer, here);

        ActionList actions = here.getGround().allowableActions(farmer, here, "");

        assertEquals(2, actions.size());
        assertInstanceOf(TillAction.class, actions.get(0));
        assertInstanceOf(WaterAction.class, actions.get(1));
        assertTrue(actions.get(0).menuDescription(farmer).contains("Dirt"));
        assertTrue(actions.get(1).menuDescription(farmer).contains("Dirt"));
    }

    @Test
    void neighbouringDirtOffersNothing() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(0, 1));

        assertEquals(0, map.at(1, 1).getGround().allowableActions(farmer, map.at(1, 1), "East").size());
    }

    @Test
    void offeredTillActionTurnsTheTileUnderfootIntoSoil() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        farmer.getInventory().add(new Hoe());
        Location here = map.at(1, 1);
        map.addActor(farmer, here);

        here.getGround().allowableActions(farmer, here, "").get(0).execute(farmer, map);

        assertInstanceOf(Soil.class, here.getGround());
        assertInstanceOf(Dirt.class, map.at(0, 0).getGround());
        assertEquals(18, farmer.getStatistic(ActorStatistics.STAMINA));
    }

    @Test
    void offeredWaterActionTurnsTheTileUnderfootIntoAPuddle() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        farmer.getInventory().add(new WateringCan());
        Location here = map.at(1, 1);
        map.addActor(farmer, here);

        here.getGround().allowableActions(farmer, here, "").get(1).execute(farmer, map);

        assertInstanceOf(Puddle.class, here.getGround());
        assertEquals(18, farmer.getStatistic(ActorStatistics.STAMINA));
    }

    @Test
    void wateringDirtNeedsTwoStamina() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(1);
        farmer.getInventory().add(new WateringCan());
        Location here = map.at(1, 1);
        map.addActor(farmer, here);

        String result = here.getGround().allowableActions(farmer, here, "").get(1).execute(farmer, map);

        assertInstanceOf(Dirt.class, here.getGround());
        assertEquals(1, farmer.getStatistic(ActorStatistics.STAMINA));
        assertTrue(result.contains("too tired"));
    }
}
