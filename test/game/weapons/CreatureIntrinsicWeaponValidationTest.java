package game.weapons;

import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.positions.GameMap;
import game.support.FixedRandom;
import game.support.TestFarmer;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests the hit-rate bounds accepted by {@link CreatureIntrinsicWeapon}.
 */
class CreatureIntrinsicWeaponValidationTest {

    @Test
    void hitRatesOutsideZeroToOneHundredAreRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new CreatureIntrinsicWeapon(1, "hits", -1, "club", new FixedRandom()));
        assertThrows(IllegalArgumentException.class,
                () -> new CreatureIntrinsicWeapon(1, "hits", 101, "club", new FixedRandom()));
    }

    @Test
    void boundaryHitRatesAlwaysMissOrAlwaysHit() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer attacker = new TestFarmer(10);
        TestFarmer target = new TestFarmer(10);

        new CreatureIntrinsicWeapon(10, "hits", 0, "club", new FixedRandom(0)).attack(attacker, target, map);
        assertEquals(100, target.getStatistic(ActorStatistics.HEALTH), "A 0% weapon misses even on the lowest roll");

        new CreatureIntrinsicWeapon(10, "hits", 100, "club", new FixedRandom(99)).attack(attacker, target, map);
        assertEquals(90, target.getStatistic(ActorStatistics.HEALTH), "A 100% weapon hits even on the highest roll");
    }
}
