package game.weather;

import java.util.List;
import java.util.Objects;

/**
 * An immutable report describing the results of a weather effect.
 *
 * <p>Carries effect-produced messages back to the controller without letting
 * the caller mutate the result after application.
 *
 * @param lines the messages describing changes to the farm
 */
public record WeatherReport(List<String> lines) {

    /**
     * Creates a weather report containing an immutable copy of
     * the supplied messages.
     *
     * @param lines the weather effect messages
     */
    public WeatherReport {
        lines = List.copyOf(Objects.requireNonNull(lines, "lines"));
    }

    /**
     * Creates an empty report when no changes occurred.
     *
     * @return a report containing no messages
     */
    public static WeatherReport empty() {
        return new WeatherReport(List.of());
    }
}
