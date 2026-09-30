package game.grounds.crops;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.Ground;
import edu.monash.fit2099.engine.positions.Location;
import game.grounds.Dirt;
import game.items.produce.RawParsnip;

import java.util.List;
import java.util.Random;

/**
 * A parsnip crop that yields a parsnip and may scatter another nearby.
 * Created by:
 *
 * @author AH-dark
 * Modified by:
 */
public class ParsnipCrop extends Crop {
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
     * @param actor the actor harvesting the crop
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

    @Override
    public Ground wateredResult() {
        return null;
    }
}
