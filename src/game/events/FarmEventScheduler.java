package game.events;

import edu.monash.fit2099.engine.positions.GameMap;
import game.time.DayPhase;
import game.time.DayPhaseListener;
import game.time.TimeOfDay;

import java.util.List;
import java.util.Objects;
import java.util.Random;

/**
 * Decides at dusk whether an event will strike the farm tonight, forecasts it,
 * and lets it unfold when night falls.
 *
 * <p>The scheduler only knows the {@link FarmEvent} abstraction, so new events are
 * added by passing them in, not by changing this class.
 */
public class FarmEventScheduler implements DayPhaseListener {
    /**
     * The default percentage chance that a night brings an event.
     */
    public static final int DEFAULT_EVENT_CHANCE = 70;

    private final GameMap farm;
    private final List<FarmEvent> events;
    private final Random random;
    private final int eventChance;
    private FarmEvent tonight;

    /**
     * Creates a scheduler using the default event chance.
     *
     * @param farm the map the events happen on
     * @param events the events to choose from
     * @param random the source of randomness
     */
    public FarmEventScheduler(GameMap farm, List<FarmEvent> events, Random random) {
        this(farm, events, random, DEFAULT_EVENT_CHANCE);
    }

    /**
     * Creates a scheduler.
     *
     * @param farm the map the events happen on
     * @param events the events to choose from; must not be empty
     * @param random the source of randomness
     * @param eventChance the percentage chance, from 0 to 100, that a night brings an event
     * @throws IllegalArgumentException if there are no events or the chance is out of range
     */
    public FarmEventScheduler(GameMap farm, List<FarmEvent> events, Random random, int eventChance) {
        if (events.isEmpty()) {
            throw new IllegalArgumentException("A scheduler needs at least one event.");
        }
        if (eventChance < 0 || eventChance > 100) {
            throw new IllegalArgumentException("The event chance must be between 0 and 100.");
        }
        this.farm = Objects.requireNonNull(farm);
        this.events = List.copyOf(events);
        this.random = Objects.requireNonNull(random);
        this.eventChance = eventChance;
    }

    /**
     * Forecasts tonight's event at dusk and lets it unfold when night falls.
     *
     * @param phase the phase that has just begun
     * @param time a read-only view of the clock
     * @return the forecast, the event's report, or nothing
     */
    @Override
    public List<String> onPhaseStart(DayPhase phase, TimeOfDay time) {
        return switch (phase) {
            case DUSK -> forecastTonight(time);
            case NIGHT -> unleashTonight();
            default -> List.of();
        };
    }

    private List<String> forecastTonight(TimeOfDay time) {
        tonight = null;
        if (random.nextInt(100) >= eventChance) {
            return List.of();
        }
        tonight = events.get(random.nextInt(events.size()));
        return List.of("Forecast for night " + time.day() + ": " + tonight.forecast());
    }

    private List<String> unleashTonight() {
        if (tonight == null) {
            return List.of();
        }
        FarmEvent event = tonight;
        tonight = null;
        return event.unfold(farm);
    }
}
