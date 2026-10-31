package game.items.produce;

import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.Location;
import edu.monash.fit2099.engine.statistics.StatisticOperations;
import game.capabilities.*;
import game.grounds.crops.ParsnipCrop;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * A raw parsnip product.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by: Teresa Hung
 */
public class RawParsnip extends CookableProduct implements FarmerFood, Ingredient {
    /**
     * Creates a raw parsnip.
     */
    public RawParsnip() {
        super("Parsnip", 'p');
    }

    /**
     * Heals the actor by one health point.
     *
     * @param actor the actor consuming the parsnip
     * @return the consumption success text
     */
    @Override
    public String consume(Actor actor) {
        actor.heal(1);
        return actor + " eats a Parsnip.";
    }

    /**
     * Raises the farmer's maximum stamina by one point.
     *
     * @param farmer the actor eating the parsnip
     * @return the parsnip's farmer effect message fragment
     */
    @Override
    public String applyFoodEffectOnFarmer(Actor farmer) {
        farmer.modifyStatisticMaximum(
                ActorStatistics.STAMINA,
                StatisticOperations.INCREASE,
                1
        );
        return farmer + "'s max stamina rises.";
    }

    /**
     * Returns the carried item backing this food, which is this parsnip itself.
     *
     * @return this parsnip as an item
     */
    @Override
    public Item asItem() {
        return this;
    }

    /**
     * Provides a feed action when this item targets a feedable animal.
     *
     * @param otherActor the animal actor being targeted
     * @param location the location of the targeted actor
     * @return the available feed action, or an empty list for other actors
     */
    @Override
    public ActionList allowableActions(Actor otherActor, Location location) {
        return feedActionsFor(otherActor, location);
    }

    /**
     * Get the category of the item
     *
     * @return ingredient category
     */
    @Override
    public IngredientCategory getCategory() {
        return IngredientCategory.VEGETABLE;
    }

    /**
     * When this ingredient is used in cooking,
     *  checks if surrounding tiles are soil
     *  If yes, plant new parsnip in one of the soil tile
     *
     * @param location the location of the cookingstation
     */
    @Override
    public void applyIngredientEffect(Location location) {
        List<Location> plantableLocations = new ArrayList<>();
        for (Location nearby : location.getNearbyLocations(1)) {
            if (nearby.getGround().hasAbility(GroundAbility.PLANTABLE)) {
                plantableLocations.add(nearby);
            }
        }
        if (!plantableLocations.isEmpty()) {
            Random random = new Random();
            Location plantLocation = plantableLocations.get(random.nextInt(plantableLocations.size()));
            plantLocation.setGround(new ParsnipCrop());
        }

    }
}
