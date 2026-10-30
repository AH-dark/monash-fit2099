package game.time;

/**
 * A read-only view of the farm's clock.
 *
 * <p>Classes that react to time depend on this view, so they can read the time
 * but cannot move the clock themselves.
 */
public interface TimeOfDay {

    /**
     * Returns the current day, starting from 1.
     *
     * @return the current day
     */
    int day();

    /**
     * Returns how many turns have passed since the current day began, starting from 0.
     *
     * @return the zero-based turn within the current day
     */
    int turnOfDay();

    /**
     * Returns the phase the current turn belongs to.
     *
     * @return the current phase of the day
     */
    DayPhase phase();

    /**
     * Describes the current time for the player, such as "Day 2, Dusk (turn 15)".
     *
     * @return a one-line description of the current time
     */
    default String describe() {
        return "Day " + day() + ", " + phase() + " (turn " + (turnOfDay() + 1) + ")";
    }
}
