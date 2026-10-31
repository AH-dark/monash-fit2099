package game.items.produce;

import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.statistics.StatisticOperations;
import game.support.TestFarmer;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import static edu.monash.fit2099.engine.actors.ActorStatistics.HEALTH;
import static edu.monash.fit2099.engine.actors.ActorStatistics.STAMINA;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit tests for HarvestFeast
 * Verifies HarvestFeast restore health and stamina
 *
 * @author Teresa Hung
 * @version 1.0
 * @since 2026-10-31
 */
class HarvestFeastTest {
    /**
     * Verifies that HarvestFeast increase Max SP by 1 and recover
     *
     * @throws Exception if test fails
     */
    @Test
    void harvestFeastRestoresSP() throws Exception{
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        farmer.modifyStatistic(STAMINA, StatisticOperations.DECREASE, 10);
        map.addActor(farmer, map.at(1, 1));
        HarvestFeast harvestFeast = new HarvestFeast();
        harvestFeast.consume(farmer);
        assertEquals(21, farmer.getStatistic(STAMINA));
    }
    /**
     * Verifies that HarvestFeast increase Max HP by 1 and recover
     *
     * @throws Exception if test fails
     */
    @Test
    void harvestFeastRestoresHP() throws Exception{
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        farmer.modifyStatistic(HEALTH, StatisticOperations.DECREASE, 50);
        map.addActor(farmer, map.at(1, 1));
        HarvestFeast harvestFeast = new HarvestFeast();
        harvestFeast.consume(farmer);
        assertEquals(101, farmer.getStatistic(HEALTH));
    }

    /**
     * Verifies that HarvestFeast restores both hp and sp
     *
     * @throws Exception if test fails
     */
    @Test
    void harvestFeastRestoresHpAndSp() throws Exception{
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        farmer.modifyStatistic(HEALTH, StatisticOperations.DECREASE, 99);
        farmer.modifyStatistic(STAMINA, StatisticOperations.DECREASE, 19);
        map.addActor(farmer, map.at(1, 1));
        HarvestFeast harvestFeast = new HarvestFeast();
        harvestFeast.consume(farmer);
        assertEquals(101, farmer.getStatistic(HEALTH));
        assertEquals(21, farmer.getStatistic(STAMINA));
    }
}
