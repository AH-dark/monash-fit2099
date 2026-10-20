package game.areas;

import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the {@link AreaShape} family: which tiles each shape covers, and how
 * the shapes behave at the map edge and across maps.
 */
class AreaShapeTest {

    @Test
    void squareCoversDiagonalsUpToItsRadius() throws Exception {
        GameMap map = TestMaps.dirtMap(7, 7);
        Location centre = map.at(3, 3);
        AreaShape square = new SquareArea(2);

        assertTrue(square.covers(centre, map.at(5, 5)), "A corner two tiles away is inside");
        assertFalse(square.covers(centre, map.at(6, 3)), "Three tiles away is outside");
        assertEquals(25, square.cells(centre).size(), "A radius-2 square has 5x5 tiles");
    }

    @Test
    void diamondCountsOrthogonalSteps() throws Exception {
        GameMap map = TestMaps.dirtMap(7, 7);
        Location centre = map.at(3, 3);
        AreaShape diamond = new DiamondArea(2);

        assertTrue(diamond.covers(centre, map.at(4, 4)), "One step across and one down is two steps");
        assertFalse(diamond.covers(centre, map.at(5, 4)), "Two across and one down is three steps");
        assertEquals(13, diamond.cells(centre).size(), "A radius-2 diamond has 13 tiles");
    }

    @Test
    void crossOnlyCoversTheCentreRowAndColumn() throws Exception {
        GameMap map = TestMaps.dirtMap(7, 7);
        Location centre = map.at(3, 3);
        AreaShape cross = new CrossArea(2);

        assertTrue(cross.covers(centre, map.at(3, 1)), "Two tiles up the column is inside");
        assertFalse(cross.covers(centre, map.at(4, 4)), "A diagonal is never inside a cross");
        assertEquals(9, cross.cells(centre).size(), "A radius-2 cross has 9 tiles");
    }

    @Test
    void cellsStartWithTheCentreAndAreClippedAtTheMapEdge() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Location corner = map.at(0, 0);

        List<Location> cells = new SquareArea(1).cells(corner);

        assertSame(corner, cells.get(0), "The centre is listed first");
        assertEquals(4, cells.size(), "Only the 2x2 part of the square inside the map is listed");
    }

    @Test
    void shapesNeverCoverTilesOnAnotherMap() throws Exception {
        List<GameMap> maps = TestMaps.linkedDirtMaps(3, 3);

        assertFalse(new SquareArea(5).covers(maps.get(0).at(1, 1), maps.get(1).at(1, 1)),
                "Tiles at the same coordinates on another map are not covered");
    }

    @Test
    void radiusCannotBeNegative() {
        assertThrows(IllegalArgumentException.class, () -> new SquareArea(-1));
    }
}
