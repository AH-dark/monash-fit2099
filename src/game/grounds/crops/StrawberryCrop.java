package game.grounds.crops;

import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.Ground;
import edu.monash.fit2099.engine.positions.Location;
import game.grounds.Dirt;
import game.items.produce.RawStrawberry;

import java.util.List;

public class StrawberryCrop extends Crop {
    private Location location;
    private int wateredAmount;

    public StrawberryCrop() {
        super('S', "StrawberryCrop");
    }


    @Override
    public int harvestStaminaCost() {
        return 1;
    }

    @Override
    public String harvest(Actor actor, Location location) {
        actor.getInventory().add(new RawStrawberry(random.nextInt(100) < 50));
        actor.getInventory().add(new RawStrawberry(random.nextInt(100) < 50));

        int cropRemoveChance = Math.max(0, 50 - wateredAmount);
        if (random.nextInt(100) < cropRemoveChance) {
            location.setGround(new Dirt());
        }
        return actor + " harvests " + this;
    }

    @Override
    public Ground wateredResult() {
        wateredAmount++;
        dropStrawberry();
        dropStrawberry();
        return this;
    }

    @Override
    public int waterStaminaCost() {
        return 1;
    }

    @Override
    public int waterHealAmount() {
        return 0;
    }

    @Override
    public String wateredBy(Actor actor, Location location) {
        return "";
    }

    private void dropStrawberry() {
        List<Location> nearby = location.getNearbyLocations(1);
        if (!nearby.isEmpty()) {
            RawStrawberry strawberry = new RawStrawberry(random.nextInt(100) < 50);
            nearby.get(random.nextInt(nearby.size())).addItem(strawberry);
        }
    }

    @Override
    public ActionList allowableActions(Actor actor, Location location, String direction) {
        this.location = location;
        return super.allowableActions(actor, location, direction);
    }
}
