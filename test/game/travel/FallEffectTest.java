package game.travel;

import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.positions.GameMap;
import game.support.FixedRandom;
import game.support.TestFarmer;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link FallEffect}, covering the report of a fall and its consistency with the damage taken.
 */
class FallEffectTest {

    @Test
    void fallReportNamesTheVictimAndTheDamage() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(1, 1));

        String report = new FallEffect(7, new FixedRandom(0)).apply(farmer, map.at(0, 0), map.at(1, 1));

        assertEquals(93, farmer.getStatistic(ActorStatistics.HEALTH));
        assertTrue(report.contains(farmer.toString()) && report.contains("7"),
                "The report names who fell and how much it hurt, but was: " + report);
        assertTrue(report.startsWith(" "), "The report is appended after the journey sentence");
    }

    @Test
    void defaultRandomSourceEitherHurtsAndReportsOrDoesNeither() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(1, 1));

        String report = new FallEffect(10).apply(farmer, map.at(0, 0), map.at(1, 1));
        int health = farmer.getStatistic(ActorStatistics.HEALTH);

        if (report.isEmpty()) {
            assertEquals(100, health, "No report means no fall and no damage");
        } else {
            assertEquals(90, health, "A reported fall costs exactly the configured damage");
        }
    }
}
