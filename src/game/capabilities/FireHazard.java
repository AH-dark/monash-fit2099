package game.capabilities;

/**
 * An item that exposes whether it currently presents a fire hazard.
 */
public interface FireHazard {
    /**
     * Checks whether the fire is still active.
     *
     * @return true while the item is dangerous to approach
     */
    boolean isActive();
}
