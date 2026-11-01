package game.weather;

/** Weather conditions that can select a farm effect. */
public enum WeatherCondition {
    /** Thunderstorm weather, taking precedence over precipitation and heat. */
    STORM,
    /** Rain or positive precipitation, taking precedence over heat. */
    RAIN,
    /** Hot weather without a higher-priority storm or rain observation. */
    DRY,
    /** Weather that leaves the farm unchanged. */
    NEUTRAL
}
