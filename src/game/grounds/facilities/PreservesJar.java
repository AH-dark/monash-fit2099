package game.grounds.facilities;

import game.items.processing.PreservedProduct;
import game.items.produce.Product;

/**
 * A facility that preserves carried products.
 * Created by:
 *
 * @author AH-dark
 * Modified by:
 */
public class PreservesJar extends ProcessingFacility {
    /**
     * Constructor.
     */
    public PreservesJar() {
        super('J', "Preserves Jar");
    }

    @Override
    public Product wrap(Product product) {
        return new PreservedProduct(product);
    }
}
