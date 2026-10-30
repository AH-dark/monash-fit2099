package game.recipes;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.GameMap;

public class HarvestFeastRecipe extends FixedRecipe{
    public HarvestFeastRecipe() {
        super("Harvest Feast");
    }

    @Override
    public String cook(Actor actor, GameMap map) {
        return "";
    }
}
