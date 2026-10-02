package game.grounds.crops;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.Ground;
import edu.monash.fit2099.engine.positions.Location;
import game.items.produce.RawStrawberry;

import java.util.List;

public class StrawberryCrop extends Crop {
    private Location location;
    private int wateredAmount;

    protected StrawberryCrop() {
        super('S', "StrawberryCrop");
    }

    @Override
    public int staminaCost() {
        return 1;
    }

    @Override
    public String harvest(Actor actor, Location location) {
        actor.getInventory().add(new RawStrawberry());
        actor.getInventory().add(new RawStrawberry());
        wateredAmount++;
        return actor + "harvests" + this;
    }

    @Override
    public Ground wateredResult() {
        List<Location> nearby = location.getNearbyLocations(1);
        Location itemDropLocation = nearby.get(random.nextInt(nearby.size()));


        return this;
    }
}
