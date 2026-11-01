package game.weather;

import java.util.ArrayList;
import java.util.List;

public class WeatherController {
    private final WeatherProvider provider;
    private final WeatherEffectRegistry registry;

    public WeatherController(WeatherProvider provider, WeatherEffectRegistry registry) {
        this.provider = provider;
        this.registry = registry;
    }
    public List<String> refresh(WeatherRequest request, WeatherWorldContext context) {
        WeatherSnapshot snapshot = provider.fetch(request);
        List<String> output = new ArrayList<>();
        output.add("Day " + request.day() + " weather at ("
                + String.format("%.2f", request.latitude()) + ", "
                + String.format("%.2f", request.longitude()) + "): "
                + snapshot.condition() + ", "
                + String.format("%.1f", snapshot.temperature()) + "C, "
                + String.format("%.1f", snapshot.precipitation()) + "mm");
        WeatherEffect effect = registry.get(snapshot.condition());
        if (effect != null) {
            WeatherReport report = effect.apply(context, snapshot);
            output.addAll(report.lines());
        }
        return output;
    }
}
