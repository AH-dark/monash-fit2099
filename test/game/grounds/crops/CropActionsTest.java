package game.grounds.crops;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.positions.GameMap;
import game.actions.HarvestAction;
import game.actions.WaterAction;
import game.grounds.Dirt;
import game.items.produce.RawTomato;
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
 * Tests the actions every crop offers to a nearby farmer.
 */
class CropActionsTest {

    @Test
    void everyWaterableCropOffersHarvestingAndWatering() throws Exception {
        // the public constructors the world map uses to place these crops
        List<WaterableCrop> crops = List.of(
                new ParsnipCrop(),
                new MelonCrop(),
                new StrawberryCrop(),
                new CauliflowerCrop());
        for (WaterableCrop crop : crops) {
            GameMap map = TestMaps.dirtMap(3, 3);
            TestFarmer farmer = new TestFarmer(20);
            map.addActor(farmer, map.at(0, 1));
            map.at(1, 1).setGround(crop);

            ActionList actions = crop.allowableActions(farmer, map.at(1, 1), "East");

            assertEquals(2, actions.size(), crop.toString());
            assertInstanceOf(HarvestAction.class, actions.get(0), crop.toString());
            assertInstanceOf(WaterAction.class, actions.get(1), crop.toString());
        }
    }

    @Test
    void offeredWaterActionWatersTheCropTile() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        farmer.getInventory().add(new WateringCan());
        map.addActor(farmer, map.at(0, 1));
        // the melon's 50% watering bonus misses
        MelonCrop crop = new MelonCrop(new FixedRandom(99));
        map.at(1, 1).setGround(crop);

        Action water = crop.allowableActions(farmer, map.at(1, 1), "East").get(1);
        String menu = water.menuDescription(farmer);
        water.execute(farmer, map);

        assertTrue(menu.contains("Melon"));
        assertEquals(19, farmer.getStatistic(ActorStatistics.STAMINA));
        assertSame(crop, map.at(1, 1).getGround());
    }

    @Test
    void offeredHarvestActionHarvestsTheCropTileAndNamesTheDirection() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(0, 1));
        TomatoCrop crop = new TomatoCrop(new FixedRandom());
        map.at(1, 1).setGround(crop);

        Action harvest = crop.allowableActions(farmer, map.at(1, 1), "East").get(0);
        String menu = harvest.menuDescription(farmer);
        harvest.execute(farmer, map);

        assertTrue(menu.contains("Test Bob"));
        assertTrue(menu.contains("East"));
        assertInstanceOf(Dirt.class, map.at(1, 1).getGround());
        assertTrue(farmer.getInventory().getItems().stream().allMatch(RawTomato.class::isInstance));
    }

    @Test
    void harvestMenuOmitsDirectionWhenStandingOnTheCrop() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        TomatoCrop crop = new TomatoCrop(new FixedRandom());
        map.at(1, 1).setGround(crop);
        map.addActor(farmer, map.at(1, 1));

        String menu = crop.allowableActions(farmer, map.at(1, 1), "").get(0).menuDescription(farmer);

        assertTrue(menu.contains("Test Bob"));
        assertFalse(menu.contains(" to the "));
    }
}
