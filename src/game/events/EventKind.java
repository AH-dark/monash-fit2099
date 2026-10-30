package game.events;

/**
 * Identifies the kind of a farm event, so a ward can say which events it counters
 * without depending on any event class.
 */
public enum EventKind {
    /**
     * Crows landing to eat crops.
     */
    CROWS,
    /**
     * A lightning bolt striking the farm.
     */
    LIGHTNING,
    /**
     * Weeds sprouting on bare ground.
     */
    WEEDS,
    /**
     * A meteorite crashing onto the farm.
     */
    METEORITE,
    /**
     * Fairies advancing nearby plants to their next growth stage.
     */
    FAIRY_BLESSING
}
