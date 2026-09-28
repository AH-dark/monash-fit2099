package game.capabilities;

/**
 * Tool-related capabilities used by items carried by the farmer.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by:
 */
public enum ToolAbility {
    /**
     * Indicates that the item can till dirt into soil.
     */
    CAN_TILL,

    /**
     * Indicates that the item can water soil into a puddle.
     */
    CAN_WATER,

    /**
     * Indicates that the item can break breakable grounds and items.
     */
    CAN_BREAK
}
