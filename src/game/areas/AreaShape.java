package game.areas;

import edu.monash.fit2099.engine.positions.Location;

import java.util.ArrayList;
import java.util.List;

/**
 * A shape of tiles around a centre tile, used for areas of effect and coverage.
 *
 * <p>Every shape fits inside a square of the given radius around its centre.
 * Subclasses only decide which offsets inside that square belong to the shape,
 * so the bounds checks and map traversal live here once.
 */
public abstract class AreaShape {
    private final int radius;

    /**
     * Creates a shape reaching the given number of tiles from its centre.
     *
     * @param radius how far the shape reaches; zero covers only the centre
     * @throws IllegalArgumentException if the radius is negative
     */
    protected AreaShape(int radius) {
        if (radius < 0) {
            throw new IllegalArgumentException("A radius cannot be negative.");
        }
        this.radius = radius;
    }

    /**
     * Returns how far this shape reaches from its centre.
     *
     * @return the radius of the shape
     */
    public final int radius() {
        return radius;
    }

    /**
     * Checks whether a tile lies inside this shape when the shape is centred on another tile.
     *
     * @param centre the tile the shape is centred on
     * @param target the tile to check
     * @return true if both tiles are on the same map and the target is inside the shape
     */
    public final boolean covers(Location centre, Location target) {
        if (centre.map() != target.map()) {
            return false;
        }
        int dx = Math.abs(target.x() - centre.x());
        int dy = Math.abs(target.y() - centre.y());
        return dx <= radius && dy <= radius && within(dx, dy);
    }

    /**
     * Lists every tile of this shape around a centre, clipped to the edges of the map.
     *
     * @param centre the tile the shape is centred on
     * @return the centre first, followed by the other covered tiles
     */
    public final List<Location> cells(Location centre) {
        List<Location> cells = new ArrayList<>();
        cells.add(centre);
        for (Location nearby : centre.getNearbyLocations(radius)) {
            if (covers(centre, nearby)) {
                cells.add(nearby);
            }
        }
        return cells;
    }

    /**
     * Decides whether an offset inside the bounding square belongs to this shape.
     *
     * @param dx the absolute horizontal distance from the centre, at most the radius
     * @param dy the absolute vertical distance from the centre, at most the radius
     * @return true if the offset is part of the shape
     */
    protected abstract boolean within(int dx, int dy);
}
