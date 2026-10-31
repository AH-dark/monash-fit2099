package game.recipes;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.items.produce.CookableProduct;
import game.items.produce.Dish;
import java.util.ArrayList;
import java.util.List;

/**
 * Recipe abstract class represents a recipe that can use at a cooking station
 * Each recipe defines ingredients required,
 *  method for choosing ingredients, applying cooking effects, produce dish after cooking
 *
 * @author Teresa Hung
 * @version 1.0
 * @since 2026-10-29
 */
public abstract class Recipe {
    /**
     * Name of recipe
     */
    private final String name;

    /**
     * Constructor.Recipe
     * @param name name of the recipe
     */
    protected Recipe(String name) {
        this.name = name;
    }

    /**
     * Returns the name of this recipe
     * @return name of the recipe
     */
    public String getName() {
        return name;
    }

    /**
     * Checks if actor have required ingredients for the recipe
     *
     * @param actor the actor cooking the recipe
     * @return true if the recipe can be used, otherwise false
     */
    public abstract boolean canCook(Actor actor);

    /**
     * Creates dish produced by this recipe
     *
     * @param ingredients the ingredients used to cook
     * @return cooked dish
     */
    protected abstract Dish cookDish(List<CookableProduct> ingredients);

    /**
     * Choose the ingredients that will be used by recipe
     *
     * @param actor the actor cooking the recipe
     * @return the ingredients chosen for cooking
     */
    public abstract List<CookableProduct> chooseIngredients(Actor actor);

    /**
     * Return all cookable ingredients actor have
     *
     * @param actor the actor whose inventory is checked
     * @return list of cookable ingredients in inventory
     */
    public List<CookableProduct> getIngredients(Actor actor) {
        List<CookableProduct> ingredients = new ArrayList<>();
        for (Item item : actor.getInventory().getItems()) {
            item.asCapability(CookableProduct.class).ifPresent(ingredients::add);
        }
        return ingredients;
    }

    /**
     * Apply individual cooking effects corresponding to the recipe
     *
     * @param location location of the cooking station
     */
    protected abstract void applyCookEffect(Location location);

    /**
     * Cooks using the recipe with actor's chosen ingredients
     * Ingredients is removed from the inventory and apply their effect
     * The recipe cooking effect applies after
     *
     * @param actor actor cooking the recipe
     * @param map map actor is on
     * @param location location of the cooking station
     * @return the cooked dish
     */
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
