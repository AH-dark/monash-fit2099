package game.weather;

/** Signals that a provider could not obtain a valid weather observation. */
public class WeatherUnavailableException extends RuntimeException {
    /**
     * Creates a provider failure with its underlying cause.
     *
     * @param message the failure description
     * @param cause the request or response failure
     */
    public WeatherUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
