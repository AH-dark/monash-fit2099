package game.weather.providers;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.google.gson.Strictness;
import game.weather.WeatherProvider;
import game.weather.WeatherRequest;
import game.weather.WeatherSnapshot;
import game.weather.WeatherUnavailableException;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/** Fetches the three current-weather fields from the keyless Open-Meteo API. */
public class OpenMeteoWeatherProvider implements WeatherProvider {
    private static final Duration TIMEOUT = Duration.ofSeconds(5);
    private static final URI ENDPOINT = URI.create("https://api.open-meteo.com/v1/forecast");
    private static final Gson JSON = new GsonBuilder().setStrictness(Strictness.STRICT).create();

    private final HttpClient client;
    private final URI endpoint;

    /** Creates a live provider with a five-second connection timeout. */
    public OpenMeteoWeatherProvider() {
        this(HttpClient.newBuilder().connectTimeout(TIMEOUT).build(), ENDPOINT);
    }

    /**
     * Creates a provider with an injectable HTTP transport and forecast endpoint.
     *
     * @param client the HTTP client used to fetch observations
     * @param endpoint the forecast endpoint without query parameters
     */
    public OpenMeteoWeatherProvider(HttpClient client, URI endpoint) {
        this.client = Objects.requireNonNull(client);
        this.endpoint = Objects.requireNonNull(endpoint);
    }

    @Override
    public WeatherSnapshot fetch(WeatherRequest request) {
        try {
            URI uri = URI.create(String.format(Locale.ROOT,
                    "%s?latitude=%.2f&longitude=%.2f&current=temperature_2m,precipitation,weather_code",
                    endpoint, request.latitude(), request.longitude()));
            HttpRequest httpRequest = HttpRequest.newBuilder(uri).timeout(TIMEOUT).GET().build();
            JsonObject root = JSON.fromJson(fetchBody(httpRequest), JsonObject.class);
            if (root == null || !root.has("current") || !root.get("current").isJsonObject()) {
                throw new IllegalArgumentException("Missing current weather object");
            }
            JsonObject current = root.getAsJsonObject("current");
            int weatherCode = requiredNumber(current, "weather_code").getAsBigDecimal().intValueExact();
            double temperature = requiredDouble(current, "temperature_2m");
            double precipitation = requiredDouble(current, "precipitation");
            return new WeatherSnapshot(weatherCode, temperature, precipitation);
        } catch (InterruptedException failure) {
            Thread.currentThread().interrupt();
            throw new WeatherUnavailableException("Weather request was interrupted", failure);
        } catch (ExecutionException | TimeoutException | RuntimeException failure) {
            throw new WeatherUnavailableException("Open-Meteo weather is unavailable", failure);
        }
    }

    private String fetchBody(HttpRequest request)
            throws InterruptedException, ExecutionException, TimeoutException {
        var pending = client.sendAsync(request, HttpResponse.BodyHandlers.ofString());
        try {
            // Bound the complete body transfer too, not just the arrival of response headers.
            HttpResponse<String> response = pending.get(TIMEOUT.toMillis(), TimeUnit.MILLISECONDS);
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new IllegalArgumentException("Open-Meteo returned HTTP " + response.statusCode());
            }
            return response.body();
        } finally {
            if (!pending.isDone()) {
                pending.cancel(true);
            }
        }
    }

    private static JsonPrimitive requiredNumber(JsonObject current, String name) {
        JsonElement value = current.get(name);
        if (value == null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isNumber()) {
            throw new IllegalArgumentException("Missing or non-numeric weather field: " + name);
        }
        return value.getAsJsonPrimitive();
    }

    private static double requiredDouble(JsonObject current, String name) {
        double value = requiredNumber(current, name).getAsDouble();
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("Non-finite weather field: " + name);
        }
        return value;
    }
}
