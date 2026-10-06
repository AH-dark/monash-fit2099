package game.statuses;

import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.support.ChargeableDirt;
import game.support.TestFarmer;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link Charged}, covering the shock it deals each turn and the fact that
 * it stays on the ground indefinitely.
 */
class ChargedTest {

    @Test
    void chargedGroundShocksItsOccupantEveryTurn() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        Location tile = map.at(1, 1);
        ChargeableDirt ground = new ChargeableDirt();
        tile.setGround(ground);
        ground.applyCharge();
        map.addActor(farmer, tile);
        int before = farmer.getStatistic(ActorStatistics.HEALTH);

        tile.tick();
        tile.tick();

        assertEquals(before - 2 * Charged.DEFAULT_SHOCK_DAMAGE,
                farmer.getStatistic(ActorStatistics.HEALTH),
                "Standing on charged ground costs the shock damage every turn");
    }

    @Test
    void chargedGroundWithNoOccupantHurtsNobody() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Location tile = map.at(1, 1);
        ChargeableDirt ground = new ChargeableDirt();
        tile.setGround(ground);
        ground.applyCharge();

        tile.tick();

        assertTrue(ground.hasStatus(Charged.class),
                "An empty charged tile keeps its charge and harms nobody");
    }

    @Test
    void chargeNeverWearsOff() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Location tile = map.at(1, 1);
        ChargeableDirt ground = new ChargeableDirt();
        tile.setGround(ground);
        ground.applyCharge();

        for (int turn = 0; turn < 5; turn++) {
            tile.tick();
        }

        assertTrue(ground.hasStatus(Charged.class),
                "The charge remains after repeated turns, unlike a timed status");
    }

    @Test
    void chargingAnAlreadyChargedGroundDoesNotStackTheShock() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        Location tile = map.at(1, 1);
        ChargeableDirt ground = new ChargeableDirt();
        tile.setGround(ground);
        ground.applyCharge();
        ground.applyCharge();
        map.addActor(farmer, tile);
        int before = farmer.getStatistic(ActorStatistics.HEALTH);

        tile.tick();

        assertEquals(before - Charged.DEFAULT_SHOCK_DAMAGE,
                farmer.getStatistic(ActorStatistics.HEALTH),
                "Charging twice still shocks only once per turn");
    }
}
