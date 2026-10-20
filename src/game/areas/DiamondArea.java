package game.areas;

/**
 * A diamond: every tile that can be reached from the centre in at most the
 * radius number of orthogonal steps.
 */
public class DiamondArea extends AreaShape {

    /**
     * Creates a diamond reaching the given number of steps from its centre.
     *
     * @param radius the maximum number of orthogonal steps
     */
    public DiamondArea(int radius) {
        super(radius);
    }

    @Override
    protected boolean within(int dx, int dy) {
        return dx + dy <= radius();
    }
}
