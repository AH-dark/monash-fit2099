package game.grounds.crops;

import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.actions.BuyAction;
import game.actions.HarvestAction;
import game.actions.WaterAction;
import game.actors.Farmer;
import game.actors.Merchant;
import game.capabilities.TradeResult;
import game.grounds.Dirt;
import game.items.produce.RawParsnip;
import game.items.tools.WateringCan;
import game.support.FixedRandom;
import game.support.TestFarmer;
import game.support.TestMaps;
import game.grounds.Soil;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests watering, harvesting and buying of {@link ParsnipCrop}.
 */
class ParsnipCropTest {

    private static long parsnipsAt(Location location) {
        return location.getItems().stream().filter(item -> item instanceof RawParsnip).count();
    }

    private static long parsnipsAround(GameMap map) {
        long total = 0;
        for (int x : map.getXRange()) {
            for (int y : map.getYRange()) {
                total += parsnipsAt(map.at(x, y));
            }
        }
        return total;
    }

    @Test
    void wateringHealsTwentyCostsOneStaminaAndKeepsCropWhenRemovalRollMisses() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        farmer.getInventory().add(new WateringCan());
        map.addActor(farmer, map.at(0, 1));
        farmer.hurt(30);
        ParsnipCrop crop = new ParsnipCrop(new FixedRandom(11));
        map.at(1, 1).setGround(crop);

        new WaterAction(map.at(1, 1), crop).execute(farmer, map);

        assertSame(crop, map.at(1, 1).getGround());
        assertEquals(19, farmer.getStatistic(ActorStatistics.STAMINA));
        assertEquals(90, farmer.getStatistic(ActorStatistics.HEALTH));
    }

    @Test
    void firstWateringWithersCropOnElevenPercentBoundary() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        farmer.getInventory().add(new WateringCan());
        map.addActor(farmer, map.at(0, 1));
        ParsnipCrop crop = new ParsnipCrop(new FixedRandom(10));
        map.at(1, 1).setGround(crop);

        new WaterAction(map.at(1, 1), crop).execute(farmer, map);

        assertInstanceOf(Dirt.class, map.at(1, 1).getGround());
        assertEquals(19, farmer.getStatistic(ActorStatistics.STAMINA));
    }

    @Test
    void witherChanceGrowsByOnePercentPerWatering() {
        ParsnipCrop crop = new ParsnipCrop(new FixedRandom(11, 11));

        assertSame(crop, crop.wateredResult());
        assertInstanceOf(Dirt.class, crop.wateredResult());
    }

    @Test
    void witherChanceReachesCertaintyAfterNinetyWaterings() {
        int[] draws = new int[90];
        Arrays.fill(draws, 99);
        ParsnipCrop crop = new ParsnipCrop(new FixedRandom(draws));

        for (int watering = 1; watering < 90; watering++) {
            assertSame(crop, crop.wateredResult(), "watering " + watering);
        }
        assertInstanceOf(Dirt.class, crop.wateredResult());
    }

    @Test
    void wateringFailsWithoutCanAndLeavesCropAndStatsUntouched() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(0, 1));
        farmer.hurt(30);
        ParsnipCrop crop = new ParsnipCrop(new FixedRandom());
        map.at(1, 1).setGround(crop);

        new WaterAction(map.at(1, 1), crop).execute(farmer, map);

        assertSame(crop, map.at(1, 1).getGround());
        assertEquals(20, farmer.getStatistic(ActorStatistics.STAMINA));
        assertEquals(70, farmer.getStatistic(ActorStatistics.HEALTH));
    }

    @Test
    void harvestingYieldsOneParsnipCostsOneStaminaAndRevertsToDirt() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(0, 1));
        ParsnipCrop crop = new ParsnipCrop(new FixedRandom(1));
        map.at(1, 1).setGround(crop);

        new HarvestAction(map.at(1, 1), crop, "East").execute(farmer, map);

        assertEquals(1, farmer.getInventory().getItems().size());
        assertInstanceOf(RawParsnip.class, farmer.getInventory().getItems().get(0));
        assertInstanceOf(Dirt.class, map.at(1, 1).getGround());
        assertEquals(19, farmer.getStatistic(ActorStatistics.STAMINA));
        assertEquals(0, parsnipsAround(map));
    }

    @Test
    void harvestingCanScatterAnExtraParsnipOnANeighbouringTile() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(0, 1));
        // nextBoolean -> true, then the last neighbour of (1,1), which is (2,2)
        ParsnipCrop crop = new ParsnipCrop(new FixedRandom(0, 7));
        map.at(1, 1).setGround(crop);

        new HarvestAction(map.at(1, 1), crop, "East").execute(farmer, map);

        assertEquals(1, farmer.getInventory().getItems().size());
        assertEquals(1, parsnipsAt(map.at(2, 2)));
        assertEquals(1, parsnipsAround(map));
    }

    @Test
    void harvestingFailsWhenFarmerHasNoStamina() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(0);
        map.addActor(farmer, map.at(0, 1));
        ParsnipCrop crop = new ParsnipCrop(new FixedRandom());
        map.at(1, 1).setGround(crop);

        String result = new HarvestAction(map.at(1, 1), crop, "East").execute(farmer, map);

        assertTrue(result.contains("too tired"));
        assertSame(crop, map.at(1, 1).getGround());
        assertTrue(farmer.getInventory().getItems().isEmpty());
    }

    @Test
    void buyingPlantsOnAFreeNeighbourAndDropsThreeParsnipsAroundIt() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        TomatoCrop existing = new TomatoCrop();
        map.at(0, 0).setGround(existing);

        for (Location tile : map.at(1, 1).getNearbyLocations(1)) {
            if (tile.getGround() instanceof Dirt) {
                tile.setGround(new Soil());
            }
        }

        // free neighbours of (1,1) skip the tomato at (0,0), so index 0 is (0,1);
        // neighbours of (0,1) are (0,0),(0,2),(1,0),(1,1),(1,2)
        ParsnipCrop stock = new ParsnipCrop(new FixedRandom(0, 1, 1, 4));

        TradeResult result = stock.buy(farmer, map.at(1, 1));

        assertEquals(250, result.coins());
        assertEquals(250, stock.getCost());
        assertInstanceOf(ParsnipCrop.class, map.at(0, 1).getGround());
        assertSame(existing, map.at(0, 0).getGround());
        assertEquals(2, parsnipsAt(map.at(0, 2)));
        assertEquals(1, parsnipsAt(map.at(1, 2)));
        assertEquals(3, parsnipsAround(map));
    }

    @Test
    void buyingIsFreeAndPlantsNothingWhenEveryNeighbourIsACrop() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        for (Location tile : map.at(1, 1).getNearbyLocations(1)) {
            tile.setGround(new TomatoCrop());
        }
        ParsnipCrop stock = new ParsnipCrop(new FixedRandom());

        TradeResult result = stock.buy(farmer, map.at(1, 1));

        assertEquals(0, result.coins());
        assertInstanceOf(Dirt.class, map.at(1, 1).getGround());
        assertEquals(0, parsnipsAround(map));
    }

    @Test
    void buyingThroughTheMerchantDeductsTheParsnipPrice() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Farmer farmer = new Farmer("Buyer");
        Merchant merchant = new Merchant();
        map.addActor(farmer, map.at(0, 0));
        map.addActor(merchant, map.at(1, 1));

        for (Location tile : map.at(1, 1).getNearbyLocations(1)) {
            tile.setGround(new Soil());
        }

        int coinsBefore = farmer.getStatistic(ActorStatistics.MANA);
        ParsnipCrop stock = new ParsnipCrop(new FixedRandom(7, 0, 0, 0));

        new BuyAction(stock, merchant).execute(farmer, map);

        assertEquals(coinsBefore - 250, farmer.getStatistic(ActorStatistics.MANA));
        assertInstanceOf(ParsnipCrop.class, map.at(2, 2).getGround());
        // (2,2) has neighbours (1,1),(1,2),(2,1); index 0 is the merchant's tile
        assertEquals(3, parsnipsAt(map.at(1, 1)));
    }
}
