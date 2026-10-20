package game.events;

import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.grounds.wards.LightningRod;
import game.grounds.wards.Scarecrow;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link WardSurvey}: a tile is guarded only by a ward that both counters
 * the event and covers the tile.
 */
class WardSurveyTest {

    @Test
    void findsTheWardThatCountersTheEventAndCoversTheTile() throws Exception {
        GameMap map = TestMaps.dirtMap(7, 3);
        Scarecrow scarecrow = new Scarecrow();
        map.at(0, 1).setGround(scarecrow);

        Optional<GuardPost> guard = new WardSurvey().guardFor(EventKind.CROWS, map.at(2, 2));

        assertTrue(guard.isPresent(), "A tile two away from the scarecrow is covered");
        assertSame(scarecrow, guard.get().ward());
        assertSame(map.at(0, 1), guard.get().post());
    }

    @Test
    void tilesOutsideTheCoverageAreUnguarded() throws Exception {
        GameMap map = TestMaps.dirtMap(7, 3);
        map.at(0, 1).setGround(new Scarecrow());

        assertFalse(new WardSurvey().isGuarded(EventKind.CROWS, map.at(3, 1)),
                "Three tiles away is outside a scarecrow's reach");
    }

    @Test
    void wardsIgnoreEventsTheyDoNotCounter() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        map.at(1, 1).setGround(new LightningRod());
        Location next = map.at(1, 0);

        assertFalse(new WardSurvey().isGuarded(EventKind.CROWS, next), "A lightning rod does not scare crows");
        assertTrue(new WardSurvey().isGuarded(EventKind.LIGHTNING, next));
    }

    @Test
    void wardsOnAnotherMapDoNotProtect() throws Exception {
        var maps = TestMaps.linkedDirtMaps(3, 3);
        maps.get(0).at(1, 1).setGround(new Scarecrow());

        assertFalse(new WardSurvey().isGuarded(EventKind.CROWS, maps.get(1).at(1, 1)));
    }
}
