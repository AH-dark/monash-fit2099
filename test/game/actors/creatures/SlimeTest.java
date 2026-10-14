package game.actors.creatures;

import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.positions.Exit;
import edu.monash.fit2099.engine.positions.GameMap;
import game.capabilities.ActorAbility;
import game.support.TestMaps;
import game.actors.Farmer;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link Slime}.
 */
class SlimeTest {

    @Test
    void slimeHasRequiredHealthAndHostileAbility() {
        Slime slime = new Slime();

        assertEquals(
                150,
                slime.getMaximumStatistic(ActorStatistics.HEALTH)
        );

        assertEquals(
                150,
                slime.getStatistic(ActorStatistics.HEALTH)
        );

        assertTrue(
                slime.hasAbility(ActorAbility.HOSTILE)
        );
    }

    @Test
    void slimeWeaponDealsRequiredDamage() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);

        Slime slime = new Slime(
                new FixedRandom(0),
                new FixedRandom(50)
        );

        Farmer farmer = new Farmer("Bob");

        int before =
                farmer.getStatistic(ActorStatistics.HEALTH);

        slime.getIntrinsicWeapon().attack(
                slime,
                farmer,
                map
        );

        assertEquals(
                before - 15,
                farmer.getStatistic(ActorStatistics.HEALTH)
        );
    }

    @Test
    void slimeSpawnsAnotherSlimeWhenReactionSucceeds() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);

        Slime slime = new Slime(
                new FixedRandom(0),
                new FixedRandom(0)
        );

        Farmer attacker = new Farmer("Bob");

        map.addActor(
                slime,
                map.at(1, 1)
        );

        slime.reactToAttack(
                attacker,
                map,
                map.locationOf(slime)
        );

        int adjacentSlimes = 0;

        for (Exit exit : map.locationOf(slime).getExits()) {
            if (exit.getDestination().getActor() instanceof Slime) {
                adjacentSlimes++;
            }
        }

        assertEquals(1, adjacentSlimes);
    }

    @Test
    void slimeDoesNotSpawnWhenReactionFails() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);

        Slime slime = new Slime(
                new FixedRandom(0),
                new FixedRandom(50)
        );

        Farmer attacker = new Farmer("Bob");

        map.addActor(
                slime,
                map.at(1, 1)
        );

        slime.reactToAttack(
                attacker,
                map,
                map.locationOf(slime)
        );

        int adjacentSlimes = 0;

        for (Exit exit : map.locationOf(slime).getExits()) {
            if (exit.getDestination().getActor() instanceof Slime) {
                adjacentSlimes++;
            }
        }

        assertEquals(0, adjacentSlimes);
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