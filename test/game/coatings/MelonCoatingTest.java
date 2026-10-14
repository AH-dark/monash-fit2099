package game.coatings;

import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.positions.GameMap;
import game.support.TestFarmer;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link MelonCoating}.
 */
class MelonCoatingTest {

    @Test
    void melonCoatingDamagesAdjacentActorsButNotTarget() throws Exception {
        GameMap map = TestMaps.dirtMap(5, 5);

        TestFarmer target = new TestFarmer(20);
        TestFarmer attacker = new TestFarmer(20);
        TestFarmer bystander = new TestFarmer(20);
        TestFarmer distantActor = new TestFarmer(20);

        map.addActor(target, map.at(2, 2));
        map.addActor(attacker, map.at(2, 3));
        map.addActor(bystander, map.at(3, 2));
        map.addActor(distantActor, map.at(4, 4));

        new MelonCoating().applyOnAttack(
                attacker,
                target,
                map
        );

        assertEquals(
                100,
                target.getStatistic(ActorStatistics.HEALTH)
        );

        assertEquals(
                85,
                attacker.getStatistic(ActorStatistics.HEALTH)
        );

        assertEquals(
                85,
                bystander.getStatistic(ActorStatistics.HEALTH)
        );

        assertEquals(
                100,
                distantActor.getStatistic(ActorStatistics.HEALTH)
        );
    }

    @Test
    void explosionKnocksOutAndRemovesAnAdjacentActorAtFifteenHealth() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer attacker = new TestFarmer(20);
        TestFarmer target = new TestFarmer(20);
        TestFarmer weakBystander = new TestFarmer(20);
        TestFarmer sturdyBystander = new TestFarmer(20);
        map.addActor(attacker, map.at(0, 0));
        map.addActor(target, map.at(1, 1));
        map.addActor(weakBystander, map.at(2, 1));
        map.addActor(sturdyBystander, map.at(1, 2));
        weakBystander.hurt(85);
        sturdyBystander.hurt(84);

        new MelonCoating().applyOnAttack(attacker, target, map);

        assertFalse(map.contains(weakBystander), "An actor reduced to zero health is removed from the map");
        assertTrue(map.contains(sturdyBystander), "An actor left on one health stays on the map");
        assertEquals(1, sturdyBystander.getStatistic(ActorStatistics.HEALTH));
    }

    @Test
    void targetNotOnTheMapCausesNoExplosion() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer attacker = new TestFarmer(20);
        TestFarmer absentTarget = new TestFarmer(20);
        map.addActor(attacker, map.at(1, 1));

        String result = new MelonCoating().applyOnAttack(attacker, absentTarget, map);

        assertEquals("", result, "Nothing is reported when there is nowhere to explode");
        assertEquals(100, attacker.getStatistic(ActorStatistics.HEALTH));
    }
}