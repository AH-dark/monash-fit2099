package game.grounds.facilities;

import game.items.processing.DriedProduct;
import game.items.produce.Product;

/**
 * A facility that dries carried products.
 * Created by:
 *
 * @author AH-dark
 * Modified by:
 */
public class DryingRack extends ProcessingFacility {
    /**
     * Constructor.
     */
    public DryingRack() {
        super('R', "Drying Rack");
    }

    @Override
    public Product wrap(Product product) {
        return new DriedProduct(product);
    }
}
