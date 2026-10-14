package game.grounds.crops;

import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.positions.GameMap;
import game.actions.HarvestAction;
import game.actions.WaterAction;
import game.grounds.Dirt;
import game.items.produce.RawMelon;
import game.items.tools.WateringCan;
import game.support.FixedRandom;
import game.support.TestFarmer;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests watering and the explosive harvest of {@link MelonCrop}.
 */
class MelonCropTest {

    @Test
    void safeHarvestYieldsAMelonCostsFiveStaminaAndRevertsToDirt() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(0, 1));
        MelonCrop crop = new MelonCrop(new FixedRandom(50));
        map.at(1, 1).setGround(crop);

        new HarvestAction(map.at(1, 1), crop, "East").execute(farmer, map);

        assertEquals(1, farmer.getInventory().getItems().size());
        assertInstanceOf(RawMelon.class, farmer.getInventory().getItems().get(0));
        assertInstanceOf(Dirt.class, map.at(1, 1).getGround());
        assertEquals(15, farmer.getStatistic(ActorStatistics.STAMINA));
        assertEquals(100, farmer.getStatistic(ActorStatistics.HEALTH));
    }

    @Test
    void unwateredMelonExplodesForTwentyDamageOnAdjacentActorsOnly() throws Exception {
        GameMap map = TestMaps.dirtMap(4, 4);
        TestFarmer farmer = new TestFarmer(20);
        TestFarmer neighbour = new TestFarmer(20);
        TestFarmer bystander = new TestFarmer(20);
        map.addActor(farmer, map.at(0, 1));
        map.addActor(neighbour, map.at(2, 2));
        map.addActor(bystander, map.at(3, 3));
        MelonCrop crop = new MelonCrop(new FixedRandom(49));
        map.at(1, 1).setGround(crop);

        new HarvestAction(map.at(1, 1), crop, "East").execute(farmer, map);

        assertTrue(farmer.getInventory().getItems().isEmpty());
        assertInstanceOf(Dirt.class, map.at(1, 1).getGround());
        assertEquals(80, farmer.getStatistic(ActorStatistics.HEALTH));
        assertEquals(80, neighbour.getStatistic(ActorStatistics.HEALTH));
        assertEquals(100, bystander.getStatistic(ActorStatistics.HEALTH));
        assertEquals(15, farmer.getStatistic(ActorStatistics.STAMINA));
    }

    @Test
    void explosionAlsoHurtsAnActorStandingOnTheCrop() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        MelonCrop crop = new MelonCrop(new FixedRandom(0));
        map.at(1, 1).setGround(crop);
        map.addActor(farmer, map.at(1, 1));

        new HarvestAction(map.at(1, 1), crop, "").execute(farmer, map);

        assertEquals(80, farmer.getStatistic(ActorStatistics.HEALTH));
    }

    @Test
    void eachWateringReducesExplosionDamageByOne() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(0, 1));
        MelonCrop crop = new MelonCrop(new FixedRandom(49));
        map.at(1, 1).setGround(crop);
        for (int i = 0; i < 5; i++) {
            assertSame(crop, crop.wateredResult());
        }

        new HarvestAction(map.at(1, 1), crop, "East").execute(farmer, map);

        assertEquals(85, farmer.getStatistic(ActorStatistics.HEALTH));
    }

    @Test
    void explosionDamageNeverDropsBelowZeroForAWellWateredMelon() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(0, 1));
        farmer.hurt(10);
        MelonCrop crop = new MelonCrop(new FixedRandom(49));
        map.at(1, 1).setGround(crop);
        for (int i = 0; i < 25; i++) {
            crop.wateredResult();
        }

        new HarvestAction(map.at(1, 1), crop, "East").execute(farmer, map);

        assertEquals(90, farmer.getStatistic(ActorStatistics.HEALTH));
        assertTrue(farmer.getInventory().getItems().isEmpty());
    }

    @Test
    void harvestingWithFourStaminaFailsWithoutExploding() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(4);
        map.addActor(farmer, map.at(0, 1));
        MelonCrop crop = new MelonCrop(new FixedRandom());
        map.at(1, 1).setGround(crop);

        String result = new HarvestAction(map.at(1, 1), crop, "East").execute(farmer, map);

        assertTrue(result.contains("too tired"));
        assertSame(crop, map.at(1, 1).getGround());
        assertEquals(4, farmer.getStatistic(ActorStatistics.STAMINA));
        assertEquals(100, farmer.getStatistic(ActorStatistics.HEALTH));
    }

    @Test
    void luckyWateringRaisesMaximumStaminaByOneAndRefillsIt() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        farmer.getInventory().add(new WateringCan());
        map.addActor(farmer, map.at(0, 1));
        MelonCrop crop = new MelonCrop(new FixedRandom(49));
        map.at(1, 1).setGround(crop);

        new WaterAction(map.at(1, 1), crop).execute(farmer, map);

        assertSame(crop, map.at(1, 1).getGround());
        assertEquals(21, farmer.getMaximumStatistic(ActorStatistics.STAMINA));
        // raising a maximum refills the statistic, after the one-point watering cost
        assertEquals(21, farmer.getStatistic(ActorStatistics.STAMINA));
    }

    @Test
    void unluckyWateringLeavesMaximumStaminaUnchanged() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        farmer.getInventory().add(new WateringCan());
        map.addActor(farmer, map.at(0, 1));
        MelonCrop crop = new MelonCrop(new FixedRandom(50));
        map.at(1, 1).setGround(crop);

        new WaterAction(map.at(1, 1), crop).execute(farmer, map);

        assertEquals(20, farmer.getMaximumStatistic(ActorStatistics.STAMINA));
        assertEquals(19, farmer.getStatistic(ActorStatistics.STAMINA));
    }
}
