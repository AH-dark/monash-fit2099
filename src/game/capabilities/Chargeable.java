package game.capabilities;

/**
 * A contract for grounds that are able to hold an electrical charge.
 *
 * <p>Anything that breaks and releases electricity, such as a copper node, depends on
 * this contract rather than on any particular ground. A new ground that can hold a
 * charge therefore only has to implement this interface to take part, and the code
 * that spreads the charge never changes.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by:
 */
public interface Chargeable {

    /**
     * Charges this ground.
     *
     * <p>Implementations decide how the charge is held and are expected to be
     * idempotent, so charging an already charged ground does not stack the effect.
     */
    void applyCharge();
}
