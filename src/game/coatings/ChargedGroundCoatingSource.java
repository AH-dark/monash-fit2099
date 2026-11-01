package game.coatings;

import game.capabilities.CoatingSource;

/**
 * Adapts electrical charge from charged ground into a generic coating source.
 *
 * <p>This source is independent of any specific ground implementation, allowing
 * any chargeable ground that is currently charged to provide a charged coating.
 */
public class ChargedGroundCoatingSource implements CoatingSource {

    /** Creates an adapter for a charged ground's reusable coating source. */
    public ChargedGroundCoatingSource() {
    }

    /**
     * Provides the coating obtained from charged ground.
     *
     * @return a charged coating
     */
    @Override
    public Coating provideCoating() {
        return new ChargedCoating();
    }

    /**
     * Describes this coating source.
     *
     * @return the source description
     */
    @Override
    public String toString() {
        return "charged ground";
    }
}