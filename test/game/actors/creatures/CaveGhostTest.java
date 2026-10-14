package game.actors.creatures;

import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.positions.GameMap;
import game.actions.AttackAction;
import game.capabilities.ActorAbility;
import game.support.TestFarmer;
import game.support.TestMaps;
import game.weapons.CreatureIntrinsicWeapon;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link CaveGhost}.
 */
class CaveGhostTest {

    @Test
    void caveGhostHasRequiredHealthAndHostileAbility() {
        CaveGhost ghost = new CaveGhost();

        assertEquals(
                250,
                ghost.getMaximumStatistic(ActorStatistics.HEALTH)
        );

        assertEquals(
                250,
                ghost.getStatistic(ActorStatistics.HEALTH)
        );

        assertTrue(
                ghost.hasAbility(ActorAbility.HOSTILE)
        );
    }

    @Test
    void caveGhostWeaponDealsRequiredDamage() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);

        CaveGhost ghost =
                new CaveGhost(new FixedRandom(0));

        TestFarmer target =
                new TestFarmer(20);

        int before =
                target.getStatistic(ActorStatistics.HEALTH);

        ghost.getIntrinsicWeapon().attack(
                ghost,
                target,
                map
        );

        assertEquals(
                before - 25,
                target.getStatistic(ActorStatistics.HEALTH)
        );
    }

    @Test
    void nonLethalAttackDoesNotTriggerExplosion() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);

        CaveGhost ghost =
                new CaveGhost(new FixedRandom(0));

        TestFarmer attacker =
                new TestFarmer(20);

        TestFarmer bystander =
                new TestFarmer(20);

        map.addActor(ghost, map.at(1, 1));
        map.addActor(attacker, map.at(1, 2));
        map.addActor(bystander, map.at(2, 1));

        CreatureIntrinsicWeapon weakWeapon =
                new CreatureIntrinsicWeapon(
                        1,
                        "hits",
                        100,
                        "test weapon",
                        new FixedRandom(0)
                );

        new AttackAction(
                ghost,
                weakWeapon,
                "North"
        ).execute(attacker, map);

        assertEquals(
                249,
                ghost.getStatistic(ActorStatistics.HEALTH)
        );

        assertEquals(
                100,
                attacker.getStatistic(ActorStatistics.HEALTH)
        );

        assertEquals(
                100,
                bystander.getStatistic(ActorStatistics.HEALTH)
        );
    }

    @Test
    void lethalAttackExplodesAndDamagesEveryAdjacentActor() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);

        CaveGhost ghost =
                new CaveGhost(new FixedRandom(0));

        TestFarmer attacker =
                new TestFarmer(20);

        TestFarmer bystander =
                new TestFarmer(20);

        map.addActor(ghost, map.at(1, 1));
        map.addActor(attacker, map.at(1, 2));
        map.addActor(bystander, map.at(2, 1));

        CreatureIntrinsicWeapon lethalWeapon =
                new CreatureIntrinsicWeapon(
                        250,
                        "hits",
                        100,
                        "test weapon",
                        new FixedRandom(0)
                );

        new AttackAction(
                ghost,
                lethalWeapon,
                "North"
        ).execute(attacker, map);

        assertEquals(
                50,
                attacker.getStatistic(ActorStatistics.HEALTH)
        );

        assertEquals(
                50,
                bystander.getStatistic(ActorStatistics.HEALTH)
        );

        assertFalse(
                map.contains(ghost)
        );
    }

    @Test
    void explosionRemovesAnAdjacentActorItKillsAndReportsIt() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);

        CaveGhost ghost = new CaveGhost(new FixedRandom(0));
        TestFarmer attacker = new TestFarmer(20);
        TestFarmer weakBystander = new TestFarmer(20);

        map.addActor(ghost, map.at(1, 1));
        map.addActor(attacker, map.at(1, 2));
        map.addActor(weakBystander, map.at(0, 0));
        weakBystander.hurt(50);

        CreatureIntrinsicWeapon lethalWeapon =
                new CreatureIntrinsicWeapon(250, "hits", 100, "test weapon", new FixedRandom(0));

        String result = new AttackAction(ghost, lethalWeapon, "North").execute(attacker, map);

        assertFalse(map.contains(weakBystander));
        assertTrue(map.contains(attacker));
        assertEquals(50, attacker.getStatistic(ActorStatistics.HEALTH));
        assertTrue(result.contains("explodes"));
        assertTrue(result.contains(weakBystander.toString()));
    }

    /**
     * Random generator that always returns a predictable value.
     */
    private static class FixedRandom extends Random {

        private final int value;

        FixedRandom(int value) {
            this.value = value;
        }

        @Override
        public int nextInt(int bound) {
            return this.value % bound;
        }
    }
}