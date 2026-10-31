package game.items.produce;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import static edu.monash.fit2099.engine.statistics.StatisticOperations.INCREASE;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.capabilities.CoatingSource;
import game.capabilities.Ingredient;
import game.capabilities.IngredientCategory;
import game.coatings.Coating;
import game.coatings.MelonCoating;

import java.util.Random;

/**
 * A harvested raw melon that can be consumed or used as a coating source.
 *
 * <p>When used as a coating source, the melon provides a {@link MelonCoating}
 * and is removed from the actor's inventory after the coating is applied.
 *
 *
 * @author Teresa Hung
 * @version 1.0
 * @since 2026-10-06
 */
public class RawMelon extends CookableProduct implements CoatingSource, Ingredient {
    /**
     * Random for chance events
     */
    private final Random random;

    /**
     * Creates a raw melon.
     */
    public RawMelon() {
        this(new Random());
    }

    /**
     * Creates a rawMelon with random
     * @param random random number for chance events
     */
    public RawMelon(Random random) {
        super("RawMelon", 'm');
        this.random = random;
    }

    /**
     * Increases the consumer's maximum HP by 10 and removes the melon from their inventory.
     *
     * @param actor the actor consuming the melon
     * @return a String description of the consume action
     */
    @Override
    public String consume(Actor actor) {
        actor.modifyStatisticMaximum(ActorStatistics.HEALTH, INCREASE, 10);
        actor.getInventory().remove(this);
        return actor + " consumes " + this;
    }

    /**
     * Provides the coating created from this melon.
     *
     * @return a melon coating
     */
    @Override
    public Coating provideCoating() {
        return new MelonCoating();
    }

    /**
     * Removes this melon from the game after it has been used as a coating source,
     * whether it was carried by the actor or lying on a tile next to them.
     *
     * @param actor the actor applying the coating
     * @param map the current game map
     */
    @Override
    public void onCoatingApplied(Actor actor, GameMap map) {
        if (actor.getInventory().getItems().contains(this)) {
            actor.getInventory().remove(this);
            return;
        }
        Location here = map.locationOf(actor);
        if (here == null) {
            return;
        }
        for (Location nearby : here.getNearbyLocations(1)) {
            if (nearby.getItems().contains(this)) {
                nearby.removeItem(this);
                return;
            }
        }
    }

    /**
     * Get the category of the item
     *
     * @return ingredient category
     */
    @Override
    public IngredientCategory getCategory() {
        return IngredientCategory.FRUIT;
    }

    /**
     * When this ingredient is used in cooking,
     *  there's 50% chance of it bursting and damaging all nearby actors 15 hp
     *
     * @param location the location of the cookingstation
     */
    @Override
    public void applyIngredientEffect(Location location) {
        if (random.nextInt(100) < 50) {
            System.out.println("Melon exploded");
            for (Location nearby : location.getNearbyLocations(1)) {
                //around the cooking station, dmg actor by 15 (burst effect)
                if (nearby.containsAnActor()) {
                    nearby.getActor().hurt(15);
                }
            }
        }
    }
}
