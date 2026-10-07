package game.coatings;

import game.capabilities.CoatingSource;

/**
 * Adapts electrical charge from a charged ground into a weapon coating source.
 */
public class ChargedGroundCoatingSource implements CoatingSource {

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