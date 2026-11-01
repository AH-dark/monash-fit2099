package game.items.produce;

import edu.monash.fit2099.engine.GameEngineException;
import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.actors.animals.Chicken;
import game.capabilities.Ingredient;
import game.capabilities.IngredientCategory;
import game.capabilities.Sellable;
import game.capabilities.TradeResult;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * An egg that can be sold to a merchant for a chance at a bonus Chicken, or used as
 * an animal-product ingredient when cooking.
 *
 * @author Haoran Qin
 * Modified by: Teresa Hung
 */
public class Egg extends CookableProduct implements Sellable, Ingredient {

    private static final int sellingPrice = 40;
    private final Random random;

    /**
     * Constructor for Egg.
     */
    public Egg() {
        this(new Random());
    }

    /**
     * Creates an egg with an injectable source for its chance-based outcomes.
     * The same source drives both the sale's hatch chance and the cooking hatch
     * chance in {@link #applyIngredientEffect(Location)}, and the destination
     * tile chosen for the hatched chicken in either case.
     *
     * @param random the source deciding whether and where a chicken appears
     */
    public Egg(Random random) {
        super("Egg", '0');
        makePortable();
        this.random = random;
    }

    /**
     * Returns the selling price of the egg.
     *
     * @return the selling price
     */
    @Override
    public int getSellingPrice() {
        return sellingPrice;
    }

    /**
     * Performs the egg's behaviour when sold.
     *
     * @param actor the actor selling the egg
     * @param location the merchant's location
     * @return a message describing the selling outcome
     */
    @Override
    public TradeResult sell(Actor actor, Location location) {
        if (random.nextBoolean()) {
            Chicken chicken = new Chicken();
            List<Location> validTiles = location.getNearbyLocations(1).stream()
                    .filter(tile -> !tile.containsAnActor() && tile.canActorEnter(chicken))
                    .toList();
            if (!validTiles.isEmpty()) {
                Location dropAt = validTiles.get(random.nextInt(validTiles.size()));
                try {
                    dropAt.addActor(chicken);
                    return new TradeResult(sellingPrice, "The farmer sold an Egg and the Merchant placed a Chicken.");
                } catch (GameEngineException e) {
                    return new TradeResult(sellingPrice, "The farmer sold an Egg, but the Merchant could not place a Chicken.");
                }
            }
        }
        return new TradeResult(sellingPrice, "The farmer sold an Egg for " + sellingPrice + " coins.");
    }

    /**
     * Does nothing, since raw eggs cannot be eaten
     *
     * @param actor the actor attempting to consume the egg
     * @return the consumption success text
     */
    @Override
    public String consume(Actor actor) {
        return "It is raw";
    }

    /**
     * Get the category of the item
     *
     * @return ingredient category
     */
    @Override
    public IngredientCategory getCategory() {
        return IngredientCategory.ANIMAL_PRODUCT;
    }

    /**
     * When this ingredient is used in cooking,
     *  there's 25% chance of it hatching
     *  and spawns a chicken in an empty nearby tiles
     *
     * @param location the location of the cookingstation
     */
    @Override
    public void applyIngredientEffect(Location location) {
        if (random.nextInt(100) < 25) {
            Chicken chicken = new Chicken();
            List<Location> hatchableLocations = new ArrayList<>();
            for (Location nearby : location.getNearbyLocations(1)) {
                if (!nearby.containsAnActor() && nearby.canActorEnter(chicken)) {
                    hatchableLocations.add(nearby);
                }
            }
            if (!hatchableLocations.isEmpty()) {
                Location hatchLocation =
                        hatchableLocations.get(random.nextInt(hatchableLocations.size()));
                try {
                    hatchLocation.addActor(chicken);
                } catch (GameEngineException e) {
                    // nothing
                }
            }
        }
    }

    /**
     * Override the product allowableAction to avoid giving egg a consume action
     *
     * @param owner the actor carrying the product
     * @param map the map containing the actor
     * @return the available consume action
     */
    @Override
    public ActionList allowableActions(Actor owner, GameMap map) {
        return new ActionList();
    }
}
