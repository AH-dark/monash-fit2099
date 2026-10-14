package game.grounds.crops;

import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.actions.HarvestAction;
import game.actions.WaterAction;
import game.capabilities.FoodAbility;
import game.grounds.Dirt;
import game.items.produce.RawStrawberry;
import game.items.tools.WateringCan;
import game.support.FixedRandom;
import game.support.TestFarmer;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests the yield, rot and survival rules of {@link StrawberryCrop}.
 */
class StrawberryCropTest {

    private static long strawberriesAt(Location location) {
        return location.getItems().stream().filter(item -> item instanceof RawStrawberry).count();
    }

    private static TestFarmer farmerNextToCrop(GameMap map, StrawberryCrop crop) throws Exception {
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(0, 1));
        map.at(1, 1).setGround(crop);
        return farmer;
    }

    @Test
    void harvestYieldsTwoStrawberriesWhoseRotIsRolledSeparately() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        // first strawberry rolls 50 (fresh), second rolls 49 (rotten), crop survives on 99
        StrawberryCrop crop = new StrawberryCrop(new FixedRandom(50, 49, 99));
        TestFarmer farmer = farmerNextToCrop(map, crop);

        new HarvestAction(map.at(1, 1), crop, "East").execute(farmer, map);

        List<Item> items = farmer.getInventory().getItems();
        assertEquals(2, items.size());
        assertTrue(items.stream().allMatch(RawStrawberry.class::isInstance));
        assertFalse(items.get(0).hasAbility(FoodAbility.IS_ROTTEN));
        assertTrue(items.get(1).hasAbility(FoodAbility.IS_ROTTEN));
        assertTrue(items.get(1).toString().contains("Rotten"));
        assertEquals(19, farmer.getStatistic(ActorStatistics.STAMINA));
        assertSame(crop, map.at(1, 1).getGround());
    }

    @Test
    void unwateredCropIsDestroyedOnARemovalRollBelowFifty() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        StrawberryCrop crop = new StrawberryCrop(new FixedRandom(99, 99, 49));
        TestFarmer farmer = farmerNextToCrop(map, crop);

        new HarvestAction(map.at(1, 1), crop, "East").execute(farmer, map);

        assertInstanceOf(Dirt.class, map.at(1, 1).getGround());
        assertEquals(2, farmer.getInventory().getItems().size());
    }

    @Test
    void unwateredCropSurvivesARemovalRollOfFifty() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        StrawberryCrop crop = new StrawberryCrop(new FixedRandom(99, 99, 50));
        TestFarmer farmer = farmerNextToCrop(map, crop);

        new HarvestAction(map.at(1, 1), crop, "East").execute(farmer, map);

        assertSame(crop, map.at(1, 1).getGround());
    }

    @Test
    void tenWateringsLowerTheRemovalChanceToForty() throws Exception {
        GameMap survives = TestMaps.dirtMap(3, 3);
        StrawberryCrop sturdy = new StrawberryCrop(new FixedRandom(99, 99, 40));
        TestFarmer farmer = farmerNextToCrop(survives, sturdy);
        GameMap destroyed = TestMaps.dirtMap(3, 3);
        StrawberryCrop fragile = new StrawberryCrop(new FixedRandom(99, 99, 39));
        TestFarmer other = farmerNextToCrop(destroyed, fragile);
        for (int i = 0; i < 10; i++) {
            assertSame(sturdy, sturdy.wateredResult());
            fragile.wateredResult();
        }

        new HarvestAction(survives.at(1, 1), sturdy, "East").execute(farmer, survives);
        new HarvestAction(destroyed.at(1, 1), fragile, "East").execute(other, destroyed);

        assertSame(sturdy, survives.at(1, 1).getGround());
        assertInstanceOf(Dirt.class, destroyed.at(1, 1).getGround());
    }

    @Test
    void cropWateredFiftyTimesCanNoLongerBeDestroyed() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        StrawberryCrop crop = new StrawberryCrop(new FixedRandom(99, 99, 0));
        TestFarmer farmer = farmerNextToCrop(map, crop);
        for (int i = 0; i < 55; i++) {
            crop.wateredResult();
        }

        new HarvestAction(map.at(1, 1), crop, "East").execute(farmer, map);

        assertSame(crop, map.at(1, 1).getGround());
    }

    @Test
    void wateringDropsTwoStrawberriesOnChosenNeighbours() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        // (0,0) gets a fresh strawberry, (2,2) gets a rotten one
        StrawberryCrop crop = new StrawberryCrop(new FixedRandom(0, 99, 7, 0));
        TestFarmer farmer = farmerNextToCrop(map, crop);
        farmer.getInventory().add(new WateringCan());

        new WaterAction(map.at(1, 1), crop).execute(farmer, map);

        assertSame(crop, map.at(1, 1).getGround());
        assertEquals(19, farmer.getStatistic(ActorStatistics.STAMINA));
        assertEquals(1, strawberriesAt(map.at(0, 0)));
        assertFalse(map.at(0, 0).getItems().get(0).hasAbility(FoodAbility.IS_ROTTEN));
        assertEquals(1, strawberriesAt(map.at(2, 2)));
        assertTrue(map.at(2, 2).getItems().get(0).hasAbility(FoodAbility.IS_ROTTEN));
        assertEquals(0, strawberriesAt(map.at(1, 1)));
        assertTrue(farmer.getInventory().getItems().stream().noneMatch(RawStrawberry.class::isInstance));
    }

    @Test
    void wateringACropWithNoNeighboursDropsNothing() throws Exception {
        GameMap map = TestMaps.dirtMap(1, 1);
        StrawberryCrop crop = new StrawberryCrop(new FixedRandom());
        map.at(0, 0).setGround(crop);
        TestFarmer farmer = new TestFarmer(20);
        farmer.getInventory().add(new WateringCan());
        map.addActor(farmer, map.at(0, 0));

        String result = new WaterAction(map.at(0, 0), crop).execute(farmer, map);

        assertSame(crop, map.at(0, 0).getGround());
        assertEquals(0, strawberriesAt(map.at(0, 0)));
        assertEquals(19, farmer.getStatistic(ActorStatistics.STAMINA));
        assertFalse(result.contains("strawberries"));
    }

    @Test
    void wateringWithoutStaminaDropsNothing() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        StrawberryCrop crop = new StrawberryCrop(new FixedRandom());
        TestFarmer farmer = new TestFarmer(0);
        farmer.getInventory().add(new WateringCan());
        map.addActor(farmer, map.at(0, 1));
        map.at(1, 1).setGround(crop);

        new WaterAction(map.at(1, 1), crop).execute(farmer, map);

        for (Location tile : map.at(1, 1).getNearbyLocations(1)) {
            assertEquals(0, strawberriesAt(tile));
        }
    }
}
