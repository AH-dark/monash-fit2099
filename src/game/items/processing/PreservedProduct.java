package game.items.processing;

import edu.monash.fit2099.engine.actors.Actor;
import game.items.produce.Product;

/**
 * A processing layer that preserves the product, healing the actor slightly.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by:
 */
public class PreservedProduct extends ProcessedProduct {
    /**
     * Constructor.
     *
     * @param preceding the product this layer wraps
     */
    public PreservedProduct(Product preceding) {
        super(preceding);
    }

    /**
     * Returns the display modifier for this processing layer.
     *
     * @return the preserved modifier
     */
    @Override
    protected String modifier() {
        return "Preserved";
    }

    /**
     * Restores health and appends this layer's consumption text.
     *
     * @param actor the actor consuming the product
     * @param precedingText the text returned by the preceding product
     * @return the combined consumption text
     */
    @Override
    protected String applyLayerEffect(Actor actor, String precedingText) {
        actor.heal(1);
        return precedingText + " It keeps well.";
    }
}
