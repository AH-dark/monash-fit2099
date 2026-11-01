package game.weather;

import java.util.HashMap;
import java.util.Map;

public class WeatherEffectRegistry {
    private final Map<WeatherCondition, WeatherEffect> effects = new HashMap<>();

    public void register(WeatherCondition condition, WeatherEffect effect) {
        if (effects.containsKey(condition)) {
            throw new IllegalArgumentException("Condition already registered: " + condition);
        }
        effects.put(condition, effect);
    }

    public WeatherEffect get(WeatherCondition condition) {
        return effects.get(condition);
    }
}
