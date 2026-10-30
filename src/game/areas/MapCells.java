package game.areas;

import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.capabilities.Tillable;

import java.util.ArrayList;
import java.util.List;

/**
 * Map-wide searches for features that are not limited to one area.
 */
public final class MapCells {
    private MapCells() {
    }

    /**
     * Returns every tile of a map, row by row from the top-left corner.
     *
     * @param map the map to list
     * @return all tiles of the map
     */
    public static List<Location> of(GameMap map) {
        List<Location> cells = new ArrayList<>();
        for (int y : map.getYRange()) {
            for (int x : map.getXRange()) {
                cells.add(map.at(x, y));
            }
        }
        return cells;
    }

    /**
     * Checks whether a tile is bare ground: ground that could be tilled, with nobody
     * standing on it. Bare ground is where weeds sprout, meteorites land and
     * structures are built.
     *
     * @param location the tile to check
     * @return true if the tile is bare ground
     */
    public static boolean isBare(Location location) {
        return location.getGroundAs(Tillable.class) != null && !location.containsAnActor();
    }

    /**
     * Returns every bare tile of a map, row by row from the top-left corner.
     *
     * @param map the map to search
     * @return the bare tiles
     * @see #isBare(Location)
     */
    public static List<Location> bareGround(GameMap map) {
        List<Location> bare = new ArrayList<>();
        for (Location cell : of(map)) {
            if (isBare(cell)) {
                bare.add(cell);
            }
        }
        return bare;
    }
}
