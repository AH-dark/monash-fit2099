package game.weather;

import edu.monash.fit2099.engine.positions.GameMap;
import game.support.TestMaps;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests that the controller reports the weather and applies only the matching effect.
 * A stub provider stands in for the network, so these tests never go online.
 */
public class WeatherControllerTest {

    /** Conditions whose effect ran, in order. */
    private final List<WeatherCondition> applied = new ArrayList<>();

    private WeatherEffectRegistry registry;
    private WeatherWorldContext context;

    @BeforeEach
    void setUp() throws Exception {
        GameMap farm = TestMaps.dirtMap(10, 7);
        context = new WeatherWorldContext(farm, new Random(0), farm.at(4, 6));
        registry = new WeatherEffectRegistry();
        for (WeatherCondition condition : List.of(WeatherCondition.RAIN, WeatherCondition.STORM, WeatherCondition.DRY)) {
            registry.register(condition, recording(condition));
        }
    }

    /**
     * Creates an effect that records that it ran and reports one line.
     *
     * @param condition the condition the effect belongs to
     * @return the recording effect
     */
    private WeatherEffect recording(WeatherCondition condition) {
        return (ctx, snapshot) -> {
            applied.add(condition);
            return new WeatherReport(List.of(condition + " effect applied."));
        };
    }

    @Test
    void firstLineFollowsTheReportFormat() {
        WeatherController controller = new WeatherController(request -> new WeatherSnapshot(61, 18.2, 3.1), registry);

        List<String> lines = controller.refresh(new WeatherRequest(8, 4, 1), context);

        assertEquals("Day 1 weather at (-38.11, 145.53): RAIN, 18.2C, 3.1mm", lines.get(0));
    }

    @ParameterizedTest
    @CsvSource({
            "61, 18.0, 4.0, RAIN",
            "95, 22.0, 10.0, STORM",
            "0, 34.0, 0.0, DRY"
    })
    void appliesOnlyTheEffectForTheReportedCondition(int code, double temperature, double precipitation,
                                                    WeatherCondition expected) {
        WeatherController controller =
                new WeatherController(request -> new WeatherSnapshot(code, temperature, precipitation), registry);

        List<String> lines = controller.refresh(new WeatherRequest(0, 0, 1), context);

        assertEquals(List.of(expected), applied);
        assertEquals(2, lines.size());
        assertEquals(expected + " effect applied.", lines.get(1));
    }

    @Test
    void neutralWeatherAppliesNoEffectAndOnlyReportsTheWeather() {
        WeatherController controller = new WeatherController(request -> new WeatherSnapshot(2, 20.0, 0.0), registry);

        List<String> lines = controller.refresh(new WeatherRequest(3, 2, 4), context);

        assertTrue(applied.isEmpty());
        assertEquals(1, lines.size());
        assertTrue(lines.get(0).startsWith("Day 4 weather at"));
        assertTrue(lines.get(0).contains("NEUTRAL"));
    }

    @Test
    void passesTheRequestStraightToTheProvider() {
        List<WeatherRequest> received = new ArrayList<>();
        WeatherController controller = new WeatherController(request -> {
            received.add(request);
            return new WeatherSnapshot(2, 20.0, 0.0);
        }, registry);
        WeatherRequest request = new WeatherRequest(5, 3, 2);

        controller.refresh(request, context);

        assertEquals(List.of(request), received);
    }
}
