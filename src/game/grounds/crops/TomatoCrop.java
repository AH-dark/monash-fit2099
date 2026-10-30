package game.grounds.crops;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.positions.Location;
import edu.monash.fit2099.engine.statistics.StatisticOperations;
import game.capabilities.Buyable;
import game.capabilities.TradeResult;
import game.grounds.Dirt;
import game.items.produce.RawTomato;
import game.behaviours.ProduceBehaviour;
import game.behaviours.SpreadBehaviour;

import java.util.Random;

/**
 * A tomato crop that can be harvested once and bought from the merchant.
 *
 * <p>When bought, the merchant plants it on a free adjacent tile; there is a 50%
 * chance the merchant plants it for free.
 */
public class TomatoCrop extends Crop implements Buyable {
    private static final int COST = 500;
    private static final int HARVEST_STAMINA_COST = 2;
    private static final int MAX_STAMINA_BONUS = 1;

    /**
     * Creates a tomato crop.
     */
    public TomatoCrop() {
        this(new Random());
    }

    /**
     * Creates a tomato crop with an injectable source for buying.
     *
     * @param random the source deciding its chance-based outcomes
     */
    TomatoCrop(Random random) {
        super('T', "Tomato crop", random);

        // Priority 1: Produce one tomato every 7 turns.
        addBehaviour(1, new ProduceBehaviour(
                7,
                rng -> new RawTomato()
        ));

        // Priority 2: 10% chance to spread every 20 turns.
        addBehaviour(2, new SpreadBehaviour(
                20,
                10,
                TomatoCrop::new
        ));
    }

    /**
     * Returns the stamina cost of harvesting this crop.
     *
     * @return the harvest stamina cost (2)
     */
    @Override
    public int harvestStaminaCost() {
        return HARVEST_STAMINA_COST;
    }

    /**
     * Harvests two tomatoes and increases the actor's maximum stamina.
     *
     * @param actor the actor harvesting the crop
     * @param location the location containing this crop
     * @return the harvest success text
     */
    @Override
    public String harvest(Actor actor, Location location) {
        actor.getInventory().add(new RawTomato());
        actor.getInventory().add(new RawTomato());
        location.setGround(new Dirt());
        actor.modifyStatisticMaximum(
                ActorStatistics.STAMINA,
                StatisticOperations.INCREASE,
                MAX_STAMINA_BONUS
        );
        return actor + " harvests a Tomato.";
    }

    /**
     * Returns the full price of the tomato crop, which the buyer must be able to afford.
     * The 50% chance that the crop is free is decided in {@link #buy(Actor, Location)}.
     *
     * @return the full price (500 coins)
     */
    @Override
    public int getCost() {
        return COST;
    }

    /**
     * Plants the tomato crop at a random valid location adjacent to the Merchant.
     * If no valid location is available, the purchase cost is refunded.
     *
     * @param actor the actor buying the crop
     * @param location the Merchant's location
     * @return a message describing the buying outcome
     */
    @Override
    public TradeResult buy(Actor actor, Location location) {
        if (plantNear(location, new TomatoCrop()) == null) {
            return new TradeResult(0, "The Merchant could not plant a Tomato crop nearby.");
        }
        if (random.nextBoolean()) {
            return new TradeResult(0, "The Merchant is generous and planted a Tomato crop without payment.");
        }
        return new TradeResult(COST, "The farmer paid " + COST + " coins and the Merchant planted a Tomato crop.");
    }
}

