package game.areas;

/**
 * A plus sign: the tiles in the centre's row and column, up to the radius away.
 */
public class CrossArea extends AreaShape {

    /**
     * Creates a cross whose arms reach the given number of tiles from its centre.
     *
     * @param radius the length of each arm
     */
    public CrossArea(int radius) {
        super(radius);
    }

    @Override
    protected boolean within(int dx, int dy) {
        return dx == 0 || dy == 0;
    }
}
