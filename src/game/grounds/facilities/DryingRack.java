package game.grounds.facilities;

import game.items.processing.DriedProduct;
import game.items.produce.Product;

/**
 * A facility that dries carried products.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by:
 */
public class DryingRack extends ProcessingFacility {
    /**
     * Constructor.
     */
    public DryingRack() {
        super('R', "Drying Rack");
    }

    /**
     * Wraps a product in a dried processing layer.
     *
     * @param product the product to dry
     * @return the dried product
     */
    @Override
    public Product wrap(Product product) {
        return new DriedProduct(product);
    }
}
