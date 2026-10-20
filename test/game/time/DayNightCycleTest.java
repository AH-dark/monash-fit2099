package game.time;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link DayNightCycle}, covering when listeners are notified and the
 * order of the messages it returns.
 */
class DayNightCycleTest {

    /**
     * A two-turn day: day on turn 0, night on turn 1.
     */
    private FarmClock shortClock() {
        return new FarmClock(2, Map.of(0, DayPhase.DAY, 1, DayPhase.NIGHT));
    }

    @Test
    void turnsWithoutAPhaseChangeProduceNoMessagesAndNotifyNobody() {
        FarmClock clock = new FarmClock(3, Map.of(0, DayPhase.DAY, 2, DayPhase.NIGHT));
        DayNightCycle cycle = new DayNightCycle(clock);
        List<DayPhase> heard = new ArrayList<>();
        cycle.subscribe((phase, time) -> {
            heard.add(phase);
            return List.of();
        });

        assertEquals(List.of(), cycle.advance(), "Turn 1 is still day, so nothing is printed");
        assertEquals(List.of(), heard, "Listeners only hear about phase changes");
    }

    @Test
    void phaseChangeAnnouncesThePhaseThenEveryListenerInSubscriptionOrder() {
        DayNightCycle cycle = new DayNightCycle(shortClock());
        cycle.subscribe((phase, time) -> List.of("first saw " + phase));
        cycle.subscribe((phase, time) -> List.of("second saw " + phase + " on day " + time.day()));

        List<String> messages = cycle.advance();

        assertEquals(List.of(DayPhase.NIGHT.announcement(), "first saw Night", "second saw Night on day 1"),
                messages);
    }

    @Test
    void newDayIsReportedToListenersWithTheNewDayNumber() {
        DayNightCycle cycle = new DayNightCycle(shortClock());
        List<String> seen = new ArrayList<>();
        cycle.subscribe((phase, time) -> {
            seen.add(phase + " " + time.day());
            return List.of();
        });

        cycle.advance();
        cycle.advance();

        assertEquals(List.of("Night 1", "Day 2"), seen);
    }
}
