package game.actors.creatures;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.displays.Display;
import edu.monash.fit2099.engine.positions.GameMap;
import game.actions.AttackAction;
import game.capabilities.ActorAbility;
import game.support.TestMaps;
import game.actors.Farmer;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link Bat}.
 */
class BatTest {

    @Test
    void batHasRequiredHealthAndHostileAbility() {
        Bat bat = new Bat();

        assertEquals(
                50,
                bat.getMaximumStatistic(ActorStatistics.HEALTH)
        );

        assertEquals(
                50,
                bat.getStatistic(ActorStatistics.HEALTH)
        );

        assertTrue(
                bat.hasAbility(ActorAbility.HOSTILE)
        );
    }

    @Test
    void batWeaponDealsRequiredDamage() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);

        Bat bat = new Bat(new FixedRandom(0));
        Farmer farmer = new Farmer("Bob");

        int before =
                farmer.getStatistic(ActorStatistics.HEALTH);

        bat.getIntrinsicWeapon().attack(
                bat,
                farmer,
                map
        );

        assertEquals(
                before - 35,
                farmer.getStatistic(ActorStatistics.HEALTH)
        );
    }

    @Test
    void batAttacksAdjacentFarmerBeforeWandering() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);

        Bat bat = new Bat(new FixedRandom(0));
        Farmer farmer = new Farmer("Bob");

        map.addActor(
                bat,
                map.at(1, 1)
        );

        map.addActor(
                farmer,
                map.at(1, 2)
        );

        Action action = bat.playTurn(
                new ActionList(),
                null,
                map,
                new Display()
        );

        assertInstanceOf(
                AttackAction.class,
                action
        );
    }

    @Test
    void batWithNowhereToDropKeepsTheStrawberry() throws Exception {
        GameMap map = TestMaps.dirtMap(1, 1);
        Bat bat = new Bat(new FixedRandom(0));
        Farmer attacker = new Farmer("Bob");
        map.addActor(bat, map.at(0, 0));

        String reaction = bat.reactToAttack(attacker, map, map.at(0, 0));

        assertEquals("", reaction);
        assertTrue(map.at(0, 0).getItems().isEmpty());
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