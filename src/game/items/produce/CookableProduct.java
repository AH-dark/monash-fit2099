package game.items.produce;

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
}
