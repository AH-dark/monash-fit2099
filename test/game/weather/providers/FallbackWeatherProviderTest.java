package game.weather.providers;

import game.weather.WeatherCondition;
import game.weather.WeatherProvider;
import game.weather.WeatherRequest;
import game.weather.WeatherSnapshot;
import game.weather.WeatherUnavailableException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.Deque;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link FallbackWeatherProvider}, covering the calm substitute it
 * returns on failure, its catch-all behaviour for ordinary failures, its
 * recovery once the wrapped provider starts succeeding again, and its
 * refusal to swallow fatal {@link Error}s.
 */
@ResourceLock("java.lang.System.out")
class FallbackWeatherProviderTest {

    /** A provider whose outcomes for successive {@code fetch} calls are queued up front. */
    private static final class ScriptedProvider implements WeatherProvider {
        private final Deque<Object> outcomes = new ArrayDeque<>();

        void thenThrow(RuntimeException failure) {
            outcomes.addLast(failure);
        }

        void thenReturn(WeatherSnapshot snapshot) {
            outcomes.addLast(snapshot);
        }

        void thenThrowError(Error error) {
            outcomes.addLast(error);
        }

        @Override
        public WeatherSnapshot fetch(WeatherRequest request) {
            Object outcome = outcomes.removeFirst();
            if (outcome instanceof RuntimeException exception) {
                throw exception;
            }
            if (outcome instanceof Error error) {
                throw error;
            }
            return (WeatherSnapshot) outcome;
        }
    }

    private static String captureStdOut(Runnable action) {
        PrintStream original = System.out;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        try (PrintStream output = new PrintStream(captured, true, StandardCharsets.UTF_8)) {
            System.setOut(output);
            action.run();
            return captured.toString(StandardCharsets.UTF_8);
        } finally {
            System.setOut(original);
        }
    }

    @Test
    void failedProviderYieldsTheCalmNeutralSnapshotWithTheRequiredMessage() {
        ScriptedProvider scripted = new ScriptedProvider();
        scripted.thenThrow(new WeatherUnavailableException("network down", null));
        FallbackWeatherProvider fallback = new FallbackWeatherProvider(scripted);
        WeatherRequest request = new WeatherRequest(0, 0, 1);

        WeatherSnapshot[] result = new WeatherSnapshot[1];
        String output = captureStdOut(() -> result[0] = fallback.fetch(request));

        assertEquals(new WeatherSnapshot(2, 20.0, 0.0), result[0]);
        assertEquals(WeatherCondition.NEUTRAL, result[0].condition());
        assertEquals("Weather unavailable-calm skies today." + System.lineSeparator(), output);
    }

    @Test
    void anUnrelatedRuntimeExceptionIsCaughtJustLikeAWeatherUnavailableException() {
        ScriptedProvider scripted = new ScriptedProvider();
        scripted.thenThrow(new IllegalStateException("unexpected provider bug"));
        FallbackWeatherProvider fallback = new FallbackWeatherProvider(scripted);
        WeatherRequest request = new WeatherRequest(0, 0, 1);

        WeatherSnapshot[] result = new WeatherSnapshot[1];
        String output = captureStdOut(() -> result[0] = fallback.fetch(request));

        assertEquals(new WeatherSnapshot(2, 20.0, 0.0), result[0]);
        assertEquals("Weather unavailable-calm skies today." + System.lineSeparator(), output);
    }

    @Test
    void recoversToTheRealObservationAfterPriorFailuresWithoutPollutingIt() {
        ScriptedProvider scripted = new ScriptedProvider();
        scripted.thenThrow(new WeatherUnavailableException("timeout", null));
        scripted.thenThrow(new IllegalStateException("still broken"));
        WeatherSnapshot realObservation = new WeatherSnapshot(61, 18.0, 4.0);
        scripted.thenReturn(realObservation);
        FallbackWeatherProvider fallback = new FallbackWeatherProvider(scripted);
        WeatherRequest request = new WeatherRequest(0, 0, 1);

        captureStdOut(() -> fallback.fetch(request));
        captureStdOut(() -> fallback.fetch(request));
        WeatherSnapshot[] recovered = new WeatherSnapshot[1];
        String outputOnRecovery = captureStdOut(() -> recovered[0] = fallback.fetch(request));

        assertEquals(realObservation, recovered[0]);
        assertEquals(WeatherCondition.RAIN, recovered[0].condition());
        assertTrue(outputOnRecovery.isEmpty(),
                "A successful fetch must not print the unavailable message");
    }

    @Test
    void aFatalErrorFromTheWrappedProviderIsNotSwallowed() {
        ScriptedProvider scripted = new ScriptedProvider();
        scripted.thenThrowError(new OutOfMemoryError("simulated fatal failure"));
        FallbackWeatherProvider fallback = new FallbackWeatherProvider(scripted);
        WeatherRequest request = new WeatherRequest(0, 0, 1);

        assertThrows(OutOfMemoryError.class, () -> fallback.fetch(request));
    }
}
