package game.grounds.crops;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.Ground;
import edu.monash.fit2099.engine.positions.Location;

import java.util.Random;

public class CauliflowerCrop extends Crop {
    protected CauliflowerCrop(char displayChar, String name, Random random) {
        super(displayChar, name, random);
    }


    @Override
    public int harvestStaminaCost() {
        return 0;
    }

    @Override
    public String harvest(Actor actor, Location location) {
        return "";
    }

    @Override
    public Ground wateredResult() {
        return null;
    }

    @Override
    public int waterStaminaCost() {
        return 0;
    }

    @Override
    public int waterHealAmount() {
        return 0;
    }
}
