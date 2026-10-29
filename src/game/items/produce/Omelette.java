package game.items.produce;

import edu.monash.fit2099.engine.actors.Actor;

public class Omelette extends Dish{
    /***
     * Constructor.
     * @param name the name of this Item
     * @param displayChar the character to use to represent this item if it is on the ground
     */
    public Omelette(String name, char displayChar) {
        super(name, displayChar);
    }

    @Override
    public String consume(Actor actor) {
        return "";
    }
}
