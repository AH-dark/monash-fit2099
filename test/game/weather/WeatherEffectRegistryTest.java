package game.weather;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests that the registry maps each weather condition to at most one effect.
 */
public class WeatherEffectRegistryTest {

    /** An effect that changes nothing, used only as a registry entry. */
    private static final WeatherEffect NO_OP = (context, snapshot) -> new WeatherReport(List.of());

    @ParameterizedTest
    @EnumSource(WeatherCondition.class)
    void returnsTheEffectRegisteredForEachCondition(WeatherCondition condition) {
        WeatherEffectRegistry registry = new WeatherEffectRegistry();
        WeatherEffect effect = (context, snapshot) -> WeatherReport.empty();

        registry.register(condition, effect);

        assertSame(effect, registry.get(condition));
    }

    @Test
    void returnsNullForAConditionWithNoEffect() {
        WeatherEffectRegistry registry = new WeatherEffectRegistry();
        registry.register(WeatherCondition.RAIN, NO_OP);

        // NEUTRAL is never registered, so it has no effect.
        assertNull(registry.get(WeatherCondition.NEUTRAL));
        assertNull(registry.get(WeatherCondition.STORM));
    }

    @Test
    void registeringTheSameConditionTwiceThrowsAndKeepsTheFirstEffect() {
        WeatherEffectRegistry registry = new WeatherEffectRegistry();
        WeatherEffect first = (context, snapshot) -> WeatherReport.empty();
        WeatherEffect second = (context, snapshot) -> WeatherReport.empty();
        registry.register(WeatherCondition.STORM, first);

        assertThrows(IllegalArgumentException.class,
                () -> registry.register(WeatherCondition.STORM, second));
        assertSame(first, registry.get(WeatherCondition.STORM));
    }
}
