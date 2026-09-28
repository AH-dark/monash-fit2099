package game.items.processing;

import edu.monash.fit2099.engine.actors.Actor;
import game.items.produce.Product;

/**
 * An abstract processing layer that wraps a preceding product.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by:
 */
public abstract class ProcessedProduct extends Product {
    private final Product preceding;

    /**
     * Constructor.
     *
     * @param preceding the product this layer wraps
     */
    protected ProcessedProduct(Product preceding) {
        super("Processed Product", preceding.getDisplayChar());
        this.preceding = preceding;
    }

    /**
     * Returns this layer's single-word display modifier.
     *
     * @return the modifier word
     */
    protected abstract String modifier();

    /**
     * Applies this layer's own effect on top of the preceding text.
     *
     * @param actor the actor consuming the product
     * @param precedingText the text returned by the preceding layer
     * @return the combined consumption text
     */
    protected abstract String applyLayerEffect(Actor actor, String precedingText);

    /**
     * Delegates to the preceding product exactly once, then applies this layer's effect.
     *
     * @param actor the actor consuming the product
     * @return the full consumption text
     */
    @Override
    public final String consume(Actor actor) {
        String precedingText = preceding.consume(actor);
        return applyLayerEffect(actor, precedingText);
    }

    /**
     * Returns the display name computed on demand from the object graph.
     *
     * @return the modifier followed by the preceding product's name
     */
    @Override
    public String toString() {
        return modifier() + " " + preceding.toString();
    }
}
