package game.coatings;

import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.positions.GameMap;
import game.support.TestFarmer;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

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
}