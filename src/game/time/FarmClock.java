package game.time;

import java.util.Map;
import java.util.NavigableMap;
import java.util.Optional;
import java.util.TreeMap;

/**
 * Counts turns into days and works out which phase of the day each turn belongs to.
 *
 * <p>The clock only keeps time. It does not know what happens at each phase; that
 * is the job of the {@link DayNightCycle} that owns it.
 */
public class FarmClock implements TimeOfDay {
    /**
     * The number of turns in a standard farm day.
     */
    public static final int STANDARD_TURNS_PER_DAY = 20;
    /**
     * The zero-based turn on which dusk starts in a standard day.
     */
    public static final int STANDARD_DUSK_TURN = 14;
    /**
     * The zero-based turn on which night starts in a standard day.
     */
    public static final int STANDARD_NIGHT_TURN = 16;
    /**
     * The zero-based turn on which dawn starts in a standard day.
     */
    public static final int STANDARD_DAWN_TURN = 19;

    private final int turnsPerDay;
    private final NavigableMap<Integer, DayPhase> phaseStarts;
    private int day = 1;
    private int turnOfDay = 0;

    /**
     * Creates a clock with a custom day length and phase timetable.
     *
     * @param turnsPerDay the number of turns in one day
     * @param phaseStarts the zero-based turn on which each phase starts; turn 0 must
     *        be included, and every turn must fall inside the day
     * @throws IllegalArgumentException if the day length or timetable is invalid
     */
    public FarmClock(int turnsPerDay, Map<Integer, DayPhase> phaseStarts) {
        if (turnsPerDay <= 0) {
            throw new IllegalArgumentException("A day must last at least one turn.");
        }
        NavigableMap<Integer, DayPhase> timetable = new TreeMap<>(phaseStarts);
        if (!timetable.containsKey(0) || timetable.lastKey() >= turnsPerDay) {
            throw new IllegalArgumentException(
                    "The timetable must start a phase on turn 0 and stay within the day.");
        }
        this.turnsPerDay = turnsPerDay;
        this.phaseStarts = timetable;
    }

    /**
     * Creates the clock used by the game: a 20-turn day with dusk on turn 14,
     * night on turn 16 and dawn on turn 19.
     *
     * @return a clock with the standard timetable
     */
    public static FarmClock standard() {
        return new FarmClock(STANDARD_TURNS_PER_DAY, Map.of(
                0, DayPhase.DAY,
                STANDARD_DUSK_TURN, DayPhase.DUSK,
                STANDARD_NIGHT_TURN, DayPhase.NIGHT,
                STANDARD_DAWN_TURN, DayPhase.DAWN));
    }

    /**
     * Moves the clock forward by one turn, rolling over to the next day when the
     * current one ends.
     *
     * @return the phase that has just started, or empty if the phase is unchanged
     */
    public Optional<DayPhase> advance() {
        DayPhase before = phase();
        turnOfDay++;
        if (turnOfDay == turnsPerDay) {
            turnOfDay = 0;
            day++;
        }
        DayPhase after = phase();
        return before == after ? Optional.empty() : Optional.of(after);
    }

    @Override
    public int day() {
        return day;
    }

    @Override
    public int turnOfDay() {
        return turnOfDay;
    }

    @Override
    public DayPhase phase() {
        return phaseStarts.floorEntry(turnOfDay).getValue();
    }
}
