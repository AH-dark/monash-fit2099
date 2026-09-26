package game.grounds.crops;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.positions.Location;
import edu.monash.fit2099.engine.statistics.StatisticOperations;
import game.capabilities.Buyable;
import game.grounds.Dirt;
import game.items.produce.RawParsnip;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * A parsnip crop that yields a parsnip and may scatter another nearby.
 */
public class ParsnipCrop extends Crop implements Buyable {
    private final int cost = 250;

    /**
     * Constructor using a new random source.
     */
    public ParsnipCrop() {
        super('P', "Parsnip crop");
    }

    /**
     * Constructor using an injectable random source.
     *
     * @param random the random source
     */
    public ParsnipCrop(Random random) {
        super('P', "Parsnip crop", random);
    }

    /**
     * Returns the stamina required to harvest a parsnip crop.
     *
     * @return one stamina point
     */
    @Override
    public int staminaCost() {
        return 1;
    }

    /**
     * Harvests one parsnip and may scatter another onto a nearby tile.
     *
     * @param actor    the actor harvesting the crop
     * @param location the location containing this crop
     * @return the harvest success text
     */
    @Override
    public String harvest(Actor actor, Location location) {
        actor.getInventory().add(new RawParsnip());
        location.setGround(new Dirt());
        if (random.nextBoolean()) {
            List<Location> nearby = location.getNearbyLocations(1);
            if (!nearby.isEmpty()) {
                Location dropTile = nearby.get(random.nextInt(nearby.size()));
                dropTile.addItem(new RawParsnip());
            }
        }
        return actor + " harvests a Parsnip.";
    }

    /**
     * Returns the item's cost.
     *
     * @return the cost of the item
     */
    @Override
    public int getCost() {
        return cost;
    }

    /**
     * Performs the item's behavior when bought.
     *
     * @param actor    the actor buying the item
     * @param location the merchant's location
     * @return a message describing the buying outcome
     */
    @Override
    public String buy(Actor actor, Location location) {
        List<Location> nearby = new ArrayList<>(location.getNearbyLocations(1));
        nearby.removeIf(tile -> tile.getGround() instanceof Crop);
        // if nearby location all occupied
        if (nearby.isEmpty()) {
            actor.modifyStatistic(
                    ActorStatistics.MANA,
                    StatisticOperations.INCREASE,
                    cost
            );

            return "The Merchant could not plant a ParsnipCrop. "
                    + "The farmer's coins were refunded.";
        }
        Location cropLocation = nearby.get(random.nextInt(nearby.size()));
        cropLocation.setGround(new ParsnipCrop(random));
        for (int i = 0; i < Math.min(3, nearby.size()); i++) {
            Location dropAt = nearby.remove(random.nextInt(nearby.size()));
            dropAt.addItem(new RawParsnip());
        }
        return "The farmer bought a ParsnipCrop and 3 Parsnips were dropped.";
    }
}
