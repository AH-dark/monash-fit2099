package game.recipes;

import edu.monash.fit2099.engine.actors.Actor;
import game.capabilities.IngredientCategory;
import game.items.produce.CookableProduct;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public abstract class FixedRecipe extends Recipe {

    private final Map<IngredientCategory, Integer> requirements;

    protected FixedRecipe(String name, Map<IngredientCategory, Integer> requirements) {
        super(name);
        this.requirements = requirements;
    }

    public Map<IngredientCategory, Integer> getRequirements() {
        return requirements;
    }

    public boolean canCook(Actor actor) {
        List<CookableProduct> ingredients = getIngredients(actor);
        for (Map.Entry<IngredientCategory, Integer> entry : requirements.entrySet()) {
            int count = 0;
            for (CookableProduct ingredient : ingredients) {
                if (ingredient.getCategory() == entry.getKey()) {
                    count++;
                }
            }
            if (count < entry.getValue()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public List<CookableProduct> chooseIngredients(Actor actor) {
        List<CookableProduct> availableIngredients = getIngredients(actor);
        List<CookableProduct> chosenIngredients = new ArrayList<>();
        for (Map.Entry<IngredientCategory, Integer> entry : requirements.entrySet()) {
            int amount = entry.getValue();
            for (CookableProduct ingredient : availableIngredients) {
                if (amount == 0) {
                    break;
                }
                if (ingredient.getCategory() == entry.getKey() && !chosenIngredients.contains(ingredient)) {
                    chosenIngredients.add(ingredient);
                    amount--;
                }
            }
        }
        return chosenIngredients;
    }
}
