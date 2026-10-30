package game.recipes;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.GameMap;

public class JamRecipe extends UseAllRecipe{
    public JamRecipe(){
        super("Jam");
    }

    @Override
    public String cook(Actor actor, GameMap map) {
        return "";
    }
}
