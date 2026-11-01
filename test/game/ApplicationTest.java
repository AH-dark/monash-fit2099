package game;

import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.lang.management.ManagementFactory;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/** Exercises the shipped entry point with offline weather and an actual terminal menu. */
class ApplicationTest {
    @Test
    void startsOfflineAcceptsTheQuitMenuChoiceAndExitsCleanly() throws Exception {
        List<String> command = new ArrayList<>();
        command.add(Path.of(System.getProperty("java.home"), "bin", "java").toString());
        ManagementFactory.getRuntimeMXBean().getInputArguments().stream()
                .filter(argument -> argument.startsWith("-javaagent:") && argument.contains("jacoco"))
                .forEach(command::add);
        command.addAll(List.of("-cp", System.getProperty("game.runtimeClasspath"), "game.Application"));
        ProcessBuilder builder = new ProcessBuilder(command).redirectErrorStream(true);
        builder.environment().put("WEATHER_MODE", "offline");
        Process process = builder.start();
        try {
            CompletableFuture<String> transcript = CompletableFuture.supplyAsync(() -> {
                StringBuilder output = new StringBuilder();
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                        process.getInputStream(), StandardCharsets.UTF_8));
                     OutputStreamWriter input = new OutputStreamWriter(
                             process.getOutputStream(), StandardCharsets.UTF_8)) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        output.append(line).append(System.lineSeparator());
                        if (line.length() > 2 && line.charAt(1) == ':'
                                && line.contains("leaves the valley")) {
                            input.write(line.charAt(0));
                            input.write(System.lineSeparator());
                            input.flush();
                        }
                    }
                    return output.toString();
                } catch (Exception exception) {
                    throw new IllegalStateException("Unable to drive the game's terminal menu", exception);
                }
            });
            assertTrue(process.waitFor(15, TimeUnit.SECONDS), "The game must accept its quit action");
            String output = transcript.get(3, TimeUnit.SECONDS);
            assertEquals(0, process.exitValue(), output);
            assertTrue(output.contains("RAIN, 18.0C, 4.0mm"), output);
            assertTrue(output.contains("Farmer Bob leaves the valley."), output);
            assertTrue(output.contains("Game Over"), output);
            assertFalse(output.contains("Exception"), output);
        } finally {
            process.destroyForcibly();
            assertTrue(process.waitFor(3, TimeUnit.SECONDS), "The test game process must terminate");
        }
    }
}
