package game.recipes;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.capabilities.IngredientCategory;
import game.items.produce.CookableProduct;
import game.items.produce.Dish;
import game.items.produce.HarvestFeast;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class HarvestFeastRecipe extends FixedRecipe{
    public HarvestFeastRecipe() {
        super("Harvest Feast", Map.of(
                IngredientCategory.FRUIT, 5,
                IngredientCategory.VEGETABLE, 5,
                IngredientCategory.ANIMAL_PRODUCT, 5
        ));
    }

    @Override
    protected Dish cookDish(List<CookableProduct> ingredients) {
        return new HarvestFeast();
    }

    @Override
    protected void applyCookEffect(Location location) {
        List<Location> emptyLocations = new ArrayList<>();
        for (Location nearby : location.getNearbyLocations(1)) {
            if (!nearby.containsAnActor()) {
                emptyLocations.add(nearby);
            }
        }
        if (!emptyLocations.isEmpty()) {
            Random random = new Random();
            Location spawnPoint = emptyLocations.get(random.nextInt(emptyLocations.size()));
            spawnPoint.addItem(new HarvestFeast());
        }
    }
}
