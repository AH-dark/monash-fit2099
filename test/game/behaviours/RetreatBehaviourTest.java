package game.behaviours;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.positions.GameMap;
import game.actors.animals.Cow;
import game.grounds.Rock;
import game.items.Fire;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RetreatBehaviourTest {
    private final RetreatBehaviour behaviour = new RetreatBehaviour();

    @Test
    void maximisesDistanceThenOpeningsAndResolvesTiesByCoordinates() throws Exception {
        GameMap map = TestMaps.dirtMap(7, 7);
        Cow creature = new Cow();
        map.addActor(creature, map.at(3, 3));
        map.addActor(new Cow(), map.at(4, 3));
        Action move = behaviour.operate(creature, map.at(3, 3));
        assertNotNull(move);
        String description = move.menuDescription(creature);
        assertEquals(description, behaviour.operate(creature, map.at(3, 3)).menuDescription(creature));
        move.execute(creature, map);
        assertSame(map.at(2, 2), map.locationOf(creature));
    }

    @Test
    void choosesAnOpenEscapeInsteadOfAnEquallyDistantDeadEnd() throws Exception {
        GameMap map = TestMaps.dirtMap(7, 7);
        Cow creature = new Cow();
        map.addActor(creature, map.at(3, 3));
        map.addActor(new Cow(), map.at(4, 3));
        map.at(1, 1).setGround(new Rock());
        map.at(2, 1).setGround(new Rock());
        map.at(3, 1).setGround(new Rock());
        behaviour.operate(creature, map.at(3, 3)).execute(creature, map);
        assertSame(map.at(2, 3), map.locationOf(creature));
    }

    @Test
    void refusesBurningDestinationsAndDoesNotMoveWithoutThreats() throws Exception {
        GameMap map = TestMaps.dirtMap(5, 5);
        Cow creature = new Cow();
        map.addActor(creature, map.at(2, 2));
        assertNull(behaviour.operate(creature, map.at(2, 2)));
        map.addActor(new Cow(), map.at(3, 2));
        for (var tile : map.at(2, 2).getNearbyLocations(1)) {
            tile.addItem(new Fire(2, 5, 3));
        }
        assertNull(behaviour.operate(creature, map.at(2, 2)));
        assertSame(map.at(2, 2), map.locationOf(creature));
    }

    @Test
    void waitsWhenEveryMoveWouldBringAThreatCloser() throws Exception {
        GameMap map = TestMaps.dirtMap(5, 1);
        Cow creature = new Cow();
        map.addActor(creature, map.at(2, 0));
        map.addActor(new Cow(), map.at(0, 0));
        map.addActor(new Cow(), map.at(4, 0));
        assertNull(behaviour.operate(creature, map.at(2, 0)));
    }
}
