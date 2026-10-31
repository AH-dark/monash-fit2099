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

import okhttp3.Call;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import java.io.IOException;
import java.net.URI;
import java.time.Duration;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/** Fetches the three current-weather fields from the keyless Open-Meteo API. */
public class OpenMeteoWeatherProvider implements WeatherProvider {
    private static final Duration TIMEOUT = Duration.ofSeconds(5);
    private static final URI ENDPOINT = URI.create("https://api.open-meteo.com/v1/forecast");
    private static final Gson JSON = new GsonBuilder().setStrictness(Strictness.STRICT).create();

    private final OkHttpClient client;
    private final URI endpoint;

    /** Creates a live provider with a five-second connection and complete-call timeout. */
    public OpenMeteoWeatherProvider() {
        this(new OkHttpClient.Builder()
                .connectTimeout(TIMEOUT)
                .callTimeout(TIMEOUT)
                .retryOnConnectionFailure(false)
                .followRedirects(false)
                .followSslRedirects(false)
                .build(), ENDPOINT);
    }

    /**
     * Creates a provider with an injectable HTTP transport and forecast endpoint.
     *
     * @param client the HTTP client used to fetch observations
     * @param endpoint the forecast endpoint without query parameters
     */
    public OpenMeteoWeatherProvider(OkHttpClient client, URI endpoint) {
        this.client = Objects.requireNonNull(client);
        this.endpoint = Objects.requireNonNull(endpoint);
    }

    @Override
    public WeatherSnapshot fetch(WeatherRequest request) {
        try {
            String url = String.format(Locale.ROOT,
                    "%s?latitude=%.2f&longitude=%.2f&current=temperature_2m,precipitation,weather_code",
                    endpoint, request.latitude(), request.longitude());
            Request httpRequest = new Request.Builder().url(url).get().build();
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
        } catch (IOException | RuntimeException failure) {
            throw new WeatherUnavailableException("Open-Meteo weather is unavailable", failure);
        }
    }

    // OkHttp's Kotlin connection logic can propagate checked interruption to Java callers.
    private String fetchBody(Request request) throws IOException, InterruptedException {
        Call call = client.newCall(request);
        call.timeout().timeout(TIMEOUT.toMillis(), TimeUnit.MILLISECONDS);
        try (Response response = call.execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Open-Meteo returned HTTP " + response.code());
            }
            return response.body().string();
        } catch (Exception failure) {
            call.cancel();
            throw failure;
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
