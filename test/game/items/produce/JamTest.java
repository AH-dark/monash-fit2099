package game.items.produce;

import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.statistics.StatisticOperations;
import game.recipes.JamRecipe;
import game.support.TestFarmer;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import static edu.monash.fit2099.engine.actors.ActorStatistics.STAMINA;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * Unit tests for Jam
 * Verifies Jam restore stamina
 *
 * @author Teresa Hung
 * @version 1.0
 * @since 2026-10-31
 */
class JamTest {

    /**
     * Verifies that Jam made with one fruit only increase stamina by one
     * @throws Exception if test fails
     */
    @Test
    void jamMadeWithOneFruitRestoreOneStamina() throws Exception{
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        farmer.modifyStatistic(STAMINA, StatisticOperations.DECREASE, 10);
        map.addActor(farmer, map.at(1, 1));
        Jam jam = new Jam(1);
        jam.consume(farmer);
        assertEquals(11, farmer.getStatistic(STAMINA));
    }

    /**
     * Verifies that Jam made with five fruit only increase stamina by five
     * @throws Exception if test fails
     */
    @Test
    void jamMadeWithFiveFruitRestoreFiveStamina() throws Exception{
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        farmer.modifyStatistic(STAMINA, StatisticOperations.DECREASE, 10);
        map.addActor(farmer, map.at(1, 1));
        Jam jam = new Jam(5);
        jam.consume(farmer);
        assertEquals(15, farmer.getStatistic(STAMINA));
    }

    /**
     * Verifies that Jam made with ten fruit only increase stamina by ten
     * @throws Exception if test fails
     */
    @Test
    void jamMadeWithTenFruitRestoreTenStamina() throws Exception{
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        farmer.modifyStatistic(STAMINA, StatisticOperations.DECREASE, 10);
        map.addActor(farmer, map.at(1, 1));
        Jam jam = new Jam(10);
        jam.consume(farmer);
        assertEquals(20, farmer.getStatistic(STAMINA));
    }

    /**
     * Verifies that Jam made with ten fruit only increase stamina by ten
     * @throws Exception if test fails
     */
    @Test
    void jamMadeWithTenFruitDoesNotGoOverMaximumStamina() throws Exception{
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(1, 1));
        Jam jam = new Jam(10);
        jam.consume(farmer);
        assertEquals(20, farmer.getStatistic(STAMINA));
    }
}
