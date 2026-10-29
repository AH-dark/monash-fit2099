package game.items.produce;

import game.capabilities.Ingredient;

public abstract class CookableProduct extends Product implements Ingredient {
    /**
     * Constructor.
     *
     * @param name        the product name
     * @param displayChar the product display character
     */
    protected CookableProduct(String name, char displayChar) {
        super(name, displayChar);
    }
}
