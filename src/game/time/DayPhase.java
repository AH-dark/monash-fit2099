package game.time;

/**
 * The phases a farm day passes through, in the order they occur.
 */
public enum DayPhase {
    /**
     * Daylight, when the farm is safe.
     */
    DAY("The sun climbs over the farm."),
    /**
     * Evening, when tonight's event is forecast.
     */
    DUSK("Dusk settles over the farm."),
    /**
     * Night, when the forecast event strikes.
     */
    NIGHT("Night falls over the farm."),
    /**
     * The last stretch of the night before a new day begins.
     */
    DAWN("The sky pales towards dawn.");

    private final String announcement;

    DayPhase(String announcement) {
        this.announcement = announcement;
    }

    /**
     * Returns the line printed when this phase begins.
     *
     * @return the announcement for the start of this phase
     */
    public String announcement() {
        return announcement;
    }

    /**
     * Returns the phase name in title case, such as "Dusk".
     *
     * @return the readable phase name
     */
    @Override
    public String toString() {
        return name().charAt(0) + name().substring(1).toLowerCase();
    }
}
