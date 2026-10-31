package game.items.produce;

import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.statistics.StatisticOperations;
import game.statuses.Burning;
import game.statuses.Healing;
import game.statuses.Rotting;
import game.support.TestFarmer;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import static edu.monash.fit2099.engine.actors.ActorStatistics.STAMINA;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Omelette
 * Verifies Omelette removes all status effects
 *
 * @author Teresa Hung
 * @version 1.0
 * @since 2026-10-31
 */
class OmeletteTest {
    /**
     * Verifies that Omelette removes one single status effect from the actor
     *
     * @throws Exception if test fails
     */
    @Test
    void omeletteRemovesOneStatus() throws Exception{
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(1, 1));
        farmer.addStatus(new Burning(3, 2));
        Omelette omelette = new Omelette();
        omelette.consume(farmer);
        assertTrue(farmer.statuses().isEmpty());
    }

    /**
     * Verifies that Omelette removes all status effect from the actor
     *
     * @throws Exception if test fails
     */
    @Test
    void omeletteRemovesAllStatus() throws Exception{
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(1, 1));
        farmer.addStatus(new Burning(3, 2));
        farmer.addStatus(new Healing(2));
        farmer.addStatus(new Rotting(4));
        Omelette omelette = new Omelette();
        omelette.consume(farmer);
        assertTrue(farmer.statuses().isEmpty());
    }
    /**
     * Verifies that Omelette can be consumed when actor have no statuses
     *
     * @throws Exception if test fails
     */
    @Test
    void omeletteWithNoStatusEffects() throws Exception{
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(1, 1));
        Omelette omelette = new Omelette();
        omelette.consume(farmer);
        assertTrue(farmer.statuses().isEmpty());
    }

}
