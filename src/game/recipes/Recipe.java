package game.recipes;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.GameMap;

public abstract class Recipe {
    private final String name;

    protected Recipe(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public abstract String cook(Actor actor, GameMap map);
}
