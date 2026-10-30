package game.recipes;

import edu.monash.fit2099.engine.positions.Location;
import game.capabilities.IngredientCategory;
import game.items.Fire;
import game.items.produce.CookableProduct;
import game.items.produce.Dish;
import game.items.produce.Omelette;

import java.util.List;
import java.util.Map;
import java.util.Random;

public class OmeletteRecipe extends FixedRecipe{
    Random random = new Random();

    public OmeletteRecipe() {
        super("Omelette", Map.of(
                IngredientCategory.VEGETABLE, 1,
                IngredientCategory.ANIMAL_PRODUCT, 1
        ));
    }

    @Override
    protected Dish cookDish(List<CookableProduct> ingredients) {
        return new Omelette();
    }

    @Override
    protected void applyCookEffect(Location location) {
        if (random.nextInt(100) < 30) {
            List<Location> nearby = location.getNearbyLocations(1);
            if (!nearby.isEmpty()) {
                Location firelocation = nearby.get(random.nextInt(nearby.size()));
                firelocation.addItem(new Fire(2, 5, 3));
            }
        }
    }
}
