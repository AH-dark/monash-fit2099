package game.items.produce;

import edu.monash.fit2099.engine.items.Item;
import game.capabilities.Ingredient;

/**
 * Abstract class for products that can be used as ingredient
 *
 * @author Teresa Hung
 * @version 1.0
 * @since 2026-10-29
 */
public abstract class CookableProduct extends Product implements Ingredient {
    /**
     * Constructor.CookableProduct
     * @param name        the product name
     * @param displayChar the product display character
     */
    protected CookableProduct(String name, char displayChar) {
        super(name, displayChar);
    }

    /**
     * Returns the carried item backing this ingredient, which is this product itself.
     *
     * @return this product as an item
     */
    @Override
    public Item asItem() {
        return this;
    }
}
