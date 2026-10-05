package game.grounds.crops;

import edu.monash.fit2099.demo.forest.Abilities;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.Ground;
import edu.monash.fit2099.engine.positions.Location;
import game.capabilities.FoodAbility;
import game.grounds.Dirt;
import game.items.produce.RawParsnip;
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

        for (int i = 0; i < 2; i++) {
            if (random.nextInt(100) < 50) {
                RawStrawberry strawberry = new RawStrawberry();
                strawberry.enableAbility(FoodAbility.IS_ROTTEN);
                actor.getInventory().add(strawberry);
            } else {
                actor.getInventory().add(new RawStrawberry());
            }
        }
        int cropRemoveChance = Math.max(0, 50 - wateredAmount);
        if (random.nextInt(100) < cropRemoveChance) {
            location.setGround(new Dirt());
        }
        return actor + "harvests" + this;
    }

    @Override
    public Ground wateredResult() {
        wateredAmount++;
        dropStrawberry();
        dropStrawberry();
        return this;
    }

    private void dropStrawberry() {
        List<Location> nearby = location.getNearbyLocations(1);
        if (!nearby.isEmpty()) {
            Location dropTile = nearby.get(random.nextInt(nearby.size()));
            dropTile.addItem(new RawStrawberry());
        }
    }
}
