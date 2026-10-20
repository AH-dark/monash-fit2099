package game.time;

import java.util.List;

/**
 * Something that reacts when a new phase of the day begins.
 *
 * <p>New time-driven features subscribe to a {@link DayNightCycle} through this
 * interface, so the clock never has to change to support them.
 */
public interface DayPhaseListener {

    /**
     * Reacts to the start of a phase.
     *
     * @param phase the phase that has just begun
     * @param time a read-only view of the clock
     * @return messages describing what happened, in order; empty if nothing happened
     */
    List<String> onPhaseStart(DayPhase phase, TimeOfDay time);
}
