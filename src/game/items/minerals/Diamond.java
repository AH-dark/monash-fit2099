package game.items.minerals;

/**
 * A diamond, revealed when a geode splits open cleanly.
 * Created by:
 *
 * @author Haoran Qin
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
