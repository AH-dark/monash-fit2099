package game.items.processing;

import edu.monash.fit2099.engine.actors.Actor;
import game.items.produce.Product;

/**
 * A processing layer that preserves the product, healing the actor slightly.
 * Created by:
 *
 * @author AH-dark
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

    @Override
    protected String modifier() {
        return "Preserved";
    }

    @Override
    protected String applyLayerEffect(Actor actor, String precedingText) {
        actor.heal(1);
        return precedingText + " It keeps well.";
    }
}
