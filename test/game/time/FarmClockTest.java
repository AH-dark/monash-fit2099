package game.time;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link FarmClock}, covering the standard timetable, day rollover and
 * timetable validation.
 */
class FarmClockTest {

    /**
     * Advances a clock the given number of turns, recording every phase that starts.
     */
    private List<DayPhase> advance(FarmClock clock, int turns) {
        List<DayPhase> started = new ArrayList<>();
        for (int i = 0; i < turns; i++) {
            clock.advance().ifPresent(started::add);
        }
        return started;
    }

    @Test
    void standardDayPassesThroughEveryPhaseInOrder() {
        FarmClock clock = FarmClock.standard();

        List<DayPhase> started = advance(clock, FarmClock.STANDARD_TURNS_PER_DAY);

        assertEquals(List.of(DayPhase.DUSK, DayPhase.NIGHT, DayPhase.DAWN, DayPhase.DAY), started,
                "A full day starts dusk, night, dawn and then the next morning");
        assertEquals(2, clock.day(), "Completing a day moves the clock to day 2");
        assertEquals(0, clock.turnOfDay(), "A new day starts on turn 0");
    }

    @Test
    void phaseChangesExactlyOnTheTimetabledTurns() {
        FarmClock clock = FarmClock.standard();

        advance(clock, FarmClock.STANDARD_DUSK_TURN - 1);
        assertEquals(DayPhase.DAY, clock.phase(), "The turn before dusk is still day");
        assertEquals(Optional.of(DayPhase.DUSK), clock.advance(), "Dusk starts on its timetabled turn");
        assertEquals(Optional.empty(), clock.advance(), "The second dusk turn is not a new phase");
        assertEquals(Optional.of(DayPhase.NIGHT), clock.advance(), "Night starts on its timetabled turn");
    }

    @Test
    void describeShowsDayPhaseAndOneBasedTurn() {
        FarmClock clock = FarmClock.standard();

        advance(clock, FarmClock.STANDARD_DUSK_TURN);

        assertEquals("Day 1, Dusk (turn 15)", clock.describe());
    }

    @Test
    void timetableMustStartOnTurnZero() {
        assertThrows(IllegalArgumentException.class,
                () -> new FarmClock(10, Map.of(2, DayPhase.DAY)));
    }

    @Test
    void timetableMustFitInsideTheDay() {
        assertThrows(IllegalArgumentException.class,
                () -> new FarmClock(10, Map.of(0, DayPhase.DAY, 10, DayPhase.NIGHT)));
    }

    @Test
    void dayMustLastAtLeastOneTurn() {
        assertThrows(IllegalArgumentException.class,
                () -> new FarmClock(0, Map.of(0, DayPhase.DAY)));
    }
}
