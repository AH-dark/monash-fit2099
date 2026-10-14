package game.grounds.crops;

import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.actions.HarvestAction;
import game.actions.WaterAction;
import game.grounds.Dirt;
import game.items.produce.RawCauliflower;
import game.items.tools.WateringCan;
import game.support.FixedRandom;
import game.support.TestFarmer;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests the chance-based harvest and watering spill of {@link CauliflowerCrop}.
 */
class CauliflowerCropTest {

    private static CauliflowerCrop matureCrop(FixedRandom random) {
        CauliflowerCrop crop = new CauliflowerCrop(random);
        for (int i = 0; i < 5; i++) {
            crop.wateredResult();
        }
        return crop;
    }

    @Test
    void successfulHarvestOfMatureCropYieldsACauliflower() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(0, 1));
        CauliflowerCrop crop = matureCrop(new FixedRandom(49));
        map.at(1, 1).setGround(crop);

        new HarvestAction(map.at(1, 1), crop, "East").execute(farmer, map);

        assertEquals(1, farmer.getInventory().getItems().size());
        assertInstanceOf(RawCauliflower.class, farmer.getInventory().getItems().get(0));
        assertInstanceOf(Dirt.class, map.at(1, 1).getGround());
        assertEquals(17, farmer.getStatistic(ActorStatistics.STAMINA));
    }

    @Test
    void failedHarvestOfMatureCropStillConsumesTheCropAndStamina() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(0, 1));
        CauliflowerCrop crop = matureCrop(new FixedRandom(50));
        map.at(1, 1).setGround(crop);

        String result = new HarvestAction(map.at(1, 1), crop, "East").execute(farmer, map);

        assertTrue(result.contains("failed"));
        assertTrue(farmer.getInventory().getItems().isEmpty());
        assertInstanceOf(Dirt.class, map.at(1, 1).getGround());
        assertEquals(17, farmer.getStatistic(ActorStatistics.STAMINA));
    }

    @Test
    void matureCropNeedsThreeStaminaToHarvest() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(2);
        map.addActor(farmer, map.at(0, 1));
        CauliflowerCrop crop = matureCrop(new FixedRandom());
        map.at(1, 1).setGround(crop);

        String result = new HarvestAction(map.at(1, 1), crop, "East").execute(farmer, map);

        assertTrue(result.contains("too tired"));
        assertSame(crop, map.at(1, 1).getGround());
        assertEquals(2, farmer.getStatistic(ActorStatistics.STAMINA));
    }

    @Test
    void unluckyWateringLeavesNeighboursDry() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        farmer.getInventory().add(new WateringCan());
        map.addActor(farmer, map.at(0, 1));
        CauliflowerCrop crop = new CauliflowerCrop(new FixedRandom(50));
        map.at(1, 1).setGround(crop);

        String result = new WaterAction(map.at(1, 1), crop).execute(farmer, map);

        for (Location tile : map.at(1, 1).getNearbyLocations(1)) {
            assertInstanceOf(Dirt.class, tile.getGround());
        }
        assertSame(crop, map.at(1, 1).getGround());
        assertEquals(18, farmer.getStatistic(ActorStatistics.STAMINA));
        assertFalse(result.contains("Nearby"));
    }
}
