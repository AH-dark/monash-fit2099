package game.recipes;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.items.produce.CookableProduct;
import game.items.produce.Dish;
import java.util.ArrayList;
import java.util.List;

public abstract class Recipe {
    private final String name;

    protected Recipe(String name) {
        this.name = name;
    }
    public String getName() {
        return name;
    }

    public abstract boolean canCook(Actor actor);

    protected abstract Dish cookDish(List<CookableProduct> ingredients);

    public abstract List<CookableProduct> chooseIngredients(Actor actor);

    public List<CookableProduct> getIngredients(Actor actor) {
        List<CookableProduct> ingredients = new ArrayList<>();
        for (Item item : actor.getInventory().getItems()) {
            item.asCapability(CookableProduct.class).ifPresent(ingredients::add);
        }
        return ingredients;
    }

    protected abstract void applyCookEffect(Location location);

    public Dish cook(Actor actor, GameMap map, Location location){
        List<CookableProduct> ingredients = chooseIngredients(actor);
        for (CookableProduct ingredient : ingredients){
            ingredient.applyIngredientEffect(location);
            actor.getInventory().remove(ingredient);
        }
        applyCookEffect(location);
        return cookDish(ingredients);
    }
}
