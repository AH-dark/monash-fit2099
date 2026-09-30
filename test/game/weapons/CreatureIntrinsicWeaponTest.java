package game.weapons;

import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.positions.GameMap;
import game.support.TestFarmer;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link CreatureIntrinsicWeapon}.
 */
class CreatureIntrinsicWeaponTest {

    @Test
    void ninetyPercentWeaponHitsAt89() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);

        TestFarmer attacker = new TestFarmer(20);
        TestFarmer target = new TestFarmer(20);

        CreatureIntrinsicWeapon weapon =
                new CreatureIntrinsicWeapon(
                        35,
                        "bites",
                        90,
                        "fangs",
                        new FixedRandom(89)
                );

        int before =
                target.getStatistic(ActorStatistics.HEALTH);

        String result =
                weapon.attack(attacker, target, map);

        assertEquals(
                before - 35,
                target.getStatistic(ActorStatistics.HEALTH)
        );

        assertTrue(result.contains("35 damage"));
    }

    @Test
    void ninetyPercentWeaponMissesAt90() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);

        TestFarmer attacker = new TestFarmer(20);
        TestFarmer target = new TestFarmer(20);

        CreatureIntrinsicWeapon weapon =
                new CreatureIntrinsicWeapon(
                        35,
                        "bites",
                        90,
                        "fangs",
                        new FixedRandom(90)
                );

        int before =
                target.getStatistic(ActorStatistics.HEALTH);

        String result =
                weapon.attack(attacker, target, map);

        assertEquals(
                before,
                target.getStatistic(ActorStatistics.HEALTH)
        );

        assertTrue(result.contains("misses"));
    }

    /**
     * Random generator that always returns a fixed value.
     */
    private static class FixedRandom extends Random {

        private final int value;

        FixedRandom(int value) {
            this.value = value;
        }

        @Override
        public int nextInt(int bound) {
            return this.value;
        }
    }
}