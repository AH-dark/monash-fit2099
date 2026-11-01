package game.events;

import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.support.FixedRandom;
import game.support.TestMaps;
import game.time.DayPhase;
import game.time.FarmClock;
import game.time.TimeOfDay;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link FarmEventScheduler}: when an event is chosen, forecast and
 * unfolded.
 */
class FarmEventSchedulerTest {

    private final TimeOfDay time = FarmClock.standard();

    /**
     * An event that records the maps it unfolds on and strikes nothing.
     */
    private static class RecordingEvent extends FarmEvent {
        private final String name;
        private final List<GameMap> unfoldedOn = new ArrayList<>();

        RecordingEvent(String name) {
            super(EventKind.WEEDS, new WardSurvey(), new Random());
            this.name = name;
        }

        @Override
        public String forecast() {
            return name + " is coming.";
        }

        @Override
        protected List<Location> chooseTargets(GameMap map) {
            unfoldedOn.add(map);
            return List.of();
        }

        @Override
        protected String strike(Location target) {
            return "";
        }

        @Override
        protected String quietOutcome() {
            return name + " struck.";
        }
    }

    @Test
    void duskForecastsTheChosenEventAndNightUnfoldsItOnTheFarm() throws Exception {
        GameMap farm = TestMaps.dirtMap(3, 3);
        RecordingEvent storm = new RecordingEvent("Storm");
        RecordingEvent crows = new RecordingEvent("Crows");
        // Roll 10 is under the 70% chance; index 1 picks the second event.
        FarmEventScheduler scheduler = new FarmEventScheduler(farm, List.of(storm, crows), new FixedRandom(10, 1));

        assertEquals(List.of("Forecast for night 1: Crows is coming."), scheduler.onPhaseStart(DayPhase.DUSK, time));
        assertEquals(List.of("Crows struck."), scheduler.onPhaseStart(DayPhase.NIGHT, time));
        assertEquals(List.of(farm), crows.unfoldedOn, "Only the forecast event unfolds, on the farm");
        assertTrue(storm.unfoldedOn.isEmpty(), "Events that were not forecast stay quiet");
    }

    @Test
    void duskAnnouncesEachConcreteHazardBeforeItChangesTheFarm() throws Exception {
        GameMap farm = TestMaps.dirtMap(1, 1);
        WardSurvey wards = new WardSurvey();
        List<FarmEvent> events = List.of(new CrowRaid(wards, new FixedRandom()),
                new WeedInvasion(wards, new FixedRandom()), new LightningStrike(wards, new FixedRandom()),
                new MeteoriteImpact(wards, new FixedRandom()));
        List<String> warnings = List.of("Crows", "weed", "storm", "fall tonight");
        List<EventKind> kinds = List.of(EventKind.CROWS, EventKind.WEEDS, EventKind.LIGHTNING, EventKind.METEORITE);
        for (int index = 0; index < events.size(); index++) {
            FarmEvent event = events.get(index);
            assertEquals(kinds.get(index), event.kind());
            FarmEventScheduler scheduler = new FarmEventScheduler(farm, List.of(event), new FixedRandom(0, 0));
            List<String> forecast = scheduler.onPhaseStart(DayPhase.DUSK, time);
            assertEquals(1, forecast.size());
            assertTrue(forecast.get(0).toLowerCase().contains(warnings.get(index).toLowerCase()));
            assertInstanceOf(game.grounds.Dirt.class, farm.at(0, 0).getGround());
            assertTrue(farm.at(0, 0).getItems().isEmpty());
            assertFalse(farm.at(0, 0).containsAnActor());
        }
    }

    @Test
    void failedRollMeansAQuietNight() throws Exception {
        RecordingEvent storm = new RecordingEvent("Storm");
        FarmEventScheduler scheduler = new FarmEventScheduler(TestMaps.dirtMap(3, 3), List.of(storm),
                new FixedRandom(70), 70);

        assertEquals(List.of(), scheduler.onPhaseStart(DayPhase.DUSK, time), "A roll of 70 misses a 70% chance");
        assertEquals(List.of(), scheduler.onPhaseStart(DayPhase.NIGHT, time));
        assertTrue(storm.unfoldedOn.isEmpty());
    }

    @Test
    void eventUnfoldsOnlyOnTheNightItWasForecastFor() throws Exception {
        RecordingEvent storm = new RecordingEvent("Storm");
        FarmEventScheduler scheduler = new FarmEventScheduler(TestMaps.dirtMap(3, 3), List.of(storm),
                new FixedRandom(0, 0), 100);

        scheduler.onPhaseStart(DayPhase.DUSK, time);
        scheduler.onPhaseStart(DayPhase.NIGHT, time);

        assertEquals(List.of(), scheduler.onPhaseStart(DayPhase.NIGHT, time),
                "Without a new forecast the next night is quiet");
        assertEquals(1, storm.unfoldedOn.size());
    }

    @Test
    void dayAndDawnDoNothing() throws Exception {
        FarmEventScheduler scheduler = new FarmEventScheduler(TestMaps.dirtMap(3, 3),
                List.of(new RecordingEvent("Storm")), new FixedRandom());

        assertEquals(List.of(), scheduler.onPhaseStart(DayPhase.DAY, time));
        assertEquals(List.of(), scheduler.onPhaseStart(DayPhase.DAWN, time));
    }

    @Test
    void schedulerNeedsEventsAndAValidChance() throws Exception {
        GameMap farm = TestMaps.dirtMap(3, 3);
        List<FarmEvent> events = List.of(new RecordingEvent("Storm"));

        assertThrows(IllegalArgumentException.class,
                () -> new FarmEventScheduler(farm, List.of(), new Random()));
        assertThrows(IllegalArgumentException.class,
                () -> new FarmEventScheduler(farm, events, new Random(), 101));
    }
}
