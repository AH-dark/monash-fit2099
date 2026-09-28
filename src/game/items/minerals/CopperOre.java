package game.items.minerals;

/**
 * A lump of copper ore, dropped when a copper node is broken.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by:
 */
public class CopperOre extends Mineral {

    /**
     * Constructor.
     */
    public CopperOre() {
        super("Copper ore", 'u');
        this.makePortable();
    }
}
