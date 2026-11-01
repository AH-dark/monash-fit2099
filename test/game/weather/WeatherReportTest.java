package game.weather;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the creation, immutability, and validation of weather reports.
 */
public class WeatherReportTest {

    @Test
    void reportStoresMessagesInOrder() {
        WeatherReport report = new WeatherReport(List.of(
                "Rain watered 3 crops.",
                "The farm is now wet."
        ));

        assertEquals(2, report.lines().size());
        assertEquals("Rain watered 3 crops.", report.lines().get(0));
        assertEquals("The farm is now wet.", report.lines().get(1));
    }

    @Test
    void reportCopiesOriginalList() {
        List<String> messages = new ArrayList<>();
        messages.add("Storm struck the farm.");

        WeatherReport report = new WeatherReport(messages);

        messages.add("Another message.");

        assertEquals(1, report.lines().size());
        assertThrows(UnsupportedOperationException.class,
                () -> report.lines().add("Modified message."));
    }

    @Test
    void emptyReportContainsNoMessages() {
        WeatherReport report = WeatherReport.empty();

        assertTrue(report.lines().isEmpty());
    }

    @Test
    void reportRejectsNullMessages() {
        assertThrows(NullPointerException.class,
                () -> new WeatherReport(null));
    }
}
