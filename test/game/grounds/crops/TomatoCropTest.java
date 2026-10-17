package game.grounds.crops;

import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.actions.HarvestAction;
import game.actions.WaterAction;
import game.capabilities.TradeResult;
import game.grounds.Dirt;
import game.items.produce.RawTomato;
import game.items.tools.WateringCan;
import game.support.FixedRandom;
import game.support.TestFarmer;
import game.support.TestMaps;
import game.grounds.Soil;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests harvesting and buying of {@link TomatoCrop}.
 */
class TomatoCropTest {

    private static long tomatoCropsOn(GameMap map) {
        long total = 0;
        for (int x : map.getXRange()) {
            for (int y : map.getYRange()) {
                if (map.at(x, y).getGround() instanceof TomatoCrop) {
                    total++;
                }
            }
        }
        return total;
    }

    @Test
    void harvestingYieldsTwoTomatoesRaisesMaxStaminaAndRevertsToDirt() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(0, 1));
        TomatoCrop crop = new TomatoCrop(new FixedRandom());
        map.at(1, 1).setGround(crop);

        new HarvestAction(map.at(1, 1), crop, "East").execute(farmer, map);

        assertEquals(2, farmer.getInventory().getItems().size());
        assertTrue(farmer.getInventory().getItems().stream().allMatch(RawTomato.class::isInstance));
        assertInstanceOf(Dirt.class, map.at(1, 1).getGround());
        assertEquals(21, farmer.getMaximumStatistic(ActorStatistics.STAMINA));
        // raising the maximum refills stamina after the two-point harvest cost
        assertEquals(21, farmer.getStatistic(ActorStatistics.STAMINA));
    }

    @Test
    void harvestingSucceedsWithExactlyTwoStamina() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(2);
        map.addActor(farmer, map.at(0, 1));
        TomatoCrop crop = new TomatoCrop(new FixedRandom());
        map.at(1, 1).setGround(crop);

        new HarvestAction(map.at(1, 1), crop, "East").execute(farmer, map);

        assertEquals(2, farmer.getInventory().getItems().size());
        assertEquals(3, farmer.getMaximumStatistic(ActorStatistics.STAMINA));
    }

    @Test
    void harvestingWithOneStaminaFailsWithoutSideEffects() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(1);
        map.addActor(farmer, map.at(0, 1));
        TomatoCrop crop = new TomatoCrop(new FixedRandom());
        map.at(1, 1).setGround(crop);

        String result = new HarvestAction(map.at(1, 1), crop, "East").execute(farmer, map);

        assertTrue(result.contains("too tired"));
        assertSame(crop, map.at(1, 1).getGround());
        assertTrue(farmer.getInventory().getItems().isEmpty());
        assertEquals(1, farmer.getStatistic(ActorStatistics.STAMINA));
        assertEquals(1, farmer.getMaximumStatistic(ActorStatistics.STAMINA));
    }

    @Test
    void tomatoOffersHarvestingButNotWatering() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        farmer.getInventory().add(new WateringCan());
        map.addActor(farmer, map.at(0, 1));
        TomatoCrop crop = new TomatoCrop(new FixedRandom());
        map.at(1, 1).setGround(crop);

        ActionList actions = crop.allowableActions(farmer, map.at(1, 1), "East");

        assertEquals(1, actions.size());
        assertInstanceOf(HarvestAction.class, actions.get(0));
        assertTrue(actions.getUnmodifiableActionList().stream().noneMatch(WaterAction.class::isInstance));
    }

    @Test
    void paidPurchasePlantsATomatoOnTheChosenNeighbourForFiveHundredCoins() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);

        for (Location tile : map.at(1, 1).getNearbyLocations(1)) {
            tile.setGround(new Soil());
        }

        TestFarmer farmer = new TestFarmer(20);
        TomatoCrop stock = new TomatoCrop(new FixedRandom(7, 1));

        TradeResult result = stock.buy(farmer, map.at(1, 1));

        assertEquals(500, result.coins());
        assertEquals(500, stock.getCost());
        assertInstanceOf(TomatoCrop.class, map.at(2, 2).getGround());
        assertEquals(1, tomatoCropsOn(map));
    }

    @Test
    void generousMerchantPlantsATomatoWithoutCharging() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);

        for (Location tile : map.at(1, 1).getNearbyLocations(1)) {
            tile.setGround(new Soil());
        }

        TestFarmer farmer = new TestFarmer(20);
        TomatoCrop stock = new TomatoCrop(new FixedRandom(0, 0));

        TradeResult result = stock.buy(farmer, map.at(1, 1));

        assertEquals(0, result.coins());
        assertInstanceOf(TomatoCrop.class, map.at(0, 0).getGround());
        assertEquals(1, tomatoCropsOn(map));
    }

    @Test
    void purchaseFailsWithoutChargingWhenMerchantIsSurroundedByCrops() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        for (Location tile : map.at(1, 1).getNearbyLocations(1)) {
            tile.setGround(new StrawberryCrop());
        }
        TomatoCrop stock = new TomatoCrop(new FixedRandom());

        TradeResult result = stock.buy(farmer, map.at(1, 1));

        assertEquals(0, result.coins());
        assertEquals(0, tomatoCropsOn(map));
        assertInstanceOf(Dirt.class, map.at(1, 1).getGround());
    }
}
