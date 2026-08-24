package game.actions;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import edu.monash.fit2099.engine.statistics.StatisticOperations;
import game.capabilities.FarmerFood;
import game.capabilities.Feedable;

/**
 * An action that lets the farmer feed carried food to a nearby feedable animal.
 * Created by:
 *
 * @author AH-dark
 * Modified by:
 */
public class FeedAction extends Action {
    private final Actor animal;
    private final Feedable feedable;
    private final FarmerFood food;
    private final Item foodItem;
    private final Location animalLocation;

    /**
     * Constructor.
     *
     * @param animal the animal actor being fed
     * @param feedable the animal's feedable capability
     * @param food the food's farmer-effect capability
     * @param foodItem the carried food item to consume
     * @param animalLocation the location of the animal
     */
    public FeedAction(
            Actor animal,
            Feedable feedable,
            FarmerFood food,
            Item foodItem,
            Location animalLocation) {
        this.animal = animal;
        this.feedable = feedable;
        this.food = food;
        this.foodItem = foodItem;
        this.animalLocation = animalLocation;
    }

    /**
     * Feeds the animal when the farmer has enough stamina.
     *
     * @param actor the farmer performing the action
     * @param map the map containing the farmer and animal
     * @return the result of attempting to feed the animal
     */
    @Override
    public String execute(Actor actor, GameMap map) {
        if (actor.getStatistic(ActorStatistics.STAMINA) >= 2) {
            actor.modifyStatistic(ActorStatistics.STAMINA, StatisticOperations.DECREASE, 2);
            String a = feedable.applyFeedEffect(actor, map.locationOf(actor));
            String b = food.applyFoodEffectOnFarmer(actor);
            actor.getInventory().remove(foodItem);
            return "Farmer Bob feeds the " + animal + ". " + a + " " + b;
        }
        return "You are too tired to feed this animal.";
    }

    /**
     * Describes the feed action in the menu.
     *
     * @param actor the actor selecting the action
     * @return the menu description
     */
    @Override
    public String menuDescription(Actor actor) {
        return "Farmer Bob feeds " + foodItem + " to the " + animal;
    }
}
