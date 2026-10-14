package game.actions;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.capabilities.AttackReactive;
import game.support.FixedRandom;
import game.support.TestFarmer;
import game.support.TestMaps;
import game.weapons.CreatureIntrinsicWeapon;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link AttackAction}: reactions, removal of the fallen, and the menu text.
 */
class AttackActionTest {

    /** A target that records its reaction and reports it, even when it falls. */
    private static final class Thornbush extends TestFarmer implements AttackReactive {
        private Location reactedAt;
        private boolean consciousWhenReacting;

        Thornbush() {
            super(10);
        }

        @Override
        public String reactToAttack(Actor attacker, GameMap map, Location targetLocation) {
            reactedAt = targetLocation;
            consciousWhenReacting = isConscious();
            return "Thorns prick " + attacker;
        }

        @Override
        public String toString() {
            return "Thornbush";
        }
    }

    private static CreatureIntrinsicWeapon sureHit(int damage) {
        return new CreatureIntrinsicWeapon(damage, "hits", 100, "club", new FixedRandom(0));
    }

    @Test
    void reactiveTargetReactsAtItsOwnTileAfterTheBlowLands() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer attacker = new TestFarmer(10);
        Thornbush target = new Thornbush();
        map.addActor(attacker, map.at(0, 1));
        map.addActor(target, map.at(1, 1));

        String result = new AttackAction(target, sureHit(10), "East").execute(attacker, map);

        assertEquals(90, target.getStatistic(ActorStatistics.HEALTH));
        assertSame(map.at(1, 1), target.reactedAt);
        assertTrue(result.contains("Thorns prick " + attacker));
        assertTrue(map.contains(target));
    }

    @Test
    void killedTargetStillReactsFromWhereItStoodAndIsThenRemoved() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer attacker = new TestFarmer(10);
        Thornbush target = new Thornbush();
        map.addActor(attacker, map.at(0, 1));
        map.addActor(target, map.at(1, 1));

        String result = new AttackAction(target, sureHit(100), "East").execute(attacker, map);

        assertSame(map.at(1, 1), target.reactedAt);
        assertFalse(target.consciousWhenReacting);
        assertFalse(map.contains(target));
        assertTrue(result.contains("Thorns prick"));
        assertTrue(result.indexOf("Thorns prick") < result.lastIndexOf("Thornbush"),
                "The reaction is reported before the target's demise");
    }

    @Test
    void missedAttackLeavesANonReactiveTargetUntouched() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer attacker = new TestFarmer(10);
        TestFarmer target = new TestFarmer(10);
        map.addActor(attacker, map.at(0, 1));
        map.addActor(target, map.at(1, 1));
        CreatureIntrinsicWeapon neverHits = new CreatureIntrinsicWeapon(50, "hits", 0, "club", new FixedRandom(0));

        String result = new AttackAction(target, neverHits, "East").execute(attacker, map);

        assertEquals(100, target.getStatistic(ActorStatistics.HEALTH));
        assertTrue(result.contains("misses"));
        assertFalse(result.contains(System.lineSeparator()));
        assertTrue(map.contains(target));
    }

    @Test
    void menuDescriptionNamesAttackerTargetDirectionAndWeapon() {
        TestFarmer attacker = new TestFarmer(10);
        Thornbush target = new Thornbush();
        CreatureIntrinsicWeapon club = sureHit(5);

        String description = new AttackAction(target, club, "North-East").menuDescription(attacker);

        assertTrue(description.contains(attacker.toString()));
        assertTrue(description.contains(target.toString()));
        assertTrue(description.contains("North-East"));
        assertTrue(description.contains(club.toString()));
    }
}
