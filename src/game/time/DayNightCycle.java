package game.time;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Drives the farm's clock once per game turn and tells subscribers when a new
 * phase of the day begins.
 */
public class DayNightCycle {
    private final FarmClock clock;
    private final List<DayPhaseListener> listeners = new ArrayList<>();

    /**
     * Creates a cycle that advances the given clock.
     *
     * @param clock the clock this cycle owns and advances
     */
    public DayNightCycle(FarmClock clock) {
        this.clock = Objects.requireNonNull(clock);
    }

    /**
     * Registers a listener to be told about every phase change.
     *
     * @param listener the listener to notify, in subscription order
     */
    public void subscribe(DayPhaseListener listener) {
        listeners.add(Objects.requireNonNull(listener));
    }

    /**
     * Returns a read-only view of the current time.
     *
     * @return the current time of day
     */
    public TimeOfDay time() {
        return clock;
    }

    /**
     * Advances the clock by one turn. When a new phase begins, announces it and
     * collects the messages of every listener.
     *
     * @return the announcement followed by the listeners' messages, or an empty
     *         list if the phase did not change
     */
    public List<String> advance() {
        Optional<DayPhase> started = clock.advance();
        if (started.isEmpty()) {
            return List.of();
        }
        DayPhase phase = started.get();
        List<String> messages = new ArrayList<>();
        messages.add(phase.announcement());
        for (DayPhaseListener listener : listeners) {
            messages.addAll(listener.onPhaseStart(phase, clock));
        }
        return messages;
    }
}
