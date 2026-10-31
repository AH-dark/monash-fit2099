package game.weather.providers;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import game.weather.WeatherRequest;
import game.weather.WeatherSnapshot;
import game.weather.WeatherUnavailableException;
import okhttp3.OkHttpClient;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@Timeout(15)
class OpenMeteoWeatherProviderTest {
    private static final WeatherRequest REQUEST = new WeatherRequest(8, 4, 1);
    private static final String WEATHER = "{\"current\":{\"temperature_2m\":18.2,"
            + "\"precipitation\":3.1,\"weather_code\":61}}";

    private HttpServer server;
    private ExecutorService workers;
    private OkHttpClient client;
    private OpenMeteoWeatherProvider provider;
    private final AtomicReference<URI> receivedUri = new AtomicReference<>();
    private final CountDownLatch releaseResponse = new CountDownLatch(1);
    private volatile String responseBody = WEATHER;
    private volatile int status = 200;
    private volatile ResponseMode responseMode = ResponseMode.NORMAL;

    private enum ResponseMode {
        NORMAL, BLOCK_HEADERS, BLOCK_BODY, DISCONNECT
    }

    @BeforeEach
    void startServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        workers = Executors.newCachedThreadPool();
        server.setExecutor(workers);
        server.createContext("/forecast", this::respond);
        server.start();
        client = new OkHttpClient.Builder()
                .callTimeout(0, TimeUnit.MILLISECONDS)
                .readTimeout(0, TimeUnit.MILLISECONDS)
                .retryOnConnectionFailure(false)
                .followRedirects(false)
                .build();
        URI endpoint = URI.create("http://127.0.0.1:" + server.getAddress().getPort() + "/forecast");
        provider = new OpenMeteoWeatherProvider(client, endpoint);
    }

    private void respond(HttpExchange exchange) throws IOException {
        receivedUri.set(exchange.getRequestURI());
        byte[] bytes = responseBody.getBytes(StandardCharsets.UTF_8);
        try {
            if (responseMode == ResponseMode.BLOCK_HEADERS) {
                releaseResponse.await(20, TimeUnit.SECONDS);
            }
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(status, bytes.length);
            if (responseMode == ResponseMode.BLOCK_BODY || responseMode == ResponseMode.DISCONNECT) {
                exchange.getResponseBody().write(bytes, 0, 1);
                exchange.getResponseBody().flush();
                if (responseMode == ResponseMode.DISCONNECT) {
                    return;
                }
                releaseResponse.await(20, TimeUnit.SECONDS);
                exchange.getResponseBody().write(bytes, 1, bytes.length - 1);
            } else {
                exchange.getResponseBody().write(bytes);
            }
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        } catch (IOException cancelled) {
            if (responseMode != ResponseMode.BLOCK_HEADERS && responseMode != ResponseMode.BLOCK_BODY) {
                throw cancelled;
            }
        } finally {
            exchange.close();
        }
    }

    @AfterEach
    void stopServerAndClient() throws InterruptedException {
        try {
            releaseResponse.countDown();
            server.stop(0);
        } finally {
            workers.shutdownNow();
            client.connectionPool().evictAll();
            client.dispatcher().executorService().shutdownNow();
        }
        assertTrue(workers.awaitTermination(3, TimeUnit.SECONDS), "HTTP workers must terminate");
        assertTrue(client.dispatcher().executorService().awaitTermination(3, TimeUnit.SECONDS),
                "OkHttp dispatcher must terminate");
    }

    @Test
    @ResourceLock("java.util.Locale.default")
    void parsesCurrentWeatherAndUsesLocaleIndependentCoordinates() {
        responseBody = "{\"current_units\":{\"temperature_2m\":\"C\"},\"ignored\":true,"
                + "\"current\":{\"temperature_2m\":18.2,\"precipitation\":3.1,"
                + "\"weather_code\":61,\"extra\":[1,2]}}";
        Locale previous = Locale.getDefault(Locale.Category.FORMAT);
        WeatherSnapshot snapshot;
        try {
            Locale.setDefault(Locale.Category.FORMAT, Locale.GERMANY);
            snapshot = provider.fetch(REQUEST);
        } finally {
            Locale.setDefault(Locale.Category.FORMAT, previous);
        }

        assertEquals(new WeatherSnapshot(61, 18.2, 3.1), snapshot);
        assertEquals("/forecast", receivedUri.get().getPath());
        assertEquals("latitude=-38.11&longitude=145.53"
                + "&current=temperature_2m,precipitation,weather_code", receivedUri.get().getQuery());
    }

    private static Stream<String> invalidResponses() {
        return Stream.of(
                "{current:{temperature_2m:18.2,precipitation:3.1,weather_code:61}}",
                WEATHER + " {}",
                "",
                "null",
                "[]",
                "{}",
                "{\"current\":null}",
                "{\"current\":[]}",
                WEATHER.replace("\"temperature_2m\":18.2,", ""),
                WEATHER.replace("\"precipitation\":3.1,", ""),
                WEATHER.replace(",\"weather_code\":61", ""),
                WEATHER.replace("18.2", "null"),
                WEATHER.replace("18.2", "\"18.2\""),
                WEATHER.replace("18.2", "1e999"),
                WEATHER.replace(":61", ":61.5"),
                WEATHER.replace(":61", ":2147483648"));
    }

    @ParameterizedTest
    @MethodSource("invalidResponses")
    void rejectsInvalidOrIncompleteObservations(String invalidResponse) {
        responseBody = invalidResponse;

        assertThrows(WeatherUnavailableException.class, () -> provider.fetch(REQUEST));
    }

    @Test
    void rejectsAnErrorStatusEvenWhenTheBodyContainsValidWeather() {
        status = 503;

        WeatherUnavailableException failure = assertThrows(WeatherUnavailableException.class,
                () -> provider.fetch(REQUEST));

        assertInstanceOf(IOException.class, failure.getCause());
    }

    @Test
    void convertsATruncatedResponseIntoAWeatherFailure() {
        responseMode = ResponseMode.DISCONNECT;

        WeatherUnavailableException failure = assertThrows(WeatherUnavailableException.class,
                () -> provider.fetch(REQUEST));

        assertInstanceOf(IOException.class, failure.getCause());
    }

    @ParameterizedTest
    @EnumSource(value = ResponseMode.class, names = {"BLOCK_HEADERS", "BLOCK_BODY"})
    void boundsTheEntireRequestEvenWhenTheInjectedClientHasNoTimeout(ResponseMode mode) {
        responseMode = mode;
        long started = System.nanoTime();

        assertThrows(WeatherUnavailableException.class, () -> provider.fetch(REQUEST));

        long elapsedMillis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - started);
        assertTrue(elapsedMillis >= 4000, "The response must wait for the configured deadline");
        assertTrue(elapsedMillis < 9000, "The complete call, including its body, must be bounded");
    }

    @Test
    void convertsInterruptedCallsWithoutLosingTheInterruptFlag() {
        Thread.currentThread().interrupt();
        try {
            assertThrows(WeatherUnavailableException.class, () -> provider.fetch(REQUEST));
            assertTrue(Thread.currentThread().isInterrupted(), "Request interruption must be preserved");
        } finally {
            Thread.interrupted();
        }
    }
}
