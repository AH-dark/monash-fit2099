package game.capabilities;

/**
 * The outcome of a trade.
 *
 * @param coins   coins actually charged (buying) or paid (selling)
 * @param message description of what happened
 */
public record TradeResult(int coins, String message) {}