package game.behaviours;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.grounds.Rock;
import game.support.FixedRandom;
import game.support.TestFarmer;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * Tests for {@link WanderBehaviour}.
 */
class WanderBehaviourTest {

    @Test
    void randomRollChoosesAmongOnlyTheEnterableNeighbours() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 1);
        TestFarmer walker = new TestFarmer(20);
        map.addActor(walker, map.at(1, 0));

        Action first = new WanderBehaviour(new FixedRandom(0)).operate(walker, map.at(1, 0));
        Action second = new WanderBehaviour(new FixedRandom(1)).operate(walker, map.at(1, 0));
        first.execute(walker, map);
        Location afterFirst = map.locationOf(walker);
        map.moveActor(walker, map.at(1, 0));
        second.execute(walker, map);
        Location afterSecond = map.locationOf(walker);

        assertEquals(Set.of(map.at(0, 0), map.at(2, 0)), Set.of(afterFirst, afterSecond),
                "The two rolls reach the two different neighbours");
    }

    @Test
    void blockedAndOccupiedNeighboursAreNeverChosen() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer walker = new TestFarmer(20);
        Location here = map.at(1, 1);
        map.addActor(walker, here);
        Location occupied = map.at(0, 0);
        map.addActor(new TestFarmer(20), occupied);
        Location open = map.at(2, 1);
        for (Location tile : here.getNearbyLocations(1)) {
            if (tile != occupied && tile != open) {
                tile.setGround(new Rock());
            }
        }

        // Only one move exists, so the behaviour may only ask for an index below one.
        new WanderBehaviour(new FixedRandom(0)).operate(walker, here).execute(walker, map);

        assertSame(open, map.locationOf(walker));
    }

    @Test
    void noActionWhenEveryNeighbourIsBlocked() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer walker = new TestFarmer(20);
        Location here = map.at(1, 1);
        map.addActor(walker, here);
        for (Location tile : here.getNearbyLocations(1)) {
            tile.setGround(new Rock());
        }

        assertNull(new WanderBehaviour(new FixedRandom()).operate(walker, here));
    }

    @Test
    void noActionOnATileWithoutExits() throws Exception {
        GameMap map = TestMaps.dirtMap(1, 1);
        TestFarmer walker = new TestFarmer(20);
        map.addActor(walker, map.at(0, 0));

        assertNull(new WanderBehaviour(new FixedRandom()).operate(walker, map.at(0, 0)));
    }
}
