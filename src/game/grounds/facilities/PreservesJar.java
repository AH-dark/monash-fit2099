package game.grounds.facilities;

import game.items.processing.PreservedProduct;
import game.items.produce.Product;

/**
 * A facility that preserves carried products.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by:
 */
public class PreservesJar extends ProcessingFacility {
    /**
     * Constructor.
     */
    public PreservesJar() {
        super('J', "Preserves Jar");
    }

    /**
     * Wraps a product in a preserved processing layer.
     *
     * @param product the product to preserve
     * @return the preserved product
     */
    @Override
    public Product wrap(Product product) {
        return new PreservedProduct(product);
    }
}
