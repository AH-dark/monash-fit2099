package game.capabilities;

/**
 * Food-related abilities
 *
 * @author Teresa Hung
 * @version 1.1
 * @since 2026-10-03
 */
public enum FoodAbility {
    /** Produce that currently poisons rather than heals when consumed. */
    IS_ROTTEN,
    /** Produce that cannot be converted by a processing facility. */
    CANT_CONVERT,
    /** Crops whose produce can be rotten unless revival protects them. */
    CAN_ROT
}
