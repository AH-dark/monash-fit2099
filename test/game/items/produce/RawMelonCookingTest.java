package game.items.produce;

import edu.monash.fit2099.engine.positions.GameMap;
import game.grounds.facilities.CookingStation;
import game.recipes.JamRecipe;
import game.support.FixedRandom;
import game.support.TestFarmer;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import static edu.monash.fit2099.engine.actors.ActorStatistics.HEALTH;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for RawMelon when used to cook
 * Verifies when RawMelon is used in cooking, applies its ingredient effects
 *
 * @author Teresa Hung
 * @version 1.0
 * @since 2026-10-31
 */
class RawMelonCookingTest {
    /**
     * Verifies that melon bursts damage actors adjacent to the cooking station
     *
     * @throws Exception if test fails
     */
    @Test
    void rawMelonBursts() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        CookingStation cookingStation = new CookingStation();
        map.addActor(farmer, map.at(1, 1));
        map.at(2,2).setGround(cookingStation);
        farmer.getInventory().add(new RawMelon(new FixedRandom(0)));
        JamRecipe recipe = new JamRecipe();
        recipe.cook(farmer, map, map.at(2,2));
        assertEquals(85, farmer.getStatistic(HEALTH));
    }

    /**
     * Verifies that melon not bursting when used
     *
     * @throws Exception if test fails
     */
    @Test
    void rawMelonNotBursts() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        CookingStation cookingStation = new CookingStation();
        map.addActor(farmer, map.at(1, 1));
        map.at(2,2).setGround(cookingStation);
        farmer.getInventory().add(new RawMelon(new FixedRandom(99)));
        JamRecipe recipe = new JamRecipe();
        recipe.cook(farmer, map, map.at(2,2));
        assertEquals(100, farmer.getStatistic(HEALTH));
    }

    /**
     * Verifies that melon don't burst when the random value is 50
     *
     * @throws Exception if test fails
     */
    @Test
    void rawMelonNotBurstsAt50() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        CookingStation cookingStation = new CookingStation();
        map.addActor(farmer, map.at(1, 1));
        map.at(2,2).setGround(cookingStation);
        farmer.getInventory().add(new RawMelon(new FixedRandom(50)));
        JamRecipe recipe = new JamRecipe();
        recipe.cook(farmer, map, map.at(2,2));
        assertEquals(100, farmer.getStatistic(HEALTH));
    }
    /**
     * Verifies that melon bursts when the random value is 49
     *
     * @throws Exception if test fails
     */
    @Test
    void rawMelonNotBurstsAt49() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        CookingStation cookingStation = new CookingStation();
        map.addActor(farmer, map.at(1, 1));
        map.at(2,2).setGround(cookingStation);
        farmer.getInventory().add(new RawMelon(new FixedRandom(49)));
        JamRecipe recipe = new JamRecipe();
        recipe.cook(farmer, map, map.at(2,2));
        assertEquals(85, farmer.getStatistic(HEALTH));
    }

    /**
     * Verifies that melon only damage actors adjacent to the cooking station
     *
     * @throws Exception if test fails
     */
    @Test
    void rawMelonBurstsDoesNoDamageNonAdjacentActors() throws Exception {
        GameMap map = TestMaps.dirtMap(5, 5);
        TestFarmer farmer = new TestFarmer(20);
        TestFarmer farmer1 = new TestFarmer(20);
        CookingStation cookingStation = new CookingStation();
        map.addActor(farmer, map.at(1, 1));
        map.addActor(farmer1, map.at(4, 4));
        map.at(2,2).setGround(cookingStation);
        farmer.getInventory().add(new RawMelon(new FixedRandom(0)));
        JamRecipe recipe = new JamRecipe();
        recipe.cook(farmer, map, map.at(2,2));
        assertEquals(100, farmer1.getStatistic(HEALTH));
    }

}

