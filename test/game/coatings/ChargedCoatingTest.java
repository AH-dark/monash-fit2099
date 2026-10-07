package game.coatings;

import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.positions.GameMap;
import game.support.TestFarmer;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests for {@link ChargedCoating}.
 */
class ChargedCoatingTest {

    @Test
    void chargedCoatingDealsThirtyDamage() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);

        TestFarmer attacker = new TestFarmer(20);
        TestFarmer target = new TestFarmer(20);

        map.addActor(attacker, map.at(1, 2));
        map.addActor(target, map.at(1, 1));

        new ChargedCoating().applyOnAttack(
                attacker,
                target,
                map
        );

        assertEquals(
                70,
                target.getStatistic(ActorStatistics.HEALTH)
        );
    }
}