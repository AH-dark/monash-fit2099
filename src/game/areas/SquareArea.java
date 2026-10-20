package game.areas;

/**
 * A filled square: every tile within the radius horizontally and vertically,
 * diagonals included.
 */
public class SquareArea extends AreaShape {

    /**
     * Creates a square reaching the given number of tiles from its centre.
     *
     * @param radius how far the square reaches
     */
    public SquareArea(int radius) {
        super(radius);
    }

    @Override
    protected boolean within(int dx, int dy) {
        return true;
    }
}
