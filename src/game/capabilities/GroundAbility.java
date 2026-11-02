package game.capabilities;

/**
 * Ability for grounds
 *
 * @author Teresa Hung
 * @version 1.0
 * @since 2026-10-29
 */
public enum GroundAbility {
    /** Can be enriched back into fertile {@link game.grounds.Soil}, e.g. plain Dirt. */
    ENRICHABLE,
    /** Dries up into Dirt in dry weather (REQ5), e.g. a Puddle. */
    EVAPORATES,
    /** Puts out any Burning status on whoever stands here, e.g. a Stone path. */
    EXTINGUISHING
}
