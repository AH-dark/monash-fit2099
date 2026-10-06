package game.grounds.crops;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.Ground;
import edu.monash.fit2099.engine.positions.Location;
import game.capabilities.FoodAbility;
import game.grounds.Dirt;
import game.grounds.Puddle;
import game.items.produce.RawCauliflower;

public class CauliflowerCrop extends Crop {
    private int wateredAmount;

    public CauliflowerCrop() {
        super('C', "Cauliflower");
    }


    @Override
    public int harvestStaminaCost() {
        return 3;
    }

    @Override
    public String harvest(Actor actor, Location location) {
        if (wateredAmount < 5) {
            return actor + " can't harvest " + this + " yet";
        }
        location.setGround(new Dirt());

        if (random.nextInt(100) < 50) {
            actor.getInventory().add(new RawCauliflower());
            return actor + " harvests " + this;
        }
        return actor + " failed to harvest " + this;
    }

    @Override
    public Ground wateredResult() {
        wateredAmount++;
        return this;
    }

    @Override
    public String wateredBy(Actor actor, Location location) {
        if (random.nextInt(100) < 50) {
            for (Location adjacent : location.getNearbyLocations(1)) {
                if (!adjacent.getGround().hasAbility(FoodAbility.CANT_CONVERT)) {
                    adjacent.setGround(new Puddle());
                }

            }
            return "Nearby ground is watered";
        }
        return "";
    }



    @Override
    public int waterStaminaCost() {
        return 2;
    }

    @Override
    public int waterHealAmount() {
        return 0;
    }
}
