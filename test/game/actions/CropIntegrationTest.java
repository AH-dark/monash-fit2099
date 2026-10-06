package game.actions;

import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.positions.GameMap;
import game.grounds.Dirt;
import game.grounds.Puddle;
import game.grounds.crops.CauliflowerCrop;
import game.grounds.crops.TomatoCrop;
import game.grounds.facilities.PreservesJar;
import game.actors.Farmer;
import game.support.FixedRandom;
import game.support.TestFarmer;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CropIntegrationTest {
    @Test
    void cauliflowerWaterConvertsFacilitiesButPreservesOtherCrops() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Farmer farmer = new Farmer("Test");
        map.addActor(farmer, map.at(2, 2));
        CauliflowerCrop crop = new CauliflowerCrop(new FixedRandom(0));
        map.at(1, 1).setGround(crop);
        map.at(0, 1).setGround(new PreservesJar());
        TomatoCrop tomato = new TomatoCrop();
        map.at(1, 0).setGround(tomato);

        new WaterAction(map.at(1, 1), crop).execute(farmer, map);

        assertInstanceOf(Puddle.class, map.at(0, 1).getGround());
        assertSame(tomato, map.at(1, 0).getGround());
        assertSame(crop, map.at(1, 1).getGround());
        assertEquals(18, farmer.getStatistic(ActorStatistics.STAMINA));
    }

    @Test
    void immatureCauliflowerFailsWithoutSpendingHarvestStamina() throws Exception {
        for (int waterings = 0; waterings < 5; waterings++) {
            GameMap map = TestMaps.dirtMap(3, 3);
            TestFarmer farmer = new TestFarmer(20);
            map.addActor(farmer, map.at(0, 1));
            CauliflowerCrop crop = new CauliflowerCrop();
            map.at(1, 1).setGround(crop);
            for (int i = 0; i < waterings; i++) {
                crop.wateredResult();
            }

            String result = new HarvestAction(map.at(1, 1), crop, "East").execute(farmer, map);

            assertTrue(result.contains("yet"));
            assertEquals(20, farmer.getStatistic(ActorStatistics.STAMINA));
            assertSame(crop, map.at(1, 1).getGround());
            assertTrue(farmer.getInventory().getItems().isEmpty());
        }
    }

    @Test
    void cauliflowerIsHarvestableAfterExactlyFiveWaterings() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(0, 1));
        CauliflowerCrop crop = new CauliflowerCrop();
        map.at(1, 1).setGround(crop);
        for (int i = 0; i < 5; i++) {
            crop.wateredResult();
        }

        new HarvestAction(map.at(1, 1), crop, "East").execute(farmer, map);

        assertEquals(17, farmer.getStatistic(ActorStatistics.STAMINA));
        assertInstanceOf(Dirt.class, map.at(1, 1).getGround());
    }
}
