package game.actions;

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

/**
 * Tests for {@link TillAction} and {@link WaterAction}, covering ground
 * transformation, stamina cost, and the tool/stamina gate.
 */
class GroundActionTest {

    @Test
    void tillingDirtWithHoeAndStaminaProducesSoil() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        farmer.getInventory().add(new Hoe());
        Location target = map.at(1, 1);
        map.addActor(farmer, target);

        Dirt dirt = (Dirt) target.getGround();
        TillAction action = new TillAction(target, dirt);
        action.execute(farmer, map);

        assertInstanceOf(Soil.class, target.getGround(), "Tilled dirt becomes soil");
        assertEquals(18, farmer.getStatistic(ActorStatistics.STAMINA), "Tilling costs 2 stamina");
    }

    @Test
    void tillingFailsWithoutHoe() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        Location target = map.at(1, 1);
        map.addActor(farmer, target);

        Dirt dirt = (Dirt) target.getGround();
        String result = new TillAction(target, dirt).execute(farmer, map);

        assertInstanceOf(Dirt.class, target.getGround(), "Ground is unchanged without a hoe");
        assertEquals(20, farmer.getStatistic(ActorStatistics.STAMINA), "Stamina is unchanged on failure");
        assertEquals(true, result.contains("don't have a Hoe"), "Result explains the missing tool");
    }

    @Test
    void tillingFailsWhenTooTired() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(1);
        farmer.getInventory().add(new Hoe());
        Location target = map.at(1, 1);
        map.addActor(farmer, target);

        Dirt dirt = (Dirt) target.getGround();
        new TillAction(target, dirt).execute(farmer, map);

        assertInstanceOf(Dirt.class, target.getGround(), "Ground is unchanged when too tired");
        assertEquals(1, farmer.getStatistic(ActorStatistics.STAMINA), "Stamina is unchanged when too tired");
    }

    @Test
    void wateringDirtWithCanAndStaminaProducesPuddle() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        farmer.getInventory().add(new WateringCan());
        Location target = map.at(1, 1);
        map.addActor(farmer, target);

        Dirt dirt = (Dirt) target.getGround();
        WaterAction action = new WaterAction(target, dirt);
        action.execute(farmer, map);

        assertInstanceOf(Puddle.class, target.getGround(), "Watered dirt becomes a puddle");
        assertEquals(18, farmer.getStatistic(ActorStatistics.STAMINA), "Watering costs 2 stamina");
    }

    @Test
    void wateringFailsWithoutCan() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        Location target = map.at(1, 1);
        map.addActor(farmer, target);

        Dirt dirt = (Dirt) target.getGround();
        new WaterAction(target, dirt).execute(farmer, map);

        assertInstanceOf(Dirt.class, target.getGround(), "Ground is unchanged without a watering can");
        assertEquals(20, farmer.getStatistic(ActorStatistics.STAMINA), "Stamina is unchanged on failure");
    }

    @Test
    void wateringFailsWhenOneStaminaShortOfTheCost() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(1);
        farmer.getInventory().add(new WateringCan());
        Location target = map.at(1, 1);
        map.addActor(farmer, target);

        Dirt dirt = (Dirt) target.getGround();
        String result = new WaterAction(target, dirt).execute(farmer, map);

        assertInstanceOf(Dirt.class, target.getGround(), "Ground is unchanged when too tired");
        assertEquals(1, farmer.getStatistic(ActorStatistics.STAMINA), "Stamina is unchanged when too tired");
        assertEquals(true, result.contains("too tired"), "Result explains the failure");
    }

    @Test
    void wateringSucceedsWithExactlyTheStaminaCost() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(2);
        farmer.getInventory().add(new WateringCan());
        Location target = map.at(1, 1);
        map.addActor(farmer, target);

        Dirt dirt = (Dirt) target.getGround();
        new WaterAction(target, dirt).execute(farmer, map);

        assertInstanceOf(Puddle.class, target.getGround());
        assertEquals(0, farmer.getStatistic(ActorStatistics.STAMINA));
    }

    @Test
    void tillingSucceedsWithExactlyTwoStamina() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(2);
        farmer.getInventory().add(new Hoe());
        Location target = map.at(1, 1);
        map.addActor(farmer, target);

        Dirt dirt = (Dirt) target.getGround();
        new TillAction(target, dirt).execute(farmer, map);

        assertInstanceOf(Soil.class, target.getGround());
        assertEquals(0, farmer.getStatistic(ActorStatistics.STAMINA));
    }

    @Test
    void menuEntriesNameTheActorAndTheCurrentGround() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        Location target = map.at(1, 1);
        map.addActor(farmer, target);
        Dirt dirt = (Dirt) target.getGround();

        String till = new TillAction(target, dirt).menuDescription(farmer);
        String water = new WaterAction(target, dirt).menuDescription(farmer);

        for (String entry : new String[] {till, water}) {
            assertEquals(true, entry.contains(farmer.toString()) && entry.contains(dirt.toString()),
                    "Menu entry names who acts and on what, but was: " + entry);
        }
        assertEquals(true, till.contains("till"));
        assertEquals(true, water.contains("water"));
    }
}
