package game.weather;

import java.util.HashMap;
import java.util.Map;

/**
 * Registers the weather effect associated with corresponding weather condition
 * The registry allows weather effects to be looked up using a WeatherCondition
 *
 * @author Teresa Hung
 * @version 1.0
 * @since 2026-11-01
 */
public class WeatherEffectRegistry {
    /**
     * Stores registered weather effects by weather condition
     */
    private final Map<WeatherCondition, WeatherEffect> effects = new HashMap<>();

    /** Creates an empty registry; unregistered conditions have no farm effect. */
    public WeatherEffectRegistry() {
    }

    /**
     * Registers an effect for a weather condition
     *
     * @param condition the weather condition
     * @param effect the effect to associate with the condition
     * @throws IllegalArgumentException if the condition already been registered once
     */
    public void register(WeatherCondition condition, WeatherEffect effect) {
        if (effects.containsKey(condition)) {
            throw new IllegalArgumentException("Condition already registered: " + condition);
        }
        effects.put(condition, effect);
    }

    /**
     * Gets the effect associated with corresponding weather condition
     *
     * @param condition the weather condition
     * @return the registered effect, or null if no effect is registered
     */
    public WeatherEffect get(WeatherCondition condition) {
        return effects.get(condition);
    }
}
