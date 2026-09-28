package game.items.minerals;

/**
 * A stone, dropped when a rock is broken.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by:
 */
public class Stone extends Mineral {

    /**
     * Constructor.
     */
    public Stone() {
        super("Stone", 's');
        this.makePortable();
    }
}
