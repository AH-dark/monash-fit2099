package game.grounds.crops;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.Ground;
import edu.monash.fit2099.engine.positions.Location;

import java.util.Random;

public class MelonCrop extends Crop{
    protected MelonCrop(char displayChar, String name, Random random) {
        super(displayChar, name, random);
    }

    @Override
    public int staminaCost() {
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
}
