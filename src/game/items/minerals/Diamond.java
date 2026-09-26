package game.items.minerals;

/**
 * A diamond, revealed when a geode splits open cleanly.
 * Created by:
 *
 * @author AH-dark
 * Modified by:
 */
public class Diamond extends Mineral {

    /**
     * Constructor.
     */
    public Diamond() {
        super("Diamond", 'd');
        this.makePortable();
    }
}
